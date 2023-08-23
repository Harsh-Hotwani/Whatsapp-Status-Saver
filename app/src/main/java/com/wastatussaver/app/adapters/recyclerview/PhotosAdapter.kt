package com.wastatussaver.app.adapters.recyclerview

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.wastatussaver.app.databinding.AdapterStatusBinding
import com.wastatussaver.app.listeners.FileClickListener
import com.wastatussaver.app.utils.PATTERN_URI_SCHEME
import java.io.File

class PhotosAdapter(private val context: Context, private val images: ArrayList<String>, private val fileClickListener: FileClickListener) :
    RecyclerView.Adapter<BlankViewHolder>() {
    private lateinit var binding: AdapterStatusBinding

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BlankViewHolder {
        binding = AdapterStatusBinding.inflate(LayoutInflater.from(context))
        return BlankViewHolder(binding.root)
    }

    override fun onBindViewHolder(holder: BlankViewHolder, position: Int) {
        val path = images[position]
        if (path.contains(PATTERN_URI_SCHEME)) {
            Glide.with(context)
                .load(Uri.parse(path))
                .into(binding.statusPic)
        }else{
            Glide.with(context)
                .load(File(path))
                .into(binding.statusPic)
        }
        binding.videoIcon.visibility = View.GONE
        binding.root.setOnClickListener{
            fileClickListener.fileClicked(path)
        }
    }

    override fun getItemCount(): Int {
        return images.size
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }
}