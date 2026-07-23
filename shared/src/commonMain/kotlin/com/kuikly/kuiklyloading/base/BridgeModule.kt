package com.kuikly.kuiklyloading.base

import com.tencent.kuikly.core.module.CallbackFn
import com.tencent.kuikly.core.module.Module
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject

/**
 * Demo host bridge — only methods used by Loading demos.
 */
internal class BridgeModule : Module() {

    override fun moduleName(): String = MODULE_NAME

    fun toast(content: String) {
        val methodArgs = JSONObject()
        methodArgs.put("content", content)
        callNativeMethod(TOAST, methodArgs, null)
    }

    private fun callNativeMethod(methodName: String, data: JSONObject?, callbackFn: CallbackFn?) {
        toNative(
            false,
            methodName,
            data?.toString(),
            callbackFn,
            false
        )
    }

    companion object {
        const val MODULE_NAME = "HRBridgeModule"
        private const val TOAST = "toast"
    }
}
