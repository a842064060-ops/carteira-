package com.carteira.smsreader

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class ResumoAdapter(
    private val dias: List<ResumoDia>,
    private val aoClicar: (ResumoDia) -> Unit
) : RecyclerView.Adapter<ResumoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val data: TextView = view.findViewById(R.id.data)
        val entrou: TextView = view.findViewById(R.id.entrou)
        val saiu: TextView = view.findViewById(R.id.saiu)
        val liquido: TextView = view.findViewById(R.id.liquido)
    }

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
        holder.itemView.setOnClickListener { aoClicar(dia) }
    }

    override fun getItemCount() = dias.size
}
