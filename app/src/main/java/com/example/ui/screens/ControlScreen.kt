package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TetherStatus
import com.example.data.TetherUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SettingsActionRow
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsToggleRow
import com.example.ui.components.StatusPulseBadge
import com.example.ui.components.TelemetryMiniCard
import com.example.ui.components.formatBytes
import com.example.ui.components.formatRate
import com.example.ui.components.statusAccentColor
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.MonoFontFamily

@Composable
fun ControlScreen(
  state: TetherUiState,
  strings: AppStrings,
  isWideLayout: Boolean,
  onOpenTetherSettings: () -> Unit,
  onOpenHotspotSettings: () -> Unit,
  onOpenDeveloperOptions: () -> Unit,
  onToggleMonitor: (Boolean) -> Unit,
  onToggleProxy: (Boolean) -> Unit,
  onCommandCopied: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (isWideLayout) {
    LazyColumn(
      modifier = modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(20.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Column(
            modifier = Modifier.weight(1.08f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            HeroTetherBanner(state = state, strings = strings)
            PrimaryActionButtons(
              strings = strings,
              onOpenTetherSettings = onOpenTetherSettings,
              onOpenDeveloperOptions = onOpenDeveloperOptions,
            )
            LiveTelemetryStrip(state = state, strings = strings)
          }
          Column(
            modifier = Modifier.weight(0.92f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            UsbProxyCard(
              state = state,
              strings = strings,
              onToggleProxy = onToggleProxy,
              onCommandCopied = onCommandCopied,
            )
            MirrorSettingsSection(
              state = state,
              strings = strings,
              onOpenTetherSettings = onOpenTetherSettings,
              onOpenHotspotSettings = onOpenHotspotSettings,
              onToggleMonitor = onToggleMonitor,
            )
            PermissionNoteCard(strings = strings)
          }
        }
      }
    }
  } else {
    LazyColumn(
      modifier = modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item { HeroTetherBanner(state = state, strings = strings) }
      item {
        PrimaryActionButtons(
          strings = strings,
          onOpenTetherSettings = onOpenTetherSettings,
          onOpenDeveloperOptions = onOpenDeveloperOptions,
        )
      }
      item { LiveTelemetryStrip(state = state, strings = strings) }
      item {
        UsbProxyCard(
          state = state,
          strings = strings,
          onToggleProxy = onToggleProxy,
          onCommandCopied = onCommandCopied,
        )
      }
      item {
        MirrorSettingsSection(
          state = state,
          strings = strings,
          onOpenTetherSettings = onOpenTetherSettings,
          onOpenHotspotSettings = onOpenHotspotSettings,
          onToggleMonitor = onToggleMonitor,
        )
      }
      item { PermissionNoteCard(strings = strings) }
      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun HeroTetherBanner(
  state: TetherUiState,
  strings: AppStrings,
) {
  val accent = statusAccentColor(state.status)
  val pulse =
    state.status == TetherStatus.USB_TETHERING_ACTIVE || state.status == TetherStatus.USB_READY
  val pillText =
    when (state.status) {
      TetherStatus.USB_TETHERING_ACTIVE -> strings.labelActive
      TetherStatus.BT_TETHERING_ACTIVE -> "BT Active"
      TetherStatus.USB_READY -> strings.labelStandby
      TetherStatus.NO_INTERNET -> strings.internetUnavailable
      TetherStatus.DISCONNECTED -> strings.labelUnplugged
    }

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(210.dp)
        .clip(RoundedCornerShape(26.dp))
        .background(Color(0xFF0A0B0E))
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_tablet_tether_hero_1797993798881),
      contentDescription = stringResource(id = R.string.hero_banner_cd),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    // Strong left-to-right dark gradient scrim for crisp Khmer & English readability
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.horizontalGradient(
              0f to Color(0xEC07090C),
              0.55f to Color(0xC207090C),
              1f to Color(0x3807090C),
            )
          )
    )
    Column(
      modifier = Modifier.fillMaxSize().padding(20.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      StatusPulseBadge(label = pillText, accent = accent, pulse = pulse)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = strings.statusTitle(state.status),
          style = MaterialTheme.typography.headlineMedium,
          color = Color(0xFFF6F8FC),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = strings.statusSubtitle(state.status),
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFBFC8D6),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (!state.network.activeTetherIp.isNullOrBlank()) {
          Text(
            text = "${state.network.activeTetherInterface} • ${state.network.activeTetherIp}",
            style = MaterialTheme.typography.labelMedium,
            color = accent,
          )
        }
      }
    }
  }
}

