package com.urekadev.kiddytime.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class KidsDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i(TAG, "Kiddy Time Device Admin Enabled")
        Toast.makeText(context, "Kiddy Time Protection Enabled", Toast.LENGTH_SHORT).show()
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        Log.w(TAG, "Kiddy Time Device Admin Disable Requested")
        return "Warning: Disabling Device Admin will turn off Kiddy Time tamper protection!"
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.w(TAG, "Kiddy Time Device Admin Disabled")
        Toast.makeText(context, "Kiddy Time Protection Disabled", Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val TAG = "KidsDeviceAdminReceiver"
    }
}
