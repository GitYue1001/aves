package deckers.thibault.aves.model.provider

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import deckers.thibault.aves.model.FieldMap
import deckers.thibault.aves.storage.StorageUtils.ensureTrailingSeparator
import deckers.thibault.aves.storage.apis.SafPermissions
import deckers.thibault.aves.utils.LogUtils
import deckers.thibault.aves.utils.MimeTypes
import java.io.File

// Scans directories directly on the file system, bypassing the Media Store,
// so that items in hidden directories or directories with a `.nomedia` file can be listed.
object FileSystemScanner {
    private val LOG_TAG = LogUtils.createTag<FileSystemScanner>()

    fun scan(
        context: Context,
        includedPaths: List<String>,
        excludedPaths: List<String>,
        knownPaths: Set<String>,
        scanHidden: Boolean,
        handleNewEntry: NewEntryHandler,
    ) {
        val excludedPrefixes = excludedPaths.map { ensureTrailingSeparator(it) }
        val provider = FileImageProvider()
        val treeProvider = SafTreeImageProvider()
        val visited = HashSet<String>()

        fun isExcluded(path: String) = excludedPrefixes.any { (ensureTrailingSeparator(path)).startsWith(it) }

        fun handleFile(file: File) {
            val path = file.path
            if (knownPaths.contains(path) || isExcluded(path)) return
            val extension = file.extension.lowercase()
            val mimeType = MimeTypes.fromExtension(extension) ?: return
            if (!MimeTypes.isImage(mimeType) && !MimeTypes.isVideo(mimeType)) return

            provider.fetchSingle(
                context = context,
                sourceMimeType = mimeType,
                uri = Uri.fromFile(file),
                allowUnsized = false,
                callback = object : ImageProvider.ImageOpCallback {
                    override fun onSuccess(fields: FieldMap) = handleNewEntry(fields)
                    override fun onFailure(throwable: Throwable) {
                        Log.w(LOG_TAG, "failed to scan file at path=$path", throwable)
                    }
                },
            )
        }

        fun walk(dir: File) {
            val canonical = try {
                dir.canonicalPath
            } catch (e: Exception) {
                return
            }
            // guard against symlink loops
            if (!visited.add(canonical) || isExcluded(dir.path)) return
            val children = dir.listFiles() ?: return
            for (child in children) {
                if (child.isDirectory) {
                    if (!scanHidden && child.name.startsWith(".")) continue
                    walk(child)
                } else if (child.isFile) {
                    // dot-prefixed files are hidden too
                    if (!scanHidden && child.name.startsWith(".")) continue
                    handleFile(child)
                }
            }
        }

        fun scanTree(treeUri: Uri, rootPath: String) {
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            )

            fun walk(parentDocumentId: String, parentPath: String) {
                val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocumentId)
                val cursor = try {
                    context.contentResolver.query(childrenUri, projection, null, null, null)
                } catch (e: Exception) {
                    Log.w(LOG_TAG, "failed to query SAF children for uri=$childrenUri", e)
                    null
                } ?: return
                cursor.use {
                    while (it.moveToNext()) {
                        val documentId = it.getString(0) ?: continue
                        val name = it.getString(1) ?: continue
                        val mimeType = it.getString(2)
                        val path = ensureTrailingSeparator(parentPath) + name
                        val isDirectory = mimeType == DocumentsContract.Document.MIME_TYPE_DIR
                        if (!scanHidden && name.startsWith(".")) continue
                        if (isExcluded(path)) continue

                        if (isDirectory) {
                            if (visited.add(documentId)) walk(documentId, path)
                            continue
                        }
                        val providerMime = mimeType?.takeUnless { v -> v == MimeTypes.ANY }?.let { MimeTypes.normalize(it) }
                        val effectiveMime = providerMime?.takeIf { MimeTypes.isImage(it) || MimeTypes.isVideo(it) }
                            ?: MimeTypes.fromExtension(File(name).extension)
                            ?: continue
                        if (!MimeTypes.isImage(effectiveMime) && !MimeTypes.isVideo(effectiveMime)) continue
                        if (knownPaths.contains(path)) continue

                        val sizeBytes = if (it.isNull(3)) null else it.getLong(3)
                        val dateModifiedMillis = if (it.isNull(4)) null else it.getLong(4)
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)
                        treeProvider.fetchTreeFile(
                            context = context,
                            sourceMimeType = effectiveMime,
                            uri = docUri,
                            path = path,
                            title = name,
                            sizeBytes = sizeBytes,
                            dateModifiedMillis = dateModifiedMillis,
                            callback = object : ImageProvider.ImageOpCallback {
                                override fun onSuccess(fields: FieldMap) = handleNewEntry(fields)
                                override fun onFailure(throwable: Throwable) {
                                    Log.w(LOG_TAG, "failed to scan SAF file at path=$path uri=$docUri", throwable)
                                }
                            },
                        )
                    }
                }
            }

            try {
                walk(DocumentsContract.getTreeDocumentId(treeUri), rootPath)
            } catch (e: Exception) {
                Log.w(LOG_TAG, "failed to scan SAF tree uri=$treeUri", e)
            }
        }

        includedPaths.forEach { path ->
            if (path.startsWith("content://")) {
                scanTree(Uri.parse(path), path)
            } else {
                val treeUri = SafPermissions.findGrantedTreeUri(context, path)
                if (treeUri != null) {
                    scanTree(treeUri, path)
                } else {
                    val root = File(path)
                    if (root.isDirectory) {
                        walk(root)
                    } else {
                        Log.w(LOG_TAG, "included path=$path has no granted SAF access and is not directly readable")
                    }
                }
            }
        }
    }
}
