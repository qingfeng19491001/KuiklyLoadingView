package com.tencent.kuiklybase.loading

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LoadingConfigTest {
    @Test
    fun defaultConfig() {
        val cfg = LoadingConfig()
        assertEquals(LoadingIndicatorTheme.CIRCULAR, cfg.indicatorTheme)
        assertEquals(LoadingSize.MEDIUM, cfg.size)
        assertEquals(LoadingLayout.VERTICAL, cfg.layout)
        assertTrue(cfg.animated)
        assertEquals(0, cfg.timeoutMs)
    }

    @Test
    fun themeResolved() {
        val cfg = LoadingConfig()
        cfg.theme {
            brandColor = 0xFF123456
            showPanel = false
            animationDuration = 1f
        }
        val snap = cfg.theme.resolved()
        assertEquals(0xFF123456, snap.brandColor)
        assertFalse(snap.showPanel)
        assertEquals(1f, snap.animationDuration)
    }

    @Test
    fun controllerMergesConfigAsSingleSource() {
        val scope = TestPagerScope("test-pager")
        val controller = LoadingController(scope)
        val base = LoadingConfig().apply {
            text = "from-config"
            size = LoadingSize.LARGE
            indicatorTheme = LoadingIndicatorTheme.DOTS
            animated = false
            timeoutMs = 5000
            layout = LoadingLayout.HORIZONTAL
        }
        controller.bindConfig(base)

        val merged = controller.resolveEffectiveConfig(base)
        assertEquals("from-config", merged.text)
        assertEquals(LoadingSize.LARGE, merged.size)
        assertEquals(LoadingIndicatorTheme.DOTS, merged.indicatorTheme)
        assertFalse(merged.animated)
        assertEquals(LoadingLayout.HORIZONTAL, merged.layout)

        controller.text = "session"
        controller.overrideSize = LoadingSize.SMALL
        controller.overrideIndicatorTheme = LoadingIndicatorTheme.SPINNER
        controller.overrideAnimated = true
        val session = controller.resolveEffectiveConfig(base)
        assertEquals("session", session.text)
        assertEquals(LoadingSize.SMALL, session.size)
        assertEquals(LoadingIndicatorTheme.SPINNER, session.indicatorTheme)
        assertTrue(session.animated)
        assertEquals(LoadingLayout.HORIZONTAL, session.layout)
    }

    @Test
    fun configCopyKeepsThemeAndSlots() {
        val cfg = LoadingConfig().apply {
            size = LoadingSize.SMALL
            theme { brandColor = 0xFFABCDEF }
            slots { tip = { } }
        }
        val copy = cfg.copy()
        assertEquals(LoadingSize.SMALL, copy.size)
        assertEquals(0xFFABCDEF, copy.theme.brandColor)
        assertFalse(copy.slots.tip == null)
        assertNull(copy.slots.indicator)
    }
}
