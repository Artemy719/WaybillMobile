package ru.bemz.waybill.ui.trip

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.bemz.waybill.Session
import ru.bemz.waybill.data.TripView
import ru.bemz.waybill.data.WaybillRepository
import ru.bemz.waybill.util.Event

class TripViewModel(private val repository: WaybillRepository, private val id: Long) : ViewModel() {

    val trip: LiveData<TripView?> = repository.observeTripView(id).asLiveData()

    private val _message = MutableLiveData<Event<String>>()
    val message: LiveData<Event<String>> = _message

    fun issue() {
        viewModelScope.launch {
            _message.value = Event(repository.issue(id, Session.fullName).message)
        }
    }
}
