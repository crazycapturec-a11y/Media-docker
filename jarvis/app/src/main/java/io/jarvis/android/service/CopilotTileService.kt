// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Jarvis Contributors
// https://github.com/YOUR-GITHUB-USER/jarvis

package io.jarvis.android.service

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import io.jarvis.android.R
import io.jarvis.android.copilot.CopilotContextHolder
import io.jarvis.android.ui.SpotlightCopilotActivity

/**
 * Dedicated Quick Settings tile that launches Jarvis's silent Spotlight Command Bar
 * & 1-Tap Screen Copilot over the current app without altering the voice Start tile.
 */
class CopilotTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.let { tile ->
            tile.state = Tile.STATE_INACTIVE
            tile.subtitle = getString(R.string.copilot_tile_subtitle)
            tile.updateTile()
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        CopilotContextHolder.captureBeforeLaunch(this, ControlAccessibilityService.instance)
        val intent = Intent(this, SpotlightCopilotActivity::class.java)
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION,
            )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(
                PendingIntent.getActivity(
                    this,
                    102,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                ),
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
