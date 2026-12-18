package ru.bemz.waybill.ui.edit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.bemz.waybill.data.Car
import ru.bemz.waybill.data.DraftInput
import ru.bemz.waybill.data.Driver
import ru.bemz.waybill.data.OpResult
import ru.bemz.waybill.data.Trip
import ru.bemz.waybill.data.WaybillRepository
import ru.bemz.waybill.util.Day
import ru.bemz.waybill.util.Event

/** Данные для заполнения формы: списки и редактируемый черновик (null — новый лист). */
data class EditForm(val cars: List<Car>, val drivers: List<Driver>, val trip: Trip?)

class TripEditViewModel(private val repository: WaybillRepository, private val id: Long) : ViewModel() {

    private val _form = MutableLiveData<EditForm>()
    val form: LiveData<EditForm> = _form

    private val _result = MutableLiveData<Event<OpResult>>()
    val result: LiveData<Event<OpResult>> = _result

    /** Выбранные даты хранятся здесь, чтобы не терялись при повороте экрана. */
    var startDate: Long = Day.start(System.currentTimeMillis())
    var endDate: Long = Day.start(System.currentTimeMillis())
    var departure: Long? = null

    private var saving = false

    init {
        viewModelScope.launch {
            repository.ensureData()
            val trip = if (id != 0L) repository.getTrip(id) else null
            if (trip != null) {
                startDate = trip.startDate
                endDate = trip.endDate
                departure = trip.departure
            }
            _form.value = EditForm(repository.activeCars(), repository.activeDrivers(), trip)
        }
    }

    fun save(input: DraftInput) {
        if (saving) return
        saving = true
        viewModelScope.launch {
            _result.value = Event(repository.saveDraft(id, input))
            saving = false
        }
    }
}
