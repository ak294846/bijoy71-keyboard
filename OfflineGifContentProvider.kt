package com.bijoy71.ime

import android.content.ClipDescription
import android.net.Uri
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat

object OfflineGifContentProvider {
    fun commitGifToEditor(
        inputConnection: InputConnection?,
        editorInfo: EditorInfo?,
        contentUri: Uri
    ) {
        if (inputConnection == null || editorInfo == null) return
        val info = InputContentInfoCompat(
            contentUri,
            ClipDescription("Bijoy 71 Offline GIF", arrayOf("image/gif")),
            null
        )
        InputConnectionCompat.commitContent(
            inputConnection,
            editorInfo,
            info,
            InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
            null
        )
    }
}
