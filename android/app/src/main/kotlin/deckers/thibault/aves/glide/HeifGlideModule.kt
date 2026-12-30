package deckers.thibault.aves.glide

import android.content.Context
import android.graphics.Bitmap
import com.bumptech.glide.Priority
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.Options
import com.bumptech.glide.load.data.DataFetcher
import com.bumptech.glide.load.model.ModelLoader
import com.bumptech.glide.load.model.ModelLoaderFactory
import com.bumptech.glide.load.model.MultiModelLoaderFactory
import deckers.thibault.aves.model.ContentAddress
import deckers.thibault.aves.storage.StorageUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.radzivon.bartoshyk.avif.coder.HeifCoder

class HeifImage(val context: Context, val contentAddress: ContentAddress)

class HeifImageLoader : ModelLoader<HeifImage, Bitmap> {
    override fun buildLoadData(model: HeifImage, width: Int, height: Int, options: Options): ModelLoader.LoadData<Bitmap> {
        return ModelLoader.LoadData(
            com.bumptech.glide.signature.ObjectKey(model.contentAddress.uri.toString()),
            HeifImageFetcher(model, width, height),
        )
    }

    override fun handles(model: HeifImage): Boolean = true

    class Factory : ModelLoaderFactory<HeifImage, Bitmap> {
        override fun build(multiFactory: MultiModelLoaderFactory): ModelLoader<HeifImage, Bitmap> = HeifImageLoader()

        override fun teardown() {}
    }
}

private class HeifImageFetcher(
    private val model: HeifImage,
    private val width: Int,
    private val height: Int,
) : DataFetcher<Bitmap> {
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun loadData(priority: Priority, callback: DataFetcher.DataCallback<in Bitmap>) {
        ioScope.launch {
            try {
                val bytes = StorageUtils.openInputStream(model.context, model.contentAddress.uri)?.use { it.readBytes() }
                if (bytes == null) {
                    callback.onLoadFailed(Exception("failed to open HEIC image ${model.contentAddress}"))
                    return@launch
                }
                val coder = HeifCoder()
                val bitmap = if (width > 0 && height > 0) {
                    coder.decodeSampled(bytes, width, height)
                } else {
                    coder.decode(bytes)
                }
                callback.onDataReady(bitmap)
            } catch (e: Exception) {
                callback.onLoadFailed(e)
            }
        }
    }

    override fun cleanup() {}

    override fun cancel() {}

    override fun getDataClass(): Class<Bitmap> = Bitmap::class.java

    override fun getDataSource(): DataSource = DataSource.LOCAL
}
