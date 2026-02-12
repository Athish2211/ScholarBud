package com.example.insideclassroom

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.insideclassroom.ui.AnnouncementsFragment
import com.example.insideclassroom.ui.MaterialsFragment
import com.example.insideclassroom.ui.PeopleFragment
import com.example.insideclassroom.ui.QuizFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.myapplication.R

class MainActivity : AppCompatActivity() {
    private var classroomId: String = ""
    private var userRole: String = "student"
    private var userName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inside_classroom)

        // --- Get Intent Extras ---
        classroomId = intent.getStringExtra("classroomId") ?: ""
        userRole = intent.getStringExtra("USER_ROLE") ?: "student"
        userName = intent.getStringExtra("USER_NAME") ?: ""

        val nav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Disable icon tinting to show original JPEG/PNG images
        nav.itemIconTintList = null

        nav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.announcementsFragment -> {
                    open(AnnouncementsFragment.newInstance(classroomId, userRole, userName)); true
                }
                R.id.materialsFragment -> {
                    open(MaterialsFragment.newInstance(classroomId, userRole, userName)); true
                }
                R.id.peopleFragment -> {
                    open(PeopleFragment.newInstance(classroomId, userRole)); true
                }
                R.id.quizFragment -> {
                    val fragment = QuizFragment()
                    val args = Bundle()
                    args.putString("classroomId", classroomId)
                    args.putString("USER_ROLE", userRole)
                    args.putString("USER_NAME", userName)
                    fragment.arguments = args
                    open(fragment)
                    true
                }
                else -> false
            }
        }

        // Set the default selected item if the activity is newly created
        if (savedInstanceState == null) {
            nav.selectedItemId = R.id.announcementsFragment
        }
    }

    private fun open(f: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.fragment_container, f).commit()
    }
}
