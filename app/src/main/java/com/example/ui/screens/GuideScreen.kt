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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SectionHeader
import com.example.ui.components.SettingsActionRow
import com.example.ui.components.SettingsGroupCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.MonoFontFamily

@Composable
fun GuideScreen(
  strings: AppStrings,
  onOpenTetherSettings: () -> Unit,
  onOpenDeveloperOptions: () -> Unit,
  onOpenAboutTablet: () -> Unit,
  onOpenNotificationSettings: () -> Unit,
  onOpenBatterySettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
      ) {
        Row(
          modifier = Modifier.padding(18.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.TabletMac,
              contentDescription = strings.deviceBadge,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(26.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = strings.guideTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.guideSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = strings.wifiOnlyNoticeTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = strings.wifiOnlyNoticeBody,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      GuideStepCard(
        stepNumber = "01",
        title = strings.guideStep1Title,
        body = strings.guideStep1Body,
        accent = MaterialTheme.colorScheme.secondary,
      )
    }
    item {
      GuideStepCard(
        stepNumber = "02",
        title = strings.guideStep2Title,
        body = strings.guideStep2Body,
        accent = MaterialTheme.colorScheme.primary,
      )
    }
    item {
      GuideStepCard(
        stepNumber = "03",
        title = strings.guideStep3Title,
        body = strings.guideStep3Body,
        accent = MaterialTheme.colorScheme.tertiary,
      )
    }
    item {
      GuideStepCard(
        stepNumber = "04",
        title = strings.guideStep4Title,
        body = strings.guideStep4Body,
        accent = MaterialTheme.colorScheme.primary,
      )
    }
    item {
      GuideStepCard(
        stepNumber = "05",
        title = strings.guideStep5Title,
        body = strings.guideStep5Body,
        accent = MaterialTheme.colorScheme.secondary,
      )
    }

    item {
      Spacer(Modifier.height(4.dp))
      SectionHeader(title = strings.shortcutSectionTitle)
      SettingsGroupCard {
        SettingsActionRow(
          icon = Icons.Rounded.Usb,
          iconTint = MaterialTheme.colorScheme.primary,
          title = strings.shortcutTether,
          onClick = onOpenTetherSettings,
          testTag = "guide_shortcut_tether",
        )
        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
        SettingsActionRow(
          icon = Icons.Rounded.DeveloperMode,
          iconTint = MaterialTheme.colorScheme.tertiary,
          title = strings.shortcutDevOptions,
          onClick = onOpenDeveloperOptions,
          testTag = "guide_shortcut_dev_options",
        )
        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
        SettingsActionRow(
          icon = Icons.Rounded.TabletMac,
          iconTint = MaterialTheme.colorScheme.secondary,
          title = strings.shortcutAboutTablet,
          onClick = onOpenAboutTablet,
          testTag = "guide_shortcut_about",
        )
        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
        SettingsActionRow(
          icon = Icons.Rounded.Notifications,
          iconTint = MaterialTheme.colorScheme.primary,
          title = strings.shortcutNotifications,
          onClick = onOpenNotificationSettings,
          testTag = "guide_shortcut_notifications",
        )
        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
        SettingsActionRow(
          icon = Icons.Rounded.BatterySaver,
          iconTint = MaterialTheme.colorScheme.tertiary,
          title = strings.shortcutBattery,
          onClick = onOpenBatterySettings,
          testTag = "guide_shortcut_battery",
        )
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun GuideStepCard(
  stepNumber: String,
  title: String,
  body: String,
  accent: Color,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier =
          Modifier.size(36.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stepNumber,
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = MonoFontFamily,
              fontWeight = FontWeight.Bold,
            ),
          color = accent,
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = body,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
