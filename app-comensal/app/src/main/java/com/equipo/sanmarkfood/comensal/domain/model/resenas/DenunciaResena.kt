package com.equipo.sanmarkfood.comensal.domain.model.resenas

data class DenunciaResena(
    val restauranteId: String,
    val resenaId: String,
    val motivo: String,
) {
    companion object {
        val MOTIVOS = listOf("ofensivo", "falso", "spam", "otro")
    }
}

sealed class ErrorDenunciarResena : Exception() {
    data object SinConexion : ErrorDenunciarResena()
    data object YaDenunciada : ErrorDenunciarResena()
    data object NoEncontrada : ErrorDenunciarResena()
    data object NoAutorizado : ErrorDenunciarResena()
    data object DatosInvalidos : ErrorDenunciarResena()
    data object Desconocido : ErrorDenunciarResena()
}