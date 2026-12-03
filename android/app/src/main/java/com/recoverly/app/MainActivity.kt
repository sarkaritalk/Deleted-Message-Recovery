package com.recoverly.app

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import java.text.DateFormat
import java.util.Date

private var appDarkMode by mutableStateOf(true)
private var appHindi by mutableStateOf(false)
private val Night: Color get() = if (appDarkMode) Color(0xFF0B1020) else Color(0xFFF4F6FB)
private val Panel: Color get() = if (appDarkMode) Color(0xFF171F33) else Color(0xFFFFFFFF)
private val PanelRaised: Color get() = if (appDarkMode) Color(0xFF202B43) else Color(0xFFE9EDF5)
private val TextPrimary: Color get() = if (appDarkMode) Color(0xFFF8FAFF) else Color(0xFF172033)
private val Violet = Color(0xFF7657E8)
private val Aqua: Color get() = if (appDarkMode) Color(0xFF38D8D0) else Color(0xFF087F83)
private val Muted: Color get() = if (appDarkMode) Color(0xFFA2AEC2) else Color(0xFF596579)
private val Gold = Color(0xFFB87912)
private fun tr(english: String, hindi: String): String = if (appHindi) hindi else english

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RecoverlyApp() }
    }
}

private enum class Tab { Home, Recover, Backup, Vault, Settings }
private fun tabLabel(tab: Tab): String = when (tab) {
    Tab.Home -> tr("Home", "होम")
    Tab.Recover -> tr("Recover", "रिकवर")
    Tab.Backup -> tr("Backup", "बैकअप")
    Tab.Vault -> tr("Vault", "वॉल्ट")
    Tab.Settings -> tr("Settings", "सेटिंग")
}

private enum class RecoveryArea(val title: String, val subtitle: String) {
    DeletedMessages("Deleted messages", "Capture eligible notification text after setup"),
    WhatsAppChats("WhatsApp chats", "Restore only from an available WhatsApp backup"),
    WhatsAppCalls("WhatsApp call history", "Check supported call-log backup options"),
    OtherApps("Other apps", "Telegram, Instagram and Messenger notifications")
}

@Composable
private fun RecoverlyApp() {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("recoverly_preferences", android.content.Context.MODE_PRIVATE) }
    var darkMode by remember { mutableStateOf(preferences.getBoolean("dark_mode", true)) }
    var hindi by remember { mutableStateOf(preferences.getBoolean("hindi_language", false)) }
    val window = (context as? Activity)?.window
    SideEffect {
        appDarkMode = darkMode
        appHindi = hindi
        window?.let {
            val systemBarColor = (if (darkMode) Color(0xFF0B1020) else Color(0xFFF4F6FB)).toArgb()
            it.statusBarColor = systemBarColor
            it.navigationBarColor = systemBarColor
            WindowCompat.getInsetsController(it, it.decorView).apply {
                isAppearanceLightStatusBars = !darkMode
                isAppearanceLightNavigationBars = !darkMode
            }
        }
    }
    var selected by remember { mutableStateOf(Tab.Home) }
    var recoveryArea by remember { mutableStateOf(RecoveryArea.DeletedMessages) }
    MaterialTheme(
        colorScheme = if (darkMode) darkColorScheme(
            background = Night, surface = Panel, primary = Violet, secondary = Aqua,
            onBackground = TextPrimary, onSurface = TextPrimary
        ) else lightColorScheme(
            background = Night, surface = Panel, primary = Violet, secondary = Aqua,
            onBackground = TextPrimary, onSurface = TextPrimary
        )
    ) {
        Scaffold(
            containerColor = Night,
            bottomBar = { CurvedNavigation(selected) { selected = it } }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                AppHeader(selected)
                Spacer(Modifier.height(19.dp))
                when (selected) {
                    Tab.Home -> HomeScreen(
                        onRecover = { recoveryArea = it; selected = Tab.Recover },
                        onSelect = { selected = it }
                    )
                    Tab.Recover -> RecoveryScreen(recoveryArea) { recoveryArea = it }
                    Tab.Backup -> BackupScreen()
                    Tab.Vault -> VaultScreen()
                    Tab.Settings -> SettingsScreen(darkMode, hindi, { value -> darkMode = value; preferences.edit().putBoolean("dark_mode", value).apply() }, { value -> hindi = value; preferences.edit().putBoolean("hindi_language", value).apply() })
                }
            }
        }
    }
}

