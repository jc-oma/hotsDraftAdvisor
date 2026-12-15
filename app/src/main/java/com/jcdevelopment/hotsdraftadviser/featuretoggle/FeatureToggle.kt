package com.jcdevelopment.hotsdraftadviser.featuretoggle

import com.jcdevelopment.hotsdraftadviser.BuildConfig

/**
 * Enum defining all feature toggles in the application.
 *
 * Each feature toggle specifies whether it is enabled in Debug and Release builds.
 * Upcoming feature toggles should be added here for central management.
 *
 * @param enabledInDebug Whether the feature is enabled in Debug builds
 * @param enabledInRelease Whether the feature is enabled in Release builds
 */
enum class FeatureToggle(
    val enabledInDebug: Boolean,
    val enabledInRelease: Boolean,
) {
    /**
     * Controls whether the Streaming Mode option (live video stream recognition) is enabled and visible.
     */
    STREAMING_MODE(
        enabledInDebug = false,
        enabledInRelease = false
    );

    /**
     * Calculates whether the toggle is currently active for the current build variant.
     */
    val isEnabled: Boolean
        get() = if (BuildConfig.DEBUG) enabledInDebug else enabledInRelease
}

/**
 * Central manager object for querying feature toggle states throughout the app.
 */
object FeatureToggles {
    /**
     * Helper to check if a specific [FeatureToggle] is enabled.
     */
    fun isEnabled(toggle: FeatureToggle): Boolean = toggle.isEnabled

    /**
     * Convenience getter for [FeatureToggle.STREAMING_MODE].
     */
    val isStreamingModeEnabled: Boolean
        get() = FeatureToggle.STREAMING_MODE.isEnabled
}