@Composable
private fun PrimaryActionButtons(
  strings: AppStrings,
  onOpenTetherSettings: () -> Unit,
  onOpenDeveloperOptions: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Button(
      onClick = onOpenTetherSettings,
      modifier =
        Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("open_usb_tether_button"),
      shape = RoundedCornerShape(18.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
      Icon(
        imageVector = Icons.Rounded.Usb,
        contentDescription = null,
        modifier = Modifier.size(22.dp),
      )
      Spacer(Modifier.width(10.dp))
      Text(
        text = strings.openUsbTetherBtn,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    OutlinedButton(
      onClick = onOpenDeveloperOptions,
      modifier =
        Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("open_dev_options_button"),
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    ) {
      Icon(
        imageVector = Icons.Rounded.DeveloperMode,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = strings.openDevOptionsBtn,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun LiveTelemetryStrip(
  state: TetherUiState,
  strings: AppStrings,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    TelemetryMiniCard(
      label = strings.labelUpstream,
      value = strings.transportLabel(state.network.upstreamTransport),
      icon = Icons.Rounded.Wifi,
      accent = MaterialTheme.colorScheme.secondary,
      modifier = Modifier.weight(1f),
    )
    TelemetryMiniCard(
      label = strings.labelInterface,
      value = state.network.activeTetherInterface ?: strings.labelNotAssigned,
      icon = Icons.Rounded.Router,
      accent =
        if (state.network.activeTetherInterface != null) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f),
    )
    TelemetryMiniCard(
      label = strings.labelSpeed,
      value = formatRate(state.traffic.rxBytesPerSec + state.traffic.txBytesPerSec),
      icon = Icons.Rounded.Speed,
      accent = MaterialTheme.colorScheme.tertiary,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun MirrorSettingsSection(
  state: TetherUiState,
  strings: AppStrings,
  onOpenTetherSettings: () -> Unit,
  onOpenHotspotSettings: () -> Unit,
  onToggleMonitor: (Boolean) -> Unit,
) {
  val usbActive = state.status == TetherStatus.USB_TETHERING_ACTIVE
  val btActive = state.network.isBtTetherActive
  val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SectionHeader(title = strings.sectionTetherControls)

    // Hotspot quick metadata card inspired by screenshot top rows (Security, AP band)
    SettingsGroupCard {
      SettingsActionRow(
        icon = Icons.Rounded.WifiTethering,
        iconTint = MaterialTheme.colorScheme.secondary,
        title = strings.rowHotspotTitle,
        subtitle = strings.rowHotspotDesc,
        valueText = "2.4 GHz",
        onClick = onOpenHotspotSettings,
        testTag = "hotspot_settings_row",
      )
    }

    // Core tethering toggles card mirroring screenshot's Bluetooth + USB tethering panel
    SettingsGroupCard {
      SettingsToggleRow(
        icon = Icons.Rounded.Usb,
        iconTint = MaterialTheme.colorScheme.primary,
        title = strings.rowUsbTetherTitle,
        subtitle = strings.rowUsbTetherDesc,
        checked = usbActive,
        statusPill =
          when {
            usbActive -> strings.labelOn
            state.usbState.isUsbConnected -> strings.labelStandby
            else -> strings.labelOff
          },
        onToggle = { onOpenTetherSettings() },
        testTag = "usb_tether_switch_row",
      )
      HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
      SettingsToggleRow(
        icon = Icons.Rounded.Bluetooth,
        iconTint = MaterialTheme.colorScheme.secondary,
        title = strings.rowBtTetherTitle,
        subtitle = strings.rowBtTetherDesc,
        checked = btActive,
        statusPill = if (btActive) strings.labelOn else strings.labelOff,
        onToggle = { onOpenTetherSettings() },
        testTag = "bt_tether_switch_row",
      )
      HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
      SettingsToggleRow(
        icon = Icons.Rounded.NotificationsActive,
        iconTint = MaterialTheme.colorScheme.tertiary,
        title = strings.rowAutoNotifyTitle,
        subtitle = strings.rowAutoNotifyDesc,
        checked = state.isMonitorRunning || state.isMonitorEnabled,
        onToggle = onToggleMonitor,
        testTag = "auto_notify_switch_row",
      )
    }
  }
}

@Composable
private fun UsbProxyCard(
  state: TetherUiState,
  strings: AppStrings,
  onToggleProxy: (Boolean) -> Unit,
  onCommandCopied: () -> Unit,
) {
  @Suppress("DEPRECATION")
  val clipboard = LocalClipboardManager.current
  val adbCommand = "adb forward tcp:${state.proxyPort} tcp:${state.proxyPort}"
  val accent =
    if (state.isProxyRunning) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SectionHeader(
      title = strings.sectionUsbProxy,
      trailing = if (state.isProxyRunning) strings.proxyActiveBadge else strings.proxyStoppedBadge,
    )
    SettingsGroupCard {
      SettingsToggleRow(
        icon = Icons.Rounded.Hub,
        iconTint = MaterialTheme.colorScheme.primary,
        title = strings.proxyTitle,
        subtitle = strings.proxySubtitle,
        checked = state.isProxyRunning,
        statusPill = ":${state.proxyPort}",
        onToggle = onToggleProxy,
        testTag = "usb_proxy_switch_row",
      )
      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        modifier = Modifier.padding(horizontal = 16.dp),
      )
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (state.isProxyRunning) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "${strings.proxyStatsLabel}: ${state.proxyConnections} • Req: ${state.proxyRequests}",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
              color = accent,
            )
            Text(
              text = formatBytes(state.proxyBytes),
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        Text(
          text = strings.proxyCmdLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLowest,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = adbCommand,
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            IconButton(
              onClick = {
                clipboard.setText(AnnotatedString(adbCommand))
                onCommandCopied()
              },
              modifier = Modifier.testTag("copy_adb_command_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = strings.copyBtn,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
        Text(
          text = "${strings.proxySettingLabel} 127.0.0.1:${state.proxyPort}",
          style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!state.proxyError.isNullOrBlank()) {
          Text(
            text = state.proxyError,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@Composable
private fun PermissionNoteCard(strings: AppStrings) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = Icons.Rounded.Info,
        contentDescription = strings.rowNoteTitle,
        tint = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.size(22.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = strings.rowNoteTitle,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = strings.rowNoteBody,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
