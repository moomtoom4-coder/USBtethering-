package com.example.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppTab
import com.example.data.AppThemeMode
import com.example.data.LogEventType
import com.example.data.SystemTetherIntents
import com.example.data.TetherLogEvent
import com.example.data.TetherPreferences
import com.example.data.TetherStatus
import com.example.data.TetherUiState
import com.example.data.UsbNetworkMonitor
import com.example.proxy.LocalUsbProxyServer
import com.example.service.UsbMonitorService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TetherViewModel(application: Application) : AndroidViewModel(application) {

  private val appContext = application.applicationContext
  private val prefs = TetherPreferences(appContext)
  private val monitor = UsbNetworkMonitor(appContext)

  private val _uiState =
    MutableStateFlow(
      TetherUiState(
        language = prefs.language,
        themeMode = prefs.themeMode,
        isMonitorEnabled = prefs.isMonitorEnabled,
        isMonitorRunning = UsbMonitorService.isRunning.value,
        vibrateOnPlugIn = prefs.vibrateOnPlugIn,
        deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
        osVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        logs = prefs.loadLogs(),
      )
    )
  val uiState: StateFlow<TetherUiState> = _uiState.asStateFlow()

  private var prevUsbConnected: Boolean? = null
  private var prevTetherActive: Boolean? = null
  private var receiverRegistered = false

  private val liveReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        val usbOverride =
          if (intent.action == UsbNetworkMonitor.ACTION_USB_STATE) intent else null
        refreshTelemetry(usbOverride = usbOverride)
      }
    }

  init {
    registerDynamicReceivers()
    refreshTelemetry()
    startServiceObservation()
    startProxyObservation()
    startPollingLoop()
  }

  private fun startServiceObservation() {
    viewModelScope.launch {
      UsbMonitorService.isRunning.collect { running ->
        _uiState.update { it.copy(isMonitorRunning = running) }
      }
    }
  }

  private fun startProxyObservation() {
    viewModelScope.launch {
      LocalUsbProxyServer.state.collect { proxy ->
        _uiState.update {
          it.copy(
            isProxyRunning = proxy.isRunning,
            proxyPort = proxy.port,
            proxyConnections = proxy.activeConnections,
            proxyRequests = proxy.totalRequests,
            proxyBytes = proxy.bytesTransferred,
            proxyError = proxy.errorMessage,
          )
        }
      }
    }
  }

  private fun startPollingLoop() {
    viewModelScope.launch(Dispatchers.Default) {
      while (isActive) {
        delay(1200L)
        refreshTelemetry()
      }
    }
  }

  private fun registerDynamicReceivers() {
    if (receiverRegistered) return
    val filter =
      IntentFilter().apply {
        addAction(UsbNetworkMonitor.ACTION_USB_STATE)
        addAction(Intent.ACTION_POWER_CONNECTED)
        addAction(Intent.ACTION_POWER_DISCONNECTED)
        addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
        addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        addAction(Intent.ACTION_BATTERY_CHANGED)
      }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.registerReceiver(
        appContext,
        liveReceiver,
        filter,
        ContextCompat.RECEIVER_NOT_EXPORTED,
      )
    } else {
      appContext.registerReceiver(liveReceiver, filter)
    }
    receiverRegistered = true
  }

  fun refreshTelemetry(usbOverride: Intent? = null, showFeedback: Boolean = false) {
    val usb = monitor.readUsbHardwareState(usbOverride)
    val net = monitor.readNetworkSnapshot()
    val traffic = monitor.sampleTraffic()
    val status = monitor.computeStatus(usb, net)
    val tetherActive = status == TetherStatus.USB_TETHERING_ACTIVE

    val oldUsb = prevUsbConnected
    val oldTether = prevTetherActive
    if (oldUsb != null && oldUsb != usb.isUsbConnected) {
      appendLog(
        if (usb.isUsbConnected) LogEventType.USB_CONNECTED else LogEventType.USB_DISCONNECTED,
        if (usb.isUsbConnected) usb.powerSourceLabel else "",
      )
    }
    if (oldTether != null && oldTether != tetherActive) {
      appendLog(
        if (tetherActive) LogEventType.TETHER_ACTIVE else LogEventType.TETHER_STOPPED,
        net.activeTetherInterface.orEmpty(),
      )
    }
    prevUsbConnected = usb.isUsbConnected
    prevTetherActive = tetherActive

    val freshLogs = prefs.loadLogs()

    _uiState.update { state ->
      state.copy(
        status = status,
        usbState = usb,
        network = net,
        traffic = traffic,
        logs = freshLogs,
        lastUpdatedMillis = System.currentTimeMillis(),
        messageKey = if (showFeedback) MSG_REFRESHED else state.messageKey,
        messageNonce = if (showFeedback) state.messageNonce + 1L else state.messageNonce,
      )
    }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun toggleLanguage() {
    val next =
      if (_uiState.value.language == AppLanguage.KHMER) AppLanguage.ENGLISH else AppLanguage.KHMER
    setLanguage(next)
  }

  fun setLanguage(language: AppLanguage) {
    prefs.language = language
    _uiState.update { it.copy(language = language) }
  }

  fun setThemeMode(mode: AppThemeMode) {
    prefs.themeMode = mode
    _uiState.update { it.copy(themeMode = mode) }
  }

  fun setVibrateOnPlugIn(enabled: Boolean) {
    prefs.vibrateOnPlugIn = enabled
    _uiState.update { it.copy(vibrateOnPlugIn = enabled) }
  }

  fun openTetherSettings() {
    val ok = SystemTetherIntents.openTetherSettings(appContext)
    if (ok) appendLog(LogEventType.SETTINGS_OPENED)
    emitMessage(if (ok) MSG_SETTINGS_OPENED else MSG_SETTINGS_FAILED)
  }

  fun openHotspotSettings() {
    val ok = SystemTetherIntents.openHotspotSettings(appContext)
    if (ok) appendLog(LogEventType.SETTINGS_OPENED, "Hotspot")
    emitMessage(if (ok) MSG_SETTINGS_OPENED else MSG_SETTINGS_FAILED)
  }

  fun openDeveloperOptions() {
    val ok = SystemTetherIntents.openDeveloperOptions(appContext)
    if (ok) appendLog(LogEventType.DEV_OPTIONS_OPENED)
    emitMessage(if (ok) MSG_SETTINGS_OPENED else MSG_SETTINGS_FAILED)
  }

  fun openAboutTablet() {
    val ok = SystemTetherIntents.openAboutTablet(appContext)
    emitMessage(if (ok) MSG_SETTINGS_OPENED else MSG_SETTINGS_FAILED)
  }

  fun openNotificationSettings() {
    val ok = SystemTetherIntents.openAppNotificationSettings(appContext)
    emitMessage(if (ok) MSG_SETTINGS_OPENED else MSG_SETTINGS_FAILED)
  }

  fun openBatterySettings() {
    val ok = SystemTetherIntents.openBatteryOptimizationSettings(appContext)
    emitMessage(if (ok) MSG_SETTINGS_OPENED else MSG_SETTINGS_FAILED)
  }

  fun toggleProxy(enable: Boolean) {
    if (enable) {
      val started = LocalUsbProxyServer.start(LocalUsbProxyServer.DEFAULT_PORT)
      if (started) {
        appendLog(LogEventType.PROXY_STARTED, "127.0.0.1:${LocalUsbProxyServer.DEFAULT_PORT}")
        emitMessage(MSG_PROXY_STARTED)
      } else {
        emitMessage(MSG_PROXY_FAILED)
      }
    } else {
      LocalUsbProxyServer.stop()
      appendLog(LogEventType.PROXY_STOPPED)
      emitMessage(MSG_PROXY_STOPPED)
    }
  }

  fun notifyCommandCopied() {
    emitMessage(MSG_COMMAND_COPIED)
  }

  fun enableMonitorService() {
    val ok = UsbMonitorService.start(appContext)
    if (ok) {
      prefs.isMonitorEnabled = true
      appendLog(LogEventType.MONITOR_STARTED)
      _uiState.update { it.copy(isMonitorEnabled = true, isMonitorRunning = true) }
      emitMessage(MSG_MONITOR_STARTED)
    } else {
      prefs.isMonitorEnabled = false
      _uiState.update { it.copy(isMonitorEnabled = false, isMonitorRunning = false) }
      emitMessage(MSG_MONITOR_START_FAILED)
    }
  }

  fun disableMonitorService() {
    UsbMonitorService.stop(appContext)
    prefs.isMonitorEnabled = false
    appendLog(LogEventType.MONITOR_STOPPED)
    _uiState.update { it.copy(isMonitorEnabled = false, isMonitorRunning = false) }
    emitMessage(MSG_MONITOR_STOPPED)
  }

  fun onNotificationPermissionDenied() {
    prefs.isMonitorEnabled = false
    _uiState.update { it.copy(isMonitorEnabled = false) }
    emitMessage(MSG_MONITOR_PERMISSION_DENIED)
  }

  fun resetTrafficSession() {
    monitor.resetTrafficSession()
    appendLog(LogEventType.SESSION_RESET)
    refreshTelemetry()
    emitMessage(MSG_SESSION_RESET)
  }

  fun clearLogs() {
    prefs.clearLogs()
    _uiState.update { it.copy(logs = emptyList()) }
    emitMessage(MSG_LOGS_CLEARED)
  }

  fun consumeMessage() {
    _uiState.update { it.copy(messageKey = null) }
  }

  private fun emitMessage(key: String) {
    _uiState.update { it.copy(messageKey = key, messageNonce = it.messageNonce + 1L) }
  }

  private fun appendLog(type: LogEventType, detail: String = "") {
    val current = prefs.loadLogs()
    val newEvent =
      TetherLogEvent(
        id = System.nanoTime(),
        timestampMillis = System.currentTimeMillis(),
        type = type,
        detail = detail,
      )
    val updated = listOf(newEvent) + current
    prefs.saveLogs(updated)
    _uiState.update { it.copy(logs = updated.take(80)) }
  }

  override fun onCleared() {
    if (receiverRegistered) {
      runCatching { appContext.unregisterReceiver(liveReceiver) }
      receiverRegistered = false
    }
    super.onCleared()
  }

  companion object {
    const val MSG_SETTINGS_OPENED = "settings_opened"
    const val MSG_SETTINGS_FAILED = "settings_failed"
    const val MSG_MONITOR_STARTED = "monitor_started"
    const val MSG_MONITOR_STOPPED = "monitor_stopped"
    const val MSG_MONITOR_PERMISSION_DENIED = "monitor_permission_denied"
    const val MSG_MONITOR_START_FAILED = "monitor_start_failed"
    const val MSG_SESSION_RESET = "session_reset"
    const val MSG_LOGS_CLEARED = "logs_cleared"
    const val MSG_REFRESHED = "refreshed"
    const val MSG_PROXY_STARTED = "proxy_started"
    const val MSG_PROXY_STOPPED = "proxy_stopped"
    const val MSG_PROXY_FAILED = "proxy_failed"
    const val MSG_COMMAND_COPIED = "command_copied"
  }
}
