package com.equipo.sanmarkfood.restaurante.domain.model.resenas

sealed class ErrorResenas : Exception() {
    data object SinConexion : ErrorResenas()
    data object Desconocido : ErrorResenas()
}
