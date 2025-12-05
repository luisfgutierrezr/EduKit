package com.example.edukit.items

data class OfertaItem(
    val id: String = "",
    val solicitudId: String = "",
    val precioLibro: Double = 0.0,
    val ofertanteId: String = "",
    val fotosLibro: String? = null,
    val aceptado: Boolean?= false,
) {
    // No-argument constructor required for Firebase
    @Suppress("UNUSED")
    constructor() : this("", "", 0.0, "", null, false)
}