package com.carteira.smsreader

import android.content.Context
import android.provider.Telephony
import java.util.regex.Pattern

object LeitorSms {

    // Padrões para capturar valor em "XX.XXMT" ou "XX,XXX.XXMT"
    private val padraoValor = Pattern.compile("([0-9][0-9.,]*)\\s*MT")

    // Acha o número de telefone (258XXXXXXXXX ou 8X XXX XXXX) ou conta no texto da SMS
    private val padraoNumero = Pattern.compile("\\b(258\\d{9}|8[2-7]\\d{7})\\b")

    private fun numeroDe(corpo: String): String {
        val m = padraoNumero.matcher(corpo)
        return if (m.find()) m.group(1) ?: "" else ""
    }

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

    private fun extrairValorApos(texto: String, palavraChave: String): Double? {
        val m = Pattern.compile(
            Pattern.quote(palavraChave) + "\\D*?([0-9][0-9.,]*)\\s*MT",
            Pattern.CASE_INSENSITIVE
        ).matcher(texto)
        if (m.find()) {
            return m.group(1)?.replace(",", "")?.toDoubleOrNull()
        }
        return null
    }

    private fun extrairSaldo(corpo: String): Double? {
        // Cobre "novo saldo M-Pesa e de X MT", "Novo saldo: X MT", "saldo da tua conta e X MT" etc.
        return Regex("(?:novo saldo|saldo).*?(?:e de|e|:)\\s*([0-9][0-9.,]*)\\s*MT", RegexOption.IGNORE_CASE)
            .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
    }

    // ---------- M-PESA ----------

    private fun interpretarMpesa(corpo: String, data: Long): Transacao? {
        val c = corpo.lowercase()
        val valor = extrairPrimeiroValor(corpo) ?: return null
        val saldo = extrairSaldo(corpo)
        val taxa = extrairValorApos(corpo, "Taxa") ?: extrairValorApos(corpo, "taxa foi de") ?: 0.0

        // --- Levantamento no agente: "levantaste X no agente ID - NOME. O novo saldo..." ---
        if (c.contains("levantaste") || c.contains("levantamento")) {
            val nomeAgente = Regex("agente\\s+(?:id\\s+)?([0-9]+)\\s*-\\s*(.+?)\\.\\s*O\\s+(?:novo|teu)\\s+saldo", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.let { "${it[1]} - ${it[2].trim()}" }
                ?: Regex("agente\\s+(?:id\\s+)?([0-9]+)\\s*-\\s*([^.]+)", RegexOption.IGNORE_CASE)
                    .find(corpo)?.groupValues?.let { "${it[1]} - ${it[2].trim()}" }
                ?: "Agente"
            return Transacao("Enviado", "M-Pesa", valor, "Levantamento no agente $nomeAgente", data, saldo, "Levantamento", taxa)
        }

        // --- Depósito no agente: "Depositaste o valor de X no agente NOME ..." ---
        if (c.contains("depositaste")) {
            val nomeAgente = Regex("agente\\s+([^.]+?)\\s*(?:aos|as|às)\\b", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.trim()
                ?: Regex("agente\\s+([^.]+)", RegexOption.IGNORE_CASE)
                    .find(corpo)?.groupValues?.getOrNull(1)?.trim()
                ?: "Agente"
            return Transacao("Recebido", "M-Pesa", valor, "Depósito no agente $nomeAgente", data, saldo, "Deposito", taxa)
        }

        // --- Recebimento de pessoa: "Recebeste X de TELEFONE - NOME ..." ---
        if (c.contains("recebeste")) {
            val contraparte = Regex("de\\s+([0-9]+)\\s*-\\s*([A-ZÀ-Ú ]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(2)?.trim() ?: "Desconhecido"
            return Transacao("Recebido", "M-Pesa", valor, contraparte, data, saldo, "Pessoa", taxa, numeroDe(corpo))
        }

        // --- Envio/transferência para pessoa ---
        if (c.contains("transferiste") || c.contains("enviaste")) {
            val contraparte = Regex("para\\s+([A-ZÀ-Ú0-9 ]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.trim() ?: "Desconhecido"
            return Transacao("Enviado", "M-Pesa", valor, contraparte, data, saldo, "Pessoa", taxa, numeroDe(corpo))
        }

        return null
    }

    // ---------- E-MOLA ----------

    private fun interpretarEmola(corpo: String, data: Long): Transacao? {
        val c = corpo.lowercase()
        val valor = extrairPrimeiroValor(corpo) ?: return null
        val taxa = extrairValorApos(corpo, "Taxa") ?: 0.0

        // --- Levantamento no agente: "Efetuou um levantamento de X no Agente ID NUM, NOME as ..." ---
        if (c.contains("levantamento") || c.contains("levantou")) {
            val agenteId = Regex("agente\\s+id\\s+([0-9]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)
            val nomeAgente = Regex("agente\\s+id\\s+[0-9]+\\s*,\\s*([^,]+?)\\s*as\\b", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.trim()
            val saldo = Regex("novo saldo:?\\s*([0-9.,]+)\\s*MT", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            val rotulo = if (agenteId != null && nomeAgente != null) "$agenteId - $nomeAgente" else (nomeAgente ?: agenteId ?: "Agente")
            return Transacao("Enviado", "E-Mola", valor, "Levantamento no agente $rotulo", data, saldo, "Levantamento", taxa)
        }

        // --- Depósito no agente: "Recebeu X do Agente ID NUM, NOME, as ..." ---
        if (c.contains("recebeu") && c.contains("agente")) {
            val agenteId = Regex("agente\\s+id\\s+([0-9]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)
            val nomeAgente = Regex("agente\\s+id\\s+[0-9]+\\s*,\\s*([^,]+?)\\s*,?\\s*as\\b", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.trim()
            val saldo = Regex("novo saldo:?\\s*([0-9.,]+)\\s*MT", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            val rotulo = if (agenteId != null && nomeAgente != null) "$agenteId - $nomeAgente" else (nomeAgente ?: agenteId ?: "Agente")
            return Transacao("Recebido", "E-Mola", valor, "Depósito no agente $rotulo", data, saldo, "Deposito", taxa)
        }

        // --- Recebimento de pessoa comum: "Recebeu X de TELEFONE, NOME as ..." ---
        if (c.contains("recebeu")) {
            val contraparte = Regex("de\\s+([0-9]+)\\s*,\\s*([A-Za-zÀ-ú ]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(2)?.trim() ?: "Desconhecido"
            val saldo = Regex("saldo\\s*e\\s*de\\s*([0-9.,]+)\\s*MT", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            return Transacao("Recebido", "E-Mola", valor, contraparte, data, saldo, "Pessoa", taxa, numeroDe(corpo))
        }

        // --- Envio: "Transferiste X para conta NUMERO, nome: NOME ..." ---
        if (c.contains("transferiste")) {
            val contraparte = Regex("nome:\\s*([A-Za-zÀ-ú ]+)", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.trim() ?: "Desconhecido"
            val saldo = Regex("conta\\s*e\\s*([0-9.,]+)\\s*MT", RegexOption.IGNORE_CASE)
                .find(corpo)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            return Transacao("Enviado", "E-Mola", valor, contraparte, data, saldo, "Pessoa", taxa, numeroDe(corpo))
        }

        return null
    }
}
