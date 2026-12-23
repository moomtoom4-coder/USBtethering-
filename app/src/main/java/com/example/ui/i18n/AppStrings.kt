package com.example.ui.i18n

import com.example.data.AppLanguage
import com.example.data.LogEventType
import com.example.data.TetherStatus
import com.example.data.UpstreamTransport

data class AppStrings(
  val appTitle: String,
  val deviceBadge: String,
  val navControl: String,
  val navNetwork: String,
  val navGuide: String,
  val navActivity: String,
  // Status titles & subtitles
  val statusActiveTitle: String,
  val statusActiveSub: String,
  val statusBtActiveTitle: String,
  val statusBtActiveSub: String,
  val statusReadyTitle: String,
  val statusReadySub: String,
  val statusNoNetTitle: String,
  val statusNoNetSub: String,
  val statusWaitingTitle: String,
  val statusWaitingSub: String,
  // Primary CTA
  val openUsbTetherBtn: String,
  val openDevOptionsBtn: String,
  val openHotspotBtn: String,
  val refreshBtn: String,
  val resetSessionBtn: String,
  val clearLogBtn: String,
  // Telemetry labels
  val labelUpstream: String,
  val labelInterface: String,
  val labelSpeed: String,
  val labelDownload: String,
  val labelUpload: String,
  val labelSessionData: String,
  val labelBattery: String,
  val labelPowerSource: String,
  val labelNotAssigned: String,
  val labelNone: String,
  val labelActive: String,
  val labelStandby: String,
  val labelUnplugged: String,
  val labelOff: String,
  val labelOn: String,
  // Mirror Settings panel (matching user's screenshot)
  val sectionTetherControls: String,
  val rowUsbTetherTitle: String,
  val rowUsbTetherDesc: String,
  val rowBtTetherTitle: String,
  val rowBtTetherDesc: String,
  val rowHotspotTitle: String,
  val rowHotspotDesc: String,
  val rowAutoNotifyTitle: String,
  val rowAutoNotifyDesc: String,
  val rowSecurityLabel: String,
  val rowApBandLabel: String,
  val rowNoteTitle: String,
  val rowNoteBody: String,
  // Network screen
  val sectionConnectivity: String,
  val sectionTraffic: String,
  val sectionUsbHardware: String,
  val sectionInterfaces: String,
  val internetValidated: String,
  val internetUnavailable: String,
  val estBandwidth: String,
  val wifiLinkSpeed: String,
  val usbConnectedLabel: String,
  val usbConfiguredLabel: String,
  val usbHostLabel: String,
  val usbModesLabel: String,
  val noInterfacesFound: String,
  val noHostDevices: String,
  val liveTrafficHint: String,
  // Guide screen (Huawei MatePad 11 SE)
  val guideTitle: String,
  val guideSubtitle: String,
  val guideStep1Title: String,
  val guideStep1Body: String,
  val guideStep2Title: String,
  val guideStep2Body: String,
  val guideStep3Title: String,
  val guideStep3Body: String,
  val guideStep4Title: String,
  val guideStep4Body: String,
  val guideStep5Title: String,
  val guideStep5Body: String,
  val shortcutSectionTitle: String,
  val shortcutTether: String,
  val shortcutDevOptions: String,
  val shortcutAboutTablet: String,
  val shortcutNotifications: String,
  val shortcutBattery: String,
  // Activity & Settings screen
  val sectionPreferences: String,
  val prefLanguage: String,
  val prefTheme: String,
  val themeDark: String,
  val themeLight: String,
  val themeSystem: String,
  val prefVibrate: String,
  val prefVibrateDesc: String,
  val sectionDeviceInfo: String,
  val labelModel: String,
  val labelOs: String,
  val sectionEventLog: String,
  val logEmptyTitle: String,
  val logEmptyBody: String,
  // Toast messages
  val msgSettingsOpened: String,
  val msgSettingsFailed: String,
  val msgMonitorStarted: String,
  val msgMonitorStopped: String,
  val msgMonitorPermissionDenied: String,
  val msgMonitorStartFailed: String,
  val msgSessionReset: String,
  val msgLogsCleared: String,
  val msgRefreshed: String,
  val msgUpToDate: String,
  // USB Proxy (for Wi-Fi-only Huawei MatePad SE 11 without native USB tethering)
  val sectionUsbProxy: String,
  val proxyTitle: String,
  val proxySubtitle: String,
  val proxyCmdLabel: String,
  val proxySettingLabel: String,
  val copyBtn: String,
  val proxyActiveBadge: String,
  val proxyStoppedBadge: String,
  val proxyStatsLabel: String,
  val msgProxyStarted: String,
  val msgProxyStopped: String,
  val msgProxyFailed: String,
  val msgCommandCopied: String,
  val wifiOnlyNoticeTitle: String,
  val wifiOnlyNoticeBody: String,
) {
  fun statusTitle(status: TetherStatus): String =
    when (status) {
      TetherStatus.USB_TETHERING_ACTIVE -> statusActiveTitle
      TetherStatus.BT_TETHERING_ACTIVE -> statusBtActiveTitle
      TetherStatus.USB_READY -> statusReadyTitle
      TetherStatus.NO_INTERNET -> statusNoNetTitle
      TetherStatus.DISCONNECTED -> statusWaitingTitle
    }

  fun statusSubtitle(status: TetherStatus): String =
    when (status) {
      TetherStatus.USB_TETHERING_ACTIVE -> statusActiveSub
      TetherStatus.BT_TETHERING_ACTIVE -> statusBtActiveSub
      TetherStatus.USB_READY -> statusReadySub
      TetherStatus.NO_INTERNET -> statusNoNetSub
      TetherStatus.DISCONNECTED -> statusWaitingSub
    }

  fun transportLabel(transport: UpstreamTransport): String =
    when (transport) {
      UpstreamTransport.WIFI -> "Wi-Fi"
      UpstreamTransport.CELLULAR -> "Mobile Data"
      UpstreamTransport.ETHERNET -> "Ethernet"
      UpstreamTransport.VPN -> "VPN"
      UpstreamTransport.BLUETOOTH -> "Bluetooth"
      UpstreamTransport.NONE -> labelNone
    }

  fun logLabel(type: LogEventType): String =
    when (type) {
      LogEventType.USB_CONNECTED ->
        if (this === KhmerStrings) "បានដោតខ្សែ USB" else "USB cable connected"
      LogEventType.USB_DISCONNECTED ->
        if (this === KhmerStrings) "បានដកខ្សែ USB" else "USB cable disconnected"
      LogEventType.TETHER_ACTIVE ->
        if (this === KhmerStrings) "USB Tethering កំពុងដំណើរការ" else "USB tethering active"
      LogEventType.TETHER_STOPPED ->
        if (this === KhmerStrings) "USB Tethering បានបិទ" else "USB tethering stopped"
      LogEventType.PROXY_STARTED ->
        if (this === KhmerStrings) "បានបើក USB Proxy Server" else "USB Proxy server started"
      LogEventType.PROXY_STOPPED ->
        if (this === KhmerStrings) "បានបិទ USB Proxy Server" else "USB Proxy server stopped"
      LogEventType.SETTINGS_OPENED ->
        if (this === KhmerStrings) "បានបើកការកំណត់ Tethering" else "Opened tethering settings"
      LogEventType.DEV_OPTIONS_OPENED ->
        if (this === KhmerStrings) "បានបើក Developer Options" else "Opened Developer Options"
      LogEventType.MONITOR_STARTED ->
        if (this === KhmerStrings) "បានបើកការតាមដាន USB" else "USB monitor enabled"
      LogEventType.MONITOR_STOPPED ->
        if (this === KhmerStrings) "បានបិទការតាមដាន USB" else "USB monitor disabled"
      LogEventType.SESSION_RESET ->
        if (this === KhmerStrings) "បានកំណត់ទិន្នន័យឡើងវិញ" else "Traffic session reset"
    }
}

