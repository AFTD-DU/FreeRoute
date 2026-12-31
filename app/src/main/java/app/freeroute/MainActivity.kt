package app.freeroute

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.net.HttpURLConnection
import java.net.URL

private data class NetworkProbeResult(val name: String, val code: Int?, val elapsedMs: Long, val error: String?)

private data class AppSource(val name: String, val kind: String, val warning: String, val url: String)
private data class LocalApk(
    val fileName: String, val path: String, val appName: String, val packageName: String,
    val versionName: String, val versionCode: Long, val sizeBytes: Long,
    val sha256: String, val signerSha256: String, val status: String,
    val source: String = "本地导入", val importedAt: Long = System.currentTimeMillis(), val note: String = "", val filePresent: Boolean = true
)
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

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("freeroute", MODE_PRIVATE)
        setContent {
            var english by remember { mutableStateOf(false) }
            var query by remember { mutableStateOf("") }
            var savedOnly by remember { mutableStateOf(false) }
            var saved by remember { mutableStateOf(prefs.getStringSet("saved", emptySet())?.toSet() ?: emptySet()) }
            var importedApks by remember { mutableStateOf(loadImportedApks(this)) }
            var importMessage by remember { mutableStateOf("") }
            var probeResults by remember { mutableStateOf<List<NetworkProbeResult>>(emptyList()) }
            var probing by remember { mutableStateOf(false) }
            var importing by remember { mutableStateOf(false) }
            var showImportOptions by remember { mutableStateOf(false) }
            var importSource by remember { mutableStateOf("本地导入") }
            var importNote by remember { mutableStateOf("") }
            var deleteTarget by remember { mutableStateOf<LocalApk?>(null) }
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            var exportTarget by remember { mutableStateOf<LocalApk?>(null) }
            val indexExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
                if (uri != null) {
                    scope.launch {
                        val result = withContext(Dispatchers.IO) { runCatching { exportApkIndex(context, uri, importedApks) } }
                        importMessage = if (result.isSuccess) {
                            if (english) "APK index JSON exported (metadata only)." else "APK 索引 JSON 已导出（仅元数据，不含 APK 文件）。"
                        } else {
                            (if (english) "Index export failed: " else "索引导出失败：") + (result.exceptionOrNull()?.message ?: "Unknown error")
                        }
                    }
                }
            }
            val indexImporter = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) {
                    importing = true
                    scope.launch {
                        val result = withContext(Dispatchers.IO) { importApkIndex(context, uri, importedApks) }
                        importing = false
                        if (result.isSuccess) {
                            val restored = result.getOrThrow()
                            importedApks = restored.items
                            saveImportedApks(context, importedApks)
                            importMessage = if (english) "Restored ${restored.added} metadata record(s); local APK files preserved."
                                else "索引恢复完成：新增 ${restored.added} 条元数据记录；本地 APK 文件已保留。"
                        } else importMessage = (if (english) "Index import failed: " else "索引导入失败：") +
                            (result.exceptionOrNull()?.message ?: "Invalid index")
                    }
                }
            }
            val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")) { uri ->
                val target = exportTarget
                exportTarget = null
                if (uri != null && target != null) {
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                val source = File(target.path)
                                require(source.isFile) { "APK file no longer exists" }
                                val output = requireNotNull(context.contentResolver.openOutputStream(uri, "wt")) { "Cannot open destination" }
                                source.inputStream().use { input -> output.use { input.copyTo(it) } }
                            }
                        }
                        importMessage = if (result.isSuccess) {
                            if (english) "APK exported successfully." else "APK 已导出。"
                        } else {
                            (if (english) "Export failed: " else "导出失败：") + (result.exceptionOrNull()?.message ?: "Unknown error")
                        }
                    }
                }
            }
            val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) {
                    importing = true
                    importMessage = if (english) "Importing and checking APK…" else "正在导入并计算校验信息…"
                    scope.launch {
                        val result = withContext(Dispatchers.IO) { importApk(context, uri, importSource, importNote) }
                        importing = false
                        if (result.isSuccess) {
                            val apk = result.getOrThrow()
                            importedApks = (listOf(apk) + importedApks.filterNot { it.sha256 == apk.sha256 })
                            saveImportedApks(context, importedApks)
                            importMessage = if (english) "Imported. Signature is recorded, not independently trusted." else "导入成功。已记录签名摘要，但尚未独立确认其可信性。"
                        } else {
                            importMessage = (if (english) "Import failed: " else "导入失败：") + (result.exceptionOrNull()?.message ?: "Unknown error")
                        }
                    }
                }
            }
            val shown = vpnResources.filter {
                (it.name + it.provider + it.allowanceZh + it.allowanceEn).contains(query, ignoreCase = true) &&
                    (!savedOnly || saved.contains(it.id))
            }
            val shownApks = importedApks.filter {
                (it.appName + it.packageName + it.versionName).contains(query, ignoreCase = true)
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
                        Text(if (english) "Global Android app library · multi-source · offline-first" else "全球 Android 应用资源库 · 多渠道 · 离线优先",
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text(if (english) "Mainland China network reachability is not field-tested. Website access does not prove APK downloads or VPN tunnels work."
                            else "中国大陆网络可达性尚未实测。网页能打开不代表 APK 一定能下载，也不代表 VPN 隧道可连接。",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                            singleLine = true, leadingIcon = { Icon(Icons.Default.Search, null) },
                            placeholder = { Text(if (english) "Search apps, package names or VPNs" else "搜索应用名称、包名或 VPN") })
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(selected = savedOnly, onClick = { savedOnly = !savedOnly },
                                label = { Text(if (english) "Saved VPNs only" else "只看收藏 VPN") },
                                leadingIcon = { Icon(Icons.Default.Bookmark, null) })
                            Spacer(Modifier.weight(1f))
                            Text("${shown.size} VPN · ${shownApks.size} APK", style = MaterialTheme.typography.labelMedium)
                        }
                        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                                        Text(if (english) "Download route diagnostics" else "下载通道连通性检测", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(if (english) "Checks HTTPS access to GitHub, raw files, jsDelivr and Gitee. This is a small connectivity probe, not an APK download test." else "检测 GitHub、源码直连、jsDelivr 和 Gitee 的 HTTPS 连通性。这里只发送小型探测请求，不等于 APK 完整下载测试。", style = MaterialTheme.typography.bodySmall)
                                        Spacer(Modifier.height(8.dp))
                                        Button(enabled = !probing, onClick = {
                                            probing = true
                                            scope.launch {
                                                probeResults = withContext(Dispatchers.IO) { runNetworkProbes() }
                                                probing = false
                                            }
                                        }) { Text(if (probing) (if (english) "Testing…" else "检测中…") else (if (english) "Test current network" else "检测当前网络")) }
                                        probeResults.forEach { result ->
                                            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(result.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                                    Text(result.error ?: "HTTP ${result.code}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Text(if (result.code != null && result.code in 200..499) "${result.elapsedMs} ms" else "—", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        Text(if (english) "Results are specific to this device and network. Re-test on mobile carriers and Wi-Fi; no mainland result is pre-filled." else "结果只代表当前设备和当前网络。请分别使用移动/联通/电信及 Wi-Fi 复测；应用不会预填任何大陆可用结论。", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            item {
                                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Apps, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                            Text(if (english) "Multi-source app discovery" else "多渠道应用发现",
                                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                        Text(if (english) "Official stores, developer releases and third-party catalogs. Third-party sites are not automatically trusted."
                                            else "覆盖官方商店、开发者发布和第三方目录。第三方平台不代表默认安全。",
                                            style = MaterialTheme.typography.bodySmall)
                                        appSources.forEach { source ->
                                            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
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
                            item {
                                Card(shape = RoundedCornerShape(18.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(if (english) "My offline APK library" else "我的离线 APK 资源库",
                                                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(if (english) "Import an APK from local storage. FreeRoute copies it into private app storage and calculates SHA-256."
                                                    else "从手机文件中导入 APK。FreeRoute 会复制到应用私有目录并计算 SHA-256。",
                                                    style = MaterialTheme.typography.bodySmall)
                                            }
                                            Button(enabled = !importing, onClick = { showImportOptions = true }) {
                                                Icon(Icons.Default.FileDownload, null)
                                                Spacer(Modifier.width(5.dp))
                                                Text(if (english) "Import APK" else "导入 APK")
                                            }
                                            OutlinedButton(enabled = !importing, onClick = {
                                                indexImporter.launch(arrayOf("application/json", "text/json", "*/*"))
                                            }) { Icon(Icons.Default.FileDownload, null); Spacer(Modifier.width(4.dp)); Text(if (english) "Import index" else "导入索引") }
                                        }
                                        if (importMessage.isNotBlank()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(importMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                            OutlinedButton(enabled = importedApks.isNotEmpty(), onClick = {
                                                indexExporter.launch("freeroute-apk-index.json")
                                            }) {
                                                Icon(Icons.Default.FileUpload, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (english) "Export index" else "导出索引")
                                            }
                                        }
                                        if (importedApks.isEmpty()) {
                                            Spacer(Modifier.height(8.dp))
                                            Text(if (english) "No local APKs yet." else "还没有导入 APK。", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            items(shownApks, key = { it.sha256 }) { apk ->
                                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                        Text(apk.appName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${apk.packageName} · ${apk.versionName} (${apk.versionCode})", style = MaterialTheme.typography.bodySmall)
                                        if (apk.filePresent) {
                                            Text(if (english) "File: ${apk.fileName} · ${formatBytes(apk.sizeBytes)}" else "文件：${apk.fileName} · ${formatBytes(apk.sizeBytes)}", style = MaterialTheme.typography.bodySmall)
                                        } else {
                                            Text(if (english) "Index-only record · APK file is not on this device" else "仅索引记录 · 本机没有对应 APK 文件", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(Modifier.height(5.dp))
                                        Text("SHA-256: ${apk.sha256}", style = MaterialTheme.typography.labelSmall)
                                        Text(if (apk.signerSha256.isBlank()) (if (english) "Signer: unavailable" else "签名摘要：无法读取") else "Signer SHA-256: ${apk.signerSha256}",
                                            style = MaterialTheme.typography.labelSmall)
                                        Text(if (english) "Source: ${apk.source} (user-declared; unverified)" else "来源：${apk.source}（用户声明，未验证）", style = MaterialTheme.typography.labelSmall)
                                        Text(if (english) "Imported: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(apk.importedAt))}" else "导入时间：${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(apk.importedAt))}", style = MaterialTheme.typography.labelSmall)
                                        if (apk.note.isNotBlank()) Text(if (english) "Note: ${apk.note}" else "备注：${apk.note}", style = MaterialTheme.typography.labelSmall)
                                        Text(if (!apk.filePresent) {
                                            if (english) "Status: metadata only; APK file not present" else "状态：仅元数据；APK 文件不在本机"
                                        } else {
                                            if (english) "Status: local APK; trust not verified" else "状态：本地 APK；来源可信度未验证"
                                        }, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelSmall)
                                        Spacer(Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (apk.filePresent) OutlinedButton(onClick = {
                                                exportTarget = apk
                                                exporter.launch(apk.fileName)
                                            }) {
                                                Icon(Icons.Default.FileUpload, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (english) "Export" else "导出")
                                            }
                                            OutlinedButton(onClick = { deleteTarget = apk }) {
                                                Icon(Icons.Default.Delete, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (english) "Delete" else "删除")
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
                if (showImportOptions) {
                    AlertDialog(
                        onDismissRequest = { showImportOptions = false },
                        title = { Text(if (english) "APK import details" else "APK 导入信息") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (english) "Select the claimed source. This is user-provided information, not a trust verification." else "选择 APK 来源。该信息由用户声明，不代表来源已通过可信验证。", style = MaterialTheme.typography.bodySmall)
                                listOf("本地导入", "Google Play", "APKPure", "APKMirror", "Uptodown", "F-Droid", "开发者官网", "GitHub Releases", "其他").forEach { option ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = importSource == option, onClick = { importSource = option })
                                        Text(option, modifier = Modifier.padding(start = 4.dp))
                                    }
                                }
                                OutlinedTextField(value = importNote, onValueChange = { importNote = it.take(160) }, label = { Text(if (english) "Note (optional)" else "备注（可选）") }, singleLine = true)
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                showImportOptions = false
                                picker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream", "*/*"))
                            }) { Text(if (english) "Choose APK" else "选择 APK") }
                        },
                        dismissButton = { TextButton(onClick = { showImportOptions = false }) { Text(if (english) "Cancel" else "取消") } }
                    )
                }
                if (deleteTarget != null) {
                    val target = deleteTarget!!
                    AlertDialog(
                        onDismissRequest = { deleteTarget = null },
                        title = { Text(if (english) "Delete local APK?" else "删除本地 APK？") },
                        text = { Text(if (!target.filePresent) {
                            if (english) "This removes only the index record; no APK file will be deleted."
                            else "这只会删除索引记录，不会删除任何 APK 文件。"
                        } else {
                            if (english) "This removes the copied APK and its local record. The original file is not affected."
                            else "这将删除应用私有目录中的 APK 副本及其记录，不会影响手机原始文件。"
                        }) },
                        confirmButton = {
                            TextButton(onClick = {
                                val removed = if (!target.filePresent) true else
                                    runCatching { File(target.path).delete() || !File(target.path).exists() }.getOrDefault(false)
                                if (removed) {
                                    importedApks = importedApks.filterNot { indexKey(it) == indexKey(target) }
                                    saveImportedApks(context, importedApks)
                                    importMessage = if (english) "Local APK deleted." else "本地 APK 已删除。"
                                } else {
                                    importMessage = if (english) "Could not delete APK file." else "无法删除 APK 文件。"
                                }
                                deleteTarget = null
                            }) { Text(if (english) "Delete" else "删除") }
                        },
                        dismissButton = {
                            TextButton(onClick = { deleteTarget = null }) { Text(if (english) "Cancel" else "取消") }
                        }
                    )
                }
            }
        }
    }
}

private fun importApk(context: Context, uri: Uri, source: String, note: String): Result<LocalApk> = runCatching {
    val directory = File(context.filesDir, "apk-library").apply { mkdirs() }
    val temp = File.createTempFile("import-", ".apk", directory)
    context.contentResolver.openInputStream(uri).use { input ->
        requireNotNull(input) { "Cannot open selected file" }.use { source -> temp.outputStream().use { source.copyTo(it) } }
    }
    require(temp.length() > 0L) { "Empty file" }
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(64 * 1024)
    temp.inputStream().use { stream ->
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    }
    val sha = digest.digest().joinToString("") { "%02x".format(it) }
    val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
    val info: PackageInfo = context.packageManager.getPackageArchiveInfo(temp.absolutePath, flags)
        ?: throw IllegalArgumentException("Invalid APK or package metadata unavailable")
    val appInfo = info.applicationInfo
    appInfo?.sourceDir = temp.absolutePath
    appInfo?.publicSourceDir = temp.absolutePath
    val appName = appInfo?.let { context.packageManager.getApplicationLabel(it).toString() } ?: info.packageName
    val signatures = if (Build.VERSION.SDK_INT >= 28) {
        info.signingInfo?.apkContentsSigners?.map { it.toByteArray() }
    } else {
        @Suppress("DEPRECATION")
        info.signatures?.map { it.toByteArray() }
    }
    val signerDigest = signatures?.firstOrNull()?.let { bytes ->
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    } ?: ""
    @Suppress("DEPRECATION")
    val versionCode = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
    val safeName = temp.nameWithoutExtension + ".apk"
    val finalFile = File(directory, "${sha.take(16)}-$safeName")
    if (finalFile.exists()) temp.delete() else check(temp.renameTo(finalFile)) { "Could not save APK" }
    LocalApk(finalFile.name, finalFile.absolutePath, appName, info.packageName, info.versionName ?: "unknown",
        versionCode, finalFile.length(), sha, signerDigest, "unverified", source, System.currentTimeMillis(), note.trim())
}

private fun exportApkIndex(context: Context, uri: Uri, apks: List<LocalApk>) {
    val entries = JSONArray()
    apks.forEach { a ->
        entries.put(JSONObject()
            .put("fileName", a.fileName)
            .put("appName", a.appName)
            .put("packageName", a.packageName)
            .put("versionName", a.versionName)
            .put("versionCode", a.versionCode)
            .put("sizeBytes", a.sizeBytes)
            .put("sha256", a.sha256)
            .put("signerSha256", a.signerSha256)
            .put("status", a.status)
            .put("source", a.source)
            .put("importedAt", a.importedAt)
            .put("note", a.note).put("filePresent", a.filePresent))
    }
    val root = JSONObject()
        .put("format", "freeroute-apk-index")
        .put("schemaVersion", 1)
        .put("generatedAt", System.currentTimeMillis())
        .put("containsApkFiles", false)
        .put("items", entries)
    val output = requireNotNull(context.contentResolver.openOutputStream(uri, "wt")) { "Cannot open destination" }
    output.bufferedWriter(Charsets.UTF_8).use { it.write(root.toString(2)) }
}

private fun loadImportedApks(context: Context): List<LocalApk> = runCatching {
    val raw = context.getSharedPreferences("freeroute", Context.MODE_PRIVATE).getString("local_apks", "[]") ?: "[]"
    val array = JSONArray(raw)
    (0 until array.length()).mapNotNull { i ->
        val o = array.getJSONObject(i)
        val filePresent = o.optBoolean("filePresent", true)
        val path = o.optString("path", "")
        if (filePresent && (path.isBlank() || !File(path).isFile)) null else LocalApk(
            o.getString("fileName"), path, o.getString("appName"), o.getString("packageName"),
            o.getString("versionName"), o.getLong("versionCode"), o.getLong("sizeBytes"),
            o.getString("sha256"), o.optString("signerSha256"), o.optString("status", "unverified"),
            o.optString("source", "本地导入"), o.optLong("importedAt", 0L), o.optString("note", ""), filePresent
        )
    }
}.getOrDefault(emptyList())

private fun saveImportedApks(context: Context, apks: List<LocalApk>) {
    val array = JSONArray()
    apks.forEach { a ->
        array.put(JSONObject().put("fileName", a.fileName).put("path", a.path).put("appName", a.appName)
            .put("packageName", a.packageName).put("versionName", a.versionName).put("versionCode", a.versionCode)
            .put("sizeBytes", a.sizeBytes).put("sha256", a.sha256).put("signerSha256", a.signerSha256).put("status", a.status)
            .put("source", a.source).put("importedAt", a.importedAt).put("note", a.note).put("filePresent", a.filePresent))
    }
    context.getSharedPreferences("freeroute", Context.MODE_PRIVATE).edit().putString("local_apks", array.toString()).apply()
}


private data class IndexRestore(val items: List<LocalApk>, val added: Int)
private fun indexKey(a: LocalApk) = "${a.packageName}|${a.versionCode}|${a.sha256.lowercase()}"

private fun importApkIndex(context: Context, uri: Uri, existing: List<LocalApk>): Result<IndexRestore> = runCatching {
    val raw = context.contentResolver.openInputStream(uri).use { input ->
        requireNotNull(input) { "Cannot open index" }.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
    require(raw.length <= 2 * 1024 * 1024) { "Index exceeds 2 MiB" }
    val root = JSONObject(raw)
    require(root.optString("format") == "freeroute-apk-index") { "Unsupported index format" }
    require(root.optInt("schemaVersion", -1) == 1) { "Unsupported schema version" }
    require(!root.optBoolean("containsApkFiles", true)) { "Only metadata indexes are supported" }
    val entries = root.optJSONArray("items") ?: throw IllegalArgumentException("Missing items")
    require(entries.length() <= 1000) { "Too many index records" }
    val candidates = (0 until entries.length()).map { i ->
        val o = entries.getJSONObject(i)
        val name = o.optString("appName")
        val pkg = o.optString("packageName")
        val ver = o.optString("versionName", "unknown")
        val hash = o.optString("sha256").lowercase()
        val signer = o.optString("signerSha256").lowercase()
        val code = o.optLong("versionCode", -1L)
        val size = o.optLong("sizeBytes", -1L)
        require(name.isNotBlank() && name.length <= 200) { "Invalid app name at item $i" }
        require(pkg.matches(Regex("^[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+$")) && pkg.length <= 255) { "Invalid package at item $i" }
        require(ver.isNotBlank() && ver.length <= 100 && code >= 0L) { "Invalid version at item $i" }
        require(size in 0L..(2L * 1024L * 1024L * 1024L)) { "Invalid file size at item $i" }
        require(hash.matches(Regex("^[a-f0-9]{64}$"))) { "Invalid SHA-256 at item $i" }
        require(signer.isEmpty() || signer.matches(Regex("^[a-f0-9]{64}$"))) { "Invalid signer digest at item $i" }
        LocalApk(o.optString("fileName", "$pkg-$ver.apk").take(180), "", name, pkg, ver, code, size, hash, signer,
            "metadata-only", o.optString("source", "索引导入").take(80),
            o.optLong("importedAt", System.currentTimeMillis()).coerceAtLeast(0L), o.optString("note", "").take(160), false)
    }
    val merged = existing.toMutableList()
    var added = 0
    candidates.forEach { candidate ->
        if (merged.none { indexKey(it) == indexKey(candidate) }) {
            merged.add(candidate)
            added++
        }
        // Existing records, especially real local APK files, always win on identity collision.
    }
    IndexRestore(merged, added)
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> "${"%.1f".format(bytes / (1024.0 * 1024.0))} MB"
    bytes >= 1024L -> "${"%.1f".format(bytes / 1024.0)} KB"
    else -> "$bytes B"
}

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}


private fun runNetworkProbes(): List<NetworkProbeResult> {
    val targets = listOf(
        "GitHub Releases" to "https://github.com/AFTD-DU/FreeRoute/releases/latest",
        "GitHub raw" to "https://raw.githubusercontent.com/AFTD-DU/FreeRoute/main/README.md",
        "jsDelivr CDN" to "https://cdn.jsdelivr.net/gh/AFTD-DU/FreeRoute@main/README.md",
        "Gitee" to "https://gitee.com/"
    )
    return targets.map { (name, address) ->
        val started = System.currentTimeMillis()
        var connection: HttpURLConnection? = null
        try {
            val conn = (URL(address).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                instanceFollowRedirects = true
                setRequestProperty("Range", "bytes=0-0")
                setRequestProperty("User-Agent", "FreeRoute-NetworkProbe/0.2.3")
            }
            connection = conn
            val code = conn.responseCode
            runCatching { (if (code in 200..399) conn.inputStream else conn.errorStream)?.use { it.read() } }
            NetworkProbeResult(name, code, System.currentTimeMillis() - started, null)
        } catch (e: Exception) {
            NetworkProbeResult(name, null, System.currentTimeMillis() - started, e.javaClass.simpleName + ": " + (e.message ?: "connection failed"))
        } finally {
            connection?.disconnect()
        }
    }
}