@Composable
private fun AppHeader(tab: Tab) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                .background(Violet.copy(alpha = .18f)),
            contentAlignment = Alignment.Center
        ) {
            Image(painter = painterResource(id = R.drawable.ic_recoverly_logo), contentDescription = "Recoverly shield logo", modifier = Modifier.size(38.dp))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text("RECOVERLY", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, letterSpacing = 2.sp)
            Text(tr("PRIVATE DATA • YOUR CONTROL", "निजी डेटा • आपका नियंत्रण"), color = Muted, fontSize = 9.sp, letterSpacing = 1.sp, modifier = Modifier.padding(top = 3.dp))
        }
        Box(Modifier.clip(CircleShape).background(Panel).padding(horizontal = 11.dp, vertical = 7.dp)) {
            Text(tabLabel(tab).uppercase(), color = Aqua, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
        }
    }
}

@Composable
private fun HomeScreen(onRecover: (RecoveryArea) -> Unit, onSelect: (Tab) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        item {
            Column {
                Text(tr("Your space, in control.", "आपका डेटा, आपके नियंत्रण में।"), color = TextPrimary, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold)
                Text(tr("Keep important records protected and easier to find.", "ज़रूरी रिकॉर्ड सुरक्षित रखें और आसानी से खोजें।"), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
            }
        }
        item { PrivacyStatusCard() }
        item {
            SectionHeading(tr("RECOVERY TOOLS", "रिकवरी टूल्स"), tr("Choose what you want to recover", "चुनें कि क्या रिकवर करना है"))
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolCard(Modifier.weight(1f), Icons.Rounded.NotificationsActive, tr("Deleted messages", "डिलीट मैसेज"), tr("Notification capture", "नोटिफिकेशन कैप्चर"), Violet) { onRecover(RecoveryArea.DeletedMessages) }
                    ToolCard(Modifier.weight(1f), Icons.Rounded.Forum, tr("WhatsApp chats", "व्हाट्सऐप चैट"), tr("Backup restore guide", "बैकअप से रिस्टोर"), Aqua) { onRecover(RecoveryArea.WhatsAppChats) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolCard(Modifier.weight(1f), Icons.Rounded.Call, tr("WhatsApp calls", "व्हाट्सऐप कॉल"), tr("Call history options", "कॉल हिस्ट्री विकल्प"), Gold) { onRecover(RecoveryArea.WhatsAppCalls) }
                    ToolCard(Modifier.weight(1f), Icons.Rounded.Apps, tr("Other apps", "अन्य ऐप"), tr("Telegram & more", "टेलीग्राम और अन्य"), Color(0xFFE99AB4)) { onRecover(RecoveryArea.OtherApps) }
                }
            }
        }
        item { SectionHeading(tr("PROTECT YOUR DATA", "अपना डेटा सुरक्षित रखें"), tr("Backup and private storage", "बैकअप और निजी स्टोरेज")) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionRow(Icons.Rounded.CloudUpload, tr("Backup & restore", "बैकअप और रिस्टोर"), tr("Review available backup methods", "उपलब्ध बैकअप तरीके देखें"), Aqua) { onSelect(Tab.Backup) }
                ActionRow(Icons.Rounded.Lock, tr("Private vault", "प्राइवेट वॉल्ट"), tr("PIN and biometric protection setup", "PIN और बायोमेट्रिक सुरक्षा सेटअप"), Violet) { onSelect(Tab.Vault) }
                ActionRow(Icons.Rounded.Settings, tr("App settings", "ऐप सेटिंग"), tr("Permissions, privacy and app controls", "अनुमति, प्राइवेसी और ऐप नियंत्रण"), Muted) { onSelect(Tab.Settings) }
            }
        }
        item {
            Text(
                tr("IMPORTANT: Recoverly cannot read private WhatsApp databases or bring back messages that were deleted before capture unless a usable backup exists.", "महत्वपूर्ण: Recoverly WhatsApp के निजी डेटाबेस को नहीं पढ़ सकता। पहले से डिलीट मैसेज तभी मिल सकते हैं जब उपयोगी बैकअप उपलब्ध हो।"),
                color = Muted, fontSize = 10.sp, lineHeight = 15.sp,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(13.dp)
            )
        }
    }
}

