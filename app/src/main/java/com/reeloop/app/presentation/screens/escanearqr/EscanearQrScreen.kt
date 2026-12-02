package com.reeloop.app.presentation.screens.escanearqr

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.BotonSecundario
import com.reeloop.app.presentation.common.CampoSelector
import com.reeloop.app.presentation.common.CampoTexto
import com.reeloop.app.ui.theme.Rojo
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdePrincipal

@Composable
fun EscanearQrScreen(
    onEntregado: (String) -> Unit,
    viewModel: EscanearQrViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.idEntregado) {
        val id = state.idEntregado
        if (id.isNotBlank()) {
            viewModel.consumirNavegacion()
            onEntregado(id)
        }
    }

    if (state.estaCargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = VerdePrincipal)
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Confirmar entrega", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Text(
            "Escanea el QR que muestra el propietario o escribe los 6 dígitos.",
            color = TextoGris,
            textAlign = TextAlign.Center
        )

        MarcoEscaner()

        if (state.pendientes.isEmpty() && state.cargaFinalizada) {
            SinEntregasPendientes()
            return@Column
        }

        val etiquetas = state.pendientes.associate { objeto ->
            etiquetaObjeto(objeto.nombre, objeto.propietarioNombre, objeto.id) to objeto.id
        }
        val etiquetaSeleccionada = etiquetas.entries
            .firstOrNull { it.value == state.idSeleccionado }?.key.orEmpty()

        CampoSelector(
            valor = etiquetaSeleccionada,
            opciones = etiquetas.keys.toList(),
            etiqueta = "Entrega por confirmar",
            onSeleccion = { etiqueta -> etiquetas[etiqueta]?.let(viewModel::seleccionarObjeto) },
            modifier = Modifier.fillMaxWidth()
        )
        CampoTexto(
            valor = state.codigo,
            onCambio = viewModel::cambiarCodigo,
            etiqueta = "Código de 6 dígitos",
            teclado = KeyboardType.Number
        )
        if (state.error.isNotBlank()) {
            Text(state.error, color = Rojo, modifier = Modifier.fillMaxWidth())
        }
        BotonPrincipal(
            texto = "Confirmar entrega",
            onClick = viewModel::confirmarSeleccionado,
            habilitado = state.idSeleccionado.isNotBlank() && state.codigo.length == 6
        )
        BotonSecundario(
            texto = "Escanear QR",
            onClick = {
                val opciones = GmsBarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .build()
                GmsBarcodeScanning.getClient(context, opciones).startScan()
                    .addOnSuccessListener { codigo ->
                        viewModel.onQrLeido(codigo.rawValue.orEmpty())
                    }
                    .addOnCanceledListener { }
                    .addOnFailureListener { viewModel.onEscaneoFallido() }
            }
        )
    }
}

private fun etiquetaObjeto(nombre: String, propietario: String, id: String): String =
    "$nombre · $propietario (#${id.take(6).uppercase()})"
