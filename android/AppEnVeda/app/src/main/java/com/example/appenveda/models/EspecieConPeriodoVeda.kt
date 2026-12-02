package com.example.appenveda.models

import java.time.LocalDate

data class EspecieConPeriodoVeda(
    val nombreComun: String,
    val nombreCientifico: String,
    val fechaInicio: LocalDate,
    val ubicacion: String,
    val urlFoto: String
)
