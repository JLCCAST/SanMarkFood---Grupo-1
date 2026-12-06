package com.equipo.sanmarkfood.restaurante.domain.model.resenas

sealed class ErrorResenas : Exception() {
    data object SinConexion : ErrorResenas()
    data object RespuestaInvalida : ErrorResenas()
    data object NoEncontrada : ErrorResenas()
    data object Desconocido : ErrorResenas()
}
