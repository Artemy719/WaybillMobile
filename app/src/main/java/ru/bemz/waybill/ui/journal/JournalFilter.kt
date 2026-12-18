package ru.bemz.waybill.ui.journal

import ru.bemz.waybill.data.TripView

/** Отбор записей журнала: поиск по тексту и по состоянию. */
object JournalFilter {
    const val ALL = ""

    fun apply(items: List<TripView>, query: String, status: String): List<TripView> {
        val q = query.trim().lowercase()
        return items.filter { v ->
            (status == ALL || v.trip.status == status) &&
                (q.isEmpty() || listOf(v.trip.number, v.plate, v.make, v.model, v.driverName,
                    v.trip.route).any { it.lowercase().contains(q) })
        }
    }
}
