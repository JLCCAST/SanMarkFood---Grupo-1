
package com.equipo.sanmarkfood.comensal.domain.model.resenas

data class Resena(
    val id: String,
    val comensalNombre: String,
    val estrellas: Int,
    val comentario: String?,
    val creadoEn: Long?,
    val respuestaRestaurante: String? = null,
)

sealed class ErrorListarResenas : Exception() {
    data object SinConexion : ErrorListarResenas()
    data object SesionInvalida : ErrorListarResenas()
    data object LocalNoDisponible : ErrorListarResenas()
    data object DatosInvalidos : ErrorListarResenas()
    data object Desconocido : ErrorListarResenas()
}
