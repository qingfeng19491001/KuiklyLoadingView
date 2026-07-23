package com.tencent.kuiklybase.loading

import com.tencent.kuikly.core.base.*
import com.tencent.kuikly.core.layout.FlexAlign
import com.tencent.kuikly.core.layout.FlexDirection
import com.tencent.kuikly.core.layout.FlexJustifyContent
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.timer.clearTimeout
import com.tencent.kuikly.core.timer.setTimeout
import com.tencent.kuikly.core.views.ActivityIndicator
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import com.tencent.kuiklybase.loading.theme.LoadingTheme

internal fun indicatorPixelSize(size: LoadingSize): Float = when (size) {
    LoadingSize.SMALL -> 20f
    LoadingSize.MEDIUM -> 28f
    LoadingSize.LARGE -> 36f
}

internal fun indicatorScale(size: LoadingSize): Float = when (size) {
    LoadingSize.SMALL -> 1.0f
    LoadingSize.MEDIUM -> 1.4f
    LoadingSize.LARGE -> 1.8f
}

/**
 * Default circular indicator — Kuikly ActivityIndicator (Issue requirement).
 */
internal fun ViewContainer<*, *>.DefaultCircularIndicator(
    size: LoadingSize,
    grayStyle: Boolean,
) {
    ActivityIndicator {
        attr {
            isGrayStyle(grayStyle)
            transform(Scale(indicatorScale(size), indicatorScale(size)))
        }
    }
}

/** Spinner: rotating spoke wheel. */
class LoadingSpinnerIndicatorView : ComposeView<LoadingSpinnerAttr, ComposeEvent>() {
    private var spinning by this.observable(false)

    override fun createAttr() = LoadingSpinnerAttr()
    override fun createEvent() = ComposeEvent()

    override fun body(): ViewBuilder {
        val ctx = this
        val s = ctx.attr.pixelSize
        val spoke = (s * 0.14f).coerceAtLeast(3f)
        return {
            View {
                attr {
                    size(s, s)
                    allCenter()
                    transform(Rotate(if (ctx.spinning) 360f else 0f))
                    animate(Animation.linear(0.8f).repeatForever(true), ctx.spinning)
                }
                for (i in 0 until 8) {
                    View {
                        attr {
                            positionAbsolute()
                            left(s / 2f - spoke / 2f)
                            top(s / 2f - spoke / 2f)
                            size(spoke, spoke)
                            borderRadius(spoke / 2f)
                            backgroundColor(Color(ctx.attr.color))
                            opacity(0.25f + i * 0.09f)
                            transform(
                                rotate = Rotate(i * 45f),
                                translate = Translate(0f, -(s * 0.32f) / spoke),
                                anchor = Anchor(0.5f, 0.5f),
                            )
                        }
                    }
                }
            }
        }
    }

    override fun viewDidLayout() {
        super.viewDidLayout()
        spinning = true
    }

    override fun viewWillUnload() {
        spinning = false
        super.viewWillUnload()
    }
}

class LoadingSpinnerAttr : ComposeAttr() {
    var pixelSize: Float = 28f
    var color: Long = 0xFF0052D9
}

fun ViewContainer<*, *>.LoadingSpinnerIndicator(init: LoadingSpinnerIndicatorView.() -> Unit) {
    addChild(LoadingSpinnerIndicatorView(), init)
}

/** Dots: three pulsing circles. */
class LoadingDotsIndicatorView : ComposeView<LoadingDotsAttr, ComposeEvent>() {
    private var phase by this.observable(0)
    private var tickRef: String? = null
    private var running = false

    override fun createAttr() = LoadingDotsAttr()
    override fun createEvent() = ComposeEvent()

    override fun body(): ViewBuilder {
        val ctx = this
        val d = ctx.attr.dotSize
        return {
            View {
                attr {
                    flexDirectionRow()
                    alignItems(FlexAlign.CENTER)
                }
                for (i in 0 until 3) {
                    View {
                        attr {
                            size(d, d)
                            borderRadius(d / 2f)
                            backgroundColor(Color(ctx.attr.color))
                            marginRight(if (i < 2) d * 0.6f else 0f)
                            val active = (ctx.phase % 3) == i
                            opacity(if (active) 1f else 0.35f)
                            transform(Scale(if (active) 1.2f else 0.85f, if (active) 1.2f else 0.85f))
                            animate(Animation.easeInOut(0.28f), ctx.phase)
                        }
                    }
                }
            }
        }
    }

