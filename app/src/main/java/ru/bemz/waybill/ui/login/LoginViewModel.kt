package ru.bemz.waybill.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.bemz.waybill.Session
import ru.bemz.waybill.data.Roles
import ru.bemz.waybill.data.WaybillRepository
import ru.bemz.waybill.util.Event
import ru.bemz.waybill.util.Validator

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class FieldError(val loginError: String?, val passwordError: String?) : LoginState()
    data class Failed(val message: String) : LoginState()
}

class LoginViewModel(private val repository: WaybillRepository) : ViewModel() {

    private val _state = MutableLiveData<LoginState>(LoginState.Idle)
    val state: LiveData<LoginState> = _state

    private val _success = MutableLiveData<Event<Unit>>()
    val success: LiveData<Event<Unit>> = _success

    fun login(login: String, password: String) {
        if (_state.value == LoginState.Loading) return
        val error = Validator.loginError(login, password)
        if (error != null) {
            _state.value = if (login.isBlank()) LoginState.FieldError(error, null) else LoginState.FieldError(null, error)
            return
        }
        _state.value = LoginState.Loading
        viewModelScope.launch {
            val user = repository.login(login, password)
            when {
                user == null -> _state.value =
                    LoginState.Failed("Неверный логин или пароль, либо пользователь заблокирован.")
                !Roles.canUseMobile(user.role) -> _state.value =
                    LoginState.Failed("Роль «${user.role}» не может работать в мобильном приложении.")
                else -> {
                    Session.start(user)
                    _state.value = LoginState.Idle
                    _success.value = Event(Unit)
                }
            }
        }
    }
}
