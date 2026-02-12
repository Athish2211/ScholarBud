package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.Classroom
import com.example.myapplication.data.StudentClassroomCrossRef
import com.example.myapplication.data.UserDatabase
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.launch

class HomePage : AppCompatActivity() {

    // --- UI Components ---
    private lateinit var classesRecyclerView: RecyclerView
    private lateinit var fabAddClass: ShapeableImageView
    private lateinit var toolbar: MaterialToolbar

    // --- Data and Adapters ---
    private lateinit var userDatabase: UserDatabase
    private lateinit var classroomAdapter: ClassroomAdapter
    private var userRole: String = "student"
    private var userName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_page)

        // --- Initialization ---
        userDatabase = UserDatabase.getDatabase(this)
        toolbar = findViewById(R.id.toolbar)
        fabAddClass = findViewById(R.id.fabAddClass)
        classesRecyclerView = findViewById(R.id.classesRecyclerView) // Corrected ID

        setSupportActionBar(toolbar)

        // --- Get User Info ---
        userRole = intent.getStringExtra("USER_ROLE") ?: getSharedPreferences("user_prefs", MODE_PRIVATE).getString("USER_ROLE", "student")!!
        userName = intent.getStringExtra("USER_NAME") ?: ""

        // --- Setup RecyclerView ---
        setupRecyclerView()
        loadClassCards()

        // --- FAB Click Listener ---
        fabAddClass.setOnClickListener { showAddOptionsDialog() }
    }

    private fun setupRecyclerView() {
        classroomAdapter = ClassroomAdapter(
            userRole = userRole,
            currentUserName = userName,
            onItemClicked = { classroom -> navigateToClassroom(classroom) },
            onDeleteItemClicked = { classroom -> showDeleteClassDialog(classroom) }
        )
        classesRecyclerView.layoutManager = LinearLayoutManager(this)
        classesRecyclerView.adapter = classroomAdapter
    }

    private fun loadClassCards() {
        lifecycleScope.launch {
            val classrooms = if (userRole.trim().lowercase() == "teacher") {
                userDatabase.classroomDao().getClassroomsByCreator(userName)
            } else {
                val student = userDatabase.studentDao().getStudentByUsername(userName)
                if (student != null) {
                    val classroomIds = userDatabase.studentClassroomDao().getClassroomIdsForStudent(student.id)
                    if (classroomIds.isNotEmpty()) {
                        userDatabase.classroomDao().getClassroomsByIds(classroomIds)
                    } else { emptyList() }
                } else { emptyList() }
            }
            classroomAdapter.updateClassrooms(classrooms)
        }
    }

    // --- Navigation ---
    private fun navigateToClassroom(classroom: Classroom) {
        val intent = Intent(this, com.example.myapplication.InsideClassroomBridgeActivity::class.java)
        intent.putExtra("classroomId", classroom.id.toString())
        intent.putExtra("classroomName", classroom.className)
        intent.putExtra("USER_ROLE", userRole)
        intent.putExtra("USER_NAME", userName)
        startActivity(intent)
    }

    // --- Dialogs ---
    private fun showAddOptionsDialog() {
        if (userRole.trim().lowercase() == "teacher") {
            showAddClassDialog()
        } else {
            showJoinClassDialog()
        }
    }

    private fun showJoinClassDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_join_class, null)
        val etClassCode = dialogView.findViewById<EditText>(R.id.etClassCode)
        val btnJoin = dialogView.findViewById<MaterialButton>(R.id.btnJoin)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnJoin.setOnClickListener {
            val code = etClassCode.text.toString().trim()
            if (code.isNotEmpty()) {
                joinClass(code)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Please enter a class code", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun joinClass(code: String) {
        lifecycleScope.launch {
            val classToJoin = userDatabase.classroomDao().getClassroomByCode(code)
            if (classToJoin == null) {
                Toast.makeText(this@HomePage, "Invalid class code", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val student = userDatabase.studentDao().getStudentByUsername(userName)
            if (student == null) {
                Toast.makeText(this@HomePage, "Student user not found", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val existingCrossRef = userDatabase.studentClassroomDao().getStudentClassroomCrossRef(student.id, classToJoin.id)
            if (existingCrossRef == null) {
                userDatabase.studentClassroomDao().insert(StudentClassroomCrossRef(student.id, classToJoin.id))
                loadClassCards() // Reload the list to show the new class
                Toast.makeText(this@HomePage, "Successfully joined ${classToJoin.className}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@HomePage, "You have already joined this class", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showAddClassDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_class, null)
        val etClassName = dialogView.findViewById<EditText>(R.id.etClassName)
        val etSection = dialogView.findViewById<EditText>(R.id.etSection)
        val etSubject = dialogView.findViewById<EditText>(R.id.etSubject)
        val btnCreate = dialogView.findViewById<MaterialButton>(R.id.btnCreate)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Add New Class")
            .setView(dialogView)
            .create()

        btnCreate.setOnClickListener {
            val className = etClassName.text.toString().trim()
            val section = etSection.text.toString().trim()
            val subject = etSubject.text.toString().trim()

            if (className.isNotEmpty() && section.isNotEmpty() && subject.isNotEmpty()) {
                lifecycleScope.launch {
                    val newClass = Classroom(
                        className = className, section = section, subject = subject,
                        code = generateClassCode(), creatorId = userName
                    )
                    userDatabase.classroomDao().insert(newClass)
                    loadClassCards()
                    Toast.makeText(this@HomePage, "New class added successfully", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            } else {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showDeleteClassDialog(classroom: Classroom) {
        AlertDialog.Builder(this)
            .setTitle("Delete Class")
            .setMessage("Are you sure you want to delete this class?")
            .setPositiveButton("Yes") { _, _ ->
                lifecycleScope.launch {
                    userDatabase.classroomDao().delete(classroom)
                    loadClassCards() // Reload the list
                    Toast.makeText(this@HomePage, "Class deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    // --- Menu ---
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.home_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                showLogoutDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ -> logout() }
            .setNegativeButton("No", null)
            .show()
    }

    private fun logout() {
        getSharedPreferences("user_prefs", MODE_PRIVATE).edit().clear().apply()
        val intent = Intent(this, Login::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // --- Helpers ---
    private fun generateClassCode(): String {
        val allowedChars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        return (1..6).map { allowedChars.random() }.joinToString("")
    }
}

class ClassroomAdapter(
    private val userRole: String,
    private val currentUserName: String,
    private val onItemClicked: (Classroom) -> Unit,
    private val onDeleteItemClicked: (Classroom) -> Unit
) : RecyclerView.Adapter<ClassroomAdapter.ClassroomViewHolder>() {

    private var classrooms = listOf<Classroom>()

    fun updateClassrooms(newClassrooms: List<Classroom>) {
        this.classrooms = newClassrooms
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassroomViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_class_card, parent, false)
        return ClassroomViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClassroomViewHolder, position: Int) {
        val classroom = classrooms[position]
        holder.bind(classroom, userRole, currentUserName, onItemClicked, onDeleteItemClicked)
    }

    override fun getItemCount() = classrooms.size

    class ClassroomViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val className: TextView = itemView.findViewById(R.id.tvClassName)
        private val section: TextView = itemView.findViewById(R.id.tvSection)
        private val subject: TextView = itemView.findViewById(R.id.tvSubject)
        private val classCode: TextView = itemView.findViewById(R.id.tvClassCode)
        private val menuIcon: ImageView = itemView.findViewById(R.id.menuIcon)

        fun bind(
            item: Classroom,
            userRole: String,
            currentUserName: String,
            onItemClicked: (Classroom) -> Unit,
            onDeleteItemClicked: (Classroom) -> Unit
        ) {
            className.text = item.className
            section.text = item.section
            subject.text = item.subject

            val isOwner = userRole.trim().lowercase() == "teacher" && item.creatorId == currentUserName

            if (isOwner) {
                classCode.visibility = View.VISIBLE
                classCode.text = "Code: ${item.code}"
                menuIcon.visibility = View.VISIBLE
            } else {
                classCode.visibility = View.GONE
                menuIcon.visibility = View.GONE
            }

            menuIcon.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)
                popup.menuInflater.inflate(R.menu.item_menu, popup.menu)
                popup.setOnMenuItemClickListener { menuItem ->
                    if (menuItem.itemId == R.id.action_delete) {
                        onDeleteItemClicked(item)
                        true
                    } else false
                }
                popup.show()
            }

            itemView.setOnClickListener { onItemClicked(item) }
        }
    }
}