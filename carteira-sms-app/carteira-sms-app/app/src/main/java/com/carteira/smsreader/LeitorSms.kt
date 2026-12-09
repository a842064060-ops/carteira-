package com.carteira.smsreader

import android.content.Context
import android.provider.Telephony
import java.util.regex.Pattern

object LeitorSms {

    // Padrões para capturar valor em "XX.XXMT" ou "XX,XXX.XXMT"
    private val padraoValor = Pattern.compile("([0-9][0-9.,]*)\\s*MT")

    fun lerTodasTransacoes(context: Context): List<Transacao> {
        val transacoes = mutableListOf<Transacao>()

        val uri = Telephony.Sms.CONTENT_URI
        val projecao = arrayOf(
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )

        val cursor = context.contentResolver.query(uri, projecao, null, null, "${Telephony.Sms.DATE} DESC")

        cursor?.use {
            val idxAddress = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val idxBody = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val idxDate = it.getColumnIndexOrThrow(Telephony.Sms.DATE)

            while (it.moveToNext()) {
                val remetente = it.getString(idxAddress) ?: ""
                val corpo = it.getString(idxBody) ?: ""
                val data = it.getLong(idxDate)

                val remetenteUpper = remetente.uppercase()
                val corpoLower = corpo.lowercase()

                when {
                    remetenteUpper.contains("M-PESA") || remetenteUpper.contains("MPESA") -> {
                        interpretarMpesa(corpo, data)?.let { t -> transacoes.add(t) }
                    }
                    remetenteUpper.contains("EMOLA") || remetenteUpper.contains("E-MOLA") || remetenteUpper.contains("MOVITEL") -> {
                        interpretarEmola(corpo, data)?.let { t -> transacoes.add(t) }
                    }
                }
            }
        }

        return transacoes
    }

    private fun extrairPrimeiroValor(texto: String): Double? {
        val m = padraoValor.matcher(texto)
        if (m.find()) {
            val bruto = m.group(1)?.replace(",", "") ?: return null
            return bruto.toDoubleOrNull()
        }
        return null
    }

    private fun interpretarMpesa(corpo: String, data: Long): Transacao? {
        val corpoLower = corpo.lowercase()

        // Recebimento: "Recebeste X.XXMT de TELEFONE - NOME ..."
        if (corpoLower.contains("recebeste")) {
            val valor = extrairPrimeiroValor(corpo) ?: return null
            val contraparte = Regex("de\\s+([0-9]+)\\s*-\\s*([A-ZÀ-Ú ]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(2)?.trim() ?: "Desconhecido"
            val saldo = Regex("saldo.*?e de\\s*([0-9.,]+)\\s*MT", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            return Transacao("Recebido", "M-Pesa", valor, contraparte, data, saldo)
        }

        // Envio/transferência (caso apareça "Transferiste" ou "Enviaste")
        if (corpoLower.contains("transferiste") || corpoLower.contains("enviaste") || corpoLower.contains("levantaste")) {
            val valor = extrairPrimeiroValor(corpo) ?: return null
            val contraparte = Regex("para\\s+([A-ZÀ-Ú0-9 ]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.trim() ?: "Desconhecido"
            val saldo = Regex("saldo.*?e de\\s*([0-9.,]+)\\s*MT", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            return Transacao("Enviado", "M-Pesa", valor, contraparte, data, saldo)
        }

        return null
    }

    private fun interpretarEmola(corpo: String, data: Long): Transacao? {
        val corpoLower = corpo.lowercase()

        // Recebimento: "Recebeu X.XXMT de TELEFONE, NOME as ..."
        if (corpoLower.contains("recebeu")) {
            val valor = extrairPrimeiroValor(corpo) ?: return null
            val contraparte = Regex("de\\s+([0-9]+)\\s*,\\s*([A-Za-zÀ-ú ]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(2)?.trim() ?: "Desconhecido"
            val saldo = Regex("saldo\\s*e\\s*de\\s*([0-9.,]+)\\s*MT", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            return Transacao("Recebido", "E-Mola", valor, contraparte, data, saldo)
        }

        // Envio: "Transferiste X.XXMT para conta NUMERO, nome: NOME ..."
        if (corpoLower.contains("transferiste")) {
            val valor = extrairPrimeiroValor(corpo) ?: return null
            val contraparte = Regex("nome:\\s*([A-Za-zÀ-ú ]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.trim() ?: "Desconhecido"
            val saldo = Regex("conta\\s*e\\s*([0-9.,]+)\\s*MT", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            return Transacao("Enviado", "E-Mola", valor, contraparte, data, saldo)
        }

        return null
    }
}
