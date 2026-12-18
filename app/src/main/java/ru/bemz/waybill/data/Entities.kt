package ru.bemz.waybill.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Роли пользователей — такие же, как в десктопном приложении. */
object Roles {
    const val OBSERVER = "Наблюдатель"
    const val DISPATCHER = "Диспетчер"
    const val ADMIN = "Администратор"

    /** В мобильном приложении работают диспетчер и администратор. */
    fun canUseMobile(role: String): Boolean = role == DISPATCHER || role == ADMIN
}

/** Состояния путевого листа. */
object TripStatus {
    const val DRAFT = "Черновик"
    const val ISSUED = "Выдан"
    const val CLOSED = "Закрыт"
}

/** Значения выпадающих списков путевого листа (как в десктопном приложении). */
object Dictionaries {
    val carriage = listOf("Для собственных нужд", "Коммерческая перевозка", "Передвижение и работа специальных ТС")
    val message = listOf("Городское", "Пригородное", "Междугородное", "Международное")
}

@Entity(tableName = "users", indices = [Index(value = ["login"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val login: String,
    val fullName: String,
    val role: String,
    val salt: String,
    val hash: String,
    val active: Boolean = true
)

@Entity(tableName = "cars", indices = [Index(value = ["plate"], unique = true)])
data class Car(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val make: String,
    val model: String,
    val plate: String,
    val odometer: Double,
    val norm: Double,
    val active: Boolean = true
) {
    fun label(): String = "$plate — $make $model"
}

@Entity(tableName = "drivers")
data class Driver(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val license: String,
    val licenseDate: Long,
    val snils: String,
    val phone: String,
    val active: Boolean = true
)

@Entity(
    tableName = "trips",
    foreignKeys = [
        ForeignKey(entity = Car::class, parentColumns = ["id"], childColumns = ["carId"]),
        ForeignKey(entity = Driver::class, parentColumns = ["id"], childColumns = ["driverId"])
    ],
    indices = [Index("carId"), Index("driverId"), Index(value = ["number"], unique = true)]
)
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: String,
    val status: String = TripStatus.DRAFT,
    val startDate: Long,
    val endDate: Long,
    val carId: Long,
    val driverId: Long,
    val route: String,
    val carriage: String,
    val message: String,
    val departure: Long? = null,
    val odoOut: Double = 0.0,
    val fuelOut: Double = 0.0,
    val medAdmitted: Boolean = false,
    val medWorker: String = "",
    val returnTime: Long? = null,
    val odoIn: Double = 0.0,
    val fuelAdded: Double = 0.0,
    val fuelIn: Double = 0.0,
    val normSnapshot: Double? = null,
    val issuedBy: String = "",
    val closedBy: String = ""
)

/** Путевой лист вместе со сведениями об автомобиле и водителе (результат запроса). */
data class TripView(
    @Embedded val trip: Trip,
    val plate: String,
    val make: String,
    val model: String,
    val carNorm: Double,
    val carOdometer: Double,
    val driverName: String
) {
    fun carLabel(): String = "$plate — $make $model"
}
