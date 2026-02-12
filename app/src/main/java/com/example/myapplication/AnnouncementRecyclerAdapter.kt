package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.Announcement
import com.example.myapplication.data.Comment
import com.example.myapplication.data.UserDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

interface CommentInteractionListener {
    fun onAttachFileClicked(announcementId: Int)
}

data class PendingAttachment(
    val uri: Uri,
    val name: String?,
    val type: String?
)

class AnnouncementRecyclerAdapter(
    private var announcements: List<Announcement>,
    private val currentUserName: String,
    private val userDatabase: UserDatabase,
    private val lifecycleScope: CoroutineScope,
    private val listener: CommentInteractionListener? = null
) : RecyclerView.Adapter<AnnouncementRecyclerAdapter.ViewHolder>() {

    private val pendingAttachments = mutableMapOf<Int, PendingAttachment>()

    fun setPendingAttachment(announcementId: Int, uri: Uri, name: String?, type: String?) {
        pendingAttachments[announcementId] = PendingAttachment(uri, name, type)
        val position = announcements.indexOfFirst { it.id == announcementId }
        if (position != -1) {
            notifyItemChanged(position)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_announcement, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val announcement = announcements[position]
        holder.authorTextView.text = announcement.authorName
        holder.timestampTextView.text = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault()).format(Date(announcement.timestamp))
        holder.contentTextView.text = announcement.content

        if (announcement.attachmentUri != null) {
            holder.attachmentLayout.visibility = View.VISIBLE
            holder.attachmentNameTextView.text = announcement.attachmentName ?: "Attached File"

            holder.attachmentLayout.setOnClickListener {
                val uriString = announcement.attachmentUri
                if (uriString.isNullOrEmpty()) return@setOnClickListener
                try {
                    val intent = Intent(Intent.ACTION_VIEW)
                    val uri = Uri.parse(uriString)
                    if (!announcement.attachmentType.isNullOrEmpty()) {
                        intent.setDataAndType(uri, announcement.attachmentType)
                    } else {
                        intent.data = uri
                    }
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
                    holder.itemView.context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(holder.itemView.context, "Cannot open file", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            holder.attachmentLayout.visibility = View.GONE
        }

        // Comments section
        val commentAdapter = CommentAdapter(emptyList())
        holder.commentsRecyclerView.layoutManager = LinearLayoutManager(holder.itemView.context)
        holder.commentsRecyclerView.adapter = commentAdapter

        holder.commentCountJob?.cancel()
        holder.commentCountJob = lifecycleScope.launch {
            userDatabase.commentDao().getCommentsByAnnouncement(announcement.id).collect { comments ->
                holder.commentsCountTextView.text = "${comments.size} Class comments"
                commentAdapter.updateComments(comments)

                if (comments.isNotEmpty()) {
                    holder.commentsRecyclerView.visibility = View.VISIBLE
                } else {
                    holder.commentsRecyclerView.visibility = View.GONE
                }
            }
        }

        // Pending Attachment Logic
        val pendingAttachment = pendingAttachments[announcement.id]
        if (pendingAttachment != null) {
            holder.pendingCommentAttachmentLayout.visibility = View.VISIBLE
            holder.tvPendingCommentAttachmentName.text = pendingAttachment.name ?: "File"
        } else {
            holder.pendingCommentAttachmentLayout.visibility = View.GONE
        }

        holder.btnRemovePendingAttachment.setOnClickListener {
            pendingAttachments.remove(announcement.id)
            notifyItemChanged(position)
        }


        holder.btnPostComment.setOnClickListener {
            val commentText = holder.addCommentEditText.text.toString()
            val attachment = pendingAttachments[announcement.id]
            
            if (commentText.isNotBlank() || attachment != null) {
                lifecycleScope.launch {
                    val newComment = Comment(
                        announcementId = announcement.id,
                        authorName = currentUserName,
                        content = commentText,
                        timestamp = System.currentTimeMillis(),
                    )
                    userDatabase.commentDao().insert(newComment)
                    
                    holder.addCommentEditText.text.clear()
                    pendingAttachments.remove(announcement.id)
                    notifyItemChanged(position)
                }
            } else {
                Toast.makeText(holder.itemView.context, "Enter a comment or attach a file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount() = announcements.size

    fun updateList(newList: List<Announcement>) {
        announcements = newList
        notifyDataSetChanged()
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val authorTextView: TextView = itemView.findViewById(R.id.authorTextView)
        val timestampTextView: TextView = itemView.findViewById(R.id.timestampTextView)
        val contentTextView: TextView = itemView.findViewById(R.id.contentTextView)
        val attachmentLayout: LinearLayout = itemView.findViewById(R.id.attachmentLayout)
        val attachmentNameTextView: TextView = itemView.findViewById(R.id.attachmentNameTextView)
        val commentsCountTextView: TextView = itemView.findViewById(R.id.commentsCountTextView)
        val commentsRecyclerView: RecyclerView = itemView.findViewById(R.id.commentsRecyclerView)
        val addCommentEditText: EditText = itemView.findViewById(R.id.addCommentEditText)
        val btnPostComment: ImageButton = itemView.findViewById(R.id.btnPostComment)
        val pendingCommentAttachmentLayout: LinearLayout = itemView.findViewById(R.id.pendingCommentAttachmentLayout)
        val tvPendingCommentAttachmentName: TextView = itemView.findViewById(R.id.tvPendingCommentAttachmentName)
        val btnRemovePendingAttachment: ImageView = itemView.findViewById(R.id.btnRemovePendingAttachment)
        var commentCountJob: Job? = null
    }
}
