package com.example.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbManager
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.SystemClock
import java.net.Inet4Address
import java.net.Inet6Address

/**
 * Collects real-time USB hardware flags, active network interfaces, connectivity transport,
 * and TrafficStats throughput without mock data.
 */
class UsbNetworkMonitor(private val context: Context) {

  private var baseTxBytes: Long = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
  private var baseRxBytes: Long = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
  private var lastTxBytes: Long = baseTxBytes
  private var lastRxBytes: Long = baseRxBytes
  private var lastSampleElapsedMs: Long = SystemClock.elapsedRealtime()
  private val speedHistory = ArrayDeque<SpeedSample>(MAX_HISTORY)

  fun readUsbHardwareState(overrideUsbIntent: Intent? = null): UsbHardwareState {
    val usbStateIntent =
      overrideUsbIntent
        ?: runCatching {
            context.registerReceiver(null, IntentFilter(ACTION_USB_STATE))
          }
          .getOrNull()

    val batteryIntent =
      runCatching { context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) }
        .getOrNull()

    val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
    val isUsbPower = plugged == BatteryManager.BATTERY_PLUGGED_USB
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val percent = if (level >= 0 && scale > 0) (level * 100) / scale else -1
    val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging =
      status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL

    val powerSource =
      when (plugged) {
        BatteryManager.BATTERY_PLUGGED_USB -> "USB"
        BatteryManager.BATTERY_PLUGGED_AC -> "AC"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
        else -> "Battery"
      }

    val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
    val hostDevices =
      runCatching { usbManager?.deviceList?.values?.toList().orEmpty() }.getOrDefault(emptyList())
    val deviceNames =
      hostDevices.mapNotNull { device ->
        device.productName?.takeIf { it.isNotBlank() }
          ?: device.manufacturerName?.takeIf { it.isNotBlank() }
          ?: device.deviceName
      }

    val connected = usbStateIntent?.getBooleanExtra(EXTRA_CONNECTED, false) == true
    val configured = usbStateIntent?.getBooleanExtra(EXTRA_CONFIGURED, false) == true
    val hostConnected =
      usbStateIntent?.getBooleanExtra(EXTRA_HOST_CONNECTED, false) == true || hostDevices.isNotEmpty()
    val rndis = usbStateIntent?.getBooleanExtra(EXTRA_RNDIS, false) == true
    val ncm = usbStateIntent?.getBooleanExtra(EXTRA_NCM, false) == true
    val mtp = usbStateIntent?.getBooleanExtra(EXTRA_MTP, false) == true
    val ptp = usbStateIntent?.getBooleanExtra(EXTRA_PTP, false) == true
    val adb = usbStateIntent?.getBooleanExtra(EXTRA_ADB, false) == true

