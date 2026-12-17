package com.urekadev.kiddytime

import com.urekadev.kiddytime.data.model.ChildProfile
import com.urekadev.kiddytime.data.model.WhitelistedApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentDashboardUnitTest {

    @Test
    fun childProfile_dataClass_copyAndState() {
        val original = ChildProfile(
            id = "prof_123",
            name = "Sarah",
            avatarIcon = "avatar_rabbit",
            dailyLimitMinutes = 90,
            usedMinutesToday = 30,
            whitelistedPackages = setOf("com.example.app1", "com.example.app2"),
            isActive = true,
            lastUsedDate = "2026-03-30"
        )

        val updated = original.copy(
            dailyLimitMinutes = 120,
            usedMinutesToday = 45
        )

        assertEquals("prof_123", updated.id)
        assertEquals("Sarah", updated.name)
        assertEquals(120, updated.dailyLimitMinutes)
        assertEquals(45, updated.usedMinutesToday)
        assertTrue(updated.isActive)
    }

    @Test
    fun whitelistedApp_dataClass_copyAndState() {
        val app = WhitelistedApp(
            packageName = "com.google.android.youtube.kids",
            appName = "YouTube Kids",
            iconResource = "ic_youtube",
            category = "Media",
            isAllowed = true
        )

        val blockedApp = app.copy(isAllowed = false)

        assertEquals("com.google.android.youtube.kids", blockedApp.packageName)
        assertEquals("YouTube Kids", blockedApp.appName)
        assertEquals("Media", blockedApp.category)
        assertTrue(!blockedApp.isAllowed)
    }

    @Test
    fun appCategorization_logic() {
        fun determineCategory(packageName: String, appName: String): String {
            val lowerPkg = packageName.lowercase()
            val lowerName = appName.lowercase()
            return when {
                lowerPkg.contains("game") || lowerName.contains("game") -> "Games"
                lowerPkg.contains("learn") || lowerPkg.contains("edu") || lowerName.contains("learn") || lowerName.contains("duolingo") -> "Education"
                lowerPkg.contains("youtube") || lowerName.contains("kids") -> "Media"
                lowerPkg.contains("camera") || lowerPkg.contains("clock") -> "Utility"
                else -> "Other"
            }
        }

        assertEquals("Games", determineCategory("com.mojang.minecraft", "Minecraft Game"))
        assertEquals("Education", determineCategory("com.duolingo", "Duolingo Learn"))
        assertEquals("Media", determineCategory("com.google.android.youtube.kids", "YouTube Kids"))
        assertEquals("Utility", determineCategory("com.android.camera", "Camera"))
        assertEquals("Other", determineCategory("com.unknown.app", "Random App"))
    }

    @Test
    fun dailyLimitPercentage_calculation() {
        val profile = ChildProfile(
            id = "p1",
            name = "Alex",
            dailyLimitMinutes = 120,
            usedMinutesToday = 90
        )

        val progress = (profile.usedMinutesToday.toFloat() / profile.dailyLimitMinutes.toFloat()).coerceIn(0f, 1f)
        assertEquals(0.75f, progress, 0.01f)

        val remaining = (profile.dailyLimitMinutes - profile.usedMinutesToday).coerceAtLeast(0)
        assertEquals(30, remaining)
    }

    @Test
    fun profileList_activeProfileSelection() {
        val profiles = listOf(
            ChildProfile(id = "p1", name = "Kid 1", isActive = true),
            ChildProfile(id = "p2", name = "Kid 2", isActive = false)
        )

        val active = profiles.find { it.isActive }
        assertNotNull(active)
        assertEquals("p1", active?.id)

        // Switch active
        val updated = profiles.map { it.copy(isActive = (it.id == "p2")) }
        val newActive = updated.find { it.isActive }
        assertEquals("p2", newActive?.id)
    }
}
