package com.bijoy71.ime

object BengaliPhoneticEngine {
    private val quickWords = mapOf(
        "ami" to "আমি",
        "tumi" to "তুমি",
        "bangla" to "বাংলা",
        "dhonnobad" to "ধন্যবাদ",
        "kemon" to "কেমন",
        "acho" to "আছো",
        "valobashi" to "ভালোবাসি"
    )

    fun transliterate(input: String): String {
        val lower = input.lowercase()
        return quickWords[lower] ?: input
    }
}
