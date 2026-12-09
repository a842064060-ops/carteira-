package com.carteira.smsreader

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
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
    private lateinit var textoResumo: TextView
    private lateinit var botaoHoje: Button
    private lateinit var botaoSemana: Button
    private lateinit var botaoMes: Button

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
        textoResumo = findViewById(R.id.textoResumo)
        botaoHoje = findViewById(R.id.botaoHoje)
        botaoSemana = findViewById(R.id.botaoSemana)
        botaoMes = findViewById(R.id.botaoMes)

        findViewById<Button>(R.id.botaoAtualizar).setOnClickListener {
            verificarPermissaoEGerar()
        }
        botaoHoje.setOnClickListener { mudarPeriodo(Periodo.HOJE) }
        botaoSemana.setOnClickListener { mudarPeriodo(Periodo.SEMANA) }
        botaoMes.setOnClickListener { mudarPeriodo(Periodo.MES) }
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

    private fun nomeDoPeriodo(periodo: Periodo): String = when (periodo) {
        Periodo.HOJE -> "Hoje"
        Periodo.SEMANA -> "Últimos 7 dias"
        Periodo.MES -> "Este mês"
    }

    private fun atualizarTela() {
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

        listaDias.adapter = ResumoAdapter(resumos)

        // Resumo do período inteiro
        val entrouTotal = filtradas.filter { it.tipo == "Recebido" }.sumOf { it.valor }
        val saiuTotal = filtradas.filter { it.tipo == "Enviado" }.sumOf { it.valor }
        textoResumo.text = String.format(
            Locale.US,
            "%s\nEntrou: %.2f MT\nSaiu: %.2f MT\nLíquido: %.2f MT",
            nomeDoPeriodo(periodoAtual), entrouTotal, saiuTotal, entrouTotal - saiuTotal
        )
    }
}
