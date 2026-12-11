package com.carteira.smsreader

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

// Gráfico de rosca que mostra a parte do M-Pesa e do E-Mola no total movimentado.
// Desenhado com Canvas, sem bibliotecas externas.
class GraficoServicosView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var fracaoMpesa = 0f   // entre 0 e 1
    private var fracaoEmola = 0f   // entre 0 e 1
    private var textoCentro = ""

    private val corMpesa = Color.parseColor("#E53935")
    private val corEmola = Color.parseColor("#FF8F00")
    private val corVazia = Color.parseColor("#1C3D6E")

    private val paintArco = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }

    private val paintTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }

    // Recebe os valores já somados de cada serviço e o texto que aparece no centro
    fun definir(valorMpesa: Double, valorEmola: Double, centro: String) {
        val total = valorMpesa + valorEmola
        fracaoMpesa = if (total > 0) (valorMpesa / total).toFloat() else 0f
        fracaoEmola = if (total > 0) (valorEmola / total).toFloat() else 0f
        textoCentro = centro
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val largura = width.toFloat()
        val altura = height.toFloat()
        val lado = Math.min(largura, altura)
        if (lado <= 0f) return

        val espessura = lado * 0.16f
        paintArco.strokeWidth = espessura
        val margem = espessura / 2f
        val area = RectF(margem, margem, largura - margem, altura - margem)

        // Anel de fundo (aparece quando não há movimentos)
        paintArco.color = corVazia
        canvas.drawArc(area, -90f, 360f, false, paintArco)

        if (fracaoMpesa + fracaoEmola > 0f) {
            val anguloMpesa = 360f * fracaoMpesa
            val anguloEmola = 360f * fracaoEmola

            paintArco.color = corMpesa
            canvas.drawArc(area, -90f, anguloMpesa, false, paintArco)

            paintArco.color = corEmola
            canvas.drawArc(area, -90f + anguloMpesa, anguloEmola, false, paintArco)
        }

        if (textoCentro.isNotEmpty()) {
            // Diminui a letra até o texto caber dentro do círculo interno
            val larguraMax = lado * 0.6f
            paintTexto.textSize = lado * 0.13f
            while (paintTexto.measureText(textoCentro) > larguraMax && paintTexto.textSize > 8f) {
                paintTexto.textSize -= 1f
            }
            val y = altura / 2f - (paintTexto.descent() + paintTexto.ascent()) / 2f
            canvas.drawText(textoCentro, largura / 2f, y, paintTexto)
        }
    }
}
