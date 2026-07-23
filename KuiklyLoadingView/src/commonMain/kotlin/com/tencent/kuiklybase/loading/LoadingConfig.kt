package com.tencent.kuiklybase.loading

import com.tencent.kuiklybase.loading.slot.LoadingSlotOptions
import com.tencent.kuiklybase.loading.theme.LoadingThemeOptions

/**
 * Loading configuration (behavior + appearance on one Config).
 * Single source of truth for declarative DSL and [LoadingOverlay] defaults.
 */
class LoadingConfig {
    val theme = LoadingThemeOptions()
    val slots = LoadingSlotOptions()

    /** Tip text below/beside the indicator. Empty = no tip. */
    var text: String = ""

    var size: LoadingSize = LoadingSize.MEDIUM
    var layout: LoadingLayout = LoadingLayout.VERTICAL
    var indicatorTheme: LoadingIndicatorTheme = LoadingIndicatorTheme.CIRCULAR

    /** Enable opacity show/hide animation. */
    var animated: Boolean = true

    /**
     * Default auto-hide delay (ms) for [LoadingController.show] when `timeoutMs` is omitted.
     * `<=0` means no auto-hide.
     */
    var timeoutMs: Int = 0

    fun theme(block: LoadingThemeOptions.() -> Unit) {
        theme.apply(block)
    }

    fun slots(block: LoadingSlotOptions.() -> Unit) {
        slots.apply(block)
    }

    /** Shallow copy used when merging Controller session overrides onto Overlay config. */
    internal fun copy(): LoadingConfig {
        val src = this
        return LoadingConfig().apply {
            text = src.text
            size = src.size
            layout = src.layout
            indicatorTheme = src.indicatorTheme
            animated = src.animated
            timeoutMs = src.timeoutMs
            theme {
                brandColor = src.theme.brandColor
                maskColor = src.theme.maskColor
                panelColor = src.theme.panelColor
                textColor = src.theme.textColor
                localTextColor = src.theme.localTextColor
                localMaskColor = src.theme.localMaskColor
                panelRadius = src.theme.panelRadius
                panelPaddingH = src.theme.panelPaddingH
                panelPaddingV = src.theme.panelPaddingV
                textFontSize = src.theme.textFontSize
                animationDuration = src.theme.animationDuration
                showPanel = src.theme.showPanel
            }
            slots {
                indicator = src.slots.indicator
                tip = src.slots.tip
            }
        }
    }
}
