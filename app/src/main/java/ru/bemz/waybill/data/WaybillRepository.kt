package ru.bemz.waybill.data

import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ru.bemz.waybill.util.Format
import ru.bemz.waybill.util.PasswordHasher
import ru.bemz.waybill.util.TripRules
import java.util.Calendar

/** Результат операции с путевым листом. */
data class OpResult(val ok: Boolean, val message: String, val id: Long = 0)

/** Сведения черновика, введённые на экране. */
data class DraftInput(
    val carId: Long,
    val driverId: Long,
    val route: String,
    val carriage: String,
    val message: String,
    val startDate: Long,
    val endDate: Long,
    val departure: Long?,
    val odoOut: Double?,
    val fuelOut: Double?,
    val medAdmitted: Boolean,
    val medWorker: String
)

/** Единая точка доступа экранов к данным. Все правила проверки — в TripRules. */
class WaybillRepository(private val db: AppDatabase) {

    private val dao = db.dao()
    private val seedMutex = Mutex()

    @Volatile
    private var seeded = false

    suspend fun ensureData() {
        if (seeded) return
        seedMutex.withLock {
            if (!seeded) {
                db.withTransaction { SeedData.fillIfEmpty(dao) }
                seeded = true
            }
        }
    }

    /** Возвращает пользователя при верных логине и пароле, иначе null. */
    suspend fun login(login: String, password: String): User? {
        ensureData()
        val user = dao.findUserByLogin(login.trim()) ?: return null
        val ok = withContext(Dispatchers.Default) { PasswordHasher.verify(password, user.salt, user.hash) }
        return if (ok && user.active) user else null
    }

    suspend fun findUser(login: String): User? = dao.findUserByLogin(login.trim())

    fun observeJournal(): Flow<List<TripView>> = dao.observeJournal()

    fun observeTripView(id: Long): Flow<TripView?> = dao.observeTripView(id)

    suspend fun getTrip(id: Long): Trip? = dao.getTrip(id)

    suspend fun activeCars(): List<Car> = dao.activeCars()

    suspend fun activeDrivers(): List<Driver> = dao.activeDrivers()

    fun observeCars(): Flow<List<Car>> = dao.observeCars()

    fun observeDrivers(): Flow<List<Driver>> = dao.observeDrivers()

    /** Создание нового или изменение существующего черновика. */
    suspend fun saveDraft(id: Long, input: DraftInput): OpResult {
        TripRules.draftError(
            input.route, input.carId, input.driverId, input.startDate, input.endDate, input.odoOut, input.fuelOut
        )?.let { return OpResult(false, it) }

        return db.withTransaction {
            if (id == 0L) {
                val newId = (dao.maxTripId() ?: 0L) + 1
                val year = Calendar.getInstance().get(Calendar.YEAR)
                val trip = fill(Trip(id = newId, number = Format.tripNumber(year, newId), startDate = 0, endDate = 0,
                    carId = 0, driverId = 0, route = "", carriage = "", message = ""), input)
                dao.insertTrip(trip)
                OpResult(true, "Черновик ${trip.number} сохранён", newId)
            } else {
                val current = dao.getTrip(id) ?: return@withTransaction OpResult(false, "Запись не найдена.")
                if (current.status != TripStatus.DRAFT) {
                    return@withTransaction OpResult(false, "Изменять можно только черновик.")
                }
                dao.updateTrip(fill(current, input))
                OpResult(true, "Черновик ${current.number} сохранён", id)
            }
        }
    }

    private fun fill(trip: Trip, input: DraftInput): Trip = trip.copy(
        carId = input.carId,
        driverId = input.driverId,
        route = input.route.trim(),
        carriage = input.carriage,
        message = input.message,
        startDate = input.startDate,
        endDate = input.endDate,
        departure = input.departure,
        odoOut = input.odoOut ?: 0.0,
        fuelOut = input.fuelOut ?: 0.0,
        medAdmitted = input.medAdmitted,
        medWorker = input.medWorker.trim()
    )

    /** Выдача путевого листа: проверка и перевод в состояние «Выдан». */
    suspend fun issue(id: Long, userName: String): OpResult = db.withTransaction {
        val trip = dao.getTrip(id) ?: return@withTransaction OpResult(false, "Запись не найдена.")
        val car = dao.getCar(trip.carId) ?: return@withTransaction OpResult(false, "Автомобиль не найден.")
        val driver = dao.getDriver(trip.driverId) ?: return@withTransaction OpResult(false, "Водитель не найден.")
        val busy = dao.countTripsWithStatus(TripStatus.ISSUED, trip.carId, trip.driverId, trip.id) > 0
        TripRules.issueError(trip, car, driver, busy)?.let { return@withTransaction OpResult(false, it) }
        dao.updateTrip(trip.copy(status = TripStatus.ISSUED, normSnapshot = car.norm, issuedBy = userName))
        OpResult(true, "Путевой лист ${trip.number} выдан", id)
    }

    /** Закрытие рейса: проверка данных возвращения, перевод в «Закрыт», обновление одометра автомобиля. */
    suspend fun close(
        id: Long, returnTime: Long?, odoIn: Double?, fuelAdded: Double?, fuelIn: Double?, userName: String
    ): OpResult = db.withTransaction {
        val trip = dao.getTrip(id) ?: return@withTransaction OpResult(false, "Запись не найдена.")
        TripRules.closeError(trip, returnTime, odoIn, fuelAdded, fuelIn)?.let { return@withTransaction OpResult(false, it) }
        val km = odoIn ?: 0.0
        dao.updateTrip(
            trip.copy(
                status = TripStatus.CLOSED, returnTime = returnTime, odoIn = km,
                fuelAdded = fuelAdded ?: 0.0, fuelIn = fuelIn ?: 0.0, closedBy = userName
            )
        )
        dao.getCar(trip.carId)?.let { dao.updateCar(it.copy(odometer = km)) }
        OpResult(true, "Рейс ${trip.number} закрыт", id)
    }
}
