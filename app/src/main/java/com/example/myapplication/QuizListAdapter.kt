package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QuizListAdapter(private var quizzes: List<Quiz>, private val onQuizClicked: (Quiz) -> Unit) : RecyclerView.Adapter<QuizListAdapter.QuizViewHolder>() {

    fun updateList(newQuizzes: List<Quiz>) {
        quizzes = newQuizzes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        return QuizViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.quiz_list_item, parent, false))
    }

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        holder.bind(quizzes[position])
    }

    override fun getItemCount() = quizzes.size

    inner class QuizViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val quizTitleTextView: TextView = itemView.findViewById(R.id.quizTitleTextView)

        fun bind(quiz: Quiz) {
            quizTitleTextView.text = quiz.title
            itemView.setOnClickListener { onQuizClicked(quiz) }
        }
    }
}
