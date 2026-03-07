package com.gavril.finalproject.ui.login

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crocodic.core.data.CoreSession
import com.gavril.finalproject.api.ApiService
import com.gavril.finalproject.api.request.LoginRequest
import com.gavril.finalproject.api.response.ProfileData
import com.gavril.finalproject.api.response.RegisterResponse
import com.gavril.finalproject.base.BaseViewModel
import com.gavril.finalproject.repo.DataDestinationRepo
import com.gavril.finalproject.utils.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repoDataDestination: DataDestinationRepo,
    private val session: CoreSession,
    private val apiService: ApiService
): BaseViewModel() {
    private val _profile = MutableStateFlow<ProfileData?>(null)
    val profile = _profile.asStateFlow()

    val loading = MutableLiveData<Boolean>()
    val registerResult = MutableLiveData<RegisterResponse>()
    val errorMessage = MutableLiveData<String>()
    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState

    fun register(
        nama: String,
        email: String,
        hp: String,
        password: String,
        confirm: String
    ) {

        viewModelScope.launch {

            try {

                loading.value = true

                val response = repoDataDestination.register(
                    nama,
                    email,
                    hp,
                    password,
                    confirm
                )

                registerResult.value = response

            } catch (e: Exception) {

                errorMessage.value = e.message

            } finally {

                loading.value = false

            }

        }

    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading

            try {
                val response = apiService.login(
                    request = LoginRequest(email, password)
                )

                if (response.status == "success") {

                    session.setValue(LoginActivity.ID, response.data?.user?.id ?: 0)
                    session.setValue(LoginActivity.EMAIL, response.data?.user?.email ?: "")
                    session.setValue(LoginActivity.NAMA_LENGKAP, response.data?.user?.nama_lengkap ?: "")
                    session.setValue(LoginActivity.NOMOR_HP, response.data?.user?.nomor_hp ?: "")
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
    fun loadProfile() {

        viewModelScope.launch {

            val token = session.getString(CoreSession.PREF_UID) ?: ""

            val result = repoDataDestination.getProfile(token)

            _profile.value = result
        }

    }
}