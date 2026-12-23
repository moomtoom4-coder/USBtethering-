package com.example.service

import android.app.PendingIntent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.R
import com.example.data.SystemTetherIntents
import com.example.data.TetherStatus
import com.example.data.UsbNetworkMonitor

/**
 * Quick Settings tile for the Huawei MatePad 11 SE Control Panel / Notification Shade.
 * Shows live USB status and launches USB Tethering settings in one tap.
 */
class UsbTetherTileService : TileService() {

  override fun onStartListening() {
    super.onStartListening()
    updateTileState()
  }

  override fun onClick() {
    super.onClick()
    val intent = SystemTetherIntents.buildTetherSettingsIntent(this)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      val pi =
        PendingIntent.getActivity(
          this,
          10,
          intent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      startActivityAndCollapse(pi)
    } else {
      @Suppress("DEPRECATION") startActivityAndCollapse(intent)
    }
  }

  private fun updateTileState() {
    val tile = qsTile ?: return
    val monitor = UsbNetworkMonitor(this)
    val usb = monitor.readUsbHardwareState()
    val net = monitor.readNetworkSnapshot()
    val status = monitor.computeStatus(usb, net)

    tile.label = getString(R.string.tile_label)
    when (status) {
      TetherStatus.USB_TETHERING_ACTIVE -> {
        tile.state = Tile.STATE_ACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          tile.subtitle = net.activeTetherInterface ?: "Active"
        }
      }
      TetherStatus.USB_READY -> {
        tile.state = Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          tile.subtitle = "USB Ready"
        }
      }
      else -> {
        tile.state = Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          tile.subtitle = "Unplugged"
        }
      }
    }
    tile.updateTile()
  }
}
