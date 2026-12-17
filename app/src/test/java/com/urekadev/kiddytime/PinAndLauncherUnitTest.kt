package com.urekadev.kiddytime

import com.urekadev.kiddytime.data.model.ChildProfile
import com.urekadev.kiddytime.data.repository.ParentPinManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinAndLauncherUnitTest {

    @Test
    fun defaultPin_isCorrect() {
        assertEquals("1234", ParentPinManager.DEFAULT_PIN)
    }

    @Test
    fun pinValidation_trimmingLogic() {
        val currentPin = "1234 "
        val inputPin = " 1234"
        assertTrue(currentPin.trim() == inputPin.trim())
    }

    @Test
    fun childProfile_remainingMinutes_calculation() {
        val profile = ChildProfile(
            id = "test_profile",
            name = "Test Kid",
            dailyLimitMinutes = 60,
            usedMinutesToday = 45
        )

        val remaining = (profile.dailyLimitMinutes - profile.usedMinutesToday).coerceAtLeast(0)
        assertEquals(15, remaining)
    }

    @Test
    fun childProfile_limitReached_whenUsedEqualsLimit() {
        val profile = ChildProfile(
            id = "test_profile",
            name = "Test Kid",
            dailyLimitMinutes = 60,
            usedMinutesToday = 60
        )

        val isLimitReached = profile.usedMinutesToday >= profile.dailyLimitMinutes
        assertTrue(isLimitReached)
    }

    @Test
    fun childProfile_limitNotReached_whenUsedLessThanLimit() {
        val profile = ChildProfile(
            id = "test_profile",
            name = "Test Kid",
            dailyLimitMinutes = 60,
            usedMinutesToday = 30
        )

        val isLimitReached = profile.usedMinutesToday >= profile.dailyLimitMinutes
        assertFalse(isLimitReached)
    }

    @Test
    fun childProfile_dayLimitsAndSessionRest_defaults() {
        val profile = ChildProfile(
            id = "profile_new",
            name = "Smart Kid",
            dayLimits = mapOf(1 to 90, 2 to 60),
            continuousPlayMinutes = 45,
            restDurationMinutes = 15,
            startTime = "08:00",
            endTime = "20:00"
        )

        assertEquals(90, profile.dayLimits[1])
        assertEquals(60, profile.dayLimits[2])
        assertEquals(45, profile.continuousPlayMinutes)
        assertEquals(15, profile.restDurationMinutes)
        assertEquals("08:00", profile.startTime)
        assertEquals("20:00", profile.endTime)
    }
}
