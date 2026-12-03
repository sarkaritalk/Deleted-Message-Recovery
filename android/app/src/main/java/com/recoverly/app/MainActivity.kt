package com.recoverly.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import java.text.DateFormat
import java.util.Date

private var appDarkMode by mutableStateOf(true)
private var appHindi by mutableStateOf(false)
private var appResumeTick by mutableStateOf(0)
private val Night: Color get() = if (appDarkMode) Color(0xFF0B1020) else Color(0xFFF4F6FB)
private val Panel: Color get() = if (appDarkMode) Color(0xFF171F33) else Color(0xFFFFFFFF)
private val PanelRaised: Color get() = if (appDarkMode) Color(0xFF202B43) else Color(0xFFE9EDF5)
private val TextPrimary: Color get() = if (appDarkMode) Color(0xFFF8FAFF) else Color(0xFF172033)
private val Violet = Color(0xFF7657E8)
private val Aqua: Color get() = if (appDarkMode) Color(0xFF38D8D0) else Color(0xFF087F83)
private val Muted: Color get() = if (appDarkMode) Color(0xFFA2AEC2) else Color(0xFF596579)
private val Gold = Color(0xFFB87912)
private fun tr(english: String, hindi: String): String = if (appHindi) hindi else english

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RecoverlyApp() }
    }

    override fun onResume() {
        super.onResume()
        appResumeTick++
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
    val backStack = remember { mutableStateListOf<Tab>() }
    var recoveryArea by remember { mutableStateOf(RecoveryArea.DeletedMessages) }
    fun navigateTo(tab: Tab) {
        if (selected != tab) {
            backStack.add(selected)
            selected = tab
        }
    }
    BackHandler(enabled = backStack.isNotEmpty()) {
        selected = backStack.removeAt(backStack.lastIndex)
    }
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
            bottomBar = { CurvedNavigation(selected, ::navigateTo) }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                AppHeader(selected, darkMode) { value -> darkMode = value; preferences.edit().putBoolean("dark_mode", value).apply() }
                Spacer(Modifier.height(19.dp))
                AnimatedContent(targetState = selected, label = "recoverly-screen-transition") { screen ->
                    when (screen) {
                        Tab.Home -> HomeScreen(
                            onRecover = { recoveryArea = it; navigateTo(Tab.Recover) },
                            onSelect = { navigateTo(it) }
                        )
                        Tab.Recover -> RecoveryScreen(recoveryArea) { recoveryArea = it }
                        Tab.Backup -> BackupScreen()
                        Tab.Vault -> VaultScreen()
                        Tab.Settings -> SettingsScreen(hindi) { value -> hindi = value; preferences.edit().putBoolean("hindi_language", value).apply() }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppHeader(tab: Tab, darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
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
        if (tab == Tab.Home) {
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(PanelRaised)
                    .clickable { onDarkModeChange(!darkMode) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (darkMode) "☀" else "☾",
                    color = if (darkMode) Color(0xFFFFD166) else Violet,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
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
                    ToolCard(Modifier.weight(1f), Icons.Rounded.NotificationsActive, tr("Deleted messages", "डिलीट मैसेज"), tr("Notification capture", "नोटिफिकेशन कैप्चर"), Color(0xFF7657E8)) { onRecover(RecoveryArea.DeletedMessages) }
                    ToolCard(Modifier.weight(1f), Icons.Rounded.Forum, tr("WhatsApp chats", "व्हाट्सऐप चैट"), tr("Backup restore guide", "बैकअप से रिस्टोर"), Color(0xFF25D366)) { onRecover(RecoveryArea.WhatsAppChats) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolCard(Modifier.weight(1f), Icons.Rounded.Call, tr("WhatsApp calls", "व्हाट्सऐप कॉल"), tr("Call history options", "कॉल हिस्ट्री विकल्प"), Color(0xFF25D366)) { onRecover(RecoveryArea.WhatsAppCalls) }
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
        val pulse = rememberInfiniteTransition(label = "privacy-check-pulse")
        val checkScale by pulse.animateFloat(0.94f, 1.08f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "privacy-check-scale")
        Icon(Icons.Rounded.VerifiedUser, null, tint = Aqua, modifier = Modifier.size(20.dp).graphicsLayer { scaleX = checkScale; scaleY = checkScale })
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
    val motion = rememberInfiniteTransition(label = "recovery-tool-icon-motion")
    val bellTilt by motion.animateFloat(-11f, 11f, infiniteRepeatable(tween(520, delayMillis = 650), RepeatMode.Reverse), label = "bell-tilt")
    val chatLift by motion.animateFloat(0f, -3f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "chat-lift")
    val callTilt by motion.animateFloat(-7f, 7f, infiniteRepeatable(tween(420, delayMillis = 900), RepeatMode.Reverse), label = "call-tilt")
    val appsTilt by motion.animateFloat(-3f, 3f, infiniteRepeatable(tween(1500), RepeatMode.Reverse), label = "apps-tilt")
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(if (pressed) .975f else 1f, tween(130), label = "tool-card-press")
    val iconRotation = when (icon) {
        Icons.Rounded.NotificationsActive -> bellTilt
        Icons.Rounded.Call -> callTilt
        Icons.Rounded.Apps -> appsTilt
        else -> 0f
    }
    val iconLift = if (icon == Icons.Rounded.Forum) chatLift else 0f
    val iconScale = if (icon == Icons.Rounded.Forum) 1.035f else 1f
    val cardTint = if (appDarkMode) tint.copy(alpha = .085f) else tint.copy(alpha = .055f)
    Column(
        modifier.animateContentSize().graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .clip(RoundedCornerShape(19.dp)).background(Panel)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(14.dp).heightIn(min = 96.dp)
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = if (appDarkMode) .19f else .12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, null, tint = tint,
                modifier = Modifier.size(20.dp).graphicsLayer {
                    rotationZ = iconRotation
                    translationY = iconLift
                    scaleX = iconScale
                    scaleY = iconScale
                }
            )
        }
        Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 11.dp))
        Text(subtitle, color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun ActionRow(icon: ImageVector, title: String, subtitle: String, tint: Color, onClick: () -> Unit) {
    val motion = rememberInfiniteTransition(label = "action-row-motion")
    val arrowShift by motion.animateFloat(0f, 3f, infiniteRepeatable(tween(850), RepeatMode.Reverse), label = "action-arrow-shift")
    val settingsRotation by motion.animateFloat(0f, if (icon == Icons.Rounded.Settings) 360f else 0f, infiniteRepeatable(tween(6500), RepeatMode.Restart), label = "settings-icon-rotation")
    Row(
        Modifier.fillMaxWidth().animateContentSize().clip(RoundedCornerShape(15.dp)).background(Panel)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(23.dp).graphicsLayer { rotationZ = settingsRotation })
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Muted, modifier = Modifier.graphicsLayer { translationX = arrowShift })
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
    LaunchedEffect(appResumeTick, area) { refresh() }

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
                        color = if (active) (if (appDarkMode) Color(0xFFD4CBFF) else Color(0xFF4B35A8)) else Muted,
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
                    InfoCard(Icons.Rounded.Forum, tr("Restore a deleted WhatsApp chat", "डिलीट WhatsApp चैट वापस पाएँ"), tr("Recoverly cannot read WhatsApp's private database. Restore must be started inside WhatsApp or WhatsApp Business using a backup that existed before the chat was deleted.", "Recoverly WhatsApp का निजी डेटाबेस नहीं पढ़ सकता। Restore WhatsApp या WhatsApp Business के अंदर, चैट डिलीट होने से पहले बने बैकअप से करना होगा।"))
                    StepCard("1", tr("Check the last backup first", "सबसे पहले आखिरी बैकअप जाँचें"), tr("Open WhatsApp → Settings → Chats → Chat backup. Confirm the Google account and the last successful backup date/time. Do not create a new backup if it may overwrite the older copy containing your deleted chat.", "WhatsApp → Settings → Chats → Chat backup खोलें। Google अकाउंट और आखिरी सफल बैकअप की तारीख/समय देखें। अगर नया बैकअप पुरानी कॉपी को ओवरराइट कर सकता है तो अभी नया बैकअप न बनाएँ।"))
                    StepCard("2", tr("Confirm account and number", "अकाउंट और नंबर की पुष्टि करें"), tr("The Google Account and the same phone number used to create the backup are required. If end-to-end encrypted backup is enabled, keep its password, 64-digit key or passkey ready.", "बैकअप बनाने वाला वही Google Account और फोन नंबर चाहिए। End-to-end encrypted backup चालू है तो उसका पासवर्ड, 64-अंकों की key या passkey तैयार रखें।"))
                    StepCard("3", tr("Restore in WhatsApp setup", "WhatsApp सेटअप में Restore करें"), tr("Install or reinstall the correct WhatsApp app, verify the same phone number, then choose Restore when WhatsApp detects the backup. Follow its prompts until chats finish restoring.", "सही WhatsApp ऐप इंस्टॉल/रीइंस्टॉल करें, वही फोन नंबर सत्यापित करें और बैकअप मिलने पर Restore चुनें। चैट पूरी आने तक निर्देशों का पालन करें।"))
                    StepCard("4", tr("Check before reinstalling", "रीइंस्टॉल से पहले सावधानी"), tr("Back up any newer chats you need first. WhatsApp does not merge two chat histories; restoring an older backup can replace newer chats. Never uninstall until you have confirmed a usable backup.", "नई जरूरी चैट का पहले बैकअप लें। WhatsApp दो चैट हिस्ट्री को मर्ज नहीं करता; पुराना बैकअप Restore करने पर नई चैट हट सकती हैं। उपयोगी बैकअप की पुष्टि से पहले ऐप अनइंस्टॉल न करें।"))
                    Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://faq.whatsapp.com/481135090640375/"))) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Violet), shape = RoundedCornerShape(12.dp)) {
                        Text(tr("Open official WhatsApp backup guide", "WhatsApp की आधिकारिक बैकअप गाइड खोलें"), fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://faq.whatsapp.com/618575946635920/?cms_platform=android&locale=en_US"))) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Text(tr("Open official WhatsApp restore guide", "WhatsApp की आधिकारिक Restore गाइड खोलें"), fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://support.google.com/android/answer/14669513"))) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Text(tr("Android phone-to-phone transfer guide", "Android फोन ट्रांसफर गाइड"), fontSize = 11.sp)
                    }
                    Text(tr("This is the official restore route; Recoverly does not trigger WhatsApp restore automatically and cannot recover a missing, overwritten or unavailable backup.", "यह आधिकारिक Restore तरीका है; Recoverly अपने आप WhatsApp Restore शुरू नहीं करता और गायब, ओवरराइट या अनुपलब्ध बैकअप वापस नहीं ला सकता।"), color = Gold, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 8.dp))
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
    val context = LocalContext.current
    var exportPassword by remember { mutableStateOf("") }
    var importPassword by remember { mutableStateOf("") }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<android.net.Uri?>(null) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) {
            val password = exportPassword.toCharArray()
            exportPassword = ""
            scope.launch {
                busy = true
                status = tr("Preparing encrypted backup…", "एन्क्रिप्टेड बैकअप तैयार हो रहा है…")
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val rows = LocalNotificationStore(context).use { it.exportAll() }
                        val bytes = BackupArchive.export(rows, password)
                        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                            ?: error("Could not create the backup file.")
                    }
                }
                password.fill('\u0000')
                status = result.fold(
                    { tr("Encrypted backup exported successfully.", "एन्क्रिप्टेड बैकअप सफलतापूर्वक सेव हुआ।") },
                    { it.message ?: tr("Export failed.", "Export असफल हुआ।") }
                )
                busy = false
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        pendingImport = uri
        if (uri != null) showImportDialog = true
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
        item {
            Text(tr("BACKUP CENTER", "बैकअप सेंटर"), color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
            Text(tr("Keep a safe copy", "अपना सुरक्षित बैकअप रखें"), color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 5.dp))
            Text(tr("Create a portable, password-encrypted copy of Recoverly's captured notification history. Keep your password safe; it cannot be recovered for you.", "Recoverly की कैप्चर हिस्ट्री का पासवर्ड-सुरक्षित बैकअप बनाएँ। पासवर्ड सुरक्षित रखें; इसे वापस प्राप्त नहीं किया जा सकता।"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
        }
        item {
            BackupFeature(Icons.Rounded.Notifications, tr("Captured messages", "कैप्चर किए मैसेज"), tr("Export and restore are available for notification history saved by Recoverly. Imported records are encrypted again on this device.", "Recoverly में सेव नोटिफिकेशन हिस्ट्री का Export और Restore उपलब्ध है। इम्पोर्ट रिकॉर्ड इस डिवाइस पर दोबारा एन्क्रिप्ट होंगे।"), tr("ENCRYPTED EXPORT / RESTORE", "एन्क्रिप्टेड Export / Restore"), Aqua)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Button(enabled = !busy, onClick = { showExportDialog = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Violet), shape = RoundedCornerShape(13.dp)) {
                    Icon(Icons.Rounded.FileUpload, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(6.dp)); Text(tr("Export backup", "बैकअप Export"), fontSize = 11.sp)
                }
                OutlinedButton(enabled = !busy, onClick = { importLauncher.launch(arrayOf("application/octet-stream", "application/*")) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(13.dp)) {
                    Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(6.dp)); Text(tr("Restore backup", "बैकअप Restore"), fontSize = 11.sp)
                }
            }
        }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth(), color = Aqua) }
        if (status.isNotBlank()) item { Text(status, color = if (busy) Aqua else Muted, fontSize = 11.sp, lineHeight = 16.sp) }
        item { BackupFeature(Icons.Rounded.Forum, tr("WhatsApp chats", "WhatsApp चैट"), tr("WhatsApp chat history must be backed up and restored inside WhatsApp using the same phone number and Google account. Recoverly cannot access its private database.", "WhatsApp चैट का बैकअप और Restore उसी फोन नंबर और Google अकाउंट से WhatsApp के अंदर करना होगा। Recoverly उसका निजी डेटाबेस नहीं पढ़ सकता।"), tr("OFFICIAL WHATSAPP FLOW", "WhatsApp का आधिकारिक तरीका"), Violet) }
        item { BackupFeature(Icons.Rounded.Call, tr("Phone call logs", "फोन कॉल लॉग"), tr("Direct backup requires Android call-log permission and policy review. Not enabled in this build.", "इसके लिए Android Call Log अनुमति और नीति समीक्षा चाहिए। इस बिल्ड में चालू नहीं।"), tr("NOT ENABLED", "चालू नहीं"), Gold) }
        item { BackupFeature(Icons.Rounded.Sms, tr("SMS messages", "SMS मैसेज"), tr("SMS backup/restore requires default-SMS or eligible permission handling. Not enabled in this build.", "SMS Backup/Restore के लिए Default SMS भूमिका या पात्र अनुमति चाहिए। इस बिल्ड में चालू नहीं।"), tr("NOT ENABLED", "चालू नहीं"), Gold) }
        item { BackupFeature(Icons.Rounded.Lock, tr("Private vault files", "प्राइवेट वॉल्ट फाइलें"), tr("Vault files are encrypted on this device. Portable vault-file export is not included in the notification-history archive.", "वॉल्ट फाइलें इसी डिवाइस पर एन्क्रिप्ट होती हैं। Notification history archive में Vault फाइलें शामिल नहीं हैं।"), tr("DEVICE-BOUND ENCRYPTION", "डिवाइस-आधारित एन्क्रिप्शन"), Color(0xFFE99AB4)) }
    }
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false; exportPassword = "" },
            title = { Text(tr("Protect your backup", "बैकअप को सुरक्षित करें")) },
            text = {
                Column {
                    Text(tr("Set a password with at least 8 characters. You will need this exact password to restore the file.", "कम-से-कम 8 अक्षरों का पासवर्ड रखें। Restore के लिए यही पासवर्ड चाहिए।"), color = Muted, fontSize = 12.sp)
                    OutlinedTextField(exportPassword, { exportPassword = it }, label = { Text(tr("Backup password", "बैकअप पासवर्ड")) }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                }
            },
            confirmButton = {
                TextButton(enabled = exportPassword.length >= 8 && !busy, onClick = {
                    showExportDialog = false
                    exportLauncher.launch("Recoverly-backup.rly")
                }) { Text(tr("Continue", "आगे बढ़ें")) }
            },
            dismissButton = { TextButton(onClick = { showExportDialog = false; exportPassword = "" }) { Text(tr("Cancel", "रद्द करें")) } }
        )
    }
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false; importPassword = ""; pendingImport = null },
            title = { Text(tr("Restore encrypted backup", "एन्क्रिप्टेड बैकअप Restore करें")) },
            text = {
                Column {
                    Text(tr("Enter the password used when this backup was created. Existing records will remain; restored records will be added.", "बैकअप बनाते समय रखा गया पासवर्ड डालें। मौजूदा रिकॉर्ड सुरक्षित रहेंगे और नए रिकॉर्ड जुड़ेंगे।"), color = Muted, fontSize = 12.sp)
                    OutlinedTextField(importPassword, { importPassword = it }, label = { Text(tr("Backup password", "बैकअप पासवर्ड")) }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                }
            },
            confirmButton = {
                TextButton(enabled = importPassword.length >= 8 && !busy, onClick = {
                    val uri = pendingImport
                    val password = importPassword.toCharArray()
                    importPassword = ""
                    showImportDialog = false
                    pendingImport = null
                    scope.launch {
                        busy = true
                        status = tr("Checking and restoring backup…", "बैकअप जाँचकर Restore हो रहा है…")
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                val bytes = uri?.let { context.contentResolver.openInputStream(it)?.use { stream -> stream.readBytes() } } ?: error("Could not read backup file.")
                                require(bytes.size <= 50_000_000) { "Backup file is too large." }
                                val restored = BackupArchive.restore(bytes, password)
                                LocalNotificationStore(context).use { it.importRecords(restored) }
                            }.also { password.fill('\u0000') }
                        }
                        status = result.fold(
                            { added -> tr("Restore completed: ${added} new records added.", "Restore पूरा हुआ: ${added} नए रिकॉर्ड जोड़े गए।") },
                            { it.message ?: tr("Restore failed. Check the password and file.", "Restore असफल हुआ। पासवर्ड और फाइल जाँचें।") }
                        )
                        busy = false
                    }
                }) { Text(tr("Restore", "Restore")) }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false; importPassword = ""; pendingImport = null }) { Text(tr("Cancel", "रद्द करें")) } }
        )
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
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    var unlocked by remember { mutableStateOf(false) }
    var pinDialog by remember { mutableStateOf(!VaultSecurity.hasPin(context)) }
    var pin by remember { mutableStateOf("") }
    var files by remember { mutableStateOf(VaultSecurity.files(context)) }
    var message by remember { mutableStateOf("") }
    var exportName by remember { mutableStateOf<String?>(null) }

    val addFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && unlocked) runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Could not read selected file.")
            require(bytes.size <= 25_000_000) { "Vault files must be 25 MB or smaller." }
            val name = uri.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/') ?: "Private file"
            VaultSecurity.saveFile(context, name, bytes)
            files = VaultSecurity.files(context)
            message = tr("File encrypted and saved in your private vault.", "फाइल एन्क्रिप्ट होकर आपके प्राइवेट वॉल्ट में सेव हुई।")
        }.onFailure { message = it.message ?: tr("Could not secure this file.", "फाइल सुरक्षित नहीं हो सकी।") }
    }
    val exportFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        val name = exportName
        if (uri != null && name != null && unlocked) runCatching {
            val bytes = VaultSecurity.decryptFile(context, name)
            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Could not write exported file.")
            message = tr("File decrypted and exported. Keep the exported copy secure.", "फाइल डिक्रिप्ट होकर Export हुई। Export की गई कॉपी सुरक्षित रखें।")
        }.onFailure { message = it.message ?: tr("Could not export vault file.", "वॉल्ट फाइल Export नहीं हो सकी।") }
        exportName = null
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
        item {
            Text(tr("PRIVATE VAULT", "प्राइवेट वॉल्ट"), color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
            Text(tr("Your private space", "आपकी निजी जगह"), color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            InfoCard(Icons.Rounded.Lock, tr("PIN-protected encrypted storage", "PIN-सुरक्षित एन्क्रिप्टेड स्टोरेज"), tr("Files are encrypted with AES-GCM using a key held by Android Keystore. The PIN is stored only as a salted, slow password hash.", "फाइलें Android Keystore की AES-GCM key से एन्क्रिप्ट होती हैं। PIN केवल salted password hash के रूप में सेव होता है।"))
        }
        if (!unlocked) {
            item {
                Button(onClick = { pinDialog = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp)) {
                    Icon(Icons.Rounded.LockOpen, null); Spacer(Modifier.width(7.dp)); Text(if (VaultSecurity.hasPin(context)) tr("Unlock with PIN", "PIN से अनलॉक करें") else tr("Create vault PIN", "Vault PIN बनाएँ"))
                }
            }
            item {
                OutlinedButton(onClick = {
                    if (!VaultSecurity.hasPin(context)) { message = tr("Create a vault PIN first, then enable biometric unlock.", "पहले Vault PIN बनाएँ, फिर बायोमेट्रिक अनलॉक करें।"); pinDialog = true }
                    else if (activity == null) { message = tr("Biometric unlock is unavailable here.", "यहाँ बायोमेट्रिक अनलॉक उपलब्ध नहीं है।") }
                    else {
                        val authenticators = if (Build.VERSION.SDK_INT >= 30) BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL else BiometricManager.Authenticators.BIOMETRIC_STRONG
                        if (BiometricManager.from(context).canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
                            message = tr("Set up a device screen lock or supported biometric first.", "पहले डिवाइस स्क्रीन लॉक या समर्थित बायोमेट्रिक सेट करें।")
                        } else {
                            val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(context), object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                    unlocked = true
                                    files = VaultSecurity.files(context)
                                }
                                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) { message = errString.toString() }
                            })
                            val info = BiometricPrompt.PromptInfo.Builder().setTitle(tr("Unlock Recoverly Vault", "Recoverly Vault अनलॉक करें"))
                                .setSubtitle(tr("Confirm your identity to open private files", "निजी फाइलें खोलने के लिए पहचान सत्यापित करें"))
                                .setAllowedAuthenticators(authenticators).build()
                            prompt.authenticate(info)
                        }
                    }
                }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp)) {
                    Icon(Icons.Rounded.Fingerprint, null); Spacer(Modifier.width(7.dp)); Text(tr("Biometric / device unlock", "बायोमेट्रिक / डिवाइस अनलॉक"))
                }
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { addFileLauncher.launch(arrayOf("*/*")) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.Add, null); Text(tr("Add file", "फाइल जोड़ें"), fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = { unlocked = false }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.Lock, null); Text(tr("Lock vault", "Vault लॉक करें"), fontSize = 11.sp)
                    }
                }
            }
            item { Text(tr("ENCRYPTED FILES ON THIS DEVICE", "इस डिवाइस की एन्क्रिप्टेड फाइलें"), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
            if (files.isEmpty()) item { EmptyState(tr("Your vault is empty", "आपका Vault खाली है"), tr("Add a file to encrypt and store it privately on this device.", "फाइल जोड़ें; वह इस डिवाइस पर एन्क्रिप्ट होकर निजी रूप से सेव होगी।")) }
            items(files, key = { it }) { file ->
                val displayName = remember(file) { runCatching { VaultSecurity.displayName(context, file) }.getOrDefault(tr("Protected file", "सुरक्षित फाइल")) }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(Panel).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.InsertDriveFile, null, tint = Aqua)
                    Text(displayName, color = TextPrimary, fontSize = 10.sp, modifier = Modifier.weight(1f).padding(horizontal = 8.dp), maxLines = 2)
                    IconButton(onClick = { exportName = file; exportFileLauncher.launch(VaultSecurity.displayName(context, file)) }) { Icon(Icons.Rounded.FileDownload, tr("Export", "Export"), tint = Aqua) }
                    IconButton(onClick = { VaultSecurity.deleteFile(context, file); files = VaultSecurity.files(context) }) { Icon(Icons.Rounded.Delete, tr("Delete", "मिटाएँ"), tint = Gold) }
                }
            }
        }
        if (message.isNotBlank()) item { Text(message, color = Aqua, fontSize = 11.sp, lineHeight = 16.sp) }
        item { Text(tr("Important: Vault files are tied to this app installation's Android Keystore key. Export each file from inside the unlocked vault before moving it to another device. If the app is uninstalled or its Keystore key is lost, local vault files may become unrecoverable.", "ध्यान दें: Vault फाइलें इसी इंस्टॉलेशन की Android Keystore key से जुड़ी हैं। दूसरे डिवाइस पर ले जाने से पहले अनलॉक Vault से हर फाइल Export करें। ऐप हटने या Keystore key खोने पर स्थानीय फाइलें वापस नहीं मिल सकतीं।"), color = Gold, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(13.dp)) }
    }
    if (pinDialog) {
        AlertDialog(
            onDismissRequest = { pinDialog = false; pin = "" },
            title = { Text(if (VaultSecurity.hasPin(context)) tr("Unlock private vault", "प्राइवेट Vault अनलॉक करें") else tr("Create your vault PIN", "अपना Vault PIN बनाएँ")) },
            text = {
                Column {
                    Text(if (VaultSecurity.hasPin(context)) tr("Enter your 4–12 digit PIN.", "अपना 4–12 अंकों का PIN डालें।") else tr("Choose a 4–12 digit PIN. Keep it safe; there is no PIN recovery service.", "4–12 अंकों का PIN बनाएँ। इसे सुरक्षित रखें; PIN वापस पाने की सुविधा नहीं है।"), color = Muted, fontSize = 12.sp)
                    OutlinedTextField(pin, { value -> if (value.length <= 12 && value.all(Char::isDigit)) pin = value }, label = { Text("PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true)
                }
            },
            confirmButton = {
                TextButton(enabled = pin.length >= 4, onClick = {
                    runCatching {
                        if (VaultSecurity.hasPin(context)) {
                            check(VaultSecurity.verifyPin(context, pin.toCharArray())) { tr("Incorrect PIN.", "गलत PIN।") }
                        } else VaultSecurity.setPin(context, pin.toCharArray())
                        unlocked = true
                        files = VaultSecurity.files(context)
                        pinDialog = false; pin = ""; message = ""
                    }.onFailure { message = it.message ?: tr("PIN could not be verified.", "PIN सत्यापित नहीं हो सका।") }
                }) { Text(tr("Unlock", "अनलॉक करें")) }
            },
            dismissButton = { TextButton(onClick = { pinDialog = false; pin = "" }) { Text(tr("Cancel", "रद्द करें")) } }
        )
    }
}

@Composable
private fun SettingsScreen(
    hindi: Boolean,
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
    val pulse = rememberInfiniteTransition(label = "info-icon-pulse")
    val iconScale by pulse.animateFloat(0.96f, 1.06f, infiniteRepeatable(tween(1250), RepeatMode.Reverse), label = "info-icon-scale")
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).padding(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (icon == Icons.Rounded.Call || icon == Icons.Rounded.Forum) Color(0xFF25D366) else Violet, modifier = Modifier.size(23.dp).graphicsLayer { scaleX = iconScale; scaleY = iconScale })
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
    // Deep, rounded floating-button cradle: keep a visible gap below the Backup button.
    val dipStart = size.width * 0.34f
    val dipEnd = size.width * 0.66f
    val dipDepth = size.height * 0.70f
    moveTo(0f, 0f)
    lineTo(dipStart, 0f)
    cubicTo(size.width * 0.405f, 0f, size.width * 0.405f, dipDepth, size.width * 0.50f, dipDepth)
    cubicTo(size.width * 0.595f, dipDepth, size.width * 0.595f, 0f, dipEnd, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
private fun CurvedNavigation(selected: Tab, onSelect: (Tab) -> Unit) {
    val backupMotion = rememberInfiniteTransition(label = "backup-dock-motion")
    val uploadLift by backupMotion.animateFloat(1f, -3f, infiniteRepeatable(tween(850), RepeatMode.Reverse), label = "backup-upload-lift")
    val backupInteraction = remember { MutableInteractionSource() }
    val backupPressed by backupInteraction.collectIsPressedAsState()
    val backupScale by animateFloatAsState(if (backupPressed) .91f else 1f, tween(120), label = "backup-button-press")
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
            NavItem(Tab.Vault, selected, if (selected == Tab.Vault) Icons.Rounded.LockOpen else Icons.Rounded.Lock, onSelect)
            NavItem(Tab.Settings, selected, Icons.Rounded.Settings, onSelect)
        }
        Column(
            Modifier.align(Alignment.TopCenter).offset(y = 0.dp).size(62.dp)
                .graphicsLayer { scaleX = backupScale; scaleY = backupScale }
                .shadow(elevation = if (backupPressed) 5.dp else 13.dp, shape = CircleShape)
                .clip(CircleShape).background(
                    if (selected == Tab.Backup) Aqua else Violet
                ).clickable(interactionSource = backupInteraction, indication = null) { onSelect(Tab.Backup) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.CloudUpload, null, tint = Color.White, modifier = Modifier.size(23.dp).graphicsLayer { translationY = uploadLift })
            Text(tr("Backup", "बैकअप"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun NavItem(tab: Tab, selected: Tab, icon: ImageVector, onSelect: (Tab) -> Unit) {
    val active = selected == tab
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(if (pressed) .91f else 1f, tween(110), label = "nav-item-press")
    Column(
        Modifier.width(61.dp).graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .clip(RoundedCornerShape(15.dp))
            .background(if (active) Violet.copy(alpha = .19f) else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null) { onSelect(tab) }
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = if (active) Violet else Muted, modifier = Modifier.size(19.dp))
        Text(tabLabel(tab), color = if (active) Violet else Muted, fontSize = 8.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.padding(top = 3.dp))
        if (active) Box(Modifier.padding(top = 3.dp).size(width = 19.dp, height = 3.dp).clip(CircleShape).background(Aqua))
    }
}
