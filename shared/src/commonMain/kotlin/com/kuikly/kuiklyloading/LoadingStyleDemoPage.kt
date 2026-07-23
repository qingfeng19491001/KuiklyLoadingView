package com.kuikly.kuiklyloading

import com.kuikly.kuiklyloading.base.BasePager
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.*
import com.tencent.kuikly.core.layout.FlexDirection
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import com.tencent.kuiklybase.loading.LoadingController
import com.tencent.kuiklybase.loading.LoadingIndicatorTheme
import com.tencent.kuiklybase.loading.LoadingLayout
import com.tencent.kuiklybase.loading.LoadingOverlay
import com.tencent.kuiklybase.loading.LoadingSize

@Page("loading_style", supportInLocal = true)
internal class LoadingStyleDemoPage : BasePager() {

    private val loading = LoadingController(this)

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            View {
                attr {
                    flex(1f)
                    flexDirection(FlexDirection.COLUMN)
                    backgroundColor(Color(0xFFF3F3F3))
                }
                DemoNavBar(ctx, "指示器样式")
                Text {
                    attr {
                        margin(20f)
                        fontSize(14f)
                        color(Color(0xFF666666))
                        text("对比 Circular / Spinner / Dots；首末两项均为 Circular，差别在垂直布局与水平布局。")
                    }
                }
                DemoActionButton("Circular · 垂直布局") {
                    ctx.loading.show(
                        text = "垂直：指示器在上",
                        indicatorTheme = LoadingIndicatorTheme.CIRCULAR,
                        layout = LoadingLayout.VERTICAL,
                        timeoutMs = 2500,
                    )
                }
                DemoActionButton("Spinner", 0xFF0052D9) {
                    ctx.loading.show(
                        text = "Spinner",
                        indicatorTheme = LoadingIndicatorTheme.SPINNER,
                        size = LoadingSize.LARGE,
                        timeoutMs = 2500,
                    )
                }
                DemoActionButton("Dots", 0xFF00A870) {
                    ctx.loading.show(
                        text = "Dots",
                        indicatorTheme = LoadingIndicatorTheme.DOTS,
                        timeoutMs = 2500,
                    )
                }
                DemoActionButton("Circular · 水平布局", 0xFFE37318) {
                    ctx.loading.show(
                        text = "水平：指示器在左",
                        layout = LoadingLayout.HORIZONTAL,
                        indicatorTheme = LoadingIndicatorTheme.CIRCULAR,
                        timeoutMs = 2500,
                    )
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
