package com.magnata.oficina.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.text.Html

object ShareUtil {
    fun sharePdf(context: Context, uri: Uri, subject: String? = null, text: String? = null) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            subject?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
            text?.let { putExtra(Intent.EXTRA_TEXT, it) }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartilhar PDF"))
    }

    fun sharePdfEmail(context: Context, uri: Uri, subject: String, htmlBody: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            val spanned = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Html.fromHtml(htmlBody, Html.FROM_HTML_MODE_LEGACY)
            } else {
                @Suppress("DEPRECATION")
                Html.fromHtml(htmlBody)
            }
            putExtra(Intent.EXTRA_TEXT, spanned)
            putExtra(Intent.EXTRA_HTML_TEXT, htmlBody)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Enviar e-mail"))
    }
}

