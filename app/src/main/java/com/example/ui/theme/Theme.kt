package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppThemeMode

private val UsbDarkColorScheme =
  darkColorScheme(
    primary = ElectricTeal,
    onPrimary = OnElectricTeal,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = OnTealContainerDark,
    secondary = SignalBlue,
    onSecondary = Color.White,
    secondaryContainer = BlueContainerDark,
    onSecondaryContainer = OnBlueContainerDark,
    tertiary = AmberStandby,
    onTertiary = Color(0xFF281800),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    error = CoralError,
    onError = Color.White,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = GraphiteSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = Color(0xFF101216),
    surfaceContainer = GraphiteSurface,
    surfaceContainerHigh = SlateCard,
    surfaceContainerHighest = SlateElevated,
    outline = Color(0xFF3E4556),
    outlineVariant = HairlineDark,
  )

private val UsbLightColorScheme =
  lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = OnTealContainerLight,
    secondary = Color(0xFF1D63D8),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE8FF),
    onSecondaryContainer = Color(0xFF0A2A66),
    tertiary = Color(0xFFB46B00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE7BE),
    onTertiaryContainer = Color(0xFF3B2200),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = SilverBg,
    onBackground = TextPrimaryLight,
    surface = PureSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = MistCard,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = PureSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = PureSurface,
    surfaceContainerHigh = MistCard,
    surfaceContainerHighest = Color(0xFFDFE6F0),
    outline = Color(0xFF8C97A8),
    outlineVariant = HairlineLight,
  )

private val UsbShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun UsbTetherTheme(
  themeMode: AppThemeMode = AppThemeMode.DARK,
  isKhmer: Boolean = true,
  content: @Composable () -> Unit,
) {
  val darkTheme =
    when (themeMode) {
      AppThemeMode.DARK -> true
      AppThemeMode.LIGHT -> false
      AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val colorScheme = if (darkTheme) UsbDarkColorScheme else UsbLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = appTypography(isKhmer = isKhmer),
    shapes = UsbShapes,
    content = content,
  )
}
