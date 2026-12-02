package com.reeloop.app.presentation.screens.perfil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reeloop.app.domain.model.Usuario
import com.reeloop.app.presentation.common.AccesoRapido
import com.reeloop.app.presentation.common.CargandoContenido
import com.reeloop.app.presentation.common.ErrorAlCargar
import com.reeloop.app.presentation.common.TarjetaMetrica
import com.reeloop.app.presentation.screens.codigoqr.generarQr
import com.reeloop.app.ui.theme.Rojo
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdeClaro
import com.reeloop.app.ui.theme.VerdeOscuro

@Composable
fun PerfilScreen(
    onMisObjetos: () -> Unit,
    onSolicitudes: () -> Unit,
    onSesionCerrada: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmarCierre by rememberSaveable { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.cargar() }
    LaunchedEffect(estado.sesionCerrada) {
        if (estado.sesionCerrada) onSesionCerrada()
    }

    val usuario = estado.usuario
    val error = estado.error
    val mostrarResumen = !estado.estaCargando && error == null
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (usuario != null) item { DatosPerfil(usuario) }
        when {
            estado.estaCargando -> item { CargandoContenido() }
            error != null -> item { ErrorAlCargar(error, viewModel::cargar) }
            usuario != null -> item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TarjetaMetrica(estado.resumen.reutilizados.toString(), "Reutilizados", Modifier.weight(1f))
                    TarjetaMetrica("%.1f".format(estado.resumen.kgEvitados), "kg evitados", Modifier.weight(1f))
                }
            }
        }
        if (usuario != null) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(24.dp)).padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Mi QR de confirmación", fontWeight = FontWeight.Bold, color = TextoOscuro)
                    if (estado.qrTexto.isNotBlank()) {
                        Image(generarQr(estado.qrTexto), contentDescription = "QR dinámico del usuario", modifier = Modifier.size(190.dp))
                        Text("Este QR cambia automáticamente y no usa códigos numéricos.", color = TextoGris, textAlign = TextAlign.Center)
                    } else {
                        Text(estado.qrError.ifBlank { "Generando QR seguro..." }, color = TextoGris, textAlign = TextAlign.Center)
                    }
                }
            }
            item {
                AccesoRapido(
                    Icons.Default.Inventory2,
                    "Mis objetos",
                    if (mostrarResumen) "${estado.resumen.publicados} publicaciones" else null,
                    onMisObjetos
                )
            }
            item {
                AccesoRapido(
                    Icons.AutoMirrored.Filled.ListAlt,
                    "Solicitudes",
                    if (mostrarResumen) "${estado.resumen.solicitudesPendientes} pendientes" else null,
                    onSolicitudes
                )
            }
            item {
                OutlinedButton(
                    onClick = { confirmarCierre = true },
                    border = BorderStroke(1.5.dp, Rojo),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar sesión", color = Rojo, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (confirmarCierre) {
        AlertDialog(
            onDismissRequest = { confirmarCierre = false },
            title = { Text("¿Cerrar sesión?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarCierre = false
                    viewModel.cerrarSesion()
                }) {
                    Text("Cerrar sesión", color = Rojo)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCierre = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DatosPerfil(usuario: Usuario) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(24.dp)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(82.dp).background(VerdeClaro, CircleShape)
        ) {
            Text(
                usuario.nombre.trim().take(1).uppercase(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeOscuro
            )
        }
        Text(
            usuario.nombre,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextoOscuro,
            textAlign = TextAlign.Center
        )
        Text(usuario.correo, color = TextoGris, textAlign = TextAlign.Center)
    }
}
