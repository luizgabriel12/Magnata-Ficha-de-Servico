package com.magnata.oficina.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BrFormatters {
    private val locale = Locale("pt", "BR")

    fun currency(value: Double): String {
        val fmt = NumberFormat.getCurrencyInstance(locale)
        return fmt.format(value)
    }

    fun date(now: Date = Date()): String = SimpleDateFormat("dd/MM/yyyy", locale).format(now)
    fun time(now: Date = Date()): String = SimpleDateFormat("HH:mm", locale).format(now)

    fun phoneMask(digits: String): String {
        val clean = digits.filter { it.isDigit() }
        if (clean.length < 10) return digits
        return if (clean.length == 10) {
            "(${clean.substring(0,2)}) ${clean.substring(2,6)}-${clean.substring(6,10)}"
        } else {
            "(${clean.substring(0,2)}) ${clean.substring(2,7)}-${clean.substring(7,11)}"
        }
    }

    private val plateRegex = Regex("^[A-Z]{3}[0-9][A-Z][0-9]{2}$")
    fun isValidMercosulPlate(plate: String): Boolean = plateRegex.matches(plate.uppercase(Locale.ROOT))

    fun isValidDate(date: String): Boolean = try {
        val sdf = SimpleDateFormat("dd/MM/yyyy", locale)
        sdf.isLenient = false
        sdf.parse(date)
        true
    } catch (_: Exception) { false }

    fun isValidTime(time: String): Boolean = try {
        val sdf = SimpleDateFormat("HH:mm", locale)
        sdf.isLenient = false
        sdf.parse(time)
        true
    } catch (_: Exception) { false }
}

