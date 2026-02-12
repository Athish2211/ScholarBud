package com.example.insideclassroom.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.AnnouncementRecyclerAdapter
import com.example.myapplication.R
import com.example.myapplication.data.Announcement
import com.example.myapplication.data.UserDatabase
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class AnnouncementsFragment : Fragment() {
    private lateinit var userDatabase: UserDatabase
    private var classroomId: String? = null
    private var currentUserName: String = ""
    private var userRole: String = ""
    private var selectedFileUri: Uri? = null
    private var selectedFileType: String? = null
    private var tvSelectedFileName: TextView? = null

    private val filePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedFileUri = uri
                selectedFileType = requireContext().contentResolver.getType(uri)
                
                try {
                    val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    requireContext().contentResolver.takePersistableUriPermission(uri, takeFlags)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val displayName = it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                        tvSelectedFileName?.text = displayName
                        tvSelectedFileName?.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_announcementsfragment, container, false)

        classroomId = arguments?.getString("classroomId")
        currentUserName = arguments?.getString("USER_NAME") ?: ""
        userRole = arguments?.getString("USER_ROLE") ?: ""

        userDatabase = UserDatabase.getDatabase(requireContext())
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val adapter = AnnouncementRecyclerAdapter(emptyList(), currentUserName, userDatabase, lifecycleScope)
        recyclerView.adapter = adapter

        val inputContainer = view.findViewById<LinearLayout>(R.id.inputContainer)
        if (userRole.trim().equals("teacher", ignoreCase = true)) {
            inputContainer.visibility = View.VISIBLE
            inputContainer.setOnClickListener {
                showAddAnnouncementDialog()
            }
        } else {
            inputContainer.visibility = View.GONE
        }

        lifecycleScope.launch {
            if (classroomId != null) {
                try {
                    val idInt = classroomId!!.toInt()
                    userDatabase.announcementDao().getAnnouncementsByClassroom(idInt).collect { list ->
                        adapter.updateList(list)
                    }
                } catch (e: NumberFormatException) {
                    e.printStackTrace()
                }
            }
        }

        return view
    }

    private fun showAddAnnouncementDialog() {
        selectedFileUri = null // Reset URI when dialog is shown
        selectedFileType = null
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_announcement, null)
        val announcementEditText = dialogView.findViewById<EditText>(R.id.announcementEditText)
        val btnAttachFile = dialogView.findViewById<ImageButton>(R.id.btnAttachFile)
        tvSelectedFileName = dialogView.findViewById(R.id.tvSelectedFileName)
        val btnPost = dialogView.findViewById<MaterialButton>(R.id.btnPost)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        btnAttachFile.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            filePickerLauncher.launch(intent)
        }

        btnPost.setOnClickListener {
            val announcementText = announcementEditText.text.toString()
            if (announcementText.isNotBlank() || selectedFileUri != null) {
                lifecycleScope.launch {
                    val newAnnouncement = Announcement(
                        classroomId = classroomId?.toInt() ?: 0,
                        authorName = currentUserName,
                        content = announcementText,
                        timestamp = System.currentTimeMillis(),
                        attachmentUri = selectedFileUri?.toString(),
                        attachmentName = getFileName(selectedFileUri),
                        attachmentType = selectedFileType
                    )
                    userDatabase.announcementDao().insert(newAnnouncement)
                    dialog.dismiss()
                }
            }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun getFileName(uri: Uri?): String? {
        if (uri == null) return null
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    result = it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != -1 && cut != null) {
                result = result?.substring(cut + 1)
            }
        }
        return result
    }

    companion object {
        fun newInstance(classroomId: String, userRole: String, userName: String): AnnouncementsFragment {
            val fragment = AnnouncementsFragment()
            val args = Bundle()
            args.putString("classroomId", classroomId)
            args.putString("USER_ROLE", userRole)
            args.putString("USER_NAME", userName)
            fragment.arguments = args
            return fragment
        }
    }
}
