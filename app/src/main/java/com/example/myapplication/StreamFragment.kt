package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.Announcement
import com.example.myapplication.data.UserDatabase
import java.util.Date

class StreamFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AnnouncementRecyclerAdapter
    private val announcements = mutableListOf<Announcement>()

    private lateinit var btnAddComment: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_stream, container, false)

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)

        // Correctly initialize the adapter with all its required parameters
        val userDatabase = UserDatabase.getDatabase(requireContext())
        adapter = AnnouncementRecyclerAdapter(announcements, "", userDatabase, lifecycleScope)
        recyclerView.adapter = adapter

        // Sample data using the correct data.Announcement class
        val sampleAnnouncements = listOf(
            Announcement(
                classroomId = 1,
                authorName = "Shazia P A",
                timestamp = Date().time,
                content = "Unit 5 QB",
                attachmentName = "SDM_UNIT_5_COMBINATORICS.pdf",
                attachmentUri = null // Assuming no real URI for sample data
            ),
            Announcement(
                classroomId = 1,
                authorName = "Shazia P A",
                timestamp = Date().time - 86400000, // 1 day ago
                content = "Test info...",
                attachmentName = null,
                attachmentUri = null
            )
        )

        adapter.updateList(sampleAnnouncements)

        btnAddComment = view.findViewById(R.id.btnAddComment)
        btnAddComment.setOnClickListener {
            Toast.makeText(requireContext(), "Add class comment clicked", Toast.LENGTH_SHORT).show()
        }

        return view
    }
}
