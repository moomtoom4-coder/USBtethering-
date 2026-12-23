package com.example.proxy

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URI
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ProxyServerState(
  val isRunning: Boolean = false,
  val port: Int = LocalUsbProxyServer.DEFAULT_PORT,
  val activeConnections: Int = 0,
  val totalRequests: Long = 0L,
  val bytesTransferred: Long = 0L,
  val errorMessage: String? = null,
)

/**
 * Lightweight local HTTP / HTTPS (CONNECT tunnel) proxy bound to loopback (127.0.0.1).
 * Works with `adb forward tcp:8080 tcp:8080` to share a Wi-Fi-only tablet's internet
 * over a USB cable even when the OS hides the native USB tethering switch.
 */
object LocalUsbProxyServer {
  const val DEFAULT_PORT = 8080
  private const val CONNECT_TIMEOUT_MS = 10_000
  private const val BUFFER_SIZE = 16 * 1024

  private var serverScope: CoroutineScope? = null
  private var acceptJob: Job? = null
  private var serverSocket: ServerSocket? = null

  private val activeConnections = AtomicInteger(0)
  private val totalRequests = AtomicLong(0L)
  private val bytesTransferred = AtomicLong(0L)

  private val _state = MutableStateFlow(ProxyServerState())
  val state: StateFlow<ProxyServerState> = _state.asStateFlow()

  @Synchronized
  fun start(port: Int = DEFAULT_PORT): Boolean {
    if (_state.value.isRunning) return true
    return try {
      val ss = ServerSocket()
      ss.reuseAddress = true
      ss.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"), port))
      serverSocket = ss
      activeConnections.set(0)
      totalRequests.set(0L)
      bytesTransferred.set(0L)

      val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
      serverScope = scope
      _state.value = ProxyServerState(isRunning = true, port = port)

      acceptJob =
        scope.launch {
          while (isActive && !ss.isClosed) {
            val client =
              try {
                ss.accept()
              } catch (_: Exception) {
                break
              }
            launch { handleClient(client) }
          }
        }
      true
    } catch (e: Exception) {
      stop()
      _state.value =
        ProxyServerState(
          isRunning = false,
          port = port,
          errorMessage = e.message ?: "Failed to bind port $port",
        )
      false
    }
  }

  @Synchronized
  fun stop() {
    runCatching { serverSocket?.close() }
    serverSocket = null
    acceptJob?.cancel()
    acceptJob = null
    serverScope?.cancel()
    serverScope = null
    activeConnections.set(0)
    _state.value = _state.value.copy(isRunning = false, activeConnections = 0)
  }

  private fun publishStats() {
    _state.value =
      _state.value.copy(
        activeConnections = activeConnections.get().coerceAtLeast(0),
        totalRequests = totalRequests.get(),
        bytesTransferred = bytesTransferred.get(),
      )
  }

  private fun handleClient(client: Socket) {
    activeConnections.incrementAndGet()
    publishStats()
    var upstream: Socket? = null
    try {
      client.tcpNoDelay = true
      val clientIn = BufferedInputStream(client.getInputStream())
      val clientOut = BufferedOutputStream(client.getOutputStream())

      val headerBytes = readHeaders(clientIn) ?: return
      val headerText = headerBytes.toString(Charsets.ISO_8859_1)
      val lines = headerText.split("\r\n")
      val requestLine = lines.firstOrNull()?.trim().orEmpty()
      val parts = requestLine.split(" ")
      if (parts.size < 3) return

      val method = parts[0].uppercase()
      val target = parts[1]
      val version = parts[2]
      totalRequests.incrementAndGet()

      if (method == "CONNECT") {
        val hostPort = parseHostPort(target, 443) ?: return
        upstream = connectUpstream(hostPort.first, hostPort.second)
        clientOut.write("$version 200 Connection Established\r\n\r\n".toByteArray(Charsets.ISO_8859_1))
        clientOut.flush()
        relayBidirectional(clientIn, clientOut, upstream.getInputStream(), upstream.getOutputStream())
      } else {
        val (host, port, path) = parseHttpTarget(target, lines) ?: return
        upstream = connectUpstream(host, port)
        val out = BufferedOutputStream(upstream.getOutputStream())
        val rewritten = buildForwardRequest(method, path, version, lines)
        out.write(rewritten.toByteArray(Charsets.ISO_8859_1))
        out.flush()
        relayBidirectional(clientIn, clientOut, upstream.getInputStream(), out)
      }
    } catch (_: Exception) {
      // Client disconnected or upstream unreachable; close cleanly
    } finally {
      runCatching { upstream?.close() }
      runCatching { client.close() }
      activeConnections.decrementAndGet()
      publishStats()
    }
  }

