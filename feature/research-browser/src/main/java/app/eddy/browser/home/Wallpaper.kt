package app.eddy.browser.home

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import androidx.annotation.RequiresApi
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** The shared start-page wallpaper and its on-disk image. */
class Wallpaper(private val context: Context) {
    private val file = AtomicFile(File(context.filesDir, "home_wallpaper.jpg"))
    private val access = Mutex()
    private var revision = 0L
    private val currentVersion = MutableStateFlow(if (file.baseFile.isFile) ++revision else 0L)
    val version = currentVersion.asStateFlow()

    /** Re-encode the picked image to bound its size and strip source metadata. */
    suspend fun save(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        access.withLock {
            runCatching {
                val bitmap = if (Build.VERSION.SDK_INT >= 28) decodeImage(uri) else decodeLegacyImage(uri)
                try {
                    val stream = file.startWrite()
                    try {
                        check(bitmap.compress(Bitmap.CompressFormat.JPEG, 88, stream))
                        file.finishWrite(stream)
                    } catch (error: Exception) {
                        file.failWrite(stream)
                        throw error
                    }
                    currentVersion.value = ++revision
                } finally {
                    bitmap.recycle()
                }
            }.isSuccess
        }
    }

    suspend fun remove(): Unit = withContext(Dispatchers.IO) {
        access.withLock {
            file.delete()
            if (!file.baseFile.exists()) currentVersion.value = 0L
        }
    }

    suspend fun load(): Bitmap? = withContext(Dispatchers.IO) {
        access.withLock {
            try {
                file.openRead().use { BitmapFactory.decodeStream(it) }
            } catch (_: IOException) {
                null
            }
        }
    }

    @RequiresApi(28)
    private fun decodeImage(uri: Uri): Bitmap =
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val scale = MAX_SIDE.toFloat() / maxOf(info.size.width, info.size.height)
            if (scale < 1f) decoder.setTargetSize((info.size.width * scale).toInt().coerceAtLeast(1), (info.size.height * scale).toInt().coerceAtLeast(1))
        }

    private fun decodeLegacyImage(uri: Uri): Bitmap {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val resolver = context.contentResolver
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        val longestSide = maxOf(options.outWidth, options.outHeight)
        if (longestSide <= 0) throw IOException("Wallpaper dimensions unavailable")
        options.inJustDecodeBounds = false
        options.inSampleSize = 1
        while (longestSide / options.inSampleSize > MAX_SIDE) options.inSampleSize *= 2
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Wallpaper image unavailable")
    }

    private companion object {
        const val MAX_SIDE = 2400
    }
}
