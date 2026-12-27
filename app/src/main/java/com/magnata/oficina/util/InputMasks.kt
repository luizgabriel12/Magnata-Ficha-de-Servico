package com.magnata.oficina.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

object InputMasks {
    private val locale = Locale("pt", "BR")

    fun formatPhoneInput(input: String): String {
        val digits = input.filter { it.isDigit() }.take(11)
        if (digits.isEmpty()) return ""
        return BrFormatters.phoneMask(digits)
    }

    fun isValidPhone(input: String): Boolean {
        val d = input.filter { it.isDigit() }
        return d.length == 10 || d.length == 11
    }

    fun formatCurrencyInput(input: String): String {
        val digits = input.filter { it.isDigit() }
        if (digits.isEmpty()) return "R$ 0,00"
        val cents = BigDecimal(digits)
        val value = cents.divide(BigDecimal(100))
        val fmt = NumberFormat.getCurrencyInstance(locale)
        return fmt.format(value)
    }

    fun parseCurrencyToDouble(display: String): Double {
        val clean = display.replace("R$", "").replace(".", "").replace(",", ".").trim()
        return clean.toDoubleOrNull() ?: 0.0
    }

    fun formatDateInput(input: String): String {
        val d = input.filter { it.isDigit() }.take(8)
        val sb = StringBuilder()
        for (i in d.indices) {
            sb.append(d[i])
            if (i == 1 || i == 3) sb.append('/')
        }
        return sb.toString()
    }

    fun formatTimeInput(input: String): String {
        val d = input.filter { it.isDigit() }.take(4)
        val sb = StringBuilder()
        for (i in d.indices) {
            sb.append(d[i])
            if (i == 1) sb.append(':')
        }
        return sb.toString()
    }
}

