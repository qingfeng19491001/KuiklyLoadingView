package com.tencent.kuiklybase.loading

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LoadingControllerTest {

    @Test
    fun showWithoutAnimation_mountsAndShows() {
        val scope = TestPagerScope("ctrl-show")
        val controller = LoadingController(scope)
        controller.bindConfig(LoadingConfig().apply { animated = false })

        controller.show(text = "loading")

        assertTrue(controller.mounted)
        assertTrue(controller.visible)
        assertEquals("loading", controller.text)
        assertEquals(1, controller.contentEpoch)
    }

    @Test
    fun showReentrant_bumpsContentEpoch() {
        val scope = TestPagerScope("ctrl-epoch")
        val controller = LoadingController(scope)
        controller.bindConfig(LoadingConfig().apply { animated = false })

        controller.show(text = "first")
        controller.show(text = "second", size = LoadingSize.SMALL)

        assertEquals(2, controller.contentEpoch)
        assertEquals("second", controller.text)
        assertEquals(LoadingSize.SMALL, controller.overrideSize)
    }

    @Test
    fun hideWithoutAnimation_clearsSessionOverrides() {
        val scope = TestPagerScope("ctrl-hide")
        val controller = LoadingController(scope)
        val base = LoadingConfig().apply {
            animated = false
            size = LoadingSize.LARGE
        }
        controller.bindConfig(base)
        controller.show(text = "x", size = LoadingSize.SMALL)

        controller.hide()

        assertFalse(controller.mounted)
        assertFalse(controller.visible)
        assertNull(controller.overrideSize)
    }

    @Test
    fun hideWhileAnimating_keepsMountedUntilFinish() {
        val scope = TestPagerScope("ctrl-hide-anim")
        val controller = LoadingController(scope)
        controller.bindConfig(LoadingConfig().apply {
            animated = true
            theme { animationDuration = 0.2f }
        })
        controller.show(text = "wait")

        controller.hide()

        assertTrue(controller.mounted)
        assertFalse(controller.visible)
    }

    @Test
    fun showReentrant_resetsVisibleWhenNotAnimated() {
        val scope = TestPagerScope("ctrl-reentrant")
        val controller = LoadingController(scope)
        controller.bindConfig(LoadingConfig().apply { animated = false })

        controller.show(text = "first")
        controller.hide()
        controller.show(text = "second")

        assertTrue(controller.mounted)
        assertTrue(controller.visible)
        assertEquals("second", controller.text)
    }

    @Test
    fun dispose_clearsMountedAndOverrides() {
        val scope = TestPagerScope("ctrl-dispose")
        val controller = LoadingController(scope)
        controller.bindConfig(LoadingConfig().apply { animated = false })
        controller.show(text = "x", size = LoadingSize.SMALL)

        controller.dispose()

        assertFalse(controller.mounted)
        assertFalse(controller.visible)
        assertNull(controller.overrideSize)
    }

    @Test
    fun hideWhenNotMounted_isNoOp() {
        val scope = TestPagerScope("ctrl-hide-idle")
        val controller = LoadingController(scope)
        controller.bindConfig(LoadingConfig())

        controller.hide()

        assertFalse(controller.mounted)
    }
}

/** Minimal PagerScope for unit tests (no native bridge). */
internal class TestPagerScope(override val pagerId: String) : com.tencent.kuikly.core.base.PagerScope
