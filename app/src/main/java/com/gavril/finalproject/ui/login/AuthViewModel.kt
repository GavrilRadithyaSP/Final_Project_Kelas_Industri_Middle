package com.gavril.finalproject.ui.login

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.crocodic.core.api.ApiObserver
import com.crocodic.core.api.ApiResponse
import com.crocodic.core.data.CoreSession
import com.gavril.finalproject.api.ApiService
import com.gavril.finalproject.api.request.LoginRequest
import com.gavril.finalproject.api.response.AuthResponse
import com.gavril.finalproject.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val session: CoreSession,
    private val apiService: ApiService
): BaseViewModel() {
    /*fun login(email: String, password: String) = viewModelScope.launch {
        *//*_apiResponse.emit(ApiResponse().responseLoading())*//*
        Log.d("Api @Check!", "1")
        val loginRequest = LoginRequest(email, password)
        Log.d("Api @Check!", "2")
        ApiObserver.run(
            {apiService.login("login", loginRequest)},
            false,
            object : ApiObserver.ModelResponseListener<AuthResponse>{
                override suspend fun onSuccess(response: AuthResponse) {
                    Log.d("Api @Check!", "3")
                    session.setValue(LoginActivity.ID, response.data.user.id)
                    session.setValue(LoginActivity.EMAIL, response.data.user.email)
                    session.setValue(LoginActivity.PASS, password)
                    session.setValue(LoginActivity.NAMA_LENGKAP, response.data.user.nama_lengkap)
                    session.setValue(LoginActivity.NOMOR_HP, response.data.user.nomor_hp)
                    session.setValue(CoreSession.PREF_UID, response.data.token?:"")
                    _apiResponse.emit(ApiResponse().responseSuccess())
                }

                override suspend fun onError(response: AuthResponse) {
                    Log.d("Api @Check!", "4")
                    _apiResponse.emit(ApiResponse().responseError())
                }
            }
        )
    }*/
}