package com.reeloop.app.presentation.screens.escanearqr

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.VerdeClaro
import com.reeloop.app.ui.theme.VerdeOscuro
import com.reeloop.app.ui.theme.VerdePrincipal

@Composable
internal fun MarcoEscaner() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth().height(230.dp)
            .background(VerdeOscuro, RoundedCornerShape(28.dp))
    ) {
        Icon(
            Icons.Default.QrCodeScanner,
            contentDescription = "Marco de escaneo",
            tint = VerdeClaro,
            modifier = Modifier.size(160.dp)
        )
        EsquinasEscaner()
    }
}

@Composable
private fun EsquinasEscaner() {
    Column(
        modifier = Modifier.size(184.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Esquina("┌")
            Esquina("┐")
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Esquina("└")
            Esquina("┘")
        }
    }
}

@Composable
private fun Esquina(texto: String) {
    Text(texto, color = VerdePrincipal, fontSize = 42.sp, fontWeight = FontWeight.Bold)
}

@Composable
internal fun SinEntregasPendientes() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier.size(86.dp).background(VerdeClaro, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = VerdeOscuro, modifier = Modifier.size(50.dp))
        }
        Text("No tienes entregas por confirmar", fontWeight = FontWeight.Bold, color = Color.DarkGray)
        Text("Cuando acepten una solicitud enviada aparecerá aquí.", color = TextoGris, textAlign = TextAlign.Center)
    }
}
