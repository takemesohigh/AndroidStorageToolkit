package io.github.takemesohigh.androidstoragetoolkit

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets

class StorageToolkit(private val context: Context) {

    fun takePersistablePermission(
        uri: Uri,
        readAccess: Boolean = true,
        writeAccess: Boolean = true,
    ) {
        var flags = 0
        if (readAccess) flags = flags or android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        if (writeAccess) flags = flags or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        context.contentResolver.takePersistableUriPermission(uri, flags)
    }

    fun listChildren(parent: Uri): List<StorageDocument> {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
            parent,
            safDocumentId(parent),
        )
        val projection = arrayOf(
            Document.COLUMN_DOCUMENT_ID,
            Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE,
            Document.COLUMN_SIZE,
            Document.COLUMN_LAST_MODIFIED,
        )

        val result = mutableListOf<StorageDocument>()
        context.contentResolver.query(
            childrenUri,
            projection,
            null,
            null,
            null,
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(Document.COLUMN_DOCUMENT_ID)
            val nameIndex = cursor.getColumnIndexOrThrow(Document.COLUMN_DISPLAY_NAME)
            val mimeIndex = cursor.getColumnIndexOrThrow(Document.COLUMN_MIME_TYPE)
            val sizeIndex = cursor.getColumnIndex(Document.COLUMN_SIZE)
            val modifiedIndex = cursor.getColumnIndex(Document.COLUMN_LAST_MODIFIED)

            while (cursor.moveToNext()) {
                val id = cursor.getString(idIndex)
                val name = cursor.getString(nameIndex) ?: id
                val mime = cursor.getString(mimeIndex) ?: "application/octet-stream"
                val uri = DocumentsContract.buildDocumentUriUsingTree(parent, id)
                result += StorageDocument(
                    uri = uri,
                    name = name,
                    mimeType = mime,
                    size = cursor.optionalLong(sizeIndex),
                    lastModified = cursor.optionalLong(modifiedIndex),
                    isDirectory = mime == Document.MIME_TYPE_DIR,
                )
            }
        } ?: throw IOException("Failed to query SAF children")
        return result
    }

    fun findChild(parent: Uri, displayName: String): Uri? =
        listChildren(parent).firstOrNull {
            it.name == DocumentName.validate(displayName)
        }?.uri

    fun createFile(parent: Uri, mimeType: String, displayName: String): Uri {
        val name = DocumentName.validate(displayName)
        require(mimeType.isNotBlank()) { "MIME type must not be blank" }
        return DocumentsContract.createDocument(
            context.contentResolver,
            asDocumentUri(parent),
            mimeType,
            name,
        ) ?: throw IOException(
            "The document provider could not create '$name' in the selected folder",
        )
    }

    fun createDirectory(parent: Uri, displayName: String): Uri {
        val name = DocumentName.validate(displayName)
        return DocumentsContract.createDocument(
            context.contentResolver,
            asDocumentUri(parent),
            Document.MIME_TYPE_DIR,
            name,
        ) ?: throw IOException(
            "The document provider could not create directory '$name' in the selected folder",
        )
    }

    fun openInputStream(uri: Uri): InputStream =
        context.contentResolver.openInputStream(uri)
            ?: throw IOException("Failed to open document for reading")

    fun openOutputStream(uri: Uri, append: Boolean = false): OutputStream =
        context.contentResolver.openOutputStream(uri, if (append) "wa" else "wt")
            ?: throw IOException("Failed to open document for writing")

    fun readBytes(uri: Uri): ByteArray =
        openInputStream(uri).use { it.readBytes() }

    fun readText(uri: Uri): String =
        readBytes(uri).toString(StandardCharsets.UTF_8)

    fun writeBytes(uri: Uri, bytes: ByteArray, append: Boolean = false) {
        openOutputStream(uri, append).use { it.write(bytes) }
    }

    fun writeText(uri: Uri, text: String, append: Boolean = false) {
        writeBytes(uri, text.toByteArray(StandardCharsets.UTF_8), append)
    }

    fun copyFile(source: Uri, parent: Uri, displayName: String): Uri {
        val destination = createFile(
            parent,
            documentMimeType(source),
            displayName,
        )
        openInputStream(source).use { input ->
            openOutputStream(destination).use { output ->
                input.copyTo(output)
            }
        }
        return destination
    }

    fun rename(uri: Uri, displayName: String): Uri {
        val name = DocumentName.validate(displayName)
        return DocumentsContract.renameDocument(
            context.contentResolver,
            uri,
            name,
        ) ?: throw IOException("Failed to rename document")
    }

    fun delete(uri: Uri): Boolean =
        DocumentsContract.deleteDocument(context.contentResolver, uri)

    fun documentMimeType(uri: Uri): String {
        val documentUri = asDocumentUri(uri)
        context.contentResolver.query(
            documentUri,
            arrayOf(Document.COLUMN_MIME_TYPE),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(Document.COLUMN_MIME_TYPE)
                if (index >= 0) {
                    return cursor.getString(index)
                        ?: "application/octet-stream"
                }
            }
        }
        return "application/octet-stream"
    }

    private fun asDocumentUri(uri: Uri): Uri =
        if (DocumentsContract.isTreeUri(uri)) {
            DocumentsContract.buildDocumentUriUsingTree(
                uri,
                safDocumentId(uri),
            )
        } else {
            uri
        }

    private fun safDocumentId(uri: Uri): String {
        val isTreeRoot = DocumentsContract.isTreeUri(uri) &&
            "document" !in uri.pathSegments
        return if (isTreeRoot) {
            DocumentsContract.getTreeDocumentId(uri)
        } else {
            DocumentsContract.getDocumentId(uri)
        }
    }

    private fun android.database.Cursor.optionalLong(index: Int): Long? =
        if (index >= 0 && !isNull(index)) getLong(index) else null
}
