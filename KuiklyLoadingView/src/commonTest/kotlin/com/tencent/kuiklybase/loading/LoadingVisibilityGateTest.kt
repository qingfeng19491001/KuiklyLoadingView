package com.tencent.kuiklybase.loading

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LoadingVisibilityGateTest {

    @Test
    fun showWithoutAnimation_setsMountedAndVisible() {
        val scope = TestPagerScope("gate-show")
        val gate = LoadingVisibilityGate(scope)

        gate.show(animated = false)

        assertTrue(gate.mounted)
        assertTrue(gate.visible)
    }

    @Test
    fun hideWithoutAnimation_unmountsImmediately() {
        val scope = TestPagerScope("gate-hide")
        val gate = LoadingVisibilityGate(scope)
        gate.show(animated = false)

        var finished = false
        gate.hide(animated = false, durationSec = 0.2f) { finished = true }

        assertFalse(gate.mounted)
        assertFalse(gate.visible)
        assertTrue(finished)
    }

    @Test
    fun showReentrant_cancelsPendingHide() {
        val scope = TestPagerScope("gate-reentrant")
        val gate = LoadingVisibilityGate(scope)
        gate.show(animated = false)
        gate.hide(animated = true, durationSec = 1f)

        assertTrue(gate.mounted)
        assertFalse(gate.visible)

        gate.show(animated = false)

        assertTrue(gate.mounted)
        assertTrue(gate.visible)
    }

    @Test
    fun syncFrom_isEdgeTriggered() {
        val scope = TestPagerScope("gate-sync")
        val gate = LoadingVisibilityGate(scope)

        gate.syncFrom(want = false, animated = false, durationSec = 0.2f)
        assertFalse(gate.mounted)

        gate.syncFrom(want = true, animated = false, durationSec = 0.2f)
        assertTrue(gate.mounted)
        assertTrue(gate.visible)

        // same want — no-op (would otherwise restart animation)
        gate.syncFrom(want = true, animated = false, durationSec = 0.2f)
        assertTrue(gate.mounted)

        gate.syncFrom(want = false, animated = false, durationSec = 0.2f)
        assertFalse(gate.mounted)
        assertFalse(gate.visible)
    }

    @Test
    fun dispose_clearsState() {
        val scope = TestPagerScope("gate-dispose")
        val gate = LoadingVisibilityGate(scope)
        gate.show(animated = false)

        gate.dispose()

        assertFalse(gate.mounted)
        assertFalse(gate.visible)
    }
}
