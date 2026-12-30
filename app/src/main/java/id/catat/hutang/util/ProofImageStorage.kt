package id.catat.hutang.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object ProofImageStorage {

    private const val DIR_NAME = "proof_images"

    suspend fun copyFromUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val dest = File(dir, "proof_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null
            dest.absolutePath
        }.getOrNull()
    }

    fun deleteIfOwned(context: Context, path: String?) {
        if (path.isNullOrBlank()) return
        val dir = File(context.filesDir, DIR_NAME)
        val target = File(path)
        if (target.parentFile?.absolutePath == dir.absolutePath && target.exists()) {
            target.delete()
        }
    }
}
