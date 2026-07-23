package com.tencent.kuiklybase.loading.slot

import com.tencent.kuikly.core.base.ViewContainer
import com.tencent.kuiklybase.loading.LoadingConfig

typealias LoadingIndicatorSlot = ViewContainer<*, *>.(config: LoadingConfig) -> Unit
typealias LoadingTipSlot = ViewContainer<*, *>.(config: LoadingConfig) -> Unit

/**
 * Custom render slots. Priority: Slot > default renderer.
 */
class LoadingSlotOptions {
    /** Replace the default indicator (ActivityIndicator / spinner / dots). */
    var indicator: LoadingIndicatorSlot? = null
    /** Replace the default tip text. */
    var tip: LoadingTipSlot? = null
}
