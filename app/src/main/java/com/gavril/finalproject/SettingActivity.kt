package com.gavril.finalproject

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.crocodic.core.base.activity.CoreActivity
import com.crocodic.core.data.CoreSession
import com.crocodic.core.extension.openActivity
import com.gavril.finalproject.databinding.ActivitySettingBinding
import com.gavril.finalproject.ui.login.AuthViewModel
import com.gavril.finalproject.ui.login.LoginActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SettingActivity : CoreActivity<ActivitySettingBinding, AuthViewModel>(R.layout.activity_setting){
    @Inject
    lateinit var session: CoreSession
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.swBiometric.isChecked = session.getBoolean(BIOMETRIC_STATUS)
        binding.swBiometric.setOnCheckedChangeListener { compoundButton, b -> session.setValue (BIOMETRIC_STATUS, b)}
        checkBiometricCapability()
        binding.btnLogout.setOnClickListener(this)
        observe()
        viewModel.loadProfile()
    }
    private fun observe() {

        lifecycleScope.launch {

            viewModel.profile.collect {

                it?.let { data ->

                    binding.tvNama.text = data.nama_lengkap
                    binding.tvEmail.text = data.email
                    binding.tvHp.text = data.nomor_hp

                }

            }

        }

    }
    override fun onClick(v: View?){
        when(v){
            binding.btnLogout -> logout()
        }
    }
    private fun logout(){

        /*val bioSet = session.getBoolean(BIOMETRIC_STATUS)
        val username = session.getString(LoginActivity.USERNAME)
        val pass = session.getString(LoginActivity.PASS)
        session.clearAll()
        session.setValue(BIOMETRIC_STATUS, bioSet)
        session.setValue(LoginActivity.USERNAME, username)
        session.setValue(LoginActivity.PASS, pass)*/

        session.setValue(LoginActivity.ID, 0)
        session.setValue(LoginActivity.NAMA_LENGKAP, "")
        session.setValue(LoginActivity.NOMOR_HP, "")
        session.setValue(CoreSession.PREF_UID, "")
        finishAffinity()
        openActivity<LoginActivity>()
    }
    private fun checkBiometricCapability() {
        val biometricManager = BiometricManager.from(this)
        val canUseBiometric =
            when (biometricManager.canAuthenticate(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)){
                BiometricManager.BIOMETRIC_SUCCESS -> {true}
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {false}
                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {false}
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val enrollIntent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                        putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
                    }
                    activityLauncher.launch(enrollIntent) {
                        checkBiometricCapability()
                    }
                }
                    false
                }
                else -> false
            }
        binding.swBiometric.isVisible = canUseBiometric
    }
    companion object {
        const val BIOMETRIC_STATUS = "biometric_status"
    }
}