package ru.bemz.waybill.util

import kotlin.math.max

/** Итоги рейса — те же формулы, что в отчёте десктопного приложения. */
data class TripTotals(val distance: Double, val fuelUsed: Double, val fuelNorm: Double) {
    val deviation: Double get() = fuelUsed - fuelNorm
}

object TripCalc {
    fun distance(odoOut: Double, odoIn: Double): Double = max(0.0, odoIn - odoOut)

    fun fuelUsed(fuelOut: Double, fuelAdded: Double, fuelIn: Double): Double = max(0.0, fuelOut + fuelAdded - fuelIn)

    fun fuelNorm(distance: Double, normPer100: Double): Double = distance * normPer100 / 100.0

    fun totals(odoOut: Double, odoIn: Double, fuelOut: Double, fuelAdded: Double, fuelIn: Double, norm: Double): TripTotals {
        val km = distance(odoOut, odoIn)
        return TripTotals(km, fuelUsed(fuelOut, fuelAdded, fuelIn), fuelNorm(km, norm))
    }
}
