package ru.bemz.waybill.util

import ru.bemz.waybill.data.Car
import ru.bemz.waybill.data.Driver
import ru.bemz.waybill.data.Trip
import ru.bemz.waybill.data.TripStatus

/**
 * Правила жизненного цикла путевого листа.
 * Перенесены из методов DB.Save, DB.Issue и DB.Close десктопного приложения.
 */
object TripRules {

    fun draftError(
        route: String, carId: Long, driverId: Long, start: Long, end: Long, odoOut: Double?, fuelOut: Double?
    ): String? = when {
        carId == 0L -> "Выберите автомобиль."
        driverId == 0L -> "Выберите водителя."
        route.isBlank() -> "Заполните поле «Маршрут / задание»."
        end < start -> "Конец срока действия раньше начала."
        (odoOut ?: 0.0) < 0 || (fuelOut ?: 0.0) < 0 -> "Числовые значения не могут быть отрицательными."
        else -> null
    }

    fun issueError(trip: Trip, car: Car, driver: Driver, carOrDriverBusy: Boolean): String? {
        val departure = trip.departure
        return when {
            trip.status != TripStatus.DRAFT -> "Выдать можно только черновик."
            !car.active -> "Автомобиль не активен."
            !driver.active -> "Водитель не активен."
            carOrDriverBusy -> "Автомобиль или водитель уже указан в выданном путевом листе."
            departure == null -> "Укажите время выезда с парковки."
            departure < Day.start(trip.startDate) || departure > Day.end(trip.endDate) ->
                "Время выезда должно быть в пределах срока действия листа."
            trip.odoOut < car.odometer -> "Одометр при выезде меньше текущего пробега автомобиля (${Format.num(car.odometer)} км)."
            !trip.medAdmitted -> "Водитель не допущен по предрейсовому медосмотру."
            trip.medWorker.isBlank() -> "Укажите медработника, проводившего осмотр."
            else -> null
        }
    }

    fun closeError(trip: Trip, returnTime: Long?, odoIn: Double?, fuelAdded: Double?, fuelIn: Double?): String? {
        if (trip.status != TripStatus.ISSUED) return "Закрыть можно только выданный путевой лист."
        if (returnTime == null) return "Укажите время возвращения на парковку."
        if (odoIn == null || fuelAdded == null || fuelIn == null) return "Заполните показания одометра и топлива."
        if (odoIn < 0 || fuelAdded < 0 || fuelIn < 0) return "Числовые значения не могут быть отрицательными."
        val departure = trip.departure
        if (departure != null && returnTime < departure) return "Возвращение не может быть раньше выезда."
        if (odoIn < trip.odoOut) return "Одометр при возвращении меньше, чем при выезде."
        if (trip.fuelOut + fuelAdded < fuelIn) return "Остаток топлива больше, чем было с учётом заправки."
        return null
    }
}

/** Границы суток для проверки времени выезда. */
object Day {
    private const val DAY = 24L * 60 * 60 * 1000

    fun start(ms: Long): Long = java.util.Calendar.getInstance().apply {
        timeInMillis = ms
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun end(ms: Long): Long = start(ms) + DAY - 1
}
