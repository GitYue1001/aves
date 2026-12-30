package deckers.thibault.aves.model.provider

import android.content.Context
import android.net.Uri
import android.util.Log
import deckers.thibault.aves.model.EntryFields
import deckers.thibault.aves.model.FieldMap
import deckers.thibault.aves.model.provider.ImageProvider.ImageOpCallback
import deckers.thibault.aves.model.SourceEntry
import deckers.thibault.aves.utils.LogUtils

internal class SafTreeImageProvider : UnknownContentProvider() {
    private val logTag = LogUtils.createTag<SafTreeImageProvider>()

    override val reliableProviderMimeType: Boolean
        get() = true

    override fun fetchSingle(
        context: Context,
        sourceMimeType: String?,
        uri: Uri,
        allowUnsized: Boolean,
        callback: ImageOpCallback,
    ) {
        super.fetchSingle(context, sourceMimeType, uri, allowUnsized, object : ImageOpCallback {
            override fun onSuccess(fields: FieldMap) {
                fields[EntryFields.ORIGIN] = SourceEntry.ORIGIN_SAF_TREE
                callback.onSuccess(fields)
            }

            override fun onFailure(throwable: Throwable) = callback.onFailure(throwable)
        })
    }

    fun fetchTreeFile(
        context: Context,
        sourceMimeType: String,
        uri: Uri,
        path: String,
        title: String,
        sizeBytes: Long?,
        dateModifiedMillis: Long?,
        callback: ImageOpCallback,
    ) {
        fetchSingle(context, sourceMimeType, uri, allowUnsized = true, callback = object : ImageOpCallback {
            override fun onSuccess(fields: FieldMap) {
                fields[EntryFields.ORIGIN] = SourceEntry.ORIGIN_SAF_TREE
                fields[EntryFields.PATH] = path
                fields[EntryFields.TITLE] = title
                if (sizeBytes != null) fields[EntryFields.SIZE_BYTES] = sizeBytes
                if (dateModifiedMillis != null) fields[EntryFields.DATE_MODIFIED_MILLIS] = dateModifiedMillis
                callback.onSuccess(fields)
            }

            override fun onFailure(throwable: Throwable) {
                Log.w(logTag, "fetchTreeFile failure path=$path", throwable)
                callback.onFailure(throwable)
            }
        })
    }
}
