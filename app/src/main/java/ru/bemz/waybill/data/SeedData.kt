package ru.bemz.waybill.data

import ru.bemz.waybill.util.Format
import ru.bemz.waybill.util.PasswordHasher
import java.util.Calendar

/** Начальные данные, создаются при первом запуске. */
object SeedData {

    private fun at(day: Int, month: Int, hour: Int = 0, minute: Int = 0, year: Int = 2026): Long =
        Calendar.getInstance().apply {
            set(year, month - 1, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private fun user(login: String, name: String, role: String, password: String): User {
        val salt = PasswordHasher.newSalt()
        return User(login = login, fullName = name, role = role, salt = salt, hash = PasswordHasher.hash(password, salt))
    }

    suspend fun fillIfEmpty(dao: WaybillDao) {
        if (dao.countUsers() > 0) return

        dao.insertUsers(listOf(
            user("admin", "Петров Сергей Иванович", Roles.ADMIN, "Admin123456"),
            user("disp", "Орлова Марина Викторовна", Roles.DISPATCHER, "Disp123456"),
            user("reader", "Ковалёв Андрей Петрович", Roles.OBSERVER, "Reader12345")
        ))

        dao.insertCars(listOf(
            Car(1, "Грузовой автомобиль", "ГАЗ", "ГАЗель NEXT", "А412КМ32", 84520.0, 13.5),
            Car(2, "Легковой автомобиль", "LADA", "Largus", "В735ОР32", 61210.0, 8.3),
            Car(3, "Автобус", "ПАЗ", "3205", "Е118НТ32", 152300.0, 28.0),
            Car(4, "Легковой автомобиль", "УАЗ", "Патриот", "К907СА32", 40115.0, 13.0),
            Car(5, "Грузовой автомобиль", "КАМАЗ", "43118", "М560ТУ32", 203400.0, 35.0, active = false)
        ))

        dao.insertDrivers(listOf(
            Driver(1, "Ефимов Дмитрий Олегович", "32 12 458761", at(15, 3, year = 2019), "123-456-789 01", "+7 910 123-45-67"),
            Driver(2, "Морозов Игорь Васильевич", "32 15 336214", at(2, 7, year = 2017), "234-567-890 12", "+7 920 234-56-78"),
            Driver(3, "Сидоренко Павел Андреевич", "32 20 774109", at(21, 11, year = 2020), "345-678-901 23", "+7 930 345-67-89"),
            Driver(4, "Тихонов Алексей Юрьевич", "32 09 512387", at(10, 6, year = 2014), "456-789-012 34", "+7 961 456-78-90"),
            Driver(5, "Гусев Николай Петрович", "32 11 901245", at(4, 9, year = 2016), "567-890-123 45", "+7 962 567-89-01", active = false)
        ))

        val disp = "Орлова Марина Викторовна"
        val med = "Лукина Елена Викторовна"
        fun number(id: Long) = Format.tripNumber(2026, id)
        dao.insertTrips(listOf(
            Trip(1, number(1), TripStatus.CLOSED, at(1, 12), at(1, 12), 1, 1,
                "Завод — склад ООО «Электрокомплект» — завод", Dictionaries.carriage[0], Dictionaries.message[0],
                at(1, 12, 8, 10), 84300.0, 40.0, true, med, at(1, 12, 16, 40), 84385.0, 0.0, 28.4, 13.5, disp, disp),
            Trip(2, number(2), TripStatus.CLOSED, at(2, 12), at(2, 12), 2, 2,
                "Завод — АО «Брянскэнергосбыт» — завод", Dictionaries.carriage[0], Dictionaries.message[0],
                at(2, 12, 9, 0), 61080.0, 35.0, true, med, at(2, 12, 15, 20), 61210.0, 0.0, 24.5, 8.3, disp, disp),
            Trip(3, number(3), TripStatus.CLOSED, at(3, 12), at(3, 12), 3, 3,
                "Доставка работников: ст. Брянск-Орловский — завод — ст. Брянск-Орловский",
                Dictionaries.carriage[0], Dictionaries.message[1],
                at(3, 12, 6, 30), 152140.0, 90.0, true, med, at(3, 12, 18, 10), 152300.0, 30.0, 75.2, 28.0, disp, disp),
            Trip(4, number(4), TripStatus.CLOSED, at(5, 12), at(5, 12), 1, 4,
                "Завод — г. Унеча, доставка комплектующих — завод", Dictionaries.carriage[0], Dictionaries.message[2],
                at(5, 12, 7, 45), 84385.0, 28.4, true, med, at(5, 12, 17, 30), 84520.0, 25.0, 35.1, 13.5, disp, disp),
            Trip(5, number(5), TripStatus.ISSUED, at(17, 12), at(18, 12), 4, 1,
                "Завод — Брянский завод металлоконструкций — завод", Dictionaries.carriage[0], Dictionaries.message[0],
                at(18, 12, 8, 30), 40115.0, 45.0, true, med, null, 0.0, 0.0, 0.0, 13.0, disp, ""),
            Trip(6, number(6), TripStatus.DRAFT, at(19, 12), at(19, 12), 2, 3,
                "Завод — Брянский почтамт — завод", Dictionaries.carriage[0], Dictionaries.message[0],
                at(19, 12, 9, 0), 61210.0, 30.0, true, med),
            Trip(7, number(7), TripStatus.DRAFT, at(21, 12), at(21, 12), 3, 2,
                "Доставка работников на объект в п. Супонево", Dictionaries.carriage[0], Dictionaries.message[1],
                null, 152300.0, 70.0)
        ))
    }
}
