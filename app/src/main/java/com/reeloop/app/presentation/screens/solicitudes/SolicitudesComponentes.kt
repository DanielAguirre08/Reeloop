package com.reeloop.app.presentation.screens.solicitudes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeloop.app.domain.model.Objeto
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.BotonSecundario
import com.reeloop.app.presentation.common.Etiqueta
import com.reeloop.app.presentation.common.colorCategoria
import com.reeloop.app.presentation.common.esPantallaCompacta
import com.reeloop.app.ui.theme.Borde
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdePrincipal
import com.reeloop.app.util.Fechas

@Composable
internal fun TarjetaSolicitud(
    objeto: Objeto,
    esRecibida: Boolean,
    enProceso: Boolean,
    onAceptar: () -> Unit,
    onRechazar: () -> Unit,
    onVerQr: () -> Unit,
    onConfirmarEntrega: () -> Unit
) {
    val pendiente = objeto.estado == Opciones.SOLICITADO
    val forma = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier.fillMaxWidth().background(Color.White, forma)
            .border(1.dp, Borde, forma).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(58.dp)
                    .background(colorCategoria(objeto.categoria), RoundedCornerShape(16.dp))
            ) {
                Text(
                    objeto.nombre.take(1).uppercase(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        objeto.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro,
                        modifier = Modifier.weight(1f)
                    )
                    Etiqueta(if (pendiente) "Pendiente" else "Aceptada", destacada = !pendiente)
                }
                PersonaSolicitud(objeto, esRecibida)
                Text(textoEstado(objeto, esRecibida, pendiente), fontSize = 14.sp, color = TextoGris)
            }
        }
        Text(
            "${objeto.modalidad} · ${objeto.categoria}",
            color = TextoOscuro,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth()
                .background(colorCategoria(objeto.categoria), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp)
        )
        HorizontalDivider(color = Borde)
        AccionesSolicitud(
            esRecibida, pendiente, enProceso, onAceptar, onRechazar, onVerQr, onConfirmarEntrega
        )
    }
}

@Composable
private fun PersonaSolicitud(objeto: Objeto, esRecibida: Boolean) {
    Text(
        text = buildAnnotatedString {
            append(if (esRecibida) "Pide: " else "De: ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextoOscuro)) {
                append(if (esRecibida) objeto.solicitanteNombre else objeto.propietarioNombre)
            }
        },
        color = TextoGris
    )
}

private fun textoEstado(objeto: Objeto, esRecibida: Boolean, pendiente: Boolean): String = when {
    pendiente && esRecibida -> "${Fechas.haceCuanto(objeto.fechaSolicitado)} · esperando tu respuesta"
    pendiente -> "Esperando respuesta · ${Fechas.haceCuanto(objeto.fechaSolicitado)}"
    esRecibida -> "Acuerdo confirmado · QR generado"
    else -> "¡Aceptada! Coordina la entrega"
}

@Composable
private fun AccionesSolicitud(
    esRecibida: Boolean,
    pendiente: Boolean,
    enProceso: Boolean,
    onAceptar: () -> Unit,
    onRechazar: () -> Unit,
    onVerQr: () -> Unit,
    onConfirmarEntrega: () -> Unit
) {
    if (enProceso) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(Modifier.size(22.dp), color = VerdePrincipal, strokeWidth = 2.dp)
            Text("  Procesando...", color = TextoGris)
        }
        return
    }
    when {
        esRecibida && pendiente -> {
            if (esPantallaCompacta()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonPrincipal("Aceptar", onAceptar)
                    BotonSecundario("Rechazar", onRechazar)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BotonSecundario("Rechazar", onRechazar, Modifier.weight(1f))
                    BotonPrincipal("Aceptar", onAceptar, Modifier.weight(1f))
                }
            }
        }
        esRecibida -> BotonPrincipal("Ver código QR", onVerQr)
        pendiente -> Text(
            "El propietario todavía no respondió.",
            color = TextoGris,
            modifier = Modifier.fillMaxWidth().alpha(0.9f)
        )
        else -> BotonPrincipal("Confirmar entrega", onConfirmarEntrega)
    }
}
