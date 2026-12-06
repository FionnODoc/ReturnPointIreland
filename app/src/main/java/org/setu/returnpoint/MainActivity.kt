package org.setu.returnpoint

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.android.material.appbar.MaterialToolbar

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate so the splash theme is swapped
        // for the normal theme once the app is ready.
        installSplashScreen()

        applySavedNightMode()

        super.onCreate(savedInstanceState)

        AppData.initialize(this)

        setContentView(R.layout.activity_main)

        setSupportActionBar(findViewById<MaterialToolbar>(R.id.toolbar))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_night_mode).isChecked = isNightModeOn()
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_night_mode -> toggleNightMode()
            R.id.action_add -> startActivity(Intent(this, AddEditActivity::class.java))
            R.id.action_list -> startActivity(Intent(this, ReturnPointListActivity::class.java))
            R.id.action_map -> startActivity(Intent(this, MapListActivity::class.java))
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    // The choice is kept in SharedPreferences so it is remembered next time.
    private fun isNightModeOn(): Boolean {
        return getSharedPreferences("settings", MODE_PRIVATE)
            .getBoolean("night_mode", false)
    }

    private fun applySavedNightMode() {
        AppCompatDelegate.setDefaultNightMode(
            if (isNightModeOn()) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    private fun toggleNightMode() {
        getSharedPreferences("settings", MODE_PRIVATE)
            .edit()
            .putBoolean("night_mode", !isNightModeOn())
            .apply()

        // Changing the mode recreates the activity in the new theme.
        applySavedNightMode()
    }
}
