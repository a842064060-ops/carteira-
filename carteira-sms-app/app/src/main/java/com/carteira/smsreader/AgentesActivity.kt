package com.carteira.smsreader

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

// Mostra, numa tela própria, os depósitos/levantamentos em agentes e as taxas pagas,
// separados dos movimentos entre pessoas (que ficam na tela principal)
class AgentesActivity : AppCompatActivity() {

    private fun mt(valor: Double): String = String.format(Locale.US, "%.2f MT", valor)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhe_agentes)

        val transacoes = Cache.transacoesParaAgentes

        findViewById<TextView>(R.id.botaoVoltar).setOnClickListener { finish() }

        val depositos = transacoes.filter { it.categoria == "Deposito" }
        val levantamentos = transacoes.filter { it.categoria == "Levantamento" }
        val taxas = (depositos + levantamentos).sumOf { it.taxa }
        val entrePessoas = transacoes.filter { it.categoria == "Pessoa" }.sumOf { it.valor }

        findViewById<TextView>(R.id.textoDepositos).text = mt(depositos.sumOf { it.valor })
        findViewById<TextView>(R.id.textoLevantamentos).text = mt(levantamentos.sumOf { it.valor })
        findViewById<TextView>(R.id.textoTaxas).text = mt(taxas)
        findViewById<TextView>(R.id.textoEntrePessoas).text = mt(entrePessoas)

        val listaAgentes = findViewById<RecyclerView>(R.id.listaAgentes)
        listaAgentes.layoutManager = LinearLayoutManager(this)
        val movimentosComAgentes = (depositos + levantamentos).sortedByDescending { it.dataHora }
        listaAgentes.adapter = TransacaoAdapter(movimentosComAgentes)
    }
}
