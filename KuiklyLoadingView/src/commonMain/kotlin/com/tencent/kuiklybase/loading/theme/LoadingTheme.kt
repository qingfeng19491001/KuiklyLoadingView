package com.tencent.kuiklybase.loading.theme

/**
 * Mutable theme options. Call [resolved] to obtain an immutable snapshot.
 */
class LoadingThemeOptions {
    /** Brand accent for spinner / dots */
    var brandColor: Long = 0xFF0052D9
    /** Fullscreen / local mask color */
    var maskColor: Long = 0x99000000
    /** Toast panel background */
    var panelColor: Long = 0xE6000000
    /** Tip text color on panel */
    var textColor: Long = 0xFFFFFFFF
    /** Tip text color for light/local context */
    var localTextColor: Long = 0xFF666666
    /** Local overlay fill */
    var localMaskColor: Long = 0x33FFFFFF
    /** Panel corner radius (dp) */
    var panelRadius: Float = 12f
    /** Panel horizontal padding */
    var panelPaddingH: Float = 24f
    /** Panel vertical padding */
    var panelPaddingV: Float = 20f
    /** Tip font size */
    var textFontSize: Float = 14f
    /** Show/hide animation duration in seconds */
    var animationDuration: Float = 0.2f
    /** Whether fullscreen uses the dark toast panel */
    var showPanel: Boolean = true

    fun resolved(): LoadingTheme = LoadingTheme(
        brandColor = brandColor,
        maskColor = maskColor,
        panelColor = panelColor,
        textColor = textColor,
        localTextColor = localTextColor,
        localMaskColor = localMaskColor,
        panelRadius = panelRadius,
        panelPaddingH = panelPaddingH,
        panelPaddingV = panelPaddingV,
        textFontSize = textFontSize,
        animationDuration = animationDuration,
        showPanel = showPanel,
    )
}

/** Immutable theme snapshot consumed by the renderer. */
data class LoadingTheme(
    val brandColor: Long,
    val maskColor: Long,
    val panelColor: Long,
    val textColor: Long,
    val localTextColor: Long,
    val localMaskColor: Long,
    val panelRadius: Float,
    val panelPaddingH: Float,
    val panelPaddingV: Float,
    val textFontSize: Float,
    val animationDuration: Float,
    val showPanel: Boolean,
)
