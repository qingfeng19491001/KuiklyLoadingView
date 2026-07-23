package com.kuikly.kuiklyloading

import com.kuikly.kuiklyloading.base.BasePager
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.*
import com.tencent.kuikly.core.layout.FlexDirection
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import com.tencent.kuiklybase.loading.LoadingController
import com.tencent.kuiklybase.loading.LoadingOverlay

@Page("loading_custom", supportInLocal = true)
internal class LoadingCustomDemoPage : BasePager() {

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
                DemoNavBar(ctx, "自定义 Slot")
                Text {
                    attr {
                        margin(20f)
                        fontSize(14f)
                        color(Color(0xFF666666))
                        text("通过 slots { indicator / tip } 替换默认渲染。")
                    }
                }
                DemoActionButton("显示自定义加载") {
                    ctx.loading.show(text = "正在同步…", timeoutMs = 2500)
                }
                LoadingOverlay(ctx.loading) {
                    slots {
                        indicator = {
                            View {
                                attr {
                                    size(48f, 48f)
                                    borderRadius(24f)
                                    backgroundColor(Color(0xFF0052D9))
                                    allCenter()
                                }
                                Text {
                                    attr {
                                        text("L")
                                        fontSize(20f)
                                        fontWeightBold()
                                        color(Color.WHITE)
                                    }
                                }
                            }
                        }
                        tip = { cfg ->
                            Text {
                                attr {
                                    text(if (cfg.text.isNotEmpty()) cfg.text else "自定义提示")
                                    fontSize(13f)
                                    color(Color(0xFFBBD3FB))
                                    marginTop(10f)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun pageWillDestroy() {
        loading.dispose()
        super.pageWillDestroy()
    }
}
