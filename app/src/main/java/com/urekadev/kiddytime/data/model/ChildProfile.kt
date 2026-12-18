package com.urekadev.kiddytime.data.model

import org.json.JSONArray
import org.json.JSONObject

data class ChildProfile(
    val id: String,
    val name: String,
    val avatarIcon: String = "avatar_bear",
    val dailyLimitMinutes: Int = 60,
    val usedMinutesToday: Int = 0,
    val whitelistedPackages: Set<String> = emptySet(),
    val isActive: Boolean = false,
    val lastUsedDate: String = "",
    // 7-day schedule limits (1 = Monday through 7 = Sunday)
    val dayLimits: Map<Int, Int> = emptyMap(),
    // Allowed time window (startTime and endTime, e.g. "00:00" to "23:59")
    val startTime: String = "00:00",
    val endTime: String = "23:59",
    // Session-based rest settings
    val continuousPlayMinutes: Int = 60,
    val restDurationMinutes: Int = 10,
    // Network blocking options during screen time limit reached
    val blockWifi: Boolean = false,
    val blockMobileData: Boolean = false
) {
    fun toJsonObject(): JSONObject {
        val json = JSONObject()
        json.put("id", id)
        json.put("name", name)
        json.put("avatarIcon", avatarIcon)
        json.put("dailyLimitMinutes", dailyLimitMinutes)
        json.put("usedMinutesToday", usedMinutesToday)
        val pkgArray = JSONArray()
        whitelistedPackages.forEach { pkgArray.put(it) }
        json.put("whitelistedPackages", pkgArray)
        json.put("isActive", isActive)
        json.put("lastUsedDate", lastUsedDate)

        // dayLimits
        val dayLimitsObj = JSONObject()
        dayLimits.forEach { (day, limit) ->
            dayLimitsObj.put(day.toString(), limit)
        }
        json.put("dayLimits", dayLimitsObj)
        json.put("startTime", startTime)
        json.put("endTime", endTime)
        json.put("continuousPlayMinutes", continuousPlayMinutes)
        json.put("restDurationMinutes", restDurationMinutes)
        json.put("blockWifi", blockWifi)
        json.put("blockMobileData", blockMobileData)

        return json
    }

    companion object {
        fun fromJsonObject(json: JSONObject): ChildProfile {
            val id = json.optString("id", "")
            val name = json.optString("name", "Child")
            val avatarIcon = json.optString("avatarIcon", "avatar_bear")
            val dailyLimitMinutes = json.optInt("dailyLimitMinutes", 60)
            val usedMinutesToday = json.optInt("usedMinutesToday", 0)
            val pkgArray = json.optJSONArray("whitelistedPackages")
            val pkgSet = mutableSetOf<String>()
            if (pkgArray != null) {
                for (i in 0 until pkgArray.length()) {
                    val pkg = pkgArray.optString(i)
                    if (pkg.isNotEmpty()) {
                        pkgSet.add(pkg)
                    }
                }
            }
            val isActive = json.optBoolean("isActive", false)
            val lastUsedDate = json.optString("lastUsedDate", "")

            // dayLimits
            val dayLimits = mutableMapOf<Int, Int>()
            val dayLimitsObj = json.optJSONObject("dayLimits")
            if (dayLimitsObj != null) {
                val keys = dayLimitsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val dayInt = key.toIntOrNull()
                    if (dayInt != null) {
                        dayLimits[dayInt] = dayLimitsObj.optInt(key, 60)
                    }
                }
            }

            val startTime = json.optString("startTime", "00:00")
            val endTime = json.optString("endTime", "23:59")
            val continuousPlayMinutes = json.optInt("continuousPlayMinutes", 60)
            val restDurationMinutes = json.optInt("restDurationMinutes", 10)
            val blockWifi = json.optBoolean("blockWifi", false)
            val blockMobileData = json.optBoolean("blockMobileData", false)

            return ChildProfile(
                id = id,
                name = name,
                avatarIcon = avatarIcon,
                dailyLimitMinutes = dailyLimitMinutes,
                usedMinutesToday = usedMinutesToday,
                whitelistedPackages = pkgSet,
                isActive = isActive,
                lastUsedDate = lastUsedDate,
                dayLimits = dayLimits,
                startTime = startTime,
                endTime = endTime,
                continuousPlayMinutes = continuousPlayMinutes,
                restDurationMinutes = restDurationMinutes,
                blockWifi = blockWifi,
                blockMobileData = blockMobileData
            )
        }
    }
}
