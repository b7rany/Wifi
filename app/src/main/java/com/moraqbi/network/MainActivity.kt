package com.moraqbi.network

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

private val Navy = Color(0xFF071321)
private val Panel = Color(0xFF10243A)
private val Blue = Color(0xFF2589E8)
private val Green = Color(0xFF25C58A)
private val Muted = Color(0xFF9BB0C5)

data class NetworkDevice(val ip: String, val name: String)
data class NetworkInfo(val phoneIp: String, val gateway: String, val devices: List<NetworkDevice>)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MoraqbiApp(this) }
    }
}

@Composable
fun MoraqbiApp(context: Context) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = darkColorScheme(
            primary = Blue, secondary = Green, background = Navy,
            surface = Panel, onBackground = Color.White, onSurface = Color.White
        )) {
            Surface(Modifier.fillMaxSize(), color = Navy) { DashboardScreen(context) }
        }
    }
}

@Composable
private fun DashboardScreen(context: Context) {
    var scanning by remember { mutableStateOf(false) }
    var network by remember { mutableStateOf<NetworkInfo?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Navy,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Wifi, null) }, label = { Text("الرئيسية") })
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.Devices, null) }, label = { Text("الأجهزة") })
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.Speed, null) }, label = { Text("الاستهلاك") })
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.Router, null) }, label = { Text("الراوترات") })
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("مراقبي", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("لوحة مراقبة الشبكة", color = Muted, fontSize = 13.sp)
                    }
                    Surface(color = Color(0xFF123B35), shape = RoundedCornerShape(50)) {
                        Text("● فحص محلي", color = Green, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 12.sp)
                    }
                }
            }
            item {
                Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("الشبكة الحالية", color = Muted, fontSize = 13.sp)
                        Text(if (network == null) "شبكة Wi‑Fi المتصل بها" else "تم جلب معلومات الشبكة", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (network == null) "ابدأ الفحص لمعرفة عنوان الهاتف والراوتر والأجهزة المستجيبة."
                            else "IP الهاتف: ${network!!.phoneIp}\nعنوان الراوتر: ${network!!.gateway}",
                            color = Green, fontSize = 13.sp, lineHeight = 20.sp
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("الأجهزة المستجيبة", network?.devices?.size?.toString() ?: "—", "ضمن الشبكة المحلية", Modifier.weight(1f))
                    MetricCard("الراوتر", if (network == null) "—" else "1", "البوابة الافتراضية", Modifier.weight(1f))
                }
            }
            item {
                Button(
                    onClick = {
                        scope.launch {
                            scanning = true
                            error = null
                            try { network = withContext(Dispatchers.IO) { scanLocalNetwork(context) } }
                            catch (e: Exception) { error = e.message ?: "تعذر فحص الشبكة" }
                            finally { scanning = false }
                        }
                    },
                    enabled = !scanning,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    if (scanning) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else Icon(Icons.Default.Wifi, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (scanning) "جارٍ فحص الشبكة..." else "فحص الشبكة الآن", fontWeight = FontWeight.Bold)
                }
            }
            if (error != null) item { Text(error!!, color = Color(0xFFFF8A80), fontSize = 13.sp) }
            item { Text("الأجهزة التي استجابت للفحص", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            if (network?.devices.isNullOrEmpty()) {
                item { Text("لم يبدأ الفحص بعد، أو لم تستجب أجهزة للفحص.", color = Muted, fontSize = 13.sp) }
            } else {
                items(network!!.devices) { device ->
                    Surface(color = Panel, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(device.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("IP: ${device.ip}", color = Muted, fontSize = 12.sp)
                            Text("MAC: غير متاح من فحص Android المحلي", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
            item { FeatureRow(Icons.Default.Router, "الراوترات", "إضافة عدة راوترات والتحقق من صلاحية إدارتها - قيد التطوير") }
            item { FeatureRow(Icons.Default.Speed, "السرعة والاستهلاك", "يتطلبان واجهة قياس مدعومة من الراوتر") }
            item {
                Text(
                    "ملاحظة: هذا الفحص يعرض الأجهزة التي استجابت داخل الشبكة المحلية فقط. قد لا تظهر الأجهزة المعزولة أو الموجودة خلف راوتر آخر. لا يوفر هذا الفحص MAC أو استهلاك الإنترنت لكل جهاز.",
                    color = Muted, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        }
    }
}

private fun scanLocalNetwork(context: Context): NetworkInfo {
    val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    val dhcp = wifi.dhcpInfo ?: throw IllegalStateException("تعذر قراءة معلومات Wi‑Fi. تأكد من اتصال الهاتف بالشبكة.")
    if (dhcp.ipAddress == 0 || dhcp.gateway == 0) throw IllegalStateException("الهاتف غير متصل بشبكة Wi‑Fi أو لم يحصل على عنوان IP.")

    fun ipString(value: Long): String = listOf(0, 8, 16, 24).joinToString(".") { ((value shr it) and 0xff).toString() }
    val phone = dhcp.ipAddress.toLong() and 0xffffffffL
    val router = dhcp.gateway.toLong() and 0xffffffffL
    val phoneIp = ipString(phone)
    val gateway = ipString(router)
    val mask = (if (dhcp.netmask != 0) dhcp.netmask else 0x00FFFFFF).toLong() and 0xffffffffL
    val networkBase = phone and mask
    val broadcast = networkBase or (mask xor 0xffffffffL)
    val first = networkBase + 1L
    val last = broadcast - 1L
    val count = (last - first + 1L).coerceAtLeast(0L)
    if (count > 512L) throw IllegalStateException("نطاق الشبكة واسع جداً للفحص الآمن التلقائي.")

    val pool = Executors.newFixedThreadPool(32)
    try {
        val jobs = (first..last).filter { it != phone && it != router }.map { host ->
            pool.submit(Callable {
                val address = InetAddress.getByAddress(byteArrayOf(
                    (host and 0xffL).toByte(), ((host shr 8) and 0xffL).toByte(),
                    ((host shr 16) and 0xffL).toByte(), ((host shr 24) and 0xffL).toByte()
                ))
                if (address.isReachable(350)) {
                    val hostName = try { address.canonicalHostName.takeIf { it != address.hostAddress } } catch (_: Exception) { null }
                    NetworkDevice(address.hostAddress ?: ipString(host), hostName ?: "جهاز متصل")
                } else null
            })
        }
        val found = jobs.mapNotNull { try { it.get(2, TimeUnit.SECONDS) } catch (_: Exception) { null } }
            .distinctBy { it.ip }.sortedBy { it.ip }
        return NetworkInfo(phoneIp, gateway, found)
    } finally {
        pool.shutdownNow()
    }
}

@Composable
private fun MetricCard(title: String, value: String, note: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Panel, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Text(value, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(note, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun FeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, detail: String) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Blue, modifier = Modifier.size(25.dp))
            Spacer(Modifier.width(13.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(detail, color = Muted, fontSize = 12.sp)
            }
        }
    }
}
