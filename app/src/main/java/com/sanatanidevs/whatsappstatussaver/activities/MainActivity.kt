package com.sanatanidevs.whatsappstatussaver.activities

import android.Manifest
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
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.viewpager2.widget.ViewPager2
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayoutMediator
import com.sanatanidevs.whatsappstatussaver.R
import com.sanatanidevs.whatsappstatussaver.adapters.viewpager.StatusAdapter
import com.sanatanidevs.whatsappstatussaver.databinding.ActivityHomeBinding
import com.sanatanidevs.whatsappstatussaver.databinding.DialogAppsBinding
import com.sanatanidevs.whatsappstatussaver.databinding.DialogSelectBinding
import com.sanatanidevs.whatsappstatussaver.utils.AppType
import com.sanatanidevs.whatsappstatussaver.utils.DEFAULT_VALUE_EMPTY_URI
import com.sanatanidevs.whatsappstatussaver.utils.DOCUMENT_AUTHORITY
import com.sanatanidevs.whatsappstatussaver.utils.PACKAGE_URI_SCHEME
import com.sanatanidevs.whatsappstatussaver.utils.PATH_WHATSAPP
import com.sanatanidevs.whatsappstatussaver.utils.PATH_WHATSAPP_BUSINESS
import com.sanatanidevs.whatsappstatussaver.utils.PATH_WHATSAPP_BUSINESS_OLD
import com.sanatanidevs.whatsappstatussaver.utils.PATH_WHATSAPP_OLD
import com.sanatanidevs.whatsappstatussaver.utils.PERMISSION_REQUEST_CODE
import com.sanatanidevs.whatsappstatussaver.utils.PreferencesManager
import com.sanatanidevs.whatsappstatussaver.utils.SUFFIX_WHATSAPP_URI
import com.sanatanidevs.whatsappstatussaver.utils.isWhatsappBusinessInstalled
import com.sanatanidevs.whatsappstatussaver.utils.isWhatsappInstalled

