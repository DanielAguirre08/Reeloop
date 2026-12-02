package com.reeloop.app.presentation.screens.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reeloop.app.presentation.common.AccesoRapido
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.BotonSecundario
import com.reeloop.app.presentation.common.esPantallaCompacta
import com.reeloop.app.presentation.common.CargandoContenido
import com.reeloop.app.presentation.common.ErrorAlCargar
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdeClaro
import com.reeloop.app.ui.theme.VerdeOscuro

@Composable
fun InicioScreen(
    onPublicar: () -> Unit,
    onExplorar: () -> Unit,
    onMisObjetos: () -> Unit,
    onSolicitudes: () -> Unit,
    onEscanear: () -> Unit,
    viewModel: InicioViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val compacta = esPantallaCompacta()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.cargar() }

    val error = estado.error
    if (estado.estaCargando) {
        CargandoContenido()
        return
    }
    if (error != null) {
        ErrorAlCargar(error, viewModel::cargar)
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = if (estado.nombre.isBlank()) "Hola" else "Hola, ${estado.nombre}",
                color = TextoOscuro,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        }
        item { EcoImpactoInicio(estado.resumen.reutilizados) }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VerdeClaro, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Próximo paso", color = VerdeOscuro, fontWeight = FontWeight.SemiBold)
                Text(estado.proximoPaso, color = TextoOscuro)
            }
        }
        item {
            if (compacta) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonPrincipal("Tengo un objeto", onPublicar)
                    BotonSecundario("Necesito uno", onExplorar)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonPrincipal("Tengo un objeto", onPublicar, Modifier.weight(1f))
                    BotonSecundario("Necesito uno", onExplorar, Modifier.weight(1f))
                }
            }
        }
        item {
            Text("Accesos rápidos", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextoOscuro)
        }
        item {
            AccesoRapido(
                Icons.Default.Inventory2,
                "Mis objetos",
                "${estado.resumen.publicados} publicaciones",
                onMisObjetos
            )
        }
        item {
            AccesoRapido(
                Icons.AutoMirrored.Filled.ListAlt,
                "Solicitudes",
                "${estado.resumen.solicitudesPendientes} pendientes",
                onSolicitudes
            )
        }
        item {
            AccesoRapido(
                Icons.Default.QrCodeScanner,
                "Escanear entrega",
                "${estado.entregasPorConfirmar} por confirmar",
                onEscanear
            )
        }
    }
}

@Composable
private fun EcoImpactoInicio(reutilizados: Int) {
    Column(
        modifier = Modifier.fillMaxWidth().background(VerdeOscuro, RoundedCornerShape(24.dp)).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("Tu EcoImpacto", color = VerdeClaro, fontWeight = FontWeight.SemiBold)
        Text(reutilizados.toString(), color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
        Text(
            if (reutilizados == 1) "objeto reutilizado" else "objetos reutilizados",
            color = Color.White
        )
    }
}
