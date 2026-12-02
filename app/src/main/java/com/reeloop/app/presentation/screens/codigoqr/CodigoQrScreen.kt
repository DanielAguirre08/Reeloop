package com.reeloop.app.presentation.screens.codigoqr

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdeClaro
import com.reeloop.app.ui.theme.VerdeOscuro
import com.reeloop.app.ui.theme.VerdePrincipal

@Composable
fun CodigoQrScreen(viewModel: CodigoQrViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val objeto = state.objeto

    if (state.estaCargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = VerdePrincipal)
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("QR de entrega", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Text(objeto?.nombre.orEmpty(), color = TextoGris, textAlign = TextAlign.Center)

        when {
            objeto == null && state.cargaFinalizada -> EstadoSinQr("No se encontró el objeto.")
            objeto?.estado == Opciones.ENTREGADO -> EntregaConfirmada()
            state.textoQr.isBlank() -> EstadoSinQr("Este objeto no tiene un código de entrega activo.")
            else -> QrActivo(state.textoQr, objeto?.codigoEntrega.orEmpty())
        }

        BotonPrincipal(
            texto = "Actualizar estado",
            onClick = viewModel::cargarObjeto,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun QrActivo(textoQr: String, codigo: String) {
    val qr = remember(textoQr) { runCatching { generarQr(textoQr) }.getOrNull() }
    if (qr == null) {
        EstadoSinQr("No se pudo generar el código QR.")
        return
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 270.dp)
            .aspectRatio(1f)
            .background(Color.White, RoundedCornerShape(28.dp))
            .padding(18.dp)
    ) {
        Image(bitmap = qr, contentDescription = "Código QR de entrega", modifier = Modifier.fillMaxSize())
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Código alternativo", color = TextoGris)
        Text(
            codigo.chunked(3).joinToString(" "),
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeOscuro,
            letterSpacing = 4.sp
        )
        Text("La otra persona puede escanear el QR o escribir estos 6 dígitos.", color = TextoGris, textAlign = TextAlign.Center)
    }
}

@Composable
private fun EntregaConfirmada() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(120.dp).background(VerdeClaro, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VerdePrincipal, modifier = Modifier.size(78.dp))
        }
        Text("¡Entrega confirmada!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Text("El pasaporte circular ya tiene registrada la entrega.", color = TextoGris, textAlign = TextAlign.Center)
    }
}

@Composable
private fun EstadoSinQr(mensaje: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(150.dp).background(VerdeClaro, RoundedCornerShape(28.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.QrCode2, contentDescription = null, tint = VerdeOscuro, modifier = Modifier.size(96.dp))
        }
        Text(mensaje, color = TextoGris, textAlign = TextAlign.Center)
    }
}
