package com.example.appenveda.models

import java.time.LocalDate

data class InspeccionDTO(
    val id: Long,
    val nombreEmbarcacion: String,
    val fecha: LocalDate,
    val resultado: Boolean,
    val matricula: String,
    val urlFoto: String
)
