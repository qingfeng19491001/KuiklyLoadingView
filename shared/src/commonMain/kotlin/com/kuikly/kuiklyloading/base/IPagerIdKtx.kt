package com.kuikly.kuiklyloading.base

import com.tencent.kuikly.core.base.PagerScope

/** Page-scoped bridge access without manually threading pagerId. */
internal val PagerScope.bridgeModule: BridgeModule
    get() = Utils.bridgeModule(pagerId)
