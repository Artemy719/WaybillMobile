package ru.bemz.waybill

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.bemz.waybill.data.Trip
import ru.bemz.waybill.data.TripStatus
import ru.bemz.waybill.data.TripView
import ru.bemz.waybill.ui.journal.JournalFilter

class JournalFilterTest {

    private fun view(id: Long, status: String, plate: String, driver: String) = TripView(
        Trip(id = id, number = "ПЛ-2026-00000$id", status = status, startDate = 0, endDate = 0, carId = 1,
            driverId = 1, route = "Маршрут $id", carriage = "", message = ""),
        plate, "ГАЗ", "ГАЗель", 13.5, 0.0, driver
    )

    private val items = listOf(
        view(1, TripStatus.CLOSED, "А412КМ32", "Ефимов Дмитрий Олегович"),
        view(2, TripStatus.ISSUED, "К907СА32", "Ефимов Дмитрий Олегович"),
        view(3, TripStatus.DRAFT, "В735ОР32", "Сидоренко Павел Андреевич")
    )

    @Test
    fun filterByStatus() {
        assertEquals(3, JournalFilter.apply(items, "", JournalFilter.ALL).size)
        assertEquals(listOf(3L), JournalFilter.apply(items, "", TripStatus.DRAFT).map { it.trip.id })
    }

    @Test
    fun searchIgnoresCase() {
        assertEquals(2, JournalFilter.apply(items, "ефимов", JournalFilter.ALL).size)
        assertEquals(listOf(2L), JournalFilter.apply(items, "к907", JournalFilter.ALL).map { it.trip.id })
        assertEquals(listOf(1L), JournalFilter.apply(items, "ефимов", TripStatus.CLOSED).map { it.trip.id })
        assertEquals(0, JournalFilter.apply(items, "нет такого", JournalFilter.ALL).size)
    }
}
