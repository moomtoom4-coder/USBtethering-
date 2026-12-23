package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NetworkInterfaceInfo
import com.example.data.TetherUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.TrafficSparklineChart
import com.example.ui.components.formatBytes
import com.example.ui.components.formatRate
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NetworkScreen(
  state: TetherUiState,
  strings: AppStrings,
  onRefresh: () -> Unit,
  onResetSession: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SectionHeader(
          title = strings.sectionConnectivity,
          modifier = Modifier.weight(1f),
        )
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.testTag("network_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = strings.refreshBtn,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
      ConnectivitySummaryCard(state = state, strings = strings)
    }

    item {
      SectionHeader(title = strings.sectionTraffic, trailing = "RX / TX")
      TrafficCard(state = state, strings = strings, onResetSession = onResetSession)
    }

    item {
      SectionHeader(title = strings.sectionUsbHardware)
      UsbHardwareCard(state = state, strings = strings)
    }

    item {
      SectionHeader(
        title = strings.sectionInterfaces,
        trailing = "${state.network.interfaces.size}",
      )
    }

    if (state.network.interfaces.isEmpty()) {
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        ) {
          Box(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = strings.noInterfacesFound,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(state.network.interfaces, key = { it.name }) { ni ->
        NetworkInterfaceCard(info = ni)
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun ConnectivitySummaryCard(
  state: TetherUiState,
  strings: AppStrings,
) {
  val valid = state.network.isInternetValidated
  val statusColor =
    if (valid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error

  SettingsGroupCard {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier =
          Modifier.size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(statusColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Wifi,
          contentDescription = strings.sectionConnectivity,
          tint = statusColor,
          modifier = Modifier.size(24.dp),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = strings.transportLabel(state.network.upstreamTransport),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = if (valid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = if (valid) strings.internetValidated else strings.internetUnavailable,
            style = MaterialTheme.typography.bodySmall,
            color = statusColor,
          )
        }
      }
      if (state.network.wifiLinkSpeedMbps > 0) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
        ) {
          Text(
            text = "${state.network.wifiLinkSpeedMbps} Mbps",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
    }

    HorizontalDivider(
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
      modifier = Modifier.padding(horizontal = 16.dp),
    )

    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      KeyStatColumn(
        label = strings.estBandwidth,
        value = "↓ ${state.network.downstreamMbps} / ↑ ${state.network.upstreamMbps} Mbps",
      )
      KeyStatColumn(
        label = strings.labelBattery,
        value =
          if (state.usbState.batteryPercent >= 0) {
            "${state.usbState.batteryPercent}% (${state.usbState.powerSourceLabel})"
          } else {
            state.usbState.powerSourceLabel
          },
      )
    }
  }
}

@Composable
private fun TrafficCard(
  state: TetherUiState,
  strings: AppStrings,
  onResetSession: () -> Unit,
) {
  SettingsGroupCard {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        RateMetricBox(
          label = strings.labelDownload,
          rate = formatRate(state.traffic.rxBytesPerSec),
          total = formatBytes(state.traffic.sessionRxBytes),
          icon = Icons.Rounded.ArrowDownward,
          accent = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
        )
        RateMetricBox(
          label = strings.labelUpload,
          rate = formatRate(state.traffic.txBytesPerSec),
          total = formatBytes(state.traffic.sessionTxBytes),
          icon = Icons.Rounded.ArrowUpward,
          accent = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.weight(1f),
        )
      }

      TrafficSparklineChart(samples = state.traffic.history)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.liveTrafficHint,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        OutlinedButton(
          onClick = onResetSession,
          modifier = Modifier.heightIn(min = 48.dp).testTag("reset_traffic_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.RestartAlt,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(strings.resetSessionBtn, style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UsbHardwareCard(
  state: TetherUiState,
  strings: AppStrings,
) {
  val usb = state.usbState
  val modes =
    buildList {
      if (usb.isRndisActive) add("RNDIS")
      if (usb.isNcmActive) add("NCM")
      if (usb.isMtpActive) add("MTP")
      if (usb.isPtpActive) add("PTP")
      if (usb.isAdbActive) add("ADB")
      if (usb.isUsbPowerConnected) add("USB Power")
    }

  SettingsGroupCard {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Usb,
            contentDescription = strings.sectionUsbHardware,
            tint =
              if (usb.isUsbConnected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = strings.usbConnectedLabel,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        FlagChip(
          text = if (usb.isUsbConnected) strings.labelOn else strings.labelOff,
          active = usb.isUsbConnected,
          accent = MaterialTheme.colorScheme.primary,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.usbConfiguredLabel,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlagChip(
          text = if (usb.isUsbConfigured) "Yes" else "No",
          active = usb.isUsbConfigured,
          accent = MaterialTheme.colorScheme.secondary,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.BatteryChargingFull,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = strings.labelPowerSource,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = usb.powerSourceLabel,
          style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = strings.usbModesLabel,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (modes.isEmpty()) {
            FlagChip(
              text = strings.labelNone,
              active = false,
              accent = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            modes.forEach { mode ->
              FlagChip(
                text = mode,
                active = mode == "RNDIS" || mode == "NCM",
                accent = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      if (usb.attachedDeviceNames.isNotEmpty()) {
        Text(
          text = "${strings.usbHostLabel}: ${usb.attachedDeviceNames.joinToString()}",
          style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.primary,
        )
      } else {
        Text(
          text = strings.noHostDevices,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun NetworkInterfaceCard(info: NetworkInterfaceInfo) {
  val accent =
    when {
      info.isTetherInterface && info.isUp -> MaterialTheme.colorScheme.primary
      info.isUp -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        1.dp,
        if (info.isTetherInterface && info.isUp) accent.copy(alpha = 0.6f)
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
      ),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Router,
            contentDescription = info.name,
            tint = accent,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = info.name,
            style =
              MaterialTheme.typography.titleSmall.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
              ),
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (info.tetherKind.isNotEmpty()) {
            FlagChip(text = info.tetherKind, active = info.isUp, accent = accent)
          }
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
          Text(
            text = if (info.isUp) "UP • MTU ${info.mtu}" else "DOWN",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
            color = accent,
          )
        }
      }

      if (info.ipv4Addresses.isNotEmpty()) {
        Text(
          text = "IPv4: ${info.ipv4Addresses.joinToString(", ")}",
          style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      if (info.ipv6Addresses.isNotEmpty()) {
        Text(
          text = "IPv6: ${info.ipv6Addresses.first()}",
          style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun RateMetricBox(
  label: String,
  rate: String,
  total: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
      Text(
        text = rate,
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
          ),
        color = accent,
      )
      Text(
        text = total,
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun KeyStatColumn(label: String, value: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun FlagChip(text: String, active: Boolean, accent: Color) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = if (active) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
    border =
      BorderStroke(
        1.dp,
        if (active) accent.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
      ),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
      color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}
