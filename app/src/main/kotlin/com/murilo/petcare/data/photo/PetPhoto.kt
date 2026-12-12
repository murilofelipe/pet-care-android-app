package com.murilo.petcare.data.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Lado maior da foto guardada, em pixels. */
const val FOTO_LADO_MAX = 1024

/** Qualidade JPEG da foto guardada. */
const val FOTO_QUALIDADE = 85

/** Caminho da foto local do pet: `<filesDir>/pets/<petId>.jpg`. */
fun petPhotoFile(filesDir: File, petId: String): File = File(File(filesDir, "pets"), "$petId.jpg")

/** Maior potência de 2 que ainda deixa o lado maior >= [maxSide] (para `inSampleSize`). */
fun inSampleSizeFor(width: Int, height: Int, maxSide: Int = FOTO_LADO_MAX): Int {
    var sample = 1
    val largest = maxOf(width, height)
    while (largest / (sample * 2) >= maxSide) sample *= 2
    return sample
}

/** Dimensão final (largura, altura) com o lado maior limitado a [maxSide]; nunca amplia. */
fun targetSizeFor(width: Int, height: Int, maxSide: Int = FOTO_LADO_MAX): Pair<Int, Int> {
    val largest = maxOf(width, height)
    if (largest <= maxSide) return width to height
    val scale = maxSide.toDouble() / largest
    return maxOf(1, Math.round(width * scale).toInt()) to maxOf(1, Math.round(height * scale).toInt())
}

/**
 * Foto do pet guardada só no aparelho (ADR 002): copia a imagem escolhida no photo
 * picker para `filesDir/pets/<petId>.jpg`, reduzida. Não guarda a URI de terceiro.
 */
@Singleton
class PetPhotoStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun file(petId: String): File = petPhotoFile(context.filesDir, petId)

    fun save(petId: String, source: Uri): Boolean = runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(source)!!.use { BitmapFactory.decodeStream(it, null, bounds) }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = inSampleSizeFor(bounds.outWidth, bounds.outHeight)
        }
        val decoded = resolver.openInputStream(source)!!.use { BitmapFactory.decodeStream(it, null, opts) }!!
        val rotation = resolver.openInputStream(source)!!.use { rotationDegrees(ExifInterface(it)) }
        val (w, h) = targetSizeFor(decoded.width, decoded.height)
        val scaled = if (w != decoded.width) Bitmap.createScaledBitmap(decoded, w, h, true) else decoded
        val final = if (rotation == 0f) scaled else
            Bitmap.createBitmap(scaled, 0, 0, scaled.width, scaled.height, Matrix().apply { postRotate(rotation) }, true)
        val target = file(petId)
        target.parentFile!!.mkdirs()
        val tmp = File(target.parentFile, "$petId.tmp")
        tmp.outputStream().use { final.compress(Bitmap.CompressFormat.JPEG, FOTO_QUALIDADE, it) }
        check(tmp.renameTo(target) || (target.delete() && tmp.renameTo(target)))
    }.isSuccess

    fun delete(petId: String) {
        file(petId).delete()
    }

    private fun rotationDegrees(exif: ExifInterface): Float =
        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
}
