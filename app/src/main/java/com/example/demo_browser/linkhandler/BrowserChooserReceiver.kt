package com.example.demo_browser.linkhandler

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * Check option user choose from Intent.createChooser
 */
class BrowserChooserReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        @Suppress("DEPRECATION")
        val chosen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_CHOSEN_COMPONENT, ComponentName::class.java)
        } else {
            intent.getParcelableExtra(Intent.EXTRA_CHOSEN_COMPONENT)
        }
        Log.d("BrowserChooser", "User chose package: ${chosen?.packageName}")
    }
}
