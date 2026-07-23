package com.kuikly.kuiklyloading

import com.kuikly.kuiklyloading.base.BasePager
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.*
import com.tencent.kuikly.core.base.ViewContainer
import com.tencent.kuikly.core.layout.FlexDirection
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.timer.setTimeout
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import com.tencent.kuiklybase.loading.Loading
import com.tencent.kuiklybase.loading.LoadingController
import com.tencent.kuiklybase.loading.LoadingOverlay

@Page("loading_ux", supportInLocal = true)
internal class LoadingUxDemoPage : BasePager() {

    private val loading = LoadingController(this)
    private var localLoading by this.observable(false)
    private var blockTouch by this.observable(true)
    private var tapCount by this.observable(0)

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            View {
                attr {
                    flex(1f)
                    flexDirection(FlexDirection.COLUMN)
                    backgroundColor(Color(0xFFF3F3F3))
                }
                DemoNavBar(ctx, "交互体验")
                Text {
                    attr {
                        margin(20f)
                        fontSize(14f)
                        color(Color(0xFF666666))
                        text("全屏 Modal 始终拦截背景交互；局部可关闭拦截以验证底层仍可点击。显隐动画跟随 theme.animationDuration。")
                    }
                }
                DemoActionButton("全屏加载（拦截触摸）") {
                    ctx.loading.show(text = "请稍候", timeoutMs = 2000)
                }
                DemoActionButton(
                    title = {
                        if (ctx.blockTouch) "局部：拦截开启（点切换）" else "局部：拦截关闭（点切换）"
                    },
                    color = 0xFF00A870,
                ) {
                    ctx.blockTouch = !ctx.blockTouch
                }
                DemoActionButton(
                    title = { if (ctx.localLoading) "关闭局部加载" else "打开局部加载" },
                    color = 0xFF6C5CE7,
                ) {
                    ctx.localLoading = !ctx.localLoading
                    if (ctx.localLoading) {
                        ctx.setTimeout(4000) { ctx.localLoading = false }
                    }
                }
                Text {
                    attr {
                        marginLeft(20f)
                        marginBottom(8f)
                        fontSize(13f)
                        color(Color(0xFF999999))
                        text("底层点击次数：${ctx.tapCount}")
                    }
                }
                View {
                    attr {
                        margin(20f)
                        height(180f)
                        borderRadius(12f)
                        backgroundColor(Color.WHITE)
                    }
                    event {
                        click { ctx.tapCount = ctx.tapCount + 1 }
                    }
                    Loading(
                        loading = { ctx.localLoading },
                        blockTouch = { ctx.blockTouch },
                        config = {
                            text = "局部加载"
                            animated = true
                        },
                    ) {
                        LocalUxContent()
                    }
                }
                LoadingOverlay(ctx.loading)
            }
        }
    }

    override fun pageWillDestroy() {
        loading.dispose()
        super.pageWillDestroy()
    }
}

private fun ViewContainer<*, *>.LocalUxContent() {
    View {
        attr {
            absolutePositionAllZero()
            allCenter()
        }
        Text {
            attr {
                text("点我增加计数（拦截开启时加载中不可点）")
                fontSize(14f)
                color(Color(0xFF333333))
                textAlignCenter()
            }
        }
    }
}
