package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.User
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install Splash Screen before super.onCreate
        installSplashScreen()
        
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val signUpText = findViewById<TextView>(R.id.signUpText)
        
        val fullText = "Don't have an account? Sign Up"
        val spannable = SpannableString(fullText)
        val colorSpan = ForegroundColorSpan(ContextCompat.getColor(this, R.color.primary_green))
        val startIndex = fullText.indexOf("Sign Up")
        if (startIndex != -1) {
            spannable.setSpan(colorSpan, startIndex, startIndex + "Sign Up".length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        signUpText.text = spannable

        val db = AppDatabase.getDatabase(this)

        // Pre-create admin account for testing if not exists
        lifecycleScope.launch {
            if (db.userDao().getUserByPhone("admin") == null) {
                db.userDao().insertUser(User("admin", "Admin", "admin123", true))
            }
        }

        findViewById<Button>(R.id.loginButton).setOnClickListener {
            val phone = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter credentials", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = db.userDao().getUserByPhone(phone)
                if (user != null && user.password == password) {
                    // Save login state
                    getSharedPreferences("AUTH", MODE_PRIVATE).edit().apply {
                        putString("USER_PHONE", user.phoneNumber)
                        putBoolean("IS_ADMIN", user.isAdmin)
                        apply()
                    }

                    if (user.isAdmin) {
                        startActivity(Intent(this@LoginActivity, AdminActivity::class.java))
                    } else {
                        val intent = Intent(this@LoginActivity, LocationActivity::class.java)
                        startActivity(intent)
                    }
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, "Invalid credentials", Toast.LENGTH_SHORT).show()
                }
            }
        }

        signUpText.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
