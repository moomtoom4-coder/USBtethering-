package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.LogEventType
import com.example.data.SystemTetherIntents
import com.example.data.TetherLogEvent
import com.example.data.TetherPreferences
import com.example.data.TetherStatus
import com.example.data.UsbNetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Foreground service that watches for USB cable connection and tethering interface changes,
 * posting a one-tap notification to open USB Tethering settings on Huawei MatePad 11 SE.
 */
class UsbMonitorService : Service() {

  private lateinit var monitor: UsbNetworkMonitor
  private lateinit var prefs: TetherPreferences
  private var lastUsbConnected: Boolean = false
  private var lastTetherActive: Boolean = false
  private var isReceiverRegistered: Boolean = false

  private val usbReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val usbOverride = if (action == UsbNetworkMonitor.ACTION_USB_STATE) intent else null
        evaluateState(usbOverride)
      }
    }

  override fun onCreate() {
    super.onCreate()
    monitor = UsbNetworkMonitor(this)
    prefs = TetherPreferences(this)
    createNotificationChannels()
    registerUsbReceiver()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) {
      prefs.isMonitorEnabled = false
      appendLog(LogEventType.MONITOR_STOPPED)
      stopSelf()
      return START_NOT_STICKY
    }

    val notification = buildMonitorNotification(TetherStatus.DISCONNECTED)
    val started = startForegroundSafely(notification)
    if (!started) {
      _isRunning.value = false
      stopSelf()
      return START_NOT_STICKY
    }

    _isRunning.value = true
    evaluateState(null, emitLogs = false)
    return START_STICKY
  }

  override fun onDestroy() {
    unregisterUsbReceiver()
    _isRunning.value = false
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  private fun startForegroundSafely(notification: Notification): Boolean {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        startForeground(
          NOTIFICATION_ID_MONITOR,
          notification,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE,
        )
      } else {
        startForeground(NOTIFICATION_ID_MONITOR, notification)
      }
      true
    } catch (_: Exception) {
      false
    }
  }

  private fun registerUsbReceiver() {
    if (isReceiverRegistered) return
    val filter =
      IntentFilter().apply {
        addAction(UsbNetworkMonitor.ACTION_USB_STATE)
        addAction(Intent.ACTION_POWER_CONNECTED)
        addAction(Intent.ACTION_POWER_DISCONNECTED)
        addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
        addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
      }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.registerReceiver(this, usbReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    } else {
      registerReceiver(usbReceiver, filter)
    }
    isReceiverRegistered = true
  }

  private fun unregisterUsbReceiver() {
    if (!isReceiverRegistered) return
    runCatching { unregisterReceiver(usbReceiver) }
    isReceiverRegistered = false
  }

  private fun evaluateState(usbOverride: Intent?, emitLogs: Boolean = true) {
    val usb = monitor.readUsbHardwareState(usbOverride)
    val net = monitor.readNetworkSnapshot()
    val status = monitor.computeStatus(usb, net)
    val tetherActive = status == TetherStatus.USB_TETHERING_ACTIVE

    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.notify(NOTIFICATION_ID_MONITOR, buildMonitorNotification(status))

    if (emitLogs) {
      if (usb.isUsbConnected && !lastUsbConnected) {
        appendLog(LogEventType.USB_CONNECTED, usb.powerSourceLabel)
        if (!tetherActive) {
          postPlugInAlert()
          if (prefs.vibrateOnPlugIn) {
            triggerShortVibrate()
          }
        }
      } else if (!usb.isUsbConnected && lastUsbConnected) {
        appendLog(LogEventType.USB_DISCONNECTED)
        nm.cancel(NOTIFICATION_ID_ALERT)
      }

      if (tetherActive && !lastTetherActive) {
        appendLog(LogEventType.TETHER_ACTIVE, net.activeTetherInterface.orEmpty())
        nm.cancel(NOTIFICATION_ID_ALERT)
      } else if (!tetherActive && lastTetherActive) {
        appendLog(LogEventType.TETHER_STOPPED)
      }
    }

    lastUsbConnected = usb.isUsbConnected
    lastTetherActive = tetherActive
  }

  private fun buildMonitorNotification(status: TetherStatus): Notification {
    val openAppIntent =
      PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val openSettingsIntent =
      PendingIntent.getActivity(
        this,
        1,
        SystemTetherIntents.buildTetherSettingsIntent(this),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val stopIntent =
      PendingIntent.getService(
        this,
        2,
        Intent(this, UsbMonitorService::class.java).setAction(ACTION_STOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val bodyText =
      when (status) {
        TetherStatus.USB_TETHERING_ACTIVE -> getString(R.string.notification_monitor_tethering_active)
        TetherStatus.USB_READY,
        TetherStatus.NO_INTERNET -> getString(R.string.notification_monitor_usb_ready)
        else -> getString(R.string.notification_monitor_waiting)
      }

    return NotificationCompat.Builder(this, CHANNEL_MONITOR)
      .setSmallIcon(R.drawable.ic_tile_usb_tether)
      .setContentTitle(getString(R.string.notification_monitor_title))
      .setContentText(bodyText)
      .setOngoing(true)
      .setOnlyAlertOnce(true)
      .setContentIntent(openAppIntent)
      .addAction(0, getString(R.string.notification_action_open_settings), openSettingsIntent)
      .addAction(0, getString(R.string.notification_action_stop), stopIntent)
      .build()
  }

  private fun postPlugInAlert() {
    val openSettingsIntent =
      PendingIntent.getActivity(
        this,
        3,
        SystemTetherIntents.buildTetherSettingsIntent(this),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val alert =
      NotificationCompat.Builder(this, CHANNEL_ALERT)
        .setSmallIcon(R.drawable.ic_tile_usb_tether)
        .setContentTitle(getString(R.string.app_name))
        .setContentText(getString(R.string.notification_monitor_usb_ready))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(openSettingsIntent)
        .addAction(0, getString(R.string.notification_action_open_settings), openSettingsIntent)
        .build()

    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.notify(NOTIFICATION_ID_ALERT, alert)
  }

  private fun triggerShortVibrate() {
    runCatching {
      val vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
          vm.defaultVibrator
        } else {
          @Suppress("DEPRECATION") getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(80L, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION") vibrator.vibrate(80L)
      }
    }
  }

  private fun createNotificationChannels() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val monitorChannel =
      NotificationChannel(
          CHANNEL_MONITOR,
          getString(R.string.notification_channel_monitor_name),
          NotificationManager.IMPORTANCE_LOW,
        )
        .apply { description = getString(R.string.notification_channel_monitor_desc) }
    val alertChannel =
      NotificationChannel(
          CHANNEL_ALERT,
          getString(R.string.notification_channel_alert_name),
          NotificationManager.IMPORTANCE_HIGH,
        )
        .apply { description = getString(R.string.notification_channel_alert_desc) }
    nm.createNotificationChannel(monitorChannel)
    nm.createNotificationChannel(alertChannel)
  }

  private fun appendLog(type: LogEventType, detail: String = "") {
    val existing = prefs.loadLogs()
    val event =
      TetherLogEvent(
        id = System.currentTimeMillis(),
        timestampMillis = System.currentTimeMillis(),
        type = type,
        detail = detail,
      )
    prefs.saveLogs(listOf(event) + existing)
  }

  companion object {
    private const val CHANNEL_MONITOR = "usb_monitor_channel"
    private const val CHANNEL_ALERT = "usb_alert_channel"
    private const val NOTIFICATION_ID_MONITOR = 1001
    private const val NOTIFICATION_ID_ALERT = 1002
    const val ACTION_STOP = "com.example.action.STOP_USB_MONITOR"

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    fun start(context: Context): Boolean {
      return try {
        val intent = Intent(context, UsbMonitorService::class.java)
        ContextCompat.startForegroundService(context, intent)
        true
      } catch (_: Exception) {
        false
      }
    }

    fun stop(context: Context) {
      runCatching { context.stopService(Intent(context, UsbMonitorService::class.java)) }
      _isRunning.value = false
    }
  }
}
