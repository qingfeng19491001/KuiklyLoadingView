package com.kuikly.kuiklyloading

import com.kuikly.kuiklyloading.base.BasePager
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.*
import com.tencent.kuikly.core.layout.FlexDirection
import com.tencent.kuikly.core.timer.clearTimeout
import com.tencent.kuikly.core.timer.setTimeout
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import com.tencent.kuiklybase.loading.LoadingController
import com.tencent.kuiklybase.loading.LoadingOverlay

@Page("loading_basic", supportInLocal = true)
internal class LoadingBasicDemoPage : BasePager() {

    private val loading = LoadingController(this)
    private var countdownTickRef: String? = null

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            View {
                attr {
                    flex(1f)
                    flexDirection(FlexDirection.COLUMN)
                    backgroundColor(Color(0xFFF3F3F3))
                }
                DemoNavBar(ctx, "全屏加载")
                Text {
                    attr {
                        margin(20f)
                        fontSize(14f)
                        color(Color(0xFF666666))
                        text("全屏 Modal 会拦截页面点击，关闭依赖超时或业务侧 hide()；下方演示倒计时文案。")
                    }
                }
                DemoActionButton("显示加载框（2 秒后关闭）") {
                    ctx.clearCountdownTick()
                    ctx.loading.show(text = "加载中...", timeoutMs = 2000)
                }
                DemoActionButton("倒计时自动关闭", 0xFF00A870) {
                    ctx.showWithCountdown(seconds = 5)
                }
                LoadingOverlay(ctx.loading) {
                    text = "加载中..."
                }
            }
        }
    }

    private fun showWithCountdown(seconds: Int) {
        clearCountdownTick()
        var left = seconds.coerceAtLeast(1)
        loading.show(text = "请稍候（${left}s）", timeoutMs = left * 1000)
        scheduleCountdownTick(left)
    }

    private fun scheduleCountdownTick(left: Int) {
        if (left <= 1) return
        countdownTickRef = setTimeout(1000) {
            countdownTickRef = null
            val next = left - 1
            if (next > 0 && loading.mounted) {
                loading.updateMessage("请稍候（${next}s）")
                scheduleCountdownTick(next)
            }
        }
    }

    private fun clearCountdownTick() {
        countdownTickRef?.let { clearTimeout(it) }
        countdownTickRef = null
    }

    override fun pageWillDestroy() {
        clearCountdownTick()
        loading.dispose()
        super.pageWillDestroy()
    }
}
