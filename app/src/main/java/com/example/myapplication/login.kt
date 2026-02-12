package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.data.UserDatabase
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.security.MessageDigest

class Login : AppCompatActivity() {

    private lateinit var userDatabase: UserDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        userDatabase = UserDatabase.getDatabase(this)

        // Correctly reference the new views by their updated IDs
        val loginButton = findViewById<Button>(R.id.loginButton)
        val signupButton = findViewById<Button>(R.id.signUpButton)
        val usernameEditText = findViewById<TextInputEditText>(R.id.userIdEditText) // Corrected ID
        val passwordEditText = findViewById<TextInputEditText>(R.id.passwordEditText) // Corrected ID

        loginButton.setOnClickListener {
            val username = usernameEditText.text.toString()
            val password = passwordEditText.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                lifecycleScope.launch {
                    val passwordHash = hashPassword(password)

                    val teacher = userDatabase.teacherDao().getTeacherByUsername(username)
                    if (teacher != null && teacher.password == passwordHash) {
                        navigateToHome("teacher", username)
                        return@launch
                    }

                    val student = userDatabase.studentDao().getStudentByUsername(username)
                    if (student != null && student.password == passwordHash) {
                        navigateToHome("student", username)
                        return@launch
                    }

                    Toast.makeText(this@Login, "Invalid credentials", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        signupButton.setOnClickListener {
            val intent = Intent(this, Signin::class.java)
            startActivity(intent)
        }
    }

    private fun navigateToHome(role: String, username: String) {
        val normalizedRole = role.trim().lowercase()

        try {
            val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
            prefs.edit()
                .putString("USER_ROLE", normalizedRole)
                .putString("USER_NAME", username)
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val intent = Intent(this, HomePage::class.java)
        intent.putExtra("USER_ROLE", normalizedRole)
        intent.putExtra("USER_NAME", username)
        startActivity(intent)
        finish()
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashedBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hashedBytes.joinToString("") { "%02x".format(it) }
    }
}