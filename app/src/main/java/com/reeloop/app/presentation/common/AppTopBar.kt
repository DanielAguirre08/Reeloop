package com.reeloop.app.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.navigation.Rutas
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdePrincipal

@Composable
fun ApptopBar(navController: NavController, sesion: SesionRepository) {
    val entrada by navController.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    if (ruta == null || ruta in Rutas.sinBarras) return

    val usuario by sesion.usuario.collectAsState()
    val inicial = usuario?.nombre?.firstOrNull()?.uppercase() ?: "R"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (ruta in Rutas.conFlechaAtras) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextoOscuro)
            }
        } else {
            Spacer(Modifier.width(8.dp))
            LogoReeloop(tamaño = 32.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = Rutas.getTitulo(ruta),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextoOscuro,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier.size(32.dp).background(VerdePrincipal, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(inicial, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
