package com.carteira.smsreader

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Mostra quantas vezes cada valor da tabela de pacotes entrou em um dia.
// As setas trocam o dia: ‹ volta, › avança (até hoje).
class ContagemActivity : AppCompatActivity() {

    // Valores da tabela de pacotes diários da Vodacom
    private val valores = listOf(10, 12, 15, 17, 20, 24, 25, 30, 40, 48, 50, 72, 120, 240)

    private val diaMs = 24L * 60 * 60 * 1000
    private var diasAtras = 0 // 0 = hoje, 1 = ontem, e assim por diante

    private lateinit var textoData: TextView
    private lateinit var botaoAnterior: TextView
    private lateinit var botaoProximo: TextView
    private lateinit var lista: LinearLayout
    private lateinit var textoOutros: TextView
    private lateinit var textoTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contagem)

        textoData = findViewById(R.id.textoDataContagem)
        botaoAnterior = findViewById(R.id.botaoDiaAnterior)
        botaoProximo = findViewById(R.id.botaoDiaSeguinte)
        lista = findViewById(R.id.listaContagem)
        textoOutros = findViewById(R.id.textoOutrosContagem)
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

        lista.removeAllViews()
        for (v in valores) {
            val quantidade = entradas.count { Math.abs(it.valor - v) < 0.01 }
            lista.addView(linha("entrou $v MT", quantidade))
        }

        val outros = entradas.count { t -> valores.none { Math.abs(t.valor - it) < 0.01 } }
        textoOutros.text = "Outros valores: $outros vez(es)"

        val total = entradas.sumOf { it.valor }
        textoTotal.text = String.format(Locale.US, "Total recebido no dia: %.2f MT", total)
    }

    // Início do dia (00:00) de hoje ou de N dias atrás
    private fun inicioDoDia(diasAtras: Int): Long = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -diasAtras)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun linha(texto: String, quantidade: Int): LinearLayout {
        val linha = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 14, 0, 14)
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

        linha.addView(esquerda)
        linha.addView(direita)
        return linha
    }
}