val KhmerStrings =
  AppStrings(
    appTitle = "USB Tether SE",
    deviceBadge = "Huawei MatePad 11 SE",
    navControl = "គ្រប់គ្រង",
    navNetwork = "បណ្តាញ",
    navGuide = "ការណែនាំ",
    navActivity = "កំណត់ហេតុ",
    statusActiveTitle = "កំពុងចែករំលែកតាម USB",
    statusActiveSub = "អ៊ីនធឺណិតកំពុងបញ្ជូនទៅកាន់ឧបករណ៍ផ្សេង",
    statusBtActiveTitle = "Bluetooth Tethering សកម្ម",
    statusBtActiveSub = "កំពុងចែករំលែកអ៊ីនធឺណិតតាម Bluetooth",
    statusReadyTitle = "បានដោត USB — រួចរាល់",
    statusReadySub = "ចុចប៊ូតុងខាងក្រោមដើម្បីបើក USB Tethering",
    statusNoNetTitle = "USB ដោតហើយ — គ្មានអ៊ីនធឺណិត",
    statusNoNetSub = "សូមភ្ជាប់ Wi-Fi ឬទិន្នន័យចល័តជាមុនសិន",
    statusWaitingTitle = "កំពុងរង់ចាំខ្សែ USB",
    statusWaitingSub = "ដោតខ្សែទិន្នន័យ USB-C រវាង Tablet និងឧបករណ៍ផ្សេង",
    openUsbTetherBtn = "បើកការកំណត់ USB Tethering",
    openDevOptionsBtn = "បើក Default USB (Auto)",
    openHotspotBtn = "បើក Hotspot / AP",
    refreshBtn = "ផ្ទុកឡើងវិញ",
    resetSessionBtn = "សម្អាតចំនួន",
    clearLogBtn = "លុបកំណត់ហេតុ",
    labelUpstream = "ប្រភពអ៊ីនធឺណិត",
    labelInterface = "ចំណុចប្រទាក់",
    labelSpeed = "ល្បឿនបច្ចុប្បន្ន",
    labelDownload = "ទាញយក (RX)",
    labelUpload = "បញ្ជូន (TX)",
    labelSessionData = "ទិន្នន័យវគ្គនេះ",
    labelBattery = "ថ្ម",
    labelPowerSource = "ប្រភពភ្លើង",
    labelNotAssigned = "មិនទាន់មាន",
    labelNone = "គ្មាន",
    labelActive = "សកម្ម",
    labelStandby = "រង់ចាំ",
    labelUnplugged = "មិនទាន់ដោត",
    labelOff = "បិទ",
    labelOn = "បើក",
    sectionTetherControls = "ការគ្រប់គ្រង Tethering",
    rowUsbTetherTitle = "USB tethering",
    rowUsbTetherDesc = "ចែករំលែកអ៊ីនធឺណិតរបស់ Tablet តាមរយៈខ្សែ USB",
    rowBtTetherTitle = "Bluetooth tethering",
    rowBtTetherDesc = "អនុញ្ញាតឱ្យចែករំលែកបណ្តាញតាម Bluetooth",
    rowHotspotTitle = "Wi-Fi bridge / Hotspot",
    rowHotspotDesc = "ចែករំលែក Wi-Fi បច្ចុប្បន្នទៅកាន់ឧបករណ៍ផ្សេង (ដូចលើ Tablet អ្នក)",
    rowAutoNotifyTitle = "ជូនដំណឹងស្វ័យប្រវត្តិពេលដោត USB",
    rowAutoNotifyDesc = "តាមដានការដោតខ្សែ USB ហើយបង្ហាញប៊ូតុងបើកភ្លាមៗ",
    rowSecurityLabel = "Security",
    rowApBandLabel = "AP band",
    rowNoteTitle = "មូលហេតុដែលគ្មាន USB tethering លើ Tablet",
    rowNoteBody =
      "Huawei MatePad SE 11 (Wi-Fi) លាក់ជម្រើស USB tethering ក្នុង Settings (បង្ហាញតែ Wi-Fi bridge និង Bluetooth tethering)។ សូមប្រើ 'USB Proxy (No Root)' ខាងក្រោម ឬ Wi-Fi bridge ដើម្បីចែករំលែកអ៊ីនធឺណិតជំនួស!",
    sectionConnectivity = "ស្ថានភាពបណ្តាញសកម្ម",
    sectionTraffic = "ល្បឿន និងចរាចរណ៍ទិន្នន័យ",
    sectionUsbHardware = "ស្ថានភាពផ្នែករឹង USB",
    sectionInterfaces = "Network Interfaces ដែលរកឃើញ",
    internetValidated = "មានអ៊ីនធឺណិត",
    internetUnavailable = "គ្មានអ៊ីនធឺណិត",
    estBandwidth = "កម្រិតប៉ាន់ស្មាន",
    wifiLinkSpeed = "ល្បឿន Wi-Fi",
    usbConnectedLabel = "ខ្សែ USB ភ្ជាប់",
    usbConfiguredLabel = "USB Configured",
    usbHostLabel = "ឧបករណ៍ OTG",
    usbModesLabel = "ម៉ូដ USB",
    noInterfacesFound = "រកមិនឃើញ Network Interface ដែលសកម្មទេ",
    noHostDevices = "គ្មានឧបករណ៍ USB Host/OTG ភ្ជាប់",
    liveTrafficHint = "បង្ហាញទិន្នន័យពិតពី TrafficStats",
    guideTitle = "ការណែនាំ Huawei MatePad 11 SE",
    guideSubtitle = "វិធីរៀបចំ USB Tethering ឱ្យដើរលឿន និងស្វ័យប្រវត្តិពេលដោតខ្សែ",
    guideStep1Title = "១. ពិនិត្យប្រភពអ៊ីនធឺណិត និងខ្សែ USB",
    guideStep1Body =
      "ត្រូវប្រាកដថា Tablet បានភ្ជាប់ Wi-Fi (ឬ SIM ប្រសិនបើម៉ូដែល LTE) និងប្រើខ្សែ USB-C ដែលគាំទ្រទិន្នន័យ (Data Cable) មិនមែនខ្សែសាកតែមួយមុខទេ។",
    guideStep2Title = "២. បើក USB tethering ក្នុង Settings",
    guideStep2Body =
      "ដោតខ្សែ USB → ចុចប៊ូតុង 'បើកការកំណត់ USB Tethering' → ចូល More → បើកកុងតាក់ USB tethering (ដូចរូបភាពដែលអ្នកបានផ្ញើ)។",
    guideStep3Title = "៣. ធ្វើឱ្យបើកស្វ័យប្រវត្តិពេលដោត USB",
    guideStep3Body =
      "បើក Developer Options (ចុច Build number ៧ ដងក្នុង About tablet) → ស្វែងរក Default USB configuration → ជ្រើស USB tethering។ បន្ទាប់មករាល់ពេលដោតខ្សែ Tablet នឹងចែករំលែកភ្លាម!",
    guideStep4Title = "៤. បន្ថែមប៊ូតុងរហ័សក្នុង Control Panel",
    guideStep4Body =
      "អូសចុះពីខាងលើអេក្រង់ → ចុចកែសម្រួល (Edit) → ទាញប៊ូតុង 'USB Tether' ចូលទៅក្នុង Control Panel ដើម្បីបើកបានពីគ្រប់ទំព័រ។",
    guideStep5Title = "៥. ដំណោះស្រាយពេលមិនដំណើរការ",
    guideStep5Body =
      "ប្រសិនបើការជូនដំណឹងបិទដោយស្វ័យប្រវត្តិ សូមចូល Battery settings → App launch → កំណត់ USB Tether SE ជា Manage manually (Allow background activity)។",
    shortcutSectionTitle = "ផ្លូវកាត់ប្រព័ន្ធ",
    shortcutTether = "ការកំណត់ USB / Bluetooth Tethering",
    shortcutDevOptions = "Developer Options (Default USB)",
    shortcutAboutTablet = "About tablet (ចុច Build number ៧ ដង)",
    shortcutNotifications = "ការកំណត់ការជូនដំណឹង",
    shortcutBattery = "ការកំណត់ថ្ម និង Background",
    sectionPreferences = "ចំណង់ចំណូលចិត្ត",
    prefLanguage = "ភាសា (Language)",
    prefTheme = "រូបរាង (Theme)",
    themeDark = "ងងឹត",
    themeLight = "ភ្លឺ",
    themeSystem = "ប្រព័ន្ធ",
    prefVibrate = "ញ័រពេលដោត USB",
    prefVibrateDesc = "ញ័រស្រាលៗនៅពេលរកឃើញការដោតខ្សែ USB ថ្មី",
    sectionDeviceInfo = "ព័ត៌មានឧបករណ៍",
    labelModel = "ម៉ូដែល",
    labelOs = "ប្រព័ន្ធ Android",
    sectionEventLog = "ប្រវត្តិសកម្មភាព USB",
    logEmptyTitle = "មិនទាន់មានកំណត់ហេតុ",
    logEmptyBody = "នៅពេលអ្នកដោតខ្សែ USB ឬបើកការកំណត់ កំណត់ហេតុនឹងបង្ហាញនៅទីនេះ។",
    msgSettingsOpened = "បានបើកការកំណត់ប្រព័ន្ធ",
    msgSettingsFailed = "មិនអាចបើកការកំណត់ប្រព័ន្ធបានទេ",
    msgMonitorStarted = "បានបើកការតាមដាន USB នៅផ្ទៃខាងក្រោយ",
    msgMonitorStopped = "បានបិទការតាមដាន USB",
    msgMonitorPermissionDenied = "សូមអនុញ្ញាតការជូនដំណឹងដើម្បីប្រើមុខងារតាមដាន USB",
    msgMonitorStartFailed = "មិនអាចចាប់ផ្តើមសេវាតាមដានបានទេ",
    msgSessionReset = "បានសម្អាតចំនួនទិន្នន័យវគ្គនេះ",
    msgLogsCleared = "បានលុបកំណត់ហេតុទាំងអស់",
    msgRefreshed = "បានធ្វើបច្ចុប្បន្នភាពស្ថានភាព",
    msgUpToDate = "ទិន្នន័យថ្មីបំផុត",
    sectionUsbProxy = "USB Proxy (ដំណោះស្រាយពេលគ្មាន USB tethering)",
    proxyTitle = "USB Proxy Server (No Root)",
    proxySubtitle = "ចែករំលែក Wi-Fi របស់ Tablet ទៅកុំព្យូទ័រតាមខ្សែ USB ដោយប្រើ ADB forward",
    proxyCmdLabel = "Command លើកុំព្យូទ័រ (ដោត USB + បើក USB debugging)",
    proxySettingLabel = "កំណត់ HTTP Proxy លើកុំព្យូទ័រ៖",
    copyBtn = "ចម្លង",
    proxyActiveBadge = "កំពុងដំណើរការ",
    proxyStoppedBadge = "បានបិទ",
    proxyStatsLabel = "ការតភ្ជាប់",
    msgProxyStarted = "បានបើក USB Proxy Server លើ 127.0.0.1:8080",
    msgProxyStopped = "បានបិទ USB Proxy Server",
    msgProxyFailed = "មិនអាចបើក port 8080 បានទេ",
    msgCommandCopied = "បានចម្លង command រួចរាល់",
    wifiOnlyNoticeTitle = "សម្រាប់ Huawei MatePad SE 11 (Wi-Fi)",
    wifiOnlyNoticeBody =
      "Tablet នេះគ្មានម៉ឺនុយ USB tethering ទេ។ អ្នកមាន ៣ ជម្រើស៖ ១) ប្រើ USB Proxy Server ក្នុងកម្មវិធីនេះជាមួយ adb forward, ២) បើក Wi-Fi bridge ឬ ៣) បើក Bluetooth tethering។",
  )

