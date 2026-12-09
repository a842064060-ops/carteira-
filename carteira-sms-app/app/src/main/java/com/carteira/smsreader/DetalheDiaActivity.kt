package com.carteira.smsreader

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class DetalheDiaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_DIA_INICIO = "dia_inicio"
        const val EXTRA_DATA_TEXTO = "data_texto"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhe_dia)

        val inicio = intent.getLongExtra(EXTRA_DIA_INICIO, 0L)
        val dataTexto = intent.getStringExtra(EXTRA_DATA_TEXTO) ?: ""
        val fim = inicio + 24L * 60 * 60 * 1000

        findViewById<TextView>(R.id.botaoVoltar).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tituloDia).text = dataTexto

        // Só as transações deste dia, da mais recente para a mais antiga
        val doDia = LeitorSms.lerTodasTransacoes(this)
            .filter { it.dataHora >= inicio && it.dataHora < fim }
            .sortedByDescending { it.dataHora }

        val entrou = doDia.filter { it.tipo == "Recebido" }.sumOf { it.valor }
        val saiu = doDia.filter { it.tipo == "Enviado" }.sumOf { it.valor }

        findViewById<TextView>(R.id.textoLiquidoDia).text =
            String.format(Locale.US, "%.2f MT", entrou - saiu)
        findViewById<TextView>(R.id.textoEntrouDia).text =
            String.format(Locale.US, "Entrou: %.2f MT", entrou)
        findViewById<TextView>(R.id.textoSaiuDia).text =
            String.format(Locale.US, "Saiu: %.2f MT", saiu)

        val lista = findViewById<RecyclerView>(R.id.listaTransacoes)
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = TransacaoAdapter(doDia)
    }
}
