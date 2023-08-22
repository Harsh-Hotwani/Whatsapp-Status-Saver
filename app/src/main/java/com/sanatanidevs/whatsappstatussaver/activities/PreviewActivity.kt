package com.sanatanidevs.whatsappstatussaver.activities

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.MediaController
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.sanatanidevs.whatsappstatussaver.R
import com.sanatanidevs.whatsappstatussaver.databinding.ActivityPreviewBinding
import com.sanatanidevs.whatsappstatussaver.utils.EXTRA_PREVIEW_FILE_PATH
import com.sanatanidevs.whatsappstatussaver.utils.FILE_DATE_FORMAT
import com.sanatanidevs.whatsappstatussaver.utils.FILE_EXTENSION_IMAGE
import com.sanatanidevs.whatsappstatussaver.utils.FILE_EXTENSION_VIDEO
import com.sanatanidevs.whatsappstatussaver.utils.FILE_PROVIDER_AUTHORITY
import com.sanatanidevs.whatsappstatussaver.utils.MIME_TYPE_IMAGE
import com.sanatanidevs.whatsappstatussaver.utils.MIME_TYPE_VIDEO
import com.sanatanidevs.whatsappstatussaver.utils.PATTERN_URI_SCHEME
import com.sanatanidevs.whatsappstatussaver.utils.STATUS_DIRECTORY_NAME
import com.sanatanidevs.whatsappstatussaver.utils.STATUS_FILE_PREFIX
import org.apache.commons.io.IOUtils
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PreviewActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPreviewBinding
    private lateinit var path: String
    private var isVideo = false
    private var isUri = false
    private val onBackPressedCallback: OnBackPressedCallback =
        object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                startActivity(Intent(this@PreviewActivity, MainActivity::class.java))
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.appToolbar)
        path = intent.getStringExtra(EXTRA_PREVIEW_FILE_PATH) ?: ""
        isVideo = path.endsWith(FILE_EXTENSION_VIDEO)
        isUri = path.contains(PATTERN_URI_SCHEME)
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
        binding.run {
            appToolbar.setNavigationOnClickListener {
                startActivity(Intent(this@PreviewActivity, MainActivity::class.java))
                finish()
            }
            if (path.isNotBlank()) {
                if (isUri) {
                    if (isVideo) {
                        videoViewContainer.visibility = View.VISIBLE
                        imageView.visibility = View.GONE
                        videoView.setVideoURI(Uri.parse(path))
                        val mediaController = MediaController(this@PreviewActivity)
                        mediaController.setAnchorView(videoView)
                        mediaController.setMediaPlayer(videoView)
                        videoView.setMediaController(mediaController)
                        videoView.start()
                        videoView.setOnCompletionListener {
                            videoView.setVideoURI(Uri.parse(path))
                            mediaController.setAnchorView(videoView)
                            mediaController.setMediaPlayer(videoView)
                            videoView.setMediaController(mediaController)
                            videoView.start()
                        }
                    } else {
                        videoViewContainer.visibility = View.GONE
                        imageView.visibility = View.VISIBLE
                        Glide.with(this@PreviewActivity)
                            .load(Uri.parse(path))
                            .into(imageView)
                    }
                } else {
                    if (isVideo) {
                        videoViewContainer.visibility = View.VISIBLE
                        imageView.visibility = View.GONE
                        videoView.setVideoPath(path)
                        val mediaController = MediaController(this@PreviewActivity)
                        mediaController.setAnchorView(videoView)
                        mediaController.setMediaPlayer(videoView)
                        videoView.setMediaController(mediaController)
                        videoView.start()
                        videoView.setOnCompletionListener {
                            videoView.setVideoPath(path)
                            mediaController.setAnchorView(videoView)
                            mediaController.setMediaPlayer(videoView)
                            videoView.setMediaController(mediaController)
                            videoView.start()
                        }
                    } else {
                        videoViewContainer.visibility = View.GONE
                        imageView.visibility = View.VISIBLE
                        Glide.with(this@PreviewActivity)
                            .load(File(path))
                            .into(imageView)
                    }
                }
            }
            saveButton.setOnClickListener {
                val inputStream = if (isUri) {
                    contentResolver.openInputStream(Uri.parse(path))
                } else {
                    FileInputStream(path)
                }

                if (inputStream != null) {
                    saveFileToGallery(inputStream, isVideo)
                } else {
                    Snackbar.make(
                        root,
                        R.string.snackbar_text_error_saving_file,
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }


    }

    override fun onResume() {
        super.onResume()
        binding.run {
            if (!videoView.isPlaying) {
                videoView.start()
            }
        }
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_preview, menu)
        return super.onCreateOptionsMenu(menu)
    }

    private fun saveFileToGallery(inputStream: InputStream, isVideo: Boolean){
        val fileExtension = if (isVideo) {
            FILE_EXTENSION_VIDEO
        } else {
            FILE_EXTENSION_IMAGE
        }
        val mimeType = if (isVideo) {
            MIME_TYPE_VIDEO
        } else {
            MIME_TYPE_IMAGE
        }
        val timeStamp: String =
            SimpleDateFormat(FILE_DATE_FORMAT, Locale.getDefault()).format(Date())
        val fileName = "$STATUS_FILE_PREFIX$timeStamp$fileExtension"
        try {
            val storageDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                STATUS_DIRECTORY_NAME
            )
            if (!storageDir.exists()) {
                storageDir.mkdirs()
            }
            val file = File(storageDir, fileName)
            val outputStream = FileOutputStream(file)
            IOUtils.copy(inputStream, outputStream)

            MediaScannerConnection.scanFile(
                this@PreviewActivity, arrayOf(storageDir.absolutePath),
                arrayOf(mimeType)
            ) { _, _ ->
                Snackbar.make(binding.root, R.string.snackbar_text_file_saved, Snackbar.LENGTH_LONG).show()
            }
        } catch (e: IOException) {
            Snackbar.make(binding.root, "${R.string.snackbar_text_error_saving_file} ${e.message}.", Snackbar.LENGTH_LONG)
                .show()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.shareFile -> {
                try {
                    if (!isUri) {
                        val contentUri =
                            FileProvider.getUriForFile(this, FILE_PROVIDER_AUTHORITY, File(path))
                        if (contentUri != null) {
                            val intent = Intent(Intent.ACTION_SEND)
                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            intent.type = if (isVideo) {
                                MIME_TYPE_VIDEO
                            } else {
                                MIME_TYPE_IMAGE
                            }
                            intent.putExtra(Intent.EXTRA_STREAM, contentUri)
                            startActivity(intent)
                        }
                    } else {
                        val contentUri = Uri.parse(path)
                        if (contentUri != null) {
                            val intent = Intent(Intent.ACTION_SEND)
                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            intent.type = if (isVideo) {
                                MIME_TYPE_VIDEO
                            } else {
                                MIME_TYPE_IMAGE
                            }
                            intent.putExtra(Intent.EXTRA_STREAM, contentUri)
                            startActivity(intent)
                        }
                    }
                } catch (e: Exception) {
                    Snackbar.make(binding.root, R.string.snackbar_text_error_saving_file, Snackbar.LENGTH_LONG).show()
                }

            }
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        fun launchPreview(activity: Activity, file: String){
            val intent = Intent(activity, PreviewActivity::class.java)
            intent.putExtra(EXTRA_PREVIEW_FILE_PATH, file)
            activity.startActivity(intent)
            activity.finish()
        }
    }
}