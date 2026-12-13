package com.carteira.smsreader

import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Mostra quantas vezes cada valor da tabela de pacotes entrou em um dia.
// As setas trocam o dia: ‹ volta, › avança (até hoje).
// O botão "Outros valores" abre a lista das entradas fora da tabela.
class ContagemActivity : AppCompatActivity() {

    // Valores da tabela de pacotes diários da Vodacom
    private val valores = listOf(10, 12, 15, 17, 20, 24, 25, 30, 40, 48, 50, 72, 120, 240)

    private val diaMs = 24L * 60 * 60 * 1000
    private var diasAtras = 0 // 0 = hoje, 1 = ontem, e assim por diante
    private var outrosAbertos = false
    private var totalOutros = 0

    private lateinit var textoData: TextView
    private lateinit var botaoAnterior: TextView
    private lateinit var botaoProximo: TextView
    private lateinit var lista: LinearLayout
    private lateinit var botaoOutros: TextView
    private lateinit var listaOutros: LinearLayout
    private lateinit var textoTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contagem)

        textoData = findViewById(R.id.textoDataContagem)
        botaoAnterior = findViewById(R.id.botaoDiaAnterior)
        botaoProximo = findViewById(R.id.botaoDiaSeguinte)
        lista = findViewById(R.id.listaContagem)
        botaoOutros = findViewById(R.id.botaoOutrosContagem)
        listaOutros = findViewById(R.id.listaOutrosContagem)
        textoTotal = findViewById(R.id.textoTotalContagem)

        findViewById<TextView>(R.id.botaoVoltarContagem).setOnClickListener { finish() }

        botaoAnterior.setOnClickListener {
            diasAtras++
            mostrarDia()
        }
        botaoProximo.setOnClickListener {
            if (diasAtras > 0) {
                diasAtras--
                mostrarDia()
            }
        }

        botaoOutros.setOnClickListener {
            outrosAbertos = !outrosAbertos
            listaOutros.visibility = if (outrosAbertos) View.VISIBLE else View.GONE
            atualizarBotaoOutros()
        }

        mostrarDia()
    }

    private fun mostrarDia() {
        val inicio = inicioDoDia(diasAtras)
        val fim = inicio + diaMs

        val entradas = Cache.todasParaConversa.filter {
            it.tipo == "Recebido" && it.dataHora >= inicio && it.dataHora < fim
        }

        val dataTexto = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(inicio))
        textoData.text = if (diasAtras == 0) "Hoje · $dataTexto" else dataTexto

        botaoProximo.isEnabled = diasAtras > 0
        botaoProximo.alpha = if (diasAtras > 0) 1f else 0.3f

        // Linhas da tabela de pacotes
        lista.removeAllViews()
        for (v in valores) {
            val doValor = entradas.filter { Math.abs(it.valor - v) < 0.01 }
            lista.addView(linha("entrou $v MT", doValor.size, doValor))
        }

        // Valores fora da tabela, agrupados por valor
        val outros = entradas.filter { t -> valores.none { Math.abs(t.valor - it) < 0.01 } }
        totalOutros = outros.size
        val porValor = outros.groupBy { it.valor }

        listaOutros.removeAllViews()
        if (porValor.isEmpty()) {
            listaOutros.addView(TextView(this).apply {
                text = "Nenhuma entrada fora da tabela"
                setTextColor(Color.parseColor("#7F93B0"))
                setPadding(0, 14, 0, 14)
            })
        } else {
            for ((valor, doValor) in outros.groupBy { it.valor }.toSortedMap()) {
                listaOutros.addView(
                    linha(String.format(Locale.US, "entrou %.2f MT", valor), doValor.size, doValor)
                )
            }
        }
        atualizarBotaoOutros()

        val total = entradas.sumOf { it.valor }
        textoTotal.text = String.format(Locale.US, "Total recebido no dia: %.2f MT", total)
    }

    private fun atualizarBotaoOutros() {
        val seta = if (outrosAbertos) "▴" else "▾"
        botaoOutros.text = "Outros valores: $totalOutros vez(es)   $seta"
    }

    // Início do dia (00:00) de hoje ou de N dias atrás
    private fun inicioDoDia(diasAtras: Int): Long = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -diasAtras)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    // Uma linha: "entrou X MT — N vezes" e, embaixo, os nomes de quem enviou
    private fun linha(texto: String, quantidade: Int, movimentos: List<Transacao> = emptyList()): LinearLayout {
        val bloco = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 14, 0, 14)
        }

        val topo = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val esquerda = TextView(this).apply {
            text = texto
            textSize = 16f
            setTextColor(Color.parseColor("#FFFFFF"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val direita = TextView(this).apply {
            text = if (quantidade == 1) "1 vez" else "$quantidade vezes"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor(if (quantidade > 0) "#2ECC71" else "#7F93B0"))
            gravity = Gravity.END
        }

        topo.addView(esquerda)
        topo.addView(direita)
        bloco.addView(topo)

        if (movimentos.isNotEmpty()) {
            bloco.addView(TextView(this).apply {
                text = movimentos.map { it.contraparte }.distinct().joinToString(", ")
                textSize = 12f
                setTextColor(Color.parseColor("#B0C4DE"))
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                setPadding(0, 4, 0, 0)
            })
        }

        // Toque na linha abre a janela com todas as entradas desse valor
        if (movimentos.isNotEmpty()) {
            bloco.setOnClickListener { abrirDetalhe(texto, movimentos) }
        }

        return bloco
    }

    // Janela com todas as entradas de um valor: nome, serviço, data e hora
    private fun abrirDetalhe(titulo: String, movimentos: List<Transacao>) {
        val formato = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        val corpo = movimentos
            .sortedBy { it.dataHora }
            .joinToString("\n\n") { t ->
                "${t.contraparte}\n${t.servico} · ${formato.format(Date(t.dataHora))}"
            }

        AlertDialog.Builder(this)
            .setTitle("$titulo (${movimentos.size})")
            .setMessage(corpo)
            .setPositiveButton("Fechar", null)
            .show()
    }
}
