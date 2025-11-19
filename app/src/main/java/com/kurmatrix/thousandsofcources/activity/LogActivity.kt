package com.kurmatrix.thousandsofcources.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kurmatrix.thousandsofcources.databinding.ActivityLogBinding
import java.util.regex.Pattern

class LogActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLogBinding
    private val emailPattern = Pattern.compile("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fun isValidEmail(email: String): Boolean {
            return emailPattern.matcher(email).matches()
        }
        binding.btnVK.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("https://vk.com")
            startActivity(intent)
        }
        binding.btnOK.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("https://ok.ru")
            startActivity(intent)
        }
        binding.btnLog.setOnClickListener {
            if (isValidEmail(binding.inputEmail.text.toString())) {
                if (binding.inputPass.text.isNotEmpty()) {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                } else {
                    binding.inputPass.error = "Введите пароль"
                }
            } else {
                binding.inputEmail.error = "Неверный формат email"
            }
        }
    }
}