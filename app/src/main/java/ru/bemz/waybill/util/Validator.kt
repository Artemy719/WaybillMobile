package ru.bemz.waybill.util

/** Проверка значений, введённых в поля экранов. */
object Validator {
    const val MAX_KM = 9_999_999.0
    const val MAX_LITRES = 10_000.0

    /** Разбор числа: допускается запятая, пустая строка даёт null. */
    fun parse(text: String?): Double? {
        val t = text?.trim()?.replace(',', '.') ?: return null
        if (t.isEmpty()) return null
        return t.toDoubleOrNull()?.takeIf { !it.isNaN() && !it.isInfinite() }
    }

    fun loginError(login: String, password: String): String? = when {
        login.isBlank() -> "Введите логин"
        password.isEmpty() -> "Введите пароль"
        else -> null
    }

    /** Ошибка числового поля или null. */
    fun numberError(text: String?, max: Double, required: Boolean = true): String? {
        val raw = text?.trim().orEmpty()
        if (raw.isEmpty()) return if (required) "Заполните поле" else null
        val value = parse(raw) ?: return "Введите число"
        return when {
            value < 0 -> "Значение не может быть отрицательным"
            value > max -> "Слишком большое значение"
            else -> null
        }
    }
}
