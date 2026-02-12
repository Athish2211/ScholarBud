package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.launch

class QuizSelectionActivity : AppCompatActivity() {
    private lateinit var quizDatabase: QuizDatabase
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var adapter: QuizListAdapter
    private var classroomId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_selection)

        quizDatabase = QuizDatabase.getDatabase(this)
        val quizListRecyclerView = findViewById<RecyclerView>(R.id.quizListRecyclerView)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        val createNewQuizFab = findViewById<ExtendedFloatingActionButton>(R.id.createNewQuizFab)
        
        quizListRecyclerView.layoutManager = LinearLayoutManager(this)

        // Force the icon and disable tinting
        createNewQuizFab.icon = ContextCompat.getDrawable(this, R.drawable.challenge)
        createNewQuizFab.iconTint = null

        val userRole = intent.getStringExtra("USER_ROLE") ?: "student"
        classroomId = intent.getStringExtra("classroomId")
        val userName = intent.getStringExtra("USER_NAME")

        if (userRole.trim().lowercase() == "teacher") {
            createNewQuizFab.visibility = View.VISIBLE
        } else {
            createNewQuizFab.visibility = View.GONE
        }

        adapter = QuizListAdapter(emptyList()) { selectedQuiz ->
            val intent = Intent(this@QuizSelectionActivity, SecondActivity::class.java)
            intent.putExtra("USER_ROLE", userRole)
            intent.putExtra("QUIZ_ID", selectedQuiz.id)
            intent.putExtra("classroomId", classroomId)
            intent.putExtra("USER_NAME", userName)
            startActivity(intent)
        }
        quizListRecyclerView.adapter = adapter

        loadQuizzes()

        swipeRefreshLayout.setOnRefreshListener {
            loadQuizzes()
        }

        createNewQuizFab.setOnClickListener { 
            val intent = Intent(this, SecondActivity::class.java)
            intent.putExtra("USER_ROLE", "teacher")
            if (classroomId != null) {
                intent.putExtra("classroomId", classroomId)
            }
            startActivity(intent)
        }
    }
    
    override fun onResume() {
        super.onResume()
        loadQuizzes()
    }

    private fun loadQuizzes() {
        lifecycleScope.launch {
            swipeRefreshLayout.isRefreshing = true
            val quizzes = if (classroomId != null) {
                quizDatabase.quizDao().getQuizzesByClassroom(classroomId!!)
            } else {
                quizDatabase.quizDao().getAllQuizzes()
            }
            adapter.updateList(quizzes)
            swipeRefreshLayout.isRefreshing = false
        }
    }
}
