package com.reeloop.app.presentation.screens.impacto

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
import com.reeloop.app.presentation.common.CargandoContenido
import com.reeloop.app.presentation.common.ErrorAlCargar
import com.reeloop.app.presentation.common.TarjetaMetrica
import com.reeloop.app.presentation.common.esPantallaCompacta
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdeClaro
import com.reeloop.app.ui.theme.VerdeOscuro

@Composable
fun ImpactoScreen(viewModel: ImpactoViewModel = hiltViewModel()) {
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

    val resumen = estado.resumen
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (resumen.reutilizados == 0) {
            item {
                Text(
                    text = "Aún no completas un ciclo. Publica o solicita un objeto para empezar.",
                    color = TextoOscuro,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VerdeClaro, RoundedCornerShape(20.dp))
                        .padding(20.dp)
                )
            }
        } else {
            item {
                if (compacta) Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TarjetaMetrica(resumen.reutilizados.toString(), "Reutilizados", Modifier.fillMaxWidth())
                    TarjetaMetrica(resumen.donaciones.toString(), "Donaciones", Modifier.fillMaxWidth())
                } else Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TarjetaMetrica(resumen.reutilizados.toString(), "Reutilizados", Modifier.weight(1f))
                    TarjetaMetrica(resumen.donaciones.toString(), "Donaciones", Modifier.weight(1f))
                }
            }
            item {
                if (compacta) Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TarjetaMetrica(resumen.prestamos.toString(), "Préstamos", Modifier.fillMaxWidth())
                    TarjetaMetrica(resumen.intercambios.toString(), "Intercambios", Modifier.fillMaxWidth())
                } else Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TarjetaMetrica(resumen.prestamos.toString(), "Préstamos", Modifier.weight(1f))
                    TarjetaMetrica(resumen.intercambios.toString(), "Intercambios", Modifier.weight(1f))
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VerdeOscuro, RoundedCornerShape(24.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Ciclos completados", color = VerdeClaro, fontWeight = FontWeight.SemiBold)
                    Text(
                        resumen.reutilizados.toString(),
                        color = Color.White,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("${"%.1f".format(resumen.kgEvitados)} kg que no terminaron en la basura", color = Color.White)
                }
            }
        }
    }
}
