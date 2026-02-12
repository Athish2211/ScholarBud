package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private var userRole: String = "student" // Default role

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get user role from intent
        userRole = intent.getStringExtra("USER_ROLE") ?: "student"

        val createQuizButton = findViewById<Button>(R.id.createQuizButton)
        val takeQuizButton = findViewById<Button>(R.id.takeQuizButton)

        // Set button visibility based on user role
        if (userRole.trim().lowercase() == "teacher") {
            createQuizButton.visibility = View.VISIBLE
            takeQuizButton.visibility = View.GONE
        } else {
            createQuizButton.visibility = View.GONE
            takeQuizButton.visibility = View.VISIBLE
        }

        createQuizButton.setOnClickListener {
            val intent = Intent(this, QuizSelectionActivity::class.java)
            intent.putExtra("USER_ROLE", "teacher")
            startActivity(intent)
        }

        takeQuizButton.setOnClickListener {
            val intent = Intent(this, QuizSelectionActivity::class.java)
            intent.putExtra("USER_ROLE", "student")
            startActivity(intent)
        }
    }
}
