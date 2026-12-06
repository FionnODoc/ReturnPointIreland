package org.setu.returnpoint

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.android.material.appbar.MaterialToolbar

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate so the splash theme is swapped
        // for the normal theme once the app is ready.
        installSplashScreen()

        super.onCreate(savedInstanceState)

        AppData.initialize(this)

        setContentView(R.layout.activity_main)

        setSupportActionBar(findViewById<MaterialToolbar>(R.id.toolbar))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_add -> startActivity(Intent(this, AddEditActivity::class.java))
            R.id.action_list -> startActivity(Intent(this, ReturnPointListActivity::class.java))
            R.id.action_map -> startActivity(Intent(this, MapListActivity::class.java))
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }
}