@Composable
private fun PrivacyStatusCard() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Aqua.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Shield, null, tint = Aqua)
        }
        Column(Modifier.weight(1f).padding(start = 11.dp)) {
            Text(tr("DEVICE PRIVACY", "डिवाइस प्राइवेसी"), color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
            Text(tr("Encrypted notification records", "एन्क्रिप्टेड नोटिफिकेशन रिकॉर्ड"), color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            Text(tr("Stored locally on this device", "इस डिवाइस पर सुरक्षित"), color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
        Icon(Icons.Rounded.VerifiedUser, null, tint = Aqua, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column {
        Text(title, color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun ToolCard(
    modifier: Modifier, icon: ImageVector, title: String, subtitle: String, tint: Color, onClick: () -> Unit
) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(Panel)
            .clickable(onClick = onClick).padding(14.dp).heightIn(min = 96.dp)
    ) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(tint.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
        }
        Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 11.dp))
        Text(subtitle, color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun ActionRow(icon: ImageVector, title: String, subtitle: String, tint: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(23.dp))
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Muted)
    }
}

@Composable
private fun RecoveryScreen(area: RecoveryArea, onAreaChange: (RecoveryArea) -> Unit) {
    val context = LocalContext.current
    var records by remember { mutableStateOf(emptyList<CapturedMessage>()) }
    var hasAccess by remember { mutableStateOf(false) }
    var consentGiven by remember { mutableStateOf(false) }

    fun refresh() {
        val component = ComponentName(context, MessageNotificationListener::class.java)
        hasAccess = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?.contains(component.flattenToString()) == true
        records = if (hasAccess) LocalNotificationStore(context).use { it.latest() } else emptyList()
    }
    LaunchedEffect(Unit) { refresh() }

    Column(Modifier.fillMaxSize()) {
        Text(tr("RECOVERY CENTER", "रिकवरी सेंटर"), color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
        Text(tr("Choose a recovery type", "रिकवरी का प्रकार चुनें"), color = TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp, bottom = 13.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
            RecoveryArea.values().forEach { item ->
                val active = item == area
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(11.dp))
                        .background(if (active) Violet.copy(alpha = .25f) else Panel)
                        .clickable { onAreaChange(item) }.padding(vertical = 10.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        when (item) {
                            RecoveryArea.DeletedMessages -> tr("Messages", "मैसेज")
                            RecoveryArea.WhatsAppChats -> tr("Chats", "चैट")
                            RecoveryArea.WhatsAppCalls -> tr("Calls", "कॉल")
                            RecoveryArea.OtherApps -> tr("Other", "अन्य")
                        },
                        color = if (active) Color(0xFFD4CBFF) else Muted,
                        fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
        Spacer(Modifier.height(13.dp))
        when (area) {
            RecoveryArea.DeletedMessages, RecoveryArea.OtherApps -> {
                Column(Modifier.weight(1f)) {
                    InfoCard(
                        Icons.Rounded.NotificationsActive,
                        if (area == RecoveryArea.OtherApps) tr("Other supported app notifications", "अन्य समर्थित ऐप की नोटिफिकेशन") else tr("Deleted message capture", "डिलीट मैसेज कैप्चर"),
                        tr("Recoverly can save visible notification text posted after you enable Notification Access. It cannot fetch old messages from WhatsApp or another app's private database.", "Notification Access चालू करने के बाद दिखाई देने वाला टेक्स्ट सेव हो सकता है। पुराने मैसेज निजी डेटाबेस से नहीं निकाले जा सकते।")
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("NOTIFICATION ACCESS", "नोटिफिकेशन एक्सेस"), color = Muted, fontSize = 9.sp, modifier = Modifier.weight(1f))
                        Text(if (hasAccess) tr("ENABLED", "चालू") else tr("NOT ENABLED", "चालू नहीं"), color = if (hasAccess) Aqua else Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        tr("Supported: WhatsApp, WhatsApp Business, Telegram, Instagram and Messenger. Hidden previews or notifications that contain no message text cannot be saved.", "WhatsApp, WhatsApp Business, Telegram, Instagram और Messenger समर्थित हैं। छिपे प्रीव्यू या बिना टेक्स्ट की नोटिफिकेशन सेव नहीं हो सकतीं।"),
                        color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 7.dp)
                    )
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.Top) {
                        Checkbox(consentGiven, { consentGiven = it }, colors = CheckboxDefaults.colors(checkedColor = Aqua))
                        Text(tr("I understand what notification access can read and that captured text stays on this device.", "मैं समझता/समझती हूँ कि नोटिफिकेशन एक्सेस क्या पढ़ सकता है और कैप्चर किया गया टेक्स्ट इसी डिवाइस पर रहेगा।"), color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 10.dp))
                    }
                    Button(
                        onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                        enabled = consentGiven,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Violet, disabledContainerColor = Violet.copy(alpha = .35f)),
                        shape = RoundedCornerShape(13.dp)
                    ) { Text(if (hasAccess) tr("Review Android access", "Android अनुमति देखें") else tr("Enable notification access", "नोटिफिकेशन अनुमति चालू करें")) }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 9.dp)) {
                        Text(tr("RECENT CAPTURES", "हाल के कैप्चर"), color = Muted, fontSize = 9.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { refresh() }) { Text(tr("Refresh", "रिफ्रेश"), color = Aqua) }
                    }
                    if (!hasAccess || records.isEmpty()) {
                        EmptyState(
                            if (!hasAccess) tr("Access is off", "अनुमति बंद है") else tr("Nothing captured yet", "अभी कुछ कैप्चर नहीं हुआ"),
                            if (!hasAccess) tr("Enable access above to start saving eligible future notifications.", "आगे की नोटिफिकेशन सेव करने के लिए ऊपर अनुमति चालू करें।") else tr("Send a test message to this phone from another account, then check the notification.", "किसी दूसरे अकाउंट से टेस्ट मैसेज भेजें और उसकी नोटिफिकेशन जाँचें।")
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(records, key = { it.id }) { record ->
                                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(record.appName, color = Aqua, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.weight(1f))
                                        Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(record.capturedAt)), color = Muted, fontSize = 8.sp)
                                    }
                                    if (record.title.isNotBlank()) Text(record.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                                    if (record.body.isNotBlank()) Text(record.body, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                                }
                            }
                        }
                    }
                }
            }
            RecoveryArea.WhatsAppChats -> {
                Column(Modifier.weight(1f)) {
                    InfoCard(Icons.Rounded.Forum, tr("Restore a deleted WhatsApp chat", "डिलीट WhatsApp चैट वापस पाएँ"), tr("Use WhatsApp's own Google Drive or local backup restore process. Recoverly will guide you, but it cannot read WhatsApp's private database or bypass end-to-end encryption.", "WhatsApp के अपने Google Drive या लोकल बैकअप से Restore करें। Recoverly मार्गदर्शन करेगा, निजी डेटाबेस या एंड-टू-एंड एन्क्रिप्शन को बायपास नहीं करेगा।"))
                    Spacer(Modifier.height(10.dp))
                    StepCard("1", tr("Check backup availability", "बैकअप उपलब्धता जाँचें"), tr("In WhatsApp, open Settings → Chats → Chat backup and check the last backup date.", "WhatsApp में Settings → Chats → Chat backup खोलें और आखिरी बैकअप की तारीख देखें।"))
                    StepCard("2", tr("Confirm the correct Google account", "सही Google अकाउंट चुनें"), tr("Use the same phone number and Google account that created the backup.", "वही फोन नंबर और Google अकाउंट इस्तेमाल करें जिससे बैकअप बनाया गया था।"))
                    StepCard("3", tr("Restore through WhatsApp", "WhatsApp से Restore करें"), tr("Follow WhatsApp's official restore flow. A backup created after deletion may no longer contain the deleted chat.", "WhatsApp के आधिकारिक Restore निर्देशों का पालन करें। डिलीट होने के बाद बना बैकअप उस चैट को शामिल नहीं कर सकता।"))
                    Text(tr("Recoverly direct chat restore is not implemented yet; this screen explains the safe supported route.", "Recoverly से सीधे चैट Restore करने की सुविधा अभी लागू नहीं है; यहाँ सुरक्षित आधिकारिक तरीका बताया गया है।"), color = Gold, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 10.dp))
                }
            }
            RecoveryArea.WhatsAppCalls -> {
                Column(Modifier.weight(1f)) {
                    InfoCard(Icons.Rounded.Call, tr("WhatsApp call history", "WhatsApp कॉल हिस्ट्री"), tr("WhatsApp call history is separate from your phone's SIM call log. Recoverly cannot currently read WhatsApp's private call database.", "WhatsApp कॉल हिस्ट्री SIM कॉल लॉग से अलग है। Recoverly अभी WhatsApp के निजी कॉल डेटाबेस को नहीं पढ़ सकता।"))
                    StepCard("Available now", "Preserve future notification details", "If an incoming call creates a visible notification, eligible notification text may be captured; this is not a complete call log.")
                    StepCard("Not available yet", "Deleted WhatsApp call list restore", "This needs an official/exportable backup source. Recoverly will not claim to restore records it cannot access.")
                    Text(tr("No call recording is captured. Audio recording/recovery is not part of this feature.", "कॉल रिकॉर्डिंग कैप्चर नहीं होती। इस फीचर में ऑडियो रिकॉर्डिंग या रिकवरी शामिल नहीं है।"), color = Gold, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 10.dp))
                }
            }
        }
    }
}

