package com.example.insideclassroom.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.util.Log
import android.widget.FrameLayout

/**
 * QuizFragment - simple fragment that immediately launches the app's QuizSelectionActivity,
 * forwarding classroomId so quizzes are class-specific. If QuizSelectionActivity is not found,
 * it shows a placeholder view.
 */
class QuizFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val classroomId = arguments?.getString("classroomId") ?: activity?.intent?.getStringExtra("classroomId")
        Log.d("APP_QUIZ", "QuizFragment started; classroomId=$classroomId")

        // Try to launch the existing QuizSelectionActivity in the main app package
        return try {
            val ctx = requireContext()
            val intent = Intent(ctx, Class.forName("com.example.myapplication.QuizSelectionActivity"))
            intent.putExtra("classroomId", classroomId)
            // forward extras from the activity if present
            activity?.intent?.extras?.let { intent.putExtras(it) }
            startActivity(intent)
            // return an empty placeholder while the activity opens
            val v = FrameLayout(ctx)
            v.layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            v
        } catch (e: Exception) {
            e.printStackTrace()
            // fallback view if QuizSelectionActivity class not found
            val v = FrameLayout(requireContext())
            v.layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            v
        }
    }
}
