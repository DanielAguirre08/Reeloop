package com.reeloop.app.presentation.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.reeloop.app.presentation.common.BotonPrincipal
import com.reeloop.app.presentation.common.BotonSecundario
import com.reeloop.app.presentation.common.CampoTexto
import com.reeloop.app.presentation.common.LogoReeloop
import com.reeloop.app.ui.theme.Rojo
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdeOscuro

@Composable
fun LoginScreen(
    onSesionIniciada: () -> Unit,
    onCrearCuenta: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val habilitado = !estado.estaCargando && !estado.sesionIniciada

    LaunchedEffect(estado.sesionIniciada) {
        if (estado.sesionIniciada) onSesionIniciada()
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LogoReeloop()
            Text("ReLoop", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = VerdeOscuro)
        }
        Text("Da una segunda vida a objetos útiles", color = TextoGris)
        Spacer(Modifier.height(28.dp))
        Text("Bienvenido de nuevo", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        CampoTexto(
            valor = estado.correo,
            onCambio = viewModel::cambiarCorreo,
            etiqueta = "Correo electrónico",
            teclado = KeyboardType.Email,
            habilitado = habilitado
        )
        CampoTexto(
            valor = estado.clave,
            onCambio = viewModel::cambiarClave,
            etiqueta = "Contraseña",
            esPassword = true,
            habilitado = habilitado
        )
        if (estado.error.isNotEmpty()) Text(estado.error, color = Rojo)
        BotonPrincipal(
            texto = if (estado.estaCargando) "Entrando…" else "Entrar",
            onClick = viewModel::entrar,
            habilitado = habilitado
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "¿Aún no tienes cuenta?",
            color = TextoGris,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        BotonSecundario("Crear cuenta", onCrearCuenta, habilitado = habilitado)
    }
}
