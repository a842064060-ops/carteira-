package com.carteira.smsreader

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransacaoAdapter(private val itens: List<Transacao>) :
    RecyclerView.Adapter<TransacaoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nome: TextView = view.findViewById(R.id.nome)
        val detalhe: TextView = view.findViewById(R.id.detalhe)
        val valor: TextView = view.findViewById(R.id.valor)
    }

    private val formatoHora = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transacao, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val t = itens[position]
        val recebido = t.tipo == "Recebido"
        holder.nome.text = t.contraparte
        val sufixoTaxa = if (t.taxa > 0) " · taxa %.2f MT".format(Locale.US, t.taxa) else ""
        holder.detalhe.text = "${formatoHora.format(Date(t.dataHora))} · ${t.servico}$sufixoTaxa"
        holder.valor.text = String.format(Locale.US, "%s %.2f MT", if (recebido) "+" else "-", t.valor)
        holder.valor.setTextColor(Color.parseColor(if (recebido) "#2ECC71" else "#E74C3C"))
    }

    override fun getItemCount() = itens.size
}
