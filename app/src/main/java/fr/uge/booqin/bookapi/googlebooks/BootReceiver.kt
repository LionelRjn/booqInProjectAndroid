package fr.uge.booqin.bookapi.googlebooks

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import fr.uge.booqin.api.RetrofitClient

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.i(javaClass.name, "Try to start the google books service")
            val isActive = context.isBookScanServiceActive()
            if (isActive && RetrofitClient.isAuthenticated()) {
                Log.i(javaClass.name, "Restarting the google books service")
                val intentService = Intent(context, BookScanService::class.java)
                ContextCompat.startForegroundService(context, intentService)
            }
        }
    }
}