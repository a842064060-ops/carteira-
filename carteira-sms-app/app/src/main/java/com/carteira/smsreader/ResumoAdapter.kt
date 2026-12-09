package com.carteira.smsreader

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResumoAdapter(private val dias: List<ResumoDia>) :
    RecyclerView.Adapter<ResumoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val data: TextView = view.findViewById(R.id.data)
        val entrou: TextView = view.findViewById(R.id.entrou)
        val saiu: TextView = view.findViewById(R.id.saiu)
        val liquido: TextView = view.findViewById(R.id.liquido)
        val listaTransacoes: LinearLayout = view.findViewById(R.id.listaTransacoes)
    }

    private val formatoHora = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dia, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dia = dias[position]
        holder.data.text = dia.dataTexto
        holder.entrou.text = String.format(Locale.US, "Entrou: %.2f MT", dia.totalEntrou)
        holder.saiu.text = String.format(Locale.US, "Saiu: %.2f MT", dia.totalSaiu)
        holder.liquido.text = String.format(Locale.US, "Líquido: %.2f MT", dia.liquido)

        // Lista cada transação do dia (nome, hora, serviço e valor)
        val inflater = LayoutInflater.from(holder.itemView.context)
        holder.listaTransacoes.removeAllViews()

        for (t in dia.transacoes) {
            val linha = inflater.inflate(R.layout.item_transacao, holder.listaTransacoes, false)
            linha.findViewById<TextView>(R.id.nome).text = t.contraparte
            linha.findViewById<TextView>(R.id.detalhe).text =
                "${formatoHora.format(Date(t.dataHora))} · ${t.servico}"

            val valorView = linha.findViewById<TextView>(R.id.valor)
            val recebido = t.tipo == "Recebido"
            valorView.text = String.format(
                Locale.US, "%s %.2f MT", if (recebido) "+" else "-", t.valor
            )
            valorView.setTextColor(Color.parseColor(if (recebido) "#2ECC71" else "#E74C3C"))

            holder.listaTransacoes.addView(linha)
        }
    }

    override fun getItemCount() = dias.size
}
