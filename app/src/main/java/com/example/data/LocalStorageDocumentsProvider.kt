package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.database.MatrixCursor
import android.os.Build
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.DocumentsProvider
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileNotFoundException
import java.util.Locale

class LocalStorageDocumentsProvider : DocumentsProvider() {
  companion object {
    const val ROOT_ID = "dex_local_root"

    fun authority(context: Context): String = "${context.packageName}.documents"

    private val DEFAULT_ROOT_PROJECTION = arrayOf(
      DocumentsContract.Root.COLUMN_ROOT_ID,
      DocumentsContract.Root.COLUMN_FLAGS,
      DocumentsContract.Root.COLUMN_TITLE,
      DocumentsContract.Root.COLUMN_DOCUMENT_ID,
      DocumentsContract.Root.COLUMN_MIME_TYPES,
    )

    private val DEFAULT_DOCUMENT_PROJECTION = arrayOf(
      DocumentsContract.Document.COLUMN_DOCUMENT_ID,
      DocumentsContract.Document.COLUMN_MIME_TYPE,
      DocumentsContract.Document.COLUMN_DISPLAY_NAME,
      DocumentsContract.Document.COLUMN_LAST_MODIFIED,
      DocumentsContract.Document.COLUMN_FLAGS,
      DocumentsContract.Document.COLUMN_SIZE,
    )
  }

  private fun hasStoragePermission(): Boolean {
    val ctx = context ?: return false
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      Environment.isExternalStorageManager()
    } else {
      ContextCompat.checkSelfPermission(
        ctx,
        Manifest.permission.READ_EXTERNAL_STORAGE,
      ) == PackageManager.PERMISSION_GRANTED
    }
  }

  private fun resolveValidatedFile(documentId: String): File {
    val root = Environment.getExternalStorageDirectory().canonicalFile
    val candidate = File(documentId).canonicalFile
    if (candidate != root && !candidate.path.startsWith(root.path + File.separator)) {
      throw FileNotFoundException("Ruta fuera de almacenamiento permitido")
    }
    if (!candidate.exists()) {
      throw FileNotFoundException("No existe: $documentId")
    }
    return candidate
  }

  private fun mimeFor(file: File): String {
    if (file.isDirectory) return DocumentsContract.Document.MIME_TYPE_DIR
    val ext = file.extension.lowercase(Locale.ROOT)
    return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
  }

  private fun includeFile(cursor: MatrixCursor, file: File) {
    val row = cursor.newRow()
    val flags = if (file.isDirectory) 0 else DocumentsContract.Document.FLAG_SUPPORTS_THUMBNAIL
    row.add(DocumentsContract.Document.COLUMN_DOCUMENT_ID, file.canonicalPath)
    row.add(DocumentsContract.Document.COLUMN_DISPLAY_NAME, file.name.ifBlank { "Interno" })
    row.add(DocumentsContract.Document.COLUMN_SIZE, if (file.isDirectory) 0L else file.length())
    row.add(DocumentsContract.Document.COLUMN_MIME_TYPE, mimeFor(file))
    row.add(DocumentsContract.Document.COLUMN_LAST_MODIFIED, file.lastModified())
    row.add(DocumentsContract.Document.COLUMN_FLAGS, flags)
  }

  override fun onCreate(): Boolean = true

  override fun queryRoots(projection: Array<out String>?): Cursor {
    val result = MatrixCursor(projection ?: DEFAULT_ROOT_PROJECTION)
    if (!hasStoragePermission()) return result
    val rootDir = Environment.getExternalStorageDirectory()
    val row = result.newRow()
    row.add(DocumentsContract.Root.COLUMN_ROOT_ID, ROOT_ID)
    row.add(
      DocumentsContract.Root.COLUMN_FLAGS,
      DocumentsContract.Root.FLAG_SUPPORTS_IS_CHILD or DocumentsContract.Root.FLAG_LOCAL_ONLY,
    )
    row.add(DocumentsContract.Root.COLUMN_TITLE, "DexBrowser")
    row.add(DocumentsContract.Root.COLUMN_DOCUMENT_ID, rootDir.canonicalPath)
    row.add(DocumentsContract.Root.COLUMN_MIME_TYPES, "*/*")
    return result
  }

  override fun queryDocument(documentId: String, projection: Array<out String>?): Cursor {
    val result = MatrixCursor(projection ?: DEFAULT_DOCUMENT_PROJECTION)
    if (!hasStoragePermission()) return result
    runCatching { resolveValidatedFile(documentId) }.getOrNull()?.let { file ->
      includeFile(result, file)
    }
    return result
  }

  override fun queryChildDocuments(
    parentDocumentId: String,
    projection: Array<out String>?,
    sortOrder: String?,
  ): Cursor {
    val result = MatrixCursor(projection ?: DEFAULT_DOCUMENT_PROJECTION)
    if (!hasStoragePermission()) return result
    val parent = runCatching { resolveValidatedFile(parentDocumentId) }.getOrNull() ?: return result
    if (!parent.isDirectory) return result
    parent.listFiles()
      ?.filter { !it.name.startsWith(".") }
      ?.sortedBy { it.name.lowercase(Locale.ROOT) }
      ?.forEach { child -> includeFile(result, child) }
    return result
  }

  override fun isChildDocument(parentDocumentId: String, documentId: String): Boolean {
    return runCatching {
      val parent = resolveValidatedFile(parentDocumentId)
      val child = resolveValidatedFile(documentId)
      child == parent || child.path.startsWith(parent.path + File.separator)
    }.getOrDefault(false)
  }

  override fun openDocument(
    documentId: String,
    mode: String,
    signal: CancellationSignal?,
  ): ParcelFileDescriptor {
    if (!hasStoragePermission()) {
      throw FileNotFoundException("Permiso de almacenamiento requerido")
    }
    val file = resolveValidatedFile(documentId)
    return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
  }
}
