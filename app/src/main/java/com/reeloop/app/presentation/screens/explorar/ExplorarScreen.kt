package com.reeloop.app.presentation.screens.explorar

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.presentation.common.CampoTexto
import com.reeloop.app.presentation.common.CargandoContenido
import com.reeloop.app.presentation.common.ChipOpcion
import com.reeloop.app.presentation.common.ObjetoItem
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro

@Composable
fun ExplorarScreen(
    onVerDetalle: (String) -> Unit,
    viewModel: ExplorarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.cargar() }      // recarga cada vez que se entra

    if (uiState.estaCargando) {
        CargandoContenido()
        return
    }

    val filtros = listOf("Todos") + Opciones.modalidades

    // Búsqueda y chip: se aplican aquí, sin volver a llamar al servidor.
    val resultados = uiState.objetos.filter {
        (uiState.filtroModalidad == "Todos" || it.modalidad == uiState.filtroModalidad) &&
            it.nombre.contains(uiState.busqueda, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampoTexto(
                valor = uiState.busqueda,
                onCambio = viewModel::onBusquedaChange,
                etiqueta = "Buscar por nombre",
                icono = Icons.Default.Search
            )
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            ) {
                filtros.forEach { filtro ->
                    ChipOpcion(
                        texto = filtro,
                        seleccionado = uiState.filtroModalidad == filtro,
                        onClick = { viewModel.onFiltroModalidad(filtro) }
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Resultados destacados", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                Text("${resultados.size} objetos", color = TextoGris)
            }
        }

        if (resultados.isEmpty()) {
            item {
                Text(
                    text = "No hay objetos para mostrar.",
                    color = TextoGris,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
                )
            }
        } else {
            items(resultados, key = { it.id }) { objeto ->
                ObjetoItem(objeto = objeto, onClick = { onVerDetalle(objeto.id) })
            }
        }
    }
}
