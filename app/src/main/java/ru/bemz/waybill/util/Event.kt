package ru.bemz.waybill.util

/** Однократное событие для LiveData (сообщение, переход). */
class Event<out T>(private val content: T) {
    private var handled = false

    fun take(): T? = if (handled) null else { handled = true; content }
}
