package com.kuikly.kuiklyloading.base

import com.tencent.kuikly.core.module.Module
import com.tencent.kuikly.core.pager.Pager

internal abstract class BasePager : Pager() {

    override fun createExternalModules(): Map<String, Module>? {
        val externalModules = hashMapOf<String, Module>()
        externalModules[BridgeModule.MODULE_NAME] = BridgeModule()
        return externalModules
    }

    override fun debugUIInspector(): Boolean = false
}
