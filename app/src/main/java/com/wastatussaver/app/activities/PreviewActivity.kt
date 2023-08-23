package com.wastatussaver.app.activities

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.MediaController
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.material.snackbar.Snackbar
import com.wastatussaver.app.R
import com.wastatussaver.app.databinding.ActivityPreviewBinding
import com.wastatussaver.app.utils.EXTRA_PREVIEW_FILE_PATH
import com.wastatussaver.app.utils.FILE_DATE_FORMAT
import com.wastatussaver.app.utils.FILE_EXTENSION_IMAGE
import com.wastatussaver.app.utils.FILE_EXTENSION_VIDEO
import com.wastatussaver.app.utils.FILE_PROVIDER_AUTHORITY
import com.wastatussaver.app.utils.MIME_TYPE_IMAGE
import com.wastatussaver.app.utils.MIME_TYPE_VIDEO
import com.wastatussaver.app.utils.PATTERN_URI_SCHEME
import com.wastatussaver.app.utils.STATUS_FILE_PREFIX
import org.apache.commons.io.IOUtils
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class PreviewActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPreviewBinding
    private lateinit var path: String
    private var isVideo = false
    private var isUri = false
    private var forFinish = false
    private val onBackPressedCallback: OnBackPressedCallback =
        object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if(interstitialAd != null){
                    forFinish = true
                    interstitialAd?.show(this@PreviewActivity)
                }else{
                    finish()
                }
            }
        }
    private var interstitialAd: InterstitialAd? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.appToolbar)
        loadAds()
        path = intent.getStringExtra(EXTRA_PREVIEW_FILE_PATH) ?: ""
        isVideo = path.endsWith(FILE_EXTENSION_VIDEO)
        isUri = path.contains(PATTERN_URI_SCHEME)
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
        binding.run {
            appToolbar.setNavigationOnClickListener {
                if(interstitialAd != null){
                    forFinish = true
                    interstitialAd?.show(this@PreviewActivity)
                }else{
                    finish()
                }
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
                if(interstitialAd != null){
                    interstitialAd?.show(this@PreviewActivity)
                }else{
                    loadInterstitial()
                }
                val inputStream = if (isUri) {
                    contentResolver.openInputStream(Uri.parse(path))
                } else {
                    FileInputStream(path)
                }

                if (inputStream != null) {
                    saveMediaToStorage(inputStream)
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

    private fun saveMediaToStorage(source: InputStream) {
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
        var fos: OutputStream? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues()
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                contentValues.put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES
                )
                val uri = if(isVideo){
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                }else{
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }
                val fileUri: Uri? = contentResolver
                    .insert(uri, contentValues)
                try {
                    if (fileUri != null) {
                        fos = contentResolver.openOutputStream(fileUri)
                    }else{
                        Snackbar.make(
                            binding.root,
                            R.string.snackbar_text_error_saving_file,
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                } catch (e: java.lang.Exception) {
                    Snackbar.make(
                        binding.root,
                        "${R.string.snackbar_text_error_saving_file} ${e.message}.",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
        } else {
            val imagesDir =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val image = File(imagesDir, fileName)
            try {
                fos = FileOutputStream(image)
            } catch (e: java.lang.Exception) {
                Snackbar.make(
                    binding.root,
                    "${R.string.snackbar_text_error_saving_file} ${e.message}.",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
        if (fos != null) {
            try {
                IOUtils.copy(source, fos)
                Snackbar.make(binding.root, R.string.snackbar_text_file_saved, Snackbar.LENGTH_LONG)
                    .show()
            } catch (e: java.lang.Exception) {
                Snackbar.make(
                    binding.root,
                    "${R.string.snackbar_text_error_saving_file} ${e.message}.",
                    Snackbar.LENGTH_LONG
                ).show()
            } finally {
                try {
                    fos.close()
                } catch (e: java.lang.Exception) {
                    Snackbar.make(
                        binding.root,
                        "${R.string.snackbar_text_error_saving_file} ${e.message}.",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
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
                    Snackbar.make(
                        binding.root,
                        R.string.snackbar_text_error_saving_file,
                        Snackbar.LENGTH_LONG
                    ).show()
                }

            }
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        fun launchPreview(activity: Activity, file: String) {
            val intent = Intent(activity, PreviewActivity::class.java)
            intent.putExtra(EXTRA_PREVIEW_FILE_PATH, file)
            activity.startActivity(intent)
        }
    }
    private fun loadInterstitial(){
        InterstitialAd.load(this, getString(R.string.admob_interstitial_id), AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    this@PreviewActivity.interstitialAd = interstitialAd
                    interstitialAd.fullScreenContentCallback = object : FullScreenContentCallback(){
                        override fun onAdDismissedFullScreenContent() {
                            super.onAdDismissedFullScreenContent()
                            if(forFinish){
                                forFinish = false
                                finish()
                            }
                            this@PreviewActivity.interstitialAd = null
                        }
                    }
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    this@PreviewActivity.interstitialAd = null
                }
            })
    }
    private fun loadAds() {
        MobileAds.initialize(this) {
            binding.bannerAd.loadAd(AdRequest.Builder().build())
            binding.bannerAd.adListener = object : AdListener() {
                override fun onAdLoaded() {
                    super.onAdLoaded()
                    binding.bannerAd.visibility = View.VISIBLE
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    super.onAdFailedToLoad(error)
                    binding.bannerAd.visibility = View.GONE
                }
            }
            loadInterstitial()
        }
    }
}