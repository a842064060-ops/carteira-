package com.carteira.smsreader

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

// Tela de conversa: mostra as movimentações de uma pessoa (ou número) como um chat
class ConversaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_BUSCA = "extra_busca"
    }

    private val diaMs = 24L * 60 * 60 * 1000

    private lateinit var titulo: TextView
    private lateinit var textoResumo: TextView
    private lateinit var textoVazio: TextView
    private lateinit var listaConversa: RecyclerView
    private lateinit var chips: List<Pair<TextView, Int>> // botão e quantos dias (0 = tudo)

    private var diasSelecionados = 0
    private var doContato: List<Transacao> = emptyList()

    private fun mt(valor: Double): String = String.format(Locale.US, "%.2f MT", valor)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversa)

        titulo = findViewById(R.id.titulo)
        textoResumo = findViewById(R.id.textoResumo)
        textoVazio = findViewById(R.id.textoVazio)
        listaConversa = findViewById(R.id.listaConversa)
        listaConversa.layoutManager = LinearLayoutManager(this)

        findViewById<TextView>(R.id.botaoVoltar).setOnClickListener { finish() }

        chips = listOf(
            findViewById<TextView>(R.id.chip7) to 7,
            findViewById<TextView>(R.id.chip14) to 14,
            findViewById<TextView>(R.id.chip30) to 30,
            findViewById<TextView>(R.id.chip90) to 90,
            findViewById<TextView>(R.id.chip180) to 180,
            findViewById<TextView>(R.id.chip365) to 365,
            findViewById<TextView>(R.id.chipTudo) to 0
        )
        for ((botao, dias) in chips) {
            botao.setOnClickListener {
                diasSelecionados = dias
                atualizar()
            }
        }

        // Usa os dados da sessão; se não houver, carrega do cache salvo no celular
        val fonte = if (Cache.todasParaConversa.isNotEmpty()) Cache.todasParaConversa else Cache.carregar(this)
        val busca = (intent.getStringExtra(EXTRA_BUSCA) ?: "").trim().lowercase(Locale.getDefault())

        doContato = fonte
            .filter { it.contraparte.lowercase(Locale.getDefault()).contains(busca) || it.numero.contains(busca) }
            .sortedBy { it.dataHora } // chat: mais antigo em cima, mais recente embaixo

        titulo.text = doContato.firstOrNull()?.contraparte
            ?: intent.getStringExtra(EXTRA_BUSCA)
            ?: "Conversa"

        atualizar()
    }

    private fun atualizar() {
        for ((botao, dias) in chips) {
            val ativo = dias == diasSelecionados
            botao.setBackgroundResource(if (ativo) R.drawable.fundo_pilula_ativa else R.drawable.fundo_pilula)
            botao.setTypeface(null, if (ativo) Typeface.BOLD else Typeface.NORMAL)
        }

        val agora = System.currentTimeMillis()
        val periodo = if (diasSelecionados == 0) doContato
        else doContato.filter { it.dataHora >= agora - diasSelecionados * diaMs }

        val recebido = periodo.filter { it.tipo == "Recebido" }.sumOf { it.valor }
        val enviado = periodo.filter { it.tipo == "Enviado" }.sumOf { it.valor }
        textoResumo.text = "Recebido: ${mt(recebido)}  ·  Enviado: ${mt(enviado)}  ·  ${periodo.size} movimentos"

        textoVazio.visibility = if (periodo.isEmpty()) View.VISIBLE else View.GONE
        listaConversa.adapter = ConversaAdapter(periodo)
        if (periodo.isNotEmpty()) listaConversa.scrollToPosition(periodo.size - 1)
    }
}
