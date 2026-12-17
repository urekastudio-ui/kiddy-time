package com.urekadev.kiddytime.service

import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import android.util.Log
import com.urekadev.kiddytime.data.repository.KiddyRepository
import java.io.FileInputStream
import java.io.IOException

class KidsLocalVpnService : VpnService(), Runnable {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var vpnThread: Thread? = null
    @Volatile
    private var isRunning = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP_VPN) {
            stopVpn()
            return START_NOT_STICKY
        }

        startVpn()
        return START_STICKY
    }

    private fun startVpn() {
        if (isRunning) return

        try {
            val builder = Builder()
                .setSession("KiddyTimeLocalVpn")
                .addAddress("10.0.0.2", 32)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("8.8.8.8")

            // Disallow KiddyTime app itself from going through local VPN loop to avoid self-blocking
            try {
                builder.addDisallowedApplication(packageName)
            } catch (e: Exception) {
                Log.w(TAG, "Could not disallow package: ${e.message}")
            }

            vpnInterface = builder.establish()
            if (vpnInterface != null) {
                isRunning = true
                vpnThread = Thread(this, "KiddyTimeVpnThread").also { it.start() }
                KiddyRepository.getInstance(this).setVpnEnabled(true)
                Log.i(TAG, "Local VPN started successfully.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to establish Local VPN interface", e)
            stopVpn()
        }
    }

    override fun run() {
        val pfd = vpnInterface ?: return
        val inputStream = FileInputStream(pfd.fileDescriptor)
        val buffer = ByteArray(32768)

        while (isRunning && !Thread.currentThread().isInterrupted) {
            try {
                val length = inputStream.read(buffer)
                if (length <= 0) {
                    Thread.sleep(100)
                }
            } catch (e: InterruptedException) {
                break
            } catch (e: IOException) {
                Log.e(TAG, "VPN read loop exception", e)
                break
            }
        }
    }

    private fun stopVpn() {
        isRunning = false
        vpnThread?.interrupt()
        vpnThread = null

        try {
            vpnInterface?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error closing VPN interface", e)
        }
        vpnInterface = null
        KiddyRepository.getInstance(this).setVpnEnabled(false)
        stopSelf()
        Log.i(TAG, "Local VPN stopped.")
    }

    override fun onDestroy() {
        super.onDestroy()
        stopVpn()
    }

    companion object {
        private const val TAG = "KidsLocalVpnService"
        const val ACTION_START_VPN = "com.urekadev.kiddytime.START_VPN"
        const val ACTION_STOP_VPN = "com.urekadev.kiddytime.STOP_VPN"

        fun start(context: Context) {
            val intent = Intent(context, KidsLocalVpnService::class.java).apply {
                action = ACTION_START_VPN
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, KidsLocalVpnService::class.java).apply {
                action = ACTION_STOP_VPN
            }
            context.startService(intent)
        }
    }
}
