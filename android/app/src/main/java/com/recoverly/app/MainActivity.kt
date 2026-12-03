package com.recoverly.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF101522)
private val Panel = Color(0xFF1C2639)
private val Violet = Color(0xFF8769FF)
private val Aqua = Color(0xFF2BD1D0)
private val Muted = Color(0xFF9BA8BB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RecoverlyApp() }
    }
}
private enum class Tab(val label: String) { Home("Home"), Recover("Recover"), Backup("Backup"), Vault("Vault"), Settings("Settings") }

@Composable private fun RecoverlyApp() {
    var selected by remember { mutableStateOf(Tab.Home) }
    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Violet, secondary = Aqua, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Night, bottomBar = { CurvedNavigation(selected) { selected = it } }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp)) {
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("RECOVERLY  /  PRIVATE SPACE", color = Muted, fontSize = 10.sp, letterSpacing = 1.4.sp)
                        Text(when(selected) { Tab.Home -> "Your space,\nin control."; Tab.Recover -> "Message recovery"; Tab.Backup -> "Create a safe backup"; Tab.Vault -> "Your private vault"; Tab.Settings -> "Your preferences" }, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 10.dp))
                    }
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(15.dp)).background(Violet), contentAlignment = Alignment.Center) { Text("R", fontWeight = FontWeight.Bold, fontSize = 19.sp) }
                }
                Spacer(Modifier.height(24.dp))
                PrivacyCard()
                Spacer(Modifier.height(25.dp))
                Text(if (selected == Tab.Home) "YOUR TOOLKIT" else selected.label.uppercase(), color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(12.dp))
                when(selected) {
                    Tab.Home -> HomeTools { selected = it }
                    Tab.Recover -> InfoPanel(Icons.Rounded.NotificationsActive, "Notification-based capture", "Only message text that appears in notifications after you grant access can be saved. Hidden or unavailable previews cannot be recovered.")
                    Tab.Backup -> InfoPanel(Icons.Rounded.CloudUpload, "Choose what to protect", "Backup and restore setup is coming in the next development stage. Private records are intended to stay on this device.")
                    Tab.Vault -> InfoPanel(Icons.Rounded.Lock, "Private by design", "PIN and biometric protection will secure local records. Cloud sync is off by default.")
                    Tab.Settings -> InfoPanel(Icons.Rounded.Settings, "Your controls", "Manage permissions, privacy, appearance, and backup preferences from one place.")
                }
                Spacer(Modifier.height(18.dp))
                Text("MADE FOR PEACE OF MIND", color = Color(0xFF75839A), fontSize = 9.sp, letterSpacing = 1.7.sp)
            }
        }
    }
}
@Composable private fun PrivacyCard() {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Violet.copy(alpha = .18f)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Shield, null, tint = Color(0xFFB6A5FF)) }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text("DEVICE PRIVACY", color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
            Text("Local-first setup", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            Text("Review permissions at your pace.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
        Box(Modifier.size(7.dp).clip(CircleShape).background(Aqua))
    }
}
@Composable private fun HomeTools(onSelect: (Tab) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ToolCard(Modifier.weight(1f), Icons.Rounded.Notifications, "Messages", "Notification capture", Violet) { onSelect(Tab.Recover) }
            ToolCard(Modifier.weight(1f), Icons.Rounded.Call, "Call records", "Backup & restore", Aqua) { onSelect(Tab.Backup) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ToolCard(Modifier.weight(1f), Icons.Rounded.Sms, "SMS vault", "Where permitted", Color(0xFFE8BD69)) { onSelect(Tab.Backup) }
            ToolCard(Modifier.weight(1f), Icons.Rounded.Lock, "Private vault", "PIN & biometrics", Color(0xFFE99AB4)) { onSelect(Tab.Vault) }
        }
    }
}
@Composable private fun ToolCard(modifier: Modifier, icon: ImageVector, title: String, subtitle: String, tint: Color, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(17.dp)).background(Panel).clickable(onClick = onClick).padding(15.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(23.dp))
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
        Text(subtitle, color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
@Composable private fun InfoPanel(icon: ImageVector, title: String, body: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(20.dp)) {
        Icon(icon, null, tint = Violet, modifier = Modifier.size(30.dp))
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
        Text(body, color = Muted, fontSize = 12.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 8.dp))
    }
}
@Composable private fun CurvedNavigation(selected: Tab, onSelect: (Tab) -> Unit) {
    Box(Modifier.fillMaxWidth().height(88.dp).background(Color.Transparent), contentAlignment = Alignment.BottomCenter) {
        Row(Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp)).background(Color(0xFF0D1421)).padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceAround) {
            NavItem(Tab.Home, selected, Icons.Rounded.Home, onSelect)
            NavItem(Tab.Recover, selected, Icons.Rounded.NotificationsActive, onSelect)
            Spacer(Modifier.width(66.dp))
            NavItem(Tab.Vault, selected, Icons.Rounded.Lock, onSelect)
            NavItem(Tab.Settings, selected, Icons.Rounded.Settings, onSelect)
        }
        Box(Modifier.align(Alignment.TopCenter).offset(y = 1.dp).size(width = 96.dp, height = 38.dp).clip(RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp)).background(Night))
        Column(Modifier.align(Alignment.TopCenter).offset(y = 0.dp).size(width = 64.dp, height = 72.dp).clip(RoundedCornerShape(23.dp)).background(Violet).clickable { onSelect(Tab.Backup) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Rounded.CloudUpload, null, tint = Color.White, modifier = Modifier.size(24.dp))
            Text("Backup", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable private fun NavItem(tab: Tab, selected: Tab, icon: ImageVector, onSelect: (Tab) -> Unit) {
    val active = selected == tab
    Column(Modifier.width(58.dp).clip(RoundedCornerShape(12.dp)).clickable { onSelect(tab) }.padding(vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = if (active) Color(0xFFB7A4FF) else Muted, modifier = Modifier.size(19.dp))
        Text(tab.label, color = if (active) Color(0xFFB7A4FF) else Muted, fontSize = 8.sp, modifier = Modifier.padding(top = 3.dp))
    }
}
