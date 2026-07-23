package com.kuikly.kuiklyloading

import com.kuikly.kuiklyloading.base.BasePager
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.*
import com.tencent.kuikly.core.layout.FlexDirection
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import com.tencent.kuiklybase.loading.Loading
import com.tencent.kuiklybase.loading.LoadingSize

@Page("loading_local", supportInLocal = true)
internal class LoadingLocalDemoPage : BasePager() {

    private var isLoading by this.observable(false)

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            View {
                attr {
                    flex(1f)
                    flexDirection(FlexDirection.COLUMN)
                    backgroundColor(Color(0xFFF3F3F3))
                }
                DemoNavBar(ctx, "局部加载")
                Text {
                    attr {
                        margin(20f)
                        fontSize(14f)
                        color(Color(0xFF666666))
                        text("局部 Loading 覆盖卡片区域；由按钮手动开关，不自动关闭。")
                    }
                }
                DemoActionButton(
                    title = { if (ctx.isLoading) "关闭局部加载" else "开始局部加载" },
                ) {
                    ctx.isLoading = !ctx.isLoading
                }
                View {
                    attr {
                        margin(20f)
                        height(220f)
                        borderRadius(12f)
                        backgroundColor(Color.WHITE)
                    }
                    Loading(
                        loading = { ctx.isLoading },
                        config = {
                            text = "加载中..."
                            size = LoadingSize.MEDIUM
                        },
                    ) {
                        View {
                            attr {
                                absolutePositionAllZero()
                                allCenter()
                                padding(16f)
                            }
                            Text {
                                attr {
                                    text("这里是列表/卡片内容区域\n点击上方按钮开关局部遮罩")
                                    fontSize(15f)
                                    color(Color(0xFF333333))
                                    textAlignCenter()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
