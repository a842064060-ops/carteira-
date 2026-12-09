package com.carteira.smsreader

data class ResumoDia(
    val dataTexto: String,
    val totalEntrou: Double,
    val totalSaiu: Double,
    val transacoes: List<Transacao>
) {
    val liquido: Double get() = totalEntrou - totalSaiu
}
