package com.draxzix.player

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val CommunityPanel = Color(0xFF111827)
private val CommunityBlue = Color(0xFF2583FF)
private val CommunityMuted = Color(0xFF9AA8BD)

@Composable
fun CommunityPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommunityPanel,
        title = {
            Text("COMMUNITY PLUGIN POLICY", color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Independent projects, independently maintained.",
                    color = CommunityBlue,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Community plugins are created and maintained by third-party developers. " +
                        "They are not official DRAXZIX products unless clearly marked as official.",
                    color = Color.White
                )
                HorizontalDivider(color = Color(0xFF273449))
                Text("THIRD-PARTY CONTENT", color = CommunityBlue, fontWeight = FontWeight.Bold)
                Text(
                    "A plugin listing does not mean DRAXZIX owns, operates, verifies, or endorses " +
                        "the plugin or the content it points to. Plugin names, logos, descriptions, " +
                        "catalogues and media remain the responsibility of their respective providers.",
                    color = CommunityMuted
                )
                Text("COPYRIGHT AND PERMISSIONS", color = CommunityBlue, fontWeight = FontWeight.Bold)
                Text(
                    "Plugin developers are responsible for obtaining the rights, licences and " +
                        "permissions required for the content and services their plugins access. " +
                        "Users should check the laws and terms that apply where they live.",
                    color = CommunityMuted
                )
                Text("REPORTS AND REMOVALS", color = CommunityBlue, fontWeight = FontWeight.Bold)
                Text(
                    "Users and rights holders can report a plugin for review. DRAXZIX may restrict, " +
                        "disable or remove listings that appear to violate this policy or applicable " +
                        "requirements. A report is a request for review, not a finding of infringement.",
                    color = CommunityMuted
                )
                Text("NO BLANKET LEGAL GUARANTEE", color = CommunityBlue, fontWeight = FontWeight.Bold)
                Text(
                    "This notice explains the distinction between official DRAXZIX features and " +
                        "independent community projects. It does not waive rights, exclude duties " +
                        "that cannot legally be excluded, or guarantee that any plugin or its content " +
                        "is lawful, safe, accurate or available.",
                    color = CommunityMuted
                )
                Text(
                    "Community plugins are metadata listings only in this version. DRAXZIX does not " +
                        "execute downloaded plugin code.",
                    color = CommunityMuted,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("GOT IT", color = CommunityBlue)
            }
        }
    )
}

fun reportCommunityPlugin(context: Context, plugin: DraxPlugin) {
    val subject = "DRAXZIX community plugin report: ${plugin.name}"
    val body = """
Please review this community plugin listing.

Plugin: ${plugin.name}
Plugin ID: ${plugin.id}
Developer: ${plugin.author}
Version: ${plugin.version}
Source: ${plugin.repositoryUrl}

Reason for report:
[Describe the copyright, policy, safety, or other concern]

Relevant links or evidence:
[Add links or details]

I understand this report is a request for review and not a legal determination.
""".trimIndent()
    val reportUri = Uri.parse("mailto:nee65578@gmail.com").buildUpon()
        .appendQueryParameter("subject", subject)
        .appendQueryParameter("body", body)
        .build()
    runCatching {
        context.startActivity(Intent(Intent.ACTION_SENDTO, reportUri))
    }.onFailure {
        Toast.makeText(context, "No email app is available to submit this report.", Toast.LENGTH_LONG).show()
    }
}
