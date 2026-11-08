package ru.kre4.chad.model

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.kre4.chad.api.ChadApiFactory
import ru.kre4.chad.api.LoginRequest
import ru.kre4.chad.api.Session

@Stable
class LoginViewModel : ViewModel() {

    private val api = ChadApiFactory.clientInstance

    private val _name = MutableStateFlow(Session.name)
    val name: StateFlow<String> = _name.asStateFlow()

    private val _pwd = MutableStateFlow(Session.pwd)
    val pwd: StateFlow<String> = _pwd.asStateFlow()

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun onNameChange(value: String) {
        _name.value = value
        _error.value = false
    }

    fun onPwdChange(value: String) {
        _pwd.value = value
        _error.value = false
    }

    fun login() {
        val name = _name.value.trim()
        val pwd = _pwd.value
        if (name.isEmpty() || pwd.isEmpty()) {
            _error.value = true
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = false
            try {
                val body = api.login(LoginRequest(name = name, pwd = pwd)).string()
                val token = ChadApiFactory.parsePlainText(body)
                if (token.isEmpty()) {
                    _error.value = true
                } else {
                    Session.name = name
                    Session.pwd = pwd
                    Session.setToken(token)
                }
            } catch (_: Exception) {
                _error.value = true
            } finally {
                _loading.value = false
            }
        }
    }
}
