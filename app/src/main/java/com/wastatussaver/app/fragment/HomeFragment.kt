package com.wastatussaver.app.fragment



import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.Settings
import android.text.SpannableString
import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.appopen.AppOpenAd.AppOpenAdLoadCallback
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.tabs.TabLayoutMediator
import com.wastatussaver.app.R
import com.wastatussaver.app.adapters.viewpager.StatusAdapter
import com.wastatussaver.app.databinding.DialogAppsBinding
import com.wastatussaver.app.databinding.DialogSelectBinding
import com.wastatussaver.app.databinding.FragmentHomeBinding
import com.wastatussaver.app.utils.AppType
import com.wastatussaver.app.utils.DEFAULT_VALUE_EMPTY_URI
import com.wastatussaver.app.utils.DOCUMENT_AUTHORITY
import com.wastatussaver.app.utils.PACKAGE_URI_SCHEME
import com.wastatussaver.app.utils.PATH_WHATSAPP
import com.wastatussaver.app.utils.PATH_WHATSAPP_BUSINESS
import com.wastatussaver.app.utils.PATH_WHATSAPP_BUSINESS_OLD
import com.wastatussaver.app.utils.PATH_WHATSAPP_OLD
import com.wastatussaver.app.utils.PERMISSION_REQUEST_CODE
import com.wastatussaver.app.utils.PreferencesManager
import com.wastatussaver.app.utils.SUFFIX_WHATSAPP_URI
import com.wastatussaver.app.utils.isWhatsappBusinessInstalled
import com.wastatussaver.app.utils.isWhatsappInstalled

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var preferencesManager: PreferencesManager
    private var appOpenAd: AppOpenAd? = null

    private val safResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) {
            val treeUri = result.data?.data
            val decodedUri = Uri.decode(treeUri.toString())
            if (decodedUri.endsWith(SUFFIX_WHATSAPP_URI)) {
                contentResolverTakePersistableUri(treeUri!!)
                addContentIfPermissionsGranted()
            } else {
                Toast.makeText(
                    requireContext(),
                    R.string.toast_text_invalid_saf_folder_selected,
                    Toast.LENGTH_LONG
                ).show()
                requestStorageAccess()
            }
        } else {
            requestStorageAccess()
        }
    }

    private val resultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _: ActivityResult ->
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestStorageAccess()
        } else {
            addContent()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        preferencesManager = PreferencesManager(requireContext())
        setup()
        if (checkAppInstalled()) {
            if (!requestStorageAccess()) {
                addContent()
            }
        }
        return binding.root
    }

    private fun setup() {
        loadAds()
    }

    private fun contentResolverTakePersistableUri(uri: Uri) {
        requireActivity().contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
        if (!uri.toString().contains("w4b")) {
            preferencesManager.whatsappUri = uri.toString()
        } else {
            preferencesManager.whatsappBusinessUri = uri.toString()
        }
    }

    private fun addContentIfPermissionsGranted() {
        if ((isWhatsappInstalled(requireContext()) && isWhatsappReadGranted()) ||
            (isWhatsappBusinessInstalled(requireContext()) && isWhatsappBusinessReadGranted())
        ) {
            addContent()
        } else {
            requestStorageAccess()
        }
    }

    private fun addContent() {
        val loader = LinearProgressIndicator(requireContext())
        val paddingVertical = resources.getDimension(R.dimen.dialog_padding_vertical)
        val paddingHorizontal = resources.getDimension(R.dimen.dialog_padding_horizontal)
        loader.setPadding(
            paddingHorizontal.toInt(),
            paddingVertical.toInt(),
            paddingHorizontal.toInt(),
            paddingVertical.toInt()
        )
        loader.isIndeterminate = true
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(loader)
            .setCancelable(false)
            .show()
        val fragments = arrayListOf(PhotosFragment(), VideoFragment(), TextArtFragment())
        val adapter = StatusAdapter(this, fragments)  // 'this' = HomeFragment
        binding.statusViewPager.adapter = adapter


        val names = resources.getStringArray(R.array.tab_items_title)
        TabLayoutMediator(binding.tabLayout, binding.statusViewPager) { tab, position ->
            tab.text = names[position]
        }.attach()

        binding.statusViewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                preferencesManager.lastActiveTab = position
            }
        })
        binding.statusViewPager.currentItem = preferencesManager.lastActiveTab
        dialog.dismiss()
    }

    private fun checkAppInstalled(): Boolean {
        return if (!isWhatsappInstalled(requireContext()) && !isWhatsappBusinessInstalled(requireContext())) {
            val text = TextView(requireContext())
            val span = SpannableString(getString(R.string.dialog_message_app_not_installed))
            text.text = span
            text.autoLinkMask = Linkify.WEB_URLS
            text.typeface = ResourcesCompat.getFont(requireContext(), R.font.product_sans)
            val paddingHorizontal =
                resources.getDimension(R.dimen.dialog_padding_horizontal).toInt()
            val paddingVertical = resources.getDimension(R.dimen.dialog_padding_vertical).toInt()
            text.setPadding(paddingHorizontal, paddingVertical, paddingHorizontal, 0)
            text.movementMethod = LinkMovementMethod.getInstance()
            Linkify.addLinks(span, Linkify.WEB_URLS)

            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_title_app_not_installed)
                .setView(text)
                .setPositiveButton(R.string.dialog_button_dismiss) { _, _ ->
                    Toast.makeText(
                        requireContext(),
                        R.string.toast_text_app_not_installed,
                        Toast.LENGTH_LONG
                    ).show()
                    requireActivity().finish()
                }
                .show()
            false
        } else {
            true
        }
    }

    private fun isWhatsappReadGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val uri = preferencesManager.whatsappUri
            if (uri == DEFAULT_VALUE_EMPTY_URI) return false
            for (folderUri in requireActivity().contentResolver.persistedUriPermissions) {
                if (uri.equals(folderUri.uri.toString(), ignoreCase = true)) {
                    return folderUri.isReadPermission && folderUri.isWritePermission
                }
            }
            false
        } else {
            ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun isWhatsappBusinessReadGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val uri = preferencesManager.whatsappBusinessUri
            if (uri == DEFAULT_VALUE_EMPTY_URI) return false
            for (folderUri in requireActivity().contentResolver.persistedUriPermissions) {
                if (uri.equals(folderUri.uri.toString(), ignoreCase = true)) {
                    return folderUri.isReadPermission && folderUri.isWritePermission
                }
            }
            false
        } else {
            ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestStorageAccess(): Boolean {
        if ((isWhatsappInstalled(requireContext()) && isWhatsappReadGranted() && !isWhatsappBusinessInstalled(requireContext()))
            || (isWhatsappBusinessInstalled(requireContext()) && isWhatsappBusinessReadGranted() && !isWhatsappInstalled(requireContext()))
        ) {
            return false
        }

        if (!isWhatsappReadGranted() || !isWhatsappBusinessReadGranted()) {
            val dialogAppsBinding = DialogAppsBinding.inflate(layoutInflater)
            val alertDialogBuilder = MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_title_permission)
                .setMessage(R.string.dialog_message_permission)
                .setCancelable(false)
                .setPositiveButton(R.string.dialog_button_allow) { _, _ ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                        intent.flags = Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                        safResultLauncher.launch(intent)
                        Toast.makeText(
                            requireContext(),
                            R.string.toast_text_saf_selection,
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        ActivityCompat.requestPermissions(
                            requireActivity(),
                            arrayOf(
                                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                Manifest.permission.READ_EXTERNAL_STORAGE
                            ),
                            PERMISSION_REQUEST_CODE
                        )
                    }
                }
            alertDialogBuilder.show()
            return true
        }
        return false
    }

    private fun loadAds() {
        MobileAds.initialize(requireContext()) {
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
            AppOpenAd.load(
                requireContext(),
                getString(R.string.admob_appopen_id),
                AdRequest.Builder().build(),
                object : AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        appOpenAd = ad
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        appOpenAd = null
                    }
                })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
