package com.reeloop.app.presentation.screens.misobjetos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.ObjetoItem
import com.reeloop.app.ui.theme.GrisClaro
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.VerdePrincipal

@Composable
fun MisObjetosScreen(
    onPublicar: () -> Unit,
    onVerDetalle: (String) -> Unit,
    viewModel: MisObjetosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Se ejecuta cada vez que entro (también al volver desde Detalle)
    LaunchedEffect(Unit) { viewModel.cargar() }

    if (uiState.estaCargando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = VerdePrincipal)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (uiState.objetos.isEmpty()) {
            item {
                Text(
                    text = "Aún no has publicado objetos.",
                    color = TextoGris,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                )
            }
            item {
                BotonPrincipal(texto = "Publicar objeto", onClick = onPublicar)
            }
        } else {
            items(uiState.objetos, key = { it.id }) { objeto ->
                ObjetoItem(
                    objeto = objeto,
                    mostrarFecha = true,
                    onClick = { onVerDetalle(objeto.id) }
                )
            }
        }

        item {
            Text(
                text = "Consejo: una buena foto aumenta las solicitudes.",
                color = TextoGris,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GrisClaro, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            )
        }
    }
}
