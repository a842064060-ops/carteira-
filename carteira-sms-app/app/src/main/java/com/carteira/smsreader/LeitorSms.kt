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
        val c = corpo.lowercase()
        val valor = extrairPrimeiroValor(corpo) ?: return null

        // Entradas: "Recebeu X do Agente...", "Recebeste X de...", "Depositaste X no agente..."
        val entrada = c.contains("recebeu") || c.contains("recebeste") || c.contains("depositaste")
        // Saídas: "levantaste X no agente...", "Efetuou um levantamento de X...", "Transferiste/Enviaste X..."
        val saida = c.contains("levantaste") || c.contains("levantamento") ||
            c.contains("transferiste") || c.contains("enviaste")

        if (!entrada && !saida) return null

        return Transacao(
            tipo = if (entrada) "Recebido" else "Enviado",
            servico = "M-Pesa",
            valor = valor,
            contraparte = rotuloContraparte(c, contraparteMpesa(corpo)),
            dataHora = data,
            saldoApos = extrairSaldo(corpo)
        )
    }

    // Deixa o nome do agente com a ação: "Depositou no agente X", "Levantou no agente X"
    private fun rotuloContraparte(c: String, base: String): String {
        if (!base.startsWith("Agente: ")) return base
        val nome = base.removePrefix("Agente: ")
        return when {
            c.contains("depositaste") -> "Depositou no agente $nome"
            c.contains("levantaste") || c.contains("levantamento") -> "Levantou no agente $nome"
            c.contains("recebeu") -> "Recebeu do agente $nome"
            else -> "Agente: $nome"
        }
    }

    private fun extrairSaldo(corpo: String): Double? =
        Regex("saldo.*?e de\\s*([0-9.,]+)\\s*MT", RegexOption.IGNORE_CASE)
            .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()

    // Descobre quem é a outra parte: agente (com nome) ou pessoa
    private fun contraparteMpesa(corpo: String): String {
        // "do Agente ID 513478, NOME as ..." ou "no agente Banca X aos ..."
        val comHorario = Regex(
            "agente\\s+(?:ID\\s+)?(?:[\\d-]+\\s*[,-]?\\s*)?([^.,]+?)\\s*,?\\s*(?:as|aos|às)\\b",
            RegexOption.IGNORE_CASE
        ).find(corpo)?.groupValues?.getOrNull(1)?.trim()
        if (!comHorario.isNullOrEmpty()) return "Agente: $comHorario"

        // "no agente 95104 - NOME. O novo saldo..."
        val semHorario = Regex("agente\\s+([^.]+)", RegexOption.IGNORE_CASE)
            .find(corpo)?.groupValues?.getOrNull(1)?.trim()
        if (!semHorario.isNullOrEmpty()) return "Agente: $semHorario"

        // Pessoa: "Recebeste X de 258... - NOME"
        Regex("de\\s+([0-9]+)\\s*-\\s*([A-ZÀ-Ú ]+)", RegexOption.IGNORE_CASE)
            .find(corpo)?.groupValues?.getOrNull(2)?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }

        // Pessoa: "Transferiste X para NOME"
        Regex("para\\s+([A-ZÀ-Ú0-9 ]+)", RegexOption.IGNORE_CASE)
            .find(corpo)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }

        return "Desconhecido"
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