@Composable
private fun BackupScreen() {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
        item {
            Text(tr("BACKUP CENTER", "बैकअप सेंटर"), color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
            Text(tr("Keep a safe copy", "अपना सुरक्षित बैकअप रखें"), color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 5.dp))
            Text(tr("Choose a data type to see its safe backup method and current support.", "बैकअप का तरीका और उपलब्ध स्थिति देखने के लिए डेटा चुनें।"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
        }
        item { BackupFeature(Icons.Rounded.Notifications, tr("Captured messages", "कैप्चर किए मैसेज"), tr("Encrypted local storage is active. Export and restore are planned next.", "एन्क्रिप्टेड लोकल स्टोरेज चालू है। Export और Restore अगला चरण है।"), tr("LOCAL SAVE ACTIVE", "लोकल सेव चालू"), Aqua) }
        item { BackupFeature(Icons.Rounded.Forum, tr("WhatsApp chats", "WhatsApp चैट"), tr("Use WhatsApp's own Chat backup and restore. Recoverly does not copy private chat databases.", "WhatsApp का अपना Chat Backup और Restore इस्तेमाल करें। Recoverly निजी चैट डेटाबेस कॉपी नहीं करता।"), tr("OFFICIAL BACKUP", "आधिकारिक बैकअप"), Violet) }
        item { BackupFeature(Icons.Rounded.Call, tr("Phone call logs", "फोन कॉल लॉग"), tr("Direct backup requires Android call-log permission and policy review. Not enabled in this build.", "इसके लिए Android Call Log अनुमति और नीति समीक्षा चाहिए। इस बिल्ड में चालू नहीं।"), tr("NOT ENABLED", "चालू नहीं"), Gold) }
        item { BackupFeature(Icons.Rounded.Sms, tr("SMS messages", "SMS मैसेज"), tr("SMS backup/restore requires default-SMS or eligible permission handling. Not enabled in this build.", "SMS Backup/Restore के लिए Default SMS भूमिका या पात्र अनुमति चाहिए। इस बिल्ड में चालू नहीं।"), tr("NOT ENABLED", "चालू नहीं"), Gold) }
        item { BackupFeature(Icons.Rounded.Lock, tr("Private vault files", "प्राइवेट वॉल्ट फाइलें"), tr("Encrypted vault, PIN/biometric lock and export are planned. Do not store sensitive files here yet.", "एन्क्रिप्टेड वॉल्ट, PIN/बायोमेट्रिक लॉक और Export विकास में हैं। अभी संवेदनशील फाइलें यहाँ न रखें।"), tr("IN DEVELOPMENT", "विकास जारी"), Color(0xFFE99AB4)) }
        item {
            Text(tr("We show the real status of each feature. No backup or restore action will be marked successful until it has actually completed and been verified.", "हर फीचर की वास्तविक स्थिति दिखाई जाएगी। बैकअप या Restore सफल तभी दिखेगा जब प्रक्रिया पूरी होकर सत्यापित हो जाए।"), color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(13.dp))
        }
    }
}

@Composable
private fun BackupFeature(icon: ImageVector, title: String, body: String, status: String, tint: Color) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).padding(14.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint)
        }
        Column(Modifier.weight(1f).padding(start = 11.dp)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(body, color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 4.dp))
            Text(status, color = tint, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp, modifier = Modifier.padding(top = 7.dp))
        }
    }
}

