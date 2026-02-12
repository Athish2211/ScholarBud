package com.example.insideclassroom.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.Student
import com.example.myapplication.data.UserDatabase
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class PeopleFragment : Fragment() {
    private lateinit var userDatabase: UserDatabase
    private var classroomId: String? = null
    private var userRole: String = "student"
    private lateinit var adapter: PeopleRecyclerAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_peoplefragment, container, false)

        classroomId = arguments?.getString("classroomId")
        userRole = arguments?.getString("USER_ROLE") ?: "student"

        userDatabase = UserDatabase.getDatabase(requireContext())

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvPeople)
        recyclerView.layoutManager = LinearLayoutManager(context)

        adapter = PeopleRecyclerAdapter(
            list = emptyList(),
            userRole = userRole,
            onRemoveClicked = { student -> showRemoveStudentDialog(student) }
        )
        recyclerView.adapter = adapter

        // The "Add People" button is now hidden for all users.
        val inviteFab = view.findViewById<FloatingActionButton>(R.id.inviteFab)
        inviteFab.visibility = View.GONE

        loadStudents()

        return view
    }

    private fun loadStudents() {
        lifecycleScope.launch {
            if (classroomId != null) {
                try {
                    val idInt = classroomId!!.toInt()
                    val students = userDatabase.studentClassroomDao().getStudentsByClassroom(idInt)
                    adapter.updateList(students)
                } catch (e: NumberFormatException) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun showRemoveStudentDialog(student: Student) {
        AlertDialog.Builder(requireContext())
            .setTitle("Remove Student")
            .setMessage("Are you sure you want to remove ${student.username} from the class?")
            .setPositiveButton("Remove") { _, _ ->
                lifecycleScope.launch {
                    userDatabase.studentClassroomDao().removeStudentFromClassroom(student.id, classroomId!!.toInt())
                    loadStudents()
                    Toast.makeText(context, "Student removed", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    companion object {
        fun newInstance(classroomId: String, userRole: String): PeopleFragment {
            val fragment = PeopleFragment()
            val args = Bundle()
            args.putString("classroomId", classroomId)
            args.putString("USER_ROLE", userRole)
            fragment.arguments = args
            return fragment
        }
    }
}

class PeopleRecyclerAdapter(
    private var list: List<Student>,
    private val userRole: String,
    private val onRemoveClicked: (Student) -> Unit
) : RecyclerView.Adapter<PeopleRecyclerAdapter.ViewHolder>() {

    fun updateList(newList: List<Student>) {
        list = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textStudentName: TextView = itemView.findViewById(R.id.textStudentName)
        val buttonRemove: MaterialButton = itemView.findViewById(R.id.buttonRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_person_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val student = list[position]
        holder.textStudentName.text = student.username

        if (userRole.equals("teacher", ignoreCase = true)) {
            holder.buttonRemove.visibility = View.VISIBLE
            holder.buttonRemove.setOnClickListener { onRemoveClicked(student) }
        } else {
            holder.buttonRemove.visibility = View.GONE
        }
    }

    override fun getItemCount() = list.size
}