    return UsbHardwareState(
      isUsbConnected = connected || isUsbPower,
      isUsbConfigured = configured,
      isUsbPowerConnected = isUsbPower,
      isHostConnected = hostConnected,
      isRndisActive = rndis,
      isNcmActive = ncm,
      isMtpActive = mtp,
      isPtpActive = ptp,
      isAdbActive = adb,
      attachedHostDevices = hostDevices.size,
      attachedDeviceNames = deviceNames,
      batteryPercent = percent,
      isCharging = isCharging,
      powerSourceLabel = powerSource,
    )
  }

  fun readNetworkSnapshot(): NetworkSnapshot {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val activeNetwork = cm?.activeNetwork
    val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }

    val transport =
      when {
        caps == null -> UpstreamTransport.NONE
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> UpstreamTransport.WIFI
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> UpstreamTransport.CELLULAR
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> UpstreamTransport.ETHERNET
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> UpstreamTransport.VPN
        caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> UpstreamTransport.BLUETOOTH
        else -> UpstreamTransport.NONE
      }

    val isValidated =
      caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true ||
        caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

    val downstreamMbps = ((caps?.linkDownstreamBandwidthKbps ?: 0) / 1000).coerceAtLeast(0)
    val upstreamMbps = ((caps?.linkUpstreamBandwidthKbps ?: 0) / 1000).coerceAtLeast(0)

    val wifiLinkSpeed =
      if (transport == UpstreamTransport.WIFI) {
        runCatching {
            val wm =
              context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            @Suppress("DEPRECATION")
            val speed = wm?.connectionInfo?.linkSpeed ?: -1
            if (speed > 0) speed else -1
          }
          .getOrDefault(-1)
      } else {
        -1
      }

    val interfaces = readInterfaces(cm)
    val activeUsbTether =
      interfaces.firstOrNull {
        it.isUp &&
          it.tetherKind == KIND_USB &&
          (it.ipv4Addresses.isNotEmpty() || it.ipv6Addresses.isNotEmpty())
      } ?: interfaces.firstOrNull { it.isUp && it.tetherKind == KIND_USB }

    val btActive = interfaces.any { it.isUp && it.tetherKind == KIND_BT }
    val hotspotActive = interfaces.any { it.isUp && it.tetherKind == KIND_AP }

    return NetworkSnapshot(
      upstreamTransport = transport,
      isInternetValidated = isValidated,
      downstreamMbps = downstreamMbps,
      upstreamMbps = upstreamMbps,
      wifiLinkSpeedMbps = wifiLinkSpeed,
      activeTetherInterface = activeUsbTether?.name,
      activeTetherIp = activeUsbTether?.ipv4Addresses?.firstOrNull(),
      isBtTetherActive = btActive,
      isHotspotInterfaceActive = hotspotActive,
      interfaces = interfaces,
    )
  }

  fun sampleTraffic(): TrafficSnapshot {
    val now = SystemClock.elapsedRealtime()
    val tx = TrafficStats.getTotalTxBytes()
    val rx = TrafficStats.getTotalRxBytes()

    if (tx == TrafficStats.UNSUPPORTED.toLong() || rx == TrafficStats.UNSUPPORTED.toLong()) {
      return TrafficSnapshot(history = speedHistory.toList())
    }

    val safeTx = tx.coerceAtLeast(0L)
    val safeRx = rx.coerceAtLeast(0L)

    if (safeTx < baseTxBytes || safeRx < baseRxBytes) {
      baseTxBytes = safeTx
      baseRxBytes = safeRx
      lastTxBytes = safeTx
      lastRxBytes = safeRx
    }

    val dtMs = (now - lastSampleElapsedMs).coerceAtLeast(1L)
    val txRate =
      if (safeTx >= lastTxBytes && dtMs >= 250L) {
        ((safeTx - lastTxBytes) * 1000L) / dtMs
      } else {
        speedHistory.lastOrNull()?.txBytesPerSec ?: 0L
      }
    val rxRate =
      if (safeRx >= lastRxBytes && dtMs >= 250L) {
        ((safeRx - lastRxBytes) * 1000L) / dtMs
      } else {
        speedHistory.lastOrNull()?.rxBytesPerSec ?: 0L
      }

    if (dtMs >= 250L) {
      lastTxBytes = safeTx
      lastRxBytes = safeRx
      lastSampleElapsedMs = now
      if (speedHistory.size >= MAX_HISTORY) {
        speedHistory.removeFirst()
      }
      speedHistory.addLast(SpeedSample(txBytesPerSec = txRate, rxBytesPerSec = rxRate))
    }

    return TrafficSnapshot(
      sessionTxBytes = (safeTx - baseTxBytes).coerceAtLeast(0L),
      sessionRxBytes = (safeRx - baseRxBytes).coerceAtLeast(0L),
      txBytesPerSec = txRate,
      rxBytesPerSec = rxRate,
      history = speedHistory.toList(),
    )
  }

  fun resetTrafficSession() {
    val tx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
    val rx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
    baseTxBytes = tx
    baseRxBytes = rx
    lastTxBytes = tx
    lastRxBytes = rx
    lastSampleElapsedMs = SystemClock.elapsedRealtime()
    speedHistory.clear()
  }

  fun computeStatus(usb: UsbHardwareState, net: NetworkSnapshot): TetherStatus {
    val usbTetherIfaceUp = net.activeTetherInterface != null
    return when {
      usb.isRndisActive || usb.isNcmActive || usbTetherIfaceUp -> TetherStatus.USB_TETHERING_ACTIVE
      net.isBtTetherActive && !usb.isUsbConnected -> TetherStatus.BT_TETHERING_ACTIVE
      usb.isUsbConnected && net.upstreamTransport == UpstreamTransport.NONE -> TetherStatus.NO_INTERNET
      usb.isUsbConnected -> TetherStatus.USB_READY
      else -> TetherStatus.DISCONNECTED
    }
  }

  private fun readInterfaces(cm: ConnectivityManager?): List<NetworkInterfaceInfo> {
    val byName = linkedMapOf<String, NetworkInterfaceInfo>()

    // 1. Read active & other networks via ConnectivityManager.LinkProperties (no raw sockets)
    if (cm != null) {
      val activeLp: LinkProperties? =
        runCatching { cm.activeNetwork?.let { cm.getLinkProperties(it) } }.getOrNull()
      if (activeLp != null) {
        addFromLinkProperties(activeLp, byName)
      }

      @Suppress("DEPRECATION")
      val allNetworks = runCatching { cm.allNetworks }.getOrNull().orEmpty()
      for (network in allNetworks) {
        val lp = runCatching { cm.getLinkProperties(network) }.getOrNull() ?: continue
        if (lp.interfaceName !in byName) {
          addFromLinkProperties(lp, byName)
        }
      }
    }

    // 2. Read tethered interface names directly from system sticky TETHER_STATE_CHANGED broadcast
    val tetherIntent =
      runCatching {
          context.registerReceiver(null, IntentFilter(ACTION_TETHER_STATE_CHANGED))
        }
        .getOrNull()
    val tetheredIfaces =
      tetherIntent?.getStringArrayListExtra(EXTRA_ACTIVE_TETHER).orEmpty()
    for (iface in tetheredIfaces) {
      val (isTether, kind) = classifyInterface(iface)
      val existing = byName[iface]
      byName[iface] =
        NetworkInterfaceInfo(
          name = iface,
          isUp = true,
          isLoopback = false,
          isTetherInterface = true,
          tetherKind = kind.ifEmpty { KIND_USB },
          ipv4Addresses = existing?.ipv4Addresses.orEmpty(),
          ipv6Addresses = existing?.ipv6Addresses.orEmpty(),
          mtu = existing?.mtu ?: 0,
        )
    }

    return byName.values.sortedWith(
      compareByDescending<NetworkInterfaceInfo> { it.isTetherInterface }
        .thenByDescending { it.isUp }
        .thenBy { it.name }
    )
  }

  private fun addFromLinkProperties(
    lp: LinkProperties,
    target: MutableMap<String, NetworkInterfaceInfo>,
  ) {
    val name = lp.interfaceName ?: return
    val ipv4 = mutableListOf<String>()
    val ipv6 = mutableListOf<String>()
    for (linkAddr in lp.linkAddresses) {
      val addr = linkAddr.address ?: continue
      val host = addr.hostAddress?.substringBefore('%') ?: continue
      if (addr is Inet4Address) ipv4.add(host)
      else if (addr is Inet6Address && !addr.isLinkLocalAddress) ipv6.add(host)
    }
    val (isTether, kind) = classifyInterface(name)
    target[name] =
      NetworkInterfaceInfo(
        name = name,
        isUp = true,
        isLoopback = false,
        isTetherInterface = isTether,
        tetherKind = kind,
        ipv4Addresses = ipv4,
        ipv6Addresses = ipv6,
        mtu = lp.mtu.coerceAtLeast(0),
      )
  }

  private fun classifyInterface(name: String): Pair<Boolean, String> {
    val lower = name.lowercase()
    return when {
      lower.startsWith("rndis") || lower.startsWith("usb") || lower.startsWith("ncm") ->
        true to KIND_USB
      lower.startsWith("bt-pan") || lower.startsWith("bnep") -> true to KIND_BT
      lower.startsWith("ap") || lower.startsWith("swlan") || lower.startsWith("softap") ->
        true to KIND_AP
      else -> false to ""
    }
  }

  companion object {
    const val ACTION_USB_STATE = "android.hardware.usb.action.USB_STATE"
    const val ACTION_TETHER_STATE_CHANGED = "android.net.conn.TETHER_STATE_CHANGED"
    const val EXTRA_ACTIVE_TETHER = "tetherArray"
    const val EXTRA_CONNECTED = "connected"
    const val EXTRA_CONFIGURED = "configured"
    const val EXTRA_HOST_CONNECTED = "host_connected"
    const val EXTRA_RNDIS = "rndis"
    const val EXTRA_NCM = "ncm"
    const val EXTRA_MTP = "mtp"
    const val EXTRA_PTP = "ptp"
    const val EXTRA_ADB = "adb"

    const val KIND_USB = "USB"
    const val KIND_BT = "BT"
    const val KIND_AP = "AP"

    private const val MAX_HISTORY = 30
  }
}