  private fun connectUpstream(host: String, port: Int): Socket {
    val socket = Socket()
    socket.tcpNoDelay = true
    socket.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS)
    return socket
  }

  private fun relayBidirectional(
    clientIn: InputStream,
    clientOut: OutputStream,
    upstreamIn: InputStream,
    upstreamOut: OutputStream,
  ) {
    val t1 =
      Thread {
        pipe(clientIn, upstreamOut)
      }.apply {
        isDaemon = true
        start()
      }
    pipe(upstreamIn, clientOut)
    runCatching { t1.join(1500L) }
  }

  private fun pipe(input: InputStream, output: OutputStream) {
    val buffer = ByteArray(BUFFER_SIZE)
    try {
      while (true) {
        val read = input.read(buffer)
        if (read <= 0) break
        output.write(buffer, 0, read)
        output.flush()
        bytesTransferred.addAndGet(read.toLong())
        publishStats()
      }
    } catch (_: Exception) {
      // Stream closed
    }
  }

  private fun readHeaders(input: InputStream): ByteArray? {
    val out = ArrayList<Byte>(512)
    var state = 0
    while (out.size < 32 * 1024) {
      val b = input.read()
      if (b == -1) return null
      out.add(b.toByte())
      state =
        when (state) {
          0 -> if (b == '\r'.code) 1 else 0
          1 -> if (b == '\n'.code) 2 else if (b == '\r'.code) 1 else 0
          2 -> if (b == '\r'.code) 3 else 0
          3 -> if (b == '\n'.code) return out.toByteArray() else if (b == '\r'.code) 1 else 0
          else -> 0
        }
    }
    return null
  }

  private fun parseHostPort(authority: String, defaultPort: Int): Pair<String, Int>? {
    if (authority.isBlank()) return null
    return if (authority.startsWith("[")) {
      val close = authority.indexOf(']')
      if (close == -1) return null
      val host = authority.substring(1, close)
      val port =
        if (close + 1 < authority.length && authority[close + 1] == ':') {
          authority.substring(close + 2).toIntOrNull() ?: defaultPort
        } else defaultPort
      host to port
    } else {
      val idx = authority.lastIndexOf(':')
      if (idx > 0) {
        val host = authority.substring(0, idx)
        val port = authority.substring(idx + 1).toIntOrNull() ?: defaultPort
        host to port
      } else {
        authority to defaultPort
      }
    }
  }

  private fun parseHttpTarget(target: String, lines: List<String>): Triple<String, Int, String>? {
    return if (target.startsWith("http://", ignoreCase = true)) {
      val uri = runCatching { URI(target) }.getOrNull() ?: return null
      val host = uri.host ?: return null
      val port = if (uri.port > 0) uri.port else 80
      val rawPath =
        buildString {
          append(if (uri.rawPath.isNullOrEmpty()) "/" else uri.rawPath)
          if (!uri.rawQuery.isNullOrEmpty()) {
            append('?').append(uri.rawQuery)
          }
        }
      Triple(host, port, rawPath)
    } else {
      val hostHeader =
        lines.drop(1).firstOrNull { it.startsWith("Host:", ignoreCase = true) }
          ?.substringAfter(':')
          ?.trim()
          ?: return null
      val (host, port) = parseHostPort(hostHeader, 80) ?: return null
      Triple(host, port, target)
    }
  }

  private fun buildForwardRequest(
    method: String,
    path: String,
    version: String,
    lines: List<String>,
  ): String {
    val sb = StringBuilder()
    sb.append(method).append(' ').append(path).append(' ').append(version).append("\r\n")
    for (line in lines.drop(1)) {
      if (line.isBlank()) continue
      if (line.startsWith("Proxy-Connection:", ignoreCase = true)) continue
      if (line.startsWith("Proxy-Authorization:", ignoreCase = true)) continue
      sb.append(line).append("\r\n")
    }
    sb.append("Connection: close\r\n\r\n")
    return sb.toString()
  }
}
