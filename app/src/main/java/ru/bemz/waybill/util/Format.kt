package ru.bemz.waybill.util

import java.text.SimpleDateFormat
import java.util.Locale

/** Форматирование дат, чисел и номеров путевых листов. */
object Format {
    private val ru = Locale("ru", "RU")

    fun date(ms: Long): String = SimpleDateFormat("dd.MM.yyyy", ru).format(ms)

    fun dateTime(ms: Long?): String = if (ms == null) "не указано" else SimpleDateFormat("dd.MM.yyyy HH:mm", ru).format(ms)

    fun period(start: Long, end: Long): String = if (date(start) == date(end)) date(start) else "${date(start)} – ${date(end)}"

    /** Число без лишних нулей: 85 вместо 85,00 и 28,4 вместо 28,40. */
    fun num(value: Double): String {
        val rounded = Math.round(value * 100) / 100.0
        return if (rounded == Math.floor(rounded)) rounded.toLong().toString()
        else String.format(ru, "%.2f", rounded).trimEnd('0').trimEnd(',')
    }

    /** Номер путевого листа: ПЛ-2026-000001. */
    fun tripNumber(year: Int, id: Long): String = "ПЛ-$year-" + id.toString().padStart(6, '0')

    /** «Орлова Марина Викторовна» → «Орлова М.В.» */
    fun shortName(fullName: String): String {
        val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return ""
        return parts[0] + if (parts.size > 1) " " + parts.drop(1).joinToString("") { it.first().uppercase() + "." } else ""
    }
}
