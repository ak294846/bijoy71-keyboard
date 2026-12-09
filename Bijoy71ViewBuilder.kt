package com.bijoy71.ime

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout

object Bijoy71ViewBuilder {
    fun build(
        context: Context,
        theme: ThemeConfig.ThemePalette,
        heightScale: Float,
        keyRadiusDp: Float,
        keyGapDp: Float,
        showNumberRow: Boolean,
        oneHandedMode: String,
        onKeyAction: (String, String) -> Unit,
        onBackspace: () -> Unit,
        onVoiceStart: (String) -> Unit,
        onGifSelected: (Uri) -> Unit
    ): LinearLayout {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(safeColor(theme.backgroundHex, Color.parseColor("#11161F")))
            setPadding(dp(context, 4f), dp(context, 6f), dp(context, 4f), dp(context, 8f))
        }

        val rows = mutableListOf<List<String>>()
        if (showNumberRow) {
            rows.add(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"))
        }
        rows.add(listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"))
        rows.add(listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"))
        rows.add(listOf("z", "x", "c", "v", "b", "n", "m", "⌫"))

        val keyHeight = dp(context, 44f * heightScale)
        val gapPx = dp(context, keyGapDp)
        val radiusPx = dp(context, keyRadiusDp).toFloat()

        for (row in rows) {
            val rowLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = gapPx }
            }
            for (label in row) {
                val btn = Button(context).apply {
                    text = label
                    isAllCaps = false
                    setTextColor(safeColor(theme.keyTextHex, Color.WHITE))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                    background = GradientDrawable().apply {
                        setColor(safeColor(theme.keyBgHex, Color.parseColor("#232B38")))
                        cornerRadius = radiusPx
                    }
                    layoutParams = LinearLayout.LayoutParams(0, keyHeight, 1f).apply {
                        marginStart = gapPx / 2
                        marginEnd = gapPx / 2
                    }
                    setOnClickListener {
                        if (label == "⌫") onBackspace()
                        else onKeyAction("key-$label", label)
                    }
                }
                rowLayout.addView(btn)
            }
            root.addView(rowLayout)
        }

        // Bottom Space + Voice + Enter row
        val bottomRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val voiceBtn = Button(context).apply {
            text = "🎙"
            background = GradientDrawable().apply {
                setColor(safeColor(theme.specialKeyBgHex, Color.parseColor("#19202B")))
                cornerRadius = radiusPx
            }
            layoutParams = LinearLayout.LayoutParams(0, keyHeight, 1.2f).apply {
                marginEnd = gapPx
            }
            setOnClickListener { onVoiceStart("bn-BD") }
        }
        val spaceBtn = Button(context).apply {
            text = "Bijoy 71"
            isAllCaps = false
            setTextColor(safeColor(theme.keyTextHex, Color.WHITE))
            background = GradientDrawable().apply {
                setColor(safeColor(theme.keyBgHex, Color.parseColor("#232B38")))
                cornerRadius = radiusPx
            }
            layoutParams = LinearLayout.LayoutParams(0, keyHeight, 4f).apply {
                marginEnd = gapPx
            }
            setOnClickListener { onKeyAction("space", " ") }
        }
        val enterBtn = Button(context).apply {
            text = "↵"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(safeColor(theme.accentHex, Color.parseColor("#0D9488")))
                cornerRadius = radiusPx
            }
            layoutParams = LinearLayout.LayoutParams(0, keyHeight, 1.4f)
            setOnClickListener { onKeyAction("enter", "
") }
        }

        bottomRow.addView(voiceBtn)
        bottomRow.addView(spaceBtn)
        bottomRow.addView(enterBtn)
        root.addView(bottomRow)
        return root
    }

    private fun dp(context: Context, value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics).toInt()

    private fun safeColor(hex: String, fallback: Int): Int =
        try { Color.parseColor(hex) } catch (_: Exception) { fallback }
}
