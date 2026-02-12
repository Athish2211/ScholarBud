package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.Announcement
import java.text.SimpleDateFormat
import java.util.*

class AnnouncementAdapter(private var list: List<Announcement>) : RecyclerView.Adapter<AnnouncementAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val authorTextView: TextView = itemView.findViewById(R.id.authorTextView)
        val timestampTextView: TextView = itemView.findViewById(R.id.timestampTextView)
        val contentTextView: TextView = itemView.findViewById(R.id.contentTextView)
        val attachmentLayout: LinearLayout = itemView.findViewById(R.id.attachmentLayout)
        val attachmentNameTextView: TextView = itemView.findViewById(R.id.attachmentNameTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_announcement, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.authorTextView.text = item.authorName
        holder.timestampTextView.text = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault()).format(Date(item.timestamp))
        holder.contentTextView.text = item.content

        if (item.attachmentUri != null) {
            holder.attachmentLayout.visibility = View.VISIBLE
            holder.attachmentNameTextView.text = item.attachmentName ?: "Attached File"

            holder.attachmentLayout.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse(item.attachmentUri)
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                holder.itemView.context.startActivity(intent)
            }
        } else {
            holder.attachmentLayout.visibility = View.GONE
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Announcement>){
        list = newList
        notifyDataSetChanged()
    }
}
