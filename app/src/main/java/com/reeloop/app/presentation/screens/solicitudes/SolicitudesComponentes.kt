package com.reeloop.app.presentation.screens.solicitudes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.reeloop.app.domain.model.Acuerdo
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.BotonSecundario
import com.reeloop.app.presentation.common.Etiqueta
import com.reeloop.app.ui.theme.*

@Composable
internal fun TarjetaSolicitud(
    acuerdo: Acuerdo, esRecibida: Boolean, enProceso: Boolean,
    onAceptar: () -> Unit, onRechazar: () -> Unit,
    onVerQr: () -> Unit, onConfirmarEntrega: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(22.dp))
            .border(1.dp, Borde, RoundedCornerShape(22.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(acuerdo.objetoSolicitadoNombre, fontWeight = FontWeight.Bold, color = TextoOscuro)
                Text(if (acuerdo.tipo == Opciones.INTERCAMBIO) "Intercambio" else "Donación", color = VerdePrincipal)
                if (acuerdo.tipo == Opciones.INTERCAMBIO) Text("Ofrece: ${acuerdo.objetoOfrecidoNombre.ifBlank { "Objeto no indicado" }}", color = TextoGris)
                Text(if (esRecibida) "Solicita: ${acuerdo.solicitanteNombre}" else "Propietario: ${acuerdo.propietarioNombre}", color = TextoGris)
                if (acuerdo.estado == Acuerdo.ACEPTADO && acuerdo.distrito.isNotBlank()) Text("${acuerdo.distrito} · ${acuerdo.telefonoContacto}", color = TextoOscuro)
            }
            Etiqueta(acuerdo.estado, destacada = acuerdo.estado == Acuerdo.ACEPTADO)
        }
        HorizontalDivider(color = Borde)
        when {
            esRecibida && acuerdo.estado == Acuerdo.PENDIENTE -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonSecundario("Rechazar", onRechazar, Modifier.weight(1f), !enProceso)
                BotonPrincipal(if (enProceso) "Procesando..." else "Aceptar", onAceptar, Modifier.weight(1f), !enProceso)
            }
            esRecibida && acuerdo.estado == Acuerdo.ACEPTADO -> BotonPrincipal("Mostrar mi QR", onVerQr)
            !esRecibida && acuerdo.estado == Acuerdo.ACEPTADO -> BotonPrincipal("Escanear QR y confirmar", onConfirmarEntrega)
            else -> Text("Esperando respuesta del propietario", color = TextoGris)
        }
    }
}
