package com.reeloop.app.presentation.screens.publicar

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.CampoSelector
import com.reeloop.app.presentation.common.CampoTexto
import com.reeloop.app.presentation.common.ChipOpcion
import com.reeloop.app.ui.theme.Borde
import com.reeloop.app.ui.theme.Rojo
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdeClaro
import com.reeloop.app.ui.theme.VerdePrincipal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PublicarScreen(
    onPublicado: () -> Unit,
    viewModel: PublicarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val selectorImagen = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) scope.launch {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val bytes = withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }
            if (bytes != null) viewModel.onImagenSeleccionada(uri.lastPathSegment ?: "objeto.jpg", mime, bytes)
        }
    }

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
        ZonaFoto(
            nombreImagen = uiState.nombreImagen,
            onClick = {
                selectorImagen.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Opciones.modalidades.forEach { modalidad ->
                ChipOpcion(
                    texto = modalidad,
                    seleccionado = uiState.modalidad == modalidad,
                    onClick = { viewModel.onModalidadChange(modalidad) }
                )
            }
        }

        CampoTexto(
            valor = uiState.telefonoContacto,
            onCambio = viewModel::onTelefonoChange,
            etiqueta = "Celular de contacto",
            teclado = KeyboardType.Phone
        )
        CampoSelector(
            valor = uiState.distrito,
            opciones = Opciones.distritosLima,
            etiqueta = "Distrito de entrega",
            onSeleccion = viewModel::onDistritoChange
        )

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

@Composable
private fun ZonaFoto(nombreImagen: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(VerdeClaro.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .border(1.dp, Borde, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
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
            Text(
                if (nombreImagen.isBlank()) "Añadir fotografía" else "Imagen seleccionada",
                color = VerdePrincipal,
                fontWeight = FontWeight.SemiBold
            )
            if (nombreImagen.isNotBlank()) Text(nombreImagen.takeLast(36), color = TextoOscuro)
        }
    }
}
