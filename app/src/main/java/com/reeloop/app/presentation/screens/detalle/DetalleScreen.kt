package com.reeloop.app.presentation.screens.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.BotonSecundario
import com.reeloop.app.presentation.common.CampoSelector
import com.reeloop.app.ui.theme.Rojo
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.VerdePrincipal

@Composable
fun DetalleScreen(
    onPasaporte: (String) -> Unit,
    onEliminado: () -> Unit,
    viewModel: DetalleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }

    // Se ejecuta cada vez que entro a la pantalla
    LaunchedEffect(Unit) { viewModel.cargar() }

    // Cuando se elimina, la pantalla avisa para regresar (el ViewModel no navega)
    LaunchedEffect(uiState.eliminado) {
        if (uiState.eliminado) onEliminado()
    }

    if (uiState.estaCargando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = VerdePrincipal)
        }
        return
    }

    val objeto = uiState.objeto
    if (objeto == null) {
        Text(
            text = "Este objeto ya no existe.",
            color = TextoGris,
            modifier = Modifier.padding(16.dp)
        )
        return
    }

    val disponible = objeto.estado == Opciones.DISPONIBLE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        InfoObjeto(objeto = objeto, disponible = disponible)

        if (!uiState.esMio && disponible && objeto.modalidad == Opciones.INTERCAMBIO) {
            val etiquetas = uiState.objetosParaIntercambio.associate { "${it.nombre} · ${it.conservacion}" to it.id }
            CampoSelector(
                valor = etiquetas.entries.firstOrNull { it.value == uiState.objetoOfrecidoId }?.key.orEmpty(),
                opciones = etiquetas.keys.toList(),
                etiqueta = "Objeto que ofreces",
                onSeleccion = { etiqueta -> etiquetas[etiqueta]?.let(viewModel::seleccionarObjetoOfrecido) }
            )
            if (etiquetas.isEmpty()) Text("Publica un objeto disponible antes de solicitar este intercambio.", color = TextoGris)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BotonSecundario(
                texto = "Ver pasaporte",
                onClick = { onPasaporte(objeto.id) },
                modifier = Modifier.weight(1f)
            )
            when {
                // No es mío y está disponible
                !uiState.esMio && disponible -> BotonPrincipal(
                    texto = if (objeto.modalidad == Opciones.INTERCAMBIO) "Proponer intercambio" else "Solicitar donación",
                    onClick = { viewModel.solicitar() },
                    modifier = Modifier.weight(1f),
                    habilitado = !uiState.enviando && (objeto.modalidad != Opciones.INTERCAMBIO || uiState.objetoOfrecidoId.isNotBlank())
                )
                // No es mío y ya no está disponible
                !uiState.esMio -> BotonPrincipal(
                    texto = "Ya solicitado",
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    habilitado = false
                )
                // Es mío y está disponible
                disponible -> BotonPrincipal(
                    texto = "Eliminar publicación",
                    onClick = { mostrarDialogo = true },
                    modifier = Modifier.weight(1f),
                    habilitado = !uiState.enviando
                )
                // Es mío y ya tiene solicitud o se entregó: solo "Ver pasaporte"
            }
        }
    }

    // Confirmación antes de eliminar
    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("¿Eliminar publicación?") },
            text = { Text("El objeto dejará de aparecer en Explorar.") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogo = false
                    viewModel.eliminar()
                }) { Text("Eliminar", color = Rojo) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        )
    }
}
