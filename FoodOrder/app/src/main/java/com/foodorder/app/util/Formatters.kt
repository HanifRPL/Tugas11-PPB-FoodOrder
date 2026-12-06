package com.foodorder.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ID_LOCALE: Locale = Locale.forLanguageTag("id-ID")

fun Int.toRupiah(): String = "Rp " + String.format(ID_LOCALE, "%,d", this)

fun Long.toDateTimeString(): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(this))

fun Double.toRatingString(): String = String.format(Locale.US, "%.1f", this)

fun Long.toOrderCode(): String = "FO-" + this.toString().padStart(5, '0')
