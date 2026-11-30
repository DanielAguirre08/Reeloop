package com.reeloop.app.presentation.screens.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.CampoTexto
import com.reeloop.app.presentation.common.LogoReeloop
import com.reeloop.app.ui.theme.Rojo
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdeOscuro

@Composable
fun RegistroScreen(
    onRegistrado: () -> Unit,
    onYaTengoCuenta: () -> Unit,
    viewModel: RegistroViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val habilitado = !estado.estaCargando && !estado.registrado

    LaunchedEffect(estado.registrado) {
        if (estado.registrado) onRegistrado()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LogoReeloop(tamaño = 40.dp)
            Text("ReLoop", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = VerdeOscuro)
        }
        Spacer(Modifier.height(12.dp))
        Text("Crea tu cuenta", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        CampoTexto(
            estado.nombre,
            viewModel::cambiarNombre,
            "Nombre completo",
            habilitado = habilitado
        )
        CampoTexto(
            estado.correo,
            viewModel::cambiarCorreo,
            "Correo electrónico",
            teclado = KeyboardType.Email,
            habilitado = habilitado
        )
        CampoTexto(
            estado.clave,
            viewModel::cambiarClave,
            "Contraseña",
            esPassword = true,
            habilitado = habilitado
        )
        CampoTexto(
            estado.confirmar,
            viewModel::cambiarConfirmacion,
            "Confirmar contraseña",
            esPassword = true,
            habilitado = habilitado
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(
                    value = estado.aceptaTerminos,
                    enabled = habilitado,
                    role = Role.Checkbox,
                    onValueChange = viewModel::aceptarTerminos
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = estado.aceptaTerminos, onCheckedChange = null, enabled = habilitado)
            Text("Acepto los términos de uso", color = TextoOscuro)
        }
        if (estado.error.isNotEmpty()) Text(estado.error, color = Rojo)
        BotonPrincipal(
            texto = if (estado.estaCargando) "Creando cuenta…" else "Continuar",
            onClick = viewModel::registrar,
            habilitado = habilitado
        )
        TextButton(
            onClick = onYaTengoCuenta,
            enabled = habilitado,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Ya tengo una cuenta", color = VerdeOscuro, fontWeight = FontWeight.SemiBold)
        }
    }
}
