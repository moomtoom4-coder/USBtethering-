package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SpeedSample
import com.example.data.TetherStatus
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@Composable
fun statusAccentColor(status: TetherStatus): Color =
  when (status) {
    TetherStatus.USB_TETHERING_ACTIVE -> MaterialTheme.colorScheme.primary
    TetherStatus.BT_TETHERING_ACTIVE -> MaterialTheme.colorScheme.secondary
    TetherStatus.USB_READY -> MaterialTheme.colorScheme.tertiary
    TetherStatus.NO_INTERNET -> MaterialTheme.colorScheme.error
    TetherStatus.DISCONNECTED -> MaterialTheme.colorScheme.onSurfaceVariant
  }

@Composable
fun StatusPulseBadge(
  label: String,
  accent: Color,
  pulse: Boolean,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "status_pulse")
  val pulseAlpha by
    transition.animateFloat(
      initialValue = if (pulse) 0.35f else 0.9f,
      targetValue = if (pulse) 1f else 0.9f,
      animationSpec =
        infiniteRepeatable(animation = tween(900), repeatMode = RepeatMode.Reverse),
      label = "pulse_alpha",
    )

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50.dp),
    color = accent.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.size(8.dp).clip(CircleShape).background(accent.copy(alpha = pulseAlpha))
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, trailing: String? = null) {
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    if (trailing != null) {
      Text(
        text = trailing,
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
fun SettingsGroupCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) { content() }
  }
}

@Composable
fun SettingsToggleRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  checked: Boolean,
  onToggle: (Boolean) -> Unit,
  testTag: String,
  statusPill: String? = null,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 68.dp)
        .clickable { onToggle(!checked) }
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(iconTint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = iconTint,
        modifier = Modifier.size(22.dp),
      )
    }
    Spacer(Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (statusPill != null) {
          Text(
            text = statusPill,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
            color = if (checked) iconTint else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(Modifier.width(10.dp))
    Switch(
      checked = checked,
      onCheckedChange = onToggle,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
          checkedTrackColor = MaterialTheme.colorScheme.primary,
          uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
          uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
          uncheckedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
        ),
    )
  }
}

@Composable
fun SettingsActionRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String? = null,
  valueText: String? = null,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 56.dp)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(iconTint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = iconTint,
        modifier = Modifier.size(20.dp),
      )
    }
    Spacer(Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    if (!valueText.isNullOrBlank()) {
      Spacer(Modifier.width(8.dp))
      Text(
        text = valueText,
        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
    Spacer(Modifier.width(4.dp))
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(22.dp),
    )
  }
}

@Composable
fun TelemetryMiniCard(
  label: String,
  value: String,
  icon: ImageVector,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = accent,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        style =
          MaterialTheme.typography.titleSmall.copy(
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.SemiBold,
          ),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun TrafficSparklineChart(
  samples: List<SpeedSample>,
  modifier: Modifier = Modifier,
) {
  val rxColor = MaterialTheme.colorScheme.primary
  val txColor = MaterialTheme.colorScheme.secondary
  val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(140.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
        .padding(12.dp)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 0f || h <= 0f) return@Canvas

      // Subtle horizontal reference grid
      for (i in 0..3) {
        val y = h * (i / 3f)
        drawLine(
          color = gridColor,
          start = Offset(0f, y),
          end = Offset(w, y),
          strokeWidth = 1f,
        )
      }

      if (samples.size < 2) return@Canvas
      val maxRate =
        samples.maxOf { maxOf(it.rxBytesPerSec, it.txBytesPerSec) }.coerceAtLeast(1024L).toFloat()
      val stepX = w / (samples.size - 1).coerceAtLeast(1)

      val rxPath = Path()
      val rxFill = Path()
      val txPath = Path()

      samples.forEachIndexed { index, sample ->
        val x = index * stepX
        val yRx = h - (sample.rxBytesPerSec / maxRate).coerceIn(0f, 1f) * (h - 8f) - 4f
        val yTx = h - (sample.txBytesPerSec / maxRate).coerceIn(0f, 1f) * (h - 8f) - 4f
        if (index == 0) {
          rxPath.moveTo(x, yRx)
          rxFill.moveTo(x, h)
          rxFill.lineTo(x, yRx)
          txPath.moveTo(x, yTx)
        } else {
          rxPath.lineTo(x, yRx)
          rxFill.lineTo(x, yRx)
          txPath.lineTo(x, yTx)
        }
      }
      rxFill.lineTo(w, h)
      rxFill.close()

      drawPath(
        path = rxFill,
        brush =
          Brush.verticalGradient(
            colors = listOf(rxColor.copy(alpha = 0.28f), rxColor.copy(alpha = 0.0f)),
            startY = 0f,
            endY = h,
          ),
      )
      drawPath(
        path = rxPath,
        color = rxColor,
        style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
      drawPath(
        path = txPath,
        color = txColor,
        style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }
  }
}

fun formatBytes(bytes: Long): String {
  if (bytes < 1024L) return "$bytes B"
  val kb = bytes / 1024.0
  if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
  val mb = kb / 1024.0
  if (mb < 1024.0) return String.format(Locale.US, "%.2f MB", mb)
  val gb = mb / 1024.0
  return String.format(Locale.US, "%.2f GB", gb)
}

fun formatRate(bytesPerSec: Long): String {
  if (bytesPerSec < 1024L) return "$bytesPerSec B/s"
  val kb = bytesPerSec / 1024.0
  if (kb < 1024.0) return String.format(Locale.US, "%.0f KB/s", kb)
  val mb = kb / 1024.0
  return String.format(Locale.US, "%.1f MB/s", mb)
}
