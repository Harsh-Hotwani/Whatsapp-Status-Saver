package com.wastatussaver.app.activities

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.wastatussaver.app.R
import com.wastatussaver.app.adapters.viewpager.ReelAdapter
import com.wastatussaver.app.common.ProgressDialogUtil

class ReelsActivity : AppCompatActivity() {
    private val videoList = listOf(
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reels)

        val viewPager = findViewById<ViewPager2>(R.id.viewPagerReels)

        // Initialize Lottie ProgressDialog
        ProgressDialogUtil.LoadingDialog(this)

        val startPosition = intent.getIntExtra("start_position", 0)
        val safePosition = startPosition.coerceIn(0, videoList.size - 1)

        // Setup adapter with callbacks
        viewPager.adapter = ReelAdapter(
            videoList,
            onVideoStart = { ProgressDialogUtil.show() },
            onVideoReady = { ProgressDialogUtil.hide() }
        )

        viewPager.setCurrentItem(safePosition, false)
        viewPager.orientation = ViewPager2.ORIENTATION_VERTICAL
    }
}
