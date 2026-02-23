package com.gavril.finalproject.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crocodic.core.data.CoreSession
import com.gavril.finalproject.api.ApiService
import com.gavril.finalproject.api.request.LoginRequest
import com.gavril.finalproject.base.BaseViewModel
import com.gavril.finalproject.utils.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val session: CoreSession,
    private val apiService: ApiService
): BaseViewModel() {
    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading

            try {
                val response = apiService.login(
                    request = LoginRequest(email, password)
                )

                if (response.status == "success") {

                    session.setValue("ID", response.data?.user?.id ?: 0)
                    session.setValue("EMAIL", response.data?.user?.email ?: "")
                    session.setValue("NAMA_LENGKAP", response.data?.user?.nama_lengkap ?: "")
                    session.setValue("NOMOR_HP", response.data?.user?.nomor_hp ?: "")
                    session.setValue(CoreSession.PREF_UID, response.data?.token ?: "")

                    _loginState.value = UiState.Success(Unit)

                } else {
                    _loginState.value =
                        UiState.Error(response.message ?: "Login gagal")
                }

            } catch (e: Exception) {
                _loginState.value =
                    UiState.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }
}