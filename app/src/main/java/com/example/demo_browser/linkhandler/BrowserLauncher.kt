package com.example.demo_browser.linkhandler

import android.app.Activity
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.util.Log

/**
 * Opens the URL with the system chooser so the user can pick another app (browser).
 * This app is excluded from the list so the user cannot loop back into KinShield.
 */
fun launchUrlWithBrowserChooser(activity: Activity, uri: Uri) {
    val pm = activity.packageManager
    val view = Intent(Intent.ACTION_VIEW, uri)
        .addCategory(Intent.CATEGORY_BROWSABLE)

    @Suppress("DEPRECATION")
    //This candi
    val candidates = pm.queryIntentActivities(view, PackageManager.MATCH_ALL)
        .sortedWith(ResolveInfo.DisplayNameComparator(pm))

    val other = candidates.filter { it.activityInfo.packageName != activity.packageName }
    if (other.isEmpty()) return
    Log.d("xxx", "pakcage: $other")
    val targeted = other.map { info ->
        Log.d("xxx", "pakcage: ${info.activityInfo.packageName}")
        Intent(Intent.ACTION_VIEW, uri).apply {
            component = ComponentName(info.activityInfo.packageName, info.activityInfo.name)
        }
    }

    //Exclude our app from intentChooser
    val excludeApp = arrayOf(activity.componentName)

    val callbackIntent = Intent(activity, BrowserChooserReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        activity,
        0,
        callbackIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
    )

    //This step will handle by this app not system
    //This step: create list of app for user choose -> then open that choose app
    val chooser = Intent.createChooser(view, null, pendingIntent.intentSender)
    chooser.putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, excludeApp)
    chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, targeted.toTypedArray())
    activity.startActivity(chooser)
}