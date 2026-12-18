package ru.bemz.waybill.ui.directory

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import ru.bemz.waybill.data.Car
import ru.bemz.waybill.data.Driver
import ru.bemz.waybill.data.WaybillRepository

class DirectoryViewModel(repository: WaybillRepository) : ViewModel() {
    val cars: LiveData<List<Car>> = repository.observeCars().asLiveData()
    val drivers: LiveData<List<Driver>> = repository.observeDrivers().asLiveData()
}
