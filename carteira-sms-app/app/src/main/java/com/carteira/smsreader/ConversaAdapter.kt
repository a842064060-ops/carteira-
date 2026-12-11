package com.carteira.smsreader

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Lista de mensagens do chat: recebido fica à esquerda, enviado fica à direita
class ConversaAdapter(private val itens: List<Transacao>) :
    RecyclerView.Adapter<ConversaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val bolhaEsquerda: LinearLayout = view.findViewById(R.id.bolhaEsquerda)
        val bolhaDireita: LinearLayout = view.findViewById(R.id.bolhaDireita)
        val valorEsquerda: TextView = view.findViewById(R.id.valorEsquerda)
        val horaEsquerda: TextView = view.findViewById(R.id.horaEsquerda)
        val valorDireita: TextView = view.findViewById(R.id.valorDireita)
        val horaDireita: TextView = view.findViewById(R.id.horaDireita)
    }

    private val formatoData = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mensagem, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val t = itens[position]
        val texto = String.format(Locale.US, "%.2f MT", t.valor)
        val hora = formatoData.format(Date(t.dataHora))
        val recebido = t.tipo == "Recebido"

        holder.bolhaEsquerda.visibility = if (recebido) View.VISIBLE else View.GONE
        holder.bolhaDireita.visibility = if (recebido) View.GONE else View.VISIBLE

        if (recebido) {
            holder.valorEsquerda.text = texto
            holder.horaEsquerda.text = hora
        } else {
            holder.valorDireita.text = texto
            holder.horaDireita.text = hora
        }
    }

    override fun getItemCount() = itens.size
}
