package com.reeloop.app.domain.model

object Opciones {
    const val DISPONIBLE = "Disponible"
    const val SOLICITADO = "Solicitado"
    const val ACEPTADO = "Aceptado"
    const val ENTREGADO = "Entregado"

    const val DONACION = "Donación"
    const val PRESTAMO = "Préstamo"
    const val INTERCAMBIO = "Intercambio"

    // Préstamo se conserva para poder leer registros antiguos, pero ya no
    // puede elegirse al publicar ni aparece como filtro en Explorar.
    val modalidades = listOf(DONACION, INTERCAMBIO)
    val categorias = listOf("Académico", "Libros", "Accesorios", "Hogar", "Tecnología", "Ropa", "Otros")
    val conservaciones = listOf("Como nuevo", "Buen estado", "Usado")
    val distritosLima = listOf(
        "Ancón", "Ate", "Barranco", "Breña", "Carabayllo", "Chaclacayo", "Chorrillos",
        "Cieneguilla", "Comas", "El Agustino", "Independencia", "Jesús María", "La Molina",
        "La Victoria", "Lima", "Lince", "Los Olivos", "Lurigancho-Chosica", "Lurín",
        "Magdalena del Mar", "Miraflores", "Pachacámac", "Pucusana", "Pueblo Libre",
        "Puente Piedra", "Punta Hermosa", "Punta Negra", "Rímac", "San Bartolo", "San Borja",
        "San Isidro", "San Juan de Lurigancho", "San Juan de Miraflores", "San Luis",
        "San Martín de Porres", "San Miguel", "Santa Anita", "Santa María del Mar",
        "Santa Rosa", "Santiago de Surco", "Surquillo", "Villa El Salvador",
        "Villa María del Triunfo"
    )
}
