package com.gavril.finalproject.ui.register

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.crocodic.core.base.activity.CoreActivity
import com.crocodic.core.extension.openActivity
import com.gavril.finalproject.R
import com.gavril.finalproject.databinding.ActivityRegisterBinding
import com.gavril.finalproject.ui.login.AuthViewModel
import com.gavril.finalproject.ui.login.LoginActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RegisterActivity : CoreActivity<ActivityRegisterBinding, AuthViewModel>(R.layout.activity_register) {
    var inputNama = ""
    var inputEmail = ""
    var inputHp = ""
    var inputPassword = ""
    var inputConfirmPassword = ""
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
        binding.btnRegister.setOnClickListener(this)
        binding.btnHaveAcc.setOnClickListener(this)
        observe()
    }
    override fun onClick(v: View?) {
        when (v) {
            binding.btnRegister -> {viewModel.register(inputNama, inputEmail, inputHp, inputPassword, inputConfirmPassword)}
            binding.btnHaveAcc -> openActivity<LoginActivity>()
        }
    }
    private fun observe() {

        viewModel.loading.observe(this) { loading ->

            if (loading) {
                binding.btnRegister.text = "Loading..."
            } else {
                binding.btnRegister.text = "Register"
            }

        }

        viewModel.registerResult.observe(this) {

            Toast.makeText(this, it.message ?: "Register berhasil", Toast.LENGTH_SHORT).show()

            openActivity<LoginActivity>()
            finish()

        }

        viewModel.errorMessage.observe(this) {

            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()

        }
    }
}