package com.carteira.smsreader

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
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

    private val diaMs = 24L * 60 * 60 * 1000

    // Primeiro mês que o app deixa escolher
    private val mesMinimo: Calendar = primeiroDoMes(
        Calendar.getInstance().apply { set(2026, Calendar.JUNE, 1) }
    )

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
    private lateinit var navMes: LinearLayout
    private lateinit var botaoMesAnterior: TextView
    private lateinit var botaoMesProximo: TextView
    private lateinit var textoMes: TextView
    private lateinit var campoPesquisa: EditText
    private lateinit var botaoAgentes: View
    private lateinit var botaoConversa: TextView
    private lateinit var graficoServicos: GraficoServicosView
    private lateinit var textoPctMpesa: TextView
    private lateinit var textoPctEmola: TextView
    private lateinit var textoValorMpesa: TextView
    private lateinit var textoValorEmola: TextView

    private var todasTransacoes: List<Transacao> = emptyList()
    private var transacoesFiltradasAtual: List<Transacao> = emptyList()
    private var periodoAtual = Periodo.HOJE
    private var mesSelecionado: Calendar = primeiroDoMes(Calendar.getInstance())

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
        navMes = findViewById(R.id.navMes)
        botaoMesAnterior = findViewById(R.id.botaoMesAnterior)
        botaoMesProximo = findViewById(R.id.botaoMesProximo)
        textoMes = findViewById(R.id.textoMes)
        campoPesquisa = findViewById(R.id.campoPesquisa)
        botaoAgentes = findViewById(R.id.botaoAgentes)
        botaoConversa = findViewById(R.id.botaoConversa)
        findViewById<TextView>(R.id.botaoContagem).setOnClickListener {
            Cache.todasParaConversa = todasTransacoes
            startActivity(Intent(this, ContagemActivity::class.java))
        }
        botaoConversa.setOnClickListener {
            Cache.todasParaConversa = todasTransacoes
            val intent = Intent(this, ConversaActivity::class.java)
            intent.putExtra(ConversaActivity.EXTRA_BUSCA, campoPesquisa.text.toString().trim())
            startActivity(intent)
        }
        graficoServicos = findViewById(R.id.graficoServicos)
        textoPctMpesa = findViewById(R.id.textoPctMpesa)
        textoPctEmola = findViewById(R.id.textoPctEmola)
        textoValorMpesa = findViewById(R.id.textoValorMpesa)
        textoValorEmola = findViewById(R.id.textoValorEmola)

        findViewById<TextView>(R.id.botaoAtualizar).setOnClickListener {
            verificarPermissaoEGerar()
        }
        botaoAgentes.setOnClickListener {
            Cache.transacoesParaAgentes = transacoesFiltradasAtual
            startActivity(Intent(this, AgentesActivity::class.java))
        }
        botaoHoje.setOnClickListener { mudarPeriodo(Periodo.HOJE) }
        botaoSemana.setOnClickListener { mudarPeriodo(Periodo.SEMANA) }
        botaoMes.setOnClickListener { mudarPeriodo(Periodo.MES) }
        botaoMesAnterior.setOnClickListener { mudarMes(-1) }
        botaoMesProximo.setOnClickListener { mudarMes(1) }

        // Atualiza a lista enquanto a pessoa digita
        campoPesquisa.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                atualizarTela()
            }
        })

        // Mostra logo os dados salvos; a atualização nova chega em seguida
        todasTransacoes = Cache.carregar(this)
        destacarPeriodo()
        atualizarTela()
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

    private fun mudarMes(delta: Int) {
        val novo = Calendar.getInstance().apply {
            timeInMillis = mesSelecionado.timeInMillis
            add(Calendar.MONTH, delta)
        }
        val hoje = primeiroDoMes(Calendar.getInstance())
        if (novo.before(mesMinimo) || novo.after(hoje)) return
        mesSelecionado = novo
        atualizarTela()
    }

    // Lê as SMS em segundo plano, salva no celular e atualiza a tela
    private fun gerarRelatorio(mostrarAviso: Boolean = true) {
        Thread {
            val lidas = LeitorSms.lerTodasTransacoes(this)
            Cache.salvar(this, lidas)
            runOnUiThread {
                todasTransacoes = lidas
                atualizarTela()
                if (mostrarAviso) {
                    if (lidas.isEmpty()) {
                        Toast.makeText(this, "Nenhuma transação do M-Pesa/E-Mola encontrada nas SMS", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "Relatório atualizado: ${lidas.size} transações", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        // Ao voltar para o app, atualiza sozinho se já tiver permissão
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            gerarRelatorio(mostrarAviso = false)
        }
    }

    private fun zerarHora(cal: Calendar): Calendar {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }

    private fun primeiroDoMes(cal: Calendar): Calendar {
        zerarHora(cal)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal
    }

    // Intervalo [início, fim) do período escolhido
    private fun intervalo(): Pair<Long, Long> {
        return when (periodoAtual) {
            Periodo.HOJE -> {
                val ini = zerarHora(Calendar.getInstance()).timeInMillis
                Pair(ini, ini + diaMs)
            }
            Periodo.SEMANA -> {
                val ini = zerarHora(Calendar.getInstance()).apply { add(Calendar.DAY_OF_YEAR, -6) }
                Pair(ini.timeInMillis, Long.MAX_VALUE)
            }
            Periodo.MES -> {
                val ini = mesSelecionado.timeInMillis
                val fim = Calendar.getInstance().apply {
                    timeInMillis = ini
                    add(Calendar.MONTH, 1)
                }
                Pair(ini, fim.timeInMillis)
            }
        }
    }

    private fun nomeDoMes(cal: Calendar): String {
        val texto = SimpleDateFormat("MMMM yyyy", Locale("pt", "PT")).format(cal.time)
        return texto.substring(0, 1).uppercase(Locale.ROOT) + texto.substring(1)
    }

    private fun mt(valor: Double): String = String.format(Locale.US, "%.2f MT", valor)

    // Ex.: percentual(300.0, 1000.0) -> "30%"
    private fun percentual(parte: Double, total: Double): String {
        if (total <= 0) return "0%"
        return String.format(Locale.US, "%.0f%%", parte * 100 / total)
    }

    // Agrupa transações por dia, mais recente primeiro
    private fun agruparPorDia(lista: List<Transacao>): List<ResumoDia> {
        val formatoChave = SimpleDateFormat("yyyyMMdd", Locale.US)
        val formatoDia = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val porDia = TreeMap<String, MutableList<Transacao>>(compareByDescending { it })

        for (t in lista) {
            porDia.getOrPut(formatoChave.format(Date(t.dataHora))) { mutableListOf() }.add(t)
        }

        return porDia.values.map { grupo ->
            val ordenadas = grupo.sortedByDescending { it.dataHora }
            val entrou = ordenadas.filter { it.tipo == "Recebido" }.sumOf { it.valor }
            val saiu = ordenadas.filter { it.tipo == "Enviado" }.sumOf { it.valor }
            ResumoDia(formatoDia.format(Date(ordenadas.first().dataHora)), entrou, saiu, ordenadas)
        }
    }

    private fun abrirDia(dia: ResumoDia, busca: String) {
        val intent = Intent(this, DetalheDiaActivity::class.java)
        intent.putExtra(
            DetalheDiaActivity.EXTRA_DIA_INICIO,
            zerarHora(Calendar.getInstance().apply { timeInMillis = dia.transacoes.first().dataHora }).timeInMillis
        )
        intent.putExtra(DetalheDiaActivity.EXTRA_DATA_TEXTO, dia.dataTexto)
        intent.putExtra(DetalheDiaActivity.EXTRA_BUSCA, busca)
        startActivity(intent)
    }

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
        botaoConversa.visibility =
            if (campoPesquisa.text.toString().trim().isEmpty()) View.GONE else View.VISIBLE
        navMes.visibility = if (periodoAtual == Periodo.MES) View.VISIBLE else View.GONE
        textoMes.text = nomeDoMes(mesSelecionado)

        if (todasTransacoes.isEmpty()) return

        val (inicio, fim) = intervalo()
        val busca = campoPesquisa.text.toString().trim().lowercase(Locale.getDefault())

        // Filtra pelo período e, se houver pesquisa, pelo nome ou número
        val filtradas = todasTransacoes
            .filter { t ->
                t.dataHora >= inicio && t.dataHora < fim &&
                    (busca.isEmpty() || t.contraparte.lowercase(Locale.getDefault()).contains(busca) || t.numero.contains(busca))
            }
            .sortedByDescending { it.dataHora }

        // Mostra sempre os dias; com pesquisa, só os dias em que a pessoa aparece
        val dias = agruparPorDia(filtradas)
        listaDias.adapter = ResumoAdapter(dias) { dia -> abrirDia(dia, busca) }

        // Totais do que está a aparecer na tela
        val entrouTotal = filtradas.filter { it.tipo == "Recebido" }.sumOf { it.valor }
        val saiuTotal = filtradas.filter { it.tipo == "Enviado" }.sumOf { it.valor }
        val liquido = entrouTotal - saiuTotal

        textoLiquido.text = mt(liquido)
        if (busca.isEmpty()) {
            val media = if (dias.isNotEmpty()) liquido / dias.size else 0.0
            textoMedia.text = "Média ${mt(media)}/dia"
        } else {
            textoMedia.text = "Pesquisa: ${campoPesquisa.text.toString().trim()}"
        }
        textoQuantidade.text = "${filtradas.size} transações"
        textoEntrou.text = mt(entrouTotal)
        textoSaiu.text = mt(saiuTotal)

        // Guarda as transações filtradas para a tela de Agentes (aberta pelo botão)
        transacoesFiltradasAtual = filtradas

        // Quanto cada serviço movimentou (entradas + saídas) e a porcentagem de cada um
        val valorMpesa = filtradas.filter { it.servico == "M-Pesa" }.sumOf { it.valor }
        val valorEmola = filtradas.filter { it.servico == "E-Mola" }.sumOf { it.valor }
        val totalServicos = valorMpesa + valorEmola

        val centro = if (totalServicos > 0) mt(totalServicos) else ""
        graficoServicos.definir(valorMpesa, valorEmola, centro)
        textoPctMpesa.text = percentual(valorMpesa, totalServicos)
        textoPctEmola.text = percentual(valorEmola, totalServicos)
        textoValorMpesa.text = mt(valorMpesa)
        textoValorEmola.text = mt(valorEmola)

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
