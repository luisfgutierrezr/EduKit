package com.example.edukit.items

data class SolicitudItem(
    val id: String = "",
    val tituloLibro: String? = null,
    val autorLibro: String? = null,
    val edicionLibro: String? = null,
    val estadoLibro: String? = null,
    val solicitanteId: String = ""
) {
    // No-argument constructor required for Firebase
    @Suppress("UNUSED")
    constructor() : this("", null, null, null, null, "")
}
