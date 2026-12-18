package ru.bemz.waybill.ui.close

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.bemz.waybill.Session
import ru.bemz.waybill.data.OpResult
import ru.bemz.waybill.data.TripView
import ru.bemz.waybill.data.WaybillRepository
import ru.bemz.waybill.util.Event

class CloseTripViewModel(private val repository: WaybillRepository, private val id: Long) : ViewModel() {

    val trip: LiveData<TripView?> = repository.observeTripView(id).asLiveData()

    var returnTime: Long? = null

    private val _result = MutableLiveData<Event<OpResult>>()
    val result: LiveData<Event<OpResult>> = _result

    fun close(odoIn: Double?, fuelAdded: Double?, fuelIn: Double?) {
        viewModelScope.launch {
            _result.value = Event(repository.close(id, returnTime, odoIn, fuelAdded, fuelIn, Session.fullName))
        }
    }
}
