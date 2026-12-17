package com.urekadev.kiddytime.data.model

import org.json.JSONObject

data class WhitelistedApp(
    val packageName: String,
    val appName: String,
    val iconResource: String = "",
    val category: String = "Education",
    val isAllowed: Boolean = true
) {
    fun toJsonObject(): JSONObject {
        val json = JSONObject()
        json.put("packageName", packageName)
        json.put("appName", appName)
        json.put("iconResource", iconResource)
        json.put("category", category)
        json.put("isAllowed", isAllowed)
        return json
    }

    companion object {
        fun fromJsonObject(json: JSONObject): WhitelistedApp {
            return WhitelistedApp(
                packageName = json.optString("packageName", ""),
                appName = json.optString("appName", ""),
                iconResource = json.optString("iconResource", ""),
                category = json.optString("category", "Education"),
                isAllowed = json.optBoolean("isAllowed", true)
            )
        }
    }
}
