package com.sanatanidevs.whatsappstatussaver.adapters.recyclerview

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.text.Html
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.sanatanidevs.whatsappstatussaver.R
import com.sanatanidevs.whatsappstatussaver.databinding.AdapterTextArtBinding


class TextArtAdapter(
    private val context: Context,
    private val styledText: ArrayList<String>) :
    RecyclerView.Adapter<BlankViewHolder>() {
    private lateinit var binding: AdapterTextArtBinding

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BlankViewHolder {
        binding = AdapterTextArtBinding.inflate(LayoutInflater.from(context))
        return BlankViewHolder(binding.root)
    }

    override fun onBindViewHolder(
        holder: BlankViewHolder,
        position: Int
    ) {
        val text = styledText[holder.adapterPosition]
        binding.stylishText.text = Html.fromHtml(text)
        binding.copy.setOnClickListener {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("", text))
            Toast.makeText(context, R.string.toast_text_text_copied_to_clipboard, Toast.LENGTH_LONG).show()
        }
        binding.share.setOnClickListener {
            val i = Intent(Intent.ACTION_SEND)
            i.type = "text/plain"
            i.putExtra(Intent.EXTRA_TEXT, text)
            context.startActivity(i)
        }
    }

    override fun getItemCount(): Int {
        return styledText.size
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }


}