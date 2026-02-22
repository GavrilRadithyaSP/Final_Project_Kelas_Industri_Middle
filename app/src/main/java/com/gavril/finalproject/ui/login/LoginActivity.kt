package com.gavril.finalproject.ui.login

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.crocodic.core.api.ApiStatus
import com.crocodic.core.base.activity.CoreActivity
import com.crocodic.core.data.CoreSession
import com.crocodic.core.extension.openActivity
import com.crocodic.core.extension.snacked
import com.crocodic.core.extension.tos
import com.gavril.finalproject.R
import com.gavril.finalproject.SettingActivity
import com.gavril.finalproject.api.ApiService
import com.gavril.finalproject.api.request.LoginRequest
import com.gavril.finalproject.databinding.ActivityLoginBinding
import com.gavril.finalproject.ui.home.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.concurrent.Executor
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : CoreActivity<ActivityLoginBinding, AuthViewModel>(R.layout.activity_login) {
    var inputEmail = ""
    var inputPassword = ""
    @Inject
    lateinit var session: CoreSession
    @Inject
    lateinit var apiService: ApiService
    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.activity = this
        binding.btnLogin.setOnClickListener(this)
        binding.btnLoginBiometric.setOnClickListener(this)
        binding.btnLoginBiometric.isVisible = session.getBoolean(SettingActivity.BIOMETRIC_STATUS)
        loadingDialog.show("Check Status!")
        if (session.getInt(ID) != 0) {
            openActivity<MainActivity>()
            finish()
        }
        loadingDialog.dismiss()
        observe()
        initBiometric()
    }
    private fun observe(){
        lifecycleScope.launch{
            repeatOnLifecycle(Lifecycle.State.STARTED){
                launch {
                    viewModel.apiResponse.collect {
                        if (it.status == ApiStatus.LOADING){
                            loadingDialog.show("Login")
                        } else{
                            loadingDialog.dismiss()
                        }
                        if (it.status == ApiStatus.SUCCESS){
                            openActivity<MainActivity>()
                            finish()
                        }
                    }
                }
            }
        }
    }
    private fun validateLogin(){
        if (inputEmail.isEmpty()){
            binding.etUsername.error ="Isi Email"
        }
        if (inputPassword.isEmpty()){
            binding.etPassword.error ="Isi Password"
        }
        lifecycleScope.launch {
            try {
                val request = LoginRequest(email = inputEmail, password = inputPassword)
                val response = apiService.login("login", request)

                if (response.isSuccessful) {
                    val token = response.body()?.data?.token

                    if (!token.isNullOrEmpty()) {
                        session.setValue(ID, response.body()?.data?.user?.id?:0)
                        session.setValue(EMAIL, response.body()?.data?.user?.email?:"")
                        session.setValue(NAMA_LENGKAP, response.body()?.data?.user?.nama_lengkap?:"")
                        session.setValue(NOMOR_HP, response.body()?.data?.user?.nomor_hp?:0)
                        session.setValue(CoreSession.PREF_UID, token)
                    } else {
                        tos("Token tidak tersedia.")
                    }
                } else {
                    tos("Login gagal: ${response.message()}")
                }
            } catch (e: Exception) {
                tos("Terjadi kesalahan: ${e.message}")
            }
        }
        /*viewModel.login(inputEmail, inputPassword)*/
        /*Toast.makeText(this, "click", Toast.LENGTH_SHORT).show()*/
    }
    override fun onClick(v: View?){
        when(v){
            binding.btnLogin -> validateLogin()
            binding.btnLoginBiometric -> biometricPrompt.authenticate(promptInfo)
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
                    /*viewModel.login(session.getString(EMAIL), session.getString(PASS))*/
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