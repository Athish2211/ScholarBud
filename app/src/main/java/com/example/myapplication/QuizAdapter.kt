package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QuizAdapter(private val questions: List<Question>, private val userRole: String) : RecyclerView.Adapter<QuizAdapter.ViewHolder>() {

    private val studentAnswers = mutableMapOf<Int, Int>()

    fun getStudentAnswers(): Map<Int, Int> = studentAnswers

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val questionTextView: TextView = itemView.findViewById(R.id.questionTextView)
        val optionsRadioGroup: RadioGroup = itemView.findViewById(R.id.optionsRadioGroup)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Reverting to the simpler layout for questions.
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_question_student, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val question = questions[position]
        holder.questionTextView.text = question.text

        // Reverting to the original logic: hide or show options based on the user's role.
        if (userRole.trim().equals("teacher", ignoreCase = true)) {
            holder.optionsRadioGroup.visibility = View.GONE
        } else {
            holder.optionsRadioGroup.visibility = View.VISIBLE
            holder.optionsRadioGroup.removeAllViews()
            question.options.forEachIndexed { index, option ->
                val radioButton = RadioButton(holder.itemView.context).apply {
                    text = option
                    id = View.generateViewId()
                }
                holder.optionsRadioGroup.addView(radioButton)
            }
            holder.optionsRadioGroup.setOnCheckedChangeListener { _, checkedId ->
                val selectedRadioButton = holder.itemView.findViewById<RadioButton>(checkedId)
                val selectedIndex = holder.optionsRadioGroup.indexOfChild(selectedRadioButton)
                if (selectedIndex != -1) {
                    studentAnswers[position] = selectedIndex
                }
            }
        }
    }

    override fun getItemCount() = questions.size
}
