package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/**
 * Safely launches system tethering, hotspot, developer USB configuration, and Huawei
 * HarmonyOS/EMUI settings screens without requiring privileged permissions.
 */
object SystemTetherIntents {

  fun openTetherSettings(context: Context): Boolean {
    val candidates =
      listOf(
        // Direct Android / Huawei EMUI / HarmonyOS TetherSettings activities
        Intent(Intent.ACTION_MAIN).apply {
          component = ComponentName("com.android.settings", "com.android.settings.TetherSettings")
        },
        Intent(Intent.ACTION_MAIN).apply {
          component =
            ComponentName(
              "com.android.settings",
              "com.android.settings.Settings\$TetherSettingsActivity",
            )
        },
        Intent(Intent.ACTION_MAIN).apply {
          component =
            ComponentName(
              "com.android.settings",
              "com.android.settings.Settings\$WirelessSettingsActivity",
            )
        },
        Intent(Intent.ACTION_MAIN).apply {
          component =
            ComponentName(
              "com.android.settings",
              "com.android.settings.Settings\$NetworkDashboardActivity",
            )
        },
        Intent(Settings.ACTION_WIRELESS_SETTINGS),
        Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
      )
    return tryStartFirst(context, candidates)
  }

  fun openHotspotSettings(context: Context): Boolean {
    val candidates =
      listOf(
        Intent(Intent.ACTION_MAIN).apply {
          component =
            ComponentName(
              "com.android.settings",
              "com.android.settings.Settings\$WifiApSettingsActivity",
            )
        },
        Intent(Intent.ACTION_MAIN).apply {
          component =
            ComponentName(
              "com.android.settings",
              "com.android.settings.Settings\$TetherSettingsActivity",
            )
        },
        Intent(Intent.ACTION_MAIN).apply {
          component = ComponentName("com.android.settings", "com.android.settings.TetherSettings")
        },
        Intent(Settings.ACTION_WIRELESS_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
      )
    return tryStartFirst(context, candidates)
  }

  fun openDeveloperOptions(context: Context): Boolean {
    val candidates =
      listOf(
        Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
        Intent(Settings.ACTION_DEVICE_INFO_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
      )
    return tryStartFirst(context, candidates)
  }

  fun openAboutTablet(context: Context): Boolean {
    val candidates =
      listOf(
        Intent(Settings.ACTION_DEVICE_INFO_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
      )
    return tryStartFirst(context, candidates)
  }

  fun openBatteryOptimizationSettings(context: Context): Boolean {
    val candidates =
      listOf(
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
          data = Uri.fromParts("package", context.packageName, null)
        },
        Intent(Settings.ACTION_SETTINGS),
      )
    return tryStartFirst(context, candidates)
  }

  fun openAppNotificationSettings(context: Context): Boolean {
    val candidates =
      buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          add(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
              putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
          )
        }
        add(
          Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
          }
        )
        add(Intent(Settings.ACTION_SETTINGS))
      }
    return tryStartFirst(context, candidates)
  }

  fun buildTetherSettingsIntent(context: Context): Intent {
    val candidates =
      listOf(
        Intent(Intent.ACTION_MAIN).apply {
          component =
            ComponentName(
              "com.android.settings",
              "com.android.settings.Settings\$TetherSettingsActivity",
            )
        },
        Intent(Intent.ACTION_MAIN).apply {
          component = ComponentName("com.android.settings", "com.android.settings.TetherSettings")
        },
        Intent(Settings.ACTION_WIRELESS_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
      )
    val pm = context.packageManager
    for (intent in candidates) {
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
      if (intent.resolveActivity(pm) != null) {
        return intent
      }
    }
    return Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }

  private fun tryStartFirst(context: Context, intents: List<Intent>): Boolean {
    for (intent in intents) {
      try {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
      } catch (_: Exception) {
        // Try the next compatible settings screen
      }
    }
    return false
  }
}
