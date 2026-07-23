package com.tencent.kuiklybase.loading

import com.tencent.kuikly.core.base.PagerScope
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.timer.clearTimeout
import com.tencent.kuikly.core.timer.setTimeout

/**
 * Imperative show/hide controller for fullscreen [LoadingOverlay].
 *
 * Appearance defaults come from the Overlay [LoadingConfig] (single source of truth).
 * Optional [show] parameters override Config for the current session only.
 *
 * Create with a page scope, e.g. `LoadingController(this)` inside a `Pager`.
 */
class LoadingController(private val scope: PagerScope) {

    internal val visibilityGate = LoadingVisibilityGate(scope)

    /** Logical visibility; drives opacity while [mounted] keeps Modal mounted for exit animation. */
    val visible: Boolean get() = visibilityGate.visible

    /** Tip text for the current session; empty falls back to Config.text. */
    var text: String by scope.observable("")

    /** True while the overlay remains mounted (including exit animation). */
    val mounted: Boolean get() = visibilityGate.mounted

    /**
     * Bumped on each [show] so overlay content rebuilds while Modal stays mounted
     * (via `vbind` on this value).
     */
    internal var contentEpoch: Int by scope.observable(0)

    // Session overrides (null = use bound Config)
    internal var overrideSize: LoadingSize? = null
    internal var overrideLayout: LoadingLayout? = null
    internal var overrideIndicatorTheme: LoadingIndicatorTheme? = null
    internal var overrideAnimated: Boolean? = null

    private var boundConfig: LoadingConfig? = null
    private var timeoutRef: String? = null

    /** Called by [LoadingOverlay] so Config.timeoutMs / theme duration are wired. */
    internal fun bindConfig(config: LoadingConfig) {
        boundConfig = config
    }

    /**
     * Show loading. Re-entrant: clears previous timeout and restarts.
     *
     * @param timeoutMs auto-hide delay; `null` uses [LoadingConfig.timeoutMs]; `<=0` disables
     * @param size / layout / indicatorTheme / animated `null` = use Overlay Config
     */
    fun show(
        text: String = "",
        timeoutMs: Int? = null,
        size: LoadingSize? = null,
        layout: LoadingLayout? = null,
        indicatorTheme: LoadingIndicatorTheme? = null,
        animated: Boolean? = null,
    ) {
        cancelTimeout()

        this.text = text
        overrideSize = size
        overrideLayout = layout
        overrideIndicatorTheme = indicatorTheme
        overrideAnimated = animated
        contentEpoch += 1

        visibilityGate.show(resolveAnimated())

        val effectiveTimeout = timeoutMs ?: (boundConfig?.timeoutMs ?: 0)
        if (effectiveTimeout > 0) {
            timeoutRef = scope.setTimeout(effectiveTimeout) {
                timeoutRef = null
                hide()
            }
        }
    }

    fun hide() {
        cancelTimeout()
        if (!mounted) {
            return
        }
        visibilityGate.hide(
            animated = resolveAnimated(),
            durationSec = animationDurationSec(),
            onFinish = ::finishHide,
        )
    }

    /** Update tip text for the current session (e.g. countdown); refreshes overlay content. */
    fun updateMessage(text: String) {
        this.text = text
        contentEpoch += 1
    }

    /** Cancel timers and unmount; call from [com.tencent.kuikly.core.pager.Pager.pageWillDestroy]. */
    fun dispose() {
        cancelTimeout()
        visibilityGate.dispose()
        finishHide()
    }

    internal fun resolveEffectiveConfig(base: LoadingConfig): LoadingConfig {
        return base.copy().apply {
            text = this@LoadingController.text.ifEmpty { base.text }
            size = overrideSize ?: base.size
            layout = overrideLayout ?: base.layout
            indicatorTheme = overrideIndicatorTheme ?: base.indicatorTheme
            animated = overrideAnimated ?: base.animated
        }
    }

    internal fun resolveAnimated(): Boolean =
        overrideAnimated ?: (boundConfig?.animated ?: true)

    private fun animationDurationSec(): Float =
        boundConfig?.theme?.animationDuration ?: 0.2f

    private fun finishHide() {
        overrideSize = null
        overrideLayout = null
        overrideIndicatorTheme = null
        overrideAnimated = null
    }

    private fun cancelTimeout() {
        timeoutRef?.let { scope.clearTimeout(it) }
        timeoutRef = null
    }
}

/** Convenience factory when the caller is already a [PagerScope] (e.g. Pager). */
fun PagerScope.LoadingController(): LoadingController = LoadingController(this)
