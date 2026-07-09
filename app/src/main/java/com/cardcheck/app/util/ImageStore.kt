package com.cardcheck.app.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

/** Copies a picked/captured image into app-private storage so it survives beyond the source Uri. */
object ImageStore {

    fun persist(context: Context, sourceUri: Uri): String {
        val dir = File(context.filesDir, "card_images").apply { mkdirs() }
        val destFile = File(dir, "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(sourceUri).use { input ->
            destFile.outputStream().use { output ->
                requireNotNull(input) { "Could not open source image" }.copyTo(output)
            }
        }
        return destFile.absolutePath
    }

    fun newCaptureFile(context: Context): File {
        val dir = File(context.cacheDir, "captures").apply { mkdirs() }
        return File(dir, "${UUID.randomUUID()}.jpg")
    }
}
