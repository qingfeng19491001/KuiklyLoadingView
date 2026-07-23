package com.kuikly.kuiklyloading.adapter

import android.content.Context
import android.graphics.Color
import com.tencent.kuikly.core.render.android.adapter.IKRColorParserAdapter
import com.kuikly.kuiklyloading.SkinIniFile

class KRColorParserAdapter(context: Context) : IKRColorParserAdapter {

    companion object {
        private const val COLOR_UNIQUE_ID = "_color_unique_id_"
        private const val COLOR_KUIKLY_TOKEN_PREFIX = "kuikly"
        private const val COLOR_SECTION = "Color"
    }

    private val colorIniFile = SkinIniFile(context).apply {
        load("configColor.ini")
    }

    override fun toColor(colorStr: String): Int? {
        if (!colorStr.contains(COLOR_UNIQUE_ID) && !colorStr.contains(COLOR_KUIKLY_TOKEN_PREFIX)) {
            return colorStr.toLongOrNull()?.toInt()
        }

        var token = colorStr
        if (colorStr.contains(COLOR_UNIQUE_ID)) {
            val index = colorStr.indexOf(COLOR_UNIQUE_ID)
            token = colorStr.substring(0, index)
        }

        val colorHex = colorIniFile.get(
            sectionName = COLOR_SECTION,
            sectionKey = token,
            defaultValue = null
        )
            ?: throw IllegalArgumentException("color token not found: token=$token, check configColor.ini")
        return Color.parseColor(colorHex)
    }
}