package io.github.takemesohigh.androidstoragetoolkit.demo

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import io.github.takemesohigh.androidstoragetoolkit.StorageToolkit
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val storageExecutor = Executors.newSingleThreadExecutor()
    private lateinit var toolkit: StorageToolkit
    private lateinit var folderStatus: TextView
    private lateinit var fileStatus: TextView
    private lateinit var output: TextView

    @Volatile
    private var treeUri: Uri? = null

    @Volatile
    private var activeDocumentUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        toolkit = StorageToolkit(this)
        treeUri = savedPreferences.getString(KEY_TREE_URI, null)?.let(Uri::parse)
        activeDocumentUri =
            savedPreferences.getString(KEY_ACTIVE_DOCUMENT_URI, null)?.let(Uri::parse)
        buildScreen()
        updateSelectionLabels()
    }

    override fun onDestroy() {
        storageExecutor.shutdown()
        super.onDestroy()
    }

    @Deprecated("Uses the platform SAF activity result contract for API 21 compatibility.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PICK_TREE || resultCode != RESULT_OK) return

        val selectedTree = data?.data ?: return
        val grantedFlags = data.flags and
            (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        try {
            toolkit.takePersistablePermission(
                selectedTree,
                readAccess = grantedFlags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0,
                writeAccess = grantedFlags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION != 0,
            )
            treeUri = selectedTree
            activeDocumentUri = null
            savedPreferences.edit()
                .putString(KEY_TREE_URI, selectedTree.toString())
                .remove(KEY_ACTIVE_DOCUMENT_URI)
                .apply()
            updateSelectionLabels()
            showMessage("Folder access saved. Choose an operation below.")
        } catch (error: Exception) {
            showMessage("Could not save folder access: ${error.message}")
        }
    }

    private fun buildScreen() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }
        val scrollView = ScrollView(this).apply {
            addView(content)
        }
        setContentView(scrollView)

        content.addView(TextView(this).apply {
            text = "Android Storage Toolkit"
            textSize = 24f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        content.addView(TextView(this).apply {
            text = "Choose a folder, then try the SAF operations provided by the library. Android grants access only to the folder you select; no broad storage permission is needed."
            textSize = 16f
            setPadding(0, dp(8), 0, dp(16))
        })

        folderStatus = addStatus(content)
        addButton(content, "Choose folder") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                        Intent.FLAG_GRANT_PREFIX_URI_PERMISSION,
                )
            }
            startActivityForResult(intent, REQUEST_PICK_TREE)
        }
        addButton(content, "List folder contents") {
            val parent = treeUri ?: return@addButton showMessage("Choose a folder first.")
            runStorageOperation {
                val children = toolkit.listChildren(parent)
                if (children.isEmpty()) {
                    "Folder is empty."
                } else {
                    children.joinToString(separator = "\n") { document ->
                        val kind = if (document.isDirectory) "Folder" else document.mimeType
                        val size = document.size?.let { " · $it bytes" } ?: ""
                        "$kind · ${document.name}$size"
                    }
                }
            }
        }

        content.addView(TextView(this).apply {
            text = "Demo file"
            textSize = 18f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(16), 0, dp(4))
        })
        fileStatus = addStatus(content)
        addButton(content, "Create and write sample file") {
            val parent = treeUri ?: return@addButton showMessage("Choose a folder first.")
            runStorageOperation {
                val name = "toolkit-demo-${System.currentTimeMillis()}.txt"
                val document = toolkit.createFile(parent, "text/plain", name)
                toolkit.writeText(document, "Hello from Android Storage Toolkit.")
                activeDocumentUri = document
                persistActiveDocument(document)
                "Created and wrote $name\nRead back: ${toolkit.readText(document)}"
            }
            updateSelectionLabels()
        }
        addButton(content, "Read active file") {
            val document = activeDocumentUri
                ?: return@addButton showMessage("Create or copy a demo file first.")
            runStorageOperation { toolkit.readText(document) }
        }
        addButton(content, "Copy active file") {
            val parent = treeUri ?: return@addButton showMessage("Choose a folder first.")
            val document = activeDocumentUri
                ?: return@addButton showMessage("Create a demo file first.")
            runStorageOperation {
                val name = "toolkit-demo-copy-${System.currentTimeMillis()}.txt"
                val copy = toolkit.copyFile(document, parent, name)
                activeDocumentUri = copy
                persistActiveDocument(copy)
                "Copied active file to $name."
            }
            updateSelectionLabels()
        }
        addButton(content, "Rename active file") {
            val document = activeDocumentUri
                ?: return@addButton showMessage("Create or copy a demo file first.")
            runStorageOperation {
                val name = "toolkit-demo-renamed-${System.currentTimeMillis()}.txt"
                val renamed = toolkit.rename(document, name)
                activeDocumentUri = renamed
                persistActiveDocument(renamed)
                "Renamed active file to $name."
            }
            updateSelectionLabels()
        }
        addButton(content, "Delete active demo file") {
            val document = activeDocumentUri
                ?: return@addButton showMessage("Create or copy a demo file first.")
            runStorageOperation {
                val deleted = toolkit.delete(document)
                if (deleted) {
                    activeDocumentUri = null
                    savedPreferences.edit().remove(KEY_ACTIVE_DOCUMENT_URI).apply()
                    "Deleted the active demo file."
                } else {
                    "The document provider did not delete the file."
                }
            }
            updateSelectionLabels()
        }

        content.addView(TextView(this).apply {
            text = "Delete removes only the currently active file created or copied by this demo."
            textSize = 13f
            setPadding(0, dp(8), 0, dp(16))
        })
        output = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.TOP
            setTextIsSelectable(true)
        }
        content.addView(output, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun addStatus(parent: LinearLayout): TextView =
        TextView(this).apply {
            textSize = 13f
            setPadding(0, dp(4), 0, dp(4))
            parent.addView(this)
        }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label
            setOnClickListener { action() }
        })
    }

    private fun runStorageOperation(operation: () -> String) {
        showMessage("Working…")
        storageExecutor.execute {
            val message = try {
                operation()
            } catch (error: Exception) {
                "Operation failed: ${error.message ?: error.javaClass.simpleName}"
            }
            runOnUiThread {
                updateSelectionLabels()
                showMessage(message)
            }
        }
    }

    private fun updateSelectionLabels() {
        if (!::folderStatus.isInitialized) return
        folderStatus.text = treeUri?.let { "Folder: $it" } ?: "Folder: not selected"
        fileStatus.text = activeDocumentUri?.let { "Active file: $it" }
            ?: "Active file: none"
    }

    private fun showMessage(message: String) {
        if (::output.isInitialized) output.text = message
    }

    private fun persistActiveDocument(uri: Uri) {
        savedPreferences.edit()
            .putString(KEY_ACTIVE_DOCUMENT_URI, uri.toString())
            .apply()
    }

    private val savedPreferences
        get() = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val REQUEST_PICK_TREE = 100
        private const val PREFERENCES_NAME = "storage-toolkit-demo"
        private const val KEY_TREE_URI = "tree-uri"
        private const val KEY_ACTIVE_DOCUMENT_URI = "active-document-uri"
    }
}
