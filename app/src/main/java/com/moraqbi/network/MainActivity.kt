package com.moraqbi.network

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF071321)
private val Panel = Color(0xFF10243A)
private val Blue = Color(0xFF2589E8)
private val Green = Color(0xFF25C58A)
private val Muted = Color(0xFF9BB0C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MoraqbiApp() }
    }
}

@Composable
fun MoraqbiApp() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = Blue,
                secondary = Green,
                background = Navy,
                surface = Panel,
                onBackground = Color.White,
                onSurface = Color.White
            )
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
                DashboardScreen()
            }
        }
    }
}

@Composable
private fun DashboardScreen() {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text("مراقبي", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("لوحة مراقبة الشبكة", color = Muted, fontSize = 13.sp)
                    }
                    Surface(color = Color(0xFF123B35), shape = RoundedCornerShape(50)) {
                        Text("● تجريبي", color = Green, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 12.sp)
                    }
                }
            }
            item {
                Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("الشبكة الحالية", color = Muted, fontSize = 13.sp)
                        Text("شبكة Wi‑Fi المتصل بها", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Wifi, null, tint = Green)
                            Spacer(Modifier.width(7.dp))
                            Text("بانتظار قراءة بيانات الشبكة", color = Green, fontSize = 13.sp)
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("الأجهزة", "—", "يتم الفحص", Modifier.weight(1f))
                    MetricCard("الراوترات", "—", "تُضاف يدوياً", Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("تنزيل", "—", "غير متاح بعد", Modifier.weight(1f))
                    MetricCard("رفع", "—", "غير متاح بعد", Modifier.weight(1f))
                }
            }
            item {
                Text("إدارة الشبكة", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            item { FeatureRow(Icons.Default.Devices, "الأجهزة المتصلة", "عرض العناوين ومعلومات الأجهزة") }
            item { FeatureRow(Icons.Default.Router, "الراوترات", "إضافة راوترات متعددة ومتابعة صلاحياتها") }
            item { FeatureRow(Icons.Default.Speed, "السرعة والاستهلاك", "تظهر البيانات عند دعم الراوتر لمصدر القياس") }
            item {
                Text(
                    "تنبيه: هذه واجهة تأسيسية. لن تظهر بيانات استهلاك الأجهزة أو التحكم بها إلا بعد ربط التطبيق بواجهات الراوتر المدعومة.",
                    color = Muted, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        }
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
