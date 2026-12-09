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
import java.util.Date
import java.util.Locale
import java.util.TreeMap

class MainActivity : AppCompatActivity() {

    private lateinit var listaDias: RecyclerView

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

        val botao = findViewById<Button>(R.id.botaoAtualizar)
        botao.setOnClickListener {
            verificarPermissaoEGerar()
        }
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

    private fun gerarRelatorio() {
        val transacoes = LeitorSms.lerTodasTransacoes(this)

        if (transacoes.isEmpty()) {
            Toast.makeText(this, "Nenhuma transação do M-Pesa/E-Mola encontrada nas SMS", Toast.LENGTH_LONG).show()
            return
        }

        val formatoDia = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        // Agrupa por dia (mais recente primeiro)
        val porDia = TreeMap<String, MutableList<Transacao>>(compareByDescending { it })

        for (t in transacoes) {
            val chave = formatoDia.format(Date(t.dataHora))
            porDia.getOrPut(chave) { mutableListOf() }.add(t)
        }

        val resumos = porDia.map { (dataTexto, lista) ->
            val entrou = lista.filter { it.tipo == "Recebido" }.sumOf { it.valor }
            val saiu = lista.filter { it.tipo == "Enviado" }.sumOf { it.valor }
            ResumoDia(dataTexto, entrou, saiu)
        }

        listaDias.adapter = ResumoAdapter(resumos)

        Toast.makeText(this, "Relatório atualizado: ${transacoes.size} transações encontradas", Toast.LENGTH_SHORT).show()
    }
}
