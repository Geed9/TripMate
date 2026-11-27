package com.example.tripmate.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

fun daysFromNow(days: Long): Long =
    LocalDate.now().plusDays(days).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun todayMillis(): Long = daysFromNow(0)

private val dateFormat = DateTimeFormatter.ofPattern("d MMM yyyy")

fun Long.formatDate(): String = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).format(dateFormat)

fun Double.money(): String = "\$" + "%,.0f".format(this)
