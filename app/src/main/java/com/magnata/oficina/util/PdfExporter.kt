package com.magnata.oficina.util

import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

data class PdfClient(
    val nome: String,
    val telefone: String?,
    val celular: String?,
    val email: String?,
    val endereco: String?,
    val numero: String?,
    val bairro: String?,
    val cidade: String?,
    val uf: String?
)

data class PdfVehicle(
    val marca: String,
    val modelo: String,
    val ano: Int?,
    val kmAtual: Int?,
    val placa: String
)

data class PdfItem(val descricao: String, val valor: Double)

data class PdfOrder(
    val dataEntrada: String,
    val horaEntrada: String,
    val dataSaida: String?,
    val horaSaida: String?,
    val tempoGarantiaDias: Int?,
    val proximaTrocaKm: Int?,
    val proximaTrocaData: String?,
    val valorTotal: Double,
    val itens: List<PdfItem>
)

object PdfExporter {
    private val locale = Locale("pt", "BR")
    private val dateName = SimpleDateFormat("yyyyMMdd", locale)

    fun export(context: Context, client: PdfClient, vehicle: PdfVehicle, order: PdfOrder): Pair<String, android.net.Uri?> {
        val margin = 51f // ~18mm
        val primary = Paint().apply { color = Color.parseColor("#0D47A1"); style = Paint.Style.FILL }
        val textWhite = Paint().apply { color = Color.WHITE; textSize = 14f; isAntiAlias = true }
        val title = Paint().apply { color = Color.BLACK; textSize = 16f; isFakeBoldText = true; isAntiAlias = true }
        val body = Paint().apply { color = Color.DKGRAY; textSize = 12f; isAntiAlias = true }
        val line = Paint().apply { color = Color.LTGRAY; strokeWidth = 0.75f }

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 72dpi
        fun newPage(): Pair<PdfDocument.Page, Canvas> {
            val p = document.startPage(pageInfo)
            val canvas = p.canvas
            // Cabeçalho
            canvas.drawRect(0f, 0f, pageInfo.pageWidth.toFloat(), 50f, primary)
            // Tenta desenhar logo se existir em drawable como magnata_logo
            val resId = context.resources.getIdentifier("magnata_logo", "drawable", context.packageName)
            var titleStartX = margin
            if (resId != 0) {
                val bmp = BitmapFactory.decodeResource(context.resources, resId)
                val targetH = 32f
                val aspect = bmp.width.toFloat() / bmp.height.toFloat()
                val targetW = targetH * aspect
                val left = margin
                val top = 9f
                val dest = RectF(left, top, left + targetW, top + targetH)
                canvas.drawBitmap(bmp, null, dest, null)
                titleStartX = dest.right + 12f
            }
            canvas.drawText("MAGNATA", titleStartX, 32f, textWhite)
            canvas.drawText("Ficha de Serviço", pageInfo.pageWidth - margin - 120f, 32f, textWhite)
            canvas.drawText("fone: 96046-0587", titleStartX, 46f, textWhite)
            return p to canvas
        }

        var (page, c) = newPage()
        var y = 70f
        // Entrada/Saída/Garantia
        c.drawLine(margin, y, pageInfo.pageWidth - margin, y, line); y += 16f
        c.drawText("Entrada: ${order.dataEntrada} ${order.horaEntrada}", margin, y, body)
        c.drawText("Saída: ${order.dataSaida ?: ""} ${order.horaSaida ?: ""}", pageInfo.pageWidth/2f, y, body); y += 16f
        c.drawText("Tempo de Garantia: ${order.tempoGarantiaDias ?: 0} dias", margin, y, body); y += 12f
        c.drawLine(margin, y, pageInfo.pageWidth - margin, y, line); y += 20f

        // Veículo
        c.drawText("Veículo", margin, y, title); y += 16f
        c.drawText("Marca: ${vehicle.marca}   Modelo: ${vehicle.modelo}   Ano: ${vehicle.ano ?: "-"}", margin, y, body); y += 16f
        c.drawText("Km: ${vehicle.kmAtual ?: 0}   Placa: ${vehicle.placa}", margin, y, body); y += 12f
        c.drawLine(margin, y, pageInfo.pageWidth - margin, y, line); y += 20f

        // Cliente
        c.drawText("Dados do Cliente", margin, y, title); y += 16f
        c.drawText("Nome: ${client.nome}    Fone: ${client.telefone ?: "-"}  Cel: ${client.celular ?: "-"}", margin, y, body); y += 16f
        c.drawText("E-mail: ${client.email ?: "-"}", margin, y, body); y += 16f
        c.drawText("Endereço: ${listOfNotNull(client.endereco, client.numero).joinToString(", ")} – ${client.bairro ?: "-"}", margin, y, body); y += 16f
        c.drawText("Cidade: ${client.cidade ?: "-"} / ${client.uf ?: "-"}", margin, y, body); y += 12f
        c.drawLine(margin, y, pageInfo.pageWidth - margin, y, line); y += 20f

        // Tabela de serviços
        c.drawText("Descrição dos serviços", margin, y, title)
        c.drawText("Valor (R$)", pageInfo.pageWidth - margin - 100f, y, title); y += 10f
        c.drawLine(margin, y, pageInfo.pageWidth - margin, y, line); y += 18f

        order.itens.forEachIndexed { index, item ->
            if (y > pageInfo.pageHeight - 120f) {
                document.finishPage(page)
                val pair = newPage()
                page = pair.first
                c = pair.second
                y = 70f
            }
            if (index % 2 == 0) {
                val bg = Paint().apply { color = Color.argb((0.05f * 255).toInt(), 0, 0, 0) }
                c.drawRect(margin, y - 12f, pageInfo.pageWidth - margin, y + 6f, bg)
            }
            c.drawText(item.descricao, margin, y, body)
            val valueStr = String.format(locale, "%.2f", item.valor)
            c.drawText(valueStr, pageInfo.pageWidth - margin - 80f, y, body)
            y += 16f
            if (index % 2 == 1) {
                c.drawLine(margin, y, pageInfo.pageWidth - margin, y, line)
                y += 6f
            }
        }

        c.drawLine(margin, y, pageInfo.pageWidth - margin, y, line); y += 18f
        c.drawText("Próxima troca:   Km ${order.proximaTrocaKm ?: 0}      Data ${order.proximaTrocaData ?: "-"}", margin, y, body); y += 18f

        c.drawLine(margin, y, pageInfo.pageWidth - margin, y, line); y += 18f
        c.drawText("Valor total: R$ ${String.format(locale, "%.2f", order.valorTotal)}", margin, y, title); y += 40f
        c.drawText("Assinatura: _______________________________", margin, y, body); y += 40f

        // Rodapé
        val now = Date()
        val foot = "Gerado por Magnata – Ficha de Serviço em ${BrFormatters.date(now)} ${BrFormatters.time(now)}"
        c.drawText(foot, margin, pageInfo.pageHeight - 20f, body)

        document.finishPage(page)

        val folder = "Magnata"
        val fileName = "Magnata_${vehicle.placa}_${dateName.format(Date())}.pdf"
        val uri = saveToMediaStore(context, folder, fileName, document)
        document.close()
        return fileName to uri
    }

    private fun saveToMediaStore(context: Context, folder: String, fileName: String, doc: PdfDocument): android.net.Uri? {
        val mime = "application/pdf"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mime)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/$folder")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val uri = resolver.insert(collection, values)
            uri?.let {
                resolver.openOutputStream(it)?.use { os -> doc.writeTo(os) }
                values.clear(); values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(it, values, null, null)
            }
            uri
        } else {
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), folder)
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { os -> doc.writeTo(os) }
            try {
                androidx.core.content.FileProvider.getUriForFile(context, "com.magnata.oficina.fileprovider", file)
            } catch (e: IllegalArgumentException) {
                android.net.Uri.fromFile(file)
            }
        }
    }
}

