package com.tencent.kuiklybase.loading

import com.tencent.kuikly.core.base.*
import com.tencent.kuikly.core.directives.vbind
import com.tencent.kuikly.core.directives.vif
import com.tencent.kuikly.core.layout.FlexAlign
import com.tencent.kuikly.core.layout.FlexDirection
import com.tencent.kuikly.core.layout.FlexJustifyContent
import com.tencent.kuikly.core.views.Modal
import com.tencent.kuikly.core.views.View
import com.tencent.kuiklybase.loading.theme.LoadingTheme

/**
 * Declarative **local** loading overlay over optional content.
 *
 * ```
 * Loading(loading = { isLoading }, blockTouch = { true }) {
 *     text = "加载中..."
 *     size = LoadingSize.MEDIUM
 * }
 * ```
 *
 * For fullscreen loading use [LoadingOverlay].
 * [blockTouch] is read in attr (reactive); fullscreen Modal always blocks interaction.
 *
 * Visibility uses the same mount/visible gate as fullscreen: overlay (and indicators)
 * are `vif`-unmounted when hidden so timers/animations stop.
 */
fun ViewContainer<*, *>.Loading(
    loading: () -> Boolean,
    blockTouch: () -> Boolean = { true },
    config: LoadingConfig.() -> Unit = {},
    content: (ViewContainer<*, *>.() -> Unit)? = null,
) {
    val cfg = LoadingConfig().apply(config)
    LocalLoadingLayer(
        loading = loading,
        blockTouch = blockTouch,
        config = cfg,
        content = content,
    )
}

/**
 * Fullscreen overlay bound to a [LoadingController].
 *
 * Place once near the page root; drive with `controller.show()` / `hide()`.
 * Config DSL is the appearance SSOT; [LoadingController.show] optional params override per session.
 * Call [LoadingController.dispose] from [com.tencent.kuikly.core.pager.Pager.pageWillDestroy].
 */
fun ViewContainer<*, *>.LoadingOverlay(
    controller: LoadingController,
    config: LoadingConfig.() -> Unit = {},
) {
    val base = LoadingConfig().apply(config)
    controller.bindConfig(base)
    val theme = base.theme.resolved()
    val gate = controller.visibilityGate
    FullscreenLoadingModal(
        mounted = { gate.mounted },
        panelVisible = { gate.visible },
        animated = { controller.resolveAnimated() },
        theme = theme,
    ) {
        vbind({ "${controller.contentEpoch}_${controller.text}" }) {
            renderLoadingContent(
                config = controller.resolveEffectiveConfig(base),
                theme = theme,
                forPanel = true,
            )
        }
    }
}

private fun ViewContainer<*, *>.LocalLoadingLayer(
    loading: () -> Boolean,
    blockTouch: () -> Boolean,
    config: LoadingConfig,
    content: (ViewContainer<*, *>.() -> Unit)?,
) {
    val theme = config.theme.resolved()
    val gate = LoadingVisibilityGate(this)

    View {
        attr {
            flex(1f)
        }
        content?.invoke(this)

        // Reactive sync: reading loading() in attr re-subscribes; gate.syncFrom is edge-triggered.
        View {
            attr {
                absolutePosition(top = 0f, left = 0f, bottom = 0f, right = 0f)
                size(0f, 0f)
                visibility(false)
                gate.syncFrom(loading(), config.animated, theme.animationDuration)
            }
        }

        vif({ gate.mounted }) {
            View {
                attr {
                    absolutePositionAllZero()
                    allCenter()
                    backgroundColor(Color(theme.localMaskColor))
                    val show = gate.visible
                    if (config.animated) {
                        opacity(if (show) 1f else 0f)
                        animate(Animation.easeInOut(theme.animationDuration), show)
                    }
                    touchEnable(show && blockTouch())
                }
                event {
                    click { }
                }
                renderLoadingContent(config, theme, forPanel = false)
            }
        }
    }
}

private fun ViewContainer<*, *>.FullscreenLoadingModal(
    mounted: () -> Boolean,
    panelVisible: () -> Boolean,
    animated: () -> Boolean,
    theme: LoadingTheme,
    content: ViewContainer<*, *>.() -> Unit,
) {
    vif(mounted) {
        Modal(true) {
            View {
                attr {
                    absolutePositionAllZero()
                    flexDirection(FlexDirection.COLUMN)
                    justifyContent(FlexJustifyContent.CENTER)
                    alignItems(FlexAlign.CENTER)
                    backgroundColor(Color(theme.maskColor))
                    if (animated()) {
                        val show = panelVisible()
                        opacity(if (show) 1f else 0f)
                        animate(Animation.easeInOut(theme.animationDuration), show)
                    }
                }
                event {
                    click { }
                }
                content()
            }
        }
    }
}
