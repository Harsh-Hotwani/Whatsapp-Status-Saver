package com.wastatussaver.app.activities
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.wastatussaver.app.R
import com.wastatussaver.app.databinding.ActivityMainBinding
import com.wastatussaver.app.fragment.DownloadFragment
import com.wastatussaver.app.fragment.HomeFragment
import com.wastatussaver.app.fragment.SettingsFragment
import com.wastatussaver.app.fragment.UploadFragment

@Suppress("UNUSED_EXPRESSION")
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding  // activity_main.xml

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load default fragment
        replaceFragment(HomeFragment())

        binding.bottomNav.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.status -> replaceFragment(HomeFragment())
                R.id.more -> replaceFragment(UploadFragment())
                R.id.download -> replaceFragment(DownloadFragment())
                R.id.setting -> replaceFragment(SettingsFragment())
            }
            true
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}