val EnglishStrings =
  AppStrings(
    appTitle = "USB Tether SE",
    deviceBadge = "Huawei MatePad 11 SE",
    navControl = "Control",
    navNetwork = "Network",
    navGuide = "Guide",
    navActivity = "Activity",
    statusActiveTitle = "USB Tethering Active",
    statusActiveSub = "Sharing your tablet's internet via USB cable",
    statusBtActiveTitle = "Bluetooth Tethering Active",
    statusBtActiveSub = "Sharing your network over Bluetooth PAN",
    statusReadyTitle = "USB Connected — Ready",
    statusReadySub = "Tap below to open USB tethering settings",
    statusNoNetTitle = "USB Connected — No Internet",
    statusNoNetSub = "Connect Wi-Fi or mobile data before sharing",
    statusWaitingTitle = "Waiting for USB Cable",
    statusWaitingSub = "Plug in a USB-C data cable between tablet and target device",
    openUsbTetherBtn = "Open USB Tethering Settings",
    openDevOptionsBtn = "Default USB Config (Auto)",
    openHotspotBtn = "Open Hotspot / AP",
    refreshBtn = "Refresh",
    resetSessionBtn = "Reset Counter",
    clearLogBtn = "Clear Log",
    labelUpstream = "Upstream",
    labelInterface = "Interface",
    labelSpeed = "Live Speed",
    labelDownload = "Download (RX)",
    labelUpload = "Upload (TX)",
    labelSessionData = "Session Total",
    labelBattery = "Battery",
    labelPowerSource = "Power Source",
    labelNotAssigned = "Unassigned",
    labelNone = "None",
    labelActive = "Active",
    labelStandby = "Ready",
    labelUnplugged = "Unplugged",
    labelOff = "Off",
    labelOn = "On",
    sectionTetherControls = "Tethering Controls",
    rowUsbTetherTitle = "USB tethering",
    rowUsbTetherDesc = "Share your tablet's Internet connection using a USB cable.",
    rowBtTetherTitle = "Bluetooth tethering",
    rowBtTetherDesc = "Allow this tablet's network connection to be shared via Bluetooth.",
    rowHotspotTitle = "Wi-Fi bridge / Hotspot",
    rowHotspotDesc = "Share your current Wi-Fi network wirelessly (built into your tablet).",
    rowAutoNotifyTitle = "Auto-Notify on USB Plug-in",
    rowAutoNotifyDesc = "Monitor USB cable attachment and show a one-tap alert.",
    rowSecurityLabel = "Security",
    rowApBandLabel = "AP band",
    rowNoteTitle = "No USB tethering on your tablet?",
    rowNoteBody =
      "Wi-Fi-only Huawei MatePad SE 11 hides the USB tethering switch in Settings (showing only Wi-Fi bridge and Bluetooth tethering). Use the built-in USB Proxy Server below with adb forward, or turn on Wi-Fi bridge!",
    sectionConnectivity = "Active Upstream Network",
    sectionTraffic = "Live Speed & Traffic",
    sectionUsbHardware = "USB Hardware State",
    sectionInterfaces = "Detected Network Interfaces",
    internetValidated = "Internet available",
    internetUnavailable = "No internet",
    estBandwidth = "Est. bandwidth",
    wifiLinkSpeed = "Wi-Fi link",
    usbConnectedLabel = "USB Connected",
    usbConfiguredLabel = "USB Configured",
    usbHostLabel = "OTG Devices",
    usbModesLabel = "Active Modes",
    noInterfacesFound = "No active network interfaces detected",
    noHostDevices = "No USB host/OTG peripherals attached",
    liveTrafficHint = "Real device counters via TrafficStats",
    guideTitle = "Huawei MatePad 11 SE Guide",
    guideSubtitle = "Fast setup and automatic USB tethering when plugging in a cable",
    guideStep1Title = "1. Check Internet & Data Cable",
    guideStep1Body =
      "Make sure your tablet is connected to Wi-Fi (or cellular on LTE models) and use a USB-C data cable — charge-only cables cannot carry network traffic.",
    guideStep2Title = "2. Enable USB tethering in Settings",
    guideStep2Body =
      "Plug in the USB cable → tap 'Open USB Tethering Settings' → open More → toggle on USB tethering (matching your settings screen).",
    guideStep3Title = "3. Auto-Tether Every Time You Plug In",
    guideStep3Body =
      "Open Developer Options (tap Build number 7 times in About tablet) → select Default USB configuration → pick USB tethering. Your tablet will share internet automatically on plug-in.",
    guideStep4Title = "4. Add Quick Settings Tile",
    guideStep4Body =
      "Swipe down the Control Panel → tap Edit → drag 'USB Tether' into your active tiles for instant access from any screen.",
    guideStep5Title = "5. Keep Auto-Notify Alive on Huawei",
    guideStep5Body =
      "If background alerts stop, open Battery settings → App launch → set USB Tether SE to Manage manually with Run in background enabled.",
    shortcutSectionTitle = "System Shortcuts",
    shortcutTether = "USB / Bluetooth Tethering Settings",
    shortcutDevOptions = "Developer Options (Default USB)",
    shortcutAboutTablet = "About Tablet (Build number)",
    shortcutNotifications = "App Notification Settings",
    shortcutBattery = "Battery & Background Settings",
    sectionPreferences = "Preferences",
    prefLanguage = "Language",
    prefTheme = "Appearance",
    themeDark = "Dark",
    themeLight = "Light",
    themeSystem = "System",
    prefVibrate = "Vibrate on USB Plug-in",
    prefVibrateDesc = "Trigger a subtle haptic pulse when a USB cable connects.",
    sectionDeviceInfo = "Device Info",
    labelModel = "Model",
    labelOs = "Android API",
    sectionEventLog = "USB Event Log",
    logEmptyTitle = "No events recorded yet",
    logEmptyBody = "USB plug-ins, tethering changes, and settings launches will appear here.",
    msgSettingsOpened = "Opened system settings",
    msgSettingsFailed = "Could not open system settings on this device",
    msgMonitorStarted = "USB background monitor started",
    msgMonitorStopped = "USB background monitor stopped",
    msgMonitorPermissionDenied = "Allow notifications to enable USB plug-in alerts",
    msgMonitorStartFailed = "Could not start the USB monitor service",
    msgSessionReset = "Traffic session counter reset",
    msgLogsCleared = "Event log cleared",
    msgRefreshed = "Telemetry refreshed",
    msgUpToDate = "Live telemetry active",
    sectionUsbProxy = "USB Proxy (For Tablets Without USB Tethering)",
    proxyTitle = "USB Proxy Server (No Root)",
    proxySubtitle = "Share this tablet's Wi-Fi to a PC over USB via ADB port forwarding",
    proxyCmdLabel = "Run on PC (USB connected + USB debugging enabled)",
    proxySettingLabel = "Set PC HTTP/HTTPS Proxy to:",
    copyBtn = "Copy",
    proxyActiveBadge = "Running",
    proxyStoppedBadge = "Stopped",
    proxyStatsLabel = "Active",
    msgProxyStarted = "USB Proxy Server running on 127.0.0.1:8080",
    msgProxyStopped = "USB Proxy Server stopped",
    msgProxyFailed = "Failed to bind port 8080",
    msgCommandCopied = "Copied command to clipboard",
    wifiOnlyNoticeTitle = "Huawei MatePad SE 11 (Wi-Fi) Note",
    wifiOnlyNoticeBody =
      "Because this tablet omits the native USB tethering switch, use the built-in USB Proxy Server with adb forward, or share wirelessly with Wi-Fi bridge / Bluetooth tethering.",
  )

fun stringsFor(language: AppLanguage): AppStrings =
  when (language) {
    AppLanguage.KHMER -> KhmerStrings
    AppLanguage.ENGLISH -> EnglishStrings
  }
