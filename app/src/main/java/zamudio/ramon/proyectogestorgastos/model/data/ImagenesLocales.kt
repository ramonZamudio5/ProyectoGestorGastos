package zamudio.ramon.proyectogestorgastos.model.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImagenesLocales {
    private const val CARPETA = "imagenes"
    private const val LADO_MAX = 1080

    private fun escribir(context: Context, original: Bitmap): String? {
        val escala = minOf(1f, LADO_MAX.toFloat() / maxOf(original.width, original.height))
        val bitmap = if (escala < 1f) {
            Bitmap.createScaledBitmap(original, (original.width * escala).toInt(), (original.height * escala).toInt(), true)
        } else original

        val carpeta = File(context.filesDir, CARPETA).apply { mkdirs() }
        val archivo = File(carpeta, "${UUID.randomUUID()}.jpg")
        return try {
            FileOutputStream(archivo).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            archivo.absolutePath
        } catch (e: Exception) {
            null
        }
    }
    suspend fun guardarDesdeBitmap(context: Context, bitmap: Bitmap): String? =
        withContext(Dispatchers.IO){escribir(context, bitmap)}

    fun borrar(path: String?){
        if (path != null) File(path).delete()
    }
    suspend fun guardarDesdeUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }

        var muestra = 1
        while (maxOf(medidas.outWidth, medidas.outHeight) / (muestra * 2) >= LADO_MAX) muestra *= 2

        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = muestra })
        } ?: return@withContext null

        escribir(context, bitmap)
    }
}