package com.carteira.smsreader

data class ResumoDia(
    val dataTexto: String,
    val totalEntrou: Double,
    val totalSaiu: Double
) {
    val liquido: Double get() = totalEntrou - totalSaiu
}
