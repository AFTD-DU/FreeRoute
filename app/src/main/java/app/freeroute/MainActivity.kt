package app.freeroute

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class AppSource(val name: String, val kind: String, val warning: String, val url: String)
private data class VpnResource(
    val id: String, val name: String, val provider: String,
    val allowanceZh: String, val allowanceEn: String,
    val noteZh: String, val noteEn: String, val url: String, val androidUrl: String
)
private val appSources = listOf(
    AppSource("Google Play", "官方应用商店", "核对开发者、应用包名和地区可用性。", "https://play.google.com/store/search?q=android%20apps&c=apps"),
    AppSource("APKPure", "第三方 APK 平台", "仅作发现或备用来源；安装前核验签名与哈希。", "https://apkpure.com/"),
    AppSource("APKMirror", "第三方 APK 平台", "核对版本、包名和签名；第三方托管不等于官方。", "https://www.apkmirror.com/"),
    AppSource("Uptodown", "第三方应用平台", "核对发布者与应用签名，不默认视为安全。", "https://en.uptodown.com/android"),
    AppSource("F-Droid", "开源应用仓库", "核对仓库签名、构建来源与应用签名。", "https://f-droid.org/"),
    AppSource("GitHub Releases", "开发者项目发布", "确认仓库归属，并检查 Release 校验文件。", "https://github.com/")
)
private val vpnResources = listOf(
    VpnResource("proton", "Proton VPN", "Proton AG", "免费套餐：不限流量；免费服务器由应用分配", "Free plan: unlimited data; servers assigned by app", "隐私优先；免费版服务器选择有限。中国大陆可用性未实测。", "Privacy-focused; free server choice is limited. Mainland China not tested.", "https://protonvpn.com/free-vpn", "https://protonvpn.com/download-android"),
    VpnResource("windscribe", "Windscribe", "Windscribe Limited", "免费额度与邮箱验证条件以官方当前条款为准。", "Check current official terms for free quota and email verification.", "免费地区和额度可能变化。中国大陆可用性未实测。", "Free locations and quota may change. Mainland China not tested.", "https://windscribe.com/features/use-for-free", "https://windscribe.com/download"),
    VpnResource("privado", "PrivadoVPN", "Privado Networks AG", "免费额度以官方当前条款为准。", "Check current official free-tier terms.", "免费套餐限制可能调整。中国大陆可用性未实测。", "Free-tier limits may change. Mainland China not tested.", "https://www.privadovpn.com/freevpn/", "https://privadovpn.com/apps/"),
    VpnResource("hide-me", "hide.me VPN", "eVenture Ltd.", "免费套餐限制请以官方页面为准。", "Check official page for free-tier limits.", "候选备用服务。中国大陆可用性未实测。", "Alternative service. Mainland China not tested.", "https://hide.me/en/pricing", "https://hide.me/en/software/android")
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("freeroute", MODE_PRIVATE)
        setContent {
            var english by remember { mutableStateOf(false) }
            var query by remember { mutableStateOf("") }
            var savedOnly by remember { mutableStateOf(false) }
            var saved by remember { mutableStateOf(prefs.getStringSet("saved", emptySet())?.toSet() ?: emptySet()) }
            val context = LocalContext.current
            val shown = vpnResources.filter {
                (it.name + it.provider + it.allowanceZh + it.allowanceEn).contains(query, ignoreCase = true) &&
                    (!savedOnly || saved.contains(it.id))
            }
            MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF245B50))) {
                Scaffold(topBar = {
                    TopAppBar(
                        title = { Text("FreeRoute 通行证", fontWeight = FontWeight.Bold) },
                        actions = {
                            TextButton(onClick = { english = !english }) {
                                Icon(Icons.Default.Language, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (english) "中文" else "EN")
                            }
                        }
                    )
                }) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                        Text(if (english) "Global app sources · multi-channel · offline-first" else "全球应用资源目录 · 多渠道 · 离线优先",
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text(if (english) "China network reachability is not yet field-tested. Website access does not prove APK downloads or VPN tunnels work."
                            else "中国大陆网络可达性尚未实测。网页能打开不代表 APK 一定能下载，也不代表 VPN 隧道可连接。",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                            singleLine = true, leadingIcon = { Icon(Icons.Default.Search, null) },
                            placeholder = { Text(if (english) "Search VPN services" else "搜索 VPN 服务") })
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(selected = savedOnly, onClick = { savedOnly = !savedOnly },
                                label = { Text(if (english) "Saved only" else "只看收藏") },
                                leadingIcon = { Icon(Icons.Default.Bookmark, null) })
                            Spacer(Modifier.weight(1f))
                            Text("${shown.size} / ${vpnResources.size}", style = MaterialTheme.typography.labelMedium)
                        }
                        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Apps, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                            Text(if (english) "APK & app source directory" else "APK 与应用下载渠道",
                                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                        Text(if (english) "Multiple sources are supported. Third-party sites are not automatically trusted; verify publisher, package signature and SHA-256."
                                            else "支持多个来源。第三方平台不代表默认安全，安装前应核对开发者、包签名和 SHA-256。",
                                            style = MaterialTheme.typography.bodySmall)
                                        appSources.forEach { source ->
                                            Row(Modifier.fillMaxWidth().padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(source.name, fontWeight = FontWeight.SemiBold)
                                                    Text(source.kind, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                                    Text(source.warning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                TextButton(onClick = { openUrl(context, source.url) }) { Text(if (english) "Open" else "打开") }
                                            }
                                        }
                                    }
                                }
                            }
                            item { Text(if (english) "Free VPN services" else "免费 VPN 服务", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                            items(shown, key = { it.id }) { item ->
                                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(item.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                                Text(item.provider, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            IconButton(onClick = {
                                                saved = if (saved.contains(item.id)) saved - item.id else saved + item.id
                                                prefs.edit().putStringSet("saved", saved).apply()
                                            }) {
                                                Icon(if (saved.contains(item.id)) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = "收藏")
                                            }
                                        }
                                        Text(if (english) item.allowanceEn else item.allowanceZh, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.height(4.dp))
                                        Text(if (english) item.noteEn else item.noteZh, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(6.dp))
                                        AssistChip(onClick = {}, label = { Text(if (english) "Mainland China: not tested" else "中国大陆可用性：未实测") })
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = { openUrl(context, item.url) }) { Text(if (english) "Official website" else "官方网站") }
                                            OutlinedButton(onClick = { openUrl(context, item.androidUrl) }) { Text(if (english) "Android app" else "Android 客户端") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}
