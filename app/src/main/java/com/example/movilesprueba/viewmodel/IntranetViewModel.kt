package com.example.movilesprueba.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.movilesprueba.data.preferences.UserPreferences
import com.example.movilesprueba.ui.intranet.IntranetScreenState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val ADMIN_TEST_EMAIL = "admin@cenamad.cl"
private const val ADMIN_TEST_PASSWORD = "1234567"

class IntranetViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferences = UserPreferences(application)

    private val _screenState = MutableStateFlow(IntranetScreenState.LOGIN)
    val screenState: StateFlow<IntranetScreenState> = _screenState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferences.isLoggedIn.collect { loggedIn ->
                _isLoggedIn.value = loggedIn
            }
        }
        viewModelScope.launch {
            userPreferences.isAdmin.collect { admin ->
                _isAdmin.value = admin
            }
        }
        viewModelScope.launch {
            userPreferences.userEmail.collect { email ->
                _userEmail.value = email
            }
        }
    }

    fun cambiarEstado(nuevoEstado: IntranetScreenState) {
        _screenState.value = nuevoEstado
    }

    fun iniciarSesion(email: String, password: String = "") {
        val esAdminPrueba = email.trim().equals(ADMIN_TEST_EMAIL, ignoreCase = true) &&
                password == ADMIN_TEST_PASSWORD
        viewModelScope.launch {
            userPreferences.saveSession(email.trim(), isAdmin = esAdminPrueba)
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            userPreferences.clearSession()
            _screenState.value = IntranetScreenState.LOGIN
        }
    }
}