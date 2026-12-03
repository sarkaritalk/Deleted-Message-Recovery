package com.recoverly.app

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat
import java.util.Date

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

private enum class Tab(val label: String) {
    Home("Home"), Recover("Recover"), Backup("Backup"), Vault("Vault"), Settings("Settings")
}

@Composable private fun RecoverlyApp() {
    var selected by remember { mutableStateOf(Tab.Home) }
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Night, surface = Panel, primary = Violet, secondary = Aqua,
            onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Scaffold(containerColor = Night, bottomBar = { CurvedNavigation(selected) { selected = it } }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp)) {
                Spacer(Modifier.height(20.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("RECOVERLY  /  PRIVATE SPACE", color = Muted, fontSize = 10.sp, letterSpacing = 1.4.sp)
                        Text(
                            when (selected) {
                                Tab.Home -> "Your space,\nin control."
                                Tab.Recover -> "Message recovery"
                                Tab.Backup -> "Create a safe backup"
                                Tab.Vault -> "Your private vault"
                                Tab.Settings -> "Your preferences"
                            },
                            fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(15.dp)).background(Violet), contentAlignment = Alignment.Center) {
                        Text("R", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
                PrivacyCard()
                Spacer(Modifier.height(25.dp))
                Text(if (selected == Tab.Home) "YOUR TOOLKIT" else selected.label.uppercase(), color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(12.dp))
                when (selected) {
                    Tab.Home -> HomeTools { selected = it }
                    Tab.Recover -> RecoveryPanel()
                    Tab.Backup -> InfoPanel(Icons.Rounded.CloudUpload, "Choose what to protect", "Backup export and restore are the next implementation step. Private records are intended to stay on this device.")
                    Tab.Vault -> InfoPanel(Icons.Rounded.Lock, "Private by design", "PIN and biometric protection will secure local records. Cloud sync is off by default.")
                    Tab.Settings -> SettingsPanel()
                }
                Spacer(Modifier.height(18.dp))
                Text("MADE FOR PEACE OF MIND", color = Color(0xFF75839A), fontSize = 9.sp, letterSpacing = 1.7.sp)
            }
        }
    }
}

@Composable private fun PrivacyCard() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Violet.copy(alpha = .18f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Shield, null, tint = Color(0xFFB6A5FF))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text("DEVICE PRIVACY", color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
            Text("Encrypted local records", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            Text("Message text is encrypted on this device.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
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

@Composable private fun ToolCard(
    modifier: Modifier, icon: ImageVector, title: String, subtitle: String, tint: Color, onClick: () -> Unit
) {
    Column(modifier.clip(RoundedCornerShape(17.dp)).background(Panel).clickable(onClick = onClick).padding(15.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(23.dp))
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
        Text(subtitle, color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable private fun RecoveryPanel() {
    val context = LocalContext.current
    var records by remember { mutableStateOf(emptyList<CapturedMessage>()) }
    var hasAccess by remember { mutableStateOf(false) }
    var consentGiven by remember { mutableStateOf(false) }

    fun refresh() {
        val component = ComponentName(context, MessageNotificationListener::class.java)
        val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?.contains(component.flattenToString()) == true
        hasAccess = enabled
        records = if (enabled) LocalNotificationStore(context).use { it.latest() } else emptyList()
    }
    LaunchedEffect(Unit) { refresh() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.NotificationsActive, null, tint = Aqua)
                Text("Notification access", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 9.dp))
                Spacer(Modifier.weight(1f))
                Box(Modifier.clip(CircleShape).background(if (hasAccess) Aqua.copy(alpha = .18f) else Violet.copy(alpha = .18f)).padding(horizontal = 9.dp, vertical = 5.dp)) {
                    Text(if (hasAccess) "Enabled" else "Not enabled", color = if (hasAccess) Aqua else Color(0xFFB6A5FF), fontSize = 10.sp)
                }
            }
            Text(
                "Allow access to save message text shown in supported app notifications from this point onward. Old messages and hidden previews cannot be recovered.",
                color = Muted, fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 9.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = consentGiven,
                    onCheckedChange = { consentGiven = it },
                    colors = CheckboxDefaults.colors(checkedColor = Aqua)
                )
                Text(
                    "I understand: Recoverly can read the notification text Android shows for supported apps after I enable access. It stores captured text encrypted on this device. Hidden previews and older messages are not recoverable.",
                    color = Muted, fontSize = 10.sp, lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
            Button(
                onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                enabled = consentGiven,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Violet,
                    disabledContainerColor = Violet.copy(alpha = .35f)
                ),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text(if (hasAccess) "Review notification access" else "Continue to notification access")
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("RECENT CAPTURED MESSAGES", color = Muted, fontSize = 9.sp, letterSpacing = 1.1.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { refresh() }) { Text("Refresh", color = Aqua) }
        }
        if (!hasAccess) {
            EmptyState("Access is off", "Enable notification access to begin capturing eligible notifications.")
        } else if (records.isEmpty()) {
            EmptyState("Nothing captured yet", "New supported-app notifications may appear here after access is enabled.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(records, key = { it.id }) { record ->
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(record.appName, color = Aqua, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(record.capturedAt)), color = Muted, fontSize = 9.sp)
                        }
                        if (record.title.isNotBlank()) Text(record.title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                        if (record.body.isNotBlank()) Text(record.body, color = Muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 3.dp))
                    }
                }
            }
        }
    }
}

@Composable private fun EmptyState(title: String, body: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).padding(18.dp)) {
        Icon(Icons.Rounded.Inbox, null, tint = Violet, modifier = Modifier.size(25.dp))
        Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 9.dp))
        Text(body, color = Muted, fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable private fun SettingsPanel() {
    val context = LocalContext.current
    InfoPanel(Icons.Rounded.Settings, "Permission controls", "Notification access is optional and can be switched off at any time in Android Settings.")
    OutlinedButton(
        onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = RoundedCornerShape(13.dp)
    ) { Text("Open Android notification settings") }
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
        Row(
            Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp))
                .background(Color(0xFF0D1421)).padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavItem(Tab.Home, selected, Icons.Rounded.Home, onSelect)
            NavItem(Tab.Recover, selected, Icons.Rounded.NotificationsActive, onSelect)
            Spacer(Modifier.width(66.dp))
            NavItem(Tab.Vault, selected, Icons.Rounded.Lock, onSelect)
            NavItem(Tab.Settings, selected, Icons.Rounded.Settings, onSelect)
        }
        Box(Modifier.align(Alignment.TopCenter).offset(y = 1.dp).size(width = 96.dp, height = 38.dp)
            .clip(RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp)).background(Night))
        Column(
            Modifier.align(Alignment.TopCenter).offset(y = 0.dp).size(width = 64.dp, height = 72.dp)
                .clip(RoundedCornerShape(23.dp)).background(Violet).clickable { onSelect(Tab.Backup) },
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.CloudUpload, null, tint = Color.White, modifier = Modifier.size(24.dp))
            Text("Backup", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable private fun NavItem(tab: Tab, selected: Tab, icon: ImageVector, onSelect: (Tab) -> Unit) {
    val active = selected == tab
    Column(
        Modifier.width(58.dp).clip(RoundedCornerShape(12.dp)).clickable { onSelect(tab) }.padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = if (active) Color(0xFFB7A4FF) else Muted, modifier = Modifier.size(19.dp))
        Text(tab.label, color = if (active) Color(0xFFB7A4FF) else Muted, fontSize = 8.sp, modifier = Modifier.padding(top = 3.dp))
    }
}
