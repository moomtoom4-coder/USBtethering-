package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.UsbOff
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.LogEventType
import com.example.data.TetherLogEvent
import com.example.data.TetherUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsToggleRow
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityScreen(
  state: TetherUiState,
  strings: AppStrings,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSelectTheme: (AppThemeMode) -> Unit,
  onToggleVibrate: (Boolean) -> Unit,
  onClearLogs: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
  val formatter = remember { SimpleDateFormat("MMM dd • HH:mm:ss", Locale.getDefault()) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      SectionHeader(title = strings.sectionPreferences)
      SettingsGroupCard {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = strings.prefLanguage,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppLanguage.entries.forEach { lang ->
              val selected = state.language == lang
              FilterChip(
                selected = selected,
                onClick = { onSelectLanguage(lang) },
                label = { Text(if (lang == AppLanguage.KHMER) "ភាសាខ្មែរ" else "English") },
                modifier = Modifier.heightIn(min = 48.dp).testTag("lang_chip_${lang.code}"),
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  ),
              )
            }
          }
        }

        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 16.dp))

        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = strings.prefTheme,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeChoiceChip(
              label = strings.themeDark,
              selected = state.themeMode == AppThemeMode.DARK,
              onClick = { onSelectTheme(AppThemeMode.DARK) },
              testTag = "theme_chip_dark",
            )
            ThemeChoiceChip(
              label = strings.themeLight,
              selected = state.themeMode == AppThemeMode.LIGHT,
              onClick = { onSelectTheme(AppThemeMode.LIGHT) },
              testTag = "theme_chip_light",
            )
            ThemeChoiceChip(
              label = strings.themeSystem,
              selected = state.themeMode == AppThemeMode.SYSTEM,
              onClick = { onSelectTheme(AppThemeMode.SYSTEM) },
              testTag = "theme_chip_system",
            )
          }
        }

        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 16.dp))

        SettingsToggleRow(
          icon = Icons.Rounded.Vibration,
          iconTint = MaterialTheme.colorScheme.tertiary,
          title = strings.prefVibrate,
          subtitle = strings.prefVibrateDesc,
          checked = state.vibrateOnPlugIn,
          onToggle = onToggleVibrate,
          testTag = "vibrate_toggle_row",
        )
      }
    }

    item {
      SectionHeader(title = strings.sectionDeviceInfo)
      SettingsGroupCard {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = strings.labelModel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = state.deviceModel.ifBlank { "Android Tablet" },
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = strings.labelOs,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = state.osVersion,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SectionHeader(
          title = strings.sectionEventLog,
          trailing = "${state.logs.size}",
          modifier = Modifier.weight(1f),
        )
        if (state.logs.isNotEmpty()) {
          IconButton(
            onClick = onClearLogs,
            modifier = Modifier.testTag("clear_logs_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = strings.clearLogBtn,
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }

    if (state.logs.isEmpty()) {
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.size(48.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surfaceVariant),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = strings.logEmptyTitle,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = strings.logEmptyTitle,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.logEmptyBody,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(state.logs, key = { it.id }) { event ->
        LogEventRow(event = event, strings = strings, formatter = formatter)
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun ThemeChoiceChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = { Text(label) },
    modifier = Modifier.heightIn(min = 48.dp).testTag(testTag),
    colors =
      FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
      ),
  )
}

@Composable
private fun LogEventRow(
  event: TetherLogEvent,
  strings: AppStrings,
  formatter: SimpleDateFormat,
) {
  val (icon, tint) = eventIconAndColor(event.type)
  val tsLabel =
    if (event.timestampMillis > 0L) formatter.format(Date(event.timestampMillis)) else ""

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = strings.logLabel(event.type),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        val meta =
          listOfNotNull(tsLabel.ifBlank { null }, event.detail.ifBlank { null }).joinToString(" • ")
        if (meta.isNotBlank()) {
          Text(
            text = meta,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun eventIconAndColor(
  type: LogEventType
): Pair<androidx.compose.ui.graphics.vector.ImageVector, Color> =
  when (type) {
    LogEventType.USB_CONNECTED -> Icons.Rounded.Usb to MaterialTheme.colorScheme.tertiary
    LogEventType.USB_DISCONNECTED -> Icons.Rounded.UsbOff to MaterialTheme.colorScheme.onSurfaceVariant
    LogEventType.TETHER_ACTIVE -> Icons.Rounded.Usb to MaterialTheme.colorScheme.primary
    LogEventType.TETHER_STOPPED -> Icons.Rounded.PowerOff to MaterialTheme.colorScheme.onSurfaceVariant
    LogEventType.PROXY_STARTED -> Icons.Rounded.Usb to MaterialTheme.colorScheme.primary
    LogEventType.PROXY_STOPPED -> Icons.Rounded.PowerOff to MaterialTheme.colorScheme.onSurfaceVariant
    LogEventType.SETTINGS_OPENED -> Icons.Rounded.Settings to MaterialTheme.colorScheme.secondary
    LogEventType.DEV_OPTIONS_OPENED -> Icons.Rounded.DeveloperMode to MaterialTheme.colorScheme.tertiary
    LogEventType.MONITOR_STARTED -> Icons.Rounded.NotificationsActive to MaterialTheme.colorScheme.primary
    LogEventType.MONITOR_STOPPED -> Icons.Rounded.PowerOff to MaterialTheme.colorScheme.error
    LogEventType.SESSION_RESET -> Icons.Rounded.RestartAlt to MaterialTheme.colorScheme.secondary
  }