@Composable
private fun VaultScreen() {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(tr("PRIVATE VAULT", "प्राइवेट वॉल्ट"), color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
        Text(tr("Your private space", "आपकी निजी जगह"), color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
        InfoCard(Icons.Rounded.Lock, tr("Private by design", "प्राइवेसी सबसे पहले"), tr("The secure vault is not active in this preview yet. We will add PIN setup, biometric unlock, encrypted file storage and verified export before asking you to store personal files.", "इस प्रीव्यू में सुरक्षित वॉल्ट अभी चालू नहीं है। निजी फाइलें रखने से पहले PIN, बायोमेट्रिक अनलॉक, एन्क्रिप्टेड स्टोरेज और सत्यापित Export जोड़े जाएँगे।"))
        StepCard("1", tr("PIN lock", "PIN लॉक"), tr("Choose a private app PIN with a recovery-safe setup.", "सुरक्षित PIN सेटअप चुनें।"))
        StepCard("2", tr("Biometric unlock", "बायोमेट्रिक अनलॉक"), tr("Use Android biometrics where the device supports them.", "डिवाइस सपोर्ट करे तो फिंगरप्रिंट या बायोमेट्रिक इस्तेमाल करें।"))
        StepCard("3", tr("Encrypted storage", "एन्क्रिप्टेड स्टोरेज"), tr("Keep selected files and records encrypted on this device.", "चुनी गई फाइलें और रिकॉर्ड इसी डिवाइस पर एन्क्रिप्टेड रखें।"))
        Text(tr("Do not use this preview as a secure document vault yet.", "अभी इस प्रीव्यू को सुरक्षित डॉक्यूमेंट वॉल्ट की तरह इस्तेमाल न करें।"), color = Gold, fontSize = 10.sp)
    }
}

@Composable
private fun SettingsScreen(
    darkMode: Boolean,
    hindi: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onLanguageChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            Text(tr("APP SETTINGS", "ऐप सेटिंग"), color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
            Text(tr("Personalize your app", "ऐप को अपनी पसंद से सेट करें"), color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 5.dp))
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Appearance", "दिखावट"), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(tr("Dark mode", "डार्क मोड"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                    }
                    Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
                }
                Text(if (darkMode) tr("Midnight dark theme is active", "मिडनाइट डार्क थीम चालू है") else tr("Clean light theme is active", "क्लीन लाइट थीम चालू है"), color = Muted, fontSize = 10.sp)
                Divider(color = Muted.copy(alpha = .2f))
                Text(tr("App language", "ऐप की भाषा"), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f).clickable { onLanguageChange(false) }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = !hindi, onClick = { onLanguageChange(false) })
                        Text("English", color = TextPrimary, fontSize = 12.sp)
                    }
                    Row(Modifier.weight(1f).clickable { onLanguageChange(true) }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = hindi, onClick = { onLanguageChange(true) })
                        Text("हिन्दी", color = TextPrimary, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(tr("Notification capture apps", "नोटिफिकेशन कैप्चर ऐप"), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(tr("Choose which apps Recoverly may save visible notifications from.", "चुनें कि Recoverly किन ऐप्स की दिखाई देने वाली नोटिफिकेशन सेव कर सकता है।"), color = Muted, fontSize = 10.sp)
                CaptureSourceToggle("WhatsApp", "capture_com.whatsapp", context)
                CaptureSourceToggle("WhatsApp Business", "capture_com.whatsapp.w4b", context)
                CaptureSourceToggle("Telegram", "capture_org.telegram.messenger", context)
                CaptureSourceToggle("Instagram", "capture_com.instagram.android", context)
                CaptureSourceToggle("Messenger", "capture_com.facebook.orca", context)
            }
        }
        item { InfoCard(Icons.Rounded.Security, tr("Device privacy", "डिवाइस प्राइवेसी"), tr("Notification captures are encrypted locally. Notification access can be revoked at any time from Android Settings.", "नोटिफिकेशन रिकॉर्ड इस डिवाइस पर एन्क्रिप्ट होते हैं। Android Settings से इसकी अनुमति कभी भी बंद की जा सकती है।")) }
        item { ActionRow(Icons.Rounded.NotificationsActive, tr("Notification access", "नोटिफिकेशन एक्सेस"), tr("Review notification access", "नोटिफिकेशन अनुमति देखें"), Aqua) { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } }
        item { ActionRow(Icons.Rounded.Apps, tr("App permissions", "ऐप अनुमतियाँ"), tr("Manage Android permissions for Recoverly", "Recoverly की Android अनुमतियाँ प्रबंधित करें"), Violet) {
            val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply { data = android.net.Uri.parse("package:" + context.packageName) }
            context.startActivity(intent)
        } }
        item { ActionRow(Icons.Rounded.DeleteSweep, tr("Clear captured history", "कैप्चर हिस्ट्री मिटाएँ"), tr("Permanently delete locally saved notification records", "इस डिवाइस पर सेव नोटिफिकेशन रिकॉर्ड हमेशा के लिए मिटाएँ"), Gold) { showClearDialog = true } }
        item { ActionRow(Icons.Rounded.Info, tr("About Recoverly", "Recoverly के बारे में"), tr("Preview build • Version 0.1.0", "प्रीव्यू बिल्ड • संस्करण 0.1.0"), Muted) { } }
        item { Text(tr("Message records are stored locally in encrypted form. Clearing history cannot be undone.", "मैसेज रिकॉर्ड इस डिवाइस पर एन्क्रिप्टेड रूप में सेव होते हैं। हिस्ट्री मिटाने के बाद उसे वापस नहीं लाया जा सकता।"), color = Muted, fontSize = 10.sp, lineHeight = 15.sp) }
    }
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(tr("Delete captured history?", "कैप्चर हिस्ट्री मिटाएँ?")) },
            text = { Text(tr("All notification records saved by Recoverly on this device will be permanently deleted.", "Recoverly द्वारा इस डिवाइस पर सेव किए गए सभी नोटिफिकेशन रिकॉर्ड हमेशा के लिए मिट जाएँगे।")) },
            confirmButton = {
                TextButton(onClick = {
                    LocalNotificationStore(context).use { it.clearAll() }
                    showClearDialog = false
                }) { Text(tr("Delete", "मिटाएँ"), color = Gold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text(tr("Cancel", "रद्द करें")) }
            }
        )
    }
}
@Composable
private fun CaptureSourceToggle(label: String, preferenceKey: String, context: android.content.Context) {
    val preferences = remember { context.getSharedPreferences("recoverly_preferences", android.content.Context.MODE_PRIVATE) }
    var enabled by remember(preferenceKey) { mutableStateOf(preferences.getBoolean(preferenceKey, true)) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Switch(checked = enabled, onCheckedChange = {
            enabled = it
            preferences.edit().putBoolean(preferenceKey, it).apply()
        })
    }
}

