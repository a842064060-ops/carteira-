package com.carteira.smsreader

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TreeMap

class MainActivity : AppCompatActivity() {

    private enum class Periodo { HOJE, SEMANA, MES }

    private lateinit var listaDias: RecyclerView
    private lateinit var textoLiquido: TextView
    private lateinit var textoMedia: TextView
    private lateinit var textoQuantidade: TextView
    private lateinit var textoEntrou: TextView
    private lateinit var textoSaiu: TextView
    private lateinit var progressoEntrou: ProgressBar
    private lateinit var progressoSaiu: ProgressBar
    private lateinit var botaoHoje: TextView
    private lateinit var botaoSemana: TextView
    private lateinit var botaoMes: TextView

    private var todasTransacoes: List<Transacao> = emptyList()
    private var periodoAtual = Periodo.HOJE

    private val pedirPermissao = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedida ->
        if (concedida) {
            gerarRelatorio()
        } else {
            Toast.makeText(this, "Permissão de SMS é necessária para gerar o relatório", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        listaDias = findViewById(R.id.listaDias)
        listaDias.layoutManager = LinearLayoutManager(this)
        textoLiquido = findViewById(R.id.textoLiquido)
        textoMedia = findViewById(R.id.textoMedia)
        textoQuantidade = findViewById(R.id.textoQuantidade)
        textoEntrou = findViewById(R.id.textoEntrou)
        textoSaiu = findViewById(R.id.textoSaiu)
        progressoEntrou = findViewById(R.id.progressoEntrou)
        progressoSaiu = findViewById(R.id.progressoSaiu)
        botaoHoje = findViewById(R.id.botaoHoje)
        botaoSemana = findViewById(R.id.botaoSemana)
        botaoMes = findViewById(R.id.botaoMes)

        findViewById<TextView>(R.id.botaoAtualizar).setOnClickListener {
            verificarPermissaoEGerar()
        }
        botaoHoje.setOnClickListener { mudarPeriodo(Periodo.HOJE) }
        botaoSemana.setOnClickListener { mudarPeriodo(Periodo.SEMANA) }
        botaoMes.setOnClickListener { mudarPeriodo(Periodo.MES) }

        destacarPeriodo()
    }

    private fun verificarPermissaoEGerar() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            gerarRelatorio()
        } else {
            pedirPermissao.launch(Manifest.permission.READ_SMS)
        }
    }

    private fun mudarPeriodo(periodo: Periodo) {
        periodoAtual = periodo
        atualizarTela()
    }

    private fun gerarRelatorio() {
        todasTransacoes = LeitorSms.lerTodasTransacoes(this)

        if (todasTransacoes.isEmpty()) {
            Toast.makeText(this, "Nenhuma transação do M-Pesa/E-Mola encontrada nas SMS", Toast.LENGTH_LONG).show()
            return
        }

        atualizarTela()
        Toast.makeText(this, "Relatório atualizado: ${todasTransacoes.size} transações encontradas", Toast.LENGTH_SHORT).show()
    }

    // Início do período escolhido, à meia-noite
    private fun inicioDoPeriodo(periodo: Periodo): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        when (periodo) {
            Periodo.HOJE -> Unit
            Periodo.SEMANA -> cal.add(Calendar.DAY_OF_YEAR, -6)
            Periodo.MES -> cal.set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.timeInMillis
    }

    // Início de um dia específico (à meia-noite)
    private fun inicioDoDia(ms: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = ms
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun mt(valor: Double): String = String.format(Locale.US, "%.2f MT", valor)

    // Destaca o botão do período escolhido e apaga o destaque dos outros
    private fun destacarPeriodo() {
        val botoes = listOf(
            Periodo.HOJE to botaoHoje,
            Periodo.SEMANA to botaoSemana,
            Periodo.MES to botaoMes
        )
        for ((periodo, botao) in botoes) {
            val ativo = periodo == periodoAtual
            botao.setBackgroundResource(
                if (ativo) R.drawable.fundo_pilula_ativa else R.drawable.fundo_pilula
            )
            botao.setTypeface(null, if (ativo) Typeface.BOLD else Typeface.NORMAL)
            botao.setTextColor(Color.WHITE)
        }
    }

    private fun atualizarTela() {
        destacarPeriodo()
        if (todasTransacoes.isEmpty()) return

        val inicio = inicioDoPeriodo(periodoAtual)
        val filtradas = todasTransacoes.filter { it.dataHora >= inicio }

        // Agrupa por dia. A chave yyyyMMdd ordena certo (mais recente primeiro)
        val formatoChave = SimpleDateFormat("yyyyMMdd", Locale.US)
        val porDia = TreeMap<String, MutableList<Transacao>>(compareByDescending { it })

        for (t in filtradas) {
            val chave = formatoChave.format(Date(t.dataHora))
            porDia.getOrPut(chave) { mutableListOf() }.add(t)
        }

        val formatoDia = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val resumos = porDia.values.map { lista ->
            val ordenadas = lista.sortedByDescending { it.dataHora }
            val entrou = ordenadas.filter { it.tipo == "Recebido" }.sumOf { it.valor }
            val saiu = ordenadas.filter { it.tipo == "Enviado" }.sumOf { it.valor }
            val dataTexto = formatoDia.format(Date(ordenadas.first().dataHora))
            ResumoDia(dataTexto, entrou, saiu, ordenadas)
        }

        // Ao tocar num dia, abre a tela com as transações desse dia
        listaDias.adapter = ResumoAdapter(resumos) { dia ->
            val intent = Intent(this, DetalheDiaActivity::class.java)
            intent.putExtra(
                DetalheDiaActivity.EXTRA_DIA_INICIO,
                inicioDoDia(dia.transacoes.first().dataHora)
            )
            intent.putExtra(DetalheDiaActivity.EXTRA_DATA_TEXTO, dia.dataTexto)
            startActivity(intent)
        }

        // Totais do período inteiro
        val entrouTotal = filtradas.filter { it.tipo == "Recebido" }.sumOf { it.valor }
        val saiuTotal = filtradas.filter { it.tipo == "Enviado" }.sumOf { it.valor }
        val liquido = entrouTotal - saiuTotal
        val media = if (resumos.isNotEmpty()) liquido / resumos.size else 0.0

        textoLiquido.text = mt(liquido)
        textoMedia.text = "Média ${mt(media)}/dia"
        textoQuantidade.text = "${filtradas.size} transações"
        textoEntrou.text = mt(entrouTotal)
        textoSaiu.text = mt(saiuTotal)

        // Barras mostram a parte de entradas e saídas no total movimentado
        val total = entrouTotal + saiuTotal
        if (total > 0) {
            val pctEntrou = (entrouTotal * 100 / total).toInt()
            progressoEntrou.progress = pctEntrou
            progressoSaiu.progress = 100 - pctEntrou
        } else {
            progressoEntrou.progress = 0
            progressoSaiu.progress = 0
        }
    }
}
