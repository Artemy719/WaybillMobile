package ru.bemz.waybill.ui.journal

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import ru.bemz.waybill.data.TripView
import ru.bemz.waybill.data.WaybillRepository

class JournalViewModel(repository: WaybillRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    private val status = MutableStateFlow(JournalFilter.ALL)

    val trips: LiveData<List<TripView>> =
        combine(repository.observeJournal(), query, status) { list, q, s -> JournalFilter.apply(list, q, s) }
            .asLiveData()

    init {
        viewModelScope.launch { repository.ensureData() }
    }

    fun setQuery(text: String) { query.value = text }

    fun setStatus(value: String) { status.value = value }
}