@Suppress("UNUSED_EXPRESSION")
class MainActivity : AppCompatActivity() {
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var binding: ActivityHomeBinding
    private var safResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == RESULT_OK) {
            val treeUri = result.data?.data
            val decodedUri = Uri.decode(treeUri.toString())
            if(decodedUri.endsWith(SUFFIX_WHATSAPP_URI)) {
                contentResolver.takePersistableUriPermission(
                    treeUri!!,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                if (!treeUri.toString().contains("w4b")) {
                    preferencesManager.whatsappUri = treeUri.toString()
                } else {
                    preferencesManager.whatsappBusinessUri = treeUri.toString()
                }
                if (isWhatsappInstalled(this@MainActivity)) {
                    if (isWhatsappReadGranted()) {
                        if (isWhatsappBusinessInstalled(this@MainActivity)) {
                            if (!isWhatsappBusinessReadGranted()) {
                                requestStorageAccess()
                            } else {
                                addContent()
                            }
                        }else{
                            addContent()
                        }
                    }
                } else if (isWhatsappBusinessInstalled(this@MainActivity)) {
                    if (isWhatsappBusinessReadGranted()) {
                        addContent()
                    } else {
                        requestStorageAccess()
                    }
                }
            }else{
                Toast.makeText(this@MainActivity, R.string.toast_text_invalid_saf_folder_selected, Toast.LENGTH_LONG).show()
                requestStorageAccess()
            }
        } else {
            requestStorageAccess()
        }
    }

    private var resultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _: ActivityResult ->
        if (ActivityCompat.checkSelfPermission(
                this@MainActivity,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestStorageAccess()
        } else {
            addContent()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        var keepSplashScreen = true
        installSplashScreen().apply {
            setKeepOnScreenCondition { keepSplashScreen }
        }
        super.onCreate(savedInstanceState)
        preferencesManager = PreferencesManager(this)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.appToolbar)
        setup()
        if (checkAppInstalled()) {
            if (!requestStorageAccess()) {
                addContent()
            }
        }
    }

    private fun setup() {
        if (preferencesManager.darkModeEnabled) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
        loadAds()
    }

    private fun addContent() {
        val adapter = StatusAdapter(supportFragmentManager, lifecycle)
        binding.statusViewPager.adapter = adapter
        val names = resources.getStringArray(R.array.tab_items_title)
        binding.statusViewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                preferencesManager.lastActiveTab = position
            }
        })
        TabLayoutMediator(binding.tabLayout, binding.statusViewPager) { tab, position ->
            tab.text = names[position]
        }.attach()
        binding.statusViewPager.currentItem = preferencesManager.lastActiveTab
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        if (preferencesManager.darkModeEnabled) {
            menu?.findItem(R.id.uiMode)?.setIcon(R.drawable.ic_day)
        } else {
            menu?.findItem(R.id.uiMode)?.setIcon(R.drawable.ic_night)
        }
        menu?.findItem(R.id.filter)?.isVisible =
            isWhatsappInstalled(this@MainActivity) && isWhatsappBusinessInstalled(this@MainActivity)
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.uiMode -> {
                if (preferencesManager.darkModeEnabled) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                    preferencesManager.darkModeEnabled = false
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                    preferencesManager.darkModeEnabled = true
                }
                invalidateOptionsMenu()
            }

            R.id.filter -> {
                val dialogSelectBinding = DialogSelectBinding.inflate(layoutInflater)
                when (preferencesManager.whatsappType) {
                    AppType.WHATSAPP_USER.toString() -> {
                        dialogSelectBinding.whatsappUser.isChecked = true
                    }

                    AppType.WHATSAPP_BUSINESS.toString() -> {
                        dialogSelectBinding.whatsappBusiness.isChecked = true
                    }

                    else -> {
                        dialogSelectBinding.whatsappBoth.isChecked = true
                    }
                }
                val dialog = MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.dialog_title_select_app)
                    .setView(dialogSelectBinding.root)
                    .setPositiveButton(R.string.dialog_button_dismiss, null)
                    .show()

                dialogSelectBinding.statusSelection.setOnCheckedChangeListener { _, checkedId ->
                    if (dialog.isShowing) {
                        dialog.dismiss()
                    }
                    when (checkedId) {
                        R.id.whatsappUser -> {
                            preferencesManager.whatsappType =
                                AppType.WHATSAPP_USER.toString()
                        }

                        R.id.whatsappBusiness -> {
                            preferencesManager.whatsappType =
                                AppType.WHATSAPP_BUSINESS.toString()
                        }

                        R.id.whatsappBoth -> {
                            preferencesManager.whatsappType =
                                AppType.BOTH.toString()
                        }
                    }
                    binding.statusViewPager.adapter = null
                    addContent()
                }
                dialog.show()

            }

            else -> {
                MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle(R.string.dialog_title_about_app)
                    .setMessage(R.string.dialog_message_about_app)
                    .setPositiveButton(R.string.dialog_button_dismiss, null)
                    .show()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun checkAppInstalled(): Boolean {
        return if (!isWhatsappInstalled(this@MainActivity) && !isWhatsappBusinessInstalled(this@MainActivity)) {
            val text = TextView(this)
            val span = SpannableString(getString(R.string.dialog_message_app_not_installed))
            text.text = span
            text.autoLinkMask = Linkify.WEB_URLS
            text.typeface = ResourcesCompat.getFont(this, R.font.product_sans)
            val paddingHorizontal =
                resources.getDimension(R.dimen.dialog_padding_horizontal).toInt()
            val paddingVertical = resources.getDimension(R.dimen.dialog_padding_vertical).toInt()
            text.setPadding(paddingHorizontal, paddingVertical, paddingHorizontal, 0)
            text.movementMethod = LinkMovementMethod.getInstance()
            Linkify.addLinks(span, Linkify.WEB_URLS)

            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_title_app_not_installed)
                .setView(text)
                .setPositiveButton(R.string.dialog_button_dismiss) { _, _ ->
                    Toast.makeText(
                        this@MainActivity,
                        R.string.toast_text_app_not_installed,
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
                .show()
            false
        } else {
            true
        }
    }

    private fun requestStorageAccess(): Boolean {
        if((isWhatsappInstalled(this) && isWhatsappReadGranted() && !isWhatsappBusinessInstalled(this)) || isWhatsappBusinessInstalled(this) && isWhatsappBusinessReadGranted() && !isWhatsappInstalled(this)){
            return false
        }
        if (!isWhatsappReadGranted() || !isWhatsappBusinessReadGranted()) {
            val dialogAppsBinding = DialogAppsBinding.inflate(layoutInflater)
            val alertDialogBuilder = MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_title_permission)
                .setMessage(R.string.dialog_message_permission)
                .setCancelable(false)
                .setPositiveButton(
                    R.string.dialog_button_allow
                ) { _, _ ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                        intent.flags = Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                        val path: String
                        if (isWhatsappInstalled(this@MainActivity) && isWhatsappBusinessInstalled(this@MainActivity)) {
                            preferencesManager.whatsappType = AppType.BOTH.toString()
                            path = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                                if (!isWhatsappReadGranted()) {
                                    PATH_WHATSAPP
                                } else {
                                    PATH_WHATSAPP_BUSINESS
                                }
                            } else {
                                if (!isWhatsappReadGranted()) {
                                    PATH_WHATSAPP_OLD
                                } else {
                                    PATH_WHATSAPP_BUSINESS_OLD
                                }
                            }
                        } else if (isWhatsappInstalled(this@MainActivity)) {
                            preferencesManager.whatsappType = AppType.WHATSAPP_USER.toString()
                            path = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                                PATH_WHATSAPP
                            } else {
                                PATH_WHATSAPP_OLD
                            }
                        } else {
                            preferencesManager.whatsappType = AppType.WHATSAPP_BUSINESS.toString()
                            path = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                                PATH_WHATSAPP_BUSINESS
                            } else {
                                PATH_WHATSAPP_BUSINESS_OLD
                            }
                        }
                        intent.putExtra(
                            DocumentsContract.EXTRA_INITIAL_URI,
                            DocumentsContract.buildDocumentUri(
                                DOCUMENT_AUTHORITY,
                                "primary:$path"
                            )
                        )
                        safResultLauncher.launch(intent)
                        Toast.makeText(this@MainActivity, R.string.toast_text_saf_selection, Toast.LENGTH_LONG).show()
                    } else {
                        if (!ActivityCompat.shouldShowRequestPermissionRationale(
                                this@MainActivity,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE
                            )
                        ) {
                            ActivityCompat.requestPermissions(
                                this, arrayOf(
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                    Manifest.permission.READ_EXTERNAL_STORAGE
                                ), PERMISSION_REQUEST_CODE
                            )
                        } else {
                            MaterialAlertDialogBuilder(this)
                                .setTitle(R.string.dialog_title_permission_rationale)
                                .setMessage(R.string.dialog_message_permission_rationale)
                                .setCancelable(false)
                                .setPositiveButton(R.string.dialog_button_open_settings) { _, _ ->
                                    val intent = Intent()
                                    intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                    intent.data =
                                        Uri.fromParts(PACKAGE_URI_SCHEME, packageName, null)
                                    resultLauncher.launch(intent)
                                    Toast.makeText(this@MainActivity, R.string.toast_text_allow_storage_permission, Toast.LENGTH_LONG).show()
                                }.show()
                        }

                    }
                }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && isWhatsappInstalled(this) && isWhatsappBusinessInstalled(this@MainActivity)) {
                alertDialogBuilder.setView(dialogAppsBinding.root)
                dialogAppsBinding.whatsappUser.isChecked = isWhatsappReadGranted()
                dialogAppsBinding.whatsappBusiness.isChecked = isWhatsappBusinessReadGranted()
            }
            alertDialogBuilder.show()
            return true
        } else {
            return false
        }
    }

    private fun isWhatsappReadGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val uri = preferencesManager.whatsappUri
            if (uri == DEFAULT_VALUE_EMPTY_URI) {
                false
            }
            for (folderUri in contentResolver.persistedUriPermissions) {
                val str = folderUri.uri.toString()
                if (uri.equals(str, ignoreCase = true)) {
                    return folderUri.isReadPermission && folderUri.isWritePermission
                }
            }
            false
        } else {
            ActivityCompat.checkSelfPermission(
                this@MainActivity,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun isWhatsappBusinessReadGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val uri = preferencesManager.whatsappBusinessUri
            if (uri == DEFAULT_VALUE_EMPTY_URI) {
                false
            }
            for (folderUri in contentResolver.persistedUriPermissions) {
                val str = folderUri.uri.toString()
                if (uri.equals(str, ignoreCase = true)) {
                    return folderUri.isReadPermission && folderUri.isWritePermission
                }
            }
            false
        } else {
            ActivityCompat.checkSelfPermission(
                this@MainActivity,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (ActivityCompat.checkSelfPermission(
                this@MainActivity,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestStorageAccess()
        } else {
            addContent()
        }
    }
    private fun loadAds(){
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
        }
    }
}