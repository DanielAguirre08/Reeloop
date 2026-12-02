package com.reeloop.app.presentation.common

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeloop.app.domain.model.Objeto
import com.reeloop.app.ui.theme.TextoOscuro
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ImagenObjeto(objeto: Objeto, modifier: Modifier = Modifier) {
    val imagen by produceState<ImageBitmap?>(initialValue = null, objeto.imagenUrl) {
        if (objeto.imagenUrl.isNotBlank()) value = withContext(Dispatchers.IO) {
            runCatching {
                URL(objeto.imagenUrl).openConnection().apply {
                    connectTimeout = 8_000
                    readTimeout = 8_000
                }.getInputStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()
        }
    }
    Box(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(colorCategoria(objeto.categoria)),
        contentAlignment = Alignment.Center
    ) {
        if (imagen != null) {
            Image(imagen!!, contentDescription = "Foto de ${objeto.nombre}", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Text(objeto.nombre.take(1).uppercase(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        }
    }
}
