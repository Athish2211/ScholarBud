package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.data.Student
import com.example.myapplication.data.Teacher
import com.example.myapplication.data.UserDatabase
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.security.MessageDigest

class Signin : AppCompatActivity() {

    private lateinit var userDatabase: UserDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signin)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        userDatabase = UserDatabase.getDatabase(this)

        val roleAutoCompleteTextView = findViewById<AutoCompleteTextView>(R.id.roleAutoCompleteTextView)
        val roles = listOf("Teacher", "Student")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roles)
        roleAutoCompleteTextView.setAdapter(adapter)

        val signUpButton = findViewById<Button>(R.id.signUpButton)
        val usernameEditText = findViewById<TextInputEditText>(R.id.usernameEditText)
        val passwordEditText = findViewById<TextInputEditText>(R.id.passwordEditText)

        signUpButton.setOnClickListener {
            val username = usernameEditText.text.toString()
            val password = passwordEditText.text.toString()
            val role = roleAutoCompleteTextView.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                lifecycleScope.launch {
                    val passwordHash = hashPassword(password)
                    if (role.equals("teacher", ignoreCase = true)) {
                        val existingTeacher = userDatabase.teacherDao().getTeacherByUsername(username)
                        if (existingTeacher == null) {
                            userDatabase.teacherDao().insert(Teacher(username = username, password = passwordHash, subject = ""))
                            navigateToHome(role, username)
                        } else {
                            Toast.makeText(this@Signin, "Username already taken", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        val existingStudent = userDatabase.studentDao().getStudentByUsername(username)
                        if (existingStudent == null) {
                            userDatabase.studentDao().insert(Student(username = username, password = passwordHash, section = ""))
                            navigateToHome(role, username)
                        } else {
                            Toast.makeText(this@Signin, "Username already taken", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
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

        // Corrected the target activity to HomePage::class.java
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