@Composable
private fun InfoCard(icon: ImageVector, title: String, body: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).padding(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Violet, modifier = Modifier.size(23.dp))
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(start = 9.dp))
        }
        Text(body, color = Muted, fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 9.dp))
    }
}

@Composable
private fun StepCard(number: String, title: String, body: String) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(13.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(25.dp).clip(CircleShape).background(Violet.copy(alpha = .2f)), contentAlignment = Alignment.Center) {
            Text(number, color = Color(0xFFD3CAFF), fontWeight = FontWeight.Bold, fontSize = 10.sp)
        }
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
            Text(body, color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

@Composable
private fun EmptyState(title: String, body: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).padding(15.dp)) {
        Icon(Icons.Rounded.Inbox, null, tint = Violet, modifier = Modifier.size(24.dp))
        Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        Text(body, color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

private val BackupDockShape = GenericShape { size, _ ->
    val dipStart = size.width * 0.34f
    val dipEnd = size.width * 0.66f
    moveTo(0f, 0f)
    lineTo(dipStart, 0f)
    cubicTo(size.width * 0.40f, 0f, size.width * 0.40f, size.height * 0.34f, size.width * 0.50f, size.height * 0.34f)
    cubicTo(size.width * 0.60f, size.height * 0.34f, size.width * 0.60f, 0f, dipEnd, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
private fun CurvedNavigation(selected: Tab, onSelect: (Tab) -> Unit) {
    Box(Modifier.fillMaxWidth().height(91.dp), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier.fillMaxWidth().height(77.dp).clip(BackupDockShape).background(Panel)
        )
        Row(
            Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 7.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavItem(Tab.Home, selected, Icons.Rounded.Home, onSelect)
            NavItem(Tab.Recover, selected, Icons.Rounded.NotificationsActive, onSelect)
            Spacer(Modifier.width(72.dp))
            NavItem(Tab.Vault, selected, Icons.Rounded.Lock, onSelect)
            NavItem(Tab.Settings, selected, Icons.Rounded.Settings, onSelect)
        }
        Column(
            Modifier.align(Alignment.TopCenter).offset(y = 0.dp).size(62.dp)
                .shadow(elevation = 13.dp, shape = CircleShape)
                .clip(CircleShape).background(
                    if (selected == Tab.Backup) Aqua else Violet
                ).clickable { onSelect(Tab.Backup) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.CloudUpload, null, tint = Color.White, modifier = Modifier.size(23.dp))
            Text(tr("Backup", "बैकअप"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun NavItem(tab: Tab, selected: Tab, icon: ImageVector, onSelect: (Tab) -> Unit) {
    val active = selected == tab
    Column(
        Modifier.width(61.dp).clip(RoundedCornerShape(15.dp))
            .background(if (active) Violet.copy(alpha = .19f) else Color.Transparent)
            .clickable { onSelect(tab) }.padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = if (active) Violet else Muted, modifier = Modifier.size(19.dp))
        Text(tabLabel(tab), color = if (active) Violet else Muted, fontSize = 8.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.padding(top = 3.dp))
        if (active) Box(Modifier.padding(top = 3.dp).size(width = 13.dp, height = 2.dp).clip(CircleShape).background(Aqua))
    }
}
