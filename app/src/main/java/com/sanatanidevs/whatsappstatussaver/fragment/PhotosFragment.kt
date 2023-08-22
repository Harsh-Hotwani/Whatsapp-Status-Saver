package com.sanatanidevs.whatsappstatussaver.fragment

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.documentfile.provider.DocumentFile
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.anggrayudi.storage.file.DocumentFileCompat
import com.sanatanidevs.whatsappstatussaver.activities.PreviewActivity
import com.sanatanidevs.whatsappstatussaver.adapters.recyclerview.PhotosAdapter
import com.sanatanidevs.whatsappstatussaver.databinding.FragmentPhotosBinding
import com.sanatanidevs.whatsappstatussaver.listeners.FileClickListener
import com.sanatanidevs.whatsappstatussaver.utils.AppType
import com.sanatanidevs.whatsappstatussaver.utils.FILE_EXTENSION_VIDEO
import com.sanatanidevs.whatsappstatussaver.utils.GRID_LAYOUT_ITEM_COUNT
import com.sanatanidevs.whatsappstatussaver.utils.IGNORED_WHATSAPP_FILE
import com.sanatanidevs.whatsappstatussaver.utils.PATH_WHATSAPP_BUSINESS_OLD
import com.sanatanidevs.whatsappstatussaver.utils.PATH_WHATSAPP_OLD
import com.sanatanidevs.whatsappstatussaver.utils.PreferencesManager
import java.io.File


class PhotosFragment : Fragment() {
    private lateinit var binding: FragmentPhotosBinding
    private lateinit var preferencesManager: PreferencesManager
    private var fileClickListener: FileClickListener = object : FileClickListener {
        override fun fileClicked(file: String) {
            PreviewActivity.launchPreview(requireActivity(), file)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentPhotosBinding.inflate(layoutInflater)
        preferencesManager = PreferencesManager(requireContext())
        setup()
    }

    private fun setup() {
        binding.refreshLayout.isEnabled = false
        binding.photosRecyclerView.layoutManager =
            GridLayoutManager(requireContext(), GRID_LAYOUT_ITEM_COUNT)
        if (Build.VERSION.SDK_INT >= 29) {
            val uri =
                if (preferencesManager.whatsappType?.equals(AppType.WHATSAPP_BUSINESS.toString()) == true) {
                    preferencesManager.whatsappBusinessUri
                } else {
                    preferencesManager.whatsappUri
                }
            val folder = DocumentFileCompat.fromUri(
                requireContext(),
                Uri.parse(uri)
            )
            if (folder == null || folder.listFiles().isEmpty()) {
                binding.emptyStatusTitle.visibility = View.VISIBLE
                binding.emptyStatusSubtitle.visibility = View.VISIBLE
            } else {
                var files = folder.listFiles()
                if (preferencesManager.whatsappType?.equals(AppType.BOTH.toString()) == true) {
                    val folder2 = DocumentFileCompat.fromUri(
                        requireContext(),
                        Uri.parse(preferencesManager.whatsappBusinessUri)
                    )
                    if (folder2 != null) {
                        files = files.plus(folder2.listFiles())
                    }
                }
                if (files.isNotEmpty()) {
                    binding.emptyStatusTitle.visibility = View.GONE
                    binding.emptyStatusSubtitle.visibility = View.GONE
                    val photos = filterWhatsappImagesApi29AndAbove(files)
                    if(photos.isNotEmpty()) {
                        binding.photosRecyclerView.adapter = PhotosAdapter(
                            requireContext(),
                            filterWhatsappImagesApi29AndAbove(files),
                            fileClickListener
                        )
                    }else{
                        binding.emptyStatusTitle.visibility = View.VISIBLE
                        binding.emptyStatusSubtitle.visibility = View.VISIBLE
                        binding.photosRecyclerView.adapter = null
                    }
                } else {
                    binding.emptyStatusTitle.visibility = View.VISIBLE
                    binding.emptyStatusSubtitle.visibility = View.VISIBLE
                    binding.photosRecyclerView.adapter = null
                }
            }
        } else {
            val directory =
                if (preferencesManager.whatsappType?.equals(AppType.WHATSAPP_BUSINESS.toString()) == true) {
                    File(Environment.getExternalStorageDirectory().absolutePath + File.separator + PATH_WHATSAPP_BUSINESS_OLD)
                } else {
                    File(Environment.getExternalStorageDirectory().absolutePath + File.separator + PATH_WHATSAPP_OLD)
                }
            var files = directory.listFiles()
            if (files != null && files.isNotEmpty()) {
                if (preferencesManager.whatsappType?.equals(AppType.BOTH.toString()) == true) {
                    val files2 =
                        File(Environment.getExternalStorageDirectory().absolutePath + File.separator + PATH_WHATSAPP_BUSINESS_OLD)
                    files = files.plus(files2)
                }
                binding.emptyStatusTitle.visibility = View.GONE
                binding.emptyStatusSubtitle.visibility = View.GONE
                val photos = filterWhatsappImagesApi29Below(files)
                if(photos.isNotEmpty()) {
                    binding.photosRecyclerView.adapter = PhotosAdapter(
                        requireContext(),
                        filterWhatsappImagesApi29Below(files), fileClickListener
                    )
                }else{
                    binding.emptyStatusTitle.visibility = View.VISIBLE
                    binding.emptyStatusSubtitle.visibility = View.VISIBLE
                    binding.photosRecyclerView.adapter = null
                }
            } else {
                binding.emptyStatusTitle.visibility = View.VISIBLE
                binding.emptyStatusSubtitle.visibility = View.VISIBLE
                binding.photosRecyclerView.adapter = null
            }
        }
        binding.floatingActionButton.setOnClickListener {
            refresh()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    private fun filterWhatsappImagesApi29AndAbove(document: Array<DocumentFile>): ArrayList<String> {
        val temp = ArrayList<String>()
        for (documentFile in document) {
            if (documentFile.name?.contains(IGNORED_WHATSAPP_FILE) == false && documentFile.name?.endsWith(
                    FILE_EXTENSION_VIDEO
                ) == false
            ) {
                temp.add(documentFile.uri.toString())
            }
        }
        return temp
    }

    private fun filterWhatsappImagesApi29Below(files: Array<File>): ArrayList<String> {
        val temp = ArrayList<String>()
        for (file in files) {
            if (!file.name.contains(IGNORED_WHATSAPP_FILE) && !file.name.endsWith(
                    FILE_EXTENSION_VIDEO
                )
            ) {
                temp.add(file.absolutePath)
            }
        }
        return temp
    }

    private fun refresh() {
        binding.photosRecyclerView.adapter = null
        binding.root.isRefreshing = true
        binding.floatingActionButton.visibility = View.GONE
        Handler(Looper.getMainLooper())
            .postDelayed({
                setup()
                binding.root.isRefreshing = false
                binding.floatingActionButton.visibility = View.VISIBLE
            }, 2000)
    }
}