package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.AppTab
import com.example.data.TetherUiState
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.ControlScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.NetworkScreen
import com.example.ui.theme.UsbTetherTheme

private data class NavDestination(
  val tab: AppTab,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val label: (AppStrings) -> String,
  val testTag: String,
)

private val Destinations =
  listOf(
    NavDestination(
      tab = AppTab.CONTROL,
      selectedIcon = Icons.Rounded.Usb,
      unselectedIcon = Icons.Outlined.Usb,
      label = { it.navControl },
      testTag = "nav_control",
    ),
    NavDestination(
      tab = AppTab.NETWORK,
      selectedIcon = Icons.Rounded.Router,
      unselectedIcon = Icons.Outlined.Router,
      label = { it.navNetwork },
      testTag = "nav_network",
    ),
    NavDestination(
      tab = AppTab.GUIDE,
      selectedIcon = Icons.Rounded.MenuBook,
      unselectedIcon = Icons.Outlined.MenuBook,
      label = { it.navGuide },
      testTag = "nav_guide",
    ),
    NavDestination(
      tab = AppTab.ACTIVITY,
      selectedIcon = Icons.Rounded.History,
      unselectedIcon = Icons.Outlined.History,
      label = { it.navActivity },
      testTag = "nav_activity",
    ),
  )

@Composable
fun UsbTetherApp(viewModel: TetherViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val strings = stringsFor(state.language)
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  val notificationPermLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        viewModel.enableMonitorService()
      } else {
        viewModel.onNotificationPermissionDenied()
      }
    }

  val onToggleMonitor: (Boolean) -> Unit = { enable ->
    if (!enable) {
      viewModel.disableMonitorService()
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      if (granted) {
        viewModel.enableMonitorService()
      } else {
        notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    } else {
      viewModel.enableMonitorService()
    }
  }

  LaunchedEffect(state.messageNonce) {
    val key = state.messageKey ?: return@LaunchedEffect
    val msg =
      when (key) {
        TetherViewModel.MSG_SETTINGS_OPENED -> strings.msgSettingsOpened
        TetherViewModel.MSG_SETTINGS_FAILED -> strings.msgSettingsFailed
        TetherViewModel.MSG_MONITOR_STARTED -> strings.msgMonitorStarted
        TetherViewModel.MSG_MONITOR_STOPPED -> strings.msgMonitorStopped
        TetherViewModel.MSG_MONITOR_PERMISSION_DENIED -> strings.msgMonitorPermissionDenied
        TetherViewModel.MSG_MONITOR_START_FAILED -> strings.msgMonitorStartFailed
        TetherViewModel.MSG_SESSION_RESET -> strings.msgSessionReset
        TetherViewModel.MSG_LOGS_CLEARED -> strings.msgLogsCleared
        TetherViewModel.MSG_REFRESHED -> strings.msgRefreshed
        TetherViewModel.MSG_PROXY_STARTED -> strings.msgProxyStarted
        TetherViewModel.MSG_PROXY_STOPPED -> strings.msgProxyStopped
        TetherViewModel.MSG_PROXY_FAILED -> strings.msgProxyFailed
        TetherViewModel.MSG_COMMAND_COPIED -> strings.msgCommandCopied
        else -> key
      }
    snackbarHostState.showSnackbar(msg)
    viewModel.consumeMessage()
  }

  BackHandler(enabled = state.selectedTab != AppTab.CONTROL) {
    viewModel.selectTab(AppTab.CONTROL)
  }

  UsbTetherTheme(
    themeMode = state.themeMode,
    isKhmer = state.language == AppLanguage.KHMER,
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
      val useRail = maxWidth >= 600.dp
      val isWideLayout = maxWidth >= 840.dp

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
            ) {
              Destinations.forEach { dest ->
                val selected = state.selectedTab == dest.tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(dest.tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label(strings),
                    )
                  },
                  label = {
                    Text(
                      text = dest.label(strings),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors =
                    NavigationBarItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.primary,
                      selectedTextColor = MaterialTheme.colorScheme.primary,
                      indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (useRail) {
            NavigationRail(
              modifier = Modifier.fillMaxHeight(),
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              Spacer(Modifier.size(12.dp))
              Destinations.forEach { dest ->
                val selected = state.selectedTab == dest.tab
                NavigationRailItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(dest.tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label(strings),
                    )
                  },
                  label = {
                    Text(
                      text = dest.label(strings),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors =
                    NavigationRailItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.primary,
                      selectedTextColor = MaterialTheme.colorScheme.primary,
                      indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }

          Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            AppHeaderBar(
              state = state,
              strings = strings,
              onToggleLanguage = viewModel::toggleLanguage,
            )

            Box(
              modifier = Modifier.weight(1f).fillMaxWidth(),
              contentAlignment = Alignment.TopCenter,
            ) {
              val contentModifier =
                if (isWideLayout && state.selectedTab == AppTab.CONTROL) {
                  Modifier.fillMaxSize().widthIn(max = 1120.dp)
                } else if (useRail) {
                  Modifier.fillMaxSize().widthIn(max = 760.dp)
                } else {
                  Modifier.fillMaxSize()
                }

              Crossfade(targetState = state.selectedTab, label = "tab_crossfade") { tab ->
                when (tab) {
                  AppTab.CONTROL ->
                    ControlScreen(
                      state = state,
                      strings = strings,
                      isWideLayout = isWideLayout,
                      onOpenTetherSettings = viewModel::openTetherSettings,
                      onOpenHotspotSettings = viewModel::openHotspotSettings,
                      onOpenDeveloperOptions = viewModel::openDeveloperOptions,
                      onToggleMonitor = onToggleMonitor,
                      onToggleProxy = viewModel::toggleProxy,
                      onCommandCopied = viewModel::notifyCommandCopied,
                      modifier = contentModifier,
                    )
                  AppTab.NETWORK ->
                    NetworkScreen(
                      state = state,
                      strings = strings,
                      onRefresh = { viewModel.refreshTelemetry(showFeedback = true) },
                      onResetSession = viewModel::resetTrafficSession,
                      modifier = contentModifier,
                    )
                  AppTab.GUIDE ->
                    GuideScreen(
                      strings = strings,
                      onOpenTetherSettings = viewModel::openTetherSettings,
                      onOpenDeveloperOptions = viewModel::openDeveloperOptions,
                      onOpenAboutTablet = viewModel::openAboutTablet,
                      onOpenNotificationSettings = viewModel::openNotificationSettings,
                      onOpenBatterySettings = viewModel::openBatterySettings,
                      modifier = contentModifier,
                    )
                  AppTab.ACTIVITY ->
                    ActivityScreen(
                      state = state,
                      strings = strings,
                      onSelectLanguage = viewModel::setLanguage,
                      onSelectTheme = viewModel::setThemeMode,
                      onToggleVibrate = viewModel::setVibrateOnPlugIn,
                      onClearLogs = viewModel::clearLogs,
                      modifier = contentModifier,
                    )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AppHeaderBar(
  state: TetherUiState,
  strings: AppStrings,
  onToggleLanguage: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f),
    ) {
      Surface(
        modifier = Modifier.size(40.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Usb,
            contentDescription = strings.appTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Column {
        Text(
          text = strings.appTitle,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = strings.deviceBadge,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    TextButton(
      onClick = onToggleLanguage,
      modifier = Modifier.clip(RoundedCornerShape(12.dp)).testTag("language_toggle_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Translate,
        contentDescription = strings.prefLanguage,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = if (state.language == AppLanguage.KHMER) "EN" else "ខ្មែរ",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}
