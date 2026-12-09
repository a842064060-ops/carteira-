package com.carteira.smsreader

data class Transacao(
    val tipo: String,       // "Recebido" ou "Enviado"
    val servico: String,    // "M-Pesa" ou "E-Mola"
    val valor: Double,
    val contraparte: String, // nome ou número da outra pessoa
    val dataHora: Long,     // timestamp da própria SMS
    val saldoApos: Double?  // saldo informado na mensagem, se houver
)
