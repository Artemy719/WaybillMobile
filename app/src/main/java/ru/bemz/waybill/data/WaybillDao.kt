package ru.bemz.waybill.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

private const val TRIP_VIEW =
    "SELECT t.*, c.plate AS plate, c.make AS make, c.model AS model, c.norm AS carNorm, " +
        "c.odometer AS carOdometer, d.fullName AS driverName " +
        "FROM trips t JOIN cars c ON c.id = t.carId JOIN drivers d ON d.id = t.driverId"

/** Запросы к хранилищу путевых листов. */
@Dao
interface WaybillDao {

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("SELECT * FROM users WHERE login = :login COLLATE NOCASE LIMIT 1")
    suspend fun findUserByLogin(login: String): User?

    @Query("$TRIP_VIEW ORDER BY t.id DESC")
    fun observeJournal(): Flow<List<TripView>>

    @Query("$TRIP_VIEW WHERE t.id = :id")
    fun observeTripView(id: Long): Flow<TripView?>

    @Query("SELECT * FROM trips WHERE id = :id")
    suspend fun getTrip(id: Long): Trip?

    @Query("SELECT MAX(id) FROM trips")
    suspend fun maxTripId(): Long?

    @Query(
        "SELECT COUNT(*) FROM trips WHERE status = :status AND id != :exceptId " +
            "AND (carId = :carId OR driverId = :driverId)"
    )
    suspend fun countTripsWithStatus(status: String, carId: Long, driverId: Long, exceptId: Long): Int

    @Query("SELECT * FROM cars WHERE id = :id")
    suspend fun getCar(id: Long): Car?

    @Query("SELECT * FROM drivers WHERE id = :id")
    suspend fun getDriver(id: Long): Driver?

    @Query("SELECT * FROM cars WHERE active = 1 ORDER BY plate")
    suspend fun activeCars(): List<Car>

    @Query("SELECT * FROM drivers WHERE active = 1 ORDER BY fullName")
    suspend fun activeDrivers(): List<Driver>

    @Query("SELECT * FROM cars ORDER BY active DESC, plate")
    fun observeCars(): Flow<List<Car>>

    @Query("SELECT * FROM drivers ORDER BY active DESC, fullName")
    fun observeDrivers(): Flow<List<Driver>>

    @Insert
    suspend fun insertUsers(users: List<User>)

    @Insert
    suspend fun insertCars(cars: List<Car>)

    @Insert
    suspend fun insertDrivers(drivers: List<Driver>)

    @Insert
    suspend fun insertTrips(trips: List<Trip>)

    @Insert
    suspend fun insertTrip(trip: Trip): Long

    @Update
    suspend fun updateTrip(trip: Trip)

    @Update
    suspend fun updateCar(car: Car)
}
