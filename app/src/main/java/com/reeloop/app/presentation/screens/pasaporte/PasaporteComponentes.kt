package com.reeloop.app.presentation.screens.pasaporte

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeloop.app.domain.model.Objeto
import com.reeloop.app.presentation.common.colorCategoria
import com.reeloop.app.ui.theme.Borde
import com.reeloop.app.ui.theme.GrisClaro
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdeClaro
import com.reeloop.app.ui.theme.VerdePrincipal
import com.reeloop.app.util.Fechas

@Composable
internal fun ResumenPasaporte(objeto: Objeto) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(VerdeClaro.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(64.dp)
                .background(colorCategoria(objeto.categoria), RoundedCornerShape(16.dp))
        ) {
            Text(objeto.nombre.take(1).uppercase(), fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(objeto.nombre, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            Text(
                "Objeto #RL-${objeto.id.take(6).uppercase()} · ${objeto.modalidad.uppercase()}",
                color = TextoGris,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
internal fun LineaTiempoPasaporte(objeto: Objeto) {
    val pasos = listOf(
        Paso("PUBLICADO", "Publicado por ${objeto.propietarioNombre}", objeto.fechaPublicado),
        Paso(
            "SOLICITADO",
            objeto.solicitanteNombre.takeIf { it.isNotBlank() }
                ?.let { "Solicitado por $it" } ?: "Todavía sin solicitante",
            objeto.fechaSolicitado
        ),
        Paso("ENTREGADO", "Entrega confirmada con código QR", objeto.fechaEntregado)
    )
    Column {
        pasos.forEachIndexed { indice, paso ->
            PasoPasaporte(paso, mostrarLinea = indice < pasos.lastIndex)
        }
    }
}

@Composable
private fun PasoPasaporte(paso: Paso, mostrarLinea: Boolean) {
    val completo = paso.fecha > 0L
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(22.dp).background(
                    if (completo) VerdePrincipal else GrisClaro,
                    CircleShape
                )
            )
            if (mostrarLinea) {
                Box(
                    Modifier.width(2.dp).height(58.dp)
                        .background(if (completo) VerdePrincipal.copy(alpha = 0.45f) else Borde)
                )
            }
        }
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text(
                paso.titulo,
                fontWeight = FontWeight.Bold,
                color = if (completo) TextoOscuro else TextoGris,
                letterSpacing = 1.sp
            )
            Text(paso.detalle, color = TextoGris)
            Text(
                Fechas.formatear(paso.fecha),
                color = if (completo) VerdePrincipal else TextoGris,
                fontSize = 13.sp,
                fontWeight = if (completo) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

private data class Paso(val titulo: String, val detalle: String, val fecha: Long)
