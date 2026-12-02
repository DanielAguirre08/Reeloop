package com.reeloop.app.presentation.screens.solicitudes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.reeloop.app.presentation.common.ChipOpcion
import com.reeloop.app.presentation.common.Etiqueta
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdePrincipal

@Composable
fun SolicitudesScreen(
    onVerQr: (String) -> Unit,
    onConfirmarEntrega: (String) -> Unit,
    viewModel: SolicitudesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val recibidas = state.pestana == SolicitudesUiState.RECIBIDAS
    val solicitudes = if (recibidas) state.recibidas else state.enviadas

    LaunchedEffect(Unit) {
        viewModel.cargarSolicitudes()
    }

    if (state.estaCargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = VerdePrincipal)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            ) {
                ChipOpcion(
                    texto = "Recibidas (${state.recibidas.size})",
                    seleccionado = recibidas,
                    onClick = { viewModel.cambiarPestana(SolicitudesUiState.RECIBIDAS) }
                )
                ChipOpcion(
                    texto = "Enviadas (${state.enviadas.size})",
                    seleccionado = !recibidas,
                    onClick = { viewModel.cambiarPestana(SolicitudesUiState.ENVIADAS) }
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (recibidas) "Solicitudes recibidas" else "Solicitudes enviadas",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                    Text(
                        if (recibidas) "Responde a quienes necesitan tus objetos"
                        else "Revisa el estado de lo que solicitaste",
                        fontSize = 14.sp,
                        color = TextoGris
                    )
                }
                Etiqueta("${solicitudes.size} activas", destacada = true)
            }
        }

        if (solicitudes.isEmpty()) {
            item {
                Text(
                    text = if (recibidas) "No tienes solicitudes recibidas."
                    else "No tienes solicitudes enviadas.",
                    color = TextoGris,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)
                )
            }
        } else {
            items(solicitudes, key = { it.id }) { objeto ->
                TarjetaSolicitud(
                    objeto = objeto,
                    esRecibida = recibidas,
                    enProceso = state.idEnProceso == objeto.id,
                    onAceptar = { viewModel.aceptar(objeto.id) },
                    onRechazar = { viewModel.rechazar(objeto.id) },
                    onVerQr = { onVerQr(objeto.id) },
                    onConfirmarEntrega = { onConfirmarEntrega(objeto.id) }
                )
            }
        }
    }
}
