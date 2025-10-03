package com.wastatussaver.app.fragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.wastatussaver.app.R
import com.wastatussaver.app.activities.ReelsActivity
import com.wastatussaver.app.adapters.recyclerview.CategoryAdapter
import com.wastatussaver.app.adapters.recyclerview.StatusGridAdapter
import com.wastatussaver.app.model.Category
import com.wastatussaver.app.model.StatusItem

class UploadFragment : Fragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_upload, container, false)

        val rvCategories = view.findViewById<RecyclerView>(R.id.rvCategories)
        rvCategories.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvCategories.adapter = CategoryAdapter(getDummyCategories())

        val rvStatuses = view.findViewById<RecyclerView>(R.id.rvStatuses)
        rvStatuses.layoutManager = GridLayoutManager(requireContext(), 2)

// Pass the click listener lambda
        rvStatuses.adapter = StatusGridAdapter(getDummyStatuses()) { item, position ->
            // Open ReelsActivity on click
            val intent = Intent(requireContext(), ReelsActivity::class.java)
            intent.putExtra("start_position", position) // start from clicked item
            /*intent.putStringArrayListExtra(
                "video_list",
                ArrayList(getDummyStatuses().map { it.videoUrl }) // all videos
            )*/
            startActivity(intent)
        }

        return view
    }

    private fun getDummyCategories() = listOf(
        Category("#navaratri", R.drawable.ic_launcher_foreground),
        Category("#mahadev", R.drawable.ic_launcher_foreground),
        Category("#navaratri", R.drawable.ic_launcher_foreground),
        Category("#mahadev", R.drawable.ic_launcher_foreground),
        Category("#navaratri", R.drawable.ic_launcher_foreground),
        Category("#mahadev", R.drawable.ic_launcher_foreground),
        Category("#navaratri", R.drawable.ic_launcher_foreground),
        Category("#mahadev", R.drawable.ic_launcher_foreground)

    )

    private fun getDummyStatuses() = listOf(
        StatusItem(R.drawable.image1, R.drawable.profile_avatar, 813),
        StatusItem(R.drawable.image2, R.drawable.profile_avatar, 418),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 813),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 418),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 813),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 418),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 813),
        StatusItem(R.drawable.image1, R.drawable.profile_avatar, 813),
        StatusItem(R.drawable.image2, R.drawable.profile_avatar, 418),
        StatusItem(R.drawable.image1, R.drawable.profile_avatar, 813),
        StatusItem(R.drawable.image2, R.drawable.profile_avatar, 418),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 418),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 813),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 418),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 813),
        StatusItem(R.drawable.ic_launcher_foreground, R.drawable.profile_avatar, 418),
    )
}