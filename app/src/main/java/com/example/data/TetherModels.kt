package com.example.data

enum class AppLanguage(val code: String, val label: String) {
  KHMER("km", "ខ្មែរ"),
  ENGLISH("en", "EN"),
}

enum class AppThemeMode(val id: String) {
  DARK("dark"),
  LIGHT("light"),
  SYSTEM("system"),
}

enum class AppTab {
  CONTROL,
  NETWORK,
  GUIDE,
  ACTIVITY,
}

enum class TetherStatus {
  DISCONNECTED,
  USB_READY,
  USB_TETHERING_ACTIVE,
  BT_TETHERING_ACTIVE,
  NO_INTERNET,
}

enum class UpstreamTransport {
  WIFI,
  CELLULAR,
  ETHERNET,
  VPN,
  BLUETOOTH,
  NONE,
}

data class UsbHardwareState(
  val isUsbConnected: Boolean = false,
  val isUsbConfigured: Boolean = false,
  val isUsbPowerConnected: Boolean = false,
  val isHostConnected: Boolean = false,
  val isRndisActive: Boolean = false,
  val isNcmActive: Boolean = false,
  val isMtpActive: Boolean = false,
  val isPtpActive: Boolean = false,
  val isAdbActive: Boolean = false,
  val attachedHostDevices: Int = 0,
  val attachedDeviceNames: List<String> = emptyList(),
  val batteryPercent: Int = -1,
  val isCharging: Boolean = false,
  val powerSourceLabel: String = "Battery",
)

data class NetworkInterfaceInfo(
  val name: String,
  val isUp: Boolean,
  val isLoopback: Boolean,
  val isTetherInterface: Boolean,
  val tetherKind: String = "",
  val ipv4Addresses: List<String> = emptyList(),
  val ipv6Addresses: List<String> = emptyList(),
  val mtu: Int = 0,
)

data class SpeedSample(
  val txBytesPerSec: Long,
  val rxBytesPerSec: Long,
)

data class TrafficSnapshot(
  val sessionTxBytes: Long = 0L,
  val sessionRxBytes: Long = 0L,
  val txBytesPerSec: Long = 0L,
  val rxBytesPerSec: Long = 0L,
  val history: List<SpeedSample> = emptyList(),
)

data class NetworkSnapshot(
  val upstreamTransport: UpstreamTransport = UpstreamTransport.NONE,
  val isInternetValidated: Boolean = false,
  val downstreamMbps: Int = 0,
  val upstreamMbps: Int = 0,
  val wifiLinkSpeedMbps: Int = -1,
  val activeTetherInterface: String? = null,
  val activeTetherIp: String? = null,
  val isBtTetherActive: Boolean = false,
  val isHotspotInterfaceActive: Boolean = false,
  val interfaces: List<NetworkInterfaceInfo> = emptyList(),
)

enum class LogEventType(val id: String) {
  USB_CONNECTED("usb_connected"),
  USB_DISCONNECTED("usb_disconnected"),
  TETHER_ACTIVE("tether_active"),
  TETHER_STOPPED("tether_stopped"),
  PROXY_STARTED("proxy_started"),
  PROXY_STOPPED("proxy_stopped"),
  SETTINGS_OPENED("settings_opened"),
  DEV_OPTIONS_OPENED("dev_options_opened"),
  MONITOR_STARTED("monitor_started"),
  MONITOR_STOPPED("monitor_stopped"),
  SESSION_RESET("session_reset"),
}

data class TetherLogEvent(
  val id: Long,
  val timestampMillis: Long,
  val type: LogEventType,
  val detail: String = "",
)

data class TetherUiState(
  val selectedTab: AppTab = AppTab.CONTROL,
  val language: AppLanguage = AppLanguage.KHMER,
  val themeMode: AppThemeMode = AppThemeMode.DARK,
  val status: TetherStatus = TetherStatus.DISCONNECTED,
  val usbState: UsbHardwareState = UsbHardwareState(),
  val network: NetworkSnapshot = NetworkSnapshot(),
  val traffic: TrafficSnapshot = TrafficSnapshot(),
  val isProxyRunning: Boolean = false,
  val proxyPort: Int = 8080,
  val proxyConnections: Int = 0,
  val proxyRequests: Long = 0L,
  val proxyBytes: Long = 0L,
  val proxyError: String? = null,
  val isMonitorEnabled: Boolean = false,
  val isMonitorRunning: Boolean = false,
  val vibrateOnPlugIn: Boolean = true,
  val deviceModel: String = "",
  val osVersion: String = "",
  val logs: List<TetherLogEvent> = emptyList(),
  val lastUpdatedMillis: Long = 0L,
  val messageKey: String? = null,
  val messageNonce: Long = 0L,
)
