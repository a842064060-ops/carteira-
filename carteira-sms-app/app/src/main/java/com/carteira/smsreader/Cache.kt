package com.carteira.smsreader

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Guarda as transações num arquivo do próprio app para abrir já com os dados
object Cache {
    private const val ARQUIVO = "transacoes.json"

    fun salvar(context: Context, lista: List<Transacao>) {
        val array = JSONArray()
        for (t in lista) {
            array.put(JSONObject().apply {
                put("tipo", t.tipo)
                put("servico", t.servico)
                put("valor", t.valor)
                put("contraparte", t.contraparte)
                put("dataHora", t.dataHora)
                if (t.saldoApos != null) put("saldoApos", t.saldoApos) else put("saldoApos", JSONObject.NULL)
            })
        }
        val temp = File(context.filesDir, "$ARQUIVO.tmp")
        temp.writeText(array.toString())
        temp.renameTo(File(context.filesDir, ARQUIVO))
    }

    fun carregar(context: Context): List<Transacao> {
        val arquivo = File(context.filesDir, ARQUIVO)
        if (!arquivo.exists()) return emptyList()
        return try {
            val array = JSONArray(arquivo.readText())
            List(array.length()) { i ->
                val o = array.getJSONObject(i)
                Transacao(
                    tipo = o.getString("tipo"),
                    servico = o.getString("servico"),
                    valor = o.getDouble("valor"),
                    contraparte = o.getString("contraparte"),
                    dataHora = o.getLong("dataHora"),
                    saldoApos = if (o.isNull("saldoApos")) null else o.getDouble("saldoApos")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
