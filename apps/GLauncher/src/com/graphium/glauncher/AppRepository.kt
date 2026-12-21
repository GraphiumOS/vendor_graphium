package com.graphium.glauncher

import android.content.Context
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.os.UserManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class AppEntry(
    val info: LauncherActivityInfo,
    val label: String,
    val icon: ImageBitmap,
) {
    val key: String = "${info.componentName.flattenToString()}/${info.user.hashCode()}"
}

/** Reads the launchable apps of every profile and reports package changes. */
class AppRepository(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)!!
    private val userManager = context.getSystemService(UserManager::class.java)!!
    private var callback: LauncherApps.Callback? = null

    /** Loads labels and icons: call off the main thread. */
    fun load(): List<AppEntry> {
        val size = (context.resources.displayMetrics.density * 56).toInt()
        val density = context.resources.displayMetrics.densityDpi
        return userManager.userProfiles
            .flatMap { user -> launcherApps.getActivityList(null, user) }
            .filter { it.componentName.packageName != context.packageName }
            .map {
                AppEntry(
                    info = it,
                    label = it.label.toString(),
                    icon = it.getBadgedIcon(density).toBitmap(size, size).asImageBitmap(),
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun watch(onChanged: () -> Unit) {
        val cb = object : LauncherApps.Callback() {
            override fun onPackageAdded(packageName: String, user: UserHandle) = onChanged()
            override fun onPackageRemoved(packageName: String, user: UserHandle) = onChanged()
            override fun onPackageChanged(packageName: String, user: UserHandle) = onChanged()
            override fun onPackagesAvailable(
                packageNames: Array<out String>, user: UserHandle, replacing: Boolean
            ) = onChanged()
            override fun onPackagesUnavailable(
                packageNames: Array<out String>, user: UserHandle, replacing: Boolean
            ) = onChanged()
        }
        callback = cb
        launcherApps.registerCallback(cb, Handler(Looper.getMainLooper()))
    }

    fun stopWatching() {
        callback?.let { launcherApps.unregisterCallback(it) }
        callback = null
    }

    fun launch(app: AppEntry) {
        runCatching {
            launcherApps.startMainActivity(app.info.componentName, app.info.user, null, null)
        }
    }

    fun showDetails(app: AppEntry) {
        runCatching {
            launcherApps.startAppDetailsActivity(app.info.componentName, app.info.user, null, null)
        }
    }
}
