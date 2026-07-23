package com.kuikly.kuiklyloading

import com.tencent.kuikly.core.base.*
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View

/**
 * Feature demo top bar — white background + Text("←").
 */
internal fun ViewContainer<*, *>.DemoNavBar(pager: Pager, title: String) {
    View {
        attr {
            paddingTop(pager.pageData.statusBarHeight)
            backgroundColor(Color.WHITE)
        }
        View {
            attr {
                height(44f)
                allCenter()
            }
            Text {
                attr {
                    text(title)
                    fontSize(17f)
                    fontWeightMedium()
                    color(Color(0xFF333333))
                }
            }
        }
        View {
            attr {
                positionAbsolute()
                top(pager.pageData.statusBarHeight + 10f)
                left(12f)
                size(32f, 24f)
                allCenter()
            }
            Text {
                attr {
                    text("←")
                    fontSize(20f)
                    color(Color(0xFF333333))
                }
            }
            event {
                click {
                    pager.acquireModule<RouterModule>(RouterModule.MODULE_NAME).closePage()
                }
            }
        }
    }
}

internal fun ViewContainer<*, *>.DemoActionButton(
    title: () -> String,
    color: Long = 0xFF0052D9,
    onClick: () -> Unit,
) {
    View {
        attr {
            height(44f)
            marginLeft(20f)
            marginRight(20f)
            marginBottom(12f)
            borderRadius(8f)
            backgroundColor(Color(color))
            allCenter()
        }
        Text {
            attr {
                text(title())
                fontSize(15f)
                color(Color.WHITE)
                fontWeightMedium()
            }
        }
        event {
            click { onClick() }
        }
    }
}

internal fun ViewContainer<*, *>.DemoActionButton(
    title: String,
    color: Long = 0xFF0052D9,
    onClick: () -> Unit,
) {
    DemoActionButton(title = { title }, color = color, onClick = onClick)
}
