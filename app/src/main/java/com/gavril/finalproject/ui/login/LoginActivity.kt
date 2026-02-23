package com.gavril.finalproject.ui.login

import android.os.Bundle
import android.view.View
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.crocodic.core.base.activity.CoreActivity
import com.crocodic.core.data.CoreSession
import com.crocodic.core.extension.openActivity
import com.crocodic.core.extension.snacked
import com.gavril.finalproject.R
import com.gavril.finalproject.databinding.ActivityLoginBinding
import com.gavril.finalproject.ui.home.MainActivity
import com.gavril.finalproject.utils.UiState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity :
    CoreActivity<ActivityLoginBinding, AuthViewModel>(R.layout.activity_login) {

    var inputEmail = ""
    var inputPassword = ""

    @Inject
    lateinit var session: CoreSession

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        binding.activity = this
        binding.btnLogin.setOnClickListener(this)

        if (session.getInt(ID) != 0) {
            openActivity<MainActivity>()
            finish()
        }

        observe()
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loginState.collect { state ->
                    when (state) {

                        is UiState.Loading -> {
                            loadingDialog.show("Login...")
                        }

                        is UiState.Success -> {
                            loadingDialog.dismiss()
                            openActivity<MainActivity>()
                            finish()
                        }

                        is UiState.Error -> {
                            loadingDialog.dismiss()
                            binding.root.snacked(state.message)
                        }

                        else -> {}
                    }
                }
            }
        }
    }

    private fun validateLogin() {

        if (inputEmail.isEmpty()) {
            binding.etUsername.error = "Isi Email"
            return
        }

        if (inputPassword.isEmpty()) {
            binding.etPassword.error = "Isi Password"
            return
        }

        viewModel.login(inputEmail, inputPassword)
    }

    override fun onClick(v: View?) {
        when (v) {
            binding.btnLogin -> validateLogin()
        }
    }

    companion object {
        const val ID = "id"
        const val NAMA_LENGKAP = "nama_lengkap"
        const val EMAIL = "email"
        const val PASS = "password"

        const val NOMOR_HP = "nomor_hp"

    }
}