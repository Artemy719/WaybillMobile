package ru.bemz.waybill

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.bemz.waybill.util.TripCalc

class TripCalcTest {

    @Test
    fun totals_matchDesktopFormulas() {
        val t = TripCalc.totals(84300.0, 84385.0, 40.0, 0.0, 28.4, 13.5)
        assertEquals(85.0, t.distance, 0.001)
        assertEquals(11.6, t.fuelUsed, 0.001)
        assertEquals(11.475, t.fuelNorm, 0.001)
        assertEquals(0.125, t.deviation, 0.001)
    }

    @Test
    fun negativeValues_areClampedToZero() {
        assertEquals(0.0, TripCalc.distance(100.0, 90.0), 0.0)
        assertEquals(0.0, TripCalc.fuelUsed(10.0, 0.0, 15.0), 0.0)
    }
}
