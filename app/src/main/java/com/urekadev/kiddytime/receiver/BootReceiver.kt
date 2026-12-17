package com.urekadev.kiddytime.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.urekadev.kiddytime.data.repository.KiddyRepository
import com.urekadev.kiddytime.service.KidsLocalVpnService
import com.urekadev.kiddytime.service.ScreenTimeTracker

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val action = intent.action
        Log.i(TAG, "BootReceiver received action: $action")

        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val repository = KiddyRepository.getInstance(context)
            val tracker = ScreenTimeTracker.getInstance(context)

            // Start screen time tracking if parental control is active
            if (repository.isParentalControlActive.value) {
                tracker.startTracking()
            }

            // Restore VPN service if enabled
            if (repository.isVpnEnabled.value) {
                KidsLocalVpnService.start(context)
            }
        }
    }

    companion object {
        private const val TAG = "KiddyBootReceiver"
    }
}
