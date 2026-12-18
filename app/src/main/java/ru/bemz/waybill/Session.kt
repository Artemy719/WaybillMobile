package ru.bemz.waybill

import ru.bemz.waybill.data.User
import ru.bemz.waybill.util.Format

/** Пользователь, выполнивший вход. */
object Session {
    var userId: Long = 0
        private set
    var fullName: String = ""
        private set
    var role: String = ""
        private set

    val isLoggedIn: Boolean get() = userId != 0L
    val shortName: String get() = Format.shortName(fullName)

    fun start(user: User) {
        userId = user.id
        fullName = user.fullName
        role = user.role
    }

    fun clear() {
        userId = 0
        fullName = ""
        role = ""
    }
}
