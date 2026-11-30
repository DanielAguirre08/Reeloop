package com.reeloop.app.presentation.screens.pasaporte

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdePrincipal

@Composable
fun PasaporteScreen(viewModel: PasaporteViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()

    if (state.estaCargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = VerdePrincipal)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("Pasaporte del objeto", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            Text("La historia de esta nueva vida.", color = TextoGris)
        }

        val objeto = state.objeto
        if (objeto == null && state.cargaFinalizada) {
            item {
                Text(
                    "No se encontró el objeto.",
                    color = TextoGris,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)
                )
            }
        } else if (objeto != null) {
            item { ResumenPasaporte(objeto) }
            item { LineaTiempoPasaporte(objeto) }
        }
    }
}
