package zamudio.ramon.proyectogestorgastos.model.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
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
        val maxLado = maxOf(original.width, original.height)
        if (maxLado <= 0) return null

        val escala = minOf(1f, LADO_MAX.toFloat() / maxLado)
        val bitmapFinal = if (escala < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * escala).toInt(),
                (original.height * escala).toInt(),
                true
            ).also { original.recycle() }
        } else {
            original
        }

        val carpeta = File(context.filesDir, CARPETA).apply { mkdirs() }
        val archivo = File(carpeta, "${UUID.randomUUID()}.jpg")

        return try {
            FileOutputStream(archivo).use { out ->
                bitmapFinal.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            bitmapFinal.recycle()
            archivo.absolutePath
        } catch (e: Exception) {
            bitmapFinal.recycle()
            archivo.delete()
            null
        }
    }

    suspend fun guardarDesdeBitmap(context: Context, bitmap: Bitmap): String? =
        withContext(Dispatchers.IO) { escribir(context, bitmap) }

    suspend fun guardarDesdeBytes(context: Context, bytes: ByteArray): String? =
        withContext(Dispatchers.IO) {
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@withContext null
            escribir(context, bitmap)
        }

    suspend fun guardarDesdeUri(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver

            //mide las dimensiones
            val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }
            if (medidas.outWidth <= 0 || medidas.outHeight <= 0) return@withContext null

            var muestra = 1
            while (maxOf(medidas.outWidth, medidas.outHeight) / (muestra * 2) >= LADO_MAX) {
                muestra *= 2
            }

            //decodifica el escalado
            val decodificado = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(
                    it,
                    null,
                    BitmapFactory.Options().apply { inSampleSize = muestra }
                )
            } ?: return@withContext null

            //corrige la orientacion con el efix (está agregada la implement en el gradle por si quieren saber y leerla)
            val grados = obtenerGradosRotacion(context, uri)
            val enderezado = rotarSiEsNecesario(decodificado, grados)

            escribir(context, enderezado)
        }

    //este agarra los grados de rotacion de la imagen para verificar como está la foto
    private fun obtenerGradosRotacion(context: Context, uri: Uri): Int {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val exif = ExifInterface(input)
                when (exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270
                    else -> 0
                }
            } ?: 0
        } catch (e: Exception) {
            0
        }
    }

    //cuando los archivos de que la camara lso toma muchas veces salen acostadas y lo que hace pues rota para que vayan verticales
    private fun rotarSiEsNecesario(bitmap: Bitmap, grados: Int): Bitmap {
        if (grados == 0) return bitmap
        val matrix = Matrix().apply { postRotate(grados.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            .also { bitmap.recycle() }
    }

    fun borrar(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val archivo = File(path)
            if (archivo.exists()) archivo.delete()
        }
    }

    // devuelve el archivo listo para mandarlo a la api
    fun obtenerArchivoParaSubir(path: String?): File? {
        if (path.isNullOrBlank()) return null
        val archivo = File(path)
        return if (archivo.exists() && archivo.isFile) archivo else null
    }
}
