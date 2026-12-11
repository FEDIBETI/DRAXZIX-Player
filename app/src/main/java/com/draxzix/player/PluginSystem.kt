package com.draxzix.player

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

data class DraxPlugin(
    val id: String, val name: String, val description: String,
    val version: String, val author: String, val repositoryUrl: String,
    val enabled: Boolean = true, val installed: Boolean = false
)

private val builtInProviderPlugins = listOf(
    DraxPlugin("youtube", "YouTube", "Search and browse YouTube videos using supported playback.", "1.0.0", "DRAXZIX", "builtin://youtube"),
    DraxPlugin("archive", "Internet Archive", "Discover and play publicly accessible archive media.", "1.0.0", "DRAXZIX", "builtin://archive"),
    DraxPlugin("vimeo", "Vimeo", "Browse creative videos through supported Vimeo interfaces.", "1.0.0", "DRAXZIX", "builtin://vimeo"),
    DraxPlugin("dailymotion", "Dailymotion", "Discover videos through Dailymotion supported services.", "1.0.0", "DRAXZIX", "builtin://dailymotion"),
    DraxPlugin("peertube", "PeerTube", "Connect to federated PeerTube instances and public videos.", "1.0.0", "DRAXZIX", "builtin://peertube"),
    DraxPlugin("plex", "Plex", "Connect to your own Plex media library.", "1.0.0", "DRAXZIX", "builtin://plex"),
    DraxPlugin("jellyfin", "Jellyfin", "Connect to your own Jellyfin media server.", "1.0.0", "DRAXZIX", "builtin://jellyfin"),
    DraxPlugin("drive", "Google Drive", "Browse video files your Google account permits you to access.", "1.0.0", "DRAXZIX", "builtin://drive")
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

@androidx.compose.runtime.Composable
fun PluginStoreDialog(onDismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val store = androidx.compose.runtime.remember { PluginRepository(context) }
    var tab by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var installed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(store.installed()) }
    var catalog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(store.catalog().ifEmpty { builtInProviderPlugins.also { store.replaceCatalog(it) } }) }
    var repositories by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(store.repositories()) }
    var repositoryUrl by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var loading by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var status by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }

    fun refresh() {
        installed = store.installed()
        catalog = store.catalog()
        repositories = store.repositories()
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = androidx.compose.ui.graphics.Color(0xFF111827),
        title = {
            androidx.compose.material3.Text(
                "PLUGIN CENTER",
                color = androidx.compose.ui.graphics.Color.White
            )
        },
        text = {
            androidx.compose.foundation.layout.Column(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
            ) {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                ) {
                    val labels = listOf("STORE", "INSTALLED", "SOURCES")
                    for (index in labels.indices) {
                        val label = labels[index]
                        androidx.compose.material3.TextButton(onClick = { tab = index }) {
                            androidx.compose.material3.Text(
                                label,
                                color = if (tab == index) androidx.compose.ui.graphics.Color(0xFF2583FF)
                                else androidx.compose.ui.graphics.Color(0xFF9AA8BD)
                            )
                        }
                    }
                }

                when (tab) {
                    0 -> {
                        if (catalog.isEmpty()) {
                            androidx.compose.material3.Text(
                                "No plugins listed yet. Add a plugin repository under SOURCES to populate the Store.",
                                color = androidx.compose.ui.graphics.Color(0xFF9AA8BD)
                            )
                        }
                        for (plugin in catalog) {
                            val exists = installed.any { item -> item.id == plugin.id }
                            androidx.compose.foundation.layout.Column {
                                androidx.compose.material3.Text(
                                    plugin.name,
                                    color = androidx.compose.ui.graphics.Color.White
                                )
                                androidx.compose.material3.Text(
                                    "v${plugin.version} • ${plugin.author}\n${plugin.description}",
                                    color = androidx.compose.ui.graphics.Color(0xFF9AA8BD),
                                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                                )
                                if (plugin.repositoryUrl.startsWith("builtin://")) {
                                    androidx.compose.material3.Text(
                                        "OFFICIAL CONNECTOR LISTING - PROVIDER IMPLEMENTATION PHASE",
                                        color = androidx.compose.ui.graphics.Color(0xFF2583FF),
                                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall
                                    )
                                }
                                androidx.compose.material3.TextButton(
                                    enabled = !exists,
                                    onClick = {
                                        store.install(plugin)
                                        refresh()
                                    }
                                ) {
                                    androidx.compose.material3.Text(
                                        if (exists) "INSTALLED" else "INSTALL",
                                        color = androidx.compose.ui.graphics.Color(0xFF2583FF)
                                    )
                                }
                            }
                            androidx.compose.material3.HorizontalDivider(
                                color = androidx.compose.ui.graphics.Color(0xFF273449)
                            )
                        }
                    }
                    1 -> {
                        if (installed.isEmpty()) {
                            androidx.compose.material3.Text(
                                "No plugins installed.",
                                color = androidx.compose.ui.graphics.Color(0xFF9AA8BD)
                            )
                        }
                        for (plugin in installed) {
                            androidx.compose.foundation.layout.Row(
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                androidx.compose.foundation.layout.Column(
                                    modifier = androidx.compose.ui.Modifier.weight(1f)
                                ) {
                                    androidx.compose.material3.Text(
                                        plugin.name,
                                        color = androidx.compose.ui.graphics.Color.White
                                    )
                                    androidx.compose.material3.Text(
                                        "v${plugin.version} • ${plugin.author}",
                                        color = androidx.compose.ui.graphics.Color(0xFF9AA8BD),
                                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                                    )
                                }
                                androidx.compose.material3.Switch(
                                    checked = plugin.enabled,
                                    onCheckedChange = { enabled ->
                                        store.setEnabled(plugin.id, enabled)
                                        refresh()
                                    }
                                )
                                androidx.compose.material3.TextButton(
                                    onClick = {
                                        store.uninstall(plugin.id)
                                        refresh()
                                    }
                                ) {
                                    androidx.compose.material3.Text(
                                        "REMOVE",
                                        color = androidx.compose.ui.graphics.Color(0xFF9AA8BD)
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        androidx.compose.material3.Text(
                            "Repository JSON must contain a plugins array with id, name, description, version and author fields.",
                            color = androidx.compose.ui.graphics.Color(0xFF9AA8BD),
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                        )
                        androidx.compose.material3.OutlinedTextField(
                            value = repositoryUrl,
                            onValueChange = { repositoryUrl = it },
                            label = { androidx.compose.material3.Text("HTTPS repository URL") },
                            singleLine = true
                        )
                        androidx.compose.material3.Button(
                            enabled = !loading && repositoryUrl.trim().startsWith("https://"),
                            onClick = {
                                val sourceUrl = repositoryUrl.trim()
                                if (!store.addRepository(sourceUrl)) {
                                    status = "Only HTTPS repository URLs are allowed."
                                } else {
                                    refresh()
                                    loading = true
                                    status = "Fetching catalogue…"
                                    scope.launch {
                                        val result = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            runCatching {
                                                val connection = java.net.URL(sourceUrl).openConnection()
                                                connection.connectTimeout = 10000
                                                connection.readTimeout = 10000
                                                connection.getInputStream().bufferedReader().use { reader ->
                                                    reader.readText()
                                                }
                                            }
                                        }
                                        result.onSuccess { raw ->
                                            val parsedResult = runCatching {
                                                val root = JSONObject(raw)
                                                val array = root.getJSONArray("plugins")
                                                val parsed = mutableListOf<DraxPlugin>()
                                                for (i in 0 until array.length()) {
                                                    val item = array.optJSONObject(i) ?: continue
                                                    val id = item.optString("id")
                                                    val name = item.optString("name")
                                                    if (id.matches(Regex("[A-Za-z0-9._-]{2,100}")) && name.isNotBlank()) {
                                                        parsed.add(
                                                            DraxPlugin(
                                                                id = id,
                                                                name = name,
                                                                description = item.optString("description"),
                                                                version = item.optString("version", "1.0.0"),
                                                                author = item.optString("author", "Community"),
                                                                repositoryUrl = sourceUrl
                                                            )
                                                        )
                                                    }
                                                }
                                                parsed
                                            }
                                            parsedResult.onSuccess { parsed ->
                                                store.replaceCatalog((catalog + parsed).distinctBy { it.id })
                                                refresh()
                                                status = "Loaded ${parsed.size} plugin listing(s)."
                                            }.onFailure {
                                                status = "Invalid repository format."
                                            }
                                        }.onFailure {
                                            status = "Could not load repository. Check the URL and try again."
                                        }
                                        loading = false
                                    }
                                }
                            }
                        ) {
                            androidx.compose.material3.Text(
                                if (loading) "LOADING…" else "ADD & LOAD SOURCE"
                            )
                        }

                        for (source in repositories) {
                            androidx.compose.foundation.layout.Row(
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                androidx.compose.material3.Text(
                                    source,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    modifier = androidx.compose.ui.Modifier.weight(1f),
                                    maxLines = 2
                                )
                                androidx.compose.material3.TextButton(
                                    onClick = {
                                        store.removeRepository(source)
                                        refresh()
                                    }
                                ) {
                                    androidx.compose.material3.Text("REMOVE")
                                }
                            }
                        }
                        if (status.isNotBlank()) {
                            androidx.compose.material3.Text(
                                status,
                                color = androidx.compose.ui.graphics.Color(0xFF2583FF)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                androidx.compose.material3.Text(
                    "CLOSE",
                    color = androidx.compose.ui.graphics.Color(0xFF2583FF)
                )
            }
        }
    )
}
