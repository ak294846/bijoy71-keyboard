package com.bijoy71.ime

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout

/**
 * Bijoy 71 Offline Multilingual InputMethodService
 * Generated with user's custom theme, per-key haptics, offline voice & GIF support.
 */
class Bijoy71IMEService : InputMethodService() {

    private lateinit var feedbackManager: PerKeyHapticAudio
    private lateinit var offlineVoice: OfflineVoiceRecognizer
    private lateinit var keyboardContainer: LinearLayout
    private var activeLanguage: String = "bn-phonetic"
    private val enabledLanguages = listOf("bn-probhat", "en", "hi-phonetic", "ar", "es", "ja", "hi-inscript", "ur", "fr", "pt", "ru", "de", "ko", "tr", "ta", "bn-phonetic", "zh", "zh-hanzi")

    override fun onCreate() {
        super.onCreate()
        feedbackManager = PerKeyHapticAudio(
            context = this,
            soundEnabled = true,
            defaultProfile = "tactile",
            defaultVolume = 0.72f,
            hapticEnabled = true,
            defaultVibrationMs = 18L
        )
        offlineVoice = OfflineVoiceRecognizer(this)
    }

    override fun onCreateInputView(): View {
        keyboardContainer = Bijoy71ViewBuilder.build(
            context = this,
            theme = ThemeConfig.activeTheme,
            heightScale = 1.00f,
            keyRadiusDp = 8f,
            keyGapDp = 4f,
            showNumberRow = true,
            oneHandedMode = "off",
            onKeyAction = { keyId, text ->
                feedbackManager.triggerKey(keyId)
                commitTypedText(text)
            },
            onBackspace = {
                feedbackManager.triggerKey("backspace")
                currentInputConnection?.deleteSurroundingText(1, 0)
            },
            onVoiceStart = { locale ->
                feedbackManager.triggerKey("voice")
                offlineVoice.startOfflineDictation(locale) { recognizedText ->
                    currentInputConnection?.commitText("$recognizedText ", 1)
                }
            },
            onGifSelected = { gifUri ->
                feedbackManager.triggerKey("gif-send")
                OfflineGifContentProvider.commitGifToEditor(
                    inputConnection = currentInputConnection,
                    editorInfo = currentInputEditorInfo,
                    contentUri = gifUri
                )
            }
        )
        return keyboardContainer
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
    }

    private fun commitTypedText(text: String) {
        val ic = currentInputConnection ?: return
        when (activeLanguage) {
            "bn-phonetic" -> ic.commitText(BengaliPhoneticEngine.transliterate(text), 1)
            "zh" -> ic.commitText(ChinesePinyinEngine.transliterate(text), 1)
            else -> ic.commitText(text, 1)
        }
    }

    override fun onDestroy() {
        offlineVoice.release()
        feedbackManager.release()
        super.onDestroy()
    }
}
