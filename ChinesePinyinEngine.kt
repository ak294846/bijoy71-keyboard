package com.bijoy71.ime

object ChinesePinyinEngine {
    private val pinyinDict = mapOf(
        "nihao" to "你好",
        "xiexie" to "谢谢",
        "woaini" to "我爱你",
        "zhongguo" to "中国",
        "pengyou" to "朋友",
        "zaijian" to "再见"
    )

    fun transliterate(input: String): String {
        val lower = input.lowercase()
        return pinyinDict[lower] ?: input
    }
}
