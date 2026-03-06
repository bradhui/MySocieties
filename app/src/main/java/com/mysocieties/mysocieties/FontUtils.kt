package com.mysocieties.mysocieties

import android.app.Activity
import android.content.res.Configuration
import android.util.DisplayMetrics

object FontUtils {
    fun applyFontScale(activity: Activity, scale: Float) {
        val configuration: Configuration = activity.resources.configuration
        configuration.fontScale = scale

        val metrics: DisplayMetrics = activity.resources.displayMetrics
        val wm = activity.windowManager
        wm.defaultDisplay.getMetrics(metrics)
        metrics.scaledDensity = configuration.fontScale * metrics.density

        activity.resources.updateConfiguration(configuration, metrics)
    }
}