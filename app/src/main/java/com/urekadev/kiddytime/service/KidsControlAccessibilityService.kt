package com.urekadev.kiddytime.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import com.urekadev.kiddytime.data.repository.KiddyRepository
import com.urekadev.kiddytime.ui.LockOverlayActivity

class KidsControlAccessibilityService : AccessibilityService() {

    private lateinit var repository: KiddyRepository
    private lateinit var timeTracker: ScreenTimeTracker

    override fun onCreate() {
        super.onCreate()
        repository = KiddyRepository.getInstance(this)
        timeTracker = ScreenTimeTracker.getInstance(this)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
            notificationTimeout = 100
        }
        this.serviceInfo = info
        timeTracker.startTracking()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val packageName = event.packageName?.toString() ?: return
        if (packageName.isBlank()) return

        val isControlActive = repository.isParentalControlActive.value
        if (!isControlActive) return

        // If Kids Mode is not active (parent is in settings/dashboard), allow all apps to run without restrictions
        if (!repository.isKidsModeActive.value) return

        val className = event.className?.toString() ?: ""

        // 1. Block System Settings and Quick Settings / Notification Shade tampering in Kids Mode
        if (packageName == "com.android.settings") {
            performGlobalAction(GLOBAL_ACTION_HOME)
            LockOverlayActivity.start(
                context = this,
                reason = LockOverlayActivity.REASON_APP_BLOCKED,
                packageName = packageName
            )
            return
        }

        if (packageName == "com.android.systemui") {
            if (className.contains("NotificationShade") ||
                className.contains("QuickSettings") ||
                className.contains("StatusBar") ||
                className.contains("Panel") ||
                className.contains("Expanded") ||
                event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED ||
                event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                performGlobalAction(GLOBAL_ACTION_HOME)
                return
            }
        }

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            checkAndEnforceAppControl(packageName)
        }
    }

    private fun checkAndEnforceAppControl(packageName: String) {
        val activeProfile = repository.activeProfile.value ?: return

        // 0. Check if package is temporarily unlocked via PIN entry
        if (repository.isTemporarilyUnlocked(packageName)) {
            return
        }

        // 1. Check if daily screen time limit is reached
        if (timeTracker.isLimitReached(activeProfile)) {
            if (packageName != applicationContext.packageName &&
                packageName != "com.urekadev.kiddytime" &&
                packageName != "com.android.systemui"
            ) {
                LockOverlayActivity.start(
                    context = this,
                    reason = LockOverlayActivity.REASON_TIME_LIMIT_EXCEEDED,
                    packageName = packageName
                )
            }
            return
        }

        // 2. Check if allowed time window is active
        if (!repository.isWithinAllowedTimeWindow(activeProfile)) {
            if (packageName != applicationContext.packageName &&
                packageName != "com.urekadev.kiddytime" &&
                packageName != "com.android.systemui"
            ) {
                LockOverlayActivity.start(
                    context = this,
                    reason = LockOverlayActivity.REASON_TIME_LIMIT_EXCEEDED,
                    packageName = packageName
                )
            }
            return
        }

        // 3. Check if the current app is whitelisted
        val isAllowed = repository.isPackageAllowed(packageName)
        if (!isAllowed) {
            LockOverlayActivity.start(
                context = this,
                reason = LockOverlayActivity.REASON_APP_BLOCKED,
                packageName = packageName
            )
        }
    }

    override fun onInterrupt() {
        timeTracker.stopTracking()
    }

    override fun onDestroy() {
        super.onDestroy()
        timeTracker.stopTracking()
    }
}
