package com.urekadev.kiddytime.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.urekadev.kiddytime.data.model.ChildProfile
import com.urekadev.kiddytime.data.model.LauncherThemeMode
import com.urekadev.kiddytime.data.model.WallpaperTheme
import com.urekadev.kiddytime.data.model.WhitelistedApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class KiddyRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _profiles = MutableStateFlow<List<ChildProfile>>(emptyList())
    val profiles: StateFlow<List<ChildProfile>> = _profiles.asStateFlow()

    private val _activeProfile = MutableStateFlow<ChildProfile?>(null)
    val activeProfile: StateFlow<ChildProfile?> = _activeProfile.asStateFlow()

    private val _whitelistedApps = MutableStateFlow<List<WhitelistedApp>>(emptyList())
    val whitelistedApps: StateFlow<List<WhitelistedApp>> = _whitelistedApps.asStateFlow()

    private val _isParentalControlActive = MutableStateFlow(true)
    val isParentalControlActive: StateFlow<Boolean> = _isParentalControlActive.asStateFlow()

    private val _isKidsModeActive = MutableStateFlow(false)
    val isKidsModeActive: StateFlow<Boolean> = _isKidsModeActive.asStateFlow()

    fun setKidsModeActive(active: Boolean) {
        _isKidsModeActive.value = active
    }

    private val _isLaunchingApp = MutableStateFlow(false)
    val isLaunchingApp: StateFlow<Boolean> = _isLaunchingApp.asStateFlow()

    fun setLaunchingApp(launching: Boolean) {
        _isLaunchingApp.value = launching
    }

    private val _isVpnEnabled = MutableStateFlow(false)
    val isVpnEnabled: StateFlow<Boolean> = _isVpnEnabled.asStateFlow()

    private val _selectedWallpaper = MutableStateFlow<WallpaperTheme>(WallpaperTheme.SKY_BLUE_CLOUD)
    val selectedWallpaper: StateFlow<WallpaperTheme> = _selectedWallpaper.asStateFlow()

    private val _launcherThemeMode = MutableStateFlow<LauncherThemeMode>(LauncherThemeMode.SYSTEM)
    val launcherThemeMode: StateFlow<LauncherThemeMode> = _launcherThemeMode.asStateFlow()

    private val _temporarilyUnlockedPackages = MutableStateFlow<Set<String>>(emptySet())
    val temporarilyUnlockedPackages: StateFlow<Set<String>> = _temporarilyUnlockedPackages.asStateFlow()

    fun temporarilyUnlockPackage(packageName: String) {
        if (packageName.isBlank()) return
        val current = _temporarilyUnlockedPackages.value.toMutableSet()
        current.add(packageName)
        _temporarilyUnlockedPackages.value = current
    }

    fun isTemporarilyUnlocked(packageName: String): Boolean {
        return _temporarilyUnlockedPackages.value.contains(packageName)
    }

    init {
        loadData()
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun loadData() {
        val today = getTodayDateString()

        // 1. Load profiles
        val profilesJsonStr = prefs.getString(KEY_PROFILES, null)
        var loadedProfiles: List<ChildProfile> = if (!profilesJsonStr.isNullOrEmpty()) {
            try {
                val array = JSONArray(profilesJsonStr)
                val list = mutableListOf<ChildProfile>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(ChildProfile.fromJsonObject(obj))
                }
                list.ifEmpty { createDefaultProfiles() }
            } catch (e: Exception) {
                createDefaultProfiles()
            }
        } else {
            createDefaultProfiles()
        }

        // Reset daily usage if date changed
        loadedProfiles = loadedProfiles.map { profile ->
            if (profile.lastUsedDate != today) {
                profile.copy(usedMinutesToday = 0, lastUsedDate = today)
            } else {
                profile
            }
        }

        _profiles.value = loadedProfiles

        // 2. Load active profile ID or pick default
        val activeId = prefs.getString(KEY_ACTIVE_PROFILE_ID, null)
        val currentActive = loadedProfiles.find { it.id == activeId }
            ?: loadedProfiles.find { it.isActive }
            ?: loadedProfiles.firstOrNull()

        _activeProfile.value = currentActive

        // 3. Load whitelisted apps
        val appsJsonStr = prefs.getString(KEY_WHITELISTED_APPS, null)
        val loadedApps: List<WhitelistedApp> = if (!appsJsonStr.isNullOrEmpty()) {
            try {
                val array = JSONArray(appsJsonStr)
                val list = mutableListOf<WhitelistedApp>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(WhitelistedApp.fromJsonObject(obj))
                }
                list.ifEmpty { createDefaultWhitelistedApps() }
            } catch (e: Exception) {
                createDefaultWhitelistedApps()
            }
        } else {
            createDefaultWhitelistedApps()
        }
        _whitelistedApps.value = loadedApps

        // 4. Load boolean flags & themes
        _isParentalControlActive.value = prefs.getBoolean(KEY_PARENTAL_CONTROL_ACTIVE, true)
        _isVpnEnabled.value = prefs.getBoolean(KEY_VPN_ENABLED, false)

        val wallpaperId = prefs.getString(KEY_WALLPAPER_THEME, WallpaperTheme.SKY_BLUE_CLOUD.id)
        _selectedWallpaper.value = WallpaperTheme.fromId(wallpaperId)

        val themeModeStr = prefs.getString(KEY_LAUNCHER_THEME_MODE, LauncherThemeMode.SYSTEM.name)
        _launcherThemeMode.value = LauncherThemeMode.fromString(themeModeStr)

        saveProfiles(loadedProfiles)
    }

    private fun createDefaultProfiles(): List<ChildProfile> {
        val today = getTodayDateString()
        val defaultWhitelisted = setOf(
            "com.urekadev.kiddytime",
            "com.google.android.youtube.kids",
            "com.android.calculator2",
            "com.google.android.calculator",
            "com.android.camera",
            "com.google.android.GoogleCamera",
            "com.android.settings"
        )
        val defaultProfile = ChildProfile(
            id = "profile_1",
            name = "Kiddo",
            avatarIcon = "avatar_bear",
            dailyLimitMinutes = 60,
            usedMinutesToday = 0,
            whitelistedPackages = defaultWhitelisted,
            isActive = true,
            lastUsedDate = today,
            dayLimits = (1..7).associateWith { 60 },
            startTime = "00:00",
            endTime = "23:59",
            continuousPlayMinutes = 60,
            restDurationMinutes = 10,
            blockWifi = false,
            blockMobileData = false
        )
        return listOf(defaultProfile)
    }

    private fun createDefaultWhitelistedApps(): List<WhitelistedApp> {
        return listOf(
            WhitelistedApp("com.urekadev.kiddytime", "Kiddy Time", "ic_launcher", "System", true),
            WhitelistedApp("com.google.android.youtube.kids", "YouTube Kids", "ic_youtube", "Entertainment", true),
            WhitelistedApp("com.google.android.calculator", "Calculator", "ic_calculator", "Education", true),
            WhitelistedApp("com.android.camera", "Camera", "ic_camera", "Utility", true)
        )
    }

    private fun saveProfiles(list: List<ChildProfile>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJsonObject()) }
        val editor = prefs.edit()
        editor?.putString(KEY_PROFILES, array.toString())
        editor?.apply()
    }

    private fun saveWhitelistedApps(list: List<WhitelistedApp>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJsonObject()) }
        val editor = prefs.edit()
        editor?.putString(KEY_WHITELISTED_APPS, array.toString())
        editor?.apply()
    }

    // Public API

    fun saveChildProfile(profile: ChildProfile) {
        val currentList = _profiles.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == profile.id }
        if (index >= 0) {
            currentList[index] = profile
        } else {
            currentList.add(profile)
        }
        _profiles.value = currentList
        saveProfiles(currentList)

        if (_activeProfile.value?.id == profile.id || _activeProfile.value == null) {
            _activeProfile.value = profile
            val editor = prefs.edit()
            editor?.putString(KEY_ACTIVE_PROFILE_ID, profile.id)
            editor?.apply()
        }
    }

    fun deleteProfile(profileId: String) {
        val currentList = _profiles.value.filterNot { it.id == profileId }
        _profiles.value = currentList
        saveProfiles(currentList)

        if (_activeProfile.value?.id == profileId) {
            val newActive = currentList.firstOrNull()
            _activeProfile.value = newActive
            val editor = prefs.edit()
            editor?.putString(KEY_ACTIVE_PROFILE_ID, newActive?.id)
            editor?.apply()
        }
    }

    fun setActiveProfile(profileId: String) {
        val profile = _profiles.value.find { it.id == profileId } ?: return
        val updatedProfiles = _profiles.value.map {
            it.copy(isActive = (it.id == profileId))
        }
        _profiles.value = updatedProfiles
        _activeProfile.value = profile
        saveProfiles(updatedProfiles)
        val editor = prefs.edit()
        editor?.putString(KEY_ACTIVE_PROFILE_ID, profileId)
        editor?.apply()
    }

    fun setParentalControlActive(active: Boolean) {
        _isParentalControlActive.value = active
        val editor = prefs.edit()
        editor?.putBoolean(KEY_PARENTAL_CONTROL_ACTIVE, active)
        editor?.apply()
    }

    fun setVpnEnabled(enabled: Boolean) {
        _isVpnEnabled.value = enabled
        val editor = prefs.edit()
        editor?.putBoolean(KEY_VPN_ENABLED, enabled)
        editor?.apply()
    }

    fun updateWhitelistedApps(apps: List<WhitelistedApp>) {
        _whitelistedApps.value = apps
        saveWhitelistedApps(apps)
    }

    fun toggleAppWhitelisted(packageName: String, isAllowed: Boolean) {
        val apps = _whitelistedApps.value.toMutableList()
        val idx = apps.indexOfFirst { it.packageName == packageName }
        if (idx >= 0) {
            apps[idx] = apps[idx].copy(isAllowed = isAllowed)
        } else {
            apps.add(WhitelistedApp(packageName, packageName, "", "Other", isAllowed))
        }
        _whitelistedApps.value = apps
        saveWhitelistedApps(apps)

        val active = _activeProfile.value ?: return
        val currentSet = active.whitelistedPackages.toMutableSet()
        if (isAllowed) {
            currentSet.add(packageName)
        } else {
            currentSet.remove(packageName)
        }
        val updatedActive = active.copy(whitelistedPackages = currentSet)
        saveChildProfile(updatedActive)
    }

    fun isPackageAllowed(packageName: String): Boolean {
        if (packageName == appContext.packageName || packageName == "com.urekadev.kiddytime") {
            return true
        }

        if (packageName == "com.android.systemui" || packageName == "com.google.android.inputmethod.latin") {
            return true
        }

        if (isTemporarilyUnlocked(packageName)) {
            return true
        }

        val active = _activeProfile.value ?: return true
        if (active.whitelistedPackages.contains(packageName)) {
            return true
        }

        val appInGlobal = _whitelistedApps.value.find { it.packageName == packageName }
        return appInGlobal?.isAllowed == true
    }

    fun getTodayLimit(profile: ChildProfile): Int {
        val cal = Calendar.getInstance()
        val calDay = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun, 2=Mon...7=Sat
        val isoDay = if (calDay == Calendar.SUNDAY) 7 else calDay - 1 // 1=Mon..7=Sun
        return profile.dayLimits[isoDay] ?: profile.dailyLimitMinutes
    }

    fun isWithinAllowedTimeWindow(profile: ChildProfile): Boolean {
        if (profile.startTime.isBlank() || profile.endTime.isBlank()) return true
        return try {
            val now = Calendar.getInstance()
            val currentMins = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            val startParts = profile.startTime.split(":")
            val startMins = startParts[0].toInt() * 60 + startParts[1].toInt()
            val endParts = profile.endTime.split(":")
            val endMins = endParts[0].toInt() * 60 + endParts[1].toInt()
            currentMins in startMins..endMins
        } catch (e: Exception) {
            true
        }
    }

    fun incrementUsedMinutes(minutes: Int = 1) {
        val today = getTodayDateString()
        val active = _activeProfile.value ?: return

        val updatedUsed = if (active.lastUsedDate != today) {
            minutes
        } else {
            active.usedMinutesToday + minutes
        }

        val updatedProfile = active.copy(
            usedMinutesToday = updatedUsed,
            lastUsedDate = today
        )
        saveChildProfile(updatedProfile)
    }

    fun resetDailyTimeUsage(profileId: String) {
        val profile = _profiles.value.find { it.id == profileId } ?: return
        val updated = profile.copy(usedMinutesToday = 0, lastUsedDate = getTodayDateString())
        saveChildProfile(updated)
    }

    fun addExtraMinutes(profileId: String, extraMinutes: Int) {
        val profile = _profiles.value.find { it.id == profileId } ?: return
        val updated = profile.copy(
            dailyLimitMinutes = profile.dailyLimitMinutes + extraMinutes
        )
        saveChildProfile(updated)
    }

    fun setWallpaperTheme(wallpaper: WallpaperTheme) {
        _selectedWallpaper.value = wallpaper
        val editor = prefs.edit()
        editor?.putString(KEY_WALLPAPER_THEME, wallpaper.id)
        editor?.apply()
    }

    fun setLauncherThemeMode(mode: LauncherThemeMode) {
        _launcherThemeMode.value = mode
        val editor = prefs.edit()
        editor?.putString(KEY_LAUNCHER_THEME_MODE, mode.name)
        editor?.apply()
    }

    companion object {
        private const val PREFS_NAME = "kiddy_time_repository_prefs"
        private const val KEY_PROFILES = "child_profiles"
        private const val KEY_ACTIVE_PROFILE_ID = "active_profile_id"
        private const val KEY_WHITELISTED_APPS = "whitelisted_apps"
        private const val KEY_PARENTAL_CONTROL_ACTIVE = "parental_control_active"
        private const val KEY_VPN_ENABLED = "vpn_enabled"
        private const val KEY_WALLPAPER_THEME = "selected_wallpaper_theme"
        private const val KEY_LAUNCHER_THEME_MODE = "launcher_theme_mode"

        @Volatile
        private var instance: KiddyRepository? = null

        fun getInstance(context: Context): KiddyRepository {
            return instance ?: synchronized(this) {
                instance ?: KiddyRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
