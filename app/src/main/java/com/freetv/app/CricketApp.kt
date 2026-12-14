package com.freetv.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** "Live Cricket" button: opens the official Tamasha app. Not installed: the app store, then the website. */
object CricketApp {

    fun open(context: Context) {
        val pm = context.packageManager
        // Find the installed app by its name (TV launcher first, then the phone launcher)
        for (category in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            val app = pm.queryIntentActivities(query, 0)
                .firstOrNull { it.loadLabel(pm).toString().trim().startsWith("Tamasha", ignoreCase = true) }
                ?: continue
            val launch = Intent(Intent.ACTION_MAIN)
                .addCategory(category)
                .setClassName(app.activityInfo.packageName, app.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (start(context, launch)) return
        }
        if (start(context, view("market://search?q=Tamasha"))) return
        if (start(context, view("https://tamashaweb.com"))) return
        Toast.makeText(context, R.string.cricket_missing, Toast.LENGTH_LONG).show()
    }

    private fun view(address: String) = Intent(Intent.ACTION_VIEW, Uri.parse(address))

    private fun start(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }
}
