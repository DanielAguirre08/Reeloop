package com.reeloop.app.presentation.screens.publicar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.CampoSelector
import com.reeloop.app.presentation.common.CampoTexto
import com.reeloop.app.presentation.common.ChipOpcion
import com.reeloop.app.presentation.common.esPantallaCompacta
import com.reeloop.app.ui.theme.Borde
import com.reeloop.app.ui.theme.Rojo
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdeClaro
import com.reeloop.app.ui.theme.VerdePrincipal

@Composable
fun PublicarScreen(
    onPublicado: () -> Unit,
    viewModel: PublicarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val compacta = esPantallaCompacta()

    // Cuando el ViewModel marca publicado = true, la pantalla navega.
    LaunchedEffect(uiState.publicado) {
        if (uiState.publicado) onPublicado()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ZonaFoto()

        if (compacta) Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoTexto(
                valor = uiState.nombre,
                onCambio = viewModel::onNombreChange,
                etiqueta = "Nombre"
            )
            CampoSelector(
                valor = uiState.categoria,
                opciones = Opciones.categorias,
                etiqueta = "Categoría",
                onSeleccion = viewModel::onCategoriaChange
            )
        } else Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoTexto(
                valor = uiState.nombre,
                onCambio = viewModel::onNombreChange,
                etiqueta = "Nombre",
                modifier = Modifier.weight(1f)
            )
            CampoSelector(
                valor = uiState.categoria,
                opciones = Opciones.categorias,
                etiqueta = "Categoría",
                onSeleccion = viewModel::onCategoriaChange,
                modifier = Modifier.weight(1f)
            )
        }

        CampoTexto(
            valor = uiState.descripcion,
            onCambio = viewModel::onDescripcionChange,
            etiqueta = "Descripción",
            lineas = 3
        )

        if (compacta) Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoSelector(
                valor = uiState.conservacion,
                opciones = Opciones.conservaciones,
                etiqueta = "Conservación",
                onSeleccion = viewModel::onConservacionChange
            )
            CampoTexto(
                valor = uiState.peso,
                onCambio = viewModel::onPesoChange,
                etiqueta = "Peso (kg)",
                teclado = KeyboardType.Decimal
            )
        } else Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoSelector(
                valor = uiState.conservacion,
                opciones = Opciones.conservaciones,
                etiqueta = "Conservación",
                onSeleccion = viewModel::onConservacionChange,
                modifier = Modifier.weight(1f)
            )
            CampoTexto(
                valor = uiState.peso,
                onCambio = viewModel::onPesoChange,
                etiqueta = "Peso (kg)",
                modifier = Modifier.weight(1f),
                teclado = KeyboardType.Decimal
            )
        }

        Text("Modalidad", fontWeight = FontWeight.Bold, color = TextoOscuro)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
        ) {
            Opciones.modalidades.forEach { modalidad ->
                ChipOpcion(
                    texto = modalidad,
                    seleccionado = uiState.modalidad == modalidad,
                    onClick = { viewModel.onModalidadChange(modalidad) }
                )
            }
        }

        if (uiState.error.isNotEmpty()) {
            Text(uiState.error, color = Rojo)
        }

        BotonPrincipal(
            texto = if (uiState.estaCargando) "Publicando..." else "Publicar objeto",
            onClick = viewModel::publicar,
            habilitado = !uiState.estaCargando
        )
    }
}

// Solo diseño: las fotos están fuera del alcance del proyecto.
@Composable
private fun ZonaFoto() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(VerdeClaro.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .border(1.dp, Borde, RoundedCornerShape(20.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).background(VerdeClaro, CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = VerdePrincipal)
            }
            Text("Añadir fotografía", color = VerdePrincipal, fontWeight = FontWeight.SemiBold)
        }
    }
}
