package com.reeloop.app.presentation.screens.codigoqr

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

internal fun generarQr(texto: String, tamano: Int = 512): ImageBitmap {
    require(texto.isNotBlank()) { "El contenido del QR no puede estar vacío" }
    val matriz = QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, tamano, tamano)
    val verdeOscuro = android.graphics.Color.rgb(45, 106, 67)
    val pixeles = IntArray(tamano * tamano) { indice ->
        val x = indice % tamano
        val y = indice / tamano
        if (matriz[x, y]) verdeOscuro else android.graphics.Color.WHITE
    }
    return Bitmap.createBitmap(pixeles, tamano, tamano, Bitmap.Config.ARGB_8888).asImageBitmap()
}
