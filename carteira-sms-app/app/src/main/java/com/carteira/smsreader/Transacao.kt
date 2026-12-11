package com.carteira.smsreader

data class Transacao(
    val tipo: String,       // "Recebido" ou "Enviado"
    val servico: String,    // "M-Pesa" ou "E-Mola"
    val valor: Double,
    val contraparte: String, // nome ou número da outra pessoa, ou nome do agente
    val dataHora: Long,     // timestamp da própria SMS
    val saldoApos: Double?, // saldo informado na mensagem, se houver
    val categoria: String = "Pessoa", // "Deposito", "Levantamento" ou "Pessoa"
    val taxa: Double = 0.0,  // taxa cobrada na operação, se houver
    val numero: String = "" // telefone ou conta da outra pessoa, se houver
)
