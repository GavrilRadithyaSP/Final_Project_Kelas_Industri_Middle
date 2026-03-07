package com.gavril.finalproject.ui.login

import android.os.Bundle
import android.view.View
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.crocodic.core.base.activity.CoreActivity
import com.crocodic.core.data.CoreSession
import com.crocodic.core.extension.openActivity
import com.crocodic.core.extension.snacked
import com.gavril.finalproject.R
import com.gavril.finalproject.SettingActivity
import com.gavril.finalproject.databinding.ActivityLoginBinding
import com.gavril.finalproject.ui.home.MainActivity
import com.gavril.finalproject.ui.register.RegisterActivity
import com.gavril.finalproject.utils.UiState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.concurrent.Executor
import javax.inject.Inject
@AndroidEntryPoint
class LoginActivity :
    CoreActivity<ActivityLoginBinding, AuthViewModel>(R.layout.activity_login) {

    var inputEmail = ""
    var inputPassword = ""

    @Inject
    lateinit var session: CoreSession

    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        binding.activity = this
        binding.btnLogin.setOnClickListener(this)
        binding.btnNoAcc.setOnClickListener(this)

        if (session.getInt(ID) != 0) {
            openActivity<MainActivity>()
            finish()
        }

        observe()
        initBiometric()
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
            binding.btnNoAcc -> openActivity<RegisterActivity>()
        }
    }

    private fun initBiometric(){
        executor = ContextCompat.getMainExecutor(this)
        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback(){
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    binding.root.snacked("Biometric Error: $errString")
                }
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    binding.root.snacked("Biometric Succeeded!")
                    viewModel.login(session.getString(EMAIL), session.getString(PASS))
                }
                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    binding.root.snacked("Biometric Failed")
                }
            })
        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Login")
            .setSubtitle("Login Using Your Biometric Credential")
            .setNegativeButtonText("Use Account Instead")
            .build()
    }

    companion object {
        const val ID = "id"
        const val NAMA_LENGKAP = "nama_lengkap"
        const val EMAIL = "email"
        const val PASS = "password"

        const val NOMOR_HP = "nomor_hp"

    }
}