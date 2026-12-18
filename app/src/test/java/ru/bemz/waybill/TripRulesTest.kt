package ru.bemz.waybill

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.bemz.waybill.data.Car
import ru.bemz.waybill.data.Driver
import ru.bemz.waybill.data.Trip
import ru.bemz.waybill.data.TripStatus
import ru.bemz.waybill.util.TripRules
import java.util.Calendar

/** Проверка правил выдачи и закрытия путевого листа. */
class TripRulesTest {

    private fun at(day: Int, hour: Int = 0): Long =
        Calendar.getInstance().apply { set(2026, 11, day, hour, 0, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis

    private val car = Car(1, "Легковой", "LADA", "Largus", "В735ОР32", 61210.0, 8.3)
    private val driver = Driver(1, "Морозов Игорь Васильевич", "32 15 336214", at(1), "234-567-890 12", "+7 920 234-56-78")
    private val draft = Trip(
        id = 6, number = "ПЛ-2026-000006", startDate = at(19), endDate = at(19), carId = 1, driverId = 1,
        route = "Завод — почтамт — завод", carriage = "Для собственных нужд", message = "Городское",
        departure = at(19, 9), odoOut = 61210.0, fuelOut = 30.0, medAdmitted = true, medWorker = "Лукина Е.В."
    )
    private val issued = draft.copy(status = TripStatus.ISSUED)

    @Test
    fun issue_correctDraft_passes() = assertNull(TripRules.issueError(draft, car, driver, false))

    @Test
    fun issue_errors() {
        assertEquals("Выдать можно только черновик.", TripRules.issueError(issued, car, driver, false))
        assertEquals("Автомобиль не активен.", TripRules.issueError(draft, car.copy(active = false), driver, false))
        assertEquals("Автомобиль или водитель уже указан в выданном путевом листе.",
            TripRules.issueError(draft, car, driver, true))
        assertEquals("Укажите время выезда с парковки.", TripRules.issueError(draft.copy(departure = null), car, driver, false))
        assertEquals("Время выезда должно быть в пределах срока действия листа.",
            TripRules.issueError(draft.copy(departure = at(20, 8)), car, driver, false))
        assertEquals("Одометр при выезде меньше текущего пробега автомобиля (61210 км).",
            TripRules.issueError(draft.copy(odoOut = 61000.0), car, driver, false))
        assertEquals("Водитель не допущен по предрейсовому медосмотру.",
            TripRules.issueError(draft.copy(medAdmitted = false), car, driver, false))
        assertEquals("Укажите медработника, проводившего осмотр.",
            TripRules.issueError(draft.copy(medWorker = " "), car, driver, false))
    }

    @Test
    fun close_rules() {
        assertNull(TripRules.closeError(issued, at(19, 17), 61330.0, 0.0, 20.0))
        assertEquals("Закрыть можно только выданный путевой лист.", TripRules.closeError(draft, at(19, 17), 61330.0, 0.0, 20.0))
        assertEquals("Возвращение не может быть раньше выезда.", TripRules.closeError(issued, at(19, 8), 61330.0, 0.0, 20.0))
        assertEquals("Одометр при возвращении меньше, чем при выезде.", TripRules.closeError(issued, at(19, 17), 61200.0, 0.0, 20.0))
        assertEquals("Остаток топлива больше, чем было с учётом заправки.",
            TripRules.closeError(issued, at(19, 17), 61330.0, 0.0, 35.0))
        assertEquals("Укажите время возвращения на парковку.", TripRules.closeError(issued, null, 61330.0, 0.0, 20.0))
    }

    @Test
    fun draft_rules() {
        assertNull(TripRules.draftError("Маршрут", 1, 1, at(19), at(19), 0.0, 0.0))
        assertEquals("Заполните поле «Маршрут / задание».", TripRules.draftError(" ", 1, 1, at(19), at(19), null, null))
        assertEquals("Конец срока действия раньше начала.", TripRules.draftError("Маршрут", 1, 1, at(19), at(18), null, null))
        assertEquals("Выберите автомобиль.", TripRules.draftError("Маршрут", 0, 1, at(19), at(19), null, null))
    }
}
