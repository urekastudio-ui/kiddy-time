package com.urekadev.kiddytime.service

import android.content.Context
import com.urekadev.kiddytime.data.model.ChildProfile
import com.urekadev.kiddytime.data.repository.KiddyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScreenTimeTracker private constructor(context: Context) {

    private val repository = KiddyRepository.getInstance(context.applicationContext)
    private val scope = CoroutineScope(Dispatchers.Default)
    private var trackingJob: Job? = null

    private val _isLimitReachedState = MutableStateFlow(false)
    val isLimitReachedState: StateFlow<Boolean> = _isLimitReachedState.asStateFlow()

    private val _isRestRequiredState = MutableStateFlow(false)
    val isRestRequiredState: StateFlow<Boolean> = _isRestRequiredState.asStateFlow()

    private var currentSessionMinutes = 0

    fun isLimitReached(profile: ChildProfile?): Boolean {
        if (profile == null) return false
        val todayLimit = repository.getTodayLimit(profile)
        if (todayLimit <= 0) return false
        return profile.usedMinutesToday >= todayLimit
    }

    fun getRemainingMinutes(profile: ChildProfile?): Int {
        if (profile == null) return 0
        val todayLimit = repository.getTodayLimit(profile)
        val remaining = todayLimit - profile.usedMinutesToday
        return if (remaining > 0) remaining else 0
    }

    fun startTracking() {
        if (trackingJob?.isActive == true) return

        trackingJob = scope.launch {
            while (true) {
                // Delay 60 seconds per tick
                delay(60_000L)
                val active = repository.activeProfile.value
                val isControlActive = repository.isParentalControlActive.value

                if (active != null && isControlActive) {
                    // If rest overlay is active, rest time does not count towards daily screen time limit
                    if (_isRestRequiredState.value) {
                        continue
                    }

                    // Check allowed time window
                    if (!repository.isWithinAllowedTimeWindow(active)) {
                        _isLimitReachedState.value = true
                        continue
                    }

                    repository.incrementUsedMinutes(1)
                    currentSessionMinutes++

                    val updatedActive = repository.activeProfile.value
                    if (updatedActive != null) {
                        if (currentSessionMinutes >= updatedActive.continuousPlayMinutes) {
                            _isRestRequiredState.value = true
                        }
                        if (isLimitReached(updatedActive)) {
                            _isLimitReachedState.value = true
                        }
                    }
                }
            }
        }
    }

    fun stopTracking() {
        trackingJob?.cancel()
        trackingJob = null
    }

    fun resetSessionRest() {
        currentSessionMinutes = 0
        _isRestRequiredState.value = false
    }

    fun checkAndResetLimitState(profile: ChildProfile?) {
        _isLimitReachedState.value = isLimitReached(profile)
    }

    companion object {
        @Volatile
        private var instance: ScreenTimeTracker? = null

        fun getInstance(context: Context): ScreenTimeTracker {
            return instance ?: synchronized(this) {
                instance ?: ScreenTimeTracker(context.applicationContext).also { instance = it }
            }
        }
    }
}
