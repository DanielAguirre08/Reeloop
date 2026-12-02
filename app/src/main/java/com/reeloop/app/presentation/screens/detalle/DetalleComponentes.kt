package com.reeloop.app.presentation.screens.detalle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeloop.app.domain.model.Objeto
import com.reeloop.app.presentation.common.Etiqueta
import com.reeloop.app.presentation.common.colorCategoria
import com.reeloop.app.ui.theme.TextoGris
import com.reeloop.app.ui.theme.TextoOscuro
import com.reeloop.app.ui.theme.VerdePrincipal

// Toda la información del objeto (el mismo diseño de la versión 1)
@Composable
internal fun InfoObjeto(objeto: Objeto, disponible: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Tarjeta con la inicial del objeto
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(colorCategoria(objeto.categoria), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = objeto.nombre.take(1).uppercase(),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = objeto.nombre,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro,
                modifier = Modifier.weight(1f)
            )
            Etiqueta(texto = objeto.estado, destacada = disponible)
        }

        Text(text = "${objeto.categoria} · ${objeto.conservacion}", color = TextoGris)
        Text(text = "Publicado por ${objeto.propietarioNombre}", color = TextoGris)
        Text(text = objeto.descripcion, color = TextoOscuro, lineHeight = 24.sp)
        Text(text = "Peso aproximado: ${objeto.peso} kg", color = TextoGris)
        if (objeto.distrito.isNotBlank()) Text(text = "Distrito de entrega: ${objeto.distrito}", color = TextoGris)

        Column {
            Text(
                text = "MODALIDAD",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoGris,
                letterSpacing = 1.sp
            )
            Text(
                text = objeto.modalidad.uppercase(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = VerdePrincipal
            )
        }
    }
}
