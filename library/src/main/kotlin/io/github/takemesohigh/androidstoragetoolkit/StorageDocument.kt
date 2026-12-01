package io.github.takemesohigh.androidstoragetoolkit

import android.net.Uri

data class StorageDocument(
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val size: Long?,
    val lastModified: Long?,
    val isDirectory: Boolean,
)
