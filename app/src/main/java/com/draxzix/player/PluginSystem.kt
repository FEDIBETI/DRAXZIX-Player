package com.draxzix.player

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class DraxPlugin(
    val id: String, val name: String, val description: String,
    val version: String, val author: String, val repositoryUrl: String,
    val enabled: Boolean = true, val installed: Boolean = false
)

class PluginRepository(context: Context) {
    private val prefs = context.getSharedPreferences("draxzix_plugins", Context.MODE_PRIVATE)
    fun installed() = read("installed")
    fun catalog() = read("catalog")
    fun repositories(): List<String> = runCatching {
        val a = JSONArray(prefs.getString("repositories", "[]"))
        (0 until a.length()).map { a.getString(it) }
    }.getOrDefault(emptyList())

    private fun read(key: String): List<DraxPlugin> = runCatching {
        val a = JSONArray(prefs.getString(key, "[]"))
        (0 until a.length()).mapNotNull { i ->
            val o = a.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id")
            if (id.isBlank()) return@mapNotNull null
            DraxPlugin(id, o.optString("name", id), o.optString("description"),
                o.optString("version", "0.0.0"), o.optString("author", "Unknown"),
                o.optString("repositoryUrl"), o.optBoolean("enabled", true),
                o.optBoolean("installed", key == "installed"))
        }
    }.getOrDefault(emptyList())

    private fun write(key: String, items: List<DraxPlugin>) {
        val a = JSONArray()
        items.forEach { p -> a.put(JSONObject().apply {
            put("id", p.id); put("name", p.name); put("description", p.description)
            put("version", p.version); put("author", p.author)
            put("repositoryUrl", p.repositoryUrl); put("enabled", p.enabled)
            put("installed", p.installed)
        }) }
        prefs.edit().putString(key, a.toString()).apply()
    }

    fun addRepository(url: String): Boolean {
        val value = url.trim()
        if (!value.startsWith("https://")) return false
        val a = JSONArray()
        (repositories() + value).distinct().forEach(a::put)
        prefs.edit().putString("repositories", a.toString()).apply()
        return true
    }
    fun removeRepository(url: String) {
        val a = JSONArray()
        repositories().filterNot { it == url }.forEach(a::put)
        prefs.edit().putString("repositories", a.toString()).apply()
    }
    fun install(plugin: DraxPlugin) {
        write("installed", installed().filterNot { it.id == plugin.id } +
            plugin.copy(installed = true, enabled = true))
    }
    fun setEnabled(id: String, enabled: Boolean) {
        write("installed", installed().map { if (it.id == id) it.copy(enabled = enabled) else it })
    }
    fun uninstall(id: String) { write("installed", installed().filterNot { it.id == id }) }
    fun replaceCatalog(items: List<DraxPlugin>) { write("catalog", items) }
}
