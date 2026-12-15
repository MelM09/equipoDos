package com.example.dogappv20.model

import java.io.Serializable

/** Clave del argumento de navegación con la cita seleccionada (Home -> Detalle -> Editar). */
const val ARG_CITA = "cita"

/** Cita veterinaria guardada en Firestore (colección "citas"). Serializable para viajar en un Bundle. */
data class Cita(
    val id: String = "",
    val turno: Int = 0,
    val nombreMascota: String = "",
    val raza: String = "",
    val propietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val imagenUrl: String = ""
) : Serializable
