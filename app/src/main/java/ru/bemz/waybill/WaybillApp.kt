package ru.bemz.waybill

import android.app.Application
import ru.bemz.waybill.data.AppDatabase
import ru.bemz.waybill.data.WaybillRepository

/** Класс приложения: единственный экземпляр хранилища и репозитория. */
class WaybillApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.build(this) }
    val repository: WaybillRepository by lazy { WaybillRepository(database) }
}
