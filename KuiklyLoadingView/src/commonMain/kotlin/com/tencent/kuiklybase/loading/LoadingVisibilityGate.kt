package com.tencent.kuiklybase.loading

import com.tencent.kuikly.core.base.PagerScope
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.timer.clearTimeout
import com.tencent.kuikly.core.timer.setTimeout

/**
 * Mount/visibility state machine for fullscreen [LoadingOverlay] and local [Loading].
 * Keeps the overlay mounted through exit opacity animation; optional enter delay for the first frame.
 */
internal class LoadingVisibilityGate(private val scope: PagerScope) {

    var mounted: Boolean by scope.observable(false)

    var visible: Boolean by scope.observable(false)

    private var hideRef: String? = null
    private var enterRef: String? = null
    /** Last desired visibility from [syncFrom]; used for edge-triggered show/hide. */
    private var lastWant: Boolean? = null

    fun show(animated: Boolean) {
        lastWant = true
        cancelHideAnim()
        cancelEnterAnim()
        mounted = true
        if (animated) {
            visible = false
            enterRef = scope.setTimeout(ENTER_DELAY_MS) {
                enterRef = null
                visible = true
            }
        } else {
            visible = true
        }
    }

    fun hide(animated: Boolean, durationSec: Float, onFinish: () -> Unit = {}) {
        lastWant = false
        cancelEnterAnim()
        if (!mounted) return
        if (!animated) {
            visible = false
            mounted = false
            onFinish()
            return
        }
        visible = false
        cancelHideAnim()
        val ms = (durationSec * 1000f).toInt().coerceAtLeast(0)
        hideRef = scope.setTimeout(ms) {
            hideRef = null
            visible = false
            mounted = false
            onFinish()
        }
    }

    /**
     * Edge-triggered sync for declarative [Loading]: call from reactive attr while reading [want].
     * No-ops when the desired state is unchanged so re-subscriptions do not restart animations.
     */
    fun syncFrom(want: Boolean, animated: Boolean, durationSec: Float) {
        if (lastWant == want) return
        if (want) {
            show(animated)
        } else {
            hide(animated, durationSec)
        }
    }

    fun dispose() {
        cancelHideAnim()
        cancelEnterAnim()
        lastWant = false
        visible = false
        mounted = false
    }

    private fun cancelHideAnim() {
        hideRef?.let { scope.clearTimeout(it) }
        hideRef = null
    }

    private fun cancelEnterAnim() {
        enterRef?.let { scope.clearTimeout(it) }
        enterRef = null
    }

    private companion object {
        const val ENTER_DELAY_MS = 16
    }
}
