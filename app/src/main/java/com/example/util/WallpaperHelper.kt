package com.example.util

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.example.service.AuroraLiveWallpaperService

data class WallpaperPreset(
    val index: Int,
    val title: String,
    val subtitle: String,
    val isLive: Boolean
)

object WallpaperHelper {
    val presets: List<WallpaperPreset> = listOf(
        WallpaperPreset(0, "Android System", "Uses system static or live wallpaper", isLive = false),
        WallpaperPreset(1, "Cosmic Sky", "Deep slate-blue gradient", isLive = false),
        WallpaperPreset(2, "Velvet Lavender", "Rich twilight violet gradient", isLive = false),
        WallpaperPreset(3, "Emerald Mist", "Calm botanical emerald gradient", isLive = false),
        WallpaperPreset(4, "Minimal Pure", "Clean neutral backdrop", isLive = false),
        WallpaperPreset(5, "Live Aurora", "Animated aurora curtains & twinkling stars", isLive = true),
        WallpaperPreset(6, "Live Horizon Waves", "Fluid translucent waves & luminous glow", isLive = true),
        WallpaperPreset(7, "Live Stardust", "Parallax nebula & drifting light particles", isLive = true)
    )

    fun presetForIndex(index: Int): WallpaperPreset {
        return presets.firstOrNull { it.index == index } ?: presets.first()
    }

    fun isLivePreset(index: Int): Boolean = index >= 5

    fun getActiveSystemLiveWallpaperLabel(context: Context): String? {
        return runCatching {
            val info = WallpaperManager.getInstance(context).wallpaperInfo ?: return null
            info.loadLabel(context.packageManager)?.toString()?.takeIf { it.isNotBlank() }
                ?: info.serviceName
        }.getOrNull()
    }

    fun openLiveWallpaperChooser(context: Context) {
        val liveChooser = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(liveChooser)
            true
        }.getOrDefault(false)

        if (!launched) {
            openSystemWallpaperChooser(context)
        }
    }

    fun applyAuroraSystemLiveWallpaper(context: Context) {
        val component = ComponentName(context, AuroraLiveWallpaperService::class.java)
        val previewIntent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(previewIntent)
            true
        }.getOrDefault(false)

        if (!launched) {
            openLiveWallpaperChooser(context)
        }
    }

    fun openSystemWallpaperChooser(context: Context) {
        runCatching {
            val chooser = Intent.createChooser(
                Intent(Intent.ACTION_SET_WALLPAPER),
                "Choose Android Wallpaper"
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}
