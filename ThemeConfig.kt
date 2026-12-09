package com.bijoy71.ime

object ThemeConfig {
    data class ThemePalette(
        val id: String,
        val backgroundHex: String,
        val keyBgHex: String,
        val keyTextHex: String,
        val specialKeyBgHex: String,
        val accentHex: String
    )

    val activeTheme = ThemePalette(
        id = "obsidian-pro",
        backgroundHex = "#11161f",
        keyBgHex = "#232b38",
        keyTextHex = "#f1f5f9",
        specialKeyBgHex = "#19202b",
        accentHex = "#0d9488"
    )
}
