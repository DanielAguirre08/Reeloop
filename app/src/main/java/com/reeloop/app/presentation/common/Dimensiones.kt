package com.reeloop.app.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

/** Adapta filas densas a celulares angostos o con texto ampliado. */
@Composable
fun esPantallaCompacta(): Boolean {
    val configuracion = LocalConfiguration.current
    return configuracion.screenWidthDp < 360 || configuracion.fontScale > 1.2f
}
