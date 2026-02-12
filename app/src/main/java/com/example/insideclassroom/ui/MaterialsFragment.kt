package com.example.insideclassroom.ui

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.Announcement
import com.example.myapplication.data.UserDatabase
import kotlinx.coroutines.launch

class MaterialsFragment : Fragment() {
    private lateinit var userDatabase: UserDatabase
    private var classroomId: String? = null
    private lateinit var adapter: MaterialsRecyclerAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_materialsfragment, container, false)

        classroomId = arguments?.getString("classroomId")
        val userRole = arguments?.getString("USER_ROLE") ?: "student"
        val currentUserName = arguments?.getString("USER_NAME") ?: ""

        userDatabase = UserDatabase.getDatabase(requireContext())

        val recyclerView = view.findViewById<RecyclerView>(R.id.materialsRecyclerView)
        val tvNoMaterials = view.findViewById<TextView>(R.id.tvNoMaterials)

        recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = MaterialsRecyclerAdapter(
            list = emptyList(),
            currentUserName = currentUserName,
            userRole = userRole,
            onDeleteClicked = { material -> showDeleteConfirmationDialog(material) }
        )
        recyclerView.adapter = adapter

        lifecycleScope.launch {
            if (classroomId != null) {
                try {
                    val idInt = classroomId!!.toInt()
                    userDatabase.announcementDao().getMaterialsByClassroom(idInt).collect { list ->
                        adapter.updateList(list)
                        tvNoMaterials.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                        recyclerView.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
                    }
                } catch (e: NumberFormatException) {
                    tvNoMaterials.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                    e.printStackTrace()
                }
            }
        }

        return view
    }

    private fun showDeleteConfirmationDialog(material: Announcement) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Material")
            .setMessage("Are you sure you want to delete '${material.attachmentName}'?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    userDatabase.announcementDao().delete(material)
                    Toast.makeText(context, "Material deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    companion object {
        fun newInstance(classroomId: String, userRole: String, userName: String): MaterialsFragment {
            val fragment = MaterialsFragment()
            val args = Bundle()
            args.putString("classroomId", classroomId)
            args.putString("USER_ROLE", userRole)
            args.putString("USER_NAME", userName)
            fragment.arguments = args
            return fragment
        }
    }
}

class MaterialsRecyclerAdapter(
    private var list: List<Announcement>,
    private val currentUserName: String,
    private val userRole: String,
    private val onDeleteClicked: (Announcement) -> Unit
) : RecyclerView.Adapter<MaterialsRecyclerAdapter.ViewHolder>() {

    fun updateList(newList: List<Announcement>) {
        list = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textMaterialName: TextView = itemView.findViewById(R.id.textMaterialName)
        val textPostedBy: TextView = itemView.findViewById(R.id.textPostedBy)
        val buttonRemove: ImageButton = itemView.findViewById(R.id.buttonRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_material_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.textMaterialName.text = item.attachmentName ?: "Unknown File"
        holder.textPostedBy.text = "Posted by ${item.authorName}"

        // Only show the remove button if the user is a teacher or the author of the material
        if (userRole.equals("teacher", ignoreCase = true) || currentUserName == item.authorName) {
            holder.buttonRemove.visibility = View.VISIBLE
            holder.buttonRemove.setOnClickListener { onDeleteClicked(item) }
        } else {
            holder.buttonRemove.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            val uriString = item.attachmentUri
            if (uriString.isNullOrEmpty()) {
                Toast.makeText(holder.itemView.context, "No file attached", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            try {
                val intent = Intent(Intent.ACTION_VIEW)
                val uri = Uri.parse(uriString)
                if (!item.attachmentType.isNullOrEmpty()) {
                    intent.setDataAndType(uri, item.attachmentType)
                } else {
                    intent.data = uri
                }
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
                holder.itemView.context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(holder.itemView.context, "Cannot open file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount() = list.size
}
