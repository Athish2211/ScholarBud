package com.example.myapplication

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.QuizResult
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class SecondActivity : AppCompatActivity() {
    private val questions = mutableListOf<Question>()
    private lateinit var adapter: QuizAdapter
    private lateinit var quizDatabase: QuizDatabase
    private var currentQuiz: Quiz? = null
    private var classroomId: String? = null
    private var userName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_second)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        quizDatabase = QuizDatabase.getDatabase(this)

        val quizRecyclerView = findViewById<RecyclerView>(R.id.quizRecyclerView)
        val addQuestionButton = findViewById<ExtendedFloatingActionButton>(R.id.addQuestionButton)
        val submitQuizButton = findViewById<Button>(R.id.submitQuizButton)

        // Force the icon and text to be set programmatically
        addQuestionButton.text = "Add Questions"
        
        val userRole = intent.getStringExtra("USER_ROLE") ?: "student"
        val quizId = intent.getIntExtra("QUIZ_ID", -1)
        classroomId = intent.getStringExtra("classroomId")
        userName = intent.getStringExtra("USER_NAME") ?: "Unknown"

        adapter = QuizAdapter(questions, userRole)
        quizRecyclerView.layoutManager = LinearLayoutManager(this)
        quizRecyclerView.adapter = adapter

        if (userRole.trim().lowercase() == "teacher") {
            title = "Creating Questions"
            addQuestionButton.visibility = View.VISIBLE
            submitQuizButton.text = "Save Quiz"

            if (quizId != -1) {
                lifecycleScope.launch {
                    currentQuiz = quizDatabase.quizDao().getQuizById(quizId)
                    currentQuiz?.let {
                        questions.addAll(it.questions)
                        adapter.notifyDataSetChanged()
                        
                        submitQuizButton.text = "Save Changes / View Results"
                        submitQuizButton.setOnClickListener {
                            showTeacherOptionsDialog()
                        }
                    }
                }
            } else {
                 submitQuizButton.setOnClickListener {
                    showSaveQuizDialog()
                }
            }
        } else {
            addQuestionButton.visibility = View.GONE
            submitQuizButton.text = "Submit Answers"
            if (quizId != -1) {
                lifecycleScope.launch {
                    currentQuiz = quizDatabase.quizDao().getQuizById(quizId)
                    currentQuiz?.let {
                        title = it.title
                        questions.addAll(it.questions)
                        adapter.notifyDataSetChanged()
                        
                        val existingResult = quizDatabase.quizResultDao().getResultForStudent(it.id, userName)
                        if (existingResult != null) {
                            Toast.makeText(this@SecondActivity, "You have already taken this quiz. Your score: ${existingResult.score}/${existingResult.totalQuestions}", Toast.LENGTH_LONG).show()
                            finish()
                        }
                    }
                }
            }
             submitQuizButton.setOnClickListener {
                showQuizResultAndSave()
            }
        }

        addQuestionButton.setOnClickListener {
            showAddQuestionDialog()
        }
    }

    private fun showTeacherOptionsDialog() {
        val options = arrayOf("Save Changes", "View Student Results", "Delete Quiz")
        AlertDialog.Builder(this)
            .setTitle("Quiz Options")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showSaveQuizDialog()
                    1 -> showStudentResultsDialog()
                    2 -> showDeleteConfirmationDialog()
                }
            }
            .show()
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete Quiz")
            .setMessage("Are you sure you want to delete this quiz?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    if (currentQuiz != null) {
                        quizDatabase.quizDao().delete(currentQuiz!!)
                        Toast.makeText(this@SecondActivity, "Quiz deleted", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showStudentResultsDialog() {
        lifecycleScope.launch {
            if (currentQuiz != null) {
                val results = quizDatabase.quizResultDao().getResultsByQuiz(currentQuiz!!.id)
                val resultStrings = results.map { "${it.studentId}: ${it.score}/${it.totalQuestions}" }.toTypedArray()
                
                if (resultStrings.isEmpty()) {
                    Toast.makeText(this@SecondActivity, "No results yet.", Toast.LENGTH_SHORT).show()
                } else {
                    AlertDialog.Builder(this@SecondActivity)
                        .setTitle("Student Results")
                        .setItems(resultStrings, null)
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        }
    }

    private fun showAddQuestionDialog() {
        val dialogView = layoutInflater.inflate(R.layout.add_question_dialog, null)
        val questionEditText = dialogView.findViewById<EditText>(R.id.questionEditText)
        val optionsContainer = dialogView.findViewById<LinearLayout>(R.id.optionsContainer)
        val btnAddOption = dialogView.findViewById<MaterialButton>(R.id.btnAddOption)
        val correctAnswerSpinner = dialogView.findViewById<Spinner>(R.id.correctAnswerSpinner)
        val btnAdd = dialogView.findViewById<MaterialButton>(R.id.btnAdd)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val optionEditTexts = mutableListOf<EditText>()
        val spinnerItems = mutableListOf<String>()
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, spinnerItems)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        correctAnswerSpinner.adapter = spinnerAdapter

        fun updateSpinner() {
            spinnerItems.clear()
            for (i in 1..optionEditTexts.size) {
                spinnerItems.add("Option $i")
            }
            spinnerAdapter.notifyDataSetChanged()
        }

        fun renumberOptions() {
             for (i in 0 until optionsContainer.childCount) {
                 val row = optionsContainer.getChildAt(i) as? LinearLayout
                 val textInputLayout = row?.getChildAt(0) as? TextInputLayout
                 if (textInputLayout != null) {
                    textInputLayout.hint = "Option ${i + 1}"
                 }
             }
        }

        fun addOption() {
            val optionIndex = optionEditTexts.size + 1
            
            val rowLayout = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val newOptionInputLayout = TextInputLayout(this, null, com.google.android.material.R.attr.textInputStyle).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                hint = "Option $optionIndex"
            }

            val newOptionEditText = TextInputEditText(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            }

            newOptionInputLayout.addView(newOptionEditText)
            
            val removeButton = ImageView(this).apply {
                 layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                 setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
                 setPadding(16, 16, 16, 16) 
                 alpha = 0.6f 
            }

            rowLayout.addView(newOptionInputLayout)
            rowLayout.addView(removeButton)

            optionsContainer.addView(rowLayout)
            optionEditTexts.add(newOptionEditText)

            removeButton.setOnClickListener {
                optionsContainer.removeView(rowLayout)
                optionEditTexts.remove(newOptionEditText)
                updateSpinner()
                renumberOptions()
            }

            updateSpinner()
        }

        btnAddOption.setOnClickListener {
            addOption()
        }

        // Add 2 options by default
        addOption()
        addOption()

        btnAdd.setOnClickListener {
            val questionText = questionEditText.text.toString()
            val options = optionEditTexts.map { it.text.toString() }
            val correctAnswerPosition = correctAnswerSpinner.selectedItemPosition

            if (questionText.isBlank()) {
                Toast.makeText(this, "Question cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (options.size < 2) {
                Toast.makeText(this, "Please add at least two options", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (options.any { it.isBlank() }) {
                Toast.makeText(this, "All options must be filled", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (correctAnswerPosition < 0 || correctAnswerPosition >= options.size) {
                Toast.makeText(this, "Please select a valid correct answer", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newQuestion = Question(questionText, options, correctAnswerPosition)
            questions.add(newQuestion)
            adapter.notifyItemInserted(questions.size - 1)
            dialog.dismiss()
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showSaveQuizDialog() {
        val titleEditText = EditText(this)
        titleEditText.hint = "Enter quiz title"
        if (currentQuiz != null) titleEditText.setText(currentQuiz!!.title)

        AlertDialog.Builder(this)
            .setTitle("Save Quiz")
            .setView(titleEditText)
            .setPositiveButton("Save") { _, _ ->
                val title = titleEditText.text.toString()
                lifecycleScope.launch {
                    if (currentQuiz == null) {
                        val newQuiz = Quiz(title = title, subject = "Default Subject", questions = questions, classroomId = classroomId)
                        quizDatabase.quizDao().insert(newQuiz)
                    } else {
                        val updatedQuiz = currentQuiz!!.copy(title = title, questions = questions, classroomId = classroomId ?: currentQuiz!!.classroomId)
                        quizDatabase.quizDao().update(updatedQuiz)
                    }
                    finish()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showQuizResultAndSave() {
        val studentAnswers = adapter.getStudentAnswers()
        var score = 0
        for ((index, answer) in studentAnswers) {
            if (questions[index].correctAnswerIndex == answer) {
                score++
            }
        }

        lifecycleScope.launch {
            if (currentQuiz != null) {
                val result = QuizResult(
                    quizId = currentQuiz!!.id,
                    studentId = userName,
                    score = score,
                    totalQuestions = questions.size,
                    timestamp = System.currentTimeMillis()
                )
                quizDatabase.quizResultDao().insert(result)
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Quiz Result")
            .setMessage("You scored $score out of ${questions.size}")
            .setPositiveButton("OK") { _, _ ->
                finish()
            }
            .show()
    }
}
