package com.graphium.glauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.concurrent.Executors

class HomeActivity : ComponentActivity() {
    private lateinit var repository: AppRepository
    private val loader = Executors.newSingleThreadExecutor()
    private var apps by mutableStateOf(emptyList<AppEntry>())
    private var homePresses by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repository = AppRepository(applicationContext)
        repository.watch(::reload)
        reload()
        setContent {
            LauncherScreen(
                apps = apps,
                homePresses = homePresses,
                onLaunch = repository::launch,
                onDetails = repository::showDetails,
            )
        }
    }

    /** The Home button while home is showing: close the drawer. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homePresses++
    }

    override fun onDestroy() {
        repository.stopWatching()
        loader.shutdown()
        super.onDestroy()
    }

    private fun reload() {
        loader.execute {
            val loaded = repository.load()
            runOnUiThread { apps = loaded }
        }
    }
}
