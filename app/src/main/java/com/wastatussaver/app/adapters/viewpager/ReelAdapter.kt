package com.wastatussaver.app.adapters.viewpager

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.PlayerView
import com.wastatussaver.app.R

class ReelAdapter(
    private val reels: List<String>,           // list of video URLs
    private val onVideoStart: () -> Unit,      // callback when video starts loading
    private val onVideoReady: () -> Unit       // callback when video is ready
) : RecyclerView.Adapter<ReelAdapter.ReelViewHolder>() {

    inner class ReelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val playerView: PlayerView = itemView.findViewById(R.id.playerView)
        var player: ExoPlayer? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReelViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reel, parent, false)
        return ReelViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReelViewHolder, position: Int) {
        val context = holder.itemView.context
        val url = reels[position]

        // Show loading dialog when video starts preparing
        onVideoStart()

        // Initialize ExoPlayer for this reel
        holder.player = ExoPlayer.Builder(context).build().also { exoPlayer ->
            holder.playerView.player = exoPlayer

            val mediaItem = MediaItem.fromUri(url)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.repeatMode = Player.REPEAT_MODE_ONE

            // Listen for player state changes
            exoPlayer.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_READY) {
                        // Video is ready → hide loading dialog
                        onVideoReady()
                    }
                }
            })

            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    override fun getItemCount() = reels.size

    override fun onViewRecycled(holder: ReelViewHolder) {
        super.onViewRecycled(holder)
        holder.player?.release()  // release player when not visible
        holder.player = null
    }
}
