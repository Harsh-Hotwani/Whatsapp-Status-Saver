package com.wastatussaver.app.adapters.recyclerview

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.wastatussaver.app.R
import com.wastatussaver.app.model.StatusItem

class StatusGridAdapter(
    private val list: List<StatusItem>,
    private val onItemClick: (StatusItem, Int) -> Unit   // callback
) : RecyclerView.Adapter<StatusGridAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val thumb: ImageView = view.findViewById(R.id.ivThumb)
        val profile: ImageView = view.findViewById(R.id.ivProfilePic)
        val count: TextView = view.findViewById(R.id.tvDownloads)
        val downloadBtn: ImageView = view.findViewById(R.id.ivDownload)

        init {
            view.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(list[position], position)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_status, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.thumb.setImageResource(item.thumbnail)
        holder.profile.setImageResource(item.profilePic)
        holder.count.text = item.downloads.toString()
    }

    override fun getItemCount() = list.size
}
