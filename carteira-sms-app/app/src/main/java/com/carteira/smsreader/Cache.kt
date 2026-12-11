package com.carteira.smsreader

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Guarda as transações num arquivo do próprio app para abrir já com os dados,
// e serve também para passar listas de transações entre telas (em memória,
// sem depender do limite de tamanho do Intent)
object Cache {
    private const val ARQUIVO = "transacoes.json"

    // Usado só para levar a lista filtrada até a tela de Agentes nesta mesma sessão do app
    var transacoesParaAgentes: List<Transacao> = emptyList()

    // Todas as transações da sessão, para a tela de conversa filtrar por pessoa
    var todasParaConversa: List<Transacao> = emptyList()

    fun paraJson(lista: List<Transacao>): String {
        val array = JSONArray()
        for (t in lista) {
            array.put(JSONObject().apply {
                put("tipo", t.tipo)
                put("servico", t.servico)
                put("valor", t.valor)
                put("contraparte", t.contraparte)
                put("dataHora", t.dataHora)
                if (t.saldoApos != null) put("saldoApos", t.saldoApos) else put("saldoApos", JSONObject.NULL)
                put("categoria", t.categoria)
                put("taxa", t.taxa)
                put("numero", t.numero)
            })
        }
        return array.toString()
    }

    fun deJson(texto: String): List<Transacao> {
        return try {
            val array = JSONArray(texto)
            List(array.length()) { i ->
                val o = array.getJSONObject(i)
                Transacao(
                    tipo = o.getString("tipo"),
                    servico = o.getString("servico"),
                    valor = o.getDouble("valor"),
                    contraparte = o.getString("contraparte"),
                    dataHora = o.getLong("dataHora"),
                    saldoApos = if (o.isNull("saldoApos")) null else o.getDouble("saldoApos"),
                    categoria = if (o.has("categoria")) o.getString("categoria") else "Pessoa",
                    taxa = if (o.has("taxa")) o.getDouble("taxa") else 0.0,
                    numero = if (o.has("numero")) o.getString("numero") else ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun salvar(context: Context, lista: List<Transacao>) {
        val temp = File(context.filesDir, "$ARQUIVO.tmp")
        temp.writeText(paraJson(lista))
        temp.renameTo(File(context.filesDir, ARQUIVO))
    }

    fun carregar(context: Context): List<Transacao> {
        val arquivo = File(context.filesDir, ARQUIVO)
        if (!arquivo.exists()) return emptyList()
        return deJson(arquivo.readText())
    }
}
