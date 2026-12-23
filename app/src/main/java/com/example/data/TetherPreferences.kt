package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class TetherPreferences(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  var language: AppLanguage
    get() {
      val code = prefs.getString(KEY_LANGUAGE, AppLanguage.KHMER.code)
      return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.KHMER
    }
    set(value) {
      prefs.edit().putString(KEY_LANGUAGE, value.code).apply()
    }

  var themeMode: AppThemeMode
    get() {
      val id = prefs.getString(KEY_THEME, AppThemeMode.DARK.id)
      return AppThemeMode.entries.firstOrNull { it.id == id } ?: AppThemeMode.DARK
    }
    set(value) {
      prefs.edit().putString(KEY_THEME, value.id).apply()
    }

  var isMonitorEnabled: Boolean
    get() = prefs.getBoolean(KEY_MONITOR_ENABLED, false)
    set(value) {
      prefs.edit().putBoolean(KEY_MONITOR_ENABLED, value).apply()
    }

  var vibrateOnPlugIn: Boolean
    get() = prefs.getBoolean(KEY_VIBRATE_ON_PLUGIN, true)
    set(value) {
      prefs.edit().putBoolean(KEY_VIBRATE_ON_PLUGIN, value).apply()
    }

  fun loadLogs(): List<TetherLogEvent> {
    val raw = prefs.getString(KEY_LOGS, null) ?: return emptyList()
    return try {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val typeId = obj.optString("type")
          val type = LogEventType.entries.firstOrNull { it.id == typeId } ?: continue
          add(
            TetherLogEvent(
              id = obj.optLong("id", i.toLong()),
              timestampMillis = obj.optLong("ts", 0L),
              type = type,
              detail = obj.optString("detail", ""),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveLogs(logs: List<TetherLogEvent>) {
    val trimmed = logs.take(MAX_LOG_ITEMS)
    val array = JSONArray()
    trimmed.forEach { event ->
      val obj =
        JSONObject()
          .put("id", event.id)
          .put("ts", event.timestampMillis)
          .put("type", event.type.id)
          .put("detail", event.detail)
      array.put(obj)
    }
    prefs.edit().putString(KEY_LOGS, array.toString()).apply()
  }

  fun clearLogs() {
    prefs.edit().remove(KEY_LOGS).apply()
  }

  companion object {
    private const val PREFS_NAME = "usb_tether_se_prefs"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_MONITOR_ENABLED = "monitor_enabled"
    private const val KEY_VIBRATE_ON_PLUGIN = "vibrate_on_plugin"
    private const val KEY_LOGS = "event_logs"
    private const val MAX_LOG_ITEMS = 80
  }
}