    override fun viewDidLayout() {
        super.viewDidLayout()
        if (!running) {
            running = true
            tick()
        }
    }

    override fun viewWillUnload() {
        stopTick()
        super.viewWillUnload()
    }

    override fun viewDidUnload() {
        stopTick()
        super.viewDidUnload()
    }

    private fun tick() {
        if (!running) return
        tickRef = this.setTimeout(280) {
            tickRef = null
            if (!running) return@setTimeout
            phase = (phase + 1) % 3
            tick()
        }
    }

    private fun stopTick() {
        running = false
        tickRef?.let { this.clearTimeout(it) }
        tickRef = null
    }
}

class LoadingDotsAttr : ComposeAttr() {
    var dotSize: Float = 8f
    var color: Long = 0xFF0052D9
}

fun ViewContainer<*, *>.LoadingDotsIndicator(init: LoadingDotsIndicatorView.() -> Unit) {
    addChild(LoadingDotsIndicatorView(), init)
}

internal fun ViewContainer<*, *>.renderLoadingIndicator(
    config: LoadingConfig,
    theme: LoadingTheme,
    forPanel: Boolean,
) {
    val slot = config.slots.indicator
    if (slot != null) {
        slot(config)
        return
    }
    when (config.indicatorTheme) {
        LoadingIndicatorTheme.CIRCULAR -> {
            DefaultCircularIndicator(
                size = config.size,
                grayStyle = !forPanel,
            )
        }
        LoadingIndicatorTheme.SPINNER -> {
            LoadingSpinnerIndicator {
                attr {
                    pixelSize = indicatorPixelSize(config.size)
                    color = if (forPanel) theme.textColor else theme.brandColor
                }
            }
        }
        LoadingIndicatorTheme.DOTS -> {
            LoadingDotsIndicator {
                attr {
                    dotSize = indicatorPixelSize(config.size) * 0.28f
                    color = if (forPanel) theme.textColor else theme.brandColor
                }
            }
        }
    }
}

internal fun ViewContainer<*, *>.renderLoadingTip(
    config: LoadingConfig,
    theme: LoadingTheme,
    forPanel: Boolean,
) {
    val tipSlot = config.slots.tip
    if (tipSlot != null) {
        tipSlot(config)
        return
    }
    if (config.text.isEmpty()) return
    Text {
        attr {
            text(config.text)
            fontSize(theme.textFontSize)
            color(Color(if (forPanel) theme.textColor else theme.localTextColor))
            if (config.layout == LoadingLayout.VERTICAL) {
                marginTop(12f)
            } else {
                marginLeft(10f)
            }
        }
    }
}

/**
 * Shared content kernel: indicator + tip inside optional panel.
 */
internal fun ViewContainer<*, *>.renderLoadingContent(
    config: LoadingConfig,
    theme: LoadingTheme,
    forPanel: Boolean,
) {
    val usePanel = forPanel && theme.showPanel
    View {
        attr {
            if (config.layout == LoadingLayout.VERTICAL) {
                flexDirection(FlexDirection.COLUMN)
                alignItems(FlexAlign.CENTER)
                justifyContent(FlexJustifyContent.CENTER)
            } else {
                flexDirection(FlexDirection.ROW)
                alignItems(FlexAlign.CENTER)
                justifyContent(FlexJustifyContent.CENTER)
            }
            if (usePanel) {
                backgroundColor(Color(theme.panelColor))
                borderRadius(theme.panelRadius)
                padding(
                    theme.panelPaddingV,
                    theme.panelPaddingH,
                    theme.panelPaddingV,
                    theme.panelPaddingH,
                )
            }
        }
        renderLoadingIndicator(config, theme, forPanel = usePanel)
        renderLoadingTip(config, theme, forPanel = usePanel)
    }
}
