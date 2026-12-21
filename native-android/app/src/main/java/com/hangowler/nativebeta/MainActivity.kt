package com.hangowler.nativebeta

import android.os.Bundle
import android.media.MediaPlayer
import android.media.MediaRecorder
import java.io.File
import android.app.Activity
import android.view.View
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import android.Manifest
import android.content.pm.PackageManager
import android.provider.OpenableColumns
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.Uri
import androidx.core.content.FileProvider
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.activity.ComponentActivity
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.res.painterResource
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive as MenuArchive
import androidx.compose.material.icons.outlined.Chat as MenuChats
import androidx.compose.material.icons.outlined.ChatBubbleOutline as NavChatOutlined
import androidx.compose.material.icons.outlined.Explore as NavExploreOutlined
import androidx.compose.material.icons.outlined.Event as NavEventOutlined
import androidx.compose.material.icons.outlined.Groups as NavGroupsOutlined
import androidx.compose.material.icons.outlined.PersonOutline as NavPersonOutlined
import androidx.compose.material.icons.rounded.ChatBubble as NavChatRounded
import androidx.compose.material.icons.rounded.Explore as NavExploreRounded
import androidx.compose.material.icons.rounded.Event as NavEventRounded
import androidx.compose.material.icons.rounded.Groups as NavGroupsRounded
import androidx.compose.material.icons.rounded.Person as NavPersonRounded
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.foundation.border
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.webrtc.EglBase
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoTrack
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import org.json.JSONObject
import org.json.JSONArray
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback


// Android already renders the adaptive-icon system splash. A second Compose splash caused
// a visible owl-to-app flash, so keep startup in the native splash and render the real loading UI.
private const val SHOW_COMPOSE_STARTUP_SPLASH = false

private const val APP_LOCK_PIN_KEY = "app_lock_pin_hash"
private const val APP_LOCK_SALT_KEY = "app_lock_pin_salt"
private const val APP_LOCK_PASSWORD_KEY = "app_lock_password_hash"
private const val APP_LOCK_PASSWORD_SALT_KEY = "app_lock_password_salt"
private const val APP_LOCK_METHOD_KEY = "app_lock_method"
private const val APP_LOCK_ON_SCREEN_OFF_KEY = "app_lock_on_screen_off"

private fun createAppLockPinHash(pin: String, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(pin.toCharArray(), salt, 150_000, 256)
    return try {
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    } finally {
        spec.clearPassword()
    }
}

private fun saveAppLockPin(prefs: android.content.SharedPreferences, pin: String) {
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
    val hash = createAppLockPinHash(pin, salt)
    prefs.edit()
        .putString(APP_LOCK_SALT_KEY, android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP))
        .putString(APP_LOCK_PIN_KEY, android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP))
        .putString(APP_LOCK_METHOD_KEY, "pin")
        .remove(APP_LOCK_PASSWORD_KEY)
        .remove(APP_LOCK_PASSWORD_SALT_KEY)
        .putInt("app_lock_failed_attempts", 0)
        .putLong("app_lock_blocked_until", 0L)
        .putBoolean("app_lock_enabled", true)
        .apply()
}

private fun verifyAppLockPin(prefs: android.content.SharedPreferences, pin: String): Boolean {
    val saltText = prefs.getString(APP_LOCK_SALT_KEY, null) ?: return false
    val hashText = prefs.getString(APP_LOCK_PIN_KEY, null) ?: return false
    return try {
        val salt = android.util.Base64.decode(saltText, android.util.Base64.NO_WRAP)
        val expected = android.util.Base64.decode(hashText, android.util.Base64.NO_WRAP)
        MessageDigest.isEqual(expected, createAppLockPinHash(pin, salt))
    } catch (_: Exception) { false }
}

private fun saveAppLockPassword(prefs: android.content.SharedPreferences, password: String) {
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
    val hash = createAppLockPinHash(password, salt)
    prefs.edit()
        .putString(APP_LOCK_PASSWORD_SALT_KEY, android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP))
        .putString(APP_LOCK_PASSWORD_KEY, android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP))
        .putString(APP_LOCK_METHOD_KEY, "password")
        .remove(APP_LOCK_PIN_KEY)
        .remove(APP_LOCK_SALT_KEY)
        .putInt("app_lock_failed_attempts", 0)
        .putLong("app_lock_blocked_until", 0L)
        .putBoolean("app_lock_enabled", true)
        .apply()
}

private fun verifyAppLockPassword(prefs: android.content.SharedPreferences, password: String): Boolean {
    val saltText = prefs.getString(APP_LOCK_PASSWORD_SALT_KEY, null) ?: return false
    val hashText = prefs.getString(APP_LOCK_PASSWORD_KEY, null) ?: return false
    return try {
        val salt = android.util.Base64.decode(saltText, android.util.Base64.NO_WRAP)
        val expected = android.util.Base64.decode(hashText, android.util.Base64.NO_WRAP)
        MessageDigest.isEqual(expected, createAppLockPinHash(password, salt))
    } catch (_: Exception) { false }
}

private fun vibrateAppLock(context: android.content.Context, strong: Boolean = false) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (vibrator.hasVibrator()) {
            val duration = if (strong) 90L else 22L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(duration, if (strong) 180 else 65))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            }
        }
    } catch (_: Exception) { }
}


private val OwlGreen = Color(0xFF299B70)
internal data class OwlPalette(
    val primary: Color, val deepPurple: Color, val canvas: Color, val ink: Color,
    val muted: Color, val line: Color, val lilac: Color, val surface: Color,
    val surfaceAlt: Color, val danger: Color
)
private val OwlLightPalette = OwlPalette(
    // HangOwler's light-first social design system: crisp white surfaces and a
    // consistent violet brand accent shared by navigation and primary actions.
    Color(0xFF6D4AFF), Color(0xFF38256D), Color(0xFFFBFAFF), Color(0xFF211B32),
    Color(0xFF77718A), Color(0xFFECEAF3), Color(0xFFF0EDFF), Color.White,
    Color(0xFFF8F6FF), Color(0xFFB94B43)
)
private val OwlDarkPalette = OwlPalette(
    Color(0xFFB9A5FF), Color(0xFF34265D), Color(0xFF111019), Color(0xFFF2EFFA),
    Color(0xFFB2ABBF), Color(0xFF34303F), Color(0xFF2A2438), Color(0xFF1C1926),
    Color(0xFF24202F), Color(0xFFFF8B83)
)
internal val LocalOwlPalette = staticCompositionLocalOf { OwlLightPalette }
private val LocalOwlReduceMotion = staticCompositionLocalOf { false }
private enum class OwlAccent(val key: String, val light: Color, val dark: Color, val lightDeep: Color, val darkDeep: Color, val lightTint: Color, val darkTint: Color) {
    Violet("Violet", Color(0xFF6D4AFF), Color(0xFFB9A5FF), Color(0xFF38256D), Color(0xFF34265D), Color(0xFFF0EDFF), Color(0xFF2A2438)),
    Blue("Ocean blue", Color(0xFF2868C8), Color(0xFF8AB9FF), Color(0xFF173D78), Color(0xFF294A75), Color(0xFFEAF2FF), Color(0xFF202C40)),
    Teal("Mint teal", Color(0xFF087F78), Color(0xFF72D9CC), Color(0xFF07534F), Color(0xFF245B57), Color(0xFFE2F7F3), Color(0xFF203B39)),
    Rose("Soft rose", Color(0xFFC04470), Color(0xFFFFA0C0), Color(0xFF762340), Color(0xFF6B3349), Color(0xFFFFEDF3), Color(0xFF402530)),
    Amber("Warm amber", Color(0xFF9A6500), Color(0xFFFFCA76), Color(0xFF684400), Color(0xFF674B22), Color(0xFFFFF4DB), Color(0xFF3B3020));
    companion object { fun fromKey(key: String) = entries.firstOrNull { it.key == key } ?: Violet }
}
private enum class AppearanceMode(val key: String) {
    System("System default"), Light("Light mode"), Dark("Dark mode");
    companion object { fun fromKey(key: String) = entries.firstOrNull { it.key == key } ?: System }
}
private enum class OwlTextScale(val key: String, val factor: Float) {
    Compact("Compact", 0.92f), Standard("Standard", 1f), Large("Large", 1.12f);
    companion object { fun fromKey(key: String) = entries.firstOrNull { it.key == key } ?: Standard }
}

class MainActivity : FragmentActivity() {
    private val notificationIntentState = mutableStateOf<Intent?>(null)
    private val appLockEnabledState = mutableStateOf(false)
    private val appLockedState = mutableStateOf(false)
    private var screenOffReceiver: BroadcastReceiver? = null
    private fun appLockAvailable(): Boolean = true

    private fun setAppLockWindowProtection(enabled: Boolean) {
        if (enabled) {
            window.setFlags(
                android.view.WindowManager.LayoutParams.FLAG_SECURE,
                android.view.WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Unlock is handled by HangOwler's own PIN screen, never by the phone's lock screen.
    // FLAG_SECURE also hides the locked app snapshot from screenshots and the Recents screen.
    private fun requestAppUnlock() {
        if (appLockEnabledState.value) {
            appLockedState.value = true
            setAppLockWindowProtection(true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Match the system splash and first Activity frame to the saved appearance mode.
        // This prevents a bright/dark flash before Compose applies the user's palette.
        val savedAppearance = getSharedPreferences("hangowler_preferences", MODE_PRIVATE)
            .getString("appearance_mode", "System default")
        val systemDarkAtLaunch = (resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val darkAtLaunch = savedAppearance == "Dark mode" ||
            (savedAppearance != "Light mode" && systemDarkAtLaunch)
        window.statusBarColor = if (darkAtLaunch) android.graphics.Color.rgb(17, 16, 25)
            else android.graphics.Color.rgb(247, 245, 252)
        window.navigationBarColor = if (darkAtLaunch) android.graphics.Color.rgb(28, 25, 38)
            else android.graphics.Color.rgb(255, 255, 255)
        window.decorView.systemUiVisibility = if (darkAtLaunch) 0 else
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        // Preserve notification deep links on cold start as well as onNewIntent.
        notificationIntentState.value = intent.takeIf {
            it.hasExtra(OrionUpdateCheckWorker.EXTRA_OPEN_UPDATE_CENTER) ||
                it.hasExtra(HangOwlerMessagingService.EXTRA_CALL_ID) ||
                it.hasExtra(HangOwlerMessagingService.EXTRA_CONVERSATION_ID)
        }
        val securityPrefs = getSharedPreferences("hangowler_security_preferences", MODE_PRIVATE)
        screenOffReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: android.content.Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_SCREEN_OFF && appLockEnabledState.value &&
                    securityPrefs.getBoolean(APP_LOCK_ON_SCREEN_OFF_KEY, true)) {
                    appLockedState.value = true
                    setAppLockWindowProtection(true)
                }
            }
        }
        val screenOffFilter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(screenOffReceiver, screenOffFilter, android.content.Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(screenOffReceiver, screenOffFilter)
        }
        appLockEnabledState.value = securityPrefs.getBoolean("app_lock_enabled", false) &&
            (if (securityPrefs.getString(APP_LOCK_METHOD_KEY, "pin") == "password") {
                securityPrefs.contains(APP_LOCK_PASSWORD_KEY) && securityPrefs.contains(APP_LOCK_PASSWORD_SALT_KEY)
            } else {
                securityPrefs.contains(APP_LOCK_PIN_KEY) && securityPrefs.contains(APP_LOCK_SALT_KEY)
            })
        appLockedState.value = appLockEnabledState.value
        setAppLockWindowProtection(appLockedState.value)
        OrionUpdateScheduler.schedule(this)
        setContent {
            HangOwlerNativeApp(
                notificationIntentState.value,
                appLockEnabledState.value,
                appLockedState.value,
                appLockAvailable(),
                onAppLockChange = { enabled ->
                    if (!enabled || appLockAvailable()) {
                        if (!enabled) {
                            securityPrefs.edit().putBoolean("app_lock_enabled", false).apply()
                            appLockEnabledState.value = false
                            appLockedState.value = false
                            setAppLockWindowProtection(false)
                        } else if (if (securityPrefs.getString(APP_LOCK_METHOD_KEY, "pin") == "password") {
                            securityPrefs.contains(APP_LOCK_PASSWORD_KEY) && securityPrefs.contains(APP_LOCK_PASSWORD_SALT_KEY)
                        } else {
                            securityPrefs.contains(APP_LOCK_PIN_KEY) && securityPrefs.contains(APP_LOCK_SALT_KEY)
                        }) {
                            securityPrefs.edit().putBoolean("app_lock_enabled", true).apply()
                            appLockEnabledState.value = true
                            appLockedState.value = true
                            setAppLockWindowProtection(true)
                        }
                    }
                },
                onUnlockRequest = { requestAppUnlock() },
                onUnlockSuccess = {
                    appLockedState.value = false
                    setAppLockWindowProtection(false)
                },
                onLockNow = {
                    appLockedState.value = true
                    setAppLockWindowProtection(true)
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (appLockEnabledState.value && appLockedState.value) requestAppUnlock()
    }

    override fun onStop() {
        val lockPrefs = getSharedPreferences("hangowler_security_preferences", MODE_PRIVATE)
        if (appLockEnabledState.value && lockPrefs.getBoolean(APP_LOCK_ON_SCREEN_OFF_KEY, true)) {
            appLockedState.value = true
            setAppLockWindowProtection(true)
        }
        super.onStop()
    }

    override fun onDestroy() {
        screenOffReceiver?.let { receiver ->
            try { unregisterReceiver(receiver) } catch (_: IllegalArgumentException) { }
        }
        screenOffReceiver = null
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Update Compose navigation in place. Recreating the Activity disposes the WebRTC engine.
        notificationIntentState.value = intent
    }
}

internal val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.English }
@Volatile internal var activeAppLanguage: AppLanguage = AppLanguage.English

internal enum class AppLanguage(val code: String, val nativeName: String) {
    English("en", "English"), Kiswahili("sw", "Kiswahili"), French("fr", "Français"),
    Arabic("ar", "العربية"), Portuguese("pt", "Português"), Spanish("es", "Español"),
    ChineseSimplified("zh-CN", "简体中文（中国大陆）"),
    ChineseTraditionalTaiwan("zh-TW", "繁體中文（台灣）"), Korean("ko", "한국어"), Japanese("ja", "日本語");
    companion object { fun fromCode(code: String) = entries.firstOrNull { it.code == code } ?: English }
}
private fun appTextTPart0(): Map<String, List<String>> = mapOf(
    "Filter Discoveries" to listOf("Filter Discoveries", "Chuja Ugunduzi", "Filtrer les découvertes", "تصفية الاكتشافات", "Filtrar descobertas", "Filtrar descubrimientos", "筛选发现", "篩選探索", "발견 필터", "発見を絞り込む"),
    "Reset" to listOf("Reset", "Weka upya", "Réinitialiser", "إعادة ضبط", "Redefinir", "Restablecer", "重置", "重設", "초기화", "リセット"),
    "Hours" to listOf("Hours", "Saa za kazi", "Horaires", "ساعات العمل", "Horários", "Horarios", "营业时间", "營業時間", "운영 시간", "営業時間"),
    "Vibe / Activity" to listOf("Vibe / Activity", "Mazingira / Shughuli", "Ambiance / Activité", "الأجواء / النشاط", "Clima / Atividade", "Ambiente / Actividad", "氛围 / 活动", "氛圍 / 活動", "분위기 / 활동", "雰囲気 / アクティビティ"),
    "Atmosphere / Noise" to listOf("Atmosphere / Noise", "Mazingira / Kelele", "Ambiance / Bruit", "الأجواء / الضوضاء", "Ambiente / Ruído", "Ambiente / Ruido", "氛围 / 噪音", "氛圍 / 噪音", "분위기 / 소음", "雰囲気 / 音量"),
    "Night-Owl Activity Level: " to listOf("Night-Owl Activity Level: ", "Kiwango cha shughuli za Night-Owl: ", "Niveau d’activité nocturne : ", "مستوى نشاط الساهرين: ", "Nível de atividade noturna: ", "Nivel de actividad nocturna: ", "夜猫子活跃度：", "夜貓子活躍度：", "심야 활동 수준: ", "夜型アクティビティレベル: "),
    "Distance: Up to " to listOf("Distance: Up to ", "Umbali: hadi ", "Distance : jusqu’à ", "المسافة: حتى ", "Distância: até ", "Distancia: hasta ", "距离：最多 ", "距離：最多 ", "거리: 최대 ", "距離: 最大 "),
    "Show Night-Owl Spots" to listOf("Show Night-Owl Spots", "Onyesha maeneo ya Night-Owl", "Afficher les lieux nocturnes", "عرض أماكن الساهرين", "Mostrar locais noturnos", "Mostrar lugares nocturnos", "显示夜猫子地点", "顯示夜貓子地點", "심야 명소 보기", "夜型スポットを表示"),
    "Map & Live Hotspots" to listOf("Map & Live Hotspots", "Ramani na maeneo yenye shughuli", "Carte et lieux actifs", "الخريطة والأماكن النشطة", "Mapa e locais ativos", "Mapa y lugares activos", "地图与实时热门地点", "地圖與即時熱門地點", "지도 및 실시간 핫스팟", "地図とライブスポット"),
    "Illustrative map · live location data not connected" to listOf("Illustrative map · live location data not connected", "Ramani ya mfano · data ya eneo haijaunganishwa", "Carte illustrative · données de localisation non connectées", "خريطة توضيحية · بيانات الموقع غير متصلة", "Mapa ilustrativo · dados de localização não conectados", "Mapa ilustrativo · datos de ubicación no conectados", "示意地图 · 实时位置数据尚未连接", "示意地圖 · 即時位置資料尚未連接", "예시 지도 · 실시간 위치 데이터가 연결되지 않음", "イメージ地図 · ライブ位置情報は未接続"),
    "Moonlight Café · Preview" to listOf("Moonlight Café · Preview", "Moonlight Café · Hakiki", "Moonlight Café · Aperçu", "Moonlight Café · معاينة", "Moonlight Café · Prévia", "Moonlight Café · Vista previa", "Moonlight Café · 预览", "Moonlight Café · 預覽", "Moonlight Café · 미리보기", "Moonlight Café · プレビュー"),
    "Sample rating · live check-ins unavailable" to listOf("Sample rating · live check-ins unavailable", "Ukadiriaji wa mfano · usajili wa moja kwa moja haupatikani", "Note indicative · arrivées en direct indisponibles", "تقييم تجريبي · تسجيلات الوصول المباشرة غير متاحة", "Classificação de exemplo · check-ins ao vivo indisponíveis", "Valoración de muestra · registros en vivo no disponibles", "示例评分 · 暂无实时签到", "示例評分 · 暫無即時簽到", "샘플 평점 · 실시간 체크인 사용 불가", "サンプル評価 · ライブチェックインは利用できません"),
    "Get Directions" to listOf("Get Directions", "Pata maelekezo", "Itinéraire", "الاتجاهات", "Obter direções", "Cómo llegar", "获取路线", "取得路線", "길찾기", "道順"),
    "Join Hangout" to listOf("Join Hangout", "Jiunge na Hangout", "Rejoindre la sortie", "انضم إلى اللقاء", "Participar do encontro", "Unirse al encuentro", "加入聚会", "加入聚會", "모임 참여", "ハングアウトに参加"),
    "Happening Right Now · Active Hotspots" to listOf("Happening Right Now · Active Hotspots", "Yanayoendelea sasa · maeneo yenye shughuli", "En ce moment · lieux actifs", "يحدث الآن · أماكن نشطة", "Acontecendo agora · locais ativos", "Ocurriendo ahora · lugares activos", "正在发生 · 热门地点", "正在發生 · 熱門地點", "지금 진행 중 · 활성 핫스팟", "開催中 · アクティブスポット"),
    "Sample venue cards — live hotspot data is not connected." to listOf("Sample venue cards — live hotspot data is not connected.", "Kadi za mfano — data ya maeneo haijaunganishwa.", "Cartes de lieux d’exemple — données en direct non connectées.", "بطاقات أماكن تجريبية — بيانات المواقع المباشرة غير متصلة.", "Cartões de locais de exemplo — dados ao vivo não conectados.", "Tarjetas de lugares de muestra — datos en vivo no conectados.", "示例地点卡片 — 实时热门地点数据尚未连接。", "示例地點卡片 — 即時熱門地點資料尚未連接。", "샘플 장소 카드 — 실시간 핫스팟 데이터가 연결되지 않았습니다.", "サンプルスポットカード — ライブデータは未接続です。"),
    "Curated Late-Night Guides" to listOf("Curated Late-Night Guides", "Mwongozo wa maeneo ya usiku", "Guides nocturnes sélectionnés", "أدلة مختارة للحياة الليلية", "Guias noturnos selecionados", "Guías nocturnas seleccionadas", "精选深夜指南", "精選深夜指南", "엄선된 심야 가이드", "厳選ナイトガイド"),
    "Top Late-Night Spots in Your City" to listOf("Top Late-Night Spots in Your City", "Maeneo bora ya usiku katika jiji lako", "Meilleurs lieux nocturnes de votre ville", "أفضل الأماكن الليلية في مدينتك", "Melhores lugares noturnos da sua cidade", "Mejores lugares nocturnos de tu ciudad", "你所在城市的深夜好去处", "你所在城市的深夜好去處", "내 도시의 인기 심야 명소", "街で人気の深夜スポット"),
    "Eat · Drink · Hang Out" to listOf("Eat · Drink · Hang Out", "Kula · Kunywa · Pumzika", "Manger · Boire · Sortir", "تناول الطعام · اشرب · استمتع", "Comer · Beber · Curtir", "Comer · Beber · Pasar el rato", "美食 · 饮品 · 聚会", "美食 · 飲品 · 聚會", "먹기 · 마시기 · 어울리기", "食べる · 飲む · 集まる"),
    "Trending Nearby" to listOf("Trending Nearby", "Vinavyovuma karibu", "Tendances à proximité", "الرائج بالقرب منك", "Em alta por perto", "Tendencias cercanas", "附近热门", "附近熱門", "주변 인기", "近くのトレンド"),
    "Preview" to listOf("Preview", "Hakiki", "Aperçu", "معاينة", "Prévia", "Vista previa", "预览", "預覽", "미리보기", "プレビュー"),
    "View Details" to listOf("View Details","Tazama maelezo","Voir les détails","عرض التفاصيل","Ver detalhes","Ver detalles","查看详情","查看詳細資料","세부정보 보기","詳細を見る"),
    "No map app is available to open this location." to listOf("No map app is available to open this location.","Hakuna programu ya ramani inayopatikana kufungua eneo hili.","Aucune application de cartographie n'est disponible pour ouvrir cet emplacement.","لا يتوفر تطبيق خرائط لفتح هذا الموقع.","Não há aplicativo de mapas disponível para abrir este local.","No hay ninguna aplicación de mapas disponible para abrir esta ubicación.","没有可用于打开此位置的地图应用。","沒有可用來開啟此位置的地圖應用程式。","이 위치를 열 수 있는 지도 앱이 없습니다.","この場所を開く地図アプリがありません。"),
    "Chats" to listOf("Chats","Mazungumzo","Discussions","المحادثات","Conversas","Chats", "聊天", "聊天", "채팅", "チャット"),
    "Audio and video calls are available in private chats only." to listOf("Audio and video calls are available in private chats only.","Simu za sauti na video zinapatikana kwenye mazungumzo binafsi pekee.","Les appels audio et vidéo sont disponibles uniquement dans les discussions privées.","المكالمات الصوتية والمرئية متاحة في المحادثات الخاصة فقط.","As chamadas de áudio e vídeo estão disponíveis apenas em conversas privadas.","Las llamadas de audio y vídeo solo están disponibles en chats privados.","语音和视频通话仅在私人聊天中提供。","語音和視訊通話僅適用於私人聊天。","음성 및 영상 통화는 개인 채팅에서만 사용할 수 있습니다.","音声通話とビデオ通話はプライベートチャットでのみ利用できます。"),
    "Start audio call" to listOf("Start audio call","Anzisha simu ya sauti","Démarrer un appel audio","بدء مكالمة صوتية","Iniciar chamada de áudio","Iniciar llamada de audio","开始语音通话","開始語音通話","음성 통화 시작","音声通話を開始"),
    "Start video call" to listOf("Start video call","Anzisha simu ya video","Démarrer un appel vidéo","بدء مكالمة فيديو","Iniciar chamada de vídeo","Iniciar llamada de vídeo","开始视频通话","開始視訊通話","영상 통화 시작","ビデオ通話を開始"),
    "Sticker emojis" to listOf("Sticker emojis","Vibandiko vya emoji","Autocollants emoji","ملصقات الرموز التعبيرية","Autocolantes de emoji","Pegatinas emoji","表情贴纸","表情貼圖","스티커 이모지","ステッカー絵文字"),
    "Choose one to add it to your message." to listOf("Choose one to add it to your message.","Chagua moja ili kuiongeza kwenye ujumbe wako.","Choisissez-en un pour l’ajouter à votre message.","اختر واحدًا لإضافته إلى رسالتك.","Escolhe um para o adicionar à tua mensagem.","Elige uno para añadirlo a tu mensaje.","选择一个添加到你的消息中。","選擇一個加入你的訊息。","메시지에 추가할 항목을 선택하세요.","メッセージに追加するものを選択してください。"),
    "No Google account is available on this device. Add an account or continue with email." to listOf("No Google account is available on this device. Add an account or continue with email.","Hakuna akaunti ya Google kwenye kifaa hiki. Ongeza akaunti au endelea kwa barua pepe.","Aucun compte Google n’est disponible sur cet appareil. Ajoutez un compte ou continuez par e-mail.","لا يتوفر حساب Google على هذا الجهاز. أضف حسابًا أو تابع باستخدام البريد الإلكتروني.","Não há uma conta Google disponível neste dispositivo. Adiciona uma conta ou continua com e-mail.","No hay ninguna cuenta de Google disponible en este dispositivo. Añade una cuenta o continúa con correo electrónico.","此设备上没有可用的 Google 帐户。请添加帐户或使用电子邮件继续。","此裝置沒有可用的 Google 帳戶。請新增帳戶或使用電子郵件繼續。","이 기기에서 사용할 수 있는 Google 계정이 없습니다. 계정을 추가하거나 이메일로 계속하세요.","この端末では Google アカウントを利用できません。アカウントを追加するか、メールで続行してください。"),
    "Add Google account" to listOf("Add Google account","Ongeza akaunti ya Google","Ajouter un compte Google","إضافة حساب Google","Adicionar conta Google","Añadir cuenta de Google","添加 Google 帐户","新增 Google 帳戶","Google 계정 추가","Google アカウントを追加"),
    "More" to listOf("More","Zaidi","Plus","المزيد","Mais","Más","更多","更多","더보기","その他"),
    "Find people" to listOf("Find people","Tafuta watu","Trouver des personnes","ابحث عن أشخاص","Encontrar pessoas","Encontrar personas","查找联系人","尋找聯絡人","사람 찾기","人を探す"),
    "Clear filters" to listOf("Clear filters","Futa vichujio","Effacer les filtres","مسح عوامل التصفية","Limpar filtros","Borrar filtros","清除筛选条件","清除篩選條件","필터 지우기","フィルターをクリア"),
    "More message actions" to listOf("More message actions","Vitendo zaidi vya ujumbe","Plus d’actions sur le message","المزيد من إجراءات الرسائل","Mais ações da mensagem","Más acciones del mensaje","更多消息操作","更多訊息操作","메시지 추가 작업","その他のメッセージ操作"),
    "Favorite" to listOf("Favorite","Kipendwa","Favori","المفضلة","Favorito","Favorito","收藏","收藏","즐겨찾기","お気に入り"),
    "Search chats" to listOf("Search chats","Tafuta mazungumzo","Rechercher des discussions","البحث في المحادثات","Pesquisar conversas","Buscar chats","搜索聊天","搜尋聊天","채팅 검색","チャットを検索"),
    "Clear" to listOf("Clear","Futa","Effacer","مسح","Limpar","Borrar","清除","清除","지우기","クリア"),
    "All" to listOf("All","Yote","Tout","الكل","Todas","Todos","全部","全部","전체","すべて"),
    "Private" to listOf("Private","Binafsi","Privées","خاصة","Privadas","Privados","私聊","私人","개인","プライベート"),
    "Public" to listOf("Public","Wazi","Public","عام","Público","Público","公开","公開","공개","公開"),
    "Profile visibility" to listOf("Profile visibility","Mwonekano wa wasifu","Visibilité du profil","ظهور الملف الشخصي","Visibilidade do perfil","Visibilidad del perfil","个人资料可见性","個人資料可見度","프로필 공개 범위","プロフィールの公開範囲"),
    "Choose who can discover your profile." to listOf("Choose who can discover your profile.","Chagua watu wanaoweza kugundua wasifu wako.","Choisissez qui peut découvrir votre profil.","اختر من يمكنه العثور على ملفك الشخصي.","Escolha quem pode descobrir o seu perfil.","Elige quién puede encontrar tu perfil.","选择谁可以发现你的个人资料。","選擇誰可以找到你的個人資料。","내 프로필을 찾을 수 있는 사람을 선택하세요.","プロフィールを見つけられる相手を選択してください。"),
    "Groups" to listOf("Groups","Vikundi","Groupes","المجموعات","Grupos","Grupos","群组","群組","그룹","グループ"),
    "No chats match your search" to listOf("No chats match your search","Hakuna mazungumzo yanayolingana na utafutaji wako","Aucune discussion ne correspond à votre recherche","لا توجد محادثات تطابق بحثك","Nenhuma conversa corresponde à tua pesquisa","Ningún chat coincide con tu búsqueda","没有符合搜索条件的聊天","沒有符合搜尋條件的聊天","검색과 일치하는 채팅이 없습니다","検索に一致するチャットはありません"),
    "Try another name or switch the chat filter." to listOf("Try another name or switch the chat filter.","Jaribu jina lingine au badilisha kichujio cha mazungumzo.","Essayez un autre nom ou changez le filtre des discussions.","جرّب اسمًا آخر أو غيّر عامل تصفية المحادثات.","Experimenta outro nome ou muda o filtro de conversas.","Prueba otro nombre o cambia el filtro de chats.","试试其他名称或切换聊天筛选条件。","試試其他名稱或切換聊天篩選條件。","다른 이름을 입력하거나 채팅 필터를 변경하세요.","別の名前を試すか、チャットフィルターを変更してください。"),
    "Calls" to listOf("Calls","Simu","Appels","المكالمات","Chamadas","Llamadas", "通话", "通話", "통화", "通話"),
    "Start audio or video calls here. Incoming calls appear here too." to listOf(
            "Start audio or video calls here. Incoming calls appear here too.",
            "Anzisha simu za sauti au video hapa. Simu zinazoingia zitaonekana hapa pia.",
            "Lancez des appels audio ou vidéo ici. Les appels entrants apparaîtront également ici.",
            "ابدأ مكالمات صوتية أو مرئية من هنا. وستظهر المكالمات الواردة هنا أيضًا.",
            "Inicia chamadas de áudio ou vídeo aqui. As chamadas recebidas também aparecem aqui.",
            "Inicia llamadas de audio o vídeo aquí. Las llamadas entrantes también aparecerán aquí.",
            "在这里发起语音或视频通话。来电也会显示在这里。",
            "在這裡發起語音或視訊通話。來電也會顯示在這裡。",
            "여기에서 음성 또는 영상 통화를 시작하세요. 수신 전화도 여기에 표시됩니다.",
            "ここから音声通話またはビデオ通話を開始できます。着信もここに表示されます。"
        ),
    "Start a call" to listOf("Start a call","Anzisha simu","Démarrer un appel","بدء مكالمة","Iniciar chamada","Iniciar llamada","发起通话","開始通話","통화 시작","通話を開始"),
    "Private chats" to listOf("Private chats","Mazungumzo binafsi","Discussions privées","المحادثات الخاصة","Conversas privadas","Chats privados","私聊","私人聊天","개인 채팅","プライベートチャット"),
    "Loading contacts" to listOf("Loading contacts","Inapakia watu wa kuwasiliana nao","Chargement des contacts","جارٍ تحميل جهات الاتصال","A carregar contactos","Cargando contactos","正在加载联系人","正在載入聯絡人","연락처 불러오는 중","連絡先を読み込み中"),
    "Finding people you can call…" to listOf("Finding people you can call…","Inatafuta watu unaoweza kuwapigia simu…","Recherche des personnes que vous pouvez appeler…","جارٍ البحث عن أشخاص يمكنك الاتصال بهم…","A procurar pessoas a quem podes ligar…","Buscando personas a las que puedes llamar…","正在查找可通话的联系人…","正在尋找可通話的聯絡人…","통화할 수 있는 사람을 찾는 중…","通話できる相手を検索中…"),
    "No people to call yet" to listOf("No people to call yet","Bado hakuna mtu wa kumpigia simu","Aucune personne à appeler pour le moment","لا يوجد أشخاص للاتصال بهم بعد","Ainda não há pessoas para ligar","Todavía no hay personas a las que llamar","暂无可通话联系人","目前沒有可通話的聯絡人","아직 통화할 사람이 없습니다","通話できる相手がまだいません"),
    "Start a private chat with a HangOwler user first. You can then call them here." to listOf(
            "Start a private chat with a HangOwler user first. You can then call them here.",
            "Anza mazungumzo binafsi na mtumiaji wa HangOwler kwanza. Kisha unaweza kumpigia simu hapa.",
            "Commencez d’abord une discussion privée avec un utilisateur HangOwler. Vous pourrez ensuite l’appeler ici.",
            "ابدأ أولًا محادثة خاصة مع مستخدم HangOwler. يمكنك بعد ذلك الاتصال به من هنا.",
            "Começa primeiro uma conversa privada com um utilizador HangOwler. Depois podes ligar-lhe aqui.",
            "Primero inicia un chat privado con un usuario de HangOwler. Después podrás llamarlo aquí.",
            "请先与 HangOwler 用户开始私人聊天，然后即可在这里呼叫对方。",
            "請先與 HangOwler 使用者開始私人聊天，之後即可在這裡呼叫對方。",
            "먼저 HangOwler 사용자와 개인 채팅을 시작하세요. 그런 다음 여기에서 통화할 수 있습니다.",
            "まず HangOwler ユーザーとプライベートチャットを開始してください。その後、ここから通話できます。"
        ),
    "Showing saved on-device call history. Account sync is unavailable." to listOf(
            "Showing saved on-device call history. Account sync is unavailable.",
            "Inaonyesha historia ya simu iliyohifadhiwa kwenye kifaa. Usawazishaji wa akaunti haupatikani.",
            "Historique des appels enregistré sur cet appareil affiché. La synchronisation du compte est indisponible.",
            "يتم عرض سجل المكالمات المحفوظ على هذا الجهاز. مزامنة الحساب غير متاحة.",
            "A mostrar o histórico de chamadas guardado neste dispositivo. A sincronização da conta não está disponível.",
            "Se muestra el historial de llamadas guardado en este dispositivo. La sincronización de la cuenta no está disponible.",
            "正在显示保存在此设备上的通话记录。账户同步暂不可用。",
            "正在顯示儲存在此裝置上的通話記錄。帳戶同步目前無法使用。",
            "이 기기에 저장된 통화 기록을 표시합니다. 계정 동기화를 사용할 수 없습니다.",
            "この端末に保存された通話履歴を表示しています。アカウント同期は利用できません。"
        ),
    "Contacts" to listOf("Contacts","Mawasiliano","Contacts","جهات الاتصال","Contactos","Contactos", "联系人", "聯絡人", "연락처", "連絡先"),
    "Settings" to listOf("Settings","Mipangilio","Paramètres","الإعدادات","Definições","Ajustes", "设置", "設定", "설정", "設定"),
    "Profile" to listOf("Profile","Wasifu","Profil","الملف الشخصي","Perfil","Perfil", "个人资料", "個人資料", "프로필", "プロフィール")
)

private fun appTextTPart1(): Map<String, List<String>> = mapOf(
    "Language" to listOf("Language","Lugha","Langue","اللغة","Idioma","Idioma", "语言", "語言", "언어", "言語"),
    "Choose the language used throughout HangOwler." to listOf("Choose the language used throughout HangOwler.","Chagua lugha itakayotumika kwenye HangOwler.","Choisissez la langue utilisée dans HangOwler.","اختر اللغة المستخدمة في HangOwler.","Escolha o idioma usado no HangOwler.","Elige el idioma que se usará en HangOwler.", "选择 HangOwler 全应用使用的语言。", "選擇 HangOwler 全應用使用的語言。", "HangOwler 전체에서 사용할 언어를 선택하세요.", "HangOwler 전체에서 사용할 언어를 선택하세요."),
    "Privacy" to listOf("Privacy","Faragha","Confidentialité","الخصوصية","Privacidade","Privacidad", "隐私", "隱私", "개인정보 보호", "プライバシー"),
    "Control the activity information other people can see." to listOf("Control the activity information other people can see.","Dhibiti taarifa za shughuli ambazo watu wengine wanaweza kuona.","Contrôlez les informations d’activité visibles par les autres.","تحكم في معلومات النشاط التي يمكن للآخرين رؤيتها.","Controle as informações de atividade que outras pessoas podem ver.","Controla la información de actividad que otras personas pueden ver.", "管理其他人可以看到的活动信息。", "管理其他人可以看到的活動資訊。", "다른 사람에게 표시되는 활동 정보를 관리하세요.", "他の人に表示されるアクティビティ情報を管理します。"),
    "Blocked users" to listOf("Blocked users","Watumiaji waliozuiwa","Utilisateurs bloqués","المستخدمون المحظورون","Utilizadores bloqueados","Usuarios bloqueados", "已屏蔽用户", "已封鎖的使用者", "차단한 사용자", "ブロックしたユーザー"),
    "People you block cannot contact you through HangOwler." to listOf("People you block cannot contact you through HangOwler.","Watu uliowazuia hawawezi kuwasiliana nawe kupitia HangOwler.","Les personnes bloquées ne peuvent pas vous contacter sur HangOwler.","لا يمكن للأشخاص الذين تحظرهم التواصل معك عبر HangOwler.","As pessoas bloqueadas não podem contactar-te pelo HangOwler.","Las personas bloqueadas no pueden contactarte por HangOwler.", "你屏蔽的人无法通过 HangOwler 联系你。", "你封鎖的人無法透過 HangOwler 聯絡你。", "차단한 사용자는 HangOwler에서 회원님에게 연락할 수 없습니다.", "ブロックした相手はHangOwlerであなたに連絡できません。"),
    "Account" to listOf("Account","Akaunti","Compte","الحساب","Conta","Cuenta", "账户", "帳戶", "계정", "アカウント"),
    "Sign out" to listOf("Sign out","Ondoka","Se déconnecter","تسجيل الخروج","Terminar sessão","Cerrar sesión", "退出登录", "登出", "로그아웃", "ログアウト"),
    "Sign out other devices" to listOf("Sign out other devices","Ondoa akaunti kwenye vifaa vingine","Déconnecter les autres appareils","تسجيل الخروج من الأجهزة الأخرى","Terminar sessão noutros dispositivos","Cerrar sesión en otros dispositivos","退出其他设备","登出其他裝置","다른 기기에서 로그아웃","他の端末からログアウト"),
    "Sign out other devices?" to listOf("Sign out other devices?","Uondoke kwenye vifaa vingine?","Déconnecter les autres appareils ?","هل تريد تسجيل الخروج من الأجهزة الأخرى؟","Terminar sessão noutros dispositivos?","¿Cerrar sesión en otros dispositivos?","退出其他设备？","要登出其他裝置嗎？","다른 기기에서 로그아웃할까요?","他の端末からログアウトしますか？"),
    "This will sign out every other device. This device will stay signed in." to listOf("This will sign out every other device. This device will stay signed in.","Hii itaondoa akaunti kwenye vifaa vingine vyote. Kifaa hiki kitaendelea kuwa kimeingia.","Cela déconnectera tous les autres appareils. Cet appareil restera connecté.","سيؤدي ذلك إلى تسجيل الخروج من جميع الأجهزة الأخرى. سيظل هذا الجهاز مسجّلًا للدخول.","Isto terminará a sessão em todos os outros dispositivos. Este dispositivo continuará ligado.","Esto cerrará la sesión en todos los demás dispositivos. Este dispositivo seguirá conectado.","这将退出所有其他设备的登录。此设备将保持登录状态。","這會讓所有其他裝置登出。此裝置仍會保持登入。","다른 모든 기기에서 로그아웃됩니다. 이 기기는 로그인 상태로 유지됩니다.","他のすべての端末からログアウトします。この端末はログインしたままになります。"),
    "Other devices couldn't be signed out." to listOf("Other devices couldn't be signed out.","Imeshindikana kuondoa akaunti kwenye vifaa vingine.","Impossible de déconnecter les autres appareils.","تعذّر تسجيل الخروج من الأجهزة الأخرى.","Não foi possível terminar a sessão nos outros dispositivos.","No se pudo cerrar la sesión en los otros dispositivos.","无法退出其他设备的登录。","無法讓其他裝置登出。","다른 기기에서 로그아웃하지 못했습니다.","他の端末からログアウトできませんでした。"),
    "App lock" to listOf("App lock","Kufunga programu","Verrouillage de l’application","قفل التطبيق","Bloqueio da aplicação","Bloqueo de la aplicación","应用锁","應用程式鎖","앱 잠금","アプリロック"),
    "Require fingerprint, face, or device screen lock when reopening HangOwler." to listOf("Require fingerprint, face, or device screen lock when reopening HangOwler.","Tumia alama ya kidole, uso au kufuli ya kifaa unapofungua tena HangOwler.","Exiger une empreinte, un visage ou le verrouillage de l’appareil à la réouverture de HangOwler.","اطلب بصمة الإصبع أو الوجه أو قفل الجهاز عند إعادة فتح HangOwler.","Exigir impressão digital, rosto ou bloqueio do dispositivo ao reabrir o HangOwler.","Solicitar huella, rostro o bloqueo del dispositivo al volver a abrir HangOwler.","重新打开 HangOwler 时需要指纹、人脸或设备锁屏验证。","重新開啟 HangOwler 時需要指紋、臉部或裝置鎖定驗證。","HangOwler를 다시 열 때 지문, 얼굴 또는 기기 화면 잠금을 요구합니다.","HangOwlerを再び開くときに指紋、顔、または端末の画面ロックを要求します。"),
    "Set up a device screen lock or biometric before enabling app lock." to listOf("Set up a device screen lock or biometric before enabling app lock.","Weka kufuli ya kifaa au bayometriki kabla ya kuwasha kufuli ya programu.","Configurez le verrouillage de l’appareil ou la biométrie avant d’activer le verrouillage de l’application.","قم بإعداد قفل شاشة الجهاز أو القياسات الحيوية قبل تفعيل قفل التطبيق.","Configure um bloqueio de ecrã ou biometria antes de ativar o bloqueio da aplicação.","Configura un bloqueo de pantalla o biometría antes de activar el bloqueo de la aplicación.","启用应用锁前，请先设置设备屏幕锁或生物识别。","啟用應用程式鎖定前，請先設定裝置螢幕鎖定或生物辨識。","앱 잠금을 사용 설정하기 전에 기기 화면 잠금 또는 생체 인증을 설정하세요.","アプリロックを有効にする前に、端末の画面ロックまたは生体認証を設定してください。"),
    "HangOwler is locked" to listOf("HangOwler is locked","HangOwler imefungwa","HangOwler est verrouillé","HangOwler مقفل","O HangOwler está bloqueado","HangOwler está bloqueado","HangOwler 已锁定","HangOwler 已鎖定","HangOwler가 잠겼습니다","HangOwlerはロックされています"),
    "Unlock to access your chats and account." to listOf("Unlock to access your chats and account.","Fungua ili kufikia mazungumzo na akaunti yako.","Déverrouillez pour accéder à vos discussions et à votre compte.","افتح القفل للوصول إلى محادثاتك وحسابك.","Desbloqueie para aceder às suas conversas e conta.","Desbloquea para acceder a tus chats y cuenta.","解锁后即可访问聊天和账户。","解鎖後即可存取聊天和帳戶。","채팅과 계정에 접근하려면 잠금을 해제하세요.","ロックを解除してチャットとアカウントにアクセスしてください。"),
    "Unlock HangOwler" to listOf("Unlock HangOwler","Fungua HangOwler","Déverrouiller HangOwler","فتح قفل HangOwler","Desbloquear o HangOwler","Desbloquear HangOwler","解锁 HangOwler","解鎖 HangOwler","HangOwler 잠금 해제","HangOwlerのロックを解除"),
    "Disable app lock" to listOf("Disable app lock","Zima kufuli ya programu","Désactiver le verrouillage de l’application","تعطيل قفل التطبيق","Desativar bloqueio da aplicação","Desactivar bloqueo de la aplicación","关闭应用锁","關閉應用程式鎖","앱 잠금 사용 중지","アプリロックを無効にする"),
    "Set up a device screen lock or biometric to unlock HangOwler." to listOf("Set up a device screen lock or biometric to unlock HangOwler.","Weka kufuli ya skrini ya kifaa au bayometriki ili kufungua HangOwler.","Configurez un verrouillage d’écran ou la biométrie pour déverrouiller HangOwler.","قم بإعداد قفل شاشة الجهاز أو القياسات الحيوية لفتح HangOwler.","Configure um bloqueio de ecrã ou biometria para desbloquear o HangOwler.","Configura un bloqueo de pantalla o biometría para desbloquear HangOwler.","设置设备屏幕锁或生物识别以解锁 HangOwler。","設定裝置螢幕鎖定或生物辨識以解鎖 HangOwler。","HangOwler 잠금을 해제하려면 기기 화면 잠금 또는 생체 인증을 설정하세요.","HangOwlerのロックを解除するには、端末の画面ロックまたは生体認証を設定してください。"),
    "Your conversations, all in one place" to listOf("Your conversations, all in one place","Mazungumzo yako yote sehemu moja","Toutes vos conversations au même endroit","كل محادثاتك في مكان واحد","Todas as tuas conversas num só lugar","Todas tus conversaciones en un solo lugar", "在一个地方查看所有聊天", "在同一處查看所有對話", "모든 대화를 한곳에서 확인하세요", "すべての会話をひとつの場所で"),
    "Your calls and recent activity" to listOf("Your calls and recent activity","Simu zako na shughuli za hivi karibuni","Vos appels et votre activité récente","مكالماتك ونشاطك الأخير","As tuas chamadas e atividade recente","Tus llamadas y actividad reciente", "你的通话和最近活动", "你的通話與近期活動", "통화 및 최근 활동", "通話と最近のアクティビティ"),
    "Find people and start connecting" to listOf("Find people and start connecting","Tafuta watu na uanze kuwasiliana","Trouvez des personnes et commencez à échanger","اعثر على أشخاص وابدأ التواصل","Encontra pessoas e começa a ligar-te","Encuentra personas y empieza a conectar", "寻找好友并开始联系", "尋找好友並開始聯絡", "사람을 찾아 연결을 시작하세요", "人を見つけてつながりましょう"),
    "Make HangOwler feel like yours" to listOf("Make HangOwler feel like yours","Fanya HangOwler iwe yako","Personnalisez HangOwler à votre goût","اجعل HangOwler يعكس ذوقك","Personaliza o HangOwler ao teu gosto","Haz que HangOwler sea más tuyo", "自定义你的 HangOwler", "打造專屬於你的 HangOwler", "HangOwler를 나만의 공간으로 꾸며보세요", "HangOwlerを自分らしくカスタマイズ"),
    "Your identity on HangOwler" to listOf("Your identity on HangOwler","Utambulisho wako kwenye HangOwler","Votre identité sur HangOwler","هويتك على HangOwler","A tua identidade no HangOwler","Tu identidad en HangOwler", "你在 HangOwler 上的身份", "你在 HangOwler 上的身分", "HangOwler에서의 내 프로필", "HangOwlerでのあなたのプロフィール"),
    "Discover and follow HangOwler channels" to listOf("Discover and follow HangOwler channels","Gundua na ufuatilie chaneli za HangOwler","Découvrez et suivez les chaînes HangOwler","اكتشف قنوات HangOwler وتابعها","Descobre e segue canais do HangOwler","Descubre y sigue canales de HangOwler", "发现并关注 HangOwler 频道", "探索並追蹤 HangOwler 頻道", "HangOwler 채널을 찾아 팔로우하세요", "HangOwlerのチャンネルを見つけてフォロー"),
    "Back to chats" to listOf("Back to chats","Rudi kwenye mazungumzo","Retour aux discussions","العودة إلى المحادثات","Voltar às conversas","Volver a los chats", "返回聊天", "返回聊天", "채팅으로 돌아가기", "チャットに戻る"),
    "New chat" to listOf("New chat","Mazungumzo mapya","Nouvelle discussion","محادثة جديدة","Nova conversa","Nuevo chat","新聊天","新增聊天","새 채팅","新しいチャット"),
    "HangOwler profile avatar" to listOf("HangOwler profile avatar","Picha ya wasifu ya HangOwler","Avatar de profil HangOwler","صورة ملف HangOwler","Avatar do perfil HangOwler","Avatar de perfil de HangOwler","HangOwler 个人头像","HangOwler 個人頭像","HangOwler 프로필 아바타","HangOwlerプロフィール画像"),
    "Channels" to listOf("Channels","Chaneli","Chaînes","القنوات","Canais","Canales", "频道", "頻道", "채널", "チャンネル"),
    "Refresh" to listOf("Refresh","Onyesha upya","Actualiser","تحديث","Atualizar","Actualizar", "刷新", "重新整理", "새로고침", "更新"),
    "Syncing…" to listOf("Syncing…","Inasawazisha…","Synchronisation…","جارٍ المزامنة…","A sincronizar…","Sincronizando…", "正在同步…", "正在同步…", "동기화 중…", "同期中…"),
    "@username" to listOf("@username", "@jina", "@nomutilisateur", "@اسم_المستخدم", "@utilizador", "@usuario", "@用户名", "@使用者名稱", "@사용자이름", "@ユーザー名"),
    "Google sign-in was cancelled. Tap Continue with Google to try again." to listOf(
            "Google sign-in was cancelled. Tap Continue with Google to try again.",
            "Kuingia kwa Google kumeghairiwa. Gusa Endelea na Google ujaribu tena.",
            "La connexion Google a été annulée. Appuyez sur Continuer avec Google pour réessayer.",
            "تم إلغاء تسجيل الدخول عبر Google. اضغط على المتابعة باستخدام Google للمحاولة مرة أخرى.",
            "O início de sessão com Google foi cancelado. Toque em Continuar com Google para tentar novamente.",
            "Se canceló el inicio de sesión con Google. Toca Continuar con Google para intentarlo de nuevo.",
            "Google 登录已取消。点按“使用 Google 继续”重试。",
            "Google 登入已取消。點選「使用 Google 繼續」再試一次。",
            "Google 로그인이 취소되었습니다. Google로 계속하기를 눌러 다시 시도하세요.",
            "Google でのログインはキャンセルされました。「Google で続行」をタップしてもう一度お試しください。"
        )
)

private fun appTextCommonPart0(): Map<String, List<String>> = mapOf(
    "PIN" to listOf("PIN", "PIN", "PIN", "PIN", "PIN", "PIN", "PIN", "PIN", "PIN", "PIN"),
    "Password" to listOf("Password", "Nenosiri", "Mot de passe", "كلمة المرور", "Palavra-passe", "Contraseña", "密码", "密碼", "비밀번호", "パスワード"),
    "Current PIN" to listOf("Current PIN", "PIN ya sasa", "Code PIN actuel", "رمز PIN الحالي", "PIN atual", "PIN actual", "当前 PIN", "目前的 PIN", "현재 PIN", "現在のPIN"),
    "Current password" to listOf("Current password", "Nenosiri la sasa", "Mot de passe actuel", "كلمة المرور الحالية", "Palavra-passe atual", "Contraseña actual", "当前密码", "目前的密碼", "현재 비밀번호", "現在のパスワード"),
    "Incorrect PIN. Try again." to listOf("Incorrect PIN. Try again.", "PIN si sahihi. Jaribu tena.", "Code PIN incorrect. Réessayez.", "رمز PIN غير صحيح. حاول مرة أخرى.", "PIN incorreto. Tente novamente.", "PIN incorrecto. Inténtalo de nuevo.", "PIN 不正确，请重试。", "PIN 不正確，請再試一次。", "PIN이 올바르지 않습니다. 다시 시도하세요.", "PINが違います。もう一度お試しください。"),
    "Incorrect password. Try again." to listOf("Incorrect password. Try again.", "Nenosiri si sahihi. Jaribu tena.", "Mot de passe incorrect. Réessayez.", "كلمة المرور غير صحيحة. حاول مرة أخرى.", "Palavra-passe incorreta. Tente novamente.", "Contraseña incorrecta. Inténtalo de nuevo.", "密码不正确，请重试。", "密碼不正確，請再試一次。", "비밀번호가 올바르지 않습니다. 다시 시도하세요.", "パスワードが違います。もう一度お試しください。"),
    "Enter your private PIN to continue" to listOf("Enter your private PIN to continue", "Weka PIN yako binafsi ili kuendelea", "Saisissez votre code PIN privé pour continuer", "أدخل رمز PIN الخاص للمتابعة", "Introduza o seu PIN privado para continuar", "Introduce tu PIN privado para continuar", "输入私人 PIN 以继续", "輸入私人 PIN 以繼續", "계속하려면 개인 PIN을 입력하세요", "続行するにはプライベートPINを入力してください"),
    "Enter your App Lock password to continue" to listOf("Enter your App Lock password to continue", "Weka nenosiri la kufuli ya programu ili kuendelea", "Saisissez le mot de passe du verrouillage pour continuer", "أدخل كلمة مرور قفل التطبيق للمتابعة", "Introduza a palavra-passe do bloqueio para continuar", "Introduce la contraseña del bloqueo para continuar", "输入应用锁密码以继续", "輸入應用程式鎖密碼以繼續", "계속하려면 앱 잠금 비밀번호를 입력하세요", "続行するにはアプリロックのパスワードを入力してください"),
    "App Lock password" to listOf("App Lock password", "Nenosiri la kufuli ya programu", "Mot de passe du verrouillage", "كلمة مرور قفل التطبيق", "Palavra-passe do bloqueio", "Contraseña del bloqueo", "应用锁密码", "應用程式鎖密碼", "앱 잠금 비밀번호", "アプリロックのパスワード"),
    "Choose how you want to unlock HangOwler. This lock works independently of your phone's screen lock." to listOf("Choose how you want to unlock HangOwler. This lock works independently of your phone's screen lock.", "Chagua jinsi ya kufungua HangOwler. Kufuli hii inafanya kazi bila kutegemea kufuli ya simu yako.", "Choisissez comment déverrouiller HangOwler. Ce verrou fonctionne indépendamment de celui du téléphone.", "اختر طريقة فتح HangOwler. يعمل هذا القفل بشكل مستقل عن قفل شاشة هاتفك.", "Escolha como desbloquear o HangOwler. Este bloqueio funciona independentemente do bloqueio do telemóvel.", "Elige cómo desbloquear HangOwler. Este bloqueo funciona independientemente del bloqueo del teléfono.", "选择解锁 HangOwler 的方式。此应用锁独立于手机屏幕锁。", "選擇解鎖 HangOwler 的方式。此應用程式鎖獨立於手機螢幕鎖。", "HangOwler 잠금 해제 방법을 선택하세요. 이 잠금은 휴대전화 화면 잠금과 별도로 작동합니다.", "HangOwlerのロック解除方法を選択してください。端末の画面ロックとは独立して動作します。"),
    "New 6-digit PIN" to listOf("New 6-digit PIN", "PIN mpya ya tarakimu 6", "Nouveau code PIN à 6 chiffres", "رمز PIN جديد من 6 أرقام", "Novo PIN de 6 dígitos", "Nuevo PIN de 6 dígitos", "新的 6 位 PIN", "新的 6 位數 PIN", "새 6자리 PIN", "新しい6桁のPIN"),
    "Confirm PIN" to listOf("Confirm PIN", "Thibitisha PIN", "Confirmer le PIN", "تأكيد رمز PIN", "Confirmar PIN", "Confirmar PIN", "确认 PIN", "確認 PIN", "PIN 확인", "PINを確認"),
    "Create password (8–64 characters)" to listOf("Create password (8–64 characters)", "Tengeneza nenosiri (herufi 8–64)", "Créer un mot de passe (8 à 64 caractères)", "أنشئ كلمة مرور (8–64 حرفًا)", "Criar palavra-passe (8–64 caracteres)", "Crear contraseña (8–64 caracteres)", "创建密码（8–64 个字符）", "建立密碼（8–64 個字元）", "비밀번호 만들기(8~64자)", "パスワードを作成（8～64文字）"),
    "Confirm password" to listOf("Confirm password", "Thibitisha nenosiri", "Confirmer le mot de passe", "تأكيد كلمة المرور", "Confirmar palavra-passe", "Confirmar contraseña", "确认密码", "確認密碼", "비밀번호 확인", "パスワードを確認"),
    "Your credential is protected with a salted PBKDF2 hash on this device, not stored as readable text." to listOf("Your credential is protected with a salted PBKDF2 hash on this device, not stored as readable text.", "Kitambulisho chako kinalindwa kwa PBKDF2 hash yenye salt kwenye kifaa hiki; hakihifadhiwi kama maandishi yanayosomeka.", "Votre identifiant est protégé sur cet appareil par un hachage PBKDF2 salé, et non stocké en texte lisible.", "تتم حماية بياناتك بتجزئة PBKDF2 مع ملح على هذا الجهاز، ولا تُخزَّن كنص قابل للقراءة.", "A sua credencial é protegida neste dispositivo por um hash PBKDF2 com salt, não sendo guardada em texto legível.", "Tu credencial está protegida en este dispositivo con un hash PBKDF2 con salt; no se guarda como texto legible.", "你的凭据在此设备上通过带盐的 PBKDF2 哈希保护，不会以可读文本存储。", "你的憑證在此裝置上以加鹽 PBKDF2 雜湊保護，不會以可讀文字儲存。", "자격 증명은 이 기기에서 솔트를 적용한 PBKDF2 해시로 보호되며 읽을 수 있는 텍스트로 저장되지 않습니다.", "認証情報はこの端末でソルト付きPBKDF2ハッシュとして保護され、読めるテキストでは保存されません。"),
    "Your current App Lock credential is incorrect." to listOf("Your current App Lock credential is incorrect.", "Kitambulisho cha sasa cha kufuli ya programu si sahihi.", "Votre identifiant actuel de verrouillage est incorrect.", "بيانات قفل التطبيق الحالية غير صحيحة.", "A credencial atual do bloqueio está incorreta.", "La credencial actual del bloqueo es incorrecta.", "当前应用锁凭据不正确。", "目前的應用程式鎖憑證不正確。", "현재 앱 잠금 자격 증명이 올바르지 않습니다.", "現在のアプリロック認証情報が正しくありません。"),
    "Enter all 6 digits." to listOf("Enter all 6 digits.", "Weka tarakimu zote 6.", "Saisissez les 6 chiffres.", "أدخل الأرقام الستة كاملةً.", "Introduza os 6 dígitos.", "Introduce los 6 dígitos.", "请输入全部 6 位数字。", "請輸入全部 6 位數字。", "6자리 숫자를 모두 입력하세요.", "6桁すべてを入力してください。"),
    "The PINs do not match." to listOf("The PINs do not match.", "PIN hazifanani.", "Les codes PIN ne correspondent pas.", "رمزا PIN غير متطابقين.", "Os PIN não correspondem.", "Los PIN no coinciden.", "PIN 不匹配。", "PIN 不相符。", "PIN이 일치하지 않습니다.", "PINが一致しません。"),
    "The passwords do not match." to listOf("The passwords do not match.", "Manenosiri hayafanani.", "Les mots de passe ne correspondent pas.", "كلمتا المرور غير متطابقتين.", "As palavras-passe não correspondem.", "Las contraseñas no coinciden.", "密码不匹配。", "密碼不相符。", "비밀번호가 일치하지 않습니다.", "パスワードが一致しません。"),
    "Save lock" to listOf("Save lock", "Hifadhi kufuli", "Enregistrer le verrouillage", "حفظ القفل", "Guardar bloqueio", "Guardar bloqueo", "保存锁定设置", "儲存鎖定設定", "잠금 저장", "ロックを保存"),
    "Enter your current credential to turn off App Lock." to listOf("Enter your current credential to turn off App Lock.", "Weka kitambulisho chako cha sasa ili kuzima kufuli ya programu.", "Saisissez votre identifiant actuel pour désactiver le verrouillage.", "أدخل بياناتك الحالية لإيقاف قفل التطبيق.", "Introduza a credencial atual para desativar o bloqueio.", "Introduce tu credencial actual para desactivar el bloqueo.", "输入当前凭据以关闭应用锁。", "輸入目前的憑證以關閉應用程式鎖。", "앱 잠금을 끄려면 현재 자격 증명을 입력하세요.", "アプリロックをオフにするには現在の認証情報を入力してください。"),
    "Turn off" to listOf("Turn off", "Zima", "Désactiver", "إيقاف", "Desativar", "Desactivar", "关闭", "關閉", "끄기", "オフにする"),
    "On · HangOwler is protected" to listOf("On · HangOwler is protected", "Imewashwa · HangOwler inalindwa", "Activé · HangOwler est protégé", "مفعّل · HangOwler محمي", "Ativado · HangOwler está protegido", "Activado · HangOwler está protegido", "已开启 · HangOwler 受到保护", "已開啟 · HangOwler 受到保護", "켜짐 · HangOwler 보호 중", "オン · HangOwlerは保護されています"),
    "Off · Set up your app security" to listOf("Off · Set up your app security", "Imezimwa · Sanidi usalama wa programu", "Désactivé · Configurez la sécurité", "متوقف · إعداد أمان التطبيق", "Desativado · Configurar segurança", "Desactivado · Configura la seguridad", "已关闭 · 设置应用安全", "已關閉 · 設定應用程式安全", "꺼짐 · 앱 보안 설정", "オフ · アプリのセキュリティを設定"),
    "Your old HangOwler account is recognized. We sent an email verification link. Verify it, then sign in again to finish upgrading your account." to listOf("Your old HangOwler account is recognized. We sent an email verification link. Verify it, then sign in again to finish upgrading your account.", "Akaunti yako ya zamani ya HangOwler imetambuliwa. Tumekutumia kiungo cha kuthibitisha barua pepe. Thibitisha, kisha ingia tena ili kukamilisha uboreshaji wa akaunti.", "Votre ancien compte HangOwler est reconnu. Nous avons envoyé un lien de vérification. Vérifiez votre adresse e-mail, puis reconnectez-vous pour terminer la mise à niveau.", "تم التعرّف على حسابك القديم في HangOwler. أرسلنا رابط تحقق إلى بريدك الإلكتروني. تحقّق منه ثم سجّل الدخول مجددًا لإكمال ترقية الحساب.", "A sua conta antiga do HangOwler foi reconhecida. Enviámos um link de verificação. Verifique o e-mail e volte a iniciar sessão para concluir a atualização.", "Se ha reconocido tu antigua cuenta de HangOwler. Enviamos un enlace de verificación. Verifica tu correo y vuelve a iniciar sesión para completar la actualización.", "已识别您的旧 HangOwler 账户。我们已发送邮箱验证链接。请验证邮箱后重新登录以完成账户升级。", "已辨識您的舊 HangOwler 帳戶。我們已寄送電子郵件驗證連結。請驗證後重新登入以完成帳戶升級。", "기존 HangOwler 계정이 확인되었습니다. 이메일 인증 링크를 보냈습니다. 이메일을 인증한 다음 다시 로그인하여 계정 업그레이드를 완료하세요.", "以前のHangOwlerアカウントを確認しました。メール認証リンクを送信しました。認証後、再度ログインしてアカウントのアップグレードを完了してください。"),
    "Your account was recognized, but we couldn't send the verification email. Please try again." to listOf("Your account was recognized, but we couldn't send the verification email. Please try again.", "Akaunti yako imetambuliwa, lakini hatukuweza kutuma barua pepe ya uthibitisho. Tafadhali jaribu tena.", "Votre compte a été reconnu, mais nous n’avons pas pu envoyer l’e-mail de vérification. Veuillez réessayer.", "تم التعرّف على حسابك، لكن تعذّر إرسال رسالة التحقق. يُرجى المحاولة مرة أخرى.", "A sua conta foi reconhecida, mas não foi possível enviar o e-mail de verificação. Tente novamente.", "Se reconoció tu cuenta, pero no pudimos enviar el correo de verificación. Inténtalo de nuevo.", "已识别您的账户，但无法发送验证邮件。请重试。", "已辨識您的帳戶，但無法寄送驗證郵件。請再試一次。", "계정이 확인되었지만 인증 이메일을 보내지 못했습니다. 다시 시도해 주세요.", "アカウントを確認しましたが、認証メールを送信できませんでした。もう一度お試しください。"),
    "Your old account is recognized. We sent a password reset link so you can set a Firebase password, then verify your email and sign in again." to listOf("Your old account is recognized. We sent a password reset link so you can set a Firebase password, then verify your email and sign in again.", "Akaunti yako ya zamani imetambuliwa. Tumekutumia kiungo cha kuweka upya nenosiri ili uweke nenosiri la Firebase, kisha uthibitishe barua pepe na uingie tena.", "Votre ancien compte est reconnu. Nous avons envoyé un lien de réinitialisation pour définir un mot de passe Firebase, puis vérifier votre adresse e-mail et vous reconnecter.", "تم التعرّف على حسابك القديم. أرسلنا رابط إعادة تعيين كلمة المرور لتعيين كلمة مرور Firebase، ثم تحقّق من بريدك وسجّل الدخول مجددًا.", "A sua conta antiga foi reconhecida. Enviámos um link para redefinir a palavra-passe e definir uma palavra-passe Firebase; depois, verifique o e-mail e volte a iniciar sessão.", "Se reconoció tu antigua cuenta. Enviamos un enlace para restablecer la contraseña y crear una contraseña de Firebase; después verifica tu correo e inicia sesión de nuevo.", "已识别您的旧账户。我们已发送密码重置链接，请设置 Firebase 密码，然后验证邮箱并重新登录。", "已辨識您的舊帳戶。我們已寄送密碼重設連結，請設定 Firebase 密碼，再驗證電子郵件並重新登入。", "기존 계정이 확인되었습니다. Firebase 비밀번호를 설정할 수 있도록 재설정 링크를 보냈습니다. 이메일을 인증한 후 다시 로그인하세요.", "以前のアカウントを確認しました。Firebaseパスワードを設定するための再設定リンクを送信しました。メールを認証して再度ログインしてください。"),
    "Your old account is recognized, but we couldn't send a password reset email." to listOf("Your old account is recognized, but we couldn't send a password reset email.", "Akaunti yako ya zamani imetambuliwa, lakini hatukuweza kutuma barua pepe ya kuweka upya nenosiri.", "Votre ancien compte est reconnu, mais nous n’avons pas pu envoyer l’e-mail de réinitialisation du mot de passe.", "تم التعرّف على حسابك القديم، لكن تعذّر إرسال رسالة إعادة تعيين كلمة المرور.", "A sua conta antiga foi reconhecida, mas não foi possível enviar o e-mail de reposição da palavra-passe.", "Se reconoció tu antigua cuenta, pero no pudimos enviar el correo para restablecer la contraseña.", "已识别您的旧账户，但无法发送密码重置邮件。", "已辨識您的舊帳戶，但無法寄送密碼重設郵件。", "기존 계정이 확인되었지만 비밀번호 재설정 이메일을 보내지 못했습니다.", "以前のアカウントを確認しましたが、パスワード再設定メールを送信できませんでした。"),
    "Refresh conversations" to listOf("Refresh conversations", "Onyesha upya mazungumzo", "Actualiser les conversations", "تحديث المحادثات", "Atualizar conversas", "Actualizar conversaciones", "刷新对话", "重新整理對話", "대화 새로고침", "会話を更新"),
    "Contacts couldn’t load" to listOf("Contacts couldn’t load", "Anwani hazikuweza kupakiwa", "Impossible de charger les contacts", "تعذّر تحميل جهات الاتصال", "Não foi possível carregar os contactos", "No se pudieron cargar los contactos", "无法加载联系人", "無法載入聯絡人", "연락처를 불러올 수 없습니다", "連絡先を読み込めませんでした"),
    "Speaker" to listOf("Speaker", "Spika", "Haut-parleur", "مكبر الصوت", "Altifalante", "Altavoz", "扬声器", "揚聲器", "스피커", "スピーカー"),
    "Earpiece" to listOf("Earpiece", "Kipokea sauti", "Écouteur", "سماعة الأذن", "Auricular", "Auricular", "听筒", "聽筒", "수화기", "受話口"),
    "Speaker routing isn't available on this device." to listOf("Speaker routing isn't available on this device.", "Uelekezaji wa sauti kwenye spika haupatikani kwenye kifaa hiki.", "Le routage vers le haut-parleur n’est pas disponible sur cet appareil.", "توجيه الصوت إلى مكبر الصوت غير متاح على هذا الجهاز.", "O encaminhamento para o altifalante não está disponível neste dispositivo.", "El enrutamiento al altavoz no está disponible en este dispositivo.", "此设备不支持扬声器音频路由。", "此裝置不支援揚聲器音訊路由。", "이 기기에서는 스피커 오디오 라우팅을 사용할 수 없습니다.", "この端末ではスピーカーへの音声切り替えを利用できません。"),
    "H" to listOf("H", "H", "H", "H", "H", "H", "H", "H", "H", "H"),
    "Device sessions couldn't load." to listOf("Device sessions couldn't load.", "Vifaa vilivyoingia havikuweza kupakiwa.", "Impossible de charger les sessions des appareils.", "تعذّر تحميل جلسات الأجهزة.", "Não foi possível carregar as sessões dos dispositivos.", "No se pudieron cargar las sesiones de los dispositivos.", "无法加载设备登录记录。", "無法載入裝置登入記錄。", "기기 로그인 세션을 불러올 수 없습니다.", "デバイスのログインセッションを読み込めませんでした。")
)

private fun appTextCommonPart1(): Map<String, List<String>> = mapOf(
    "In-chat sound" to listOf("In-chat sound", "Sauti ndani ya mazungumzo", "Son dans la conversation", "صوت داخل المحادثة", "Som no chat", "Sonido en el chat", "聊天内声音", "聊天內音效", "채팅 내 소리", "チャット内サウンド"),
    "Play a sound for incoming chat messages" to listOf("Play a sound for incoming chat messages", "Cheza sauti ujumbe mpya unapoingia", "Jouer un son à la réception d’un message", "تشغيل صوت عند وصول رسائل الدردشة", "Reproduzir som ao receber mensagens", "Reproducir un sonido al recibir mensajes", "收到聊天消息时播放声音", "收到聊天訊息時播放音效", "새 채팅 메시지가 오면 소리 재생", "チャットメッセージ受信時に音を鳴らす"),
    "Only plays while a conversation is open." to listOf("Only plays while a conversation is open.", "Hucheza tu mazungumzo yanapokuwa wazi.", "Le son est joué uniquement lorsqu’une conversation est ouverte.", "يُشغّل فقط أثناء فتح محادثة.", "Só toca quando uma conversa está aberta.", "Solo suena mientras una conversación está abierta.", "仅在打开对话时播放。", "僅在開啟對話時播放。", "대화가 열려 있을 때만 재생됩니다.", "会話を開いている間だけ再生します。"),
    "Sound preview" to listOf("Sound preview", "Sikiliza sauti", "Aperçu du son", "معاينة الصوت", "Pré-visualizar som", "Vista previa del sonido", "声音试听", "音效預覽", "소리 미리 듣기", "サウンドを試聴"),
    "Device" to listOf("Device", "Kifaa", "Appareil", "الجهاز", "Dispositivo", "Dispositivo", "设备", "裝置", "기기", "デバイス"),
    "Review devices signed in to your HangOwler account." to listOf("Review devices signed in to your HangOwler account.", "Kagua vifaa vilivyoingia kwenye akaunti yako ya HangOwler.", "Consultez les appareils connectés à votre compte HangOwler.", "راجع الأجهزة التي سجّلت الدخول إلى حساب HangOwler الخاص بك.", "Veja os dispositivos com sessão iniciada na sua conta HangOwler.", "Revisa los dispositivos con sesión iniciada en tu cuenta de HangOwler.", "查看已登录 HangOwler 账户的设备。", "查看已登入 HangOwler 帳戶的裝置。", "HangOwler 계정에 로그인된 기기를 확인하세요.", "HangOwlerアカウントにログインしているデバイスを確認します。"),
    "Loading devices…" to listOf("Loading devices…", "Inapakia vifaa…", "Chargement des appareils…", "جارٍ تحميل الأجهزة…", "A carregar dispositivos…", "Cargando dispositivos…", "正在加载设备…", "正在載入裝置…", "기기 불러오는 중…", "デバイスを読み込み中…"),
    "No active device sessions were found. Sign in again on this device to register it." to listOf("No active device sessions were found. Sign in again on this device to register it.", "Hakuna vipindi vya vifaa vilivyo hai. Ingia tena kwenye kifaa hiki ili kukisajili.", "Aucune session active trouvée. Reconnectez-vous sur cet appareil pour l’enregistrer.", "لم يتم العثور على جلسات أجهزة نشطة. سجّل الدخول مجددًا على هذا الجهاز لتسجيله.", "Não foram encontradas sessões ativas. Inicie sessão novamente neste dispositivo para o registar.", "No se encontraron sesiones activas. Vuelve a iniciar sesión en este dispositivo para registrarlo.", "未找到有效设备登录记录。请在此设备重新登录以登记。", "找不到有效的裝置登入記錄。請在此裝置重新登入以登記。", "활성 기기 세션이 없습니다. 이 기기를 등록하려면 다시 로그인하세요.", "有効なデバイスセッションがありません。このデバイスを登録するには再度ログインしてください。"),
    "This device" to listOf("This device", "Kifaa hiki", "Cet appareil", "هذا الجهاز", "Este dispositivo", "Este dispositivo", "此设备", "此裝置", "이 기기", "このデバイス"),
    "Couldn't sign out this device." to listOf("Couldn't sign out this device.", "Imeshindikana kutoa kifaa hiki kwenye akaunti.", "Impossible de déconnecter cet appareil.", "تعذّر تسجيل الخروج من هذا الجهاز.", "Não foi possível terminar sessão neste dispositivo.", "No se pudo cerrar la sesión de este dispositivo.", "无法退出此设备。", "無法登出此裝置。", "이 기기에서 로그아웃할 수 없습니다.", "このデバイスからログアウトできませんでした。"),
    "Incoming call" to listOf("Incoming call", "Simu inayoingia", "Appel entrant", "مكالمة واردة", "Chamada recebida", "Llamada entrante", "来电", "來電", "수신 전화", "着信"),
    "Call in progress" to listOf("Call in progress", "Simu inaendelea", "Appel en cours", "المكالمة جارية", "Chamada em curso", "Llamada en curso", "通话进行中", "通話進行中", "통화 중", "通話中"),
    "Remove my reaction" to listOf("Remove my reaction", "Ondoa mwitikio wangu", "Supprimer ma réaction", "إزالة تفاعلي", "Remover a minha reação", "Quitar mi reacción", "删除我的回应", "移除我的表情回應", "내 반응 삭제", "自分のリアクションを削除"),
    "Current setting:" to listOf("Current setting:", "Mpangilio wa sasa:", "Paramètre actuel :", "الإعداد الحالي:", "Definição atual:", "Configuración actual:", "当前设置：", "目前設定：", "현재 설정:", "現在の設定："),
    "Tap to open call controls" to listOf("Tap to open call controls", "Gusa kufungua vidhibiti vya simu", "Touchez pour ouvrir les commandes d’appel", "اضغط لفتح عناصر التحكم بالمكالمة", "Toque para abrir os controlos da chamada", "Toca para abrir los controles de llamada", "点按以打开通话控制", "點選以開啟通話控制", "눌러 통화 제어 열기", "タップして通話コントロールを開く"),
    "Something went wrong. Please try again." to listOf("Something went wrong. Please try again.", "Hitilafu imetokea. Tafadhali jaribu tena.", "Une erreur s’est produite. Veuillez réessayer.", "حدث خطأ ما. يُرجى المحاولة مرة أخرى.", "Ocorreu um erro. Tente novamente.", "Algo salió mal. Inténtalo de nuevo.", "发生错误，请重试。", "發生錯誤，請再試一次。", "문제가 발생했습니다. 다시 시도해 주세요.", "問題が発生しました。もう一度お試しください。"),
    "We couldn't check your email verification status. Please try again." to listOf("We couldn't check your email verification status. Please try again.", "Hatukuweza kuangalia hali ya uthibitishaji wa barua pepe yako. Tafadhali jaribu tena.", "Nous n’avons pas pu vérifier l’état de validation de votre adresse e-mail. Veuillez réessayer.", "تعذّر علينا التحقق من حالة تأكيد بريدك الإلكتروني. يُرجى المحاولة مرة أخرى.", "Não foi possível verificar o estado de confirmação do teu e-mail. Tenta novamente.", "No pudimos comprobar el estado de verificación de tu correo. Inténtalo de nuevo.", "无法检查你的电子邮件验证状态。请重试。", "無法確認你的電子郵件驗證狀態。請再試一次。", "이메일 인증 상태를 확인할 수 없습니다. 다시 시도해 주세요.", "メールアドレスの確認状態を確認できませんでした。もう一度お試しください。"),
    "HangOwler" to listOf("HangOwler", "HangOwler", "HangOwler", "HangOwler", "HangOwler", "HangOwler", "HangOwler", "HangOwler", "HangOwler", "HangOwler"),
    "OPEN" to listOf("OPEN", "FUNGUA", "OUVRIR", "فتح", "ABRIR", "ABRIR", "打开", "開啟", "열기", "開く"),
    "This will end HangOwler sessions on every other device. This device will stay signed in." to listOf("This will end HangOwler sessions on every other device. This device will stay signed in.", "Hii itamaliza vipindi vya HangOwler kwenye vifaa vingine vyote. Kifaa hiki kitaendelea kuingia.", "Cela mettra fin aux sessions HangOwler sur tous les autres appareils. Cet appareil restera connecté.", "سينهي هذا جلسات HangOwler على جميع الأجهزة الأخرى. سيظل هذا الجهاز مسجّل الدخول.", "Isto terminará as sessões do HangOwler em todos os outros dispositivos. Este dispositivo continuará com sessão iniciada.", "Esto cerrará las sesiones de HangOwler en los demás dispositivos. Este dispositivo seguirá conectado.", "这将结束其他所有设备上的 HangOwler 会话。此设备将保持登录状态。", "這會結束其他所有裝置上的 HangOwler 工作階段。此裝置會保持登入。", "다른 모든 기기의 HangOwler 세션이 종료됩니다. 이 기기는 로그인 상태로 유지됩니다.", "他のすべてのデバイスの HangOwler セッションを終了します。このデバイスはログインしたままになります。"),
    "Couldn't sign out other devices." to listOf("Couldn't sign out other devices.", "Imeshindikana kutoa vifaa vingine kwenye akaunti.", "Impossible de déconnecter les autres appareils.", "تعذّر تسجيل الخروج من الأجهزة الأخرى.", "Não foi possível terminar sessão nos outros dispositivos.", "No se pudo cerrar la sesión en los demás dispositivos.", "无法退出其他设备。", "無法登出其他裝置。", "다른 기기에서 로그아웃할 수 없습니다.", "他のデバイスからログアウトできませんでした。"),
    "Protect HangOwler with its own PIN or password, independently of your phone lock." to listOf("Protect HangOwler with its own PIN or password, independently of your phone lock.", "Linda HangOwler kwa PIN au nenosiri lake, bila kutegemea kufuli ya simu yako.", "Protégez HangOwler avec son propre code PIN ou mot de passe, indépendamment du verrouillage de votre téléphone.", "احمِ HangOwler برمز PIN أو كلمة مرور خاصة به، بشكل مستقل عن قفل هاتفك.", "Proteja o HangOwler com o seu próprio PIN ou palavra-passe, independentemente do bloqueio do telemóvel.", "Protege HangOwler con su propio PIN o contraseña, independientemente del bloqueo de tu teléfono.", "使用独立于手机锁屏的专属 PIN 码或密码保护 HangOwler。", "使用獨立於手機鎖定的專屬 PIN 碼或密碼保護 HangOwler。", "휴대전화 잠금과 별개인 HangOwler 전용 PIN 또는 비밀번호로 보호하세요.", "スマートフォンのロックとは別に、HangOwler 専用の PIN またはパスワードで保護します。"),
    "App lock settings" to listOf("App lock settings", "Mipangilio ya kufuli ya programu", "Paramètres du verrouillage de l’application", "إعدادات قفل التطبيق", "Definições do bloqueio da aplicação", "Ajustes del bloqueo de la aplicación", "应用锁设置", "應用程式鎖定設定", "앱 잠금 설정", "アプリロック設定"),
    "Lock immediately when screen turns off" to listOf("Lock immediately when screen turns off", "Funga mara moja skrini inapozimwa", "Verrouiller immédiatement lorsque l’écran s’éteint", "القفل فور إيقاف تشغيل الشاشة", "Bloquear imediatamente quando o ecrã se desligar", "Bloquear inmediatamente al apagarse la pantalla", "屏幕关闭时立即锁定", "螢幕關閉時立即鎖定", "화면이 꺼지면 즉시 잠그기", "画面が消灯したらすぐにロック"),
    "Require your HangOwler PIN or password as soon as your phone screen goes off or the phone locks." to listOf("Require your HangOwler PIN or password as soon as your phone screen goes off or the phone locks.", "Hitaji PIN au nenosiri la HangOwler mara tu skrini ya simu inapozimwa au simu inapofungwa.", "Exigez votre code PIN ou mot de passe HangOwler dès que l’écran du téléphone s’éteint ou que le téléphone se verrouille.", "اطلب رمز PIN أو كلمة مرور HangOwler فور إطفاء شاشة الهاتف أو قفله.", "Exija o PIN ou a palavra-passe do HangOwler assim que o ecrã do telemóvel se desligar ou o telemóvel bloquear.", "Solicita tu PIN o contraseña de HangOwler en cuanto se apague la pantalla o se bloquee el teléfono.", "手机屏幕熄灭或手机锁定后，立即要求输入 HangOwler PIN 码或密码。", "手機螢幕關閉或手機鎖定時，立即要求輸入 HangOwler PIN 碼或密碼。", "휴대전화 화면이 꺼지거나 잠기면 즉시 HangOwler PIN 또는 비밀번호를 입력해야 합니다.", "スマートフォンの画面が消えるかロックされたら、すぐに HangOwler の PIN またはパスワードを要求します。"),
    "Set up App Lock to enable immediate locking." to listOf("Set up App Lock to enable immediate locking.", "Sanidi kufuli ya programu ili kuwezesha kufunga mara moja.", "Configurez le verrouillage de l’application pour activer le verrouillage immédiat.", "أعدّ قفل التطبيق لتفعيل القفل الفوري.", "Configure o bloqueio da aplicação para ativar o bloqueio imediato.", "Configura el bloqueo de la aplicación para activar el bloqueo inmediato.", "设置应用锁以启用立即锁定。", "設定應用程式鎖定以啟用立即鎖定。", "즉시 잠금을 사용하려면 앱 잠금을 설정하세요.", "即時ロックを有効にするには、アプリロックを設定してください。"),
    "Archived chats" to listOf("Archived chats", "Mazungumzo yaliyohifadhiwa", "Discussions archivées", "المحادثات المؤرشفة", "Conversas arquivadas", "Chats archivados", "已归档聊天", "已封存聊天", "보관된 채팅", "アーカイブ済みチャット"),
    "Couldn't load chat settings" to listOf("Couldn't load chat settings", "Imeshindikana kupakia mipangilio ya mazungumzo", "Impossible de charger les paramètres des discussions", "تعذّر تحميل إعدادات المحادثات", "Não foi possível carregar as definições das conversas", "No se pudieron cargar los ajustes del chat", "无法加载聊天设置", "無法載入聊天設定", "채팅 설정을 불러올 수 없습니다", "チャット設定を読み込めませんでした"),
    "Archived" to listOf("Archived", "Yaliyohifadhiwa", "Archivées", "المؤرشفة", "Arquivadas", "Archivados", "已归档", "已封存", "보관됨", "アーカイブ"),
    "Favorites" to listOf("Favorites", "Vipendwa", "Favoris", "المفضلة", "Favoritos", "Favoritos", "收藏", "收藏", "즐겨찾기", "お気に入り"),
    "Folder" to listOf("Folder", "Folda", "Dossier", "مجلد", "Pasta", "Carpeta", "文件夹", "資料夾", "폴더", "フォルダー"),
    "Chat folder" to listOf("Chat folder", "Folda la mazungumzo", "Dossier de discussion", "مجلد المحادثة", "Pasta de conversa", "Carpeta de chat", "聊天文件夹", "聊天資料夾", "채팅 폴더", "チャットフォルダー"),
    "Folder name" to listOf("Folder name", "Jina la folda", "Nom du dossier", "اسم المجلد", "Nome da pasta", "Nombre de carpeta", "文件夹名称", "資料夾名稱", "폴더 이름", "フォルダー名"),
    "All folders" to listOf("All folders", "Folda zote", "Tous les dossiers", "كل المجلدات", "Todas as pastas", "Todas las carpetas", "所有文件夹", "所有資料夾", "모든 폴더", "すべてのフォルダー"),
    "Remove folder" to listOf("Remove folder", "Ondoa folda", "Supprimer le dossier", "إزالة المجلد", "Remover pasta", "Quitar carpeta", "移除文件夹", "移除資料夾", "폴더 삭제", "フォルダーを削除"),
    "Save" to listOf("Save", "Hifadhi", "Enregistrer", "حفظ", "Guardar", "Guardar", "保存", "儲存", "저장", "保存"),
    "e.g. Work, Family" to listOf("e.g. Work, Family", "mf. Kazi, Familia", "ex. Travail, Famille", "مثلاً العمل، العائلة", "ex. Trabalho, Família", "ej. Trabajo, Familia", "例如：工作、家庭", "例如：工作、家庭", "예: 직장, 가족", "例：仕事、家族"),
    "ARCHIVED" to listOf("ARCHIVED", "YALIYOHIFADHIWA", "ARCHIVÉES", "المؤرشفة", "ARQUIVADAS", "ARCHIVADOS", "已归档", "已封存", "보관됨", "アーカイブ"),
    "Back to chats" to listOf("Back to chats", "Rudi kwenye mazungumzo", "Retour aux discussions", "العودة إلى المحادثات", "Voltar às conversas", "Volver a chats", "返回聊天", "返回聊天", "채팅으로 돌아가기", "チャットに戻る"),
    "Archive" to listOf("Archive", "Hifadhi", "Archiver", "أرشفة", "Arquivar", "Archivar", "归档", "封存", "보관", "アーカイブする"),
    "Unarchive" to listOf("Unarchive", "Ondoa kwenye yaliyohifadhiwa", "Désarchiver", "إلغاء الأرشفة", "Desarquivar", "Desarchivar", "取消归档", "取消封存", "보관 해제", "アーカイブ解除"),
    "No archived chats" to listOf("No archived chats", "Hakuna mazungumzo yaliyohifadhiwa", "Aucune discussion archivée", "لا توجد محادثات مؤرشفة", "Não há conversas arquivadas", "No hay chats archivados", "没有已归档聊天", "沒有已封存聊天", "보관된 채팅이 없습니다", "アーカイブされたチャットはありません"),
    "Archived conversations will appear here." to listOf("Archived conversations will appear here.", "Mazungumzo yaliyohifadhiwa yataonekana hapa.", "Les discussions archivées apparaîtront ici.", "ستظهر المحادثات المؤرشفة هنا.", "As conversas arquivadas aparecerão aqui.", "Los chats archivados aparecerán aquí.", "已归档的聊天会显示在这里。", "已封存的聊天會顯示在這裡。", "보관된 대화가 여기에 표시됩니다.", "アーカイブした会話がここに表示されます。"),
    "RECENT" to listOf("RECENT", "HIVI KARIBUNI", "RÉCENT", "الأخيرة", "RECENTES", "RECIENTES", "最近", "最近", "최근", "最近")
)

private fun appTextCommonPart2(): Map<String, List<String>> = mapOf(
    "GROUP" to listOf("GROUP", "KUNDI", "GROUPE", "مجموعة", "GRUPO", "GRUPO", "群组", "群組", "그룹", "グループ"),
    "participants" to listOf("participants", "washiriki", "participants", "مشاركون", "participantes", "participantes", "位参与者", "位參與者", "명 참여자", "人の参加者"),
    "Stay close. Hang together." to listOf("Stay close. Hang together.", "Kaa karibu. Shikamaneni.", "Restez proches. Restez unis.", "ابقوا قريبين. ابقوا معًا.", "Fiquem perto. Fiquem juntos.", "Manténganse cerca. Manténganse unidos.", "保持亲近，彼此相伴。", "保持親近，彼此相伴。", "가까이 함께하세요.", "近くでつながろう。"),
    "Discover channels" to listOf("Discover channels", "Gundua chaneli", "Découvrir les chaînes", "اكتشف القنوات", "Descobrir canais", "Descubrir canales", "发现频道", "探索頻道", "채널 둘러보기", "チャンネルを探す"),
    "Follow public channels or create your own." to listOf("Follow public channels or create your own.", "Fuata chaneli za umma au unda yako.", "Suivez des chaînes publiques ou créez la vôtre.", "تابع القنوات العامة أو أنشئ قناتك.", "Segue canais públicos ou cria o teu.", "Sigue canales públicos o crea el tuyo.", "关注公开频道，或创建自己的频道。", "追蹤公開頻道，或建立自己的頻道。", "공개 채널을 팔로우하거나 직접 만드세요.", "公開チャンネルをフォローするか、自分のチャンネルを作成しましょう。"),
    "Create" to listOf("Create", "Unda", "Créer", "إنشاء", "Criar", "Crear", "创建", "建立", "만들기", "作成"),
    "Back to channels" to listOf("Back to channels", "Rudi kwenye chaneli", "Retour aux chaînes", "العودة إلى القنوات", "Voltar aos canais", "Volver a los canales", "返回频道", "返回頻道", "채널로 돌아가기", "チャンネルに戻る"),
    "Leave" to listOf("Leave", "Ondoka", "Quitter", "مغادرة", "Sair", "Salir", "退出", "離開", "나가기", "退出"),
    "Invite by username" to listOf("Invite by username", "Alika kwa jina la mtumiaji", "Inviter par nom d’utilisateur", "دعوة باسم المستخدم", "Convidar por nome de utilizador", "Invitar por nombre de usuario", "通过用户名邀请", "透過使用者名稱邀請", "사용자 이름으로 초대", "ユーザー名で招待"),
    "Invite" to listOf("Invite", "Alika", "Inviter", "دعوة", "Convidar", "Invitar", "邀请", "邀請", "초대", "招待"),
    "Write a channel post" to listOf("Write a channel post", "Andika chapisho la chaneli", "Rédiger une publication", "اكتب منشورًا للقناة", "Escrever uma publicação no canal", "Escribir una publicación del canal", "撰写频道帖子", "撰寫頻道貼文", "채널 게시물 작성", "チャンネル投稿を書く"),
    "Recent posts" to listOf("Recent posts", "Machapisho ya hivi karibuni", "Publications récentes", "المنشورات الأخيرة", "Publicações recentes", "Publicaciones recientes", "最近的帖子", "近期貼文", "최근 게시물", "最近の投稿"),
    "Create a channel" to listOf("Create a channel", "Unda chaneli", "Créer une chaîne", "إنشاء قناة", "Criar um canal", "Crear un canal", "创建频道", "建立頻道", "채널 만들기", "チャンネルを作成"),
    "Channel name" to listOf("Channel name", "Jina la chaneli", "Nom de la chaîne", "اسم القناة", "Nome do canal", "Nombre del canal", "频道名称", "頻道名稱", "채널 이름", "チャンネル名"),
    "Channel username" to listOf("Channel username", "Jina la mtumiaji la chaneli", "Nom d’utilisateur de la chaîne", "اسم مستخدم القناة", "Nome de utilizador do canal", "Nombre de usuario del canal", "频道用户名", "頻道使用者名稱", "채널 사용자 이름", "チャンネルのユーザー名"),
    "Description" to listOf("Description", "Maelezo", "Description", "الوصف", "Descrição", "Descripción", "简介", "簡介", "설명", "説明"),
    "Public channel" to listOf("Public channel", "Chaneli ya umma", "Chaîne publique", "قناة عامة", "Canal público", "Canal público", "公开频道", "公開頻道", "공개 채널", "公開チャンネル"),
    "Cancel" to listOf("Cancel", "Ghairi", "Annuler", "إلغاء", "Cancelar", "Cancelar", "取消", "取消", "취소", "キャンセル"),
    "Your call space" to listOf("Your call space", "Eneo lako la simu", "Votre espace d’appels", "مساحة مكالماتك", "O teu espaço de chamadas", "Tu espacio de llamadas", "你的通话空间", "你的通話空間", "통화 공간", "通話スペース"),
    "Video" to listOf("Video", "Video", "Vidéo", "فيديو", "Vídeo", "Vídeo", "视频", "視訊", "영상", "ビデオ"),
    "Answer" to listOf("Answer", "Jibu", "Répondre", "رد", "Atender", "Contestar", "接听", "接聽", "받기", "応答"),
    "Decline" to listOf("Decline", "Kataa", "Refuser", "رفض", "Recusar", "Rechazar", "拒接", "拒接", "거절", "拒否"),
    "Flip" to listOf("Flip", "Geuza", "Retourner", "تبديل", "Inverter", "Girar", "切换", "切換", "전환", "切り替え"),
    "End call" to listOf("End call", "Kata simu", "Terminer l’appel", "إنهاء المكالمة", "Terminar chamada", "Finalizar llamada", "结束通话", "結束通話", "통화 종료", "通話を終了"),
    "Dismiss" to listOf("Dismiss", "Ondoa", "Fermer", "إغلاق", "Dispensar", "Descartar", "关闭", "關閉", "닫기", "閉じる"),
    "No active calls" to listOf("No active calls", "Hakuna simu zinazoendelea", "Aucun appel actif", "لا توجد مكالمات نشطة", "Sem chamadas ativas", "No hay llamadas activas", "没有正在进行的通话", "沒有進行中的通話", "진행 중인 통화 없음", "通話中ではありません"),
    "Call history" to listOf("Call history", "Historia ya simu", "Historique des appels", "سجل المكالمات", "Histórico de chamadas", "Historial de llamadas", "通话记录", "通話紀錄", "통화 기록", "通話履歴"),
    "Email address" to listOf("Email address", "Anwani ya barua pepe", "Adresse e-mail", "عنوان البريد الإلكتروني", "Endereço de e-mail", "Correo electrónico", "电子邮件地址", "電子郵件地址", "이메일 주소", "メールアドレス"),
    "Email or username" to listOf("Email or username", "Barua pepe au jina la mtumiaji", "E-mail ou nom d’utilisateur", "البريد الإلكتروني أو اسم المستخدم", "E-mail ou nome de utilizador", "Correo o nombre de usuario", "邮箱或用户名", "電子郵件或使用者名稱", "이메일 또는 사용자 이름", "メールアドレスまたはユーザー名"),
    "Enter your email address or old username." to listOf("Enter your email address or old username.", "Weka barua pepe au jina lako la zamani.", "Saisissez votre e-mail ou votre ancien nom d’utilisateur.", "أدخل بريدك الإلكتروني أو اسم المستخدم القديم.", "Introduza o e-mail ou o nome de utilizador antigo.", "Introduce tu correo o nombre de usuario anterior.", "请输入电子邮件或旧用户名。", "請輸入電子郵件或舊使用者名稱。", "이메일 또는 이전 사용자 이름을 입력하세요.", "メールアドレスまたは以前のユーザー名を入力してください。"),
    "Password" to listOf("Password", "Nenosiri", "Mot de passe", "كلمة المرور", "Palavra-passe", "Contraseña", "密码", "密碼", "비밀번호", "パスワード"),
    "Forgot password?" to listOf("Forgot password?", "Umesahau nenosiri?", "Mot de passe oublié ?", "هل نسيت كلمة المرور؟", "Esqueceste a palavra-passe?", "¿Olvidaste tu contraseña?", "忘记密码？", "忘記密碼？", "비밀번호를 잊으셨나요?", "パスワードをお忘れですか？"),
    "Continue with Google" to listOf("Continue with Google", "Endelea na Google", "Continuer avec Google", "المتابعة باستخدام Google", "Continuar com o Google", "Continuar con Google", "使用 Google 继续", "使用 Google 繼續", "Google로 계속하기", "Google で続行"),
    "Or use email" to listOf("Or use email", "Au tumia barua pepe", "Ou utiliser l’e-mail", "أو استخدم البريد الإلكتروني", "Ou usar e-mail", "O usa tu correo", "或使用邮箱", "或使用電子郵件", "또는 이메일 사용", "またはメールを使用"),
    "Google sign-in isn’t available on this device. Update Google Play services or add a Google account, then try again." to listOf("Google sign-in isn’t available on this device. Update Google Play services or add a Google account, then try again.", "Kuingia kwa Google hakupatikani kwenye kifaa hiki. Sasisha Huduma za Google Play au ongeza akaunti ya Google, kisha jaribu tena.", "La connexion Google n’est pas disponible sur cet appareil. Mettez à jour les services Google Play ou ajoutez un compte Google, puis réessayez.", "تسجيل الدخول عبر Google غير متاح على هذا الجهاز. حدّث خدمات Google Play أو أضف حساب Google ثم حاول مرة أخرى.", "O início de sessão com o Google não está disponível neste dispositivo. Atualize os serviços do Google Play ou adicione uma conta Google e tente novamente.", "El inicio de sesión con Google no está disponible en este dispositivo. Actualiza los servicios de Google Play o añade una cuenta de Google e inténtalo de nuevo.", "此设备无法使用 Google 登录。请更新 Google Play 服务或添加 Google 账号后重试。", "此裝置無法使用 Google 登入。請更新 Google Play 服務或新增 Google 帳戶後再試。", "이 기기에서는 Google 로그인을 사용할 수 없습니다. Google Play 서비스를 업데이트하거나 Google 계정을 추가한 뒤 다시 시도하세요.", "このデバイスでは Google ログインを利用できません。Google Play 開発者サービスを更新するか Google アカウントを追加して、もう一度お試しください。")
)

private fun appTextCommonPart3(): Map<String, List<String>> = mapOf(
    "Google sign-in could not be completed. Try again." to listOf("Google sign-in could not be completed. Try again.", "Kuingia kwa Google hakukukamilika. Jaribu tena.", "Impossible de terminer la connexion Google. Réessayez.", "تعذّر إكمال تسجيل الدخول عبر Google. حاول مرة أخرى.", "Não foi possível concluir o início de sessão com o Google. Tente novamente.", "No se pudo completar el inicio de sesión con Google. Inténtalo de nuevo.", "无法完成 Google 登录。请重试。", "無法完成 Google 登入。請再試一次。", "Google 로그인을 완료하지 못했습니다. 다시 시도하세요.", "Google ログインを完了できませんでした。もう一度お試しください。"),
    "Try again" to listOf("Try again", "Jaribu tena", "Réessayer", "حاول مرة أخرى", "Tentar novamente", "Intentar de nuevo", "重试", "再試一次", "다시 시도", "もう一度試す"),
    "Show last seen" to listOf("Show last seen", "Onyesha mara ya mwisho kuonekana", "Afficher la dernière connexion", "إظهار آخر ظهور", "Mostrar última vez online", "Mostrar última conexión", "显示最后上线时间", "顯示最後上線時間", "최근 접속 표시", "最終ログインを表示"),
    "Saving…" to listOf("Saving…", "Inahifadhi…", "Enregistrement…", "جارٍ الحفظ…", "A guardar…", "Guardando…", "正在保存…", "正在儲存…", "저장 중…", "保存中…"),
    "Loading blocked users…" to listOf("Loading blocked users…", "Inapakia watumiaji waliozuiwa…", "Chargement des utilisateurs bloqués…", "جارٍ تحميل المستخدمين المحظورين…", "A carregar utilizadores bloqueados…", "Cargando usuarios bloqueados…", "正在加载已屏蔽用户…", "正在載入已封鎖的使用者…", "차단된 사용자 불러오는 중…", "ブロックしたユーザーを読み込み中…"),
    "You haven't blocked anyone." to listOf("You haven't blocked anyone.", "Hujamzuia mtu yeyote.", "Vous n’avez bloqué personne.", "لم تحظر أي شخص.", "Não bloqueaste ninguém.", "No has bloqueado a nadie.", "你还没有屏蔽任何人。", "你尚未封鎖任何人。", "차단한 사용자가 없습니다.", "ブロックしたユーザーはいません。"),
    "Unblock" to listOf("Unblock", "Ondoa zuio", "Débloquer", "إلغاء الحظر", "Desbloquear", "Desbloquear", "取消屏蔽", "解除封鎖", "차단 해제", "ブロック解除"),
    "Updating…" to listOf("Updating…", "Inasasisha…", "Mise à jour…", "جارٍ التحديث…", "A atualizar…", "Actualizando…", "正在更新…", "正在更新…", "업데이트 중…", "更新中…"),
    "Display name" to listOf("Display name", "Jina la kuonyesha", "Nom affiché", "اسم العرض", "Nome de apresentação", "Nombre visible", "显示名称", "顯示名稱", "표시 이름", "表示名"),
    "About you" to listOf("About you", "Kuhusu wewe", "À propos de vous", "نبذة عنك", "Sobre ti", "Sobre ti", "关于你", "關於你", "내 소개", "あなたについて"),
    "Presence" to listOf("Presence", "Hali ya mtandaoni", "Présence", "الحالة", "Presença", "Presencia", "在线状态", "在線狀態", "접속 상태", "オンライン状態"),
    "Back" to listOf("Back", "Rudi", "Retour", "رجوع", "Voltar", "Volver", "返回", "返回", "뒤로", "戻る"),
    "Refresh messages" to listOf("Refresh messages", "Onyesha upya ujumbe", "Actualiser les messages", "تحديث الرسائل", "Atualizar mensagens", "Actualizar mensajes", "刷新消息", "重新整理訊息", "메시지 새로고침", "メッセージを更新"),
    "Mark as read" to listOf("Mark as read", "Weka kuwa imesomwa", "Marquer comme lu", "تحديد كمقروء", "Marcar como lida", "Marcar como leído", "标记为已读", "標記為已讀", "읽음으로 표시", "既読にする"),
    "Clear read status" to listOf("Clear read status", "Ondoa hali ya kusomwa", "Effacer le statut de lecture", "مسح حالة القراءة", "Limpar estado de leitura", "Borrar estado de lectura", "清除已读状态", "清除已讀狀態", "읽음 상태 지우기", "既読状態を解除"),
    "Retry" to listOf("Retry", "Jaribu tena", "Réessayer", "إعادة المحاولة", "Tentar novamente", "Reintentar", "重试", "重試", "다시 시도", "再試行"),
    "Copy text" to listOf("Copy text", "Nakili maandishi", "Copier le texte", "نسخ النص", "Copiar texto", "Copiar texto", "复制文本", "複製文字", "텍스트 복사", "テキストをコピー"),
    "Share message" to listOf("Share message", "Shiriki ujumbe", "Partager le message", "مشاركة الرسالة", "Partilhar mensagem", "Compartir mensaje", "分享消息", "分享訊息", "메시지 공유", "メッセージを共有"),
    "Mute for 8 hours" to listOf("Mute for 8 hours", "Zima arifa kwa saa 8", "Mettre en sourdine pendant 8 heures", "كتم الإشعارات لمدة 8 ساعات", "Silenciar por 8 horas", "Silenciar durante 8 horas", "静音 8 小时", "靜音 8 小時", "8시간 동안 알림 끄기", "8時間ミュート"),
    "Schedule" to listOf("Schedule", "Panga muda", "Programmer", "جدولة", "Agendar", "Programar", "定时发送", "預約傳送", "예약", "送信予約"),
    "Scheduled messages" to listOf("Scheduled messages", "Ujumbe uliopangwa", "Messages programmés", "الرسائل المجدولة", "Mensagens agendadas", "Mensajes programados", "定时消息", "預約訊息", "예약 메시지", "予約メッセージ"),
    "Schedule message" to listOf("Schedule message", "Panga ujumbe", "Programmer le message", "جدولة الرسالة", "Agendar mensagem", "Programar mensaje", "定时发送消息", "預約傳送訊息", "메시지 예약", "メッセージを予約"),
    "Date and time" to listOf("Date and time", "Tarehe na muda", "Date et heure", "التاريخ والوقت", "Data e hora", "Fecha y hora", "日期和时间", "日期和時間", "날짜 및 시간", "日時"),
    "No scheduled messages" to listOf("No scheduled messages", "Hakuna ujumbe uliopangwa", "Aucun message programmé", "لا توجد رسائل مجدولة", "Não há mensagens agendadas", "No hay mensajes programados", "没有定时消息", "沒有預約訊息", "예약된 메시지가 없습니다", "予約されたメッセージはありません"),
    "Cancel scheduled message" to listOf("Cancel scheduled message", "Ghairi ujumbe uliopangwa", "Annuler le message programmé", "إلغاء الرسالة المجدولة", "Cancelar mensagem agendada", "Cancelar mensaje programado", "取消定时消息", "取消預約訊息", "예약 메시지 취소", "予約メッセージをキャンセル"),
    "Message scheduled." to listOf("Message scheduled.", "Ujumbe umepangwa.", "Message programmé.", "تمت جدولة الرسالة.", "Mensagem agendada.", "Mensaje programado.", "消息已安排。", "訊息已預約。", "메시지가 예약되었습니다.", "メッセージを予約しました。"),
    "Choose a local date and time. Scheduled messages are sent when HangOwler's server reaches that time." to listOf("Choose a local date and time. Scheduled messages are sent when HangOwler's server reaches that time.", "Chagua tarehe na muda wa eneo lako. Ujumbe utatumwa seva ya HangOwler itakapofikia muda huo.", "Choisissez une date et une heure locales. Le message sera envoyé lorsque le serveur HangOwler atteindra cette heure.", "اختر التاريخ والوقت المحليين. ستُرسل الرسالة عندما يصل خادم HangOwler إلى ذلك الوقت.", "Escolha uma data e hora locais. A mensagem será enviada quando o servidor HangOwler atingir esse horário.", "Elige una fecha y hora local. El servidor de HangOwler enviará el mensaje cuando llegue ese momento.", "选择本地日期和时间。HangOwler 服务器到达该时间时将发送消息。", "選擇當地日期和時間。HangOwler 伺服器到達該時間時將傳送訊息。", "현지 날짜와 시간을 선택하세요. HangOwler 서버가 해당 시간에 도달하면 메시지가 전송됩니다.", "現地の日付と時刻を選択してください。HangOwler サーバーがその時刻になるとメッセージが送信されます。"),
    "Enter date and time as YYYY-MM-DD HH:MM." to listOf("Enter date and time as YYYY-MM-DD HH:MM.", "Weka tarehe na muda kama YYYY-MM-DD HH:MM.", "Saisissez la date et l'heure au format YYYY-MM-DD HH:MM.", "أدخل التاريخ والوقت بالتنسيق YYYY-MM-DD HH:MM.", "Insira a data e hora como YYYY-MM-DD HH:MM.", "Introduce la fecha y hora como YYYY-MM-DD HH:MM.", "请按 YYYY-MM-DD HH:MM 输入日期和时间。", "請以 YYYY-MM-DD HH:MM 輸入日期和時間。", "날짜와 시간을 YYYY-MM-DD HH:MM 형식으로 입력하세요.", "日付と時刻を YYYY-MM-DD HH:MM 形式で入力してください。"),
    "Choose a time at least one minute from now and within 30 days." to listOf("Choose a time at least one minute from now and within 30 days.", "Chagua muda wa angalau dakika moja kutoka sasa na ndani ya siku 30.", "Choisissez une heure située au moins une minute dans le futur et dans les 30 jours.", "اختر وقتًا بعد دقيقة واحدة على الأقل وخلال 30 يومًا.", "Escolha um horário pelo menos um minuto à frente e dentro de 30 dias.", "Elige una hora al menos un minuto después y dentro de 30 días.", "请选择至少一分钟后且在 30 天内的时间。", "請選擇至少一分鐘後且在 30 天內的時間。", "현재로부터 최소 1분 후, 30일 이내의 시간을 선택하세요.", "現在から1分以上先で、30日以内の時刻を選択してください。"),
    "Scheduling…" to listOf("Scheduling…", "Inapanga…", "Programmation…", "جارٍ الجدولة…", "A agendar…", "Programando…", "正在安排…", "正在預約…", "예약 중…", "予約中…"),
    "Polls and quizzes" to listOf("Polls and quizzes", "Kura na maswali", "Sondages et quiz", "استطلاعات واختبارات", "Enquetes e quizzes", "Encuestas y cuestionarios", "投票和测验", "投票與測驗", "투표 및 퀴즈", "投票とクイズ"),
    "Create poll or quiz" to listOf("Create poll or quiz", "Tengeneza kura au chemsha bongo", "Créer un sondage ou un quiz", "إنشاء استطلاع أو اختبار", "Criar enquete ou quiz", "Crear encuesta o cuestionario", "创建投票或测验", "建立投票或測驗", "투표 또는 퀴즈 만들기", "投票またはクイズを作成"),
    "No polls yet" to listOf("No polls yet", "Bado hakuna kura", "Aucun sondage", "لا توجد استطلاعات بعد", "Ainda não há enquetes", "Aún no hay encuestas", "暂无投票", "尚無投票", "아직 투표가 없습니다", "まだ投票はありません"),
    "Question" to listOf("Question", "Swali", "Question", "السؤال", "Pergunta", "Pregunta", "问题", "問題", "질문", "質問"),
    "Option" to listOf("Option", "Chaguo", "Option", "الخيار", "Opção", "Opción", "选项", "選項", "옵션", "選択肢")
)

private fun appTextCommonPart4(): Map<String, List<String>> = mapOf(
    "Add option" to listOf("Add option", "Ongeza chaguo", "Ajouter une option", "إضافة خيار", "Adicionar opção", "Añadir opción", "添加选项", "新增選項", "옵션 추가", "選択肢を追加"),
    "Remove option" to listOf("Remove option", "Ondoa chaguo", "Supprimer l’option", "إزالة الخيار", "Remover opção", "Quitar opción", "移除选项", "移除選項", "옵션 삭제", "選択肢を削除"),
    "Make this a quiz" to listOf("Make this a quiz", "Fanya hili kuwa chemsha bongo", "Transformer en quiz", "اجعل هذا اختبارًا", "Transformar em quiz", "Convertir en cuestionario", "设为测验", "設為測驗", "퀴즈로 만들기", "クイズにする"),
    "Correct answer" to listOf("Correct answer", "Jibu sahihi", "Bonne réponse", "الإجابة الصحيحة", "Resposta correta", "Respuesta correcta", "正确答案", "正確答案", "정답", "正解"),
    "Set as correct" to listOf("Set as correct", "Weka kuwa sahihi", "Définir comme correcte", "تعيين كإجابة صحيحة", "Definir como correta", "Marcar como correcta", "设为正确答案", "設為正確答案", "정답으로 설정", "正解に設定"),
    "Explanation (optional)" to listOf("Explanation (optional)", "Maelezo (si lazima)", "Explication (facultatif)", "التوضيح (اختياري)", "Explicação (opcional)", "Explicación (opcional)", "说明（可选）", "說明（選填）", "설명(선택)", "説明（任意）"),
    "Tap an option to vote" to listOf("Tap an option to vote", "Gusa chaguo kupiga kura", "Touchez une option pour voter", "اضغط على خيار للتصويت", "Toque numa opção para votar", "Toca una opción para votar", "点击选项投票", "點選選項投票", "옵션을 눌러 투표하세요", "選択肢をタップして投票"),
    "Total votes" to listOf("Total votes", "Jumla ya kura", "Total des votes", "إجمالي الأصوات", "Total de votos", "Total de votos", "总票数", "總票數", "총 투표 수", "総投票数"),
    "POLL" to listOf("POLL", "KURA", "SONDAGE", "استطلاع", "ENQUETE", "ENCUESTA", "投票", "投票", "투표", "投票"),
    "QUIZ" to listOf("QUIZ", "MASWALI", "QUIZ", "اختبار", "QUIZ", "CUESTIONARIO", "测验", "測驗", "퀴즈", "クイズ"),
    "Enter a question." to listOf("Enter a question.", "Weka swali.", "Saisissez une question.", "أدخل سؤالاً.", "Insira uma pergunta.", "Introduce una pregunta.", "请输入问题。", "請輸入問題。", "질문을 입력하세요.", "質問を入力してください。"),
    "Add unique, non-empty options." to listOf("Add unique, non-empty options.", "Ongeza machaguo ya kipekee yasiyo tupu.", "Ajoutez des options uniques et non vides.", "أضف خيارات فريدة وغير فارغة.", "Adicione opções únicas e não vazias.", "Añade opciones únicas y no vacías.", "添加不重复且非空的选项。", "新增不重複且非空的選項。", "중복되지 않고 비어 있지 않은 옵션을 추가하세요.", "重複しない空欄でない選択肢を追加してください。"),
    "Choose the correct quiz answer." to listOf("Choose the correct quiz answer.", "Chagua jibu sahihi la chemsha bongo.", "Choisissez la bonne réponse du quiz.", "اختر إجابة الاختبار الصحيحة.", "Escolha a resposta correta do quiz.", "Elige la respuesta correcta.", "请选择测验的正确答案。", "請選擇測驗的正確答案。", "퀴즈의 정답을 선택하세요.", "クイズの正解を選択してください。"),
    "Forward" to listOf("Forward", "Sambaza", "Transférer", "إعادة توجيه", "Reencaminhar", "Reenviar", "转发", "轉發", "전달", "転送"),
    "Forward message" to listOf("Forward message", "Sambaza ujumbe", "Transférer le message", "إعادة توجيه الرسالة", "Reencaminhar mensagem", "Reenviar mensaje", "转发消息", "轉發訊息", "메시지 전달", "メッセージを転送"),
    "No conversations available." to listOf("No conversations available.", "Hakuna mazungumzo yanayopatikana.", "Aucune conversation disponible.", "لا توجد محادثات متاحة.", "Nenhuma conversa disponível.", "No hay conversaciones disponibles.", "没有可用的对话。", "沒有可用的對話。", "사용 가능한 대화가 없습니다.", "利用できる会話はありません。"),
    "Reply" to listOf("Reply", "Jibu", "Répondre", "رد", "Responder", "Responder", "回复", "回覆", "답장", "返信"),
    "Edited" to listOf("Edited", "Imehaririwa", "Modifié", "تم التعديل", "Editada", "Editado", "已编辑", "已編輯", "수정됨", "編集済み"),
    "Pinned" to listOf("Pinned", "Imebandikwa", "Épinglé", "مثبّت", "Afixada", "Fijado", "已置顶", "已置頂", "고정됨", "固定済み"),
    "Attach file" to listOf("Attach file", "Ambatisha faili", "Joindre un fichier", "إرفاق ملف", "Anexar ficheiro", "Adjuntar archivo", "添加文件", "附加檔案", "파일 첨부", "ファイルを添付"),
    "Record voice message" to listOf("Record voice message", "Rekodi ujumbe wa sauti", "Enregistrer un message vocal", "تسجيل رسالة صوتية", "Gravar mensagem de voz", "Grabar mensaje de voz", "录制语音消息", "錄製語音訊息", "음성 메시지 녹음", "音声メッセージを録音"),
    "Stop recording" to listOf("Stop recording", "Simamisha kurekodi", "Arrêter l’enregistrement", "إيقاف التسجيل", "Parar gravação", "Detener grabación", "停止录音", "停止錄音", "녹음 중지", "録音を停止"),
    "Recording voice message… Tap the microphone to finish." to listOf("Recording voice message… Tap the microphone to finish.", "Inarekodi ujumbe wa sauti… Gusa maikrofoni kumaliza.", "Enregistrement… Touchez le micro pour terminer.", "جارٍ تسجيل الرسالة الصوتية… اضغط على الميكروفون للإنهاء.", "A gravar… Toque no microfone para terminar.", "Grabando… Toca el micrófono para terminar.", "正在录制语音消息… 点击麦克风结束。", "正在錄製語音訊息… 點擊麥克風結束。", "正在錄製語音訊息… 點擊麥克風結束。", "音声メッセージを録音中… マイクをタップして終了。"),
    "Voice message" to listOf("Voice message", "Ujumbe wa sauti", "Message vocal", "رسالة صوتية", "Mensagem de voz", "Mensaje de voz", "语音消息", "語音訊息", "음성 메시지", "音声メッセージ"),
    "Play voice message" to listOf("Play voice message", "Cheza ujumbe wa sauti", "Lire le message vocal", "تشغيل الرسالة الصوتية", "Reproduzir mensagem de voz", "Reproducir mensaje de voz", "播放语音消息", "播放語音訊息", "음성 메시지 재생", "音声メッセージを再生"),
    "Microphone permission was declined. No recording was made." to listOf("Microphone permission was declined. No recording was made.", "Ruhusa ya maikrofoni imekataliwa. Hakuna rekodi iliyofanywa.", "Permission du micro refusée. Aucun enregistrement effectué.", "تم رفض إذن الميكروفون. لم يتم التسجيل.", "A permissão do microfone foi recusada. Nada foi gravado.", "Se rechazó el permiso del micrófono. No se grabó nada.", "麦克风权限被拒绝，未进行录音。", "麥克風權限遭拒，未進行錄音。", "마이크 권한이 거부되어 녹음하지 않았습니다.", "マイクの許可が拒否されたため録音していません。"),
    "Could not start voice recording. Check microphone permission." to listOf("Could not start voice recording. Check microphone permission.", "Imeshindikana kuanza kurekodi. Angalia ruhusa ya maikrofoni.", "Impossible de démarrer l’enregistrement. Vérifiez l’autorisation du micro.", "تعذر بدء التسجيل. تحقق من إذن الميكروفون.", "Não foi possível iniciar a gravação. Verifique a permissão do microfone.", "No se pudo iniciar la grabación. Comprueba el permiso del micrófono.", "无法开始录音，请检查麦克风权限。", "無法開始錄音，請檢查麥克風權限。", "녹음을 시작할 수 없습니다. 마이크 권한을 확인하세요.", "録音を開始できません。マイクの許可を確認してください。"),
    "Voice messages must be shorter than 1 MB. Please record a shorter message." to listOf("Voice messages must be shorter than 1 MB. Please record a shorter message.", "Ujumbe wa sauti lazima uwe chini ya MB 1. Rekodi ujumbe mfupi zaidi.", "Les messages vocaux doivent faire moins de 1 Mo. Enregistrez un message plus court.", "يجب أن يكون حجم الرسالة الصوتية أقل من 1 ميغابايت. سجّل رسالة أقصر.", "As mensagens de voz devem ter menos de 1 MB. Grave uma mensagem mais curta.", "Los mensajes de voz deben ocupar menos de 1 MB. Graba uno más corto.", "语音消息必须小于 1 MB，请录制更短的消息。", "語音訊息必須小於 1 MB，請錄製較短的訊息。", "음성 메시지는 1MB 미만이어야 합니다. 더 짧게 녹음하세요.", "音声メッセージは1 MB未満にしてください。短く録音してください。"),
    "Could not prepare this voice message." to listOf("Could not prepare this voice message.", "Imeshindikana kuandaa ujumbe huu wa sauti.", "Impossible de préparer ce message vocal.", "تعذر تجهيز هذه الرسالة الصوتية.", "Não foi possível preparar esta mensagem de voz.", "No se pudo preparar este mensaje de voz.", "无法准备此语音消息。", "無法準備此語音訊息。", "음성 메시지를 준비할 수 없습니다.", "この音声メッセージを準備できませんでした。"),
    "Could not play this voice message." to listOf("Could not play this voice message.", "Imeshindikana kucheza ujumbe huu wa sauti.", "Impossible de lire ce message vocal.", "تعذر تشغيل هذه الرسالة الصوتية.", "Não foi possível reproduzir esta mensagem de voz.", "No se pudo reproducir este mensaje de voz.", "无法播放此语音消息。", "無法播放此語音訊息。", "이 음성 메시지를 재생할 수 없습니다.", "この音声メッセージを再生できませんでした。"),
    "Write a message…" to listOf("Write a message…", "Andika ujumbe…", "Écrire un message…", "اكتب رسالة…", "Escrever uma mensagem…", "Escribe un mensaje…", "输入消息…", "輸入訊息…", "메시지 입력…", "メッセージを入力…"),
    "Insert emoji" to listOf("Insert emoji", "Weka emoji", "Insérer un emoji", "إدراج رمز تعبيري", "Inserir emoji", "Insertar emoji", "插入表情", "插入表情符號", "이모지 삽입", "絵文字を挿入"),
    "Send message" to listOf("Send message", "Tuma ujumbe", "Envoyer le message", "إرسال الرسالة", "Enviar mensagem", "Enviar mensaje", "发送消息", "傳送訊息", "메시지 보내기", "メッセージを送信"),
    "Close" to listOf("Close", "Funga", "Fermer", "إغلاق", "Fechar", "Cerrar", "关闭", "關閉", "닫기", "閉じる"),
    "Save" to listOf("Save", "Hifadhi", "Enregistrer", "حفظ", "Guardar", "Guardar", "保存", "儲存", "저장", "保存")
)

private fun appTextCommonPart5(): Map<String, List<String>> = mapOf(
    "Find" to listOf("Find", "Tafuta", "Rechercher", "بحث", "Pesquisar", "Buscar", "查找", "搜尋", "찾기", "検索"),
    "Create a group" to listOf("Create a group", "Unda kundi", "Créer un groupe", "إنشاء مجموعة", "Criar um grupo", "Crear un grupo", "创建群组", "建立群組", "그룹 만들기", "グループを作成"),
    "Group name" to listOf("Group name", "Jina la kundi", "Nom du groupe", "اسم المجموعة", "Nome do grupo", "Nombre del grupo", "群组名称", "群組名稱", "그룹 이름", "グループ名"),
    "Message contact" to listOf("Message contact", "Mtumie ujumbe mtu", "Envoyer un message au contact", "مراسلة جهة الاتصال", "Enviar mensagem ao contacto", "Enviar mensaje al contacto", "给联系人发消息", "傳送訊息給聯絡人", "연락처에 메시지 보내기", "連絡先にメッセージを送信"),
    "Block user" to listOf("Block user", "Mzuie mtumiaji", "Bloquer l’utilisateur", "حظر المستخدم", "Bloquear utilizador", "Bloquear usuario", "屏蔽用户", "封鎖使用者", "사용자 차단", "ユーザーをブロック"),
    "Location sharing" to listOf("Location sharing", "Kushiriki eneo", "Partage de position", "مشاركة الموقع", "Partilha de localização", "Compartir ubicación", "位置共享", "位置分享", "위치 공유", "位置情報の共有"),
    "Request permission from this chat" to listOf("Request permission from this chat", "Omba ruhusa kupitia gumzo hili", "Demander l’autorisation dans cette discussion", "اطلب الإذن من هذه المحادثة", "Pedir autorização nesta conversa", "Solicitar permiso desde este chat", "在此聊天中请求权限", "在此聊天室中請求權限", "이 채팅에서 권한 요청", "このチャットで許可をリクエスト"),
    "Requests waiting for your decision" to listOf("Requests waiting for your decision", "Maombi yanayosubiri uamuzi wako", "Demandes en attente de votre décision", "طلبات بانتظار قرارك", "Pedidos à espera da tua decisão", "Solicitudes pendientes de tu decisión", "等待你处理的请求", "等待你決定的請求", "결정을 기다리는 요청", "判断待ちのリクエスト"),
    "No pending requests." to listOf("No pending requests.", "Hakuna maombi yanayosubiri.", "Aucune demande en attente.", "لا توجد طلبات معلقة.", "Não há pedidos pendentes.", "No hay solicitudes pendientes.", "没有待处理的请求。", "沒有待處理的請求。", "대기 중인 요청이 없습니다.", "保留中のリクエストはありません。"),
    "Approve" to listOf("Approve", "Kubali", "Approuver", "موافقة", "Aprovar", "Aprobar", "批准", "核准", "승인", "承認"),
    "Your sharing" to listOf("Your sharing", "Unachoshiriki", "Vos partages", "مشاركاتك", "A tua partilha", "Lo que compartes", "你的共享", "你的分享", "공유 중인 항목", "共有中"),
    "Stop sharing my location" to listOf("Stop sharing my location", "Acha kushiriki eneo langu", "Arrêter de partager ma position", "إيقاف مشاركة موقعي", "Parar de partilhar a minha localização", "Dejar de compartir mi ubicación", "停止共享我的位置", "停止分享我的位置", "내 위치 공유 중지", "現在地の共有を停止"),
    "Locations shared with you" to listOf("Locations shared with you", "Maeneo yaliyoshirikiwa nawe", "Positions partagées avec vous", "المواقع التي تمت مشاركتها معك", "Localizações partilhadas contigo", "Ubicaciones compartidas contigo", "与你共享的位置", "與你分享的位置", "나와 공유된 위치", "あなたと共有された位置"),
    "No active shared locations." to listOf("No active shared locations.", "Hakuna maeneo yanayoshirikiwa kwa sasa.", "Aucune position partagée active.", "لا توجد مواقع مشتركة نشطة.", "Não há localizações partilhadas ativas.", "No hay ubicaciones compartidas activas.", "目前没有共享位置。", "目前沒有共享位置。", "활성 공유 위치가 없습니다.", "共有中の位置情報はありません。"),
    "Choose how long new messages remain in this conversation." to listOf("Choose how long new messages remain in this conversation.", "Chagua muda ambao ujumbe mpya utabaki kwenye mazungumzo haya.", "Choisissez la durée de conservation des nouveaux messages dans cette discussion.", "اختر مدة بقاء الرسائل الجديدة في هذه المحادثة.", "Escolhe durante quanto tempo as novas mensagens ficam nesta conversa.", "Elige cuánto tiempo permanecen los mensajes nuevos en esta conversación.", "选择新消息在此对话中的保留时间。", "選擇新訊息在此對話中的保留時間。", "이 대화에서 새 메시지를 보관할 기간을 선택하세요.", "この会話で新しいメッセージを保持する期間を選択してください。"),
    "Tell us why this group should be reviewed." to listOf("Tell us why this group should be reviewed.", "Tuambie kwa nini kundi hili linapaswa kukaguliwa.", "Expliquez pourquoi ce groupe doit être examiné.", "أخبرنا بسبب ضرورة مراجعة هذه المجموعة.", "Diz-nos porque é que este grupo deve ser analisado.", "Cuéntanos por qué debería revisarse este grupo.", "请说明为什么需要审核此群组。", "請告訴我們為何需要審查此群組。", "이 그룹을 검토해야 하는 이유를 알려주세요.", "このグループを審査する理由を教えてください。"),
    "Submit report" to listOf("Submit report", "Wasilisha ripoti", "Envoyer le signalement", "إرسال البلاغ", "Enviar denúncia", "Enviar denuncia", "提交举报", "提交檢舉", "신고 제출", "報告を送信"),
    "Find someone new" to listOf("Find someone new", "Tafuta mtu mpya", "Trouver quelqu’un", "ابحث عن شخص جديد", "Encontrar alguém novo", "Encontrar a alguien", "寻找新朋友", "尋找新朋友", "새로운 사람 찾기", "新しい人を探す"),
    "Search using their public HangOwler username." to listOf("Search using their public HangOwler username.", "Tafuta kwa kutumia jina lao la umma la HangOwler.", "Recherchez avec leur nom d’utilisateur public HangOwler.", "ابحث باستخدام اسم مستخدم HangOwler العام الخاص بهم.", "Pesquisa pelo nome de utilizador público no HangOwler.", "Busca con su nombre de usuario público de HangOwler.", "使用对方公开的 HangOwler 用户名搜索。", "使用對方公開的 HangOwler 使用者名稱搜尋。", "공개 HangOwler 사용자 이름으로 검색하세요.", "公開 HangOwler ユーザー名で検索してください。"),
    "Choose a group name. You can invite members next. Groups support up to 250 participants." to listOf("Choose a group name. You can invite members next. Groups support up to 250 participants.", "Chagua jina la kundi. Unaweza kuwaalika wanachama baadaye. Makundi yanaruhusu washiriki hadi 250.", "Choisissez un nom de groupe. Vous pourrez ensuite inviter des membres. Les groupes acceptent jusqu’à 250 participants.", "اختر اسمًا للمجموعة. يمكنك دعوة الأعضاء لاحقًا. تدعم المجموعات ما يصل إلى 250 مشاركًا.", "Escolhe um nome para o grupo. Depois podes convidar membros. Os grupos suportam até 250 participantes.", "Elige un nombre para el grupo. Después podrás invitar miembros. Los grupos admiten hasta 250 participantes.", "选择群组名称。接下来可以邀请成员。群组最多支持 250 人。", "選擇群組名稱。接著可以邀請成員。群組最多支援 250 人。", "그룹 이름을 선택하세요. 다음에 멤버를 초대할 수 있습니다. 그룹은 최대 250명까지 지원합니다.", "グループ名を選択してください。次にメンバーを招待できます。グループは最大250人まで参加できます。"),
    "Member username" to listOf("Member username", "Jina la mtumiaji la mwanachama", "Nom d’utilisateur du membre", "اسم مستخدم العضو", "Nome de utilizador do membro", "Nombre de usuario del miembro", "成员用户名", "成員使用者名稱", "멤버 사용자 이름", "メンバーのユーザー名"),
    "Done" to listOf("Done", "Imekamilika", "Terminé", "تم", "Concluído", "Listo", "完成", "完成", "완료", "完了"),
    "Hide password" to listOf("Hide password", "Ficha nenosiri", "Masquer le mot de passe", "إخفاء كلمة المرور", "Ocultar palavra-passe", "Ocultar contraseña", "隐藏密码", "隱藏密碼", "비밀번호 숨기기", "パスワードを隠す"),
    "Show password" to listOf("Show password", "Onyesha nenosiri", "Afficher le mot de passe", "إظهار كلمة المرور", "Mostrar palavra-passe", "Mostrar contraseña", "显示密码", "顯示密碼", "비밀번호 표시", "パスワードを表示"),
    "Enter a valid email address." to listOf("Enter a valid email address.", "Weka anwani sahihi ya barua pepe.", "Saisissez une adresse e-mail valide.", "أدخل عنوان بريد إلكتروني صالحًا.", "Introduz um endereço de e-mail válido.", "Introduce una dirección de correo válida.", "请输入有效的电子邮件地址。", "請輸入有效的電子郵件地址。", "올바른 이메일 주소를 입력하세요.", "有効なメールアドレスを入力してください。"),
    "Password must be at least 6 characters." to listOf("Password must be at least 6 characters.", "Nenosiri lazima liwe na angalau herufi 6.", "Le mot de passe doit contenir au moins 6 caractères.", "يجب أن تتكون كلمة المرور من 6 أحرف على الأقل.", "A palavra-passe deve ter pelo menos 6 caracteres.", "La contraseña debe tener al menos 6 caracteres.", "密码至少需要 6 个字符。", "密碼至少需要 6 個字元。", "비밀번호는 6자 이상이어야 합니다.", "パスワードは6文字以上である必要があります。"),
    "Password must be at least 8 characters." to listOf("Password must be at least 8 characters.", "Nenosiri lazima liwe na angalau herufi 8.", "Le mot de passe doit contenir au moins 8 caractères.", "يجب أن تتكون كلمة المرور من 8 أحرف على الأقل.", "A palavra-passe deve ter pelo menos 8 caracteres.", "La contraseña debe tener al menos 8 caracteres.", "密码至少需要 8 个字符。", "密碼至少需要 8 個字元。", "비밀번호는 8자 이상이어야 합니다.", "パスワードは8文字以上である必要があります。"),
    "Verification email sent. Verify your email, then return here and sign in." to listOf("Verification email sent. Verify your email, then return here and sign in.", "Barua pepe ya uthibitishaji imetumwa. Thibitisha barua pepe yako, kisha urudi hapa uingie.", "E-mail de vérification envoyé. Vérifiez votre adresse, puis revenez vous connecter.", "تم إرسال رسالة التحقق. تحقق من بريدك الإلكتروني، ثم عُد إلى هنا وسجّل الدخول.", "E-mail de verificação enviado. Verifica o teu endereço e volta para iniciar sessão.", "Se envió el correo de verificación. Verifica tu correo y vuelve para iniciar sesión.", "验证邮件已发送。请验证邮箱，然后返回此处登录。", "驗證郵件已寄出。請驗證電子郵件，然後返回此處登入。", "인증 이메일을 보냈습니다. 이메일을 인증한 후 돌아와 로그인하세요.", "確認メールを送信しました。メールを確認してから、ここに戻ってログインしてください。"),
    "Sign-in failed. Check your email and password." to listOf("Sign-in failed. Check your email and password.", "Kuingia kumeshindikana. Angalia barua pepe na nenosiri lako.", "Échec de la connexion. Vérifiez votre e-mail et votre mot de passe.", "فشل تسجيل الدخول. تحقق من بريدك الإلكتروني وكلمة المرور.", "Falha ao iniciar sessão. Verifica o e-mail e a palavra-passe.", "No se pudo iniciar sesión. Comprueba tu correo y contraseña.", "登录失败。请检查邮箱和密码。", "登入失敗。請檢查電子郵件和密碼。", "로그인에 실패했습니다. 이메일과 비밀번호를 확인하세요.", "ログインできませんでした。メールアドレスとパスワードを確認してください。"),
    "Your email is not verified yet. We sent another verification email. Verify it, then sign in again." to listOf("Your email is not verified yet. We sent another verification email. Verify it, then sign in again.", "Barua pepe yako bado haijathibitishwa. Tumetuma barua pepe nyingine ya uthibitishaji. Ithibitishe, kisha ingia tena.", "Votre adresse e-mail n’est pas encore vérifiée. Nous avons renvoyé un e-mail de vérification. Vérifiez-le, puis reconnectez-vous.", "لم يتم التحقق من بريدك الإلكتروني بعد. أرسلنا رسالة تحقق أخرى. تحقق منها ثم سجّل الدخول مجددًا.", "O teu e-mail ainda não foi verificado. Enviámos outro e-mail de verificação. Verifica-o e inicia sessão novamente.", "Tu correo aún no está verificado. Enviamos otro correo de verificación. Verifícalo y vuelve a iniciar sesión.", "你的邮箱尚未验证。我们已重新发送验证邮件。请验证后再次登录。", "你的電子郵件尚未驗證。我們已重新寄送驗證郵件。請驗證後再次登入。", "이메일이 아직 인증되지 않았습니다. 인증 이메일을 다시 보냈습니다. 인증한 후 다시 로그인하세요.", "メールアドレスがまだ確認されていません。確認メールを再送しました。確認後、もう一度ログインしてください。"),
    "Create your HangOwler account" to listOf("Create your HangOwler account", "Fungua akaunti yako ya HangOwler", "Créer votre compte HangOwler", "أنشئ حساب HangOwler الخاص بك", "Cria a tua conta HangOwler", "Crea tu cuenta de HangOwler", "创建你的 HangOwler 账户", "建立你的 HangOwler 帳戶", "HangOwler 계정 만들기", "HangOwlerアカウントを作成"),
    "Welcome back" to listOf("Welcome back", "Karibu tena", "Bon retour", "مرحبًا بعودتك", "Bem-vindo de volta", "Te damos la bienvenida", "欢迎回来", "歡迎回來", "다시 오신 것을 환영합니다", "おかえりなさい"),
    "Publishing…" to listOf("Publishing…", "Inachapisha…", "Publication…", "جارٍ النشر…", "A publicar…", "Publicando…", "正在发布…", "正在發布…", "게시 중…", "公開中…"),
    "Publish post" to listOf("Publish post", "Chapisha", "Publier", "نشر المنشور", "Publicar", "Publicar publicación", "发布帖子", "發布貼文", "게시물 게시", "投稿を公開"),
    "Manage" to listOf("Manage", "Dhibiti", "Gérer", "إدارة", "Gerir", "Administrar", "管理", "管理", "관리", "管理")
)

private fun appTextCommonPart6(): Map<String, List<String>> = mapOf(
    "Accept invite" to listOf("Accept invite", "Kubali mwaliko", "Accepter l’invitation", "قبول الدعوة", "Aceitar convite", "Aceptar invitación", "接受邀请", "接受邀請", "초대 수락", "招待を承諾"),
    "Follow" to listOf("Follow", "Fuata", "Suivre", "متابعة", "Seguir", "Seguir", "关注", "追蹤", "팔로우", "フォロー"),
    "Finish later" to listOf("Finish later", "Maliza baadaye", "Terminer plus tard", "إنهاء لاحقًا", "Terminar mais tarde", "Terminar más tarde", "稍后完成", "稍後完成", "나중에 완료", "後で完了"),
    "Creating…" to listOf("Creating…", "Inaunda…", "Création…", "جارٍ الإنشاء…", "A criar…", "Creando…", "正在创建…", "正在建立…", "만드는 중…", "作成中…"),
    "Create group" to listOf("Create group", "Unda kundi", "Créer un groupe", "إنشاء مجموعة", "Criar grupo", "Crear grupo", "创建群组", "建立群組", "그룹 만들기", "グループを作成"),
    "Inviting…" to listOf("Inviting…", "Inaialika…", "Invitation…", "جارٍ إرسال الدعوة…", "A convidar…", "Invitando…", "正在邀请…", "正在邀請…", "초대 중…", "招待中…"),
    "Open" to listOf("Open", "Fungua", "Ouvrir", "فتح", "Abrir", "Abrir", "打开", "開啟", "열기", "開く"),
    "followers" to listOf("followers", "wafuasi", "abonnés", "متابعون", "seguidores", "seguidores", "位关注者", "位追蹤者", "팔로워", "フォロワー"),
    "Private" to listOf("Private", "Faragha", "Privé", "خاص", "Privado", "Privado", "私密", "私人", "비공개", "非公開"),
    "Anyone can discover and follow" to listOf("Anyone can discover and follow", "Mtu yeyote anaweza kugundua na kufuata", "Tout le monde peut découvrir et suivre", "يمكن للجميع اكتشاف القناة ومتابعتها", "Qualquer pessoa pode descobrir e seguir", "Cualquiera puede descubrir y seguir", "任何人都可以发现并关注", "任何人都可以探索並追蹤", "누구나 검색하고 팔로우할 수 있습니다", "誰でも見つけてフォローできます"),
    "Only invited people can join" to listOf("Only invited people can join", "Watu walioalikwa pekee wanaweza kujiunga", "Seules les personnes invitées peuvent rejoindre", "يمكن للأشخاص المدعوين فقط الانضمام", "Só as pessoas convidadas podem participar", "Solo pueden unirse las personas invitadas", "仅受邀者可以加入", "只有受邀者可以加入", "초대받은 사람만 참여할 수 있습니다", "招待された人だけが参加できます"),
    "Please wait…" to listOf("Please wait…", "Tafadhali subiri…", "Veuillez patienter…", "يرجى الانتظار…", "Aguarda…", "Espera…", "请稍候…", "請稍候…", "잠시 기다려 주세요…", "お待ちください…"),
    "Create account" to listOf("Create account", "Fungua akaunti", "Créer un compte", "إنشاء حساب", "Criar conta", "Crear cuenta", "创建账户", "建立帳戶", "계정 만들기", "アカウントを作成"),
    "Sign in" to listOf("Sign in", "Ingia", "Se connecter", "تسجيل الدخول", "Iniciar sessão", "Iniciar sesión", "登录", "登入", "로그인", "ログイン"),
    "Enter your email address first." to listOf("Enter your email address first.", "Weka anwani yako ya barua pepe kwanza.", "Saisissez d’abord votre adresse e-mail.", "أدخل عنوان بريدك الإلكتروني أولًا.", "Introduz primeiro o teu endereço de e-mail.", "Primero introduce tu correo electrónico.", "请先输入电子邮件地址。", "請先輸入電子郵件地址。", "먼저 이메일 주소를 입력하세요.", "先にメールアドレスを入力してください。"),
    "Password reset email sent. Check your inbox." to listOf("Password reset email sent. Check your inbox.", "Barua pepe ya kuweka upya nenosiri imetumwa. Angalia kisanduku pokezi.", "E-mail de réinitialisation envoyé. Consultez votre boîte de réception.", "تم إرسال رسالة إعادة تعيين كلمة المرور. تحقق من صندوق الوارد.", "Foi enviado um e-mail para redefinir a palavra-passe. Verifica a caixa de entrada.", "Se envió el correo para restablecer la contraseña. Revisa tu bandeja de entrada.", "密码重置邮件已发送。请检查收件箱。", "密碼重設郵件已寄出。請檢查收件匣。", "비밀번호 재설정 이메일을 보냈습니다. 받은 편지함을 확인하세요.", "パスワード再設定メールを送信しました。受信トレイを確認してください。"),
    "Password reset couldn't be requested. Try again." to listOf("Password reset couldn't be requested. Try again.", "Ombi la kuweka upya nenosiri halikuweza kutumwa. Jaribu tena.", "Impossible de demander la réinitialisation du mot de passe. Réessayez.", "تعذر طلب إعادة تعيين كلمة المرور. حاول مرة أخرى.", "Não foi possível pedir a reposição da palavra-passe. Tenta novamente.", "No se pudo solicitar el restablecimiento de la contraseña. Inténtalo de nuevo.", "无法请求重置密码。请重试。", "無法提出重設密碼的要求。請再試一次。", "비밀번호 재설정을 요청할 수 없습니다. 다시 시도하세요.", "パスワードの再設定をリクエストできませんでした。もう一度お試しください。"),
    "Password reset failed. Check your connection and try again." to listOf("Password reset failed. Check your connection and try again.", "Kuweka upya nenosiri kumeshindikana. Angalia muunganisho wako kisha ujaribu tena.", "Échec de la réinitialisation du mot de passe. Vérifiez votre connexion et réessayez.", "فشلت إعادة تعيين كلمة المرور. تحقق من اتصالك وحاول مرة أخرى.", "Falha ao redefinir a palavra-passe. Verifica a ligação e tenta novamente.", "No se pudo restablecer la contraseña. Comprueba la conexión e inténtalo de nuevo.", "密码重置失败。请检查网络连接后重试。", "密碼重設失敗。請檢查網路連線後再試一次。", "비밀번호 재설정에 실패했습니다. 연결을 확인하고 다시 시도하세요.", "パスワードの再設定に失敗しました。接続を確認して、もう一度お試しください。"),
    "Unmute" to listOf("Unmute", "Washa sauti", "Rétablir le son", "إلغاء كتم الصوت", "Ativar som", "Activar sonido", "取消静音", "取消靜音", "음소거 해제", "ミュート解除"),
    "Mute" to listOf("Mute", "Zima sauti", "Couper le son", "كتم الصوت", "Silenciar", "Silenciar", "静音", "靜音", "음소거", "ミュート"),
    "Camera on" to listOf("Camera on", "Washa kamera", "Activer la caméra", "تشغيل الكاميرا", "Ligar câmara", "Encender cámara", "打开摄像头", "開啟相機", "카메라 켜기", "カメラをオン"),
    "Camera off" to listOf("Camera off", "Zima kamera", "Désactiver la caméra", "إيقاف الكاميرا", "Desligar câmara", "Apagar cámara", "关闭摄像头", "關閉相機", "카메라 끄기", "カメラをオフ"),
    "The call could not connect." to listOf("The call could not connect.", "Simu haikuweza kuunganishwa.", "L’appel n’a pas pu être connecté.", "تعذر الاتصال بالمكالمة.", "Não foi possível estabelecer a chamada.", "No se pudo conectar la llamada.", "无法连接通话。", "無法連線通話。", "통화를 연결할 수 없습니다.", "通話を接続できませんでした。"),
    "Call ended" to listOf("Call ended", "Simu imekatika", "Appel terminé", "انتهت المكالمة", "Chamada terminada", "Llamada finalizada", "通话已结束", "通話已結束", "통화 종료", "通話が終了しました"),
    "Already have an account? Sign in" to listOf("Already have an account? Sign in", "Tayari una akaunti? Ingia", "Vous avez déjà un compte ? Connectez-vous", "لديك حساب بالفعل؟ سجّل الدخول", "Já tens uma conta? Inicia sessão", "¿Ya tienes una cuenta? Inicia sesión", "已有账户？登录", "已經有帳戶？登入", "이미 계정이 있으신가요? 로그인", "すでにアカウントをお持ちですか？ログイン"),
    "New to HangOwler? Create account" to listOf("New to HangOwler? Create account", "Mgeni HangOwler? Fungua akaunti", "Nouveau sur HangOwler ? Créez un compte", "جديد على HangOwler؟ أنشئ حسابًا", "Novo no HangOwler? Cria uma conta", "¿Nuevo en HangOwler? Crea una cuenta", "刚加入 HangOwler？创建账户", "初次使用 HangOwler？建立帳戶", "HangOwler가 처음이신가요? 계정 만들기", "HangOwlerは初めてですか？アカウントを作成"),
    "Visible to everyone" to listOf("Visible to everyone", "Inaonekana kwa wote", "Visible par tout le monde", "مرئي للجميع", "Visível para todos", "Visible para todos", "所有人可见", "所有人都能看到", "모두에게 표시", "全員に公開"),
    "Hidden from everyone" to listOf("Hidden from everyone", "Imefichwa kwa wote", "Masqué pour tout le monde", "مخفي عن الجميع", "Oculto para todos", "Oculto para todos", "对所有人隐藏", "對所有人隱藏", "모두에게 숨김", "全員に非公開"),
    "Blocked users couldn't load." to listOf("Blocked users couldn't load.", "Watumiaji waliozuiwa hawakuweza kupakiwa.", "Impossible de charger les utilisateurs bloqués.", "تعذر تحميل المستخدمين المحظورين.", "Não foi possível carregar os utilizadores bloqueados.", "No se pudieron cargar los usuarios bloqueados.", "无法加载已屏蔽用户。", "無法載入已封鎖的使用者。", "차단된 사용자를 불러오지 못했습니다.", "ブロックしたユーザーを読み込めませんでした。"),
    "HangOwler member" to listOf("HangOwler member", "Mwanachama wa HangOwler", "Membre HangOwler", "عضو في HangOwler", "Membro do HangOwler", "Miembro de HangOwler", "HangOwler 成员", "HangOwler 成員", "HangOwler 회원", "HangOwlerメンバー"),
    "Save changes" to listOf("Save changes", "Hifadhi mabadiliko", "Enregistrer les modifications", "حفظ التغييرات", "Guardar alterações", "Guardar cambios", "保存更改", "儲存變更", "변경사항 저장", "変更を保存"),
    "Refreshing…" to listOf("Refreshing…", "Inasasisha…", "Actualisation…", "جارٍ التحديث…", "A atualizar…", "Actualizando…", "正在刷新…", "正在重新整理…", "새로고침 중…", "更新中…"),
    "Refresh profile" to listOf("Refresh profile", "Onyesha upya wasifu", "Actualiser le profil", "تحديث الملف الشخصي", "Atualizar perfil", "Actualizar perfil", "刷新个人资料", "重新整理個人檔案", "프로필 새로고침", "プロフィールを更新"),
    "Continue" to listOf("Continue", "Endelea", "Continuer", "متابعة", "Continuar", "Continuar", "继续", "繼續", "계속", "続行"),
    "Search messages" to listOf("Search messages", "Tafuta ujumbe", "Rechercher des messages", "البحث في الرسائل", "Pesquisar mensagens", "Buscar mensajes", "搜索消息", "搜尋訊息", "메시지 검색", "メッセージを検索")
)

private fun appTextCommonPart7(): Map<String, List<String>> = mapOf(
    "All messages" to listOf("All messages", "Ujumbe wote", "Tous les messages", "كل الرسائل", "Todas as mensagens", "Todos los mensajes", "全部消息", "所有訊息", "모든 메시지", "すべてのメッセージ"),
    "No pinned messages" to listOf("No pinned messages", "Hakuna ujumbe uliobandikwa", "Aucun message épinglé", "لا توجد رسائل مثبتة", "Não há mensagens fixadas", "No hay mensajes fijados", "没有置顶消息", "沒有置頂訊息", "고정된 메시지가 없습니다", "固定されたメッセージはありません"),
    "No messages match your search" to listOf("No messages match your search", "Hakuna ujumbe unaolingana na utafutaji wako", "Aucun message ne correspond à votre recherche", "لا توجد رسائل تطابق بحثك", "Nenhuma mensagem corresponde à tua pesquisa", "Ningún mensaje coincide con tu búsqueda", "没有符合搜索条件的消息", "沒有符合搜尋條件的訊息", "검색과 일치하는 메시지가 없습니다", "検索に一致するメッセージはありません"),
    "Pin message" to listOf("Pin message", "Bandika ujumbe", "Épingler le message", "تثبيت الرسالة", "Fixar mensagem", "Fijar mensaje", "置顶消息", "釘選訊息", "메시지 고정", "メッセージを固定"),
    "Unpin message" to listOf("Unpin message", "Ondoa ujumbe uliobandikwa", "Désépingler le message", "إلغاء تثبيت الرسالة", "Desafixar mensagem", "Desfijar mensaje", "取消置顶消息", "取消釘選訊息", "메시지 고정 해제", "メッセージの固定を解除"),
    "Share my current location" to listOf("Share my current location", "Shiriki eneo langu la sasa", "Partager ma position actuelle", "مشاركة موقعي الحالي", "Partilhar a minha localização atual", "Compartir mi ubicación actual", "分享我的当前位置", "分享我的目前位置", "현재 위치 공유", "現在地を共有"),
    "Members could not load." to listOf("Members could not load.", "Wanachama hawakuweza kupakiwa.", "Impossible de charger les membres.", "تعذر تحميل الأعضاء.", "Não foi possível carregar os membros.", "No se pudieron cargar los miembros.", "无法加载成员。", "無法載入成員。", "멤버를 불러오지 못했습니다.", "メンバーを読み込めませんでした。"),
    "Sign in to find people" to listOf("Sign in to find people", "Ingia ili kutafuta watu", "Connectez-vous pour trouver des personnes", "سجّل الدخول للعثور على أشخاص", "Inicia sessão para encontrar pessoas", "Inicia sesión para encontrar personas", "登录以查找用户", "登入以尋找使用者", "사람을 찾으려면 로그인하세요", "ログインしてユーザーを検索してください"),
    "Your contacts and HangOwler user search will appear after you sign in." to listOf("Your contacts and HangOwler user search will appear after you sign in.", "Mawasiliano yako na utafutaji wa watumiaji wa HangOwler vitaonekana baada ya kuingia.", "Vos contacts et la recherche d’utilisateurs HangOwler apparaîtront après connexion.", "ستظهر جهات اتصالك والبحث عن مستخدمي HangOwler بعد تسجيل الدخول.", "Os teus contactos e a pesquisa de utilizadores HangOwler aparecerão após iniciares sessão.", "Tus contactos y la búsqueda de usuarios de HangOwler aparecerán cuando inicies sesión.", "登录后即可查看联系人并搜索 HangOwler 用户。", "登入後即可查看聯絡人並搜尋 HangOwler 使用者。", "로그인하면 연락처와 HangOwler 사용자 검색이 표시됩니다.", "ログインすると連絡先とHangOwlerユーザー検索が表示されます。"),
    "Find your people" to listOf("Find your people", "Tafuta watu wako", "Trouvez vos contacts", "اعثر على معارفك", "Encontra as tuas pessoas", "Encuentra a tu gente", "寻找联系人", "尋找你的聯絡人", "사람 찾기", "連絡先を探す"),
    "Search by a public HangOwler username. Email addresses are never used as public usernames." to listOf("Search by a public HangOwler username. Email addresses are never used as public usernames.", "Tafuta kwa jina la mtumiaji la HangOwler la umma. Barua pepe hazitumiki kama majina ya umma.", "Recherchez avec un nom d’utilisateur public HangOwler. Les adresses e-mail ne sont jamais des noms publics.", "ابحث باستخدام اسم مستخدم عام على HangOwler. لا تُستخدم عناوين البريد الإلكتروني كأسماء عامة.", "Pesquisa por um nome de utilizador público do HangOwler. Os e-mails nunca são usados como nomes públicos.", "Busca con un nombre de usuario público de HangOwler. Los correos nunca se usan como nombres públicos.", "使用公开的 HangOwler 用户名搜索。电子邮件地址不会用作公开用户名。", "使用公開的 HangOwler 使用者名稱搜尋。電子郵件地址不會作為公開名稱。", "공개 HangOwler 사용자 이름으로 검색하세요. 이메일 주소는 공개 사용자 이름으로 사용되지 않습니다.", "公開HangOwlerユーザー名で検索してください。メールアドレスが公開ユーザー名として使われることはありません。"),
    "Search failed" to listOf("Search failed", "Utafutaji umeshindikana", "Échec de la recherche", "فشل البحث", "A pesquisa falhou", "La búsqueda falló", "搜索失败", "搜尋失敗", "검색 실패", "検索に失敗しました"),
    "No users found" to listOf("No users found", "Hakuna watumiaji waliopatikana", "Aucun utilisateur trouvé", "لم يتم العثور على مستخدمين", "Nenhum utilizador encontrado", "No se encontraron usuarios", "未找到用户", "找不到使用者", "사용자를 찾을 수 없습니다", "ユーザーが見つかりません"),
    "Try another username. Only discoverable HangOwler accounts appear here." to listOf("Try another username. Only discoverable HangOwler accounts appear here.", "Jaribu jina jingine. Akaunti za HangOwler zinazoweza kugunduliwa pekee ndizo huonekana hapa.", "Essayez un autre nom. Seuls les comptes HangOwler visibles apparaissent ici.", "جرّب اسم مستخدم آخر. تظهر هنا فقط حسابات HangOwler القابلة للاكتشاف.", "Tenta outro nome. Só aparecem aqui contas HangOwler que podem ser descobertas.", "Prueba otro nombre. Aquí solo aparecen cuentas de HangOwler visibles.", "试试其他用户名。这里只显示可被发现的 HangOwler 账户。", "請嘗試其他使用者名稱。此處只會顯示可供搜尋的 HangOwler 帳戶。", "다른 사용자 이름을 시도하세요. 검색 가능한 HangOwler 계정만 여기에 표시됩니다.", "別のユーザー名をお試しください。ここには検索可能なHangOwlerアカウントのみ表示されます。"),
    "Try again." to listOf("Try again.", "Jaribu tena.", "Réessayez.", "حاول مرة أخرى.", "Tenta novamente.", "Inténtalo de nuevo.", "请重试。", "請再試一次。", "다시 시도하세요.", "もう一度お試しください。"),
    "Invite group members" to listOf("Invite group members", "Alika wanachama wa kundi", "Inviter des membres au groupe", "دعوة أعضاء المجموعة", "Convidar membros para o grupo", "Invitar miembros al grupo", "邀请群组成员", "邀請群組成員", "그룹 멤버 초대", "グループメンバーを招待"),
    "Account creation failed. Check your details and try again." to listOf("Account creation failed. Check your details and try again.", "Kufungua akaunti kumeshindikana. Angalia taarifa zako kisha ujaribu tena.", "Échec de la création du compte. Vérifiez vos informations et réessayez.", "تعذر إنشاء الحساب. تحقق من بياناتك وحاول مرة أخرى.", "Não foi possível criar a conta. Verifica os teus dados e tenta novamente.", "No se pudo crear la cuenta. Comprueba tus datos e inténtalo de nuevo.", "账户创建失败。请检查填写的信息后重试。", "建立帳戶失敗。請檢查資料後再試一次。", "계정을 만들지 못했습니다. 정보를 확인하고 다시 시도하세요.", "アカウントを作成できませんでした。入力内容を確認して、もう一度お試しください。"),
    "Your account was created, but the verification email couldn't be sent. Try signing in to resend it." to listOf("Your account was created, but the verification email couldn't be sent. Try signing in to resend it.", "Akaunti yako imeundwa, lakini barua pepe ya uthibitishaji haikutumwa. Jaribu kuingia ili kuituma tena.", "Votre compte a été créé, mais l’e-mail de vérification n’a pas pu être envoyé. Connectez-vous pour le renvoyer.", "تم إنشاء حسابك، لكن تعذر إرسال رسالة التحقق. حاول تسجيل الدخول لإعادة إرسالها.", "A tua conta foi criada, mas não foi possível enviar o e-mail de verificação. Inicia sessão para o reenviar.", "Tu cuenta se creó, pero no se pudo enviar el correo de verificación. Inicia sesión para volver a enviarlo.", "账户已创建，但验证邮件发送失败。请尝试登录以重新发送。", "帳戶已建立，但驗證郵件未能寄出。請嘗試登入以重新寄送。", "계정이 생성되었지만 인증 이메일을 보내지 못했습니다. 다시 보내려면 로그인을 시도하세요.", "アカウントは作成されましたが、確認メールを送信できませんでした。再送するにはログインしてください。"),
    "Your email is not verified and another verification email couldn't be sent." to listOf("Your email is not verified and another verification email couldn't be sent.", "Barua pepe yako haijathibitishwa na barua pepe nyingine ya uthibitishaji haikuweza kutumwa.", "Votre adresse e-mail n’est pas vérifiée et un nouvel e-mail de vérification n’a pas pu être envoyé.", "لم يتم التحقق من بريدك الإلكتروني وتعذر إرسال رسالة تحقق أخرى.", "O teu e-mail não foi verificado e não foi possível enviar outro e-mail de verificação.", "Tu correo no está verificado y no se pudo enviar otro correo de verificación.", "你的邮箱尚未验证，且无法再次发送验证邮件。", "你的電子郵件尚未驗證，而且無法再次寄送驗證郵件。", "이메일이 인증되지 않았으며 인증 이메일을 다시 보내지 못했습니다.", "メールアドレスが未確認で、確認メールを再送信できませんでした。"),
    "Something went wrong. Check your connection and try again." to listOf("Something went wrong. Check your connection and try again.", "Hitilafu imetokea. Angalia muunganisho wako kisha ujaribu tena.", "Une erreur s’est produite. Vérifiez votre connexion et réessayez.", "حدث خطأ ما. تحقق من اتصالك وحاول مرة أخرى.", "Ocorreu um erro. Verifica a ligação e tenta novamente.", "Algo salió mal. Comprueba tu conexión e inténtalo de nuevo.", "发生错误。请检查网络连接后重试。", "發生錯誤。請檢查網路連線後再試一次。", "문제가 발생했습니다. 연결을 확인하고 다시 시도하세요.", "問題が発生しました。接続を確認して、もう一度お試しください。"),
    "Appearance" to listOf("Appearance", "Mwonekano", "Apparence", "المظهر", "Aparência", "Apariencia", "外观", "外觀", "화면 모드", "外観"),
    "Choose how HangOwler looks on this device." to listOf("Choose how HangOwler looks on this device.", "Chagua mwonekano wa HangOwler kwenye kifaa hiki.", "Choisissez l’apparence de HangOwler sur cet appareil.", "اختر مظهر HangOwler على هذا الجهاز.", "Escolhe o aspeto do HangOwler neste dispositivo.", "Elige el aspecto de HangOwler en este dispositivo.", "选择 HangOwler 在此设备上的外观。", "選擇 HangOwler 在此裝置上的外觀。", "이 기기에서 HangOwler의 화면 모드를 선택하세요.", "この端末での HangOwler の表示方法を選択します。"),
    "System default" to listOf("System default", "Chaguo-msingi la mfumo", "Par défaut du système", "إعداد النظام الافتراضي", "Predefinição do sistema", "Predeterminado del sistema", "跟随系统", "跟隨系統", "시스템 기본값", "システム設定に従う"),
    "Light mode" to listOf("Light mode", "Hali ya mwanga", "Mode clair", "الوضع الفاتح", "Modo claro", "Modo claro", "浅色模式", "淺色模式", "라이트 모드", "ライトモード"),
    "Dark mode" to listOf("Dark mode", "Hali ya giza", "Mode sombre", "الوضع الداكن", "Modo escuro", "Modo oscuro", "深色模式", "深色模式", "다크 모드", "ダークモード"),
    "System default follows your device appearance setting." to listOf("System default follows your device appearance setting.", "Chaguo-msingi la mfumo hufuata mpangilio wa mwonekano wa kifaa chako.", "Le mode par défaut suit le réglage d’apparence de votre appareil.", "يتبع الإعداد الافتراضي إعداد المظهر في جهازك.", "A predefinição do sistema segue a aparência definida no dispositivo.", "El modo predeterminado sigue el ajuste de apariencia de tu dispositivo.", "跟随系统会使用设备当前的外观设置。", "跟隨系統會使用裝置目前的外觀設定。", "시스템 기본값은 기기의 화면 설정을 따릅니다.", "システム設定に従う場合、端末の外観設定が適用されます。"),
    "Privacy settings couldn't load." to listOf("Privacy settings couldn't load.", "Mipangilio ya faragha haikuweza kupakiwa.", "Impossible de charger les paramètres de confidentialité.", "تعذر تحميل إعدادات الخصوصية.", "Não foi possível carregar as definições de privacidade.", "No se pudo cargar la configuración de privacidad.", "无法加载隐私设置。", "無法載入隱私設定。", "개인정보 설정을 불러오지 못했습니다.", "プライバシー設定を読み込めませんでした。"),
    "Privacy setting saved." to listOf("Privacy setting saved.", "Mpangilio wa faragha umehifadhiwa.", "Paramètre de confidentialité enregistré.", "تم حفظ إعداد الخصوصية.", "Definição de privacidade guardada.", "Se guardó la configuración de privacidad.", "隐私设置已保存。", "隱私設定已儲存。", "개인정보 설정을 저장했습니다.", "プライバシー設定を保存しました。"),
    "Your privacy setting couldn't be saved." to listOf("Your privacy setting couldn't be saved.", "Mpangilio wako wa faragha haukuweza kuhifadhiwa.", "Impossible d’enregistrer votre paramètre de confidentialité.", "تعذر حفظ إعداد الخصوصية.", "Não foi possível guardar a tua definição de privacidade.", "No se pudo guardar tu configuración de privacidad.", "无法保存隐私设置。", "無法儲存隱私設定。", "개인정보 설정을 저장하지 못했습니다.", "プライバシー設定を保存できませんでした。"),
    "Sign out failed. Please try again." to listOf("Sign out failed. Please try again.", "Kuondoka kumeshindikana. Tafadhali jaribu tena.", "Échec de la déconnexion. Veuillez réessayer.", "فشل تسجيل الخروج. يرجى المحاولة مرة أخرى.", "Falha ao terminar sessão. Tenta novamente.", "No se pudo cerrar sesión. Inténtalo de nuevo.", "退出登录失败。请重试。", "登出失敗。請再試一次。", "로그아웃에 실패했습니다. 다시 시도하세요.", "ログアウトできませんでした。もう一度お試しください。"),
    "Profile saved." to listOf("Profile saved.", "Wasifu umehifadhiwa.", "Profil enregistré.", "تم حفظ الملف الشخصي.", "Perfil guardado.", "Perfil guardado.", "个人资料已保存。", "個人檔案已儲存。", "프로필을 저장했습니다.", "プロフィールを保存しました。"),
    "That username couldn't be saved. Try another one." to listOf("That username couldn't be saved. Try another one.", "Jina hilo la mtumiaji halikuweza kuhifadhiwa. Jaribu jingine.", "Impossible d’enregistrer ce nom d’utilisateur. Essayez-en un autre.", "تعذر حفظ اسم المستخدم هذا. جرّب اسمًا آخر.", "Não foi possível guardar esse nome de utilizador. Tenta outro.", "No se pudo guardar ese nombre de usuario. Prueba con otro.", "无法保存该用户名。请尝试其他用户名。", "無法儲存此使用者名稱。請嘗試其他名稱。", "해당 사용자 이름을 저장할 수 없습니다. 다른 이름을 시도하세요.", "そのユーザー名を保存できませんでした。別の名前をお試しください。"),
    "Username setup failed. Check your connection and try again." to listOf("Username setup failed. Check your connection and try again.", "Kuweka jina la mtumiaji kumeshindikana. Angalia muunganisho kisha ujaribu tena.", "Échec de la configuration du nom d’utilisateur. Vérifiez votre connexion et réessayez.", "تعذر إعداد اسم المستخدم. تحقق من اتصالك وحاول مرة أخرى.", "Falha ao definir o nome de utilizador. Verifica a ligação e tenta novamente.", "No se pudo configurar el nombre de usuario. Comprueba la conexión e inténtalo de nuevo.", "用户名设置失败。请检查网络连接后重试。", "使用者名稱設定失敗。請檢查網路連線後再試一次。", "사용자 이름 설정에 실패했습니다. 연결을 확인하고 다시 시도하세요.", "ユーザー名を設定できませんでした。接続を確認して、もう一度お試しください。"),
    "Calling" to listOf("Calling", "Inapiga", "Appel en cours", "جارٍ الاتصال", "A chamar", "Llamando", "正在呼叫", "正在撥打", "전화 거는 중", "発信中"),
    "Connecting" to listOf("Connecting", "Inaunganisha", "Connexion…", "جارٍ الاتصال", "A ligar…", "Conectando…", "正在连接", "正在連線", "연결 중", "接続中")
)

private fun appTextCommonPart8(): Map<String, List<String>> = mapOf(
    "Connected" to listOf("Connected", "Imeunganishwa", "Connecté", "متصل", "Ligado", "Conectado", "已连接", "已連線", "연결됨", "接続済み"),
    "Reconnecting" to listOf("Reconnecting", "Inaunganisha tena", "Reconnexion…", "جارٍ إعادة الاتصال", "A restabelecer ligação…", "Reconectando…", "正在重新连接", "正在重新連線", "다시 연결 중", "再接続中"),
    "Choose your username" to listOf("Choose your username", "Chagua jina lako la mtumiaji", "Choisissez votre nom d’utilisateur", "اختر اسم المستخدم", "Escolhe o teu nome de utilizador", "Elige tu nombre de usuario", "选择你的用户名", "選擇你的使用者名稱", "사용자 이름 선택", "ユーザー名を選択"),
    "Your username is required before you can use HangOwler. Use 3–24 letters, numbers or underscores. Your email stays private." to listOf("Your username is required before you can use HangOwler. Use 3–24 letters, numbers or underscores. Your email stays private.", "Unahitaji jina la mtumiaji kabla ya kutumia HangOwler. Tumia herufi, nambari au alama ya chini 3–24. Barua pepe yako ni ya faragha.", "Un nom d’utilisateur est obligatoire pour utiliser HangOwler. Utilisez 3 à 24 lettres, chiffres ou traits de soulignement. Votre e-mail reste privé.", "اسم المستخدم مطلوب قبل استخدام HangOwler. استخدم من 3 إلى 24 حرفًا أو رقمًا أو شرطة سفلية. بريدك الإلكتروني خاص.", "É obrigatório escolher um nome de utilizador antes de usar o HangOwler. Usa 3 a 24 letras, números ou underscores. O teu e-mail é privado.", "Debes elegir un nombre de usuario para usar HangOwler. Usa entre 3 y 24 letras, números o guiones bajos. Tu correo es privado.", "使用 HangOwler 前必须设置用户名。请使用 3–24 个字母、数字或下划线。你的邮箱是私密的。", "使用 HangOwler 前必須設定使用者名稱。請使用 3–24 個字母、數字或底線。你的電子郵件是私密的。", "HangOwler를 사용하려면 사용자 이름이 필요합니다. 영문자, 숫자 또는 밑줄을 3~24자로 사용하세요. 이메일은 비공개입니다.", "HangOwlerを利用するにはユーザー名が必要です。英字、数字、アンダースコアを3〜24文字で入力してください。メールアドレスは非公開です。"),
    "Could not get a current location. Check that Location is enabled and try again." to listOf("Could not get a current location. Check that Location is enabled and try again.", "Haikuweza kupata eneo la sasa. Hakikisha huduma ya Mahali imewashwa kisha ujaribu tena.", "Impossible d’obtenir votre position actuelle. Vérifiez que la localisation est activée et réessayez.", "تعذر تحديد موقعك الحالي. تحقق من تفعيل الموقع وحاول مرة أخرى.", "Não foi possível obter a localização atual. Confirma se a localização está ativada e tenta novamente.", "No se pudo obtener la ubicación actual. Comprueba que la ubicación esté activada e inténtalo de nuevo.", "无法获取当前位置。请检查是否已开启定位服务，然后重试。", "無法取得目前位置。請確認定位功能已開啟，然後再試一次。", "현재 위치를 가져오지 못했습니다. 위치 서비스가 켜져 있는지 확인하고 다시 시도하세요.", "現在地を取得できませんでした。位置情報が有効か確認して、もう一度お試しください。"),
    "Your location is shared for up to 60 minutes." to listOf("Your location is shared for up to 60 minutes.", "Eneo lako limeshirikiwa kwa hadi dakika 60.", "Votre position est partagée pendant 60 minutes maximum.", "تمت مشاركة موقعك لمدة تصل إلى 60 دقيقة.", "A tua localização é partilhada por até 60 minutos.", "Tu ubicación se comparte durante un máximo de 60 minutos.", "你的位置最多共享 60 分钟。", "你的位置最多分享 60 分鐘。", "현재 위치가 최대 60분 동안 공유됩니다.", "現在地は最大60分間共有されます。"),
    "Location permission was declined. No location was shared." to listOf("Location permission was declined. No location was shared.", "Ruhusa ya eneo imekataliwa. Hakuna eneo lililoshirikiwa.", "L’autorisation de localisation a été refusée. Aucune position n’a été partagée.", "تم رفض إذن الموقع. لم تتم مشاركة أي موقع.", "A permissão de localização foi recusada. Nenhuma localização foi partilhada.", "Se rechazó el permiso de ubicación. No se compartió ninguna ubicación.", "定位权限已被拒绝。未共享任何位置。", "定位權限遭到拒絕。未分享任何位置。", "위치 권한이 거부되었습니다. 위치가 공유되지 않았습니다.", "位置情報の許可が拒否されました。位置情報は共有されていません。"),
    "Request sent. Wait for at least one recipient to approve before sharing." to listOf("Request sent. Wait for at least one recipient to approve before sharing.", "Ombi limetumwa. Subiri angalau mpokeaji mmoja aidhinishe kabla ya kushiriki eneo.", "Demande envoyée. Attendez qu’au moins un destinataire l’approuve avant de partager votre position.", "تم إرسال الطلب. انتظر موافقة مستلم واحد على الأقل قبل مشاركة الموقع.", "Pedido enviado. Aguarda que pelo menos um destinatário aprove antes de partilhares a localização.", "Solicitud enviada. Espera a que al menos un destinatario la apruebe antes de compartir la ubicación.", "请求已发送。请等待至少一位接收者批准后再共享位置。", "已送出請求。請至少等待一位接收者核准後再分享位置。", "요청을 보냈습니다. 위치를 공유하기 전에 수신자 한 명 이상이 승인할 때까지 기다리세요.", "リクエストを送信しました。位置情報を共有する前に、少なくとも1人の受信者が承認するまでお待ちください。"),
    "Request declined." to listOf("Request declined.", "Ombi limekataliwa.", "Demande refusée.", "تم رفض الطلب.", "Pedido recusado.", "Solicitud rechazada.", "请求已拒绝。", "請求已拒絕。", "요청이 거부되었습니다.", "リクエストは拒否されました。"),
    "Approved. Their location will appear here if they choose to share." to listOf("Approved. Their location will appear here if they choose to share.", "Imeidhinishwa. Eneo lao litaonekana hapa wakichagua kulishiriki.", "Approuvé. Sa position apparaîtra ici si cette personne choisit de la partager.", "تمت الموافقة. سيظهر موقعهم هنا إذا اختاروا مشاركته.", "Aprovado. A localização dessa pessoa aparecerá aqui se ela optar por partilhá-la.", "Aprobado. Su ubicación aparecerá aquí si decide compartirla.", "已批准。如果对方选择共享，位置将显示在这里。", "已核准。如果對方選擇分享，位置就會顯示在這裡。", "승인되었습니다. 상대방이 공유하기로 선택하면 위치가 여기에 표시됩니다.", "承認されました。相手が共有を選択すると、ここに位置情報が表示されます。"),
    "Location sharing stopped." to listOf("Location sharing stopped.", "Kushiriki eneo kumesimamishwa.", "Le partage de position a été arrêté.", "تم إيقاف مشاركة الموقع.", "A partilha de localização foi interrompida.", "Se detuvo el uso compartido de la ubicación.", "位置共享已停止。", "位置分享已停止。", "위치 공유가 중지되었습니다.", "位置情報の共有を停止しました。"),
    "Couldn't follow this channel. Check your connection and try again." to listOf("Couldn't follow this channel. Check your connection and try again.", "Imeshindikana kufuata chaneli hii. Angalia muunganisho kisha ujaribu tena.", "Impossible de suivre cette chaîne. Vérifiez votre connexion et réessayez.", "تعذرت متابعة هذه القناة. تحقق من اتصالك وحاول مرة أخرى.", "Não foi possível seguir este canal. Verifica a ligação e tenta novamente.", "No se pudo seguir este canal. Comprueba tu conexión e inténtalo de nuevo.", "无法关注此频道。请检查网络连接后重试。", "無法追蹤此頻道。請檢查網路連線後再試一次。", "이 채널을 팔로우하지 못했습니다. 연결을 확인하고 다시 시도하세요.", "このチャンネルをフォローできませんでした。接続を確認して、もう一度お試しください。"),
    "Couldn't leave this channel. Check your connection and try again." to listOf("Couldn't leave this channel. Check your connection and try again.", "Imeshindikana kuondoka kwenye chaneli hii. Angalia muunganisho kisha ujaribu tena.", "Impossible de quitter cette chaîne. Vérifiez votre connexion et réessayez.", "تعذر مغادرة هذه القناة. تحقق من اتصالك وحاول مرة أخرى.", "Não foi possível sair deste canal. Verifica a ligação e tenta novamente.", "No se pudo salir de este canal. Comprueba tu conexión e inténtalo de nuevo.", "无法退出此频道。请检查网络连接后重试。", "無法離開此頻道。請檢查網路連線後再試一次。", "이 채널에서 나가지 못했습니다. 연결을 확인하고 다시 시도하세요.", "このチャンネルから退出できませんでした。接続を確認して、もう一度お試しください。"),
    "Couldn't send the channel invitation. Try again." to listOf("Couldn't send the channel invitation. Try again.", "Imeshindikana kutuma mwaliko wa chaneli. Jaribu tena.", "Impossible d’envoyer l’invitation à la chaîne. Réessayez.", "تعذر إرسال دعوة القناة. حاول مرة أخرى.", "Não foi possível enviar o convite do canal. Tenta novamente.", "No se pudo enviar la invitación al canal. Inténtalo de nuevo.", "无法发送频道邀请。请重试。", "無法傳送頻道邀請。請再試一次。", "채널 초대를 보내지 못했습니다. 다시 시도하세요.", "チャンネルへの招待を送信できませんでした。もう一度お試しください。"),
    "Post was published, but the feed couldn't refresh." to listOf("Post was published, but the feed couldn't refresh.", "Chapisho limechapishwa, lakini mpasho haukuweza kuonyeshwa upya.", "La publication a été publiée, mais le fil n’a pas pu être actualisé.", "تم نشر المنشور، لكن تعذر تحديث الخلاصة.", "A publicação foi publicada, mas não foi possível atualizar o feed.", "La publicación se publicó, pero no se pudo actualizar el feed.", "帖子已发布，但无法刷新动态。", "貼文已發布，但無法重新整理動態。", "게시물이 게시되었지만 피드를 새로 고치지 못했습니다.", "投稿は公開されましたが、フィードを更新できませんでした。"),
    "Couldn't publish the post. Check your connection and try again." to listOf("Couldn't publish the post. Check your connection and try again.", "Imeshindikana kuchapisha chapisho. Angalia muunganisho kisha ujaribu tena.", "Impossible de publier la publication. Vérifiez votre connexion et réessayez.", "تعذر نشر المنشور. تحقق من اتصالك وحاول مرة أخرى.", "Não foi possível publicar a mensagem. Verifica a ligação e tenta novamente.", "No se pudo publicar la publicación. Comprueba tu conexión e inténtalo de nuevo.", "无法发布帖子。请检查网络连接后重试。", "無法發布貼文。請檢查網路連線後再試一次。", "게시물을 게시하지 못했습니다. 연결을 확인하고 다시 시도하세요.", "投稿を公開できませんでした。接続を確認して、もう一度お試しください。"),
    "This user couldn't be unblocked." to listOf("This user couldn't be unblocked.", "Mtumiaji huyu hakuweza kuondolewa kwenye orodha ya waliozuiwa.", "Impossible de débloquer cet utilisateur.", "تعذر إلغاء حظر هذا المستخدم.", "Não foi possível desbloquear este utilizador.", "No se pudo desbloquear a este usuario.", "无法取消屏蔽此用户。", "無法解除封鎖此使用者。", "이 사용자의 차단을 해제하지 못했습니다.", "このユーザーのブロックを解除できませんでした。"),
    "Couldn't create the group. Check your connection and try again." to listOf("Couldn't create the group. Check your connection and try again.", "Imeshindikana kuunda kikundi. Angalia muunganisho kisha ujaribu tena.", "Impossible de créer le groupe. Vérifiez votre connexion et réessayez.", "تعذر إنشاء المجموعة. تحقق من اتصالك وحاول مرة أخرى.", "Não foi possível criar o grupo. Verifica a ligação e tenta novamente.", "No se pudo crear el grupo. Comprueba tu conexión e inténtalo de nuevo.", "无法创建群组。请检查网络连接后重试。", "無法建立群組。請檢查網路連線後再試一次。", "그룹을 만들지 못했습니다. 연결을 확인하고 다시 시도하세요.", "グループを作成できませんでした。接続を確認して、もう一度お試しください。"),
    "Couldn't invite this member. Try again." to listOf("Couldn't invite this member. Try again.", "Imeshindikana kumwalika mwanachama huyu. Jaribu tena.", "Impossible d’inviter ce membre. Réessayez.", "تعذرت دعوة هذا العضو. حاول مرة أخرى.", "Não foi possível convidar este membro. Tenta novamente.", "No se pudo invitar a este miembro. Inténtalo de nuevo.", "无法邀请此成员。请重试。", "無法邀請此成員。請再試一次。", "이 회원을 초대하지 못했습니다. 다시 시도하세요.", "このメンバーを招待できませんでした。もう一度お試しください。"),
    "Getting things ready" to listOf("Getting things ready", "Tunaandaa kila kitu", "Préparation en cours", "جارٍ تجهيز كل شيء", "A preparar tudo", "Preparando todo", "正在准备", "正在準備", "준비 중", "準備しています"),
    "Connecting securely to your account…" to listOf("Connecting securely to your account…", "Inaunganisha akaunti yako kwa usalama…", "Connexion sécurisée à votre compte…", "جارٍ الاتصال بحسابك بأمان…", "A ligar à tua conta em segurança…", "Conectando de forma segura a tu cuenta…", "正在安全连接到账户…", "正在安全連線至你的帳戶…", "계정에 안전하게 연결하는 중…", "アカウントに安全に接続しています…"),
    "Waiting for a connection. The upload continues when you are back online." to listOf("Waiting for a connection. The upload continues when you are back online.", "Inasubiri muunganisho. Upakiaji utaendelea ukirudi mtandaoni.", "En attente de connexion. L’envoi reprendra dès que vous serez en ligne.", "في انتظار الاتصال. سيستمر الرفع عند عودتك للاتصال.", "A aguardar ligação. O envio continua quando voltar a estar online.", "Esperando conexión. La subida continuará cuando vuelvas a estar en línea.", "正在等待网络连接。恢复联网后将继续上传。", "正在等待網路連線。恢復連線後將繼續上傳。", "연결을 기다리는 중입니다. 온라인으로 돌아오면 업로드가 계속됩니다.", "接続を待っています。オンラインに戻るとアップロードを再開します。"),
    "Continue in background" to listOf("Continue in background", "Endelea chinichini", "Continuer en arrière-plan", "المتابعة في الخلفية", "Continuar em segundo plano", "Continuar en segundo plano", "在后台继续", "在背景繼續", "백그라운드에서 계속", "バックグラウンドで続行"),
    "Write a message first to schedule it" to listOf("Write a message first to schedule it", "Andika ujumbe kwanza ili uupange", "Écrivez d’abord un message pour le programmer", "اكتب رسالة أولاً لجدولتها", "Escreve primeiro uma mensagem para a agendar", "Escribe primero un mensaje para programarlo", "先写一条消息再定时发送", "請先輸入訊息再排程", "먼저 메시지를 작성하면 예약할 수 있습니다", "先にメッセージを入力するとスケジュールできます"),
    "Send at a time you choose" to listOf("Send at a time you choose", "Tuma kwa wakati unaochagua", "Envoyer à l’heure de votre choix", "أرسل في الوقت الذي تختاره", "Enviar à hora que escolheres", "Enviar a la hora que elijas", "在你选择的时间发送", "在您選擇的時間傳送", "원하는 시간에 보내기", "選んだ時間に送信"),
    "Open attachment" to listOf("Open attachment", "Fungua kiambatisho", "Ouvrir la pièce jointe", "فتح المرفق", "Abrir anexo", "Abrir adjunto", "打开附件", "開啟附件", "첨부 파일 열기", "添付ファイルを開く"),
    "Tap to load picture" to listOf("Tap to load picture", "Gusa kupakia picha", "Touchez pour charger l’image", "اضغط لتحميل الصورة", "Toque para carregar a imagem", "Toca para cargar la imagen", "点按加载图片", "點按載入圖片", "탭하여 사진 불러오기", "タップして画像を読み込む"),
    "Filters" to listOf("Filters", "Vichujio", "Filtres", "عوامل التصفية", "Filtros", "Filtros", "筛选", "篩選", "필터", "フィルター"),
    "Couldn’t load your account" to listOf("Couldn’t load your account", "Imeshindwa kupakia akaunti yako", "Impossible de charger votre compte", "تعذر تحميل حسابك", "Não foi possível carregar a tua conta", "No se pudo cargar tu cuenta", "无法加载你的账户", "無法載入你的帳戶", "계정을 불러오지 못했습니다", "アカウントを読み込めませんでした"),
    "Check your connection and try again." to listOf("Check your connection and try again.", "Angalia muunganisho wako kisha ujaribu tena.", "Vérifiez votre connexion et réessayez.", "تحقق من اتصالك وحاول مرة أخرى.", "Verifica a ligação e tenta novamente.", "Comprueba tu conexión e inténtalo de nuevo.", "请检查网络连接后重试。", "請檢查網路連線後再試一次。", "연결을 확인하고 다시 시도하세요.", "接続を確認して、もう一度お試しください。"),
    "Account unavailable" to listOf("Account unavailable", "Akaunti haipatikani", "Compte indisponible", "الحساب غير متاح", "Conta indisponível", "Cuenta no disponible", "账户不可用", "帳戶無法使用", "계정을 사용할 수 없습니다", "アカウントを利用できません"),
    "Loading conversations" to listOf("Loading conversations", "Inapakia mazungumzo", "Chargement des conversations", "جارٍ تحميل المحادثات", "A carregar conversas", "Cargando conversaciones", "正在加载聊天", "正在載入聊天", "대화를 불러오는 중", "会話を読み込んでいます"),
    "Your account is connected. Getting your chats…" to listOf("Your account is connected. Getting your chats…", "Akaunti yako imeunganishwa. Inatafuta mazungumzo yako…", "Votre compte est connecté. Récupération des conversations…", "تم الاتصال بحسابك. جارٍ جلب محادثاتك…", "A tua conta está ligada. A obter as conversas…", "Tu cuenta está conectada. Cargando tus chats…", "账户已连接。正在获取聊天…", "帳戶已連線。正在取得聊天…", "계정이 연결되었습니다. 대화를 가져오는 중…", "アカウントに接続しました。チャットを取得しています…"),
    "Chats aren’t ready" to listOf("Chats aren’t ready", "Mazungumzo hayako tayari", "Les discussions ne sont pas prêtes", "المحادثات غير جاهزة", "As conversas ainda não estão prontas", "Los chats aún no están listos", "聊天尚未准备好", "聊天尚未就緒", "대화가 아직 준비되지 않았습니다", "チャットの準備ができていません"),
    "We couldn’t retrieve your conversations." to listOf("We couldn’t retrieve your conversations.", "Hatukuweza kupata mazungumzo yako.", "Nous n’avons pas pu récupérer vos conversations.", "تعذر استرداد محادثاتك.", "Não foi possível obter as tuas conversas.", "No pudimos recuperar tus conversaciones.", "无法获取你的聊天记录。", "無法取得你的聊天內容。", "대화를 가져오지 못했습니다.", "会話を取得できませんでした。"),
    "Chats unavailable" to listOf("Chats unavailable", "Mazungumzo hayapatikani", "Discussions indisponibles", "المحادثات غير متاحة", "Conversas indisponíveis", "Chats no disponibles", "聊天不可用", "聊天無法使用", "대화를 사용할 수 없습니다", "チャットを利用できません"),
    "Channels couldn’t load" to listOf("Channels couldn’t load", "Chaneli hazikuweza kupakiwa", "Impossible de charger les chaînes", "تعذر تحميل القنوات", "Não foi possível carregar os canais", "No se pudieron cargar los canales", "无法加载频道", "無法載入頻道", "채널을 불러오지 못했습니다", "チャンネルを読み込めませんでした"),
    "No channels yet" to listOf("No channels yet", "Bado hakuna chaneli", "Aucune chaîne pour le moment", "لا توجد قنوات بعد", "Ainda não há canais", "Aún no hay canales", "暂无频道", "尚無頻道", "아직 채널이 없습니다", "チャンネルはまだありません"),
    "Create a channel or check back later." to listOf("Create a channel or check back later.", "Unda chaneli au urudi baadaye.", "Créez une chaîne ou revenez plus tard.", "أنشئ قناة أو تحقق مرة أخرى لاحقًا.", "Cria um canal ou volta mais tarde.", "Crea un canal o vuelve más tarde.", "创建频道或稍后再来查看。", "建立頻道或稍後再回來查看。", "채널을 만들거나 나중에 다시 확인하세요.", "チャンネルを作成するか、後でもう一度確認してください。"),
    "Posts couldn’t load" to listOf("Posts couldn’t load", "Machapisho hayakuweza kupakiwa", "Impossible de charger les publications", "تعذر تحميل المنشورات", "Não foi possível carregar as publicações", "No se pudieron cargar las publicaciones", "无法加载帖子", "無法載入貼文", "게시물을 불러오지 못했습니다", "投稿を読み込めませんでした"),
    "No posts yet" to listOf("No posts yet", "Bado hakuna machapisho", "Aucune publication pour le moment", "لا توجد منشورات بعد", "Ainda não há publicações", "Aún no hay publicaciones", "暂无帖子", "尚無貼文", "아직 게시물이 없습니다", "投稿はまだありません"),
    "New channel posts will appear here." to listOf("New channel posts will appear here.", "Machapisho mapya ya chaneli yataonekana hapa.", "Les nouvelles publications de la chaîne apparaîtront ici.", "ستظهر منشورات القناة الجديدة هنا.", "As novas publicações do canal aparecerão aqui.", "Las nuevas publicaciones del canal aparecerán aquí.", "新的频道帖子会显示在这里。", "新的頻道貼文會顯示在這裡。", "새 채널 게시물이 여기에 표시됩니다.", "新しいチャンネル投稿がここに表示されます。")
)

private fun appTextCommonPart9(): Map<String, List<String>> = mapOf(
    "No calls yet" to listOf("No calls yet", "Bado hakuna simu", "Aucun appel pour le moment", "لا توجد مكالمات بعد", "Ainda não há chamadas", "Aún no hay llamadas", "暂无通话", "尚無通話", "아직 통화가 없습니다", "通話履歴はまだありません"),
    "Your call attempts will appear here on this device." to listOf("Your call attempts will appear here on this device.", "Majaribio yako ya kupiga simu yataonekana hapa kwenye kifaa hiki.", "Vos tentatives d’appel apparaîtront ici sur cet appareil.", "ستظهر محاولات الاتصال هنا على هذا الجهاز.", "As tuas tentativas de chamada aparecerão aqui neste dispositivo.", "Tus intentos de llamada aparecerán aquí en este dispositivo.", "你的通话尝试记录会显示在此设备上。", "你的通話嘗試紀錄會顯示在這部裝置上。", "통화 시도 기록이 이 기기에 표시됩니다.", "発信履歴はこの端末に表示されます。"),
    "It’s quiet in here" to listOf("It’s quiet in here", "Hakuna shughuli kwa sasa", "C’est calme ici", "لا توجد محادثات هنا", "Está tudo tranquilo por aqui", "Aquí todo está tranquilo", "这里还很安静", "這裡還很安靜", "아직 조용하네요", "ここにはまだ何もありません"),
    "Your conversations will show up here. Find someone in Contacts to start a chat." to listOf("Your conversations will show up here. Find someone in Contacts to start a chat.", "Mazungumzo yako yataonekana hapa. Tafuta mtu kwenye Mawasiliano ili kuanza gumzo.", "Vos conversations apparaîtront ici. Trouvez quelqu’un dans Contacts pour commencer à discuter.", "ستظهر محادثاتك هنا. ابحث عن شخص في جهات الاتصال لبدء محادثة.", "As tuas conversas aparecerão aqui. Encontra alguém nos Contactos para começar a conversar.", "Tus conversaciones aparecerán aquí. Busca a alguien en Contactos para iniciar un chat.", "你的聊天会显示在这里。前往联系人查找用户并开始聊天。", "你的聊天會顯示在這裡。前往聯絡人尋找對象並開始聊天。", "대화가 여기에 표시됩니다. 연락처에서 사람을 찾아 채팅을 시작하세요.", "会話はここに表示されます。連絡先から相手を探してチャットを始めましょう。"),
    "Loading your profile" to listOf("Loading your profile", "Inapakia wasifu wako", "Chargement de votre profil", "جارٍ تحميل ملفك الشخصي", "A carregar o teu perfil", "Cargando tu perfil", "正在加载个人资料", "正在載入個人資料", "프로필을 불러오는 중", "プロフィールを読み込んでいます"),
    "Fetching your account details…" to listOf("Fetching your account details…", "Inapata taarifa za akaunti yako…", "Récupération des informations de votre compte…", "جارٍ جلب تفاصيل حسابك…", "A obter os dados da tua conta…", "Obteniendo los datos de tu cuenta…", "正在获取账户资料…", "正在取得帳戶資料…", "계정 정보를 가져오는 중…", "アカウント情報を取得しています…"),
    "Profile unavailable" to listOf("Profile unavailable", "Wasifu haupatikani", "Profil indisponible", "الملف الشخصي غير متاح", "Perfil indisponível", "Perfil no disponible", "个人资料不可用", "個人資料無法使用", "프로필을 사용할 수 없습니다", "プロフィールを利用できません"),
    "Sign in to view your profile." to listOf("Sign in to view your profile.", "Ingia ili kuona wasifu wako.", "Connectez-vous pour voir votre profil.", "سجّل الدخول لعرض ملفك الشخصي.", "Inicia sessão para veres o teu perfil.", "Inicia sesión para ver tu perfil.", "登录以查看个人资料。", "登入以查看你的個人資料。", "프로필을 보려면 로그인하세요.", "プロフィールを表示するにはログインしてください。"),
    "Call permission was declined. Allow microphone and camera for video calls in Android settings to call." to listOf("Call permission was declined. Allow microphone and camera for video calls in Android settings to call.", "Ruhusa ya simu imekataliwa. Ruhusu maikrofoni na kamera kwa simu za video kwenye mipangilio ya Android.", "Autorisation d’appel refusée. Autorisez le microphone et la caméra pour les appels vidéo dans les paramètres Android.", "تم رفض إذن الاتصال. اسمح باستخدام الميكروفون والكاميرا لمكالمات الفيديو من إعدادات Android.", "A permissão de chamada foi recusada. Permite o microfone e a câmara para videochamadas nas definições do Android.", "Se rechazó el permiso de llamada. Permite el micrófono y la cámara para videollamadas en los ajustes de Android.", "通话权限已被拒绝。请在 Android 设置中允许麦克风和摄像头，以进行视频通话。", "通話權限遭到拒絕。請在 Android 設定中允許麥克風和相機，以進行視訊通話。", "통화 권한이 거부되었습니다. 영상 통화를 하려면 Android 설정에서 마이크와 카메라를 허용하세요.", "通話の権限が拒否されました。ビデオ通話を行うには、Androidの設定でマイクとカメラを許可してください。"),
    "The other participant couldn't be identified, so calling is unavailable." to listOf("The other participant couldn’t be identified, so calling is unavailable.", "Haikuwezekana kumtambua mshiriki mwingine, kwa hivyo simu haipatikani.", "Impossible d’identifier l’autre participant ; les appels sont indisponibles.", "تعذر تحديد هوية المشارك الآخر، لذا الاتصال غير متاح.", "Não foi possível identificar o outro participante; as chamadas não estão disponíveis.", "No se pudo identificar al otro participante, por lo que las llamadas no están disponibles.", "无法识别另一位参与者，因此无法通话。", "無法識別另一位參與者，因此無法通話。", "다른 참가자를 확인할 수 없어 통화를 사용할 수 없습니다.", "相手の参加者を確認できないため、通話を利用できません。"),
    "This conversation is no longer available. Refresh your chats and try again." to listOf("This conversation is no longer available. Refresh your chats and try again.", "Mazungumzo haya hayapatikani tena. Onyesha upya mazungumzo yako kisha ujaribu tena.", "Cette conversation n’est plus disponible. Actualisez vos discussions et réessayez.", "لم تعد هذه المحادثة متاحة. حدّث محادثاتك وحاول مرة أخرى.", "Esta conversa já não está disponível. Atualiza as conversas e tenta novamente.", "Esta conversación ya no está disponible. Actualiza tus chats e inténtalo de nuevo.", "此聊天已不可用。请刷新聊天列表后重试。", "此聊天已無法使用。請重新整理聊天列表後再試一次。", "이 대화를 더 이상 사용할 수 없습니다. 채팅을 새로고침하고 다시 시도하세요.", "この会話は利用できなくなりました。チャットを更新して、もう一度お試しください。"),
    "Call details couldn't load." to listOf("Call details couldn’t load.", "Maelezo ya simu hayakuweza kupakiwa.", "Impossible de charger les détails de l’appel.", "تعذر تحميل تفاصيل المكالمة.", "Não foi possível carregar os detalhes da chamada.", "No se pudieron cargar los detalles de la llamada.", "无法加载通话详情。", "無法載入通話詳細資料。", "통화 세부정보를 불러오지 못했습니다.", "通話の詳細を読み込めませんでした。"),
    "This file type could not be identified." to listOf("This file type could not be identified.", "Aina ya faili hii haikuweza kutambuliwa.", "Impossible d’identifier ce type de fichier.", "تعذر تحديد نوع هذا الملف.", "Não foi possível identificar este tipo de ficheiro.", "No se pudo identificar este tipo de archivo.", "无法识别此文件类型。", "無法識別此檔案類型。", "파일 형식을 확인할 수 없습니다.", "このファイル形式を識別できませんでした。"),
    "Choose a JPG, PNG, GIF, WebP, MP4, WebM, PDF or text file." to listOf("Choose a JPG, PNG, GIF, WebP, MP4, WebM, PDF or text file.", "Chagua faili la JPG, PNG, GIF, WebP, MP4, WebM, PDF au maandishi.", "Choisissez un fichier JPG, PNG, GIF, WebP, MP4, WebM, PDF ou texte.", "اختر ملف JPG أو PNG أو GIF أو WebP أو MP4 أو WebM أو PDF أو ملفًا نصيًا.", "Escolhe um ficheiro JPG, PNG, GIF, WebP, MP4, WebM, PDF ou de texto.", "Elige un archivo JPG, PNG, GIF, WebP, MP4, WebM, PDF o de texto.", "请选择 JPG、PNG、GIF、WebP、MP4、WebM、PDF 或文本文件。", "請選擇 JPG、PNG、GIF、WebP、MP4、WebM、PDF 或文字檔。", "JPG, PNG, GIF, WebP, MP4, WebM, PDF 또는 텍스트 파일을 선택하세요.", "JPG、PNG、GIF、WebP、MP4、WebM、PDF、またはテキストファイルを選択してください。"),
    "Emoji picker" to listOf("Emoji picker", "Kichagua emoji", "Sélecteur d’émojis", "منتقي الرموز التعبيرية", "Seletor de emojis", "Selector de emojis", "表情选择器", "表情選擇器", "이모지 선택기", "絵文字ピッカー"),
    "Frequently used" to listOf("Frequently used", "Zinazotumika mara nyingi", "Fréquemment utilisés", "المستخدمة مؤخرًا", "Usados frequentemente", "Usados con frecuencia", "常用", "常用", "자주 사용", "よく使う"),
    "Photos and videos" to listOf("Photos and videos", "Picha na video", "Photos et vidéos", "الصور ومقاطع الفيديو", "Fotografias e vídeos", "Fotos y vídeos", "照片和视频", "照片和影片", "사진 및 동영상", "写真と動画"),
    "Add to your message" to listOf("Add to your message", "Ongeza kwenye ujumbe wako", "Ajouter à votre message", "أضف إلى رسالتك", "Adicionar à mensagem", "Añadir a tu mensaje", "添加到消息", "加入訊息", "메시지에 추가", "メッセージに追加"),
    "Choose what you want to share" to listOf("Choose what you want to share", "Chagua unachotaka kushiriki", "Choisissez ce que vous souhaitez partager", "اختر ما تريد مشاركته", "Escolhe o que queres partilhar", "Elige lo que quieres compartir", "选择要分享的内容", "選擇要分享的內容", "공유할 항목을 선택하세요", "共有する内容を選択"),
    "Share images and video clips" to listOf("Share images and video clips", "Shiriki picha na video", "Partagez des images et des vidéos", "شارك الصور ومقاطع الفيديو", "Partilha imagens e vídeos", "Comparte imágenes y vídeos", "分享图片和视频片段", "分享圖片和影片", "이미지와 동영상 공유", "画像や動画を共有"),
    "Choose a document or other file" to listOf("Choose a document or other file", "Chagua hati au faili jingine", "Choisissez un document ou un autre fichier", "اختر مستندًا أو ملفًا آخر", "Escolhe um documento ou outro ficheiro", "Elige un documento u otro archivo", "选择文档或其他文件", "選擇文件或其他檔案", "문서 또는 다른 파일 선택", "ドキュメントまたはその他のファイルを選択"),
    "Files and documents" to listOf("Files and documents", "Faili na nyaraka", "Fichiers et documents", "الملفات والمستندات", "Ficheiros e documentos", "Archivos y documentos", "文件和文档", "檔案與文件", "파일 및 문서", "ファイルとドキュメント"),
    "Attachments must be 1 MB or smaller." to listOf("Attachments must be 1 MB or smaller.", "Viambatisho lazima viwe na ukubwa wa MB 1 au chini.", "Les pièces jointes doivent faire 1 Mo maximum.", "يجب ألا يتجاوز حجم المرفقات 1 ميغابايت.", "Os anexos têm de ter 1 MB ou menos.", "Los archivos adjuntos deben ocupar 1 MB o menos.", "附件大小必须不超过 1 MB。", "附件大小必須為 1 MB 或以下。", "첨부 파일은 1MB 이하여야 합니다.", "添付ファイルは1 MB以下である必要があります。"),
    "Could not open this file." to listOf("Could not open this file.", "Faili hili halikuweza kufunguliwa.", "Impossible d’ouvrir ce fichier.", "تعذر فتح هذا الملف.", "Não foi possível abrir este ficheiro.", "No se pudo abrir este archivo.", "无法打开此文件。", "無法開啟此檔案。", "이 파일을 열 수 없습니다.", "このファイルを開けませんでした。"),
    "Could not attach this file." to listOf("Could not attach this file.", "Faili hili halikuweza kuambatishwa.", "Impossible de joindre ce fichier.", "تعذر إرفاق هذا الملف.", "Não foi possível anexar este ficheiro.", "No se pudo adjuntar este archivo.", "无法附加此文件。", "無法附加此檔案。", "이 파일을 첨부할 수 없습니다.", "このファイルを添付できませんでした。"),
    "Disappearing messages updated:" to listOf("Disappearing messages updated:", "Mipangilio ya ujumbe unaopotea imesasishwa:", "Les messages éphémères ont été mis à jour :", "تم تحديث إعدادات الرسائل المختفية:", "As mensagens temporárias foram atualizadas:", "Se actualizó la configuración de mensajes temporales:", "阅后即焚消息设置已更新：", "自動消失訊息設定已更新：", "사라지는 메시지 설정이 업데이트되었습니다:", "消えるメッセージの設定を更新しました："),
    "Message action failed. Try again." to listOf("Message action failed. Try again.", "Kitendo cha ujumbe kimeshindwa. Jaribu tena.", "L’action sur le message a échoué. Réessayez.", "تعذر تنفيذ الإجراء على الرسالة. حاول مرة أخرى.", "A ação da mensagem falhou. Tenta novamente.", "La acción del mensaje ha fallado. Inténtalo de nuevo.", "消息操作失败。请重试。", "訊息操作失敗。請再試一次。", "메시지 작업에 실패했습니다. 다시 시도하세요.", "メッセージ操作に失敗しました。もう一度お試しください。"),
    "Mark as read failed. Try again." to listOf("Mark as read failed. Try again.", "Imeshindikana kuweka alama kuwa imesomwa. Jaribu tena.", "Impossible de marquer comme lu. Réessayez.", "تعذر تحديد الرسالة كمقروءة. حاول مرة أخرى.", "Não foi possível marcar como lida. Tenta novamente.", "No se pudo marcar como leído. Inténtalo de nuevo.", "标记为已读失败。请重试。", "標示為已讀失敗。請再試一次。", "읽음으로 표시하지 못했습니다. 다시 시도하세요.", "既読にできませんでした。もう一度お試しください。"),
    "Clear read status failed. Try again." to listOf("Clear read status failed. Try again.", "Imeshindikana kuondoa hali ya kusomwa. Jaribu tena.", "Impossible d’effacer l’état de lecture. Réessayez.", "تعذر مسح حالة القراءة. حاول مرة أخرى.", "Não foi possível limpar o estado de leitura. Tenta novamente.", "No se pudo borrar el estado de lectura. Inténtalo de nuevo.", "清除已读状态失败。请重试。", "清除已讀狀態失敗。請再試一次。", "읽음 상태를 지우지 못했습니다. 다시 시도하세요.", "既読状態を解除できませんでした。もう一度お試しください。"),
    "Network request failed. Check your connection and try again." to listOf("Network request failed. Check your connection and try again.", "Ombi la mtandao limeshindwa. Angalia muunganisho wako kisha ujaribu tena.", "La requête réseau a échoué. Vérifiez votre connexion et réessayez.", "فشل طلب الشبكة. تحقق من اتصالك وحاول مرة أخرى.", "O pedido de rede falhou. Verifica a ligação e tenta novamente.", "La solicitud de red falló. Comprueba tu conexión e inténtalo de nuevo.", "网络请求失败。请检查网络连接后重试。", "網路要求失敗。請檢查連線後再試一次。", "네트워크 요청에 실패했습니다. 연결을 확인하고 다시 시도하세요.", "ネットワークリクエストに失敗しました。接続を確認して、もう一度お試しください。"),
    "Your session has expired. Sign in again." to listOf("Your session has expired. Sign in again.", "Kipindi chako cha kuingia kimeisha. Ingia tena.", "Votre session a expiré. Reconnectez-vous.", "انتهت صلاحية جلستك. سجّل الدخول مرة أخرى.", "A tua sessão expirou. Inicia sessão novamente.", "Tu sesión ha caducado. Vuelve a iniciar sesión.", "登录会话已过期。请重新登录。", "登入工作階段已逾期。請重新登入。", "세션이 만료되었습니다. 다시 로그인하세요.", "セッションの有効期限が切れました。もう一度ログインしてください。"),
    "You don’t have permission to do that." to listOf("You don’t have permission to do that.", "Huna ruhusa ya kufanya hivyo.", "Vous n’avez pas l’autorisation d’effectuer cette action.", "ليس لديك إذن لتنفيذ ذلك.", "Não tens permissão para fazer isso.", "No tienes permiso para hacer eso.", "你没有权限执行此操作。", "你沒有權限執行此操作。", "이 작업을 수행할 권한이 없습니다.", "この操作を行う権限がありません。"),
    "This item could not be found. Refresh and try again." to listOf("This item could not be found. Refresh and try again.", "Kipengee hiki hakikupatikana. Onyesha upya kisha ujaribu tena.", "Élément introuvable. Actualisez et réessayez.", "تعذر العثور على هذا العنصر. حدّث الصفحة وحاول مرة أخرى.", "Não foi possível encontrar este item. Atualiza e tenta novamente.", "No se encontró este elemento. Actualiza e inténtalo de nuevo.", "找不到此项目。请刷新后重试。", "找不到此項目。請重新整理後再試一次。", "항목을 찾을 수 없습니다. 새로고침한 후 다시 시도하세요.", "この項目が見つかりません。更新して、もう一度お試しください。"),
    "The service is temporarily unavailable. Try again shortly." to listOf("The service is temporarily unavailable. Try again shortly.", "Huduma haipatikani kwa muda. Jaribu tena baada ya muda mfupi.", "Le service est temporairement indisponible. Réessayez bientôt.", "الخدمة غير متاحة مؤقتًا. حاول مرة أخرى بعد قليل.", "O serviço está temporariamente indisponível. Tenta novamente em breve.", "El servicio no está disponible temporalmente. Inténtalo de nuevo en breve.", "服务暂时不可用。请稍后重试。", "服務暫時無法使用。請稍後再試一次。", "서비스를 일시적으로 사용할 수 없습니다. 잠시 후 다시 시도하세요.", "サービスは一時的に利用できません。しばらくしてからもう一度お試しください。"),
    "The request was rejected. Check your details and try again." to listOf("The request was rejected. Check your details and try again.", "Ombi limekataliwa. Angalia maelezo yako kisha ujaribu tena.", "La demande a été refusée. Vérifiez vos informations et réessayez.", "تم رفض الطلب. تحقق من بياناتك وحاول مرة أخرى.", "O pedido foi rejeitado. Verifica os teus dados e tenta novamente.", "La solicitud fue rechazada. Comprueba tus datos e inténtalo de nuevo.", "请求被拒绝。请检查填写的信息后重试。", "要求遭到拒絕。請檢查資料後再試一次。", "요청이 거부되었습니다. 입력한 정보를 확인하고 다시 시도하세요.", "リクエストが拒否されました。入力内容を確認して、もう一度お試しください。")
)

private fun appTextCommonPart10(): Map<String, List<String>> = mapOf(
    "Group report submitted." to listOf("Group report submitted.", "Ripoti ya kundi imetumwa.", "Le signalement du groupe a été envoyé.", "تم إرسال بلاغ المجموعة.", "A denúncia do grupo foi enviada.", "Se ha enviado el informe del grupo.", "群组举报已提交。", "群組檢舉已送出。", "그룹 신고가 제출되었습니다.", "グループの報告を送信しました。"),
    "Chat created, but its conversation ID was missing." to listOf("Chat created, but its conversation ID was missing.", "Mazungumzo yameundwa, lakini kitambulisho chake hakikupatikana.", "La discussion a été créée, mais son identifiant est introuvable.", "تم إنشاء المحادثة، لكن معرّفها غير موجود.", "A conversa foi criada, mas falta o respetivo identificador.", "Se creó el chat, pero falta su identificador.", "聊天已创建，但缺少会话 ID。", "聊天已建立，但缺少對話 ID。", "채팅이 생성되었지만 대화 ID가 없습니다.", "チャットは作成されましたが、会話IDがありません。"),
    "Group created, but its ID was missing." to listOf("Group created, but its ID was missing.", "Kundi limeundwa, lakini kitambulisho chake hakikupatikana.", "Le groupe a été créé, mais son identifiant est introuvable.", "تم إنشاء المجموعة، لكن معرّفها غير موجود.", "O grupo foi criado, mas falta o respetivo identificador.", "Se creó el grupo, pero falta su identificador.", "群组已创建，但缺少群组 ID。", "群組已建立，但缺少群組 ID。", "그룹이 생성되었지만 그룹 ID가 없습니다.", "グループは作成されましたが、グループIDがありません。"),
    "An account already exists with this email. Sign in instead." to listOf("An account already exists with this email. Sign in instead.", "Tayari kuna akaunti yenye barua pepe hii. Ingia badala yake.", "Un compte existe déjà avec cette adresse e-mail. Connectez-vous plutôt.", "يوجد حساب بالفعل بهذا البريد الإلكتروني. سجّل الدخول بدلًا من ذلك.", "Já existe uma conta com este e-mail. Inicia sessão.", "Ya existe una cuenta con este correo. Inicia sesión.", "此邮箱已注册账户。请直接登录。", "此電子郵件已有帳戶。請改為登入。", "이 이메일로 등록된 계정이 있습니다. 로그인하세요.", "このメールアドレスのアカウントは既に存在します。ログインしてください。"),
    "Choose a stronger password with at least 6 characters." to listOf("Choose a stronger password with at least 6 characters.", "Chagua nenosiri imara lenye angalau herufi 6.", "Choisissez un mot de passe plus robuste d’au moins 6 caractères.", "اختر كلمة مرور أقوى تتكون من 6 أحرف على الأقل.", "Escolhe uma palavra-passe mais forte com pelo menos 6 caracteres.", "Elige una contraseña más segura de al menos 6 caracteres.", "请设置至少包含 6 个字符的更强密码。", "請設定至少包含 6 個字元的更強密碼。", "6자 이상으로 더 강력한 비밀번호를 선택하세요.", "6文字以上のより強いパスワードを設定してください。"),
    "Email or password is incorrect. Check your details and try again." to listOf("Email or password is incorrect. Check your details and try again.", "Barua pepe au nenosiri si sahihi. Angalia taarifa zako kisha ujaribu tena.", "L’adresse e-mail ou le mot de passe est incorrect. Vérifiez vos informations et réessayez.", "البريد الإلكتروني أو كلمة المرور غير صحيحة. تحقق من بياناتك وحاول مرة أخرى.", "O e-mail ou a palavra-passe está incorreto. Verifica os dados e tenta novamente.", "El correo o la contraseña son incorrectos. Comprueba los datos e inténtalo de nuevo.", "邮箱或密码不正确。请检查信息后重试。", "電子郵件或密碼不正確。請檢查資料後再試一次。", "이메일 또는 비밀번호가 올바르지 않습니다. 정보를 확인하고 다시 시도하세요.", "メールアドレスまたはパスワードが正しくありません。入力内容を確認して、もう一度お試しください。"),
    "This account has been disabled. Contact support." to listOf("This account has been disabled. Contact support.", "Akaunti hii imezimwa. Wasiliana na usaidizi.", "Ce compte a été désactivé. Contactez l’assistance.", "تم تعطيل هذا الحساب. تواصل مع الدعم.", "Esta conta foi desativada. Contacta o suporte.", "Esta cuenta se ha inhabilitado. Contacta con soporte.", "此账户已停用。请联系支持团队。", "此帳戶已停用。請聯絡支援團隊。", "이 계정은 비활성화되었습니다. 지원팀에 문의하세요.", "このアカウントは無効になっています。サポートにお問い合わせください。"),
    "Too many attempts. Wait a little and try again." to listOf("Too many attempts. Wait a little and try again.", "Majaribio yamezidi. Subiri kidogo kisha ujaribu tena.", "Trop de tentatives. Patientez un peu et réessayez.", "محاولات كثيرة جدًا. انتظر قليلًا ثم حاول مرة أخرى.", "Demasiadas tentativas. Aguarda um pouco e tenta novamente.", "Demasiados intentos. Espera un poco e inténtalo de nuevo.", "尝试次数过多。请稍等片刻后重试。", "嘗試次數過多。請稍候再試一次。", "시도 횟수가 너무 많습니다. 잠시 기다린 후 다시 시도하세요.", "試行回数が多すぎます。しばらく待ってからもう一度お試しください。"),
    "Email and password sign-in is not enabled for this Firebase project." to listOf("Email and password sign-in is not enabled for this Firebase project.", "Kuingia kwa barua pepe na nenosiri hakujawashwa kwenye mradi huu wa Firebase.", "La connexion par e-mail et mot de passe n’est pas activée pour ce projet Firebase.", "تسجيل الدخول بالبريد الإلكتروني وكلمة المرور غير مفعّل في مشروع Firebase هذا.", "O início de sessão por e-mail e palavra-passe não está ativado neste projeto Firebase.", "El inicio de sesión con correo y contraseña no está habilitado en este proyecto de Firebase.", "此 Firebase 项目尚未启用邮箱和密码登录。", "此 Firebase 專案尚未啟用電子郵件與密碼登入。", "이 Firebase 프로젝트에서는 이메일 및 비밀번호 로그인이 사용 설정되어 있지 않습니다.", "この Firebase プロジェクトではメールアドレスとパスワードによるログインが有効になっていません。"),
    "Username or password is incorrect. Check your details and try again." to listOf("Username or password is incorrect. Check your details and try again.", "Jina la mtumiaji au nenosiri si sahihi. Angalia taarifa zako kisha ujaribu tena.", "Le nom d’utilisateur ou le mot de passe est incorrect. Vérifiez vos informations et réessayez.", "اسم المستخدم أو كلمة المرور غير صحيحة. تحقق من بياناتك وحاول مرة أخرى.", "O nome de utilizador ou a palavra-passe está incorreto. Verifica os dados e tenta novamente.", "El nombre de usuario o la contraseña son incorrectos. Comprueba los datos e inténtalo de nuevo.", "用户名或密码不正确。请检查信息后重试。", "使用者名稱或密碼不正確。請檢查資料後再試一次。", "사용자 이름 또는 비밀번호가 올바르지 않습니다. 정보를 확인하고 다시 시도하세요.", "ユーザー名またはパスワードが正しくありません。入力内容を確認して、もう一度お試しください。"),
    "This channel action couldn’t be completed. Try again." to listOf("This channel action couldn’t be completed. Try again.", "Kitendo hiki cha chaneli hakikuweza kukamilika. Jaribu tena.", "Cette action sur la chaîne n’a pas pu aboutir. Réessayez.", "تعذر إكمال هذا الإجراء في القناة. حاول مرة أخرى.", "Não foi possível concluir esta ação no canal. Tenta novamente.", "No se pudo completar esta acción del canal. Inténtalo de nuevo.", "无法完成此频道操作。请重试。", "無法完成此頻道操作。請再試一次。", "채널 작업을 완료하지 못했습니다. 다시 시도하세요.", "このチャンネル操作を完了できませんでした。もう一度お試しください。"),
    "Location sharing couldn’t be updated. Try again." to listOf("Location sharing couldn’t be updated. Try again.", "Mipangilio ya kushiriki eneo haikuweza kusasishwa. Jaribu tena.", "Le partage de position n’a pas pu être mis à jour. Réessayez.", "تعذر تحديث مشاركة الموقع. حاول مرة أخرى.", "Não foi possível atualizar a partilha de localização. Tenta novamente.", "No se pudo actualizar el uso compartido de la ubicación. Inténtalo de nuevo.", "无法更新位置共享。请重试。", "無法更新位置分享。請再試一次。", "위치 공유를 업데이트하지 못했습니다. 다시 시도하세요.", "位置情報の共有を更新できませんでした。もう一度お試しください。"),
    "Calls are unavailable right now. Try again later." to listOf("Calls are unavailable right now. Try again later.", "Simu hazipatikani kwa sasa. Jaribu tena baadaye.", "Les appels sont indisponibles pour le moment. Réessayez plus tard.", "المكالمات غير متاحة حاليًا. حاول مرة أخرى لاحقًا.", "As chamadas não estão disponíveis neste momento. Tenta novamente mais tarde.", "Las llamadas no están disponibles ahora. Inténtalo más tarde.", "目前无法使用通话功能。请稍后重试。", "目前無法使用通話功能。請稍後再試一次。", "현재 통화를 사용할 수 없습니다. 나중에 다시 시도하세요.", "現在、通話を利用できません。後でもう一度お試しください。"),
    "This action isn’t available right now. Check your details and try again." to listOf("This action isn’t available right now. Check your details and try again.", "Kitendo hiki hakipatikani kwa sasa. Angalia taarifa zako kisha ujaribu tena.", "Cette action n’est pas disponible pour le moment. Vérifiez vos informations et réessayez.", "هذا الإجراء غير متاح حاليًا. تحقق من بياناتك وحاول مرة أخرى.", "Esta ação não está disponível neste momento. Verifica os dados e tenta novamente.", "Esta acción no está disponible ahora. Comprueba los datos e inténtalo de nuevo.", "目前无法执行此操作。请检查信息后重试。", "目前無法執行此操作。請檢查資料後再試一次。", "현재 이 작업을 사용할 수 없습니다. 정보를 확인하고 다시 시도하세요.", "現在この操作は利用できません。入力内容を確認して、もう一度お試しください。"),
    "Download" to listOf("Download", "Pakua", "Télécharger", "تنزيل", "Baixar", "Descargar", "下载", "下載", "다운로드", "ダウンロード"),
    "HangOwler message" to listOf("HangOwler message", "Ujumbe wa HangOwler", "Message HangOwler", "رسالة HangOwler", "Mensagem HangOwler", "Mensaje de HangOwler", "HangOwler 消息", "HangOwler 訊息", "HangOwler 메시지", "HangOwler メッセージ"),
    "Uploading" to listOf("Uploading", "Inapakia", "Envoi en cours", "جارٍ الرفع", "Enviando", "Subiendo", "正在上传", "正在上傳", "업로드 중", "アップロード中"),
    "3–24 letters, numbers or underscores" to listOf("3–24 letters, numbers or underscores", "Herufi, nambari au mistari ya chini 3–24", "3 à 24 lettres, chiffres ou traits de soulignement", "من 3 إلى 24 حرفًا أو رقمًا أو شرطة سفلية", "3 a 24 letras, números ou sublinhados", "De 3 a 24 letras, números o guiones bajos", "3–24 个字母、数字或下划线", "3–24 個字母、數字或底線", "3~24자의 영문자, 숫자 또는 밑줄", "英字・数字・アンダースコアを 3～24 文字"),
    "HangOwler update available" to listOf("HangOwler update available", "Sasisho la HangOwler linapatikana", "Mise à jour HangOwler disponible", "يتوفر تحديث لـ HangOwler", "Atualização do HangOwler disponível", "Actualización de HangOwler disponible", "HangOwler 有可用更新", "HangOwler 有可用更新", "HangOwler 업데이트 사용 가능", "HangOwler のアップデートがあります"),
    "Update now" to listOf("Update now", "Sasisha sasa", "Mettre à jour", "التحديث الآن", "Atualizar agora", "Actualizar ahora", "立即更新", "立即更新", "지금 업데이트", "今すぐ更新"),
    "Later" to listOf("Later", "Baadaye", "Plus tard", "لاحقًا", "Mais tarde", "Más tarde", "稍后", "稍後", "나중에", "後で"),
    "Version %s is ready." to listOf("Version %s is ready.", "Toleo la %s liko tayari.", "La version %s est prête.", "الإصدار %s جاهز.", "A versão %s está pronta.", "La versión %s está lista.", "版本 %s 已就绪。", "版本 %s 已準備就緒。", "버전 %s 설치 준비가 완료되었습니다.", "バージョン %s の準備ができました。"),
    "Version %s is available" to listOf("Version %s is available", "Toleo la %s linapatikana", "La version %s est disponible", "الإصدار %s متاح", "A versão %s está disponível", "La versión %s está disponible", "版本 %s 可用", "版本 %s 可用", "버전 %s 사용 가능", "バージョン %s が利用可能です"),
    "Preparing secure download…" to listOf("Preparing secure download…", "Inaandaa upakuaji salama…", "Préparation du téléchargement sécurisé…", "جارٍ تجهيز التنزيل الآمن…", "A preparar a transferência segura…", "Preparando la descarga segura…", "正在准备安全下载…", "正在準備安全下載…", "안전한 다운로드를 준비하는 중…", "安全なダウンロードを準備中…"),
    "Downloading: %s%" to listOf("Downloading: %s%", "Inapakua: %s%", "Téléchargement : %s%", "جارٍ التنزيل: %s%", "A transferir: %s%", "Descargando: %s%", "正在下载：%s%", "正在下載：%s%", "다운로드 중: %s%", "ダウンロード中: %s%"),
    "Allow HangOwler to install updates, return here, then tap Update now again." to listOf("Allow HangOwler to install updates, return here, then tap Update now again.", "Ruhusu HangOwler kusakinisha masasisho, rudi hapa, kisha gusa Sasisha sasa tena.", "Autorisez HangOwler à installer les mises à jour, revenez ici, puis touchez de nouveau Mettre à jour.", "اسمح لـ HangOwler بتثبيت التحديثات، ثم عد إلى هنا واضغط على «التحديث الآن» مرة أخرى.", "Permita que o HangOwler instale atualizações, volte aqui e toque novamente em Atualizar agora.", "Permite que HangOwler instale actualizaciones, vuelve aquí y toca Actualizar ahora otra vez.", "请允许 HangOwler 安装更新，返回此处后再次点按“立即更新”。", "請允許 HangOwler 安裝更新，返回此處後再次點選「立即更新」。", "HangOwler가 업데이트를 설치하도록 허용한 뒤 이 화면으로 돌아와 ‘지금 업데이트’를 다시 누르세요.", "HangOwler によるアップデートのインストールを許可し、ここに戻って「今すぐ更新」をもう一度タップしてください。"),
    "Allow HangOwler to install updates, then tap Install again." to listOf("Allow HangOwler to install updates, then tap Install again.", "Ruhusu HangOwler kusakinisha masasisho, kisha gusa Sakinisha tena.", "Autorisez HangOwler à installer les mises à jour, puis touchez de nouveau Installer.", "اسمح لـ HangOwler بتثبيت التحديثات ثم اضغط على «تثبيت» مرة أخرى.", "Permita que o HangOwler instale atualizações e toque novamente em Instalar.", "Permite que HangOwler instale actualizaciones y toca Instalar otra vez.", "请允许 HangOwler 安装更新，然后再次点按“安装”。", "請允許 HangOwler 安裝更新，然後再次點選「安裝」。", "HangOwler가 업데이트를 설치하도록 허용한 뒤 ‘설치’를 다시 누르세요.", "HangOwler によるアップデートのインストールを許可してから、「インストール」をもう一度タップしてください。"),
    "Could not download the update." to listOf("Could not download the update.", "Imeshindikana kupakua sasisho.", "Impossible de télécharger la mise à jour.", "تعذّر تنزيل التحديث.", "Não foi possível transferir a atualização.", "No se pudo descargar la actualización.", "无法下载更新。", "無法下載更新。", "업데이트를 다운로드하지 못했습니다.", "アップデートをダウンロードできませんでした。"),
    "Choose a username with 3–24 letters, numbers or underscores." to listOf("Choose a username with 3–24 letters, numbers or underscores.", "Chagua jina la mtumiaji lenye herufi, nambari au mistari ya chini 3–24.", "Choisissez un nom d’utilisateur de 3 à 24 lettres, chiffres ou traits de soulignement.", "اختر اسم مستخدم من 3 إلى 24 حرفًا أو رقمًا أو شرطة سفلية.", "Escolha um nome de utilizador com 3–24 letras, números ou sublinhados.", "Elige un nombre de usuario de 3 a 24 letras, números o guiones bajos.", "请选择 3–24 个字母、数字或下划线组成的用户名。", "請選擇由 3–24 個字母、數字或底線組成的使用者名稱。", "영문자, 숫자 또는 밑줄 3–24자로 된 사용자 이름을 선택하세요.", "3〜24 文字の英数字またはアンダースコアでユーザー名を設定してください。"),
    "Alert sound" to listOf("Alert sound", "Sauti ya arifa", "Son d’alerte", "صوت التنبيه", "Som de alerta", "Sonido de alerta", "提示音", "提示音", "알림음", "通知音"),
    "Owl hoot" to listOf("Owl hoot", "Mlio wa bundi", "Hululement de hibou", "نعيق البومة", "Pio de coruja", "Ulular de búho", "猫头鹰叫声", "貓頭鷹叫聲", "부엉이 소리", "フクロウの鳴き声"),
    "Used for message notifications and incoming-call ringing. Turn off Notification sound to silence both." to listOf("Used for message notifications and incoming-call ringing. Turn off Notification sound to silence both.", "Hutumika kwa arifa za ujumbe na mlio wa simu zinazoingia. Zima Sauti ya arifa ili kunyamazisha vyote viwili.", "Utilisé pour les notifications de messages et la sonnerie des appels entrants. Désactivez le son des notifications pour couper les deux.", "يُستخدم لإشعارات الرسائل ورنين المكالمات الواردة. أوقف صوت الإشعارات لكتم الاثنين.", "Usado nas notificações de mensagens e no toque de chamadas recebidas. Desative o som de notificação para silenciar ambos.", "Se usa para las notificaciones de mensajes y el tono de las llamadas entrantes. Desactiva el sonido de notificación para silenciar ambos.", "用于消息通知和来电铃声。关闭“通知声音”即可同时静音。", "用於訊息通知和來電鈴聲。關閉「通知聲音」即可同時靜音。", "메시지 알림과 수신 전화 벨소리에 사용됩니다. 알림 소리를 끄면 둘 다 무음이 됩니다.", "メッセージ通知と着信音に使われます。「通知音」をオフにすると両方が消音になります。"),
    "New message" to listOf("New message", "Ujumbe mpya", "Nouveau message", "رسالة جديدة", "Nova mensagem", "Mensaje nuevo", "新消息", "新訊息", "새 메시지", "新着メッセージ"),
    "Find friends from your contacts" to listOf("Find friends from your contacts", "Tafuta marafiki kutoka kwenye anwani zako", "Trouver des amis dans vos contacts", "ابحث عن أصدقاء من جهات اتصالك", "Encontrar amigos nos teus contactos", "Buscar amigos en tus contactos", "从通讯录查找好友", "從聯絡人尋找好友", "연락처에서 친구 찾기", "連絡先から友だちを探す"),
    "HangOwler checks the email addresses in your contacts for matching accounts and doesn't store them. You choose whether to allow access." to listOf("HangOwler checks the email addresses in your contacts for matching accounts and doesn't store them. You choose whether to allow access.", "HangOwler hukagua anwani za barua pepe katika anwani zako ili kupata akaunti zinazolingana na haizihifadhi. Wewe unachagua kama utaruhusu ufikiaji.", "HangOwler vérifie les adresses e-mail de vos contacts pour trouver des comptes correspondants et ne les conserve pas. Vous choisissez d’autoriser ou non l’accès.", "يتحقق HangOwler من عناوين البريد الإلكتروني في جهات اتصالك لإيجاد الحسابات المطابقة ولا يخزّنها. وأنت من يقرر السماح بالوصول.", "O HangOwler verifica os endereços de email dos teus contactos para encontrar contas correspondentes e não os guarda. Tu escolhes se permites o acesso.", "HangOwler comprueba las direcciones de correo de tus contactos para encontrar cuentas coincidentes y no las almacena. Tú decides si permites el acceso.", "HangOwler 会检查通讯录中的邮箱地址以查找匹配的账号，且不会存储这些地址。是否允许访问由你决定。", "HangOwler 會檢查聯絡人中的電子郵件地址以尋找相符的帳戶，且不會儲存這些地址。是否允許存取由你決定。", "HangOwler는 연락처의 이메일 주소를 확인해 일치하는 계정을 찾으며 주소를 저장하지 않습니다. 접근 허용 여부는 직접 선택합니다.", "HangOwler は連絡先のメールアドレスを照合して一致するアカウントを探します。アドレスは保存されません。アクセスを許可するかどうかはあなたが選べます。")
)

private fun appTextCommonPart11(): Map<String, List<String>> = mapOf(
    "Contacts permission was declined. Nothing was read or uploaded." to listOf("Contacts permission was declined. Nothing was read or uploaded.", "Ruhusa ya anwani ilikataliwa. Hakuna kilichosomwa wala kupakiwa.", "L’autorisation d’accès aux contacts a été refusée. Rien n’a été lu ni envoyé.", "تم رفض إذن جهات الاتصال. لم تتم قراءة أو رفع أي شيء.", "A permissão de contactos foi recusada. Nada foi lido nem enviado.", "Se rechazó el permiso de contactos. No se leyó ni se envió nada.", "通讯录权限已被拒绝。未读取或上传任何内容。", "聯絡人權限已被拒絕。未讀取或上傳任何內容。", "연락처 권한이 거부되었습니다. 읽거나 업로드한 내용이 없습니다.", "連絡先の権限が拒否されました。何も読み取られず、アップロードもされていません。"),
    "No contacts on HangOwler yet" to listOf("No contacts on HangOwler yet", "Hakuna anwani kwenye HangOwler bado", "Aucun contact sur HangOwler pour l’instant", "لا توجد جهات اتصال على HangOwler بعد", "Ainda não há contactos no HangOwler", "Aún no hay contactos en HangOwler", "通讯录中暂无人使用 HangOwler", "聯絡人中尚無人使用 HangOwler", "아직 HangOwler를 쓰는 연락처가 없습니다", "HangOwler を使っている連絡先はまだありません"),
    "None of your contacts have a discoverable HangOwler account yet. Invite them to join." to listOf("None of your contacts have a discoverable HangOwler account yet. Invite them to join.", "Hakuna mwenye anwani zako ambaye ana akaunti ya HangOwler inayoweza kupatikana bado. Wakaribishe wajiunge.", "Aucun de vos contacts n’a encore de compte HangOwler détectable. Invitez-les à rejoindre.", "لا أحد من جهات اتصالك لديه حساب HangOwler قابل للاكتشاف بعد. ادعهم للانضمام.", "Nenhum dos teus contactos tem ainda uma conta HangOwler detetável. Convida-os a juntar-se.", "Ninguno de tus contactos tiene todavía una cuenta de HangOwler visible. Invítalos a unirse.", "你的联系人中还没有可被发现的 HangOwler 账号。邀请他们加入吧。", "你的聯絡人中還沒有可被探索的 HangOwler 帳戶。邀請他們加入吧。", "연락처 중 검색 가능한 HangOwler 계정이 아직 없습니다. 친구를 초대해 보세요.", "連絡先に見つけられる HangOwler アカウントはまだありません。友だちを招待しましょう。"),
    "Invite friends" to listOf("Invite friends", "Alika marafiki", "Inviter des amis", "دعوة الأصدقاء", "Convidar amigos", "Invitar amigos", "邀请好友", "邀請好友", "친구 초대", "友だちを招待"),
    "Join me on HangOwler! Find me by my username and let's chat." to listOf("Join me on HangOwler! Find me by my username and let's chat.", "Jiunge nami kwenye HangOwler! Nitafute kwa jina langu la mtumiaji tuzungumze.", "Rejoignez-moi sur HangOwler ! Trouvez-moi grâce à mon nom d’utilisateur et discutons.", "انضم إليّ على HangOwler! ابحث عني باسم المستخدم الخاص بي ولنتحدث.", "Junta-te a mim no HangOwler! Encontra-me pelo meu nome de utilizador e vamos conversar.", "¡Únete a mí en HangOwler! Búscame por mi nombre de usuario y charlemos.", "来 HangOwler 找我聊天吧！用我的用户名就能搜到我。", "來 HangOwler 找我聊天吧！用我的使用者名稱就能搜尋到我。", "HangOwler에서 만나요! 제 사용자 이름으로 찾아서 대화해요.", "HangOwler で話そう！私のユーザー名で検索してね。"),
    "Not checked yet" to listOf("Not checked yet", "Bado haijakaguliwa", "Pas encore vérifié", "لم يتم التحقق بعد", "Ainda não verificado", "Aún sin comprobar", "尚未检查", "尚未檢查", "아직 확인하지 않음", "まだ確認していません"),
    "A new NativeBeta update is available. Its integrity and signing identity will be checked before installation." to listOf("A new NativeBeta update is available. Its integrity and signing identity will be checked before installation.", "Kuna sasisho jipya la NativeBeta. Uadilifu na sahihi yake vitathibitishwa kabla ya kusakinisha.", "Une nouvelle mise à jour NativeBeta est disponible. Son intégrité et sa signature seront vérifiées avant l’installation.", "يتوفر تحديث جديد لـ NativeBeta. سيتم التحقق من سلامته وتوقيعه قبل التثبيت.", "Está disponível uma nova atualização do NativeBeta. A integridade e a assinatura serão verificadas antes da instalação.", "Hay una nueva actualización de NativeBeta. Se comprobarán su integridad y firma antes de instalarla.", "有新的 NativeBeta 更新。安装前将验证其完整性和签名。", "有新的 NativeBeta 更新。安裝前會驗證其完整性與簽章。", "새 NativeBeta 업데이트를 사용할 수 있습니다. 설치 전에 무결성과 서명을 확인합니다.", "新しい NativeBeta アップデートがあります。インストール前に整合性と署名を確認します。"),
    "HangOwler is up to date." to listOf("HangOwler is up to date.", "HangOwler imesasishwa hadi toleo jipya.", "HangOwler est à jour.", "HangOwler محدّث إلى أحدث إصدار.", "O HangOwler está atualizado.", "HangOwler está actualizado.", "HangOwler 已是最新版本。", "HangOwler 已是最新版本。", "HangOwler가 최신 버전입니다.", "HangOwler は最新です。"),
    "No nativebeta release has been published yet." to listOf("No nativebeta release has been published yet.", "Hakuna toleo la nativebeta lililochapishwa bado.", "Aucune version nativebeta n’a encore été publiée.", "لم يتم نشر أي إصدار من nativebeta بعد.", "Ainda não foi publicada nenhuma versão nativebeta.", "Aún no se ha publicado ninguna versión de nativebeta.", "尚未发布 nativebeta 版本。", "尚未發布 nativebeta 版本。", "아직 게시된 nativebeta 릴리스가 없습니다.", "nativebeta のリリースはまだ公開されていません。"),
    "Could not check for updates." to listOf("Could not check for updates.", "Imeshindikana kukagua masasisho.", "Impossible de rechercher des mises à jour.", "تعذّر التحقق من التحديثات.", "Não foi possível procurar atualizações.", "No se pudo buscar actualizaciones.", "无法检查更新。", "無法檢查更新。", "업데이트를 확인하지 못했습니다.", "アップデートを確認できませんでした。"),
    "Verified APK downloaded. Android installer opened." to listOf("Verified APK downloaded. Android installer opened.", "APK iliyothibitishwa imepakuliwa. Kisakinishi cha Android kimefunguliwa.", "APK vérifié téléchargé. Le programme d’installation Android est ouvert.", "تم تنزيل APK الموثّق. فُتح مثبّت Android.", "APK verificado transferido. O instalador do Android foi aberto.", "APK verificado descargado. Se abrió el instalador de Android.", "已下载并验证 APK，Android 安装程序已打开。", "已下載並驗證 APK，Android 安裝程式已開啟。", "확인된 APK를 다운로드했습니다. Android 설치 프로그램이 열렸습니다.", "検証済みの APK をダウンロードしました。Android のインストーラーが開きました。"),
    "Could not install the update." to listOf("Could not install the update.", "Imeshindikana kusakinisha sasisho.", "Impossible d’installer la mise à jour.", "تعذّر تثبيت التحديث.", "Não foi possível instalar a atualização.", "No se pudo instalar la actualización.", "无法安装更新。", "無法安裝更新。", "업데이트를 설치하지 못했습니다.", "アップデートをインストールできませんでした。"),
    "Call connection interrupted. Reconnecting…" to listOf("Call connection interrupted. Reconnecting…", "Muunganisho wa simu umekatika. Inaunganisha tena…", "Connexion de l’appel interrompue. Reconnexion…", "انقطع اتصال المكالمة. جارٍ إعادة الاتصال…", "Ligação da chamada interrompida. A restabelecer…", "Conexión de la llamada interrumpida. Reconectando…", "通话连接中断，正在重新连接…", "通話連線中斷，正在重新連線…", "통화 연결이 끊겼습니다. 다시 연결하는 중…", "通話の接続が中断されました。再接続しています…"),
    "Connection interrupted. Trying to reconnect…" to listOf("Connection interrupted. Trying to reconnect…", "Muunganisho umekatika. Inajaribu kuunganisha tena…", "Connexion interrompue. Tentative de reconnexion…", "انقطع الاتصال. جارٍ محاولة إعادة الاتصال…", "Ligação interrompida. A tentar restabelecer…", "Conexión interrumpida. Intentando reconectar…", "连接中断，正在尝试重新连接…", "連線中斷，正在嘗試重新連線…", "연결이 끊겼습니다. 다시 연결을 시도하는 중…", "接続が中断されました。再接続を試みています…"),
    "The call connection could not recover. Please try again." to listOf("The call connection could not recover. Please try again.", "Muunganisho wa simu haukuweza kurejea. Tafadhali jaribu tena.", "La connexion de l’appel n’a pas pu être rétablie. Veuillez réessayer.", "تعذّرت استعادة اتصال المكالمة. يُرجى المحاولة مرة أخرى.", "Não foi possível recuperar a ligação da chamada. Tente novamente.", "No se pudo recuperar la conexión de la llamada. Inténtalo de nuevo.", "无法恢复通话连接，请重试。", "無法恢復通話連線，請再試一次。", "통화 연결을 복구하지 못했습니다. 다시 시도하세요.", "通話の接続を回復できませんでした。もう一度お試しください。"),
    "Call connection failed. Please try again." to listOf("Call connection failed. Please try again.", "Muunganisho wa simu umeshindwa. Tafadhali jaribu tena.", "La connexion de l’appel a échoué. Veuillez réessayer.", "فشل اتصال المكالمة. يُرجى المحاولة مرة أخرى.", "A ligação da chamada falhou. Tente novamente.", "Falló la conexión de la llamada. Inténtalo de nuevo.", "通话连接失败，请重试。", "通話連線失敗，請再試一次。", "통화 연결에 실패했습니다. 다시 시도하세요.", "通話の接続に失敗しました。もう一度お試しください。"),
    "Unable to access call media." to listOf("Unable to access call media.", "Imeshindikana kufikia maikrofoni au kamera ya simu.", "Impossible d’accéder aux médias de l’appel.", "تعذّر الوصول إلى وسائط المكالمة.", "Não foi possível aceder aos suportes da chamada.", "No se pudo acceder a los medios de la llamada.", "无法访问通话媒体。", "無法存取通話媒體。", "통화 미디어에 접근할 수 없습니다.", "通話のメディアにアクセスできません。"),
    "Unable to accept call." to listOf("Unable to accept call.", "Imeshindikana kupokea simu.", "Impossible de répondre à l’appel.", "تعذّر قبول المكالمة.", "Não foi possível atender a chamada.", "No se pudo aceptar la llamada.", "无法接听来电。", "無法接聽來電。", "전화를 받을 수 없습니다.", "通話に応答できません。"),
    "No second camera is available on this device." to listOf("No second camera is available on this device.", "Hakuna kamera ya pili kwenye kifaa hiki.", "Aucune deuxième caméra n’est disponible sur cet appareil.", "لا توجد كاميرا ثانية على هذا الجهاز.", "Não existe uma segunda câmara neste dispositivo.", "Este dispositivo no tiene una segunda cámara.", "此设备没有第二个摄像头。", "此裝置沒有第二個相機。", "이 기기에는 두 번째 카메라가 없습니다.", "このデバイスには 2 つ目のカメラがありません。"),
    "The alternate camera could not be opened." to listOf("The alternate camera could not be opened.", "Kamera nyingine haikuweza kufunguliwa.", "Impossible d’ouvrir l’autre caméra.", "تعذّر فتح الكاميرا الأخرى.", "Não foi possível abrir a outra câmara.", "No se pudo abrir la otra cámara.", "无法打开另一个摄像头。", "無法開啟另一個相機。", "다른 카메라를 열 수 없습니다.", "もう一方のカメラを開けませんでした。"),
    "Camera resources are unavailable." to listOf("Camera resources are unavailable.", "Rasilimali za kamera hazipatikani.", "Les ressources de la caméra sont indisponibles.", "موارد الكاميرا غير متاحة.", "Os recursos da câmara não estão disponíveis.", "Los recursos de la cámara no están disponibles.", "摄像头资源不可用。", "相機資源無法使用。", "카메라 리소스를 사용할 수 없습니다.", "カメラのリソースを利用できません。"),
    "Video source is unavailable." to listOf("Video source is unavailable.", "Chanzo cha video hakipatikani.", "La source vidéo est indisponible.", "مصدر الفيديو غير متاح.", "A origem de vídeo não está disponível.", "La fuente de vídeo no está disponible.", "视频源不可用。", "視訊來源無法使用。", "비디오 소스를 사용할 수 없습니다.", "ビデオソースを利用できません。"),
    "Checking for updates…" to listOf("Checking for updates…", "Inatafuta masasisho…", "Recherche de mises à jour…", "جارٍ البحث عن تحديثات…", "A procurar atualizações…", "Buscando actualizaciones…", "正在检查更新…", "正在檢查更新…", "업데이트 확인 중…", "アップデートを確認しています…"),
    "Verifying the update's signature…" to listOf("Verifying the update's signature…", "Inathibitisha saini ya sasisho…", "Vérification de la signature de la mise à jour…", "جارٍ التحقق من توقيع التحديث…", "A verificar a assinatura da atualização…", "Verificando la firma de la actualización…", "正在验证更新签名…", "正在驗證更新簽章…", "업데이트 서명을 확인하는 중…", "アップデートの署名を検証しています…"),
    "Opening Android's installer…" to listOf("Opening Android's installer…", "Inafungua kisakinishi cha Android…", "Ouverture du programme d’installation d’Android…", "جارٍ فتح مثبّت Android…", "A abrir o instalador do Android…", "Abriendo el instalador de Android…", "正在打开 Android 安装程序…", "正在開啟 Android 安裝程式…", "Android 설치 관리자를 여는 중…", "Android のインストーラーを開いています…"),
    "Automatic update checks" to listOf("Automatic update checks", "Ukaguzi wa masasisho otomatiki", "Recherche automatique de mises à jour", "البحث التلقائي عن التحديثات", "Verificação automática de atualizações", "Búsqueda automática de actualizaciones", "自动检查更新", "自動檢查更新", "자동 업데이트 확인", "アップデートの自動確認"),
    "Look for new versions in the background and notify me." to listOf("Look for new versions in the background and notify me.", "Tafuta matoleo mapya chinichini na uniarifu.", "Rechercher les nouvelles versions en arrière-plan et me prévenir.", "البحث عن إصدارات جديدة في الخلفية وإشعاري بها.", "Procurar novas versões em segundo plano e notificar-me.", "Buscar versiones nuevas en segundo plano y avisarme.", "在后台查找新版本并通知我。", "在背景尋找新版本並通知我。", "백그라운드에서 새 버전을 확인하고 알려 주세요.", "バックグラウンドで新しいバージョンを確認して通知します。"),
    "Reminder snoozed for 24 hours" to listOf("Reminder snoozed for 24 hours", "Kikumbusho kimeahirishwa kwa saa 24", "Rappel reporté de 24 heures", "تم تأجيل التذكير 24 ساعة", "Lembrete adiado por 24 horas", "Recordatorio pospuesto 24 horas", "提醒已推迟 24 小时", "提醒已延後 24 小時", "알림이 24시간 동안 미뤄졌습니다", "リマインダーを24時間スヌーズしました"),
    "No internet connection. Connect and try again." to listOf("No internet connection. Connect and try again.", "Hakuna muunganisho wa intaneti. Unganisha kisha ujaribu tena.", "Pas de connexion Internet. Connectez-vous et réessayez.", "لا يوجد اتصال بالإنترنت. اتصل وحاول مرة أخرى.", "Sem ligação à internet. Ligue-se e tente novamente.", "Sin conexión a internet. Conéctate e inténtalo de nuevo.", "没有网络连接。请连接后重试。", "沒有網路連線。請連線後再試一次。", "인터넷에 연결되어 있지 않습니다. 연결 후 다시 시도하세요.", "インターネットに接続されていません。接続してからもう一度お試しください。"),
    "The update server took too long to respond. Try again." to listOf("The update server took too long to respond. Try again.", "Seva ya masasisho imechukua muda mrefu kujibu. Jaribu tena.", "Le serveur de mises à jour met trop de temps à répondre. Réessayez.", "استغرق خادم التحديثات وقتًا طويلًا في الرد. حاول مرة أخرى.", "O servidor de atualizações demorou demasiado a responder. Tente novamente.", "El servidor de actualizaciones tardó demasiado en responder. Inténtalo de nuevo.", "更新服务器响应超时，请重试。", "更新伺服器回應逾時，請再試一次。", "업데이트 서버의 응답이 너무 오래 걸립니다. 다시 시도하세요.", "アップデートサーバーの応答に時間がかかっています。もう一度お試しください。"),
    "A secure connection to the update server could not be made." to listOf("A secure connection to the update server could not be made.", "Muunganisho salama kwa seva ya masasisho haukuweza kufanywa.", "Impossible d’établir une connexion sécurisée avec le serveur de mises à jour.", "تعذّر إنشاء اتصال آمن بخادم التحديثات.", "Não foi possível estabelecer uma ligação segura ao servidor de atualizações.", "No se pudo establecer una conexión segura con el servidor de actualizaciones.", "无法与更新服务器建立安全连接。", "無法與更新伺服器建立安全連線。", "업데이트 서버와 보안 연결을 만들 수 없습니다.", "アップデートサーバーとの安全な接続を確立できませんでした。"),
    "The download was interrupted. Try again." to listOf("The download was interrupted. Try again.", "Upakuaji umekatizwa. Jaribu tena.", "Le téléchargement a été interrompu. Réessayez.", "انقطع التنزيل. حاول مرة أخرى.", "A transferência foi interrompida. Tente novamente.", "La descarga se interrumpió. Inténtalo de nuevo.", "下载已中断，请重试。", "下載已中斷，請再試一次。", "다운로드가 중단되었습니다. 다시 시도하세요.", "ダウンロードが中断されました。もう一度お試しください。"),
    "Could not update HangOwler." to listOf("Could not update HangOwler.", "Imeshindwa kusasisha HangOwler.", "Impossible de mettre à jour HangOwler.", "تعذّر تحديث HangOwler.", "Não foi possível atualizar o HangOwler.", "No se pudo actualizar HangOwler.", "无法更新 HangOwler。", "無法更新 HangOwler。", "HangOwler를 업데이트할 수 없습니다.", "HangOwler を更新できませんでした。"),
    "The update could not be verified. Your installed app was not changed." to listOf("The update could not be verified. Your installed app was not changed.", "Sasisho halikuweza kuthibitishwa. Programu uliyosakinisha haijabadilishwa.", "La mise à jour n’a pas pu être vérifiée. Votre application installée n’a pas été modifiée.", "تعذّر التحقق من التحديث. لم يتم تغيير التطبيق المثبّت.", "Não foi possível verificar a atualização. A aplicação instalada não foi alterada.", "No se pudo verificar la actualización. Tu aplicación instalada no se modificó.", "无法验证此更新。已安装的应用未被更改。", "無法驗證此更新。已安裝的應用程式未被變更。", "업데이트를 확인할 수 없습니다. 설치된 앱은 변경되지 않았습니다.", "アップデートを検証できませんでした。インストール済みのアプリは変更されていません。"),
    "The update service is unavailable right now. Try again later." to listOf("The update service is unavailable right now. Try again later.", "Huduma ya masasisho haipatikani kwa sasa. Jaribu tena baadaye.", "Le service de mises à jour est indisponible pour le moment. Réessayez plus tard.", "خدمة التحديثات غير متاحة حاليًا. حاول لاحقًا.", "O serviço de atualizações está indisponível neste momento. Tente mais tarde.", "El servicio de actualizaciones no está disponible ahora. Inténtalo más tarde.", "更新服务暂时不可用，请稍后再试。", "更新服務暫時無法使用，請稍後再試。", "업데이트 서비스를 지금 사용할 수 없습니다. 나중에 다시 시도하세요.", "アップデートサービスは現在利用できません。後でもう一度お試しください。")
)

private fun appTextCommonPart12(): Map<String, List<String>> = mapOf(
    "The update file is not available right now. Try again later." to listOf("The update file is not available right now. Try again later.", "Faili ya sasisho haipatikani kwa sasa. Jaribu tena baadaye.", "Le fichier de mise à jour est indisponible pour le moment. Réessayez plus tard.", "ملف التحديث غير متاح حاليًا. حاول لاحقًا.", "O ficheiro de atualização está indisponível neste momento. Tente mais tarde.", "El archivo de actualización no está disponible ahora. Inténtalo más tarde.", "更新文件暂时不可用，请稍后再试。", "更新檔案暫時無法使用，請稍後再試。", "업데이트 파일을 지금 사용할 수 없습니다. 나중에 다시 시도하세요.", "アップデートファイルは現在利用できません。後でもう一度お試しください。"),
    "The Orion release manifest is incomplete or invalid." to listOf("The Orion release manifest is incomplete or invalid.", "Orodha ya toleo la Orion haijakamilika au si sahihi.", "Le manifeste de version Orion est incomplet ou invalide.", "بيان إصدار Orion غير مكتمل أو غير صالح.", "O manifesto de versão do Orion está incompleto ou é inválido.", "El manifiesto de versión de Orion está incompleto o no es válido.", "Orion 发布清单不完整或无效。", "Orion 發布清單不完整或無效。", "Orion 릴리스 매니페스트가 불완전하거나 올바르지 않습니다.", "Orion のリリースマニフェストが不完全または無効です。"),
    "Wi-Fi only is enabled. Connect to Wi-Fi or change the download preference." to listOf("Wi-Fi only is enabled. Connect to Wi-Fi or change the download preference.", "Wi-Fi pekee imewashwa. Unganisha kwenye Wi-Fi au badilisha mapendeleo ya upakuaji.", "Wi-Fi uniquement est activé. Connectez-vous au Wi-Fi ou modifiez la préférence de téléchargement.", "خيار Wi-Fi فقط مفعّل. اتصل بشبكة Wi-Fi أو غيّر تفضيل التنزيل.", "Apenas Wi-Fi está ativado. Ligue-se ao Wi-Fi ou altere a preferência de transferência.", "Solo Wi-Fi está activado. Conéctate a Wi-Fi o cambia la preferencia de descarga.", "已启用仅限 Wi-Fi。请连接 Wi-Fi 或更改下载偏好。", "已啟用僅限 Wi-Fi。請連線 Wi-Fi 或變更下載偏好。", "Wi-Fi 전용이 켜져 있습니다. Wi-Fi에 연결하거나 다운로드 설정을 변경하세요.", "Wi-Fi のみが有効です。Wi-Fi に接続するか、ダウンロード設定を変更してください。"),
    "The downloaded APK failed its SHA-256 integrity check." to listOf("The downloaded APK failed its SHA-256 integrity check.", "APK iliyopakuliwa imeshindwa ukaguzi wa uadilifu wa SHA-256.", "L’APK téléchargé a échoué à la vérification d’intégrité SHA-256.", "فشل APK الذي تم تنزيله في فحص سلامة SHA-256.", "O APK transferido falhou na verificação de integridade SHA-256.", "El APK descargado no superó la comprobación de integridad SHA-256.", "下载的 APK 未通过 SHA-256 完整性校验。", "下載的 APK 未通過 SHA-256 完整性檢查。", "다운로드한 APK가 SHA-256 무결성 검사를 통과하지 못했습니다.", "ダウンロードした APK は SHA-256 の整合性チェックに失敗しました。"),
    "This updater is only for com.hangowler.nativebeta." to listOf("This updater is only for com.hangowler.nativebeta.", "Kisasishaji hiki ni cha com.hangowler.nativebeta pekee.", "Cet outil de mise à jour est réservé à com.hangowler.nativebeta.", "أداة التحديث هذه مخصصة لـ com.hangowler.nativebeta فقط.", "Este atualizador destina-se apenas a com.hangowler.nativebeta.", "Este actualizador es solo para com.hangowler.nativebeta.", "此更新程序仅适用于 com.hangowler.nativebeta。", "此更新程式僅適用於 com.hangowler.nativebeta。", "이 업데이터는 com.hangowler.nativebeta 전용입니다.", "このアップデーターは com.hangowler.nativebeta 専用です。"),
    "The downloaded file is not a valid Android APK." to listOf("The downloaded file is not a valid Android APK.", "Faili iliyopakuliwa si APK halali ya Android.", "Le fichier téléchargé n’est pas un APK Android valide.", "الملف الذي تم تنزيله ليس APK صالحًا لنظام Android.", "O ficheiro transferido não é um APK Android válido.", "El archivo descargado no es un APK de Android válido.", "下载的文件不是有效的 Android APK。", "下載的檔案不是有效的 Android APK。", "다운로드한 파일이 올바른 Android APK가 아닙니다.", "ダウンロードしたファイルは有効な Android APK ではありません。"),
    "The update APK belongs to a different Android app." to listOf("The update APK belongs to a different Android app.", "APK ya sasisho ni ya programu nyingine ya Android.", "L’APK de mise à jour appartient à une autre application Android.", "APK التحديث تابع لتطبيق Android آخر.", "O APK de atualização pertence a outra aplicação Android.", "El APK de actualización pertenece a otra aplicación de Android.", "该更新 APK 属于另一个 Android 应用。", "該更新 APK 屬於另一個 Android 應用程式。", "이 업데이트 APK는 다른 Android 앱의 것입니다.", "このアップデート APK は別の Android アプリのものです。"),
    "The APK version does not match the Orion release manifest." to listOf("The APK version does not match the Orion release manifest.", "Toleo la APK halilingani na orodha ya toleo la Orion.", "La version de l’APK ne correspond pas au manifeste de version Orion.", "إصدار APK لا يطابق بيان إصدار Orion.", "A versão do APK não corresponde ao manifesto de versão do Orion.", "La versión del APK no coincide con el manifiesto de versión de Orion.", "APK 版本与 Orion 发布清单不一致。", "APK 版本與 Orion 發布清單不一致。", "APK 버전이 Orion 릴리스 매니페스트와 일치하지 않습니다.", "APK のバージョンが Orion のリリースマニフェストと一致しません。"),
    "The update is signed with a different certificate. Your installed app was not changed." to listOf("The update is signed with a different certificate. Your installed app was not changed.", "Sasisho limesainiwa kwa cheti tofauti. Programu uliyosakinisha haikubadilishwa.", "La mise à jour est signée avec un autre certificat. Votre application installée n’a pas été modifiée.", "التحديث موقّع بشهادة مختلفة. لم يتم تغيير تطبيقك المثبّت.", "A atualização está assinada com um certificado diferente. A tua aplicação instalada não foi alterada.", "La actualización está firmada con otro certificado. Tu aplicación instalada no se modificó.", "该更新使用了不同的证书签名。已安装的应用未被更改。", "該更新使用了不同的憑證簽署。已安裝的應用程式未被變更。", "업데이트가 다른 인증서로 서명되어 있습니다. 설치된 앱은 변경되지 않았습니다.", "このアップデートは別の証明書で署名されています。インストール済みのアプリは変更されていません。"),
    "Could not write the selected destination." to listOf("Could not write the selected destination.", "Imeshindikana kuandika kwenye eneo lililochaguliwa.", "Impossible d’écrire à l’emplacement sélectionné.", "تعذّرت الكتابة في الوجهة المحددة.", "Não foi possível escrever no destino selecionado.", "No se pudo escribir en el destino seleccionado.", "无法写入所选位置。", "無法寫入所選位置。", "선택한 위치에 쓸 수 없습니다.", "選択した保存先に書き込めませんでした。"),
    "Could not save this attachment." to listOf("Could not save this attachment.", "Imeshindikana kuhifadhi kiambatisho hiki.", "Impossible d’enregistrer cette pièce jointe.", "تعذّر حفظ هذا المرفق.", "Não foi possível guardar este anexo.", "No se pudo guardar este adjunto.", "无法保存此附件。", "無法儲存此附件。", "이 첨부 파일을 저장할 수 없습니다.", "この添付ファイルを保存できませんでした。"),
    "Could not open this attachment. Install a compatible app and try again." to listOf("Could not open this attachment. Install a compatible app and try again.", "Imeshindikana kufungua kiambatisho hiki. Sakinisha programu inayooana kisha ujaribu tena.", "Impossible d’ouvrir cette pièce jointe. Installez une application compatible et réessayez.", "تعذّر فتح هذا المرفق. ثبّت تطبيقًا متوافقًا وحاول مرة أخرى.", "Não foi possível abrir este anexo. Instale uma aplicação compatível e tente novamente.", "No se pudo abrir este adjunto. Instala una aplicación compatible e inténtalo de nuevo.", "无法打开此附件。请安装兼容的应用后重试。", "無法開啟此附件。請安裝相容的應用程式後再試一次。", "이 첨부 파일을 열 수 없습니다. 호환되는 앱을 설치한 후 다시 시도하세요.", "この添付ファイルを開けません。対応するアプリをインストールして、もう一度お試しください。"),
    "Downloaded, but no compatible app could open this file." to listOf("Downloaded, but no compatible app could open this file.", "Imepakuliwa, lakini hakuna programu inayooana iliyoweza kufungua faili hii.", "Téléchargé, mais aucune application compatible n’a pu ouvrir ce fichier.", "تم التنزيل، لكن لا يوجد تطبيق متوافق يمكنه فتح هذا الملف.", "Transferido, mas nenhuma aplicação compatível conseguiu abrir este ficheiro.", "Descargado, pero ninguna aplicación compatible pudo abrir este archivo.", "已下载，但没有兼容的应用可以打开此文件。", "已下載，但沒有相容的應用程式可以開啟此檔案。", "다운로드했지만 이 파일을 열 수 있는 호환 앱이 없습니다.", "ダウンロードしましたが、このファイルを開ける対応アプリがありません。"),
    "File size is unavailable or invalid." to listOf("File size is unavailable or invalid.", "Ukubwa wa faili haupatikani au si sahihi.", "La taille du fichier est indisponible ou invalide.", "حجم الملف غير متاح أو غير صالح.", "O tamanho do ficheiro não está disponível ou é inválido.", "El tamaño del archivo no está disponible o no es válido.", "文件大小不可用或无效。", "檔案大小無法取得或無效。", "파일 크기를 알 수 없거나 올바르지 않습니다.", "ファイルサイズが取得できないか、無効です。"),
    "This file exceeds HangOwler’s current 8 GiB cloud-storage limit." to listOf("This file exceeds HangOwler’s current 8 GiB cloud-storage limit.", "Faili hii inazidi kikomo cha sasa cha hifadhi ya wingu ya HangOwler cha GiB 8.", "Ce fichier dépasse la limite actuelle de 8 Gio du stockage cloud de HangOwler.", "يتجاوز هذا الملف حد التخزين السحابي الحالي في HangOwler وهو 8 جيجابايت.", "Este ficheiro excede o limite atual de 8 GiB do armazenamento na nuvem do HangOwler.", "Este archivo supera el límite actual de 8 GiB del almacenamiento en la nube de HangOwler.", "此文件超过了 HangOwler 当前 8 GiB 的云存储上限。", "此檔案超過了 HangOwler 目前 8 GiB 的雲端儲存上限。", "이 파일은 HangOwler의 현재 클라우드 저장소 한도인 8 GiB를 초과합니다.", "このファイルは HangOwler の現在のクラウドストレージ上限 8 GiB を超えています。"),
    "Cannot open the selected file." to listOf("Cannot open the selected file.", "Imeshindikana kufungua faili iliyochaguliwa.", "Impossible d’ouvrir le fichier sélectionné.", "تعذّر فتح الملف المحدد.", "Não foi possível abrir o ficheiro selecionado.", "No se pudo abrir el archivo seleccionado.", "无法打开所选文件。", "無法開啟所選檔案。", "선택한 파일을 열 수 없습니다.", "選択したファイルを開けません。"),
    "The selected file changed while it was being prepared. Please select it again." to listOf("The selected file changed while it was being prepared. Please select it again.", "Faili iliyochaguliwa ilibadilika wakati ikiandaliwa. Tafadhali ichague tena.", "Le fichier sélectionné a changé pendant sa préparation. Veuillez le sélectionner à nouveau.", "تغيّر الملف المحدد أثناء تجهيزه. يُرجى تحديده مرة أخرى.", "O ficheiro selecionado mudou durante a preparação. Selecione-o novamente.", "El archivo seleccionado cambió mientras se preparaba. Vuelve a seleccionarlo.", "所选文件在准备过程中发生了变化，请重新选择。", "所選檔案在準備過程中發生變化，請重新選擇。", "선택한 파일이 준비 중에 변경되었습니다. 다시 선택하세요.", "選択したファイルが準備中に変更されました。もう一度選択してください。"),
    "The selected file changed or ended during upload." to listOf("The selected file changed or ended during upload.", "Faili iliyochaguliwa ilibadilika au ilikatika wakati wa kupakia.", "Le fichier sélectionné a changé ou s’est terminé pendant l’envoi.", "تغيّر الملف المحدد أو انتهى أثناء الرفع.", "O ficheiro selecionado mudou ou terminou durante o envio.", "El archivo seleccionado cambió o terminó durante la subida.", "所选文件在上传过程中发生变化或已结束。", "所選檔案在上傳過程中發生變化或已結束。", "업로드 중 선택한 파일이 변경되었거나 끝났습니다.", "アップロード中に選択したファイルが変更されたか、終了しました。"),
    "Cloud attachment upload failed." to listOf("Cloud attachment upload failed.", "Upakiaji wa kiambatisho kwenye wingu umeshindwa.", "Échec de l’envoi de la pièce jointe vers le cloud.", "فشل رفع المرفق إلى السحابة.", "Falha no envio do anexo para a nuvem.", "Falló la subida del adjunto a la nube.", "云端附件上传失败。", "雲端附件上傳失敗。", "클라우드 첨부 파일 업로드에 실패했습니다.", "クラウドへの添付ファイルのアップロードに失敗しました。"),
    "Cloud attachment download failed." to listOf("Cloud attachment download failed.", "Upakuaji wa kiambatisho kutoka wingu umeshindwa.", "Échec du téléchargement de la pièce jointe depuis le cloud.", "فشل تنزيل المرفق من السحابة.", "Falha na transferência do anexo da nuvem.", "Falló la descarga del adjunto desde la nube.", "云端附件下载失败。", "雲端附件下載失敗。", "클라우드 첨부 파일 다운로드에 실패했습니다.", "クラウドの添付ファイルのダウンロードに失敗しました。"),
    "Downloaded attachment is incomplete; it can be resumed." to listOf("Downloaded attachment is incomplete; it can be resumed.", "Kiambatisho kilichopakuliwa hakijakamilika; kinaweza kuendelezwa.", "La pièce jointe téléchargée est incomplète ; le téléchargement peut être repris.", "المرفق الذي تم تنزيله غير مكتمل؛ يمكن استئنافه.", "O anexo transferido está incompleto; pode ser retomado.", "El adjunto descargado está incompleto; se puede reanudar.", "已下载的附件不完整，可以继续下载。", "已下載的附件不完整，可以繼續下載。", "다운로드한 첨부 파일이 완전하지 않습니다. 이어서 받을 수 있습니다.", "ダウンロードした添付ファイルは不完全です。再開できます。"),
    "Other participant" to listOf("Other participant", "Mshiriki mwingine", "Autre participant", "المشارك الآخر", "Outro participante", "Otro participante", "对方", "對方", "상대방", "相手"),
    "HangOwler owl" to listOf("HangOwler owl", "Bundi wa HangOwler", "Hibou HangOwler", "بومة HangOwler", "Coruja do HangOwler", "Búho de HangOwler", "HangOwler 猫头鹰", "HangOwler 貓頭鷹", "HangOwler 부엉이", "HangOwler のフクロウ"),
    "Version" to listOf("Version", "Toleo", "Version", "الإصدار", "Versão", "Versión", "版本", "版本", "버전", "バージョン"),
    "Incoming" to listOf("Incoming", "Inayoingia", "Entrant", "واردة", "Recebida", "Entrante", "来电", "來電", "수신", "着信"),
    "Outgoing" to listOf("Outgoing", "Inayotoka", "Sortant", "صادرة", "Realizada", "Saliente", "拨出", "撥出", "발신", "発信"),
    "Missed" to listOf("Missed", "Iliyokosekana", "Manqué", "فائتة", "Perdida", "Perdida", "未接", "未接", "부재중", "不在着信"),
    "Completed" to listOf("Completed", "Imekamilika", "Terminé", "مكتملة", "Concluída", "Completada", "已完成", "已完成", "완료", "完了"),
    "Declined" to listOf("Declined", "Imekataliwa", "Refusé", "مرفوضة", "Recusada", "Rechazada", "已拒绝", "已拒絕", "거절됨", "拒否"),
    "Busy" to listOf("Busy", "Shughuli", "Occupé", "مشغول", "Ocupado", "Ocupado", "忙碌", "忙碌", "통화 중", "通話中"),
    "Failed" to listOf("Failed", "Imeshindwa", "Échec", "فشلت", "Falhou", "Fallida", "失败", "失敗", "실패", "失敗"),
    "YYYY-MM-DD HH:MM" to listOf("YYYY-MM-DD HH:MM", "YYYY-MM-DD HH:MM", "YYYY-MM-DD HH:MM", "YYYY-MM-DD HH:MM", "YYYY-MM-DD HH:MM", "YYYY-MM-DD HH:MM", "YYYY-MM-DD HH:MM", "YYYY-MM-DD HH:MM", "YYYY-MM-DD HH:MM", "YYYY-MM-DD HH:MM"),
    "A call is already in progress." to listOf("A call is already in progress.", "Tayari kuna simu inayoendelea.", "Un appel est déjà en cours.", "هناك مكالمة جارية بالفعل.", "Já existe uma chamada em curso.", "Ya hay una llamada en curso.", "已有通话正在进行。", "已有通話正在進行。", "이미 통화가 진행 중입니다.", "すでに通話中です。"),
    "Audio call" to listOf("Audio call", "Simu ya sauti", "Appel audio", "مكالمة صوتية", "Chamada de áudio", "Llamada de audio", "语音通话", "語音通話", "음성 통화", "音声通話"),
    "Avoid mobile-data charges when downloading APK updates." to listOf("Avoid mobile-data charges when downloading APK updates.", "Epuka gharama za data ya simu unapopakua masasisho ya APK.", "Évitez les frais de données mobiles lors du téléchargement des mises à jour APK.", "تجنب رسوم بيانات الهاتف عند تنزيل تحديثات APK.", "Evita custos de dados móveis ao transferir atualizações APK.", "Evita cargos de datos móviles al descargar actualizaciones APK.", "下载 APK 更新时避免使用移动数据产生费用。", "下載 APK 更新時避免使用行動數據產生費用。", "APK 업데이트를 다운로드할 때 모바일 데이터 요금을 피하세요.", "APK アップデートのダウンロード時にモバイルデータ料金が発生しないようにします。")
)

private fun appTextCommonPart13(): Map<String, List<String>> = mapOf(
    "Call details are not ready yet. Try again in a moment." to listOf("Call details are not ready yet. Try again in a moment.", "Maelezo ya simu bado hayajapatikana. Jaribu tena baada ya muda mfupi.", "Les détails de l’appel ne sont pas encore prêts. Réessayez dans un instant.", "تفاصيل المكالمة غير جاهزة بعد. حاول مرة أخرى بعد قليل.", "Os detalhes da chamada ainda não estão prontos. Tenta novamente daqui a pouco.", "Los detalles de la llamada aún no están listos. Inténtalo de nuevo en un momento.", "通话信息尚未准备好，请稍后重试。", "通話資訊尚未準備好，請稍後再試。", "통화 정보가 아직 준비되지 않았습니다. 잠시 후 다시 시도하세요.", "通話の詳細はまだ準備できていません。少し待ってからもう一度お試しください。"),
    "Call history unavailable" to listOf("Call history unavailable", "Historia ya simu haipatikani", "Historique des appels indisponible", "سجل المكالمات غير متاح", "Histórico de chamadas indisponível", "El historial de llamadas no está disponible", "通话记录不可用", "通話記錄無法使用", "통화 기록을 사용할 수 없습니다", "通話履歴を利用できません"),
    "Check for updates" to listOf("Check for updates", "Angalia masasisho", "Rechercher des mises à jour", "التحقق من وجود تحديثات", "Procurar atualizações", "Buscar actualizaciones", "检查更新", "檢查更新", "업데이트 확인", "アップデートを確認"),
    "Conversation options" to listOf("Conversation options", "Chaguo za mazungumzo", "Options de la conversation", "خيارات المحادثة", "Opções da conversa", "Opciones de conversación", "聊天选项", "聊天選項", "대화 옵션", "会話のオプション"),
    "Coordinates: " to listOf("Coordinates: ", "Viwianishi: ", "Coordonnées : ", "الإحداثيات: ", "Coordenadas: ", "Coordenadas: ", "坐标：", "座標：", "좌표: ", "座標: "),
    "Delete message" to listOf("Delete message", "Futa ujumbe", "Supprimer le message", "حذف الرسالة", "Eliminar mensagem", "Eliminar mensaje", "删除消息", "刪除訊息", "메시지 삭제", "メッセージを削除"),
    "Disappearing messages" to listOf("Disappearing messages", "Ujumbe unaopotea", "Messages éphémères", "الرسائل ذاتية الاختفاء", "Mensagens temporárias", "Mensajes temporales", "阅后即焚消息", "限時訊息", "사라지는 메시지", "消えるメッセージ"),
    "Edit message" to listOf("Edit message", "Hariri ujumbe", "Modifier le message", "تعديل الرسالة", "Editar mensagem", "Editar mensaje", "编辑消息", "編輯訊息", "메시지 수정", "メッセージを編集"),
    "Group members" to listOf("Group members", "Wanachama wa kikundi", "Membres du groupe", "أعضاء المجموعة", "Membros do grupo", "Miembros del grupo", "群组成员", "群組成員", "그룹 멤버", "グループメンバー"),
    "HANGOWLER" to listOf("HANGOWLER", "HANGOWLER", "HANGOWLER", "HANGOWLER", "HANGOWLER", "HANGOWLER", "HANGOWLER", "HANGOWLER", "HANGOWLER", "HANGOWLER"),
    "HANGOWLER USERS" to listOf("HANGOWLER USERS", "WATUMIAJI WA HANGOWLER", "UTILISATEURS HANGOWLER", "مستخدمو HANGOWLER", "UTILIZADORES HANGOWLER", "USUARIOS DE HANGOWLER", "HANGOWLER 用户", "HANGOWLER 使用者", "HANGOWLER 사용자", "HANGOWLER ユーザー"),
    "Online" to listOf("Online", "Mtandaoni", "En ligne", "متصل", "Online", "En línea", "在线", "線上", "온라인", "オンライン"),
    "Offline" to listOf("Offline", "Hayupo mtandaoni", "Hors ligne", "غير متصل", "Offline", "Desconectado", "离线", "離線", "오프라인", "オフライン"),
    "Idle" to listOf("Idle", "Hali ya kusubiri", "Inactif", "خامل", "Inativo", "Inactivo", "空闲", "閒置", "자리 비움", "離席中"),
    "HangOwler conversation" to listOf("HangOwler conversation", "Mazungumzo ya HangOwler", "Conversation HangOwler", "محادثة HangOwler", "Conversa HangOwler", "Conversación de HangOwler", "HangOwler 聊天", "HangOwler 聊天", "HangOwler 대화", "HangOwler の会話"),
    "HangOwler user" to listOf("HangOwler user", "Mtumiaji wa HangOwler", "Utilisateur HangOwler", "مستخدم HangOwler", "Utilizador HangOwler", "Usuario de HangOwler", "HangOwler 用户", "HangOwler 使用者", "HangOwler 사용자", "HangOwler ユーザー"),
    "Install" to listOf("Install", "Sakinisha", "Installer", "تثبيت", "Instalar", "Instalar", "安装", "安裝", "설치", "インストール"),
    "Invite people by their public HangOwler username. You can add more members later, up to 250 participants." to listOf("Invite people by their public HangOwler username. You can add more members later, up to 250 participants.", "Alika watu kwa kutumia jina lao la mtumiaji la HangOwler. Unaweza kuongeza wanachama zaidi baadaye, hadi washiriki 250.", "Invitez des personnes avec leur nom d’utilisateur public HangOwler. Vous pourrez ajouter d’autres membres plus tard, jusqu’à 250 participants.", "ادعُ الأشخاص باستخدام اسم مستخدم HangOwler العام. يمكنك إضافة المزيد لاحقًا، بحد أقصى 250 مشاركًا.", "Convida pessoas pelo nome de utilizador público do HangOwler. Podes adicionar mais membros depois, até 250 participantes.", "Invita a personas con su nombre de usuario público de HangOwler. Puedes añadir más miembros después, hasta 250 participantes.", "使用对方公开的 HangOwler 用户名邀请。之后还可添加成员，最多 250 人。", "使用對方公開的 HangOwler 使用者名稱邀請。之後還可新增成員，最多 250 人。", "공개 HangOwler 사용자 이름으로 초대하세요. 나중에 최대 250명까지 더 추가할 수 있습니다.", "公開 HangOwler ユーザー名で招待します。後から最大 250 人までメンバーを追加できます。"),
    "Invite username" to listOf("Invite username", "Jina la mtumiaji la mwaliko", "Nom d’utilisateur à inviter", "اسم المستخدم للدعوة", "Nome de utilizador para convidar", "Nombre de usuario para invitar", "邀请用户名", "邀請使用者名稱", "초대할 사용자 이름", "招待するユーザー名"),
    "Keep this update reminder preference on this device." to listOf("Keep this update reminder preference on this device.", "Hifadhi mpangilio huu wa vikumbusho vya masasisho kwenye kifaa hiki.", "Conservez ce réglage de rappel de mise à jour sur cet appareil.", "احتفظ بإعداد تذكير التحديث هذا على هذا الجهاز.", "Manter esta preferência de lembrete de atualização neste dispositivo.", "Mantén esta preferencia de recordatorio de actualización en este dispositivo.", "在此设备上保留此更新提醒偏好设置。", "在此裝置上保留此更新提醒偏好設定。", "이 업데이트 알림 설정을 이 기기에 저장합니다.", "この更新リマインダー設定をこの端末に保存します。"),
    "Keep your public profile up to date." to listOf("Keep your public profile up to date.", "Sasisha wasifu wako wa umma.", "Gardez votre profil public à jour.", "حافظ على تحديث ملفك الشخصي العام.", "Mantém o teu perfil público atualizado.", "Mantén actualizado tu perfil público.", "保持公开个人资料为最新状态。", "保持公開個人資料為最新狀態。", "공개 프로필을 최신 상태로 유지하세요.", "公開プロフィールを最新の状態に保ちましょう。"),
    "Loading call history" to listOf("Loading call history", "Inapakia historia ya simu", "Chargement de l’historique des appels", "جارٍ تحميل سجل المكالمات", "A carregar o histórico de chamadas", "Cargando el historial de llamadas", "正在加载通话记录", "正在載入通話記錄", "통화 기록을 불러오는 중", "通話履歴を読み込み中"),
    "Loading privacy settings…" to listOf("Loading privacy settings…", "Inapakia mipangilio ya faragha…", "Chargement des paramètres de confidentialité…", "جارٍ تحميل إعدادات الخصوصية…", "A carregar as definições de privacidade…", "Cargando la configuración de privacidad…", "正在加载隐私设置…", "正在載入隱私設定…", "개인정보 보호 설정을 불러오는 중…", "プライバシー設定を読み込み中…"),
    "Messages couldn't load" to listOf("Messages couldn't load", "Ujumbe haukuweza kupakiwa", "Impossible de charger les messages", "تعذر تحميل الرسائل", "Não foi possível carregar as mensagens", "No se pudieron cargar los mensajes", "无法加载消息", "無法載入訊息", "메시지를 불러오지 못했습니다", "メッセージを読み込めませんでした"),
    "More contact actions" to listOf("More contact actions", "Vitendo zaidi vya mwasiliani", "Autres actions sur le contact", "مزيد من إجراءات جهة الاتصال", "Mais ações do contacto", "Más acciones del contacto", "更多联系人操作", "更多聯絡人操作", "연락처 추가 작업", "連絡先のその他の操作"),
    "Notifications" to listOf("Notifications", "Arifa", "Notifications", "الإشعارات", "Notificações", "Notificaciones", "通知", "通知", "알림", "通知"),
    "Orion-inspired app update experience" to listOf("Orion-inspired app update experience", "Uzoefu wa masasisho ya programu unaotumia Orion", "Expérience de mise à jour de l’application inspirée d’Orion", "تجربة تحديث تطبيق مستوحاة من Orion", "Experiência de atualização da aplicação inspirada no Orion", "Experiencia de actualización de la aplicación inspirada en Orion", "采用 Orion 风格的应用更新体验", "採用 Orion 風格的應用程式更新體驗", "Orion 스타일의 앱 업데이트 환경", "Orion を取り入れたアプリ更新体験"),
    "Reason" to listOf("Reason", "Sababu", "Raison", "السبب", "Motivo", "Motivo", "原因", "原因", "이유", "理由"),
    "Remind me later" to listOf("Remind me later", "Nikumbushe baadaye", "Me le rappeler plus tard", "ذكّرني لاحقًا", "Lembrar-me mais tarde", "Recordármelo más tarde", "稍后提醒我", "稍後提醒我", "나중에 알림", "後で通知する"),
    "Remove" to listOf("Remove", "Ondoa", "Supprimer", "إزالة", "Remover", "Quitar", "移除", "移除", "삭제", "削除"),
    "Replying to" to listOf("Replying to", "Unamjibu", "En réponse à", "ردًا على", "A responder a", "Respondiendo a", "回复", "回覆", "답장 대상", "返信先"),
    "Replying to: " to listOf("Replying to: ", "Unamjibu: ", "En réponse à : ", "ردًا على: ", "A responder a: ", "Respondiendo a: ", "回复：", "回覆：", "답장 대상: ", "返信先: "),
    "Report group" to listOf("Report group", "Ripoti kikundi", "Signaler le groupe", "الإبلاغ عن المجموعة", "Denunciar grupo", "Denunciar grupo", "举报群组", "檢舉群組", "그룹 신고", "グループを報告"),
    "Leave group" to listOf("Leave group", "Ondoka kwenye kikundi", "Quitter le groupe", "مغادرة المجموعة", "Sair do grupo", "Salir del grupo", "退出群组", "退出群組", "그룹 나가기", "グループを退出"),
    "Leave this group?" to listOf("Leave this group?", "Ondoka kwenye kikundi hiki?", "Quitter ce groupe ?", "هل تريد مغادرة هذه المجموعة؟", "Sair deste grupo?", "¿Salir de este grupo?", "要退出此群组吗？", "要退出此群組嗎？", "이 그룹에서 나갈까요?", "このグループを退出しますか？"),
    "You will stop receiving messages from this group. You can be invited back." to listOf("You will stop receiving messages from this group. You can be invited back.", "Hutapokea tena ujumbe wa kikundi hiki. Unaweza kualikwa tena.", "Vous ne recevrez plus les messages de ce groupe. Vous pouvez être invité à nouveau.", "لن تتلقى رسائل هذه المجموعة بعد الآن. يمكن دعوتك مجددًا.", "Você deixará de receber mensagens deste grupo. Você pode ser convidado de volta.", "Dejarás de recibir mensajes de este grupo. Pueden volver a invitarte.", "你将不再收到此群组的消息。你可以被重新邀请。", "你將不再收到此群組的訊息。你可以被重新邀請。", "이 그룹의 메시지를 더 이상 받지 않습니다. 다시 초대받을 수 있습니다.", "このグループのメッセージを受信しなくなります。再度招待されることもできます。"),
    "Say hello and start the conversation" to listOf("Say hello and start the conversation", "Salimia na uanze mazungumzo", "Dites bonjour et commencez la conversation", "ألقِ التحية وابدأ المحادثة", "Diz olá e começa a conversa", "Saluda y comienza la conversación", "打个招呼，开始聊天", "打聲招呼，開始聊天", "인사를 건네고 대화를 시작하세요", "挨拶して会話を始めましょう"),
    "Sending invitation…" to listOf("Sending invitation…", "Inatuma mwaliko…", "Envoi de l’invitation…", "جارٍ إرسال الدعوة…", "A enviar o convite…", "Enviando invitación…", "正在发送邀请…", "正在傳送邀請…", "초대 보내는 중…", "招待を送信中…")
)

private fun appTextCommonPart14(): Map<String, List<String>> = mapOf(
    "Current App Lock credential" to listOf("Current App Lock credential", "Kitambulisho cha sasa cha kufuli ya programu", "Identifiant actuel du verrouillage de l’application", "بيانات اعتماد قفل التطبيق الحالية", "Credencial atual do bloqueio da aplicação", "Credencial actual del bloqueo de la aplicación", "当前应用锁凭据", "目前的應用程式鎖定憑證", "현재 앱 잠금 자격 증명", "現在のアプリロック認証情報"),
    "Choose lock type" to listOf("Choose lock type", "Chagua aina ya kufuli", "Choisissez le type de verrouillage", "اختر نوع القفل", "Escolhe o tipo de bloqueio", "Elige el tipo de bloqueo", "选择锁定类型", "選擇鎖定類型", "잠금 유형 선택", "ロックの種類を選択"),
    "Create 6-digit PIN" to listOf("Create 6-digit PIN", "Tengeneza PIN ya tarakimu 6", "Créer un code PIN à 6 chiffres", "أنشئ رقم PIN مكوّنًا من 6 أرقام", "Criar PIN de 6 dígitos", "Crear PIN de 6 dígitos", "创建 6 位数 PIN", "建立 6 位數 PIN", "6자리 PIN 만들기", "6 桁の PIN を作成"),
    "Confirm 6-digit PIN" to listOf("Confirm 6-digit PIN", "Thibitisha PIN ya tarakimu 6", "Confirmer le code PIN à 6 chiffres", "أكّد رقم PIN المكوّن من 6 أرقام", "Confirmar PIN de 6 dígitos", "Confirmar PIN de 6 dígitos", "确认 6 位数 PIN", "確認 6 位數 PIN", "6자리 PIN 확인", "6 桁の PIN を確認"),
    "Create password (8+ characters)" to listOf("Create password (8+ characters)", "Tengeneza nenosiri (herufi 8 au zaidi)", "Créer un mot de passe (8 caractères ou plus)", "أنشئ كلمة مرور (8 أحرف أو أكثر)", "Criar palavra-passe (8+ caracteres)", "Crear contraseña (8+ caracteres)", "创建密码（至少 8 个字符）", "建立密碼（至少 8 個字元）", "비밀번호 만들기(8자 이상)", "パスワードを作成（8 文字以上）"),
    "Sign in securely with your email. Your email is private and is never your public username." to listOf("Sign in securely with your email. Your email is private and is never your public username.", "Ingia kwa usalama ukitumia barua pepe yako. Barua pepe yako ni ya faragha na haitakuwa jina lako la umma.", "Connectez-vous en toute sécurité avec votre adresse e-mail. Elle reste privée et ne devient jamais votre nom d’utilisateur public.", "سجّل الدخول بأمان باستخدام بريدك الإلكتروني. يظل بريدك خاصًا ولا يُستخدم أبدًا كاسم مستخدم عام.", "Inicia sessão com segurança usando o teu e-mail. O teu e-mail é privado e nunca será o teu nome de utilizador público.", "Inicia sesión de forma segura con tu correo. Tu correo es privado y nunca será tu nombre de usuario público.", "使用电子邮件安全登录。邮箱仅供私人使用，绝不会作为公开用户名。", "使用電子郵件安全登入。電子郵件僅供私人使用，絕不會作為公開使用者名稱。", "이메일로 안전하게 로그인하세요. 이메일은 비공개이며 공개 사용자 이름으로 사용되지 않습니다.", "メールアドレスで安全にログインします。メールアドレスは非公開で、公開ユーザー名にはなりません。"),
    "Sign out of this device. Your HangOwler account will not be deleted." to listOf("Sign out of this device. Your HangOwler account will not be deleted.", "Ondoka kwenye kifaa hiki. Akaunti yako ya HangOwler haitafutwa.", "Déconnectez-vous de cet appareil. Votre compte HangOwler ne sera pas supprimé.", "سجّل الخروج من هذا الجهاز. لن يتم حذف حساب HangOwler الخاص بك.", "Termina sessão neste dispositivo. A tua conta HangOwler não será eliminada.", "Cierra sesión en este dispositivo. Tu cuenta de HangOwler no se eliminará.", "退出此设备上的登录。你的 HangOwler 账户不会被删除。", "登出此裝置。你的 HangOwler 帳戶不會被刪除。", "이 기기에서 로그아웃합니다. HangOwler 계정은 삭제되지 않습니다.", "この端末からログアウトします。HangOwler アカウントは削除されません。"),
    "Syncing your calls from your account…" to listOf("Syncing your calls from your account…", "Inasawazisha simu zako kutoka kwenye akaunti yako…", "Synchronisation de vos appels depuis votre compte…", "جارٍ مزامنة مكالماتك من حسابك…", "A sincronizar as tuas chamadas a partir da conta…", "Sincronizando tus llamadas desde tu cuenta…", "正在从你的账户同步通话记录…", "正在從你的帳戶同步通話記錄…", "계정에서 통화 기록을 동기화하는 중…", "アカウントから通話履歴を同期中…"),
    "Telegram X-inspired notification controls. These preferences are stored on this device." to listOf("Telegram X-inspired notification controls. These preferences are stored on this device.", "Vidhibiti vya arifa vilivyochochewa na Telegram X. Mapendeleo haya huhifadhiwa kwenye kifaa hiki.", "Commandes de notification inspirées de Telegram X. Ces préférences sont enregistrées sur cet appareil.", "عناصر تحكم في الإشعارات مستوحاة من Telegram X. تُحفظ هذه التفضيلات على هذا الجهاز.", "Controlos de notificações inspirados no Telegram X. Estas preferências são guardadas neste dispositivo.", "Controles de notificaciones inspirados en Telegram X. Estas preferencias se guardan en este dispositivo.", "受 Telegram X 启发的通知控制选项。这些偏好设置保存在此设备上。", "受 Telegram X 啟發的通知控制選項。這些偏好設定會儲存在此裝置上。", "Telegram X에서 영감을 받은 알림 제어 기능입니다. 이 설정은 이 기기에 저장됩니다.", "Telegram X に着想を得た通知コントロールです。これらの設定はこの端末に保存されます。"),
    "Update Center" to listOf("Update Center", "Kituo cha masasisho", "Centre de mises à jour", "مركز التحديثات", "Centro de atualizações", "Centro de actualizaciones", "更新中心", "更新中心", "업데이트 센터", "アップデートセンター"),
    "Video call" to listOf("Video call", "Simu ya video", "Appel vidéo", "مكالمة فيديو", "Chamada de vídeo", "Videollamada", "视频通话", "視訊通話", "영상 통화", "ビデオ通話"),
    "Voice and video calls are unavailable in group conversations." to listOf("Voice and video calls are unavailable in group conversations.", "Simu za sauti na video hazipatikani kwenye mazungumzo ya kikundi.", "Les appels audio et vidéo ne sont pas disponibles dans les conversations de groupe.", "المكالمات الصوتية والمرئية غير متاحة في المحادثات الجماعية.", "As chamadas de áudio e vídeo não estão disponíveis em conversas de grupo.", "Las llamadas de audio y vídeo no están disponibles en conversaciones grupales.", "群组聊天暂不支持语音和视频通话。", "群組聊天目前不支援語音和視訊通話。", "그룹 대화에서는 음성 및 영상 통화를 사용할 수 없습니다.", "グループチャットでは音声通話とビデオ通話を利用できません。"),
    "Waiting for the other participant’s video…" to listOf("Waiting for the other participant’s video…", "Inasubiri video ya mshiriki mwingine…", "En attente de la vidéo de l’autre participant…", "في انتظار فيديو المشارك الآخر…", "À espera do vídeo do outro participante…", "Esperando el vídeo del otro participante…", "正在等待对方的视频…", "正在等待對方的視訊…", "상대방의 영상을 기다리는 중…", "相手の映像を待っています…"),
    "Wi-Fi only downloads" to listOf("Wi-Fi only downloads", "Vipakuliwa vya Wi-Fi pekee", "Téléchargements en Wi-Fi uniquement", "التنزيل عبر Wi-Fi فقط", "Transferências apenas por Wi-Fi", "Descargas solo por Wi-Fi", "仅通过 Wi-Fi 下载", "僅透過 Wi-Fi 下載", "Wi-Fi로만 다운로드", "Wi-Fi のみでダウンロード"),
    "Download network" to listOf("Download network", "Mtandao wa kupakua", "Réseau de téléchargement", "شبكة التنزيل", "Rede de transferência", "Red de descarga", "下载网络", "下載網路", "다운로드 네트워크", "ダウンロードネットワーク"),
    "Wi-Fi only" to listOf("Wi-Fi only", "Wi-Fi pekee", "Wi-Fi uniquement", "Wi-Fi فقط", "Apenas Wi-Fi", "Solo Wi-Fi", "仅限 Wi-Fi", "僅限 Wi-Fi", "Wi-Fi만", "Wi-Fi のみ"),
    "Wi-Fi + mobile data" to listOf("Wi-Fi + mobile data", "Wi-Fi + data ya simu", "Wi-Fi + données mobiles", "Wi-Fi + بيانات الهاتف", "Wi-Fi + dados móveis", "Wi-Fi + datos móviles", "Wi-Fi + 移动数据", "Wi-Fi + 行動數據", "Wi-Fi + 모바일 데이터", "Wi-Fi + モバイルデータ"),
    "Updates download on Wi-Fi only. Mobile data is not used." to listOf("Updates download on Wi-Fi only. Mobile data is not used.", "Masasisho hupakuliwa kwa Wi-Fi pekee. Data ya simu haitatumika.", "Les mises à jour se téléchargent uniquement en Wi-Fi. Les données mobiles ne sont pas utilisées.", "تُنزّل التحديثات عبر Wi-Fi فقط. لن تُستخدم بيانات الهاتف.", "As atualizações são transferidas apenas por Wi-Fi. Os dados móveis não são usados.", "Las actualizaciones se descargan solo por Wi-Fi. No se usan datos móviles.", "更新仅通过 Wi-Fi 下载，不使用移动数据。", "更新僅透過 Wi-Fi 下載，不使用行動數據。", "업데이트는 Wi-Fi로만 다운로드되며 모바일 데이터는 사용하지 않습니다.", "アップデートは Wi-Fi のみでダウンロードされ、モバイルデータは使用しません。"),
    "Updates can download over Wi-Fi or mobile data. Your carrier may charge for data." to listOf("Updates can download over Wi-Fi or mobile data. Your carrier may charge for data.", "Masasisho yanaweza kupakuliwa kwa Wi-Fi au data ya simu. Mtoa huduma wako anaweza kutoza data.", "Les mises à jour peuvent être téléchargées en Wi-Fi ou via les données mobiles. Votre opérateur peut facturer les données.", "يمكن تنزيل التحديثات عبر Wi-Fi أو بيانات الهاتف. قد يفرض مشغل الشبكة رسومًا على البيانات.", "As atualizações podem ser transferidas por Wi-Fi ou dados móveis. A operadora pode cobrar pelos dados.", "Las actualizaciones pueden descargarse por Wi-Fi o datos móviles. Tu operador puede cobrarte por los datos.", "更新可通过 Wi-Fi 或移动数据下载。运营商可能会收取流量费用。", "更新可透過 Wi-Fi 或行動數據下載。電信業者可能會收取數據費用。", "업데이트는 Wi-Fi 또는 모바일 데이터로 다운로드할 수 있습니다. 통신사 데이터 요금이 부과될 수 있습니다.", "アップデートは Wi-Fi またはモバイルデータでダウンロードできます。通信事業者のデータ料金が発生する場合があります。"),
    "You can also finish now and invite members later." to listOf("You can also finish now and invite members later.", "Unaweza pia kumaliza sasa na kuwaalika wanachama baadaye.", "Vous pouvez aussi terminer maintenant et inviter des membres plus tard.", "يمكنك أيضًا الانتهاء الآن ودعوة الأعضاء لاحقًا.", "Também podes terminar agora e convidar membros mais tarde.", "También puedes terminar ahora e invitar a miembros más tarde.", "你也可以现在完成，稍后再邀请成员。", "你也可以現在完成，稍後再邀請成員。", "지금 완료하고 나중에 멤버를 초대할 수도 있습니다.", "今すぐ完了して、後からメンバーを招待することもできます。"),
    "Your call history will appear here on every device." to listOf("Your call history will appear here on every device.", "Historia ya simu zako itaonekana hapa kwenye kila kifaa.", "Votre historique d’appels apparaîtra ici sur tous vos appareils.", "سيظهر سجل مكالماتك هنا على جميع أجهزتك.", "O teu histórico de chamadas aparecerá aqui em todos os dispositivos.", "Tu historial de llamadas aparecerá aquí en todos los dispositivos.", "你的通话记录会显示在每台设备的此处。", "你的通話記錄會顯示在每台裝置的此處。", "모든 기기에서 통화 기록을 여기서 볼 수 있습니다.", "通話履歴はすべての端末でここに表示されます。"),
    "Your details" to listOf("Your details", "Taarifa zako", "Vos informations", "تفاصيلك", "Os teus dados", "Tus datos", "你的资料", "你的資料", "내 정보", "あなたの情報"),
    "Your email remains private" to listOf("Your email remains private", "Barua pepe yako inabaki kuwa ya faragha", "Votre adresse e-mail reste privée", "يبقى بريدك الإلكتروني خاصًا", "O teu e-mail continua privado", "Tu correo electrónico sigue siendo privado", "你的电子邮件仍为私密信息", "你的電子郵件仍為私人資訊", "이메일은 계속 비공개로 유지됩니다", "メールアドレスは引き続き非公開です"),
    "Your location is never shared until you request access, a recipient approves, and you choose to share. You can stop sharing at any time." to listOf("Your location is never shared until you request access, a recipient approves, and you choose to share. You can stop sharing at any time.", "Mahali ulipo hashirikishwi hadi uombe ruhusa, mpokeaji aidhinishe, na uchague kushiriki. Unaweza kusitisha kushiriki wakati wowote.", "Votre position n’est jamais partagée avant que vous demandiez l’accès, que le destinataire l’approuve et que vous choisissiez de la partager. Vous pouvez arrêter le partage à tout moment.", "لا تتم مشاركة موقعك مطلقًا حتى تطلب الإذن ويوافق المستلم وتختار أنت المشاركة. يمكنك إيقاف المشاركة في أي وقت.", "A tua localização nunca é partilhada até pedires acesso, o destinatário aprovar e escolheres partilhar. Podes parar a partilha a qualquer momento.", "Tu ubicación nunca se comparte hasta que solicites acceso, el destinatario lo apruebe y tú elijas compartirla. Puedes dejar de compartir en cualquier momento.", "只有在你请求访问、接收者批准且你选择共享后，才会共享你的位置。你可以随时停止共享。", "只有在你要求存取、接收者核准且你選擇分享後，才會分享你的位置。你可以隨時停止分享。", "위치 접근을 요청하고 수신자가 승인한 뒤 사용자가 공유를 선택하기 전까지 위치는 공유되지 않습니다. 언제든 공유를 중지할 수 있습니다.", "アクセスをリクエストし、受信者が承認し、あなたが共有を選択するまで位置情報は共有されません。いつでも共有を停止できます。"),
    "Your username" to listOf("Your username", "Jina lako la mtumiaji", "Votre nom d’utilisateur", "اسم المستخدم الخاص بك", "O teu nome de utilizador", "Tu nombre de usuario", "你的用户名", "你的使用者名稱", "사용자 이름", "ユーザー名"),
    "Call ringtone" to listOf("Call ringtone", "Mlio wa simu", "Sonnerie des appels", "نغمة رنين المكالمات", "Toque de chamada", "Tono de llamada", "来电铃声", "來電鈴聲", "전화 벨소리", "着信音"),
    "For message notifications only" to listOf("For message notifications only", "Kwa arifa za ujumbe pekee", "Pour les notifications de messages uniquement", "لإشعارات الرسائل فقط", "Apenas para notificações de mensagens", "Solo para notificaciones de mensajes", "仅用于消息通知", "僅用於訊息通知", "메시지 알림 전용", "メッセージ通知専用"),
    "@" to listOf("@", "@", "@", "@", "@", "@", "@", "@", "@", "@"),
    "Welcome to HangOwler" to listOf("Welcome to HangOwler", "Karibu HangOwler", "Bienvenue sur HangOwler", "مرحبًا بك في HangOwler", "Bem-vindo ao HangOwler", "Bienvenido a HangOwler", "欢迎使用 HangOwler", "歡迎使用 HangOwler", "HangOwler에 오신 것을 환영합니다", "HangOwlerへようこそ"),
    "Connect. Discover. Hang Out." to listOf("Connect. Discover. Hang Out.", "Ungana. Gundua. Pumzika.", "Connectez-vous. Découvrez. Sortez.", "تواصل. اكتشف. استمتع.", "Liga-te. Descobre. Convive.", "Conecta. Descubre. Pasa el rato.", "连接。探索。一起畅聊。", "連結。探索。一起交流。", "연결하세요. 발견하세요. 함께 즐기세요.", "つながる。発見する。楽しむ。"),
    "⌄" to listOf("⌄", "⌄", "⌄", "⌄", "⌄", "⌄", "⌄", "⌄", "⌄", "⌄"),
    "✓" to listOf("✓", "✓", "✓", "✓", "✓", "✓", "✓", "✓", "✓", "✓"),
    "Original HangOwler password" to listOf("Original HangOwler password", "Nenosiri la awali la HangOwler", "Mot de passe HangOwler d’origine", "كلمة مرور HangOwler الأصلية", "Palavra-passe original do HangOwler", "Contraseña original de HangOwler", "原 HangOwler 密码", "原始 HangOwler 密碼", "기존 HangOwler 비밀번호", "元のHangOwlerパスワード"),
    "Enter your original HangOwler password below, then tap Sign in again to finish upgrading your account." to listOf("Enter your original HangOwler password below, then tap Sign in again to finish upgrading your account.", "Weka nenosiri lako la awali la HangOwler hapa chini, kisha uguse Ingia tena ili kukamilisha uboreshaji wa akaunti yako.", "Saisissez ci-dessous votre mot de passe HangOwler d’origine, puis appuyez de nouveau sur Se connecter pour terminer la mise à niveau de votre compte.", "أدخل كلمة مرور HangOwler الأصلية أدناه، ثم اضغط على تسجيل الدخول مرة أخرى لإكمال ترقية حسابك.", "Introduza abaixo a sua palavra-passe original do HangOwler e toque novamente em Iniciar sessão para concluir a atualização da conta.", "Introduce abajo tu contraseña original de HangOwler y toca Iniciar sesión otra vez para terminar de actualizar tu cuenta.", "请在下方输入您原来的 HangOwler 密码，然后再次点按登录以完成账户升级。", "請在下方輸入您原本的 HangOwler 密碼，然後再次點選登入以完成帳戶升級。", "아래에 기존 HangOwler 비밀번호를 입력한 다음 다시 로그인을 눌러 계정 업그레이드를 완료하세요.", "以下に元のHangOwlerパスワードを入力し、もう一度ログインをタップしてアカウントのアップグレードを完了してください。")
)

private fun appTextCommonPart15(): Map<String, List<String>> = mapOf(
    "Discover" to listOf("Discover", "Gundua", "Découvrir", "اكتشف", "Descobrir", "Descubrir", "发现", "探索", "둘러보기", "見つける"),
    "Events" to listOf("Events", "Matukio", "Événements", "الفعاليات", "Eventos", "Eventos", "活动", "活動", "이벤트", "イベント"),
    "Discover is on its way" to listOf("Discover is on its way", "Gundua linakuja", "Découvrir arrive bientôt", "قسم «اكتشف» قادم قريبًا", "Descobrir está a caminho", "Descubrir llegará pronto", "发现功能即将上线", "探索功能即將推出", "둘러보기가 곧 제공됩니다", "「見つける」は近日公開です"),
    "Late-night spots and people nearby will appear here once this feature is ready. Nothing is shown until it is real." to listOf("Late-night spots and people nearby will appear here once this feature is ready. Nothing is shown until it is real.", "Maeneo ya usiku na watu walio karibu yataonekana hapa kipengele hiki kitakapokuwa tayari. Hakuna kinachoonyeshwa hadi kiwe halisi.", "Les lieux nocturnes et les personnes à proximité apparaîtront ici dès que cette fonction sera prête. Rien n’est affiché tant que ce n’est pas réel.", "ستظهر هنا الأماكن الليلية والأشخاص القريبون عندما تصبح الميزة جاهزة. لا يُعرض شيء حتى يكون حقيقيًا.", "Os locais noturnos e as pessoas por perto vão aparecer aqui quando esta funcionalidade estiver pronta. Nada é mostrado até ser real.", "Los lugares nocturnos y las personas cercanas aparecerán aquí cuando esta función esté lista. No se muestra nada hasta que sea real.", "此功能就绪后，附近的深夜去处和人员会显示在这里。在真实可用之前不会显示任何内容。", "此功能就緒後，附近的深夜去處和人員會顯示在這裡。在真實可用之前不會顯示任何內容。", "이 기능이 준비되면 주변의 심야 장소와 사람들이 여기에 표시됩니다. 실제 데이터가 생기기 전에는 아무것도 표시되지 않습니다.", "この機能の準備ができると、近くの深夜スポットや人がここに表示されます。実際のものになるまで何も表示されません。"),
    "Events are on their way" to listOf("Events are on their way", "Matukio yanakuja", "Les événements arrivent bientôt", "الفعاليات قادمة قريبًا", "Os eventos estão a caminho", "Los eventos llegarán pronto", "活动功能即将上线", "活動功能即將推出", "이벤트가 곧 제공됩니다", "イベントは近日公開です"),
    "Meetups you can join and host will appear here once this feature is ready. Nothing is shown until it is real." to listOf("Meetups you can join and host will appear here once this feature is ready. Nothing is shown until it is real.", "Mikutano unayoweza kujiunga nayo na kuandaa itaonekana hapa kipengele hiki kitakapokuwa tayari. Hakuna kinachoonyeshwa hadi kiwe halisi.", "Les rencontres que vous pourrez rejoindre et organiser apparaîtront ici dès que cette fonction sera prête. Rien n’est affiché tant que ce n’est pas réel.", "ستظهر هنا اللقاءات التي يمكنك الانضمام إليها واستضافتها عندما تصبح الميزة جاهزة. لا يُعرض شيء حتى يكون حقيقيًا.", "Os encontros que podes juntar-te e organizar vão aparecer aqui quando esta funcionalidade estiver pronta. Nada é mostrado até ser real.", "Los encuentros a los que puedes unirte y organizar aparecerán aquí cuando esta función esté lista. No se muestra nada hasta que sea real.", "此功能就绪后，您可以参加和发起的聚会会显示在这里。在真实可用之前不会显示任何内容。", "此功能就緒後，您可以參加和發起的聚會會顯示在這裡。在真實可用之前不會顯示任何內容。", "이 기능이 준비되면 참여하고 주최할 수 있는 모임이 여기에 표시됩니다. 실제 데이터가 생기기 전에는 아무것도 표시되지 않습니다.", "この機能の準備ができると、参加・開催できるミートアップがここに表示されます。実際のものになるまで何も表示されません。"),
    "This sign-in method is not enabled for HangOwler. Enable Email/Password and Google in Firebase Authentication." to listOf("This sign-in method is not enabled for HangOwler. Enable Email/Password and Google in Firebase Authentication.", "Njia hii ya kuingia haijawashwa kwa HangOwler. Washa Email/Password na Google kwenye Firebase Authentication.", "Cette méthode de connexion n’est pas activée pour HangOwler. Activez E-mail/Mot de passe et Google dans Firebase Authentication.", "طريقة تسجيل الدخول هذه غير مفعّلة لـ HangOwler. فعّل البريد الإلكتروني/كلمة المرور وGoogle في Firebase Authentication.", "Este método de início de sessão não está ativado para o HangOwler. Ativa E-mail/Palavra-passe e Google no Firebase Authentication.", "Este método de inicio de sesión no está habilitado para HangOwler. Habilita Correo/Contraseña y Google en Firebase Authentication.", "HangOwler 尚未启用此登录方式。请在 Firebase Authentication 中启用邮箱/密码和 Google。", "HangOwler 尚未啟用此登入方式。請在 Firebase Authentication 中啟用電子郵件/密碼與 Google。", "HangOwler에서 이 로그인 방법이 활성화되지 않았습니다. Firebase Authentication에서 이메일/비밀번호와 Google을 활성화하세요.", "HangOwlerではこのログイン方法が有効になっていません。Firebase Authenticationでメール/パスワードとGoogleを有効にしてください。"),
    "Continue with Email" to listOf("Continue with Email", "Endelea na Barua pepe", "Continuer avec l’e-mail", "المتابعة بالبريد الإلكتروني", "Continuar com e-mail", "Continuar con correo electrónico", "使用邮箱继续", "使用電子郵件繼續", "이메일로 계속", "メールで続ける"),
    "Opening Google…" to listOf("Opening Google…", "Inafungua Google…", "Ouverture de Google…", "جارٍ فتح Google…", "A abrir o Google…", "Abriendo Google…", "正在打开 Google…", "正在開啟 Google…", "Google 여는 중…", "Googleを開いています…"),
    "Already have an account?" to listOf("Already have an account?", "Tayari una akaunti?", "Vous avez déjà un compte ?", "لديك حساب بالفعل؟", "Já tens uma conta?", "¿Ya tienes una cuenta?", "已有账户？", "已有帳戶？", "이미 계정이 있나요?", "すでにアカウントをお持ちですか？"),
    "Step %1 of %2" to listOf("Step %1 of %2", "Hatua %1 kati ya %2", "Étape %1 sur %2", "الخطوة %1 من %2", "Passo %1 de %2", "Paso %1 de %2", "第 %1 步，共 %2 步", "第 %1 步，共 %2 步", "%2단계 중 %1단계", "ステップ %1 / %2"),
    "or" to listOf("or", "au", "ou", "أو", "ou", "o", "或", "或", "또는", "または"),
    "Resend email" to listOf("Resend email", "Tuma barua pepe tena", "Renvoyer l’e-mail", "إعادة إرسال البريد", "Reenviar e-mail", "Reenviar correo", "重新发送邮件", "重新傳送郵件", "이메일 다시 보내기", "メールを再送信"),
    "Resend in %1 s" to listOf("Resend in %1 s", "Tuma tena baada ya %1 s", "Renvoyer dans %1 s", "إعادة الإرسال خلال %1 ث", "Reenviar em %1 s", "Reenviar en %1 s", "%1 秒后可重新发送", "%1 秒後可重新傳送", "%1초 후 다시 보내기", "%1秒後に再送信できます"),
    "Sign in instead" to listOf("Sign in instead", "Ingia badala yake", "Se connecter plutôt", "سجّل الدخول بدلًا من ذلك", "Iniciar sessão", "Iniciar sesión en su lugar", "改为登录", "改為登入", "대신 로그인", "代わりにログイン"),
    "New to HangOwler?" to listOf("New to HangOwler?", "Mgeni HangOwler?", "Nouveau sur HangOwler ?", "جديد على HangOwler؟", "Novo no HangOwler?", "¿Nuevo en HangOwler?", "初次使用 HangOwler？", "第一次使用 HangOwler？", "HangOwler가 처음이신가요?", "HangOwlerは初めてですか？"),
    "Checking…" to listOf("Checking…", "Inakagua…", "Vérification…", "جارٍ التحقق…", "A verificar…", "Comprobando…", "正在检查…", "正在檢查…", "확인 중…", "確認中…"),
    "What’s your email?" to listOf("What’s your email?", "Barua pepe yako ni ipi?", "Quelle est votre adresse e-mail ?", "ما بريدك الإلكتروني؟", "Qual é o teu e-mail?", "¿Cuál es tu correo electrónico?", "你的邮箱是什么？", "你的電子郵件是什麼？", "이메일 주소가 무엇인가요?", "メールアドレスを入力してください"),
    "We’ll send a verification link. Your email stays private and is never your public username." to listOf("We’ll send a verification link. Your email stays private and is never your public username.", "Tutatuma kiungo cha uthibitisho. Barua pepe yako inabaki ya faragha na haitakuwa jina lako la umma la mtumiaji.", "Nous enverrons un lien de vérification. Votre e-mail reste privé et n’est jamais votre nom d’utilisateur public.", "سنرسل رابط تحقق. يبقى بريدك الإلكتروني خاصًا ولا يكون اسم المستخدم العام الخاص بك أبدًا.", "Vamos enviar uma ligação de verificação. O teu e-mail permanece privado e nunca é o teu nome de utilizador público.", "Enviaremos un enlace de verificación. Tu correo permanece privado y nunca es tu nombre de usuario público.", "我们会发送验证链接。你的邮箱保持私密，绝不会作为公开用户名。", "我們會傳送驗證連結。你的電子郵件會保持私密，絕不會成為公開使用者名稱。", "인증 링크를 보내드립니다. 이메일은 비공개로 유지되며 공개 사용자 이름이 되지 않습니다.", "確認リンクを送信します。メールアドレスは非公開で、公開ユーザー名になることはありません。"),
    "Create your account" to listOf("Create your account", "Fungua akaunti yako", "Créez votre compte", "أنشئ حسابك", "Cria a tua conta", "Crea tu cuenta", "创建你的账户", "建立你的帳戶", "계정 만들기", "アカウントを作成"),
    "Pick a unique username and a strong password." to listOf("Pick a unique username and a strong password.", "Chagua jina la kipekee la mtumiaji na nenosiri imara.", "Choisissez un nom d’utilisateur unique et un mot de passe solide.", "اختر اسم مستخدم فريدًا وكلمة مرور قوية.", "Escolhe um nome de utilizador único e uma palavra-passe forte.", "Elige un nombre de usuario único y una contraseña segura.", "选择一个唯一的用户名和一个强密码。", "選擇一個唯一的使用者名稱和一組強式密碼。", "고유한 사용자 이름과 강력한 비밀번호를 선택하세요.", "一意のユーザー名と強力なパスワードを選んでください。"),
    "Checking availability…" to listOf("Checking availability…", "Inakagua upatikanaji…", "Vérification de la disponibilité…", "جارٍ التحقق من التوفر…", "A verificar disponibilidade…", "Comprobando disponibilidad…", "正在检查是否可用…", "正在檢查是否可用…", "사용 가능 여부 확인 중…", "利用可能か確認中…"),
    "That username is available." to listOf("That username is available.", "Jina hilo la mtumiaji linapatikana.", "Ce nom d’utilisateur est disponible.", "اسم المستخدم هذا متاح.", "Este nome de utilizador está disponível.", "Ese nombre de usuario está disponible.", "该用户名可用。", "此使用者名稱可用。", "사용할 수 있는 사용자 이름입니다.", "このユーザー名は使用できます。"),
    "That username is already taken. Try another one." to listOf("That username is already taken. Try another one.", "Jina hilo la mtumiaji tayari limechukuliwa. Jaribu lingine.", "Ce nom d’utilisateur est déjà pris. Essayez-en un autre.", "اسم المستخدم هذا مستخدم بالفعل. جرّب اسمًا آخر.", "Este nome de utilizador já está em uso. Tenta outro.", "Ese nombre de usuario ya está en uso. Prueba con otro.", "该用户名已被占用，请换一个。", "此使用者名稱已被使用，請換一個。", "이미 사용 중인 사용자 이름입니다. 다른 이름을 입력하세요.", "このユーザー名はすでに使われています。別の名前をお試しください。"),
    "That username is reserved. Try another one." to listOf("That username is reserved. Try another one.", "Jina hilo la mtumiaji limehifadhiwa. Jaribu lingine.", "Ce nom d’utilisateur est réservé. Essayez-en un autre.", "اسم المستخدم هذا محجوز. جرّب اسمًا آخر.", "Este nome de utilizador está reservado. Tenta outro.", "Ese nombre de usuario está reservado. Prueba con otro.", "该用户名为保留名称，请换一个。", "此使用者名稱為保留名稱，請換一個。", "예약된 사용자 이름입니다. 다른 이름을 입력하세요.", "このユーザー名は予約されています。別の名前をお試しください。"),
    "Couldn’t check availability right now. You can still continue." to listOf("Couldn’t check availability right now. You can still continue.", "Imeshindikana kukagua upatikanaji sasa. Bado unaweza kuendelea.", "Impossible de vérifier la disponibilité pour le moment. Vous pouvez continuer.", "تعذّر التحقق من التوفر الآن. يمكنك المتابعة.", "Não foi possível verificar a disponibilidade agora. Podes continuar.", "No se pudo comprobar la disponibilidad ahora. Puedes continuar.", "暂时无法检查是否可用，你仍可继续。", "暫時無法檢查是否可用，你仍可繼續。", "지금은 사용 가능 여부를 확인할 수 없습니다. 계속 진행할 수 있습니다.", "現在は利用可否を確認できません。続行できます。"),
    "Password requirements" to listOf("Password requirements", "Mahitaji ya nenosiri", "Exigences du mot de passe", "متطلبات كلمة المرور", "Requisitos da palavra-passe", "Requisitos de la contraseña", "密码要求", "密碼要求", "비밀번호 요구 사항", "パスワードの要件"),
    "At least 8 characters" to listOf("At least 8 characters", "Angalau herufi 8", "Au moins 8 caractères", "8 أحرف على الأقل", "Pelo menos 8 caracteres", "Al menos 8 caracteres", "至少 8 个字符", "至少 8 個字元", "8자 이상", "8文字以上"),
    "Contains a letter" to listOf("Contains a letter", "Ina herufi", "Contient une lettre", "تحتوي على حرف", "Contém uma letra", "Contiene una letra", "包含字母", "包含字母", "문자 포함", "文字を含む"),
    "Contains a number" to listOf("Contains a number", "Ina nambari", "Contient un chiffre", "تحتوي على رقم", "Contém um número", "Contiene un número", "包含数字", "包含數字", "숫자 포함", "数字を含む"),
    "Creating your account…" to listOf("Creating your account…", "Inafungua akaunti yako…", "Création de votre compte…", "جارٍ إنشاء حسابك…", "A criar a tua conta…", "Creando tu cuenta…", "正在创建你的账户…", "正在建立你的帳戶…", "계정을 만드는 중…", "アカウントを作成中…"),
    "Check your inbox" to listOf("Check your inbox", "Angalia kikasha chako", "Consultez votre boîte de réception", "تحقق من بريدك الوارد", "Verifica a tua caixa de entrada", "Revisa tu bandeja de entrada", "请查看你的收件箱", "請查看你的收件匣", "받은편지함을 확인하세요", "受信トレイを確認してください"),
    "We sent a verification link to %1" to listOf("We sent a verification link to %1", "Tumetuma kiungo cha uthibitisho kwa %1", "Nous avons envoyé un lien de vérification à %1", "أرسلنا رابط التحقق إلى %1", "Enviámos uma ligação de verificação para %1", "Enviamos un enlace de verificación a %1", "我们已向 %1 发送验证链接", "我們已將驗證連結傳送至 %1", "%1(으)로 인증 링크를 보냈습니다", "%1 に確認リンクを送信しました"),
    "Open the link, then come back and tap the button below." to listOf("Open the link, then come back and tap the button below.", "Fungua kiungo, kisha rudi na ubonyeze kitufe kilicho hapa chini.", "Ouvrez le lien, puis revenez et appuyez sur le bouton ci-dessous.", "افتح الرابط ثم عد واضغط على الزر أدناه.", "Abre a ligação, volta e toca no botão abaixo.", "Abre el enlace, vuelve y pulsa el botón de abajo.", "打开链接后返回，点按下方按钮。", "開啟連結後返回，點一下下方按鈕。", "링크를 연 다음 돌아와서 아래 버튼을 누르세요.", "リンクを開いてから戻り、下のボタンをタップしてください。"),
    "I’ve verified my email" to listOf("I’ve verified my email", "Nimethibitisha barua pepe yangu", "J’ai vérifié mon e-mail", "لقد تحققت من بريدي الإلكتروني", "Já verifiquei o meu e-mail", "Ya verifiqué mi correo", "我已验证邮箱", "我已驗證電子郵件", "이메일을 인증했어요", "メールを確認しました"),
    "Verification email sent." to listOf("Verification email sent.", "Barua pepe ya uthibitisho imetumwa.", "E-mail de vérification envoyé.", "تم إرسال بريد التحقق.", "E-mail de verificação enviado.", "Correo de verificación enviado.", "验证邮件已发送。", "驗證郵件已傳送。", "인증 이메일을 보냈습니다.", "確認メールを送信しました。"),
    "Verification email couldn’t be sent. Tap Resend email to try again." to listOf("Verification email couldn’t be sent. Tap Resend email to try again.", "Barua pepe ya uthibitisho haikuweza kutumwa. Bonyeza Tuma barua pepe tena ili ujaribu.", "L’e-mail de vérification n’a pas pu être envoyé. Appuyez sur Renvoyer l’e-mail pour réessayer.", "تعذّر إرسال بريد التحقق. اضغط على إعادة إرسال البريد للمحاولة مرة أخرى.", "Não foi possível enviar o e-mail de verificação. Toca em Reenviar e-mail para tentar novamente.", "No se pudo enviar el correo de verificación. Pulsa Reenviar correo para intentarlo de nuevo.", "无法发送验证邮件。请点按“重新发送邮件”重试。", "無法傳送驗證郵件。請點一下「重新傳送郵件」再試一次。", "인증 이메일을 보내지 못했습니다. ‘이메일 다시 보내기’를 눌러 다시 시도하세요.", "確認メールを送信できませんでした。「メールを再送信」をタップして再試行してください。"),
    "Your email isn’t verified yet. Open the link in your inbox, then try again." to listOf("Your email isn’t verified yet. Open the link in your inbox, then try again.", "Barua pepe yako bado haijathibitishwa. Fungua kiungo kwenye kikasha chako, kisha jaribu tena.", "Votre e-mail n’est pas encore vérifié. Ouvrez le lien dans votre boîte de réception, puis réessayez.", "لم يتم التحقق من بريدك الإلكتروني بعد. افتح الرابط في بريدك الوارد ثم حاول مرة أخرى.", "O teu e-mail ainda não foi verificado. Abre a ligação na caixa de entrada e tenta novamente.", "Tu correo aún no está verificado. Abre el enlace en tu bandeja de entrada e inténtalo de nuevo.", "你的邮箱尚未验证。请打开收件箱中的链接，然后重试。", "你的電子郵件尚未驗證。請開啟收件匣中的連結，然後再試一次。", "이메일이 아직 인증되지 않았습니다. 받은편지함의 링크를 연 다음 다시 시도하세요.", "メールアドレスはまだ確認されていません。受信トレイのリンクを開いてから、もう一度お試しください。"),
    "Use a different email" to listOf("Use a different email", "Tumia barua pepe nyingine", "Utiliser un autre e-mail", "استخدم بريدًا إلكترونيًا آخر", "Usar outro e-mail", "Usar otro correo", "使用其他邮箱", "使用其他電子郵件", "다른 이메일 사용", "別のメールアドレスを使う"),
    "You’re all set!" to listOf("You’re all set!", "Umekamilisha!", "Tout est prêt !", "أنت جاهز تمامًا!", "Tudo pronto!", "¡Todo listo!", "一切就绪！", "一切就緒！", "모든 준비가 끝났어요!", "準備完了です！"),
    "Opening your chats…" to listOf("Opening your chats…", "Inafungua mazungumzo yako…", "Ouverture de vos discussions…", "جارٍ فتح محادثاتك…", "A abrir as tuas conversas…", "Abriendo tus chats…", "正在打开你的聊天…", "正在開啟你的聊天…", "채팅을 여는 중…", "チャットを開いています…"),
    "HangOwler is finishing a server update. Your account is safe. Please try again in a few minutes." to listOf("HangOwler is finishing a server update. Your account is safe. Please try again in a few minutes.", "HangOwler inakamilisha usasishaji wa seva. Akaunti yako iko salama. Tafadhali jaribu tena baada ya dakika chache.", "HangOwler termine une mise à jour du serveur. Votre compte est en sécurité. Réessayez dans quelques minutes.", "يُنهي HangOwler تحديثًا للخادم. حسابك بأمان. يرجى المحاولة مرة أخرى بعد بضع دقائق.", "O HangOwler está a concluir uma atualização do servidor. A tua conta está segura. Tenta novamente dentro de alguns minutos.", "HangOwler está terminando una actualización del servidor. Tu cuenta está segura. Inténtalo de nuevo en unos minutos.", "HangOwler 正在完成服务器更新。你的账户是安全的，请几分钟后重试。", "HangOwler 正在完成伺服器更新。你的帳戶是安全的，請幾分鐘後再試。", "HangOwler가 서버 업데이트를 마무리하는 중입니다. 계정은 안전합니다. 몇 분 후에 다시 시도하세요.", "HangOwlerはサーバーの更新を完了しています。アカウントは安全です。数分後にもう一度お試しください。"),
    "That username was taken while you verified your email. Choose another one; your account is already created." to listOf("That username was taken while you verified your email. Choose another one; your account is already created.", "Jina hilo la mtumiaji lilichukuliwa ulipokuwa ukithibitisha barua pepe. Chagua lingine; akaunti yako tayari imefunguliwa.", "Ce nom d’utilisateur a été pris pendant la vérification de votre e-mail. Choisissez-en un autre ; votre compte est déjà créé.", "تم حجز اسم المستخدم هذا أثناء تحققك من بريدك الإلكتروني. اختر اسمًا آخر؛ حسابك أُنشئ بالفعل.", "Este nome de utilizador foi ocupado enquanto verificavas o e-mail. Escolhe outro; a tua conta já foi criada.", "Ese nombre de usuario fue ocupado mientras verificabas tu correo. Elige otro; tu cuenta ya está creada.", "你在验证邮箱期间，该用户名已被他人占用。请选择另一个；你的账户已创建。", "你在驗證電子郵件期間，此使用者名稱已被他人使用。請選擇另一個；你的帳戶已建立。", "이메일을 인증하는 동안 해당 사용자 이름이 사용되었습니다. 다른 이름을 선택하세요. 계정은 이미 만들어졌습니다.", "メールを確認している間に、そのユーザー名は他の人に使われました。別の名前を選んでください。アカウントはすでに作成されています。"),
)

private fun appTextTPart99(): Map<String, List<String>> = mapOf(
    "Two-factor verification" to listOf("Two-factor verification", "Uthibitishaji wa hatua mbili", "Vérification à deux facteurs", "التحقق بخطوتين", "Verificação em duas etapas", "Verificación en dos pasos", "双重验证", "雙重驗證", "2단계 인증", "2 要素認証"),
    "Enter the six-digit code from your authenticator app to finish unlocking HangOwler." to listOf("Enter the six-digit code from your authenticator app to finish unlocking HangOwler.", "Weka nambari ya tarakimu sita kutoka kwenye programu yako ya uthibitishaji ili kukamilisha kufungua HangOwler.", "Saisissez le code à six chiffres de votre application d’authentification pour déverrouiller HangOwler.", "أدخل الرمز المكوّن من ستة أرقام من تطبيق المصادقة لإكمال فتح HangOwler.", "Introduza o código de seis dígitos da aplicação autenticadora para terminar de desbloquear o HangOwler.", "Introduce el código de seis dígitos de tu aplicación de autenticación para terminar de desbloquear HangOwler.", "输入身份验证器应用中的六位数代码以完成解锁 HangOwler。", "輸入驗證器 App 中的六位數代碼以完成解鎖 HangOwler。", "HangOwler 잠금을 해제하려면 인증 앱의 6자리 코드를 입력하세요.", "HangOwler のロックを解除するには、認証アプリの 6 桁コードを入力してください。"),
    "Authenticator code" to listOf("Authenticator code", "Nambari ya uthibitishaji", "Code d’authentification", "رمز المصادقة", "Código de autenticação", "Código de autenticación", "身份验证代码", "驗證碼", "인증 코드", "認証コード"),
    "Verify and unlock" to listOf("Verify and unlock", "Thibitisha na ufungue", "Vérifier et déverrouiller", "تحقق وافتح", "Verificar e desbloquear", "Verificar y desbloquear", "验证并解锁", "驗證並解鎖", "인증하고 잠금 해제", "確認してロック解除"),
    "Two-factor authentication" to listOf("Two-factor authentication", "Uthibitishaji wa hatua mbili", "Authentification à deux facteurs", "المصادقة الثنائية", "Autenticação de dois fatores", "Autenticación de dos factores", "双重身份验证", "雙重驗證", "2단계 인증", "2 要素認証"),
    "Add an authenticator code as a second step inside App Lock. Use an authenticator app that supports standard TOTP codes." to listOf("Add an authenticator code as a second step inside App Lock. Use an authenticator app that supports standard TOTP codes.", "Ongeza msimbo wa uthibitishaji kama hatua ya pili ndani ya App Lock. Tumia programu inayotumia misimbo ya kawaida ya TOTP.", "Ajoutez un code d’authentification comme deuxième étape dans App Lock. Utilisez une application compatible avec les codes TOTP standard.", "أضف رمز مصادقة كخطوة ثانية داخل قفل التطبيق. استخدم تطبيقًا يدعم رموز TOTP القياسية.", "Adicione um código autenticador como segunda etapa no App Lock. Use uma aplicação compatível com códigos TOTP padrão.", "Añade un código de autenticación como segundo paso en App Lock. Usa una aplicación compatible con códigos TOTP estándar.", "在应用锁中添加身份验证代码作为第二步。请使用支持标准 TOTP 代码的身份验证器应用。", "在 App Lock 中新增驗證碼作為第二步。請使用支援標準 TOTP 代碼的驗證器 App。", "App Lock의 두 번째 단계로 인증 코드를 추가하세요. 표준 TOTP 코드를 지원하는 인증 앱을 사용하세요.", "App Lock の 2 番目の手順として認証コードを追加します。標準 TOTP コードに対応した認証アプリを使用してください。"),
    "Authenticator verification is enabled on this device." to listOf("Authenticator verification is enabled on this device.", "Uthibitishaji kupitia programu umewashwa kwenye kifaa hiki.", "La vérification par application est activée sur cet appareil.", "تم تفعيل التحقق عبر تطبيق المصادقة على هذا الجهاز.", "A verificação por aplicação está ativada neste dispositivo.", "La verificación mediante aplicación está activada en este dispositivo.", "此设备已启用身份验证器验证。", "此裝置已啟用驗證器驗證。", "이 기기에서 인증 앱 확인이 활성화되었습니다.", "この端末では認証アプリによる確認が有効です。"),
    "Current authenticator code" to listOf("Current authenticator code", "Nambari ya sasa ya uthibitishaji", "Code d’authentification actuel", "رمز المصادقة الحالي", "Código autenticador atual", "Código de autenticación actual", "当前身份验证代码", "目前的驗證碼", "현재 인증 코드", "現在の認証コード"),
    "Enter a valid current authenticator code to disable 2FA." to listOf("Enter a valid current authenticator code to disable 2FA.", "Weka nambari sahihi ya sasa ya uthibitishaji ili kuzima 2FA.", "Saisissez un code d’authentification actuel valide pour désactiver la 2FA.", "أدخل رمز مصادقة حاليًا صالحًا لتعطيل المصادقة الثنائية.", "Introduza um código autenticador atual válido para desativar a 2FA.", "Introduce un código de autenticación actual válido para desactivar 2FA.", "输入有效的当前身份验证代码以关闭双重验证。", "輸入有效的目前驗證碼以停用雙重驗證。", "2FA를 끄려면 유효한 현재 인증 코드를 입력하세요.", "2FA を無効にするには、有効な現在の認証コードを入力してください。"),
    "Disable 2FA" to listOf("Disable 2FA", "Zima 2FA", "Désactiver la 2FA", "تعطيل المصادقة الثنائية", "Desativar 2FA", "Desactivar 2FA", "关闭双重验证", "停用雙重驗證", "2FA 사용 중지", "2FA を無効化"),
    "Set up authenticator app" to listOf("Set up authenticator app", "Sanidi programu ya uthibitishaji", "Configurer l’application d’authentification", "إعداد تطبيق المصادقة", "Configurar aplicação autenticadora", "Configurar aplicación de autenticación", "设置身份验证器应用", "設定驗證器 App", "인증 앱 설정", "認証アプリを設定"),
    "Add this key manually in your authenticator app:" to listOf("Add this key manually in your authenticator app:", "Ongeza ufunguo huu mwenyewe kwenye programu yako ya uthibitishaji:", "Ajoutez manuellement cette clé dans votre application d’authentification :", "أضف هذا المفتاح يدويًا في تطبيق المصادقة:", "Adicione esta chave manualmente na sua aplicação autenticadora:", "Añade esta clave manualmente en tu aplicación de autenticación:", "在身份验证器应用中手动添加此密钥：", "在驗證器 App 中手動新增此金鑰：", "인증 앱에 이 키를 직접 추가하세요:", "このキーを認証アプリに手動で追加してください："),
    "Authenticator setup link copied. Keep the secret private." to listOf("Authenticator setup link copied. Keep the secret private.", "Kiungo cha usanidi kimenakiliwa. Weka siri hii kuwa ya faragha.", "Lien de configuration copié. Gardez le secret confidentiel.", "تم نسخ رابط الإعداد. احتفظ بالمفتاح سريًا.", "Ligação de configuração copiada. Mantenha o segredo privado.", "Enlace de configuración copiado. Mantén el secreto en privado.", "身份验证器设置链接已复制。请妥善保密密钥。", "已複製驗證器設定連結。請妥善保密金鑰。", "인증 앱 설정 링크를 복사했습니다. 비밀 키를 안전하게 보관하세요.", "認証アプリの設定リンクをコピーしました。秘密鍵は他人に 알려지지 않도록 보관してください。"),
    "Copy setup link" to listOf("Copy setup link", "Nakili kiungo cha usanidi", "Copier le lien de configuration", "نسخ رابط الإعداد", "Copiar ligação de configuração", "Copiar enlace de configuración", "复制设置链接", "複製設定連結", "설정 링크 복사", "設定リンクをコピー"),
    "Enter the 6-digit code to confirm" to listOf("Enter the 6-digit code to confirm", "Weka nambari ya tarakimu 6 kuthibitisha", "Saisissez le code à 6 chiffres pour confirmer", "أدخل الرمز المكوّن من 6 أرقام للتأكيد", "Introduza o código de 6 dígitos para confirmar", "Introduce el código de 6 dígitos para confirmar", "输入 6 位数代码以确认", "輸入 6 位數代碼以確認", "확인하려면 6자리 코드를 입력하세요", "確認するには 6 桁のコードを入力してください"),
    "That code is not valid yet. Check your authenticator app and try again." to listOf("That code is not valid yet. Check your authenticator app and try again.", "Nambari hiyo si sahihi. Angalia programu yako ya uthibitishaji ujaribu tena.", "Ce code n’est pas valide. Vérifiez votre application et réessayez.", "هذا الرمز غير صالح. تحقق من تطبيق المصادقة وحاول مرة أخرى.", "Esse código ainda não é válido. Verifique a aplicação autenticadora e tente novamente.", "Ese código aún no es válido. Comprueba tu aplicación de autenticación e inténtalo de nuevo.", "该代码无效。请检查身份验证器应用后重试。", "此代碼無效。請檢查驗證器 App 後再試一次。", "코드가 유효하지 않습니다. 인증 앱을 확인하고 다시 시도하세요.", "このコードは無効です。認証アプリを確認してもう一度お試しください。"),
    "Verify and enable 2FA" to listOf("Verify and enable 2FA", "Thibitisha na uwashe 2FA", "Vérifier et activer la 2FA", "تحقق وتفعيل المصادقة الثنائية", "Verificar e ativar 2FA", "Verificar y activar 2FA", "验证并启用双重验证", "驗證並啟用雙重驗證", "인증하고 2FA 활성화", "確認して 2FA を有効化"),
    "Enable App Lock before setting up two-factor authentication." to listOf("Enable App Lock before setting up two-factor authentication.", "Washa App Lock kabla ya kusanidi uthibitishaji wa hatua mbili.", "Activez App Lock avant de configurer l’authentification à deux facteurs.", "فعّل قفل التطبيق قبل إعداد المصادقة الثنائية.", "Ative o App Lock antes de configurar a autenticação de dois fatores.", "Activa App Lock antes de configurar la autenticación de dos factores.", "请先启用应用锁，再设置双重身份验证。", "請先啟用 App Lock，再設定雙重驗證。", "2단계 인증을 설정하기 전에 App Lock을 활성화하세요.", "2 要素認証を設定する前に App Lock を有効にしてください。"),
    "HangOwler authenticator setup" to listOf("HangOwler authenticator setup", "Usanidi wa uthibitishaji wa HangOwler", "Configuration de l’authentification HangOwler", "إعداد مصادقة HangOwler", "Configuração do autenticador HangOwler", "Configuración del autenticador de HangOwler", "HangOwler 身份验证器设置", "HangOwler 驗證器設定", "HangOwler 인증 앱 설정", "HangOwler 認証アプリの設定")
)


private fun appTextCommonPart16(): Map<String, List<String>> = mapOf(
    "Two-step verification" to listOf("Two-step verification", "Uthibitishaji wa hatua mbili", "Vérification en deux étapes", "التحقق بخطوتين", "Verificação em duas etapas", "Verificación en dos pasos", "两步验证", "兩步驗證", "2단계 인증", "2段階認証"),
    "Enter the six-digit code from your authenticator app to finish signing in." to listOf("Enter the six-digit code from your authenticator app to finish signing in.", "Weka msimbo wa tarakimu sita kutoka kwenye programu yako ya uthibitishaji ili ukamilishe kuingia.", "Saisissez le code à six chiffres de votre application d’authentification pour terminer la connexion.", "أدخل الرمز المكوّن من ستة أرقام من تطبيق المصادقة لإكمال تسجيل الدخول.", "Introduz o código de seis dígitos da aplicação autenticadora para concluir a sessão.", "Introduce el código de seis dígitos de tu aplicación de autenticación para terminar de iniciar sesión.", "输入身份验证器应用中的六位数代码以完成登录。", "輸入驗證器應用程式中的六位數代碼以完成登入。", "로그인을 완료하려면 인증 앱의 6자리 코드를 입력하세요.", "ログインを完了するには認証アプリの6桁コードを入力してください。"),
    "Verify and sign in" to listOf("Verify and sign in", "Thibitisha na uingie", "Vérifier et se connecter", "تحقق وسجّل الدخول", "Verificar e iniciar sessão", "Verificar e iniciar sesión", "验证并登录", "驗證並登入", "확인하고 로그인", "確認してログイン"),
    "Cancel sign in" to listOf("Cancel sign in", "Ghairi kuingia", "Annuler la connexion", "إلغاء تسجيل الدخول", "Cancelar início de sessão", "Cancelar inicio de sesión", "取消登录", "取消登入", "로그인 취소", "ログインをキャンセル"),
    "Account two-factor authentication" to listOf("Account two-factor authentication", "Uthibitishaji wa akaunti wa hatua mbili", "Authentification à deux facteurs du compte", "المصادقة الثنائية للحساب", "Autenticação de dois fatores da conta", "Autenticación de dos factores de la cuenta", "账户双重身份验证", "帳戶雙重驗證", "계정 2단계 인증", "アカウントの2要素認証"),
    "Protect account sign-in with an authenticator app. When disabled, sign-in works normally without a code. This is separate from App Lock." to listOf("Protect account sign-in with an authenticator app. When disabled, sign-in works normally without a code. This is separate from App Lock.", "Linda kuingia kwa akaunti kwa programu ya uthibitishaji. Ikizimwa, utaingia kawaida bila msimbo. Hii ni tofauti na Kufunga Programu.", "Protégez la connexion au compte avec une application d’authentification. Désactivée, la connexion reste normale sans code. Cette fonction est distincte du verrouillage de l’application.", "احمِ تسجيل الدخول إلى الحساب باستخدام تطبيق مصادقة. عند التعطيل، يعمل تسجيل الدخول بشكل عادي دون رمز. وهذا منفصل عن قفل التطبيق.", "Protege o início de sessão da conta com uma aplicação autenticadora. Quando desativada, a sessão funciona normalmente sem código. É separado do bloqueio da aplicação.", "Protege el inicio de sesión de la cuenta con una aplicación de autenticación. Si está desactivada, el acceso funciona normalmente sin código. Es independiente del bloqueo de la aplicación.", "使用身份验证器应用保护账户登录。关闭后，无需验证码即可正常登录。此功能独立于应用锁。", "使用驗證器應用程式保護帳戶登入。關閉後，無需驗證碼即可正常登入。此功能與應用程式鎖定分開。", "인증 앱으로 계정 로그인을 보호합니다. 끄면 코드 없이 정상적으로 로그인됩니다. 앱 잠금과는 별개입니다.", "認証アプリでアカウントへのログインを保護します。無効の場合、コードなしで通常どおりログインできます。アプリロックとは別の機能です。"),
    "Two-factor authentication is on" to listOf("Two-factor authentication is on", "Uthibitishaji wa hatua mbili umewashwa", "L’authentification à deux facteurs est activée", "المصادقة الثنائية مفعّلة", "A autenticação de dois fatores está ativada", "La autenticación de dos factores está activada", "双重身份验证已开启", "雙重驗證已開啟", "2단계 인증이 켜져 있습니다", "2要素認証はオンです"),
    "Two-factor authentication is off" to listOf("Two-factor authentication is off", "Uthibitishaji wa hatua mbili umezimwa", "L’authentification à deux facteurs est désactivée", "المصادقة الثنائية غير مفعّلة", "A autenticação de dois fatores está desativada", "La autenticación de dos factores está desactivada", "双重身份验证已关闭", "雙重驗證已關閉", "2단계 인증이 꺼져 있습니다", "2要素認証はオフです"),
    "An authenticator code is required at every new sign-in." to listOf("An authenticator code is required at every new sign-in.", "Msimbo wa uthibitishaji unahitajika kila unapoingia upya.", "Un code d’authentification est requis à chaque nouvelle connexion.", "يلزم رمز مصادقة عند كل تسجيل دخول جديد.", "É necessário um código autenticador em cada novo início de sessão.", "Se requiere un código de autenticación en cada nuevo inicio de sesión.", "每次重新登录都需要身份验证代码。", "每次重新登入都需要驗證碼。", "새로 로그인할 때마다 인증 코드가 필요합니다.", "新しくログインするたびに認証コードが必要です。"),
    "No additional sign-in step is required." to listOf("No additional sign-in step is required.", "Hakuna hatua ya ziada ya kuingia inayohitajika.", "Aucune étape supplémentaire de connexion n’est requise.", "لا توجد خطوة إضافية مطلوبة لتسجيل الدخول.", "Não é necessário nenhum passo adicional para iniciar sessão.", "No se requiere ningún paso adicional para iniciar sesión.", "无需额外的登录步骤。", "不需要額外的登入步驟。", "추가 로그인 단계가 필요하지 않습니다.", "追加のログイン手順は必要ありません。"),
    "Could not start authenticator setup." to listOf("Could not start authenticator setup.", "Imeshindikana kuanza usanidi wa programu ya uthibitishaji.", "Impossible de démarrer la configuration de l’application d’authentification.", "تعذّر بدء إعداد تطبيق المصادقة.", "Não foi possível iniciar a configuração da aplicação autenticadora.", "No se pudo iniciar la configuración de la aplicación de autenticación.", "无法开始设置身份验证器。", "無法開始設定驗證器。", "인증 앱 설정을 시작할 수 없습니다.", "認証アプリの設定を開始できませんでした。"),
    "Turn off account 2FA" to listOf("Turn off account 2FA", "Zima 2FA ya akaunti", "Désactiver la 2FA du compte", "إيقاف المصادقة الثنائية للحساب", "Desativar 2FA da conta", "Desactivar 2FA de la cuenta", "关闭账户双重验证", "關閉帳戶雙重驗證", "계정 2단계 인증 끄기", "アカウントの2要素認証をオフにする"),
    "Set up account 2FA" to listOf("Set up account 2FA", "Sanidi 2FA ya akaunti", "Configurer la 2FA du compte", "إعداد المصادقة الثنائية للحساب", "Configurar 2FA da conta", "Configurar 2FA de la cuenta", "设置账户双重验证", "設定帳戶雙重驗證", "계정 2단계 인증 설정", "アカウントの2要素認証を設定"),
    "Add this secret to your authenticator app, then enter the six-digit code to confirm setup." to listOf("Add this secret to your authenticator app, then enter the six-digit code to confirm setup.", "Ongeza siri hii kwenye programu yako ya uthibitishaji, kisha weka msimbo wa tarakimu sita kuthibitisha usanidi.", "Ajoutez ce secret à votre application d’authentification, puis saisissez le code à six chiffres pour confirmer la configuration.", "أضف هذا المفتاح السري إلى تطبيق المصادقة، ثم أدخل الرمز المكوّن من ستة أرقام لتأكيد الإعداد.", "Adiciona este segredo à aplicação autenticadora e introduz o código de seis dígitos para confirmar a configuração.", "Añade este secreto a tu aplicación de autenticación y luego introduce el código de seis dígitos para confirmar la configuración.", "将此密钥添加到身份验证器应用，然后输入六位数代码以确认设置。", "將此密鑰新增至驗證器應用程式，然後輸入六位數代碼以確認設定。", "이 비밀 키를 인증 앱에 추가한 다음 6자리 코드를 입력해 설정을 확인하세요.", "このシークレットを認証アプリに追加し、6桁コードを入力して設定を確認してください。"),
    "Copy setup key" to listOf("Copy setup key", "Nakili ufunguo wa usanidi", "Copier la clé de configuration", "نسخ مفتاح الإعداد", "Copiar chave de configuração", "Copiar clave de configuración", "复制设置密钥", "複製設定金鑰", "설정 키 복사", "セットアップキーをコピー"),
    "Enter a current authenticator code to disable account sign-in verification." to listOf("Enter a current authenticator code to disable account sign-in verification.", "Weka msimbo wa sasa wa uthibitishaji ili kuzima uthibitishaji wa kuingia kwenye akaunti.", "Saisissez un code d’authentification actuel pour désactiver la vérification de connexion au compte.", "أدخل رمز مصادقة حاليًا لتعطيل التحقق من تسجيل الدخول إلى الحساب.", "Introduz um código autenticador atual para desativar a verificação de início de sessão da conta.", "Introduce un código de autenticación actual para desactivar la verificación de inicio de sesión de la cuenta.", "输入当前身份验证代码以关闭账户登录验证。", "輸入目前的驗證碼以關閉帳戶登入驗證。", "계정 로그인 인증을 끄려면 현재 인증 코드를 입력하세요.", "アカウントのログイン確認を無効にするには、現在の認証コードを入力してください。"),
    "Six-digit code" to listOf("Six-digit code", "Msimbo wa tarakimu sita", "Code à six chiffres", "رمز مكوّن من ستة أرقام", "Código de seis dígitos", "Código de seis dígitos", "六位数代码", "六位數代碼", "6자리 코드", "6桁コード"),
    "Verify and enable" to listOf("Verify and enable", "Thibitisha na uwashe", "Vérifier et activer", "تحقق وفعّل", "Verificar e ativar", "Verificar y activar", "验证并启用", "驗證並啟用", "확인하고 켜기", "確認して有効にする"),
    "HangOwler authenticator setup key" to listOf("HangOwler authenticator setup key", "Ufunguo wa usanidi wa uthibitishaji wa HangOwler", "Clé de configuration de l’authentification HangOwler", "مفتاح إعداد مصادقة HangOwler", "Chave de configuração do autenticador HangOwler", "Clave de configuración del autenticador de HangOwler", "HangOwler 身份验证器设置密钥", "HangOwler 驗證器設定金鑰", "HangOwler 인증 앱 설정 키", "HangOwler 認証アプリ設定キー"),
)

private fun appTextTPart100(): Map<String, List<String>> = mapOf(
    "Today" to listOf("Today", "Leo", "Aujourd’hui", "اليوم", "Hoje", "Hoy", "今天", "今天", "오늘", "今日"),
    "This weekend" to listOf("This weekend", "Wikendi hii", "Ce week-end", "نهاية هذا الأسبوع", "Este fim de semana", "Este fin de semana", "本周末", "本週末", "이번 주말", "今週末"),
    "Upcoming" to listOf("Upcoming", "Zijazo", "À venir", "القادمة", "Próximos", "Próximos", "即将举行", "即將舉行", "예정", "開催予定"),
    "Verified" to listOf("Verified", "Imethibitishwa", "Vérifié", "موثّق", "Verificado", "Verificado", "已验证", "已驗證", "확인됨", "確認済み"),
    "Unverified" to listOf("Unverified", "Haijathibitishwa", "Non vérifié", "غير موثّق", "Não verificado", "No verificado", "未验证", "未驗證", "미확인", "未確認"),
    "Source listed" to listOf("Source listed", "Imetajwa kwenye chanzo", "Répertorié par une source", "مدرج في مصدر", "Listado numa fonte", "Incluido en una fuente", "来源已列出", "來源已列出", "출처에 등록됨", "出典に掲載"),
    "Listed by a public source; organiser confirmation is pending." to listOf("Listed by a public source; organiser confirmation is pending.", "Imeorodheshwa na chanzo cha umma; uthibitisho wa mwandaaji unasubiriwa.", "Répertorié par une source publique ; confirmation de l’organisateur en attente.", "مدرج من مصدر عام؛ تأكيد المنظّم قيد الانتظار.", "Listado por uma fonte pública; aguarda confirmação do organizador.", "Incluido por una fuente pública; pendiente de confirmación del organizador.", "已由公开来源收录；等待主办方确认。", "已由公開來源收錄；等待主辦方確認。", "공개 출처에 등록됨; 주최자 확인 대기 중.", "公開情報源に掲載済み。主催者の確認待ちです。"),
    "Cancelled" to listOf("Cancelled", "Imeghairiwa", "Annulé", "ملغى", "Cancelado", "Cancelado", "已取消", "已取消", "취소됨", "中止"),
    "Postponed" to listOf("Postponed", "Imeahirishwa", "Reporté", "مؤجل", "Adiado", "Aplazado", "已推迟", "已延期", "연기됨", "延期"),
    "Share" to listOf("Share", "Shiriki", "Partager", "مشاركة", "Partilhar", "Compartir", "分享", "分享", "공유", "共有"),
    "Open in maps" to listOf("Open in maps", "Fungua kwenye ramani", "Ouvrir dans les cartes", "فتح في الخرائط", "Abrir nos mapas", "Abrir en mapas", "在地图中打开", "在地圖中開啟", "지도에서 열기", "地図で開く"),
    "About this event" to listOf("About this event", "Kuhusu tukio hili", "À propos de cet événement", "حول هذه الفعالية", "Sobre este evento", "Acerca de este evento", "活动详情", "活動詳情", "이벤트 정보", "イベントについて"),
    "Organiser" to listOf("Organiser", "Mwandaaji", "Organisateur", "المنظّم", "Organizador", "Organizador", "主办方", "主辦單位", "주최자", "主催者"),
    "Concert" to listOf("Concert", "Tamasha", "Concert", "حفل موسيقي", "Concerto", "Concierto", "音乐会", "演唱會", "콘서트", "コンサート"),
    "Beach party" to listOf("Beach party", "Sherehe ya ufukweni", "Fête à la plage", "حفلة على الشاطئ", "Festa na praia", "Fiesta en la playa", "沙滩派对", "沙灘派對", "비치 파티", "ビーチパーティー"),
    "Social" to listOf("Social", "Kijamii", "Social", "اجتماعي", "Social", "Social", "社交", "社交", "소셜", "交流"),
    "Business" to listOf("Business", "Biashara", "Affaires", "أعمال", "Negócios", "Negocios", "商务", "商務", "비즈니스", "ビジネス"),
    "Cultural" to listOf("Cultural", "Utamaduni", "Culturel", "ثقافي", "Cultural", "Cultural", "文化", "文化", "문화", "文化"),
    "Movies" to listOf("Movies", "Filamu", "Films", "أفلام", "Filmes", "Películas", "电影", "電影", "영화", "映画"),
    "Not confirmed by the organiser yet. Check details before you travel." to listOf("Not confirmed by the organiser yet. Check details before you travel.", "Bado haijathibitishwa na mwandaaji. Hakikisha maelezo kabla ya kusafiri.", "Pas encore confirmé par l’organisateur. Vérifiez les détails avant de vous déplacer.", "لم يؤكده المنظّم بعد. تحقق من التفاصيل قبل السفر.", "Ainda não confirmado pelo organizador. Confirme os detalhes antes de viajar.", "Aún no confirmado por el organizador. Comprueba los detalles antes de viajar.", "主办方尚未确认。出发前请核实详情。", "主辦單位尚未確認。出發前請核實詳情。", "주최자가 아직 확인하지 않았습니다. 이동 전에 세부 정보를 확인하세요.", "主催者による確認はまだです。出かける前に詳細をご確認ください。"),
    "This event is no longer listed." to listOf("This event is no longer listed.", "Tukio hili halionyeshwi tena.", "Cet événement n’est plus répertorié.", "لم تعد هذه الفعالية مدرجة.", "Este evento já não está listado.", "Este evento ya no figura en la lista.", "此活动已不再列出。", "此活動已不再列出。", "이 이벤트는 더 이상 목록에 없습니다.", "このイベントは掲載されなくなりました。")
)

private fun appTextTPart98(): Map<String, List<String>> = mapOf(
    "Audio" to listOf("Audio", "Sauti", "Audio", "صوت", "Áudio", "Audio", "语音", "語音", "음성", "音声"),
    "Enter one of the 10-character recovery codes you saved when you turned on two-step verification. Each code works once." to listOf("Enter one of the 10-character recovery codes you saved when you turned on two-step verification. Each code works once.", "Weka mojawapo ya misimbo ya urejeshaji ya herufi 10 uliyohifadhi ulipowasha uthibitishaji wa hatua mbili. Kila msimbo hutumika mara moja.", "Saisissez l’un des codes de récupération à 10 caractères enregistrés lors de l’activation de la vérification en deux étapes. Chaque code ne fonctionne qu’une fois.", "أدخل أحد رموز الاسترداد المكوّنة من 10 أحرف التي حفظتها عند تفعيل التحقق بخطوتين. يعمل كل رمز مرة واحدة فقط.", "Introduza um dos códigos de recuperação de 10 caracteres que guardou ao ativar a verificação em dois passos. Cada código funciona uma só vez.", "Introduce uno de los códigos de recuperación de 10 caracteres que guardaste al activar la verificación en dos pasos. Cada código funciona una sola vez.", "输入你在开启两步验证时保存的 10 位恢复码之一。每个恢复码只能使用一次。", "輸入你在開啟兩步驟驗證時儲存的 10 位復原碼之一。每個復原碼只能使用一次。", "2단계 인증을 켤 때 저장한 10자리 복구 코드 중 하나를 입력하세요. 각 코드는 한 번만 사용할 수 있습니다.", "2段階認証をオンにしたときに保存した10文字の復旧コードのいずれかを入力してください。各コードは1回だけ使えます。"),
    "Recovery code" to listOf("Recovery code", "Msimbo wa urejeshaji", "Code de récupération", "رمز الاسترداد", "Código de recuperação", "Código de recuperación", "恢复码", "復原碼", "복구 코드", "復旧コード"),
    "Use my authenticator app instead" to listOf("Use my authenticator app instead", "Tumia programu yangu ya uthibitishaji badala yake", "Utiliser plutôt mon application d’authentification", "استخدم تطبيق المصادقة بدلاً من ذلك", "Usar a minha aplicação autenticadora", "Usar mi aplicación de autenticación", "改用我的身份验证器应用", "改用我的驗證器 App", "대신 인증 앱 사용", "代わりに認証アプリを使う"),
    "Lost your phone? Use a recovery code" to listOf("Lost your phone? Use a recovery code", "Umepoteza simu yako? Tumia msimbo wa urejeshaji", "Téléphone perdu ? Utilisez un code de récupération", "فقدت هاتفك؟ استخدم رمز استرداد", "Perdeu o telemóvel? Use um código de recuperação", "¿Perdiste el teléfono? Usa un código de recuperación", "手机丢了？使用恢复码", "手機遺失了？使用復原碼", "휴대폰을 잃어버리셨나요? 복구 코드를 사용하세요", "スマートフォンを紛失しましたか？復旧コードを使う"),
    "App Lock: two-step verification" to listOf("App Lock: two-step verification", "App Lock: uthibitishaji wa hatua mbili", "App Lock : vérification en deux étapes", "قفل التطبيق: التحقق بخطوتين", "App Lock: verificação em dois passos", "App Lock: verificación en dos pasos", "应用锁：两步验证", "App Lock：兩步驟驗證", "앱 잠금: 2단계 인증", "アプリロック：2段階認証"),
    "Part of App Lock. Your PIN or password protects this device; two-step verification adds an authenticator-app code when someone signs in to your account on a new device." to listOf("Part of App Lock. Your PIN or password protects this device; two-step verification adds an authenticator-app code when someone signs in to your account on a new device.", "Sehemu ya App Lock. PIN au nenosiri lako hulinda kifaa hiki; uthibitishaji wa hatua mbili huongeza msimbo wa programu ya uthibitishaji mtu anapoingia kwenye akaunti yako kwenye kifaa kipya.", "Fait partie d’App Lock. Votre code PIN ou mot de passe protège cet appareil ; la vérification en deux étapes ajoute un code d’application d’authentification lorsqu’on se connecte à votre compte sur un nouvel appareil.", "جزء من قفل التطبيق. يحمي رمز PIN أو كلمة المرور هذا الجهاز، ويضيف التحقق بخطوتين رمزًا من تطبيق المصادقة عند تسجيل الدخول إلى حسابك على جهاز جديد.", "Faz parte do App Lock. O PIN ou a palavra-passe protege este dispositivo; a verificação em dois passos acrescenta um código de autenticação quando alguém inicia sessão na sua conta num novo dispositivo.", "Forma parte de App Lock. Tu PIN o contraseña protege este dispositivo; la verificación en dos pasos añade un código de autenticación cuando alguien inicia sesión en tu cuenta desde un dispositivo nuevo.", "属于应用锁。PIN 或密码保护此设备；两步验证会在有人从新设备登录你的账户时额外要求验证器应用中的验证码。", "屬於 App Lock。PIN 或密碼保護此裝置；兩步驟驗證會在有人從新裝置登入你的帳戶時，額外要求驗證器 App 的驗證碼。", "앱 잠금의 일부입니다. PIN 또는 비밀번호는 이 기기를 보호하고, 2단계 인증은 새 기기에서 계정에 로그인할 때 인증 앱 코드를 추가로 요구합니다.", "アプリロックの一部です。PIN またはパスワードはこの端末を保護し、2段階認証は新しい端末でアカウントにログインするときに認証アプリのコードを追加で求めます。"),
    "Recovery codes left:" to listOf("Recovery codes left:", "Misimbo ya urejeshaji iliyobaki:", "Codes de récupération restants :", "رموز الاسترداد المتبقية:", "Códigos de recuperação restantes:", "Códigos de recuperación restantes:", "剩余恢复码：", "剩餘復原碼：", "남은 복구 코드:", "残りの復旧コード："),
    "No recovery codes left. Turn two-step verification off and on again to get new ones." to listOf("No recovery codes left. Turn two-step verification off and on again to get new ones.", "Hakuna misimbo ya urejeshaji iliyobaki. Zima na uwashe tena uthibitishaji wa hatua mbili ili kupata mipya.", "Plus aucun code de récupération. Désactivez puis réactivez la vérification en deux étapes pour en obtenir de nouveaux.", "لا توجد رموز استرداد متبقية. أوقف التحقق بخطوتين ثم فعّله مجددًا للحصول على رموز جديدة.", "Não restam códigos de recuperação. Desative e volte a ativar a verificação em dois passos para obter novos.", "No quedan códigos de recuperación. Desactiva y vuelve a activar la verificación en dos pasos para obtener nuevos.", "没有剩余的恢复码。请关闭后重新开启两步验证以获取新的恢复码。", "沒有剩餘的復原碼。請關閉後重新開啟兩步驟驗證以取得新的復原碼。", "남은 복구 코드가 없습니다. 2단계 인증을 껐다가 다시 켜서 새 코드를 받으세요.", "復旧コードが残っていません。2段階認証をオフにしてからオンにし直すと新しいコードを取得できます。"),
    "1. Scan this QR code with your authenticator app (Google Authenticator, Microsoft Authenticator, Aegis, 1Password and similar)." to listOf("1. Scan this QR code with your authenticator app (Google Authenticator, Microsoft Authenticator, Aegis, 1Password and similar).", "1. Changanua msimbo huu wa QR kwa programu yako ya uthibitishaji (Google Authenticator, Microsoft Authenticator, Aegis, 1Password na kadhalika).", "1. Scannez ce code QR avec votre application d’authentification (Google Authenticator, Microsoft Authenticator, Aegis, 1Password, etc.).", "1. امسح رمز QR هذا ضوئيًا بتطبيق المصادقة لديك (مثل Google Authenticator وMicrosoft Authenticator وAegis و1Password).", "1. Leia este código QR com a sua aplicação autenticadora (Google Authenticator, Microsoft Authenticator, Aegis, 1Password e semelhantes).", "1. Escanea este código QR con tu aplicación de autenticación (Google Authenticator, Microsoft Authenticator, Aegis, 1Password y similares).", "1. 使用身份验证器应用（如 Google Authenticator、Microsoft Authenticator、Aegis、1Password）扫描此二维码。", "1. 使用驗證器 App（如 Google Authenticator、Microsoft Authenticator、Aegis、1Password）掃描此 QR 碼。", "1. 인증 앱(Google Authenticator, Microsoft Authenticator, Aegis, 1Password 등)으로 이 QR 코드를 스캔하세요.", "1. 認証アプリ（Google Authenticator、Microsoft Authenticator、Aegis、1Password など）でこの QR コードをスキャンしてください。"),
    "Authenticator setup QR code" to listOf("Authenticator setup QR code", "Msimbo wa QR wa usanidi wa uthibitishaji", "Code QR de configuration de l’authentificateur", "رمز QR لإعداد المصادقة", "Código QR de configuração do autenticador", "Código QR de configuración del autenticador", "身份验证器设置二维码", "驗證器設定 QR 碼", "인증 앱 설정 QR 코드", "認証アプリ設定用 QR コード"),
    "The QR code could not be drawn. Use the setup key below instead." to listOf("The QR code could not be drawn. Use the setup key below instead.", "Msimbo wa QR haukuweza kuchorwa. Tumia ufunguo wa usanidi hapa chini badala yake.", "Le code QR n’a pas pu être affiché. Utilisez plutôt la clé de configuration ci-dessous.", "تعذّر رسم رمز QR. استخدم مفتاح الإعداد أدناه بدلاً من ذلك.", "Não foi possível desenhar o código QR. Use a chave de configuração abaixo.", "No se pudo dibujar el código QR. Usa la clave de configuración que aparece abajo.", "无法显示二维码。请改用下方的设置密钥。", "無法顯示 QR 碼。請改用下方的設定金鑰。", "QR 코드를 표시할 수 없습니다. 아래 설정 키를 대신 사용하세요.", "QR コードを表示できませんでした。代わりに下の設定キーを使用してください。"),
    "Can't scan? Enter this setup key manually (time-based, 6 digits):" to listOf("Can't scan? Enter this setup key manually (time-based, 6 digits):", "Huwezi kuchanganua? Weka ufunguo huu wa usanidi mwenyewe (unaotegemea muda, tarakimu 6):", "Impossible de scanner ? Saisissez cette clé manuellement (basée sur l’heure, 6 chiffres) :", "لا يمكنك المسح؟ أدخل مفتاح الإعداد هذا يدويًا (يعتمد على الوقت، 6 أرقام):", "Não consegue ler? Introduza esta chave manualmente (baseada no tempo, 6 dígitos):", "¿No puedes escanear? Introduce esta clave manualmente (basada en tiempo, 6 dígitos):", "无法扫描？请手动输入此设置密钥（基于时间，6 位数字）：", "無法掃描？請手動輸入此設定金鑰（以時間為基礎，6 位數）：", "스캔할 수 없나요? 이 설정 키를 직접 입력하세요(시간 기반, 6자리):", "スキャンできませんか？この設定キーを手動で入力してください（時間ベース、6桁）："),
    "2. Enter the six-digit code your app shows to confirm. Two-step verification is only turned on after this check passes." to listOf("2. Enter the six-digit code your app shows to confirm. Two-step verification is only turned on after this check passes.", "2. Weka msimbo wa tarakimu sita unaoonyeshwa na programu yako ili kuthibitisha. Uthibitishaji wa hatua mbili huwashwa tu baada ya ukaguzi huu kufaulu.", "2. Saisissez le code à six chiffres affiché par votre application pour confirmer. La vérification en deux étapes n’est activée qu’après cette vérification.", "2. أدخل الرمز المكوّن من ستة أرقام الذي يعرضه تطبيقك للتأكيد. لا يُفعَّل التحقق بخطوتين إلا بعد نجاح هذا الفحص.", "2. Introduza o código de seis dígitos mostrado pela aplicação para confirmar. A verificação em dois passos só é ativada depois de esta verificação passar.", "2. Introduce el código de seis dígitos que muestra tu aplicación para confirmar. La verificación en dos pasos solo se activa tras superar esta comprobación.", "2. 输入应用显示的六位数字验证码进行确认。只有通过此验证后才会开启两步验证。", "2. 輸入 App 顯示的六位數驗證碼進行確認。通過此驗證後才會開啟兩步驟驗證。", "2. 앱에 표시된 6자리 코드를 입력해 확인하세요. 이 확인이 통과된 후에만 2단계 인증이 켜집니다.", "2. アプリに表示される6桁のコードを入力して確認してください。この確認に成功した後にのみ2段階認証がオンになります。"),
    "Enter one of your unused recovery codes to turn off two-step verification." to listOf("Enter one of your unused recovery codes to turn off two-step verification.", "Weka mojawapo ya misimbo yako ya urejeshaji ambayo haijatumika ili kuzima uthibitishaji wa hatua mbili.", "Saisissez l’un de vos codes de récupération non utilisés pour désactiver la vérification en deux étapes.", "أدخل أحد رموز الاسترداد غير المستخدمة لإيقاف التحقق بخطوتين.", "Introduza um dos seus códigos de recuperação não utilizados para desativar a verificação em dois passos.", "Introduce uno de tus códigos de recuperación sin usar para desactivar la verificación en dos pasos.", "输入一个未使用的恢复码以关闭两步验证。", "輸入一個未使用的復原碼以關閉兩步驟驗證。", "2단계 인증을 끄려면 사용하지 않은 복구 코드 중 하나를 입력하세요.", "2段階認証をオフにするには、未使用の復旧コードのいずれかを入力してください。"),
    "Save your recovery codes" to listOf("Save your recovery codes", "Hifadhi misimbo yako ya urejeshaji", "Enregistrez vos codes de récupération", "احفظ رموز الاسترداد", "Guarde os seus códigos de recuperação", "Guarda tus códigos de recuperación", "保存你的恢复码", "儲存你的復原碼", "복구 코드를 저장하세요", "復旧コードを保存してください"),
    "Two-step verification is on. If you lose your phone, each of these codes lets you sign in once. They are shown only now, so store them somewhere safe and private." to listOf("Two-step verification is on. If you lose your phone, each of these codes lets you sign in once. They are shown only now, so store them somewhere safe and private.", "Uthibitishaji wa hatua mbili umewashwa. Ukipoteza simu yako, kila msimbo hapa hukuruhusu kuingia mara moja. Unaonyeshwa sasa tu, kwa hivyo uhifadhi mahali salama na faragha.", "La vérification en deux étapes est activée. Si vous perdez votre téléphone, chacun de ces codes permet une connexion. Ils ne sont affichés qu’une fois : conservez-les en lieu sûr et privé.", "التحقق بخطوتين مفعّل. إذا فقدت هاتفك، يتيح لك كل رمز من هذه الرموز تسجيل الدخول مرة واحدة. تُعرض الآن فقط، لذا احفظها في مكان آمن وخاص.", "A verificação em dois passos está ativa. Se perder o telemóvel, cada um destes códigos permite iniciar sessão uma vez. São mostrados apenas agora, por isso guarde-os num local seguro e privado.", "La verificación en dos pasos está activada. Si pierdes el teléfono, cada uno de estos códigos te permite iniciar sesión una vez. Solo se muestran ahora, así que guárdalos en un lugar seguro y privado.", "两步验证已开启。如果你丢失手机，每个恢复码可让你登录一次。它们只会显示这一次，请妥善保存在安全且私密的地方。", "兩步驟驗證已開啟。如果你遺失手機，每個復原碼都可讓你登入一次。這些代碼只會顯示這一次，請妥善保存在安全且私密的地方。", "2단계 인증이 켜졌습니다. 휴대폰을 잃어버리면 이 코드로 각각 한 번씩 로그인할 수 있습니다. 지금만 표시되므로 안전하고 비공개인 곳에 보관하세요.", "2段階認証がオンになりました。スマートフォンを紛失した場合、これらのコードでそれぞれ1回ログインできます。表示されるのは今回だけなので、安全で非公開の場所に保管してください。"),
    "HangOwler recovery codes" to listOf("HangOwler recovery codes", "Misimbo ya urejeshaji ya HangOwler", "Codes de récupération HangOwler", "رموز استرداد HangOwler", "Códigos de recuperação do HangOwler", "Códigos de recuperación de HangOwler", "HangOwler 恢复码", "HangOwler 復原碼", "HangOwler 복구 코드", "HangOwler 復旧コード"),
    "Copy codes" to listOf("Copy codes", "Nakili misimbo", "Copier les codes", "نسخ الرموز", "Copiar códigos", "Copiar códigos", "复制恢复码", "複製復原碼", "코드 복사", "コードをコピー"),
    "I saved them" to listOf("I saved them", "Nimeihifadhi", "Je les ai enregistrés", "لقد حفظتها", "Já os guardei", "Ya los guardé", "我已保存", "我已儲存", "저장했습니다", "保存しました")
)


private fun appTextCommonPart17(): Map<String, List<String>> = mapOf(
    "Find real things to do and places to go." to listOf("Find real things to do and places to go.", "Tafuta mambo halisi ya kufanya na maeneo ya kutembelea.", "Trouvez de vraies activités et des lieux à découvrir.", "اعثر على أنشطة حقيقية وأماكن يمكنك زيارتها.", "Encontre atividades reais e lugares para visitar.", "Encuentra actividades reales y lugares para visitar.", "发现真实可参与的活动和可去的地方。", "尋找真實可參與的活動與可前往的地點。", "실제로 즐길 수 있는 활동과 방문할 장소를 찾아보세요.", "実際に楽しめるイベントや訪れる場所を見つけましょう。"),
    "Real events, not sample listings" to listOf("Real events, not sample listings", "Matukio halisi, si orodha za mfano", "De vrais événements, pas des exemples", "فعاليات حقيقية، وليست قوائم تجريبية", "Eventos reais, não listas de demonstração", "Eventos reales, no listas de ejemplo", "真实活动，而非示例列表", "真實活動，而非範例清單", "샘플 목록이 아닌 실제 이벤트", "サンプルではなく実際のイベント"),
    "Explore upcoming events shared by HangOwler members. Book tickets in HangOwler when organisers publish availability. We never invent event listings or attendee counts." to listOf("Explore upcoming events shared by HangOwler members. Book tickets in HangOwler when organisers publish availability. We never invent event listings or attendee counts.", "Gundua matukio yajayo yaliyoshirikiwa na wanachama wa HangOwler. Weka nafasi ya tiketi ndani ya HangOwler waandaaji wanapochapisha upatikanaji. Hatuundi matukio au idadi ya washiriki ya kubuni.", "Découvrez les événements à venir partagés par les membres de HangOwler. Réservez dans HangOwler lorsque les organisateurs publient les disponibilités. Nous n’inventons ni événements ni nombres de participants.", "اكتشف الفعاليات القادمة التي يشاركها أعضاء HangOwler. احجز التذاكر داخل HangOwler عندما ينشر المنظمون التوافر. لا نختلق الفعاليات أو أعداد الحضور.", "Descubra os próximos eventos partilhados pelos membros do HangOwler. Reserve no HangOwler quando os organizadores publicarem a disponibilidade. Não inventamos eventos nem números de participantes.", "Descubre próximos eventos compartidos por miembros de HangOwler. Reserva en HangOwler cuando los organizadores publiquen disponibilidad. No inventamos eventos ni cifras de asistentes.", "探索 HangOwler 成员分享的即将举行活动。主办方发布票务余量后，可在 HangOwler 内订票。我们不会编造活动或参与人数。", "探索 HangOwler 成員分享的即將舉行活動。主辦方公布票券供應後，可在 HangOwler 內訂票。我們不會編造活動或參加人數。", "HangOwler 회원이 공유한 예정 이벤트를 둘러보세요. 주최자가 판매 가능 수량을 공개하면 HangOwler에서 예약할 수 있습니다. 이벤트나 참석자 수를 지어내지 않습니다.", "HangOwler メンバーが共有した今後のイベントを探しましょう。主催者が販売数を公開したら HangOwler 内で予約できます。イベントや参加人数を捏造しません。"),
    "Explore events in HangOwler" to listOf("Explore events in HangOwler", "Gundua matukio kwenye HangOwler", "Découvrir les événements sur HangOwler", "استكشف الفعاليات على HangOwler", "Explorar eventos no HangOwler", "Explorar eventos en HangOwler", "在 HangOwler 中探索活动", "在 HangOwler 中探索活動", "HangOwler에서 이벤트 둘러보기", "HangOwler でイベントを探す"),
    "Browse all public Otapp events ↗" to listOf("Browse all public Otapp events ↗", "Tazama matukio yote ya umma ya Otapp ↗", "Parcourir tous les événements publics d’Otapp ↗", "تصفّح جميع فعاليات Otapp العامة ↗", "Ver todos os eventos públicos do Otapp ↗", "Ver todos los eventos públicos de Otapp ↗", "浏览 Otapp 的所有公开活动 ↗", "瀏覽 Otapp 的所有公開活動 ↗", "Otapp의 모든 공개 이벤트 보기 ↗", "Otapp の公開イベントをすべて見る ↗"),
    "Nearby places" to listOf("Nearby places", "Maeneo ya karibu", "Lieux à proximité", "أماكن قريبة", "Locais próximos", "Lugares cercanos", "附近地点", "附近地點", "주변 장소", "近くの場所"),
    "Verified venue listings and live check-ins are not connected yet. This section will stay honest rather than showing made-up places or fake live activity." to listOf("Verified venue listings and live check-ins are not connected yet. This section will stay honest rather than showing made-up places or fake live activity.", "Orodha za maeneo zilizothibitishwa na taarifa za kuingia moja kwa moja bado hazijaunganishwa. Hatutaonyesha maeneo au shughuli za moja kwa moja za kubuni.", "Les lieux vérifiés et les arrivées en direct ne sont pas encore connectés. Nous préférons être transparents plutôt que d’afficher de faux lieux ou une activité inventée.", "لم يتم ربط قوائم الأماكن الموثّقة وتسجيلات الوصول المباشرة بعد. سنبقي هذا القسم صادقًا بدل عرض أماكن أو نشاط مباشر غير حقيقي.", "As listas de locais verificados e as entradas em direto ainda não estão ligadas. Preferimos ser transparentes a mostrar locais ou atividade inventados.", "Los lugares verificados y las entradas en directo aún no están conectados. Preferimos ser transparentes antes que mostrar lugares o actividad inventados.", "已验证的场所列表和实时签到尚未接入。我们会如实说明，而不会显示虚构地点或虚假动态。", "已驗證的地點清單和即時簽到尚未連線。我們會如實說明，不會顯示虛構地點或假動態。", "검증된 장소 목록과 실시간 체크인은 아직 연결되지 않았습니다. 가짜 장소나 활동을 보여주지 않고 정확하게 안내하겠습니다.", "確認済みの場所一覧やリアルタイムチェックインはまだ連携されていません。架空の場所や活動を表示せず、正確にお伝えします。"),
    "No browser is available to open this event link." to listOf("No browser is available to open this event link.", "Hakuna kivinjari kinachopatikana kufungua kiungo hiki cha tukio.", "Aucun navigateur n’est disponible pour ouvrir ce lien d’événement.", "لا يتوفر متصفح لفتح رابط الفعالية هذا.", "Não há um navegador disponível para abrir este link do evento.", "No hay ningún navegador disponible para abrir este enlace del evento.", "没有可用于打开此活动链接的浏览器。", "沒有可用來開啟此活動連結的瀏覽器。", "이 이벤트 링크를 열 수 있는 브라우저가 없습니다.", "このイベントリンクを開くブラウザーがありません。"),
    "Real upcoming events shared by the community." to listOf("Real upcoming events shared by the community.", "Matukio halisi yajayo yaliyoshirikiwa na jamii.", "De vrais événements à venir partagés par la communauté.", "فعاليات قادمة حقيقية يشاركها المجتمع.", "Eventos reais futuros partilhados pela comunidade.", "Próximos eventos reales compartidos por la comunidad.", "社区分享的真实即将举行活动。", "社群分享的真實即將舉行活動。", "커뮤니티가 공유한 실제 예정 이벤트입니다.", "コミュニティが共有した実際の開催予定イベントです。"),
    "Browse live events on Otapp" to listOf("Browse live events on Otapp", "Tazama matukio ya sasa kwenye Otapp", "Voir les événements en cours sur Otapp", "تصفّح الفعاليات الحالية على Otapp", "Ver eventos atuais no Otapp", "Ver eventos actuales en Otapp", "浏览 Otapp 上的活动", "瀏覽 Otapp 上的活動", "Otapp에서 진행 중인 이벤트 보기", "Otapp のイベントを見る"),
    "Open the public Otapp event catalogue and ticket pages." to listOf("Open the public Otapp event catalogue and ticket pages.", "Fungua orodha ya umma ya matukio ya Otapp na kurasa za tiketi.", "Ouvrez le catalogue public des événements Otapp et les pages de billetterie.", "افتح دليل فعاليات Otapp العام وصفحات التذاكر.", "Abra o catálogo público de eventos do Otapp e as páginas de bilhetes.", "Abre el catálogo público de eventos de Otapp y las páginas de entradas.", "打开 Otapp 公开活动目录和门票页面。", "開啟 Otapp 公開活動目錄和門票頁面。", "Otapp 공개 이벤트 목록과 티켓 페이지를 엽니다.", "Otapp の公開イベント一覧とチケットページを開きます。"),
    "No community events yet" to listOf("No community events yet", "Bado hakuna matukio ya jamii", "Aucun événement communautaire pour le moment", "لا توجد فعاليات مجتمعية بعد", "Ainda não há eventos da comunidade", "Todavía no hay eventos de la comunidad", "暂无社区活动", "目前還沒有社群活動", "아직 커뮤니티 이벤트가 없습니다", "コミュニティイベントはまだありません"),
    "Share an upcoming Otapp event below so other HangOwler members can discover it." to listOf("Share an upcoming Otapp event below so other HangOwler members can discover it.", "Shiriki hapa chini tukio lijalo la Otapp ili wanachama wengine wa HangOwler waligundue.", "Partagez ci-dessous un événement Otapp à venir pour que les autres membres de HangOwler puissent le découvrir.", "شارك أدناه فعالية قادمة من Otapp ليتمكن أعضاء HangOwler الآخرون من اكتشافها.", "Partilhe abaixo um próximo evento do Otapp para que outros membros do HangOwler o possam descobrir.", "Comparte abajo un próximo evento de Otapp para que otros miembros de HangOwler puedan descubrirlo.", "在下方分享即将举行的 Otapp 活动，让其他 HangOwler 成员也能发现它。", "在下方分享即將舉行的 Otapp 活動，讓其他 HangOwler 成員也能發現。", "아래에 예정된 Otapp 이벤트를 공유해 다른 HangOwler 회원도 찾을 수 있게 하세요.", "今後開催される Otapp イベントを下で共有して、ほかの HangOwler メンバーにも知らせましょう。"),
    "Untitled event" to listOf("Untitled event", "Tukio lisilo na jina", "Événement sans titre", "فعالية بلا عنوان", "Evento sem título", "Evento sin título", "未命名活动", "未命名活動", "제목 없는 이벤트", "タイトルのないイベント"),
    "View tickets on Otapp ↗" to listOf("View tickets on Otapp ↗", "Tazama tiketi kwenye Otapp ↗", "Voir les billets sur Otapp ↗", "عرض التذاكر على Otapp ↗", "Ver bilhetes no Otapp ↗", "Ver entradas en Otapp ↗", "在 Otapp 查看门票 ↗", "在 Otapp 查看門票 ↗", "Otapp에서 티켓 보기 ↗", "Otapp でチケットを見る ↗"),
    "Share an Otapp event" to listOf("Share an Otapp event", "Shiriki tukio la Otapp", "Partager un événement Otapp", "مشاركة فعالية من Otapp", "Partilhar um evento do Otapp", "Compartir un evento de Otapp", "分享 Otapp 活动", "分享 Otapp 活動", "Otapp 이벤트 공유", "Otapp のイベントを共有"),
    "Add a real event link for the HangOwler community." to listOf("Add a real event link for the HangOwler community.", "Ongeza kiungo halisi cha tukio kwa jamii ya HangOwler.", "Ajoutez un vrai lien d’événement pour la communauté HangOwler.", "أضف رابط فعالية حقيقيًا لمجتمع HangOwler.", "Adicione um link real de evento para a comunidade HangOwler.", "Añade un enlace real de evento para la comunidad HangOwler.", "为 HangOwler 社区添加真实活动链接。", "為 HangOwler 社群新增真實活動連結。", "HangOwler 커뮤니티에 실제 이벤트 링크를 추가하세요.", "HangOwler コミュニティに実際のイベントリンクを追加しましょう。"),
    "Event name" to listOf("Event name", "Jina la tukio", "Nom de l’événement", "اسم الفعالية", "Nome do evento", "Nombre del evento", "活动名称", "活動名稱", "이벤트 이름", "イベント名"),
    "Venue / location" to listOf("Venue / location", "Ukumbi / eneo", "Lieu / emplacement", "المكان / الموقع", "Local / localização", "Lugar / ubicación", "场地 / 地点", "場地 / 地點", "장소 / 위치", "会場 / 場所"),
    "Choose date and time" to listOf("Choose date and time", "Chagua tarehe na muda", "Choisir la date et l’heure", "اختر التاريخ والوقت", "Escolher data e hora", "Elegir fecha y hora", "选择日期和时间", "選擇日期和時間", "날짜 및 시간 선택", "日時を選択"),
    "Otapp event or ticket link" to listOf("Otapp event or ticket link", "Kiungo cha tukio au tiketi cha Otapp", "Lien de l’événement ou du billet Otapp", "رابط فعالية أو تذكرة Otapp", "Link do evento ou bilhete do Otapp", "Enlace del evento o entrada de Otapp", "Otapp 活动或门票链接", "Otapp 活動或門票連結", "Otapp 이벤트 또는 티켓 링크", "Otapp イベントまたはチケットのリンク"),
    "Event shared with HangOwler." to listOf("Event shared with HangOwler.", "Tukio limeshirikiwa na HangOwler.", "Événement partagé avec HangOwler.", "تمت مشاركة الفعالية مع HangOwler.", "Evento partilhado com o HangOwler.", "Evento compartido con HangOwler.", "活动已分享到 HangOwler。", "活動已分享到 HangOwler。", "이벤트를 HangOwler와 공유했습니다.", "イベントを HangOwler と共有しました。"),
    "Sharing event…" to listOf("Sharing event…", "Inashiriki tukio…", "Partage de l’événement…", "جارٍ مشاركة الفعالية…", "A partilhar evento…", "Compartiendo evento…", "正在分享活动…", "正在分享活動…", "이벤트 공유 중…", "イベントを共有中…"),
    "Share event" to listOf("Share event", "Shiriki tukio", "Partager l’événement", "مشاركة الفعالية", "Partilhar evento", "Compartir evento", "分享活动", "分享活動", "이벤트 공유", "イベントを共有"),
    "Only Otapp event links are accepted. HangOwler never asks for or stores your Otapp password." to listOf("Only Otapp event links are accepted. HangOwler never asks for or stores your Otapp password.", "Viungo vya matukio ya Otapp pekee ndivyo vinavyokubaliwa. HangOwler haiombi wala kuhifadhi nenosiri lako la Otapp.", "Seuls les liens d’événements Otapp sont acceptés. HangOwler ne demande ni ne stocke votre mot de passe Otapp.", "تُقبل روابط فعاليات Otapp فقط. لا يطلب HangOwler كلمة مرور Otapp الخاصة بك ولا يخزنها.", "Só são aceites links de eventos do Otapp. O HangOwler nunca pede nem guarda a sua palavra-passe do Otapp.", "Solo se aceptan enlaces de eventos de Otapp. HangOwler nunca solicita ni almacena tu contraseña de Otapp.", "仅接受 Otapp 活动链接。HangOwler 不会要求或保存你的 Otapp 密码。", "僅接受 Otapp 活動連結。HangOwler 不會要求或儲存你的 Otapp 密碼。", "Otapp 이벤트 링크만 허용됩니다. HangOwler는 Otapp 비밀번호를 요청하거나 저장하지 않습니다.", "Otapp のイベントリンクのみ利用できます。HangOwler が Otapp のパスワードを尋ねたり保存したりすることはありません。"),
    "Add" to listOf("Add", "Ongeza", "Ajouter", "إضافة", "Adicionar", "Añadir", "添加", "新增", "추가", "追加")
)

private fun appTextCommonPart18(): Map<String, List<String>> = mapOf(
    "Looks & Feel" to listOf("Looks & Feel", "Muonekano na hisia", "Apparence et style", "المظهر والإحساس", "Aparência e estilo", "Aspecto y estilo", "外观与体验", "外觀與體驗", "모양 및 느낌", "모양 및 느낌"),
    "Make HangOwler feel like yours. Changes are saved on this device." to listOf("Make HangOwler feel like yours. Changes are saved on this device.", "Fanya HangOwler iwe ya kwako. Mabadiliko huhifadhiwa kwenye kifaa hiki.", "Personnalisez HangOwler. Les modifications sont enregistrées sur cet appareil.", "اجعل HangOwler يناسبك. تُحفظ التغييرات على هذا الجهاز.", "Personalize o HangOwler. As alterações são guardadas neste dispositivo.", "Personaliza HangOwler. Los cambios se guardan en este dispositivo.", "让 HangOwler 更符合你的风格。更改会保存在此设备上。", "讓 HangOwler 更符合你的風格。變更會儲存在此裝置上。", "HangOwler를 나만의 스타일로 꾸며보세요. 변경 사항은 이 기기에 저장됩니다.", "HangOwlerを自分好みに設定できます。変更はこの端末に保存されます。"),
    "HangOwler preview" to listOf("HangOwler preview", "Muonekano wa HangOwler", "Aperçu de HangOwler", "معاينة HangOwler", "Pré-visualização do HangOwler", "Vista previa de HangOwler", "HangOwler 预览", "HangOwler 預覽", "HangOwler 미리보기", "HangOwlerのプレビュー"),
    "Your chosen colors across the app" to listOf("Your chosen colors across the app", "Rangi ulizochagua kwenye programu nzima", "Vos couleurs dans toute l’application", "الألوان التي اخترتها في التطبيق", "As cores escolhidas em toda a aplicação", "Los colores que elegiste en toda la aplicación", "你选择的颜色将应用于整个应用", "你選擇的顏色會套用至整個應用程式", "앱 전체에 적용되는 선택한 색상", "アプリ全体に適用される選択した色"),
    "Theme" to listOf("Theme", "Mandhari", "Thème", "السمة", "Tema", "Tema", "主题", "主題", "테마", "テーマ"),
    "Accent color" to listOf("Accent color", "Rangi ya msisitizo", "Couleur d’accentuation", "اللون البارز", "Cor de destaque", "Color de énfasis", "强调色", "強調色", "강조 색상", "アクセントカラー"),
    "Selected" to listOf("Selected", "Imechaguliwa", "Sélectionné", "محدد", "Selecionado", "Seleccionado", "已选择", "已選取", "선택됨", "選択済み"),
    "Text size" to listOf("Text size", "Ukubwa wa maandishi", "Taille du texte", "حجم النص", "Tamanho do texto", "Tamaño del texto", "文字大小", "文字大小", "텍스트 크기", "文字サイズ"),
    "Text size changes apply across the app and are saved on this device." to listOf("Text size changes apply across the app and are saved on this device.", "Mabadiliko ya ukubwa wa maandishi hutumika kwenye programu nzima na huhifadhiwa kwenye kifaa hiki.", "La taille du texte est modifiée dans toute l’application et enregistrée sur cet appareil.", "تُطبّق تغييرات حجم النص في التطبيق كله وتُحفظ على هذا الجهاز.", "As alterações do tamanho do texto aplicam-se a toda a aplicação e são guardadas neste dispositivo.", "Los cambios en el tamaño del texto se aplican a toda la aplicación y se guardan en este dispositivo.", "文字大小更改会应用于整个应用，并保存在此设备上。", "文字大小變更會套用至整個應用程式，並儲存在此裝置上。", "텍스트 크기 변경은 앱 전체에 적용되며 이 기기에 저장됩니다.", "文字サイズの変更はアプリ全体に適用され、この端末に保存されます。"),
    "Reduce motion" to listOf("Reduce motion", "Punguza mjongeo", "Réduire les animations", "تقليل الحركة", "Reduzir movimento", "Reducir movimiento", "减少动态效果", "減少動態效果", "동작 줄이기", "視差効果を減らす"),
    "Use simpler, quicker page transitions." to listOf("Use simpler, quicker page transitions.", "Tumia mabadiliko ya kurasa yaliyo rahisi na ya haraka.", "Utilisez des transitions de page plus simples et rapides.", "استخدم انتقالات صفحات أبسط وأسرع.", "Use transições de página mais simples e rápidas.", "Usa transiciones de página más sencillas y rápidas.", "使用更简单、更快速的页面过渡效果。", "使用更簡單、更快速的頁面轉場效果。", "더 단순하고 빠른 페이지 전환을 사용합니다.", "よりシンプルで速いページ切り替えを使用します。")
)


private fun appTextCommonPart19(): Map<String, List<String>> = mapOf(
    "Real events happening across Tanzania through 31 December." to listOf("Real events happening across Tanzania through 31 December.", "Matukio halisi kote Tanzania hadi tarehe 31 Desemba.", "Des événements réels partout en Tanzanie jusqu’au 31 décembre.", "فعاليات حقيقية في أنحاء تنزانيا حتى 31 ديسمبر.", "Eventos reais em toda a Tanzânia até 31 de dezembro.", "Eventos reales en toda Tanzania hasta el 31 de diciembre.", "截至12月31日，坦桑尼亚各地的真实活动。", "截至12月31日，坦尚尼亞各地的真實活動。", "12월 31일까지 탄자니아 전역에서 열리는 실제 이벤트입니다.", "12月31日までタンザニア各地で開催される実際のイベントです。"),
    "Search events, venues or cities" to listOf("Search events, venues or cities", "Tafuta matukio, maeneo au miji", "Rechercher des événements, lieux ou villes", "ابحث عن الفعاليات أو الأماكن أو المدن", "Pesquisar eventos, locais ou cidades", "Buscar eventos, lugares o ciudades", "搜索活动、场地或城市", "搜尋活動、場地或城市", "이벤트, 장소 또는 도시 검색", "イベント、会場、都市を検索"),
    "Location" to listOf("Location", "Mahali", "Lieu", "الموقع", "Localização", "Ubicación", "地点", "地點", "위치", "場所"),
    "Category" to listOf("Category", "Aina", "Catégorie", "الفئة", "Categoria", "Categoría", "类别", "類別", "카테고리", "カテゴリ"),
    "No matching events" to listOf("No matching events", "Hakuna matukio yanayolingana", "Aucun événement correspondant", "لا توجد فعاليات مطابقة", "Nenhum evento correspondente", "No hay eventos coincidentes", "没有符合条件的活动", "沒有符合條件的活動", "일치하는 이벤트가 없습니다", "一致するイベントはありません"),
    "Try another city, category or search." to listOf("Try another city, category or search.", "Jaribu mji, aina au utafutaji mwingine.", "Essayez une autre ville, catégorie ou recherche.", "جرّب مدينة أو فئة أو بحثًا آخر.", "Experimente outra cidade, categoria ou pesquisa.", "Prueba otra ciudad, categoría o búsqueda.", "请尝试其他城市、类别或搜索词。", "請嘗試其他城市、類別或搜尋詞。", "다른 도시, 카테고리 또는 검색어를 시도하세요.", "別の都市、カテゴリ、検索語をお試しください。"),
    "Confirm with organiser" to listOf("Confirm with organiser", "Thibitisha na mwandaaji", "À confirmer auprès de l’organisateur", "يرجى التأكيد مع المنظم", "Confirme com o organizador", "Confirma con el organizador", "请向主办方确认", "請向主辦方確認", "주최자에게 확인하세요", "主催者にご確認ください"),
    "Share an event" to listOf("Share an event", "Shiriki tukio", "Partager un événement", "مشاركة فعالية", "Partilhar um evento", "Compartir un evento", "分享活动", "分享活動", "이벤트 공유", "イベントを共有"),
    "Add an event from an organiser or public event page." to listOf("Add an event from an organiser or public event page.", "Ongeza tukio kutoka kwa mwandaaji au ukurasa wa umma wa tukio.", "Ajoutez un événement depuis une page publique ou celle de l’organisateur.", "أضف فعالية من صفحة المنظم أو صفحة عامة للفعالية.", "Adicione um evento a partir de uma página pública ou do organizador.", "Añade un evento desde una página pública o del organizador.", "从主办方或公开活动页面添加活动。", "從主辦方或公開活動頁面新增活動。", "주최자 또는 공개 이벤트 페이지에서 이벤트를 추가하세요.", "主催者または公開イベントページからイベントを追加します。"),
    "Event or organiser link" to listOf("Event or organiser link", "Kiungo cha tukio au mwandaaji", "Lien de l’événement ou de l’organisateur", "رابط الفعالية أو المنظم", "Link do evento ou organizador", "Enlace del evento o del organizador", "活动或主办方链接", "活動或主辦方連結", "이벤트 또는 주최자 링크", "イベントまたは主催者のリンク"),
    "Use a public HTTPS event or organiser page. Check event details with the organiser before travelling." to listOf("Use a public HTTPS event or organiser page. Check event details with the organiser before travelling.", "Tumia ukurasa wa tukio au mwandaaji wa HTTPS. Thibitisha maelezo na mwandaaji kabla ya kusafiri.", "Utilisez une page HTTPS publique. Vérifiez les détails auprès de l’organisateur avant de vous déplacer.", "استخدم صفحة عامة آمنة للفعالية أو المنظم. تحقق من التفاصيل قبل الذهاب.", "Use uma página HTTPS pública do evento ou organizador. Confirme os detalhes antes de se deslocar.", "Usa una página HTTPS pública del evento u organizador. Confirma los detalles antes de desplazarte.", "请使用公开的 HTTPS 活动或主办方页面，出发前向主办方确认详情。", "請使用公開的 HTTPS 活動或主辦方頁面，出發前向主辦方確認詳情。", "공개 HTTPS 이벤트 또는 주최자 페이지를 사용하고 방문 전에 세부 정보를 확인하세요.", "公開HTTPSイベントまたは主催者ページを使用し、出発前に詳細を確認してください。"),
    "EVENT DETAILS" to listOf("EVENT DETAILS", "MAELEZO YA TUKIO", "DÉTAILS DE L’ÉVÉNEMENT", "تفاصيل الفعالية", "DETALHES DO EVENTO", "DETALLES DEL EVENTO", "活动详情", "活動詳情", "이벤트 세부정보", "イベント詳細"),
    "Listing source: " to listOf("Listing source: ", "Chanzo cha tangazo: ", "Source de l’annonce : ", "مصدر الإعلان: ", "Fonte da listagem: ", "Fuente del anuncio: ", "信息来源：", "資訊來源：", "목록 출처: ", "掲載元: "),
    "Event details & tickets ↗" to listOf("Event details & tickets ↗", "Maelezo ya tukio na tiketi ↗", "Détails et billets de l’événement ↗", "تفاصيل الفعالية والتذاكر ↗", "Detalhes e bilhetes do evento ↗", "Detalles y entradas del evento ↗", "活动详情和门票 ↗", "活動詳情與門票 ↗", "이벤트 세부정보 및 티켓 ↗", "イベント詳細・チケット ↗"),
    "All" to listOf("All", "Yote", "Tout", "الكل", "Todos", "Todos", "全部", "全部", "전체", "すべて"),
    "Other Tanzania" to listOf("Other Tanzania", "Maeneo mengine Tanzania", "Autres régions de Tanzanie", "مناطق أخرى في تنزانيا", "Outras regiões da Tanzânia", "Otras zonas de Tanzania", "坦桑尼亚其他地区", "坦尚尼亞其他地區", "탄자니아 기타 지역", "タンザニアのその他の地域"),
    "Music" to listOf("Music", "Muziki", "Musique", "موسيقى", "Música", "Música", "音乐", "音樂", "음악", "音楽"),
    "Culture" to listOf("Culture", "Utamaduni", "Culture", "ثقافة", "Cultura", "Cultura", "文化", "文化", "문화", "文化"),
    "Sports" to listOf("Sports", "Michezo", "Sports", "رياضة", "Desporto", "Deportes", "体育", "體育", "스포츠", "スポーツ"),
    "Food" to listOf("Food", "Chakula", "Gastronomie", "طعام", "Comida", "Comida", "美食", "美食", "음식", "フード"),
    "Arts" to listOf("Arts", "Sanaa", "Arts", "فنون", "Artes", "Artes", "艺术", "藝術", "예술", "アート"),
    "Nightlife" to listOf("Nightlife", "Burudani za usiku", "Vie nocturne", "الحياة الليلية", "Vida noturna", "Vida nocturna", "夜生活", "夜生活", "나이트라이프", "ナイトライフ"),
    "Comedy" to listOf("Comedy", "Vichekesho", "Humour", "كوميديا", "Comédia", "Comedia", "喜剧", "喜劇", "코미디", "コメディ"),
    "Family" to listOf("Family", "Familia", "Famille", "عائلة", "Família", "Familia", "亲子", "親子", "가족", "ファミリー"),
    "Expo" to listOf("Expo", "Maonyesho", "Salon", "معرض", "Exposição", "Exposición", "展览", "展覽", "박람회", "展示会"),
    "Festival" to listOf("Festival", "Tamasha", "Festival", "مهرجان", "Festival", "Festival", "节庆", "節慶", "축제", "フェスティバル"),
    "Activities" to listOf("Activities", "Shughuli", "Activités", "أنشطة", "Atividades", "Actividades", "活动", "活動", "활동", "アクティビティ"),
    "Community" to listOf("Community", "Jamii", "Communauté", "مجتمع", "Comunidade", "Comunidad", "社区", "社群", "커뮤니티", "コミュニティ"),
)


private val appTextTranslations: Map<String, List<String>> by lazy {
    appTextTPart0() + appTextTPart1() + appTextTPart98() + appTextTPart99() + appTextTPart100() + appTextCommonPart16() +
        appTextCommonPart0() + appTextCommonPart1() + appTextCommonPart2() +
        appTextCommonPart3() + appTextCommonPart4() + appTextCommonPart5() +
        appTextCommonPart6() + appTextCommonPart7() + appTextCommonPart8() +
        appTextCommonPart9() + appTextCommonPart10() + appTextCommonPart11() +
        appTextCommonPart12() + appTextCommonPart13() + appTextCommonPart14() +
        appTextCommonPart15() +
        appTextCommonPart16() +
        appTextCommonPart17() +
        appTextCommonPart18() +
        appTextCommonPart19() +
        appTextCommonPart20()
}


private fun appTextCommonPart20(): Map<String, List<String>> = mapOf(
    "Book tickets" to listOf("Book tickets","Weka nafasi ya tiketi","Réserver des billets","احجز التذاكر","Reservar bilhetes","Reservar entradas","预订门票","預訂門票","티켓 예약","チケットを予約"),
    "An organiser ticket link is available, but HangOwler checkout will not redirect you to an unverified payment page." to listOf("An organiser ticket link is available, but HangOwler checkout will not redirect you to an unverified payment page.","Kiungo cha tiketi cha mwandaaji kinapatikana, lakini malipo ya HangOwler hayatakupeleka kwenye ukurasa wa malipo usiothibitishwa.","Un lien de billetterie de l’organisateur est disponible, mais le paiement HangOwler ne vous redirigera pas vers une page non vérifiée.","رابط تذاكر المنظم متاح، لكن الدفع عبر HangOwler لن يحوّلك إلى صفحة دفع غير موثوقة.","Existe um link de bilhetes do organizador, mas o checkout HangOwler não redireciona para páginas de pagamento não verificadas.","Hay un enlace de entradas del organizador, pero HangOwler no te enviará a una página de pago no verificada.","主办方提供了票务链接，但 HangOwler 结账不会将你重定向到未经验证的付款页面。","主辦方提供了票務連結，但 HangOwler 結帳不會將你重新導向未經驗證的付款頁面。","주최자 티켓 링크가 있지만 HangOwler 결제는 확인되지 않은 결제 페이지로 이동하지 않습니다.","主催者のチケットリンクはありますが、HangOwler の決済は未確認の支払いページへ移動しません。"),
    "CHECKOUT" to listOf("CHECKOUT","MALIPO","PAIEMENT","إتمام الدفع","PAGAMENTO","PAGO","结账","結帳","결제","チェックアウト"),
    "Tickets" to listOf("Tickets","Tiketi","Billets","التذاكر","Bilhetes","Entradas","门票","門票","티켓","チケット"),
    "General admission" to listOf("General admission","Kiingilio cha kawaida","Admission générale","دخول عام","Entrada geral","Entrada general","普通票","一般票","일반 입장","一般入場"),
    "Price to be confirmed by organiser" to listOf("Price to be confirmed by organiser","Bei ithibitishwe na mwandaaji","Prix à confirmer par l’organisateur","يجب تأكيد السعر من المنظم","Preço a confirmar pelo organizador","Precio por confirmar con el organizador","价格需由主办方确认","價格需由主辦方確認","가격은 주최자에게 확인해야 합니다","価格は主催者に確認してください"),
    "Payment method" to listOf("Payment method","Njia ya malipo","Mode de paiement","طريقة الدفع","Método de pagamento","Método de pago","付款方式","付款方式","결제 수단","支払い方法"),
    "Payments are not connected yet" to listOf("Payments are not connected yet","Huduma za malipo bado hazijaunganishwa","Les paiements ne sont pas encore connectés","لم يتم ربط خدمات الدفع بعد","Os pagamentos ainda não estão ligados","Los pagos aún no están conectados","付款服务尚未接通","付款服務尚未連線","결제 서비스가 아직 연결되지 않았습니다","決済サービスはまだ接続されていません"),
    "HangOwler has not been given verified merchant credentials or ticket inventory for this event. No money will be requested or charged." to listOf("HangOwler has not been given verified merchant credentials or ticket inventory for this event. No money will be requested or charged.","HangOwler haijapewa taarifa za mfanyabiashara zilizothibitishwa au idadi ya tiketi za tukio hili. Hakuna fedha zitakazoombwa au kutozwa.","HangOwler ne dispose pas encore d’identifiants marchands vérifiés ni d’inventaire de billets pour cet événement. Aucun paiement ne sera demandé ni prélevé.","لم يتم تزويد HangOwler ببيانات تاجر موثقة أو بمخزون تذاكر لهذه الفعالية. لن يُطلب أي مبلغ ولن يتم الخصم.","O HangOwler ainda não recebeu credenciais comerciais verificadas nem inventário de bilhetes para este evento. Nenhum valor será solicitado ou cobrado.","HangOwler aún no dispone de credenciales de comerciante verificadas ni de inventario de entradas para este evento. No se solicitará ni cobrará dinero.","HangOwler 尚未获得此活动的商户验证凭据或门票库存。不会请求或收取任何款项。","HangOwler 尚未取得此活動的商家驗證憑證或門票庫存。不會要求或收取任何款項。","HangOwler는 이 이벤트의 확인된 가맹점 정보나 티켓 재고를 아직 받지 못했습니다. 결제를 요청하거나 청구하지 않습니다.","HangOwler はこのイベントの確認済み加盟店認証情報やチケット在庫をまだ取得していません。料金の請求や支払い要求は行いません。"),
    "Get tickets from the organiser" to listOf("Get tickets from the organiser", "Pata tiketi kutoka kwa mwandaaji", "Obtenir les billets auprès de l’organisateur", "احصل على التذاكر من المنظّم", "Obter bilhetes do organizador", "Conseguir entradas del organizador", "向主办方购票", "向主辦方購票", "주최자에게서 티켓 받기", "主催者からチケットを入手"),
    "Visit organiser page" to listOf("Visit organiser page", "Tembelea ukurasa wa mwandaaji", "Visiter la page de l’organisateur", "زيارة صفحة المنظّم", "Visitar a página do organizador", "Visitar la página del organizador", "访问主办方页面", "造訪主辦方頁面", "주최자 페이지 방문", "主催者ページを開く"),
    "View original listing" to listOf("View original listing", "Tazama tangazo la asili", "Voir l’annonce d’origine", "عرض الإدراج الأصلي", "Ver o anúncio original", "Ver el anuncio original", "查看原始列表", "查看原始刊登", "원본 목록 보기", "元の掲載ページを見る"),
    "Tickets are sold by the organiser. HangOwler opens their page so you buy directly from them." to listOf("Tickets are sold by the organiser. HangOwler opens their page so you buy directly from them.", "Tiketi zinauzwa na mwandaaji. HangOwler inafungua ukurasa wao ili ununue moja kwa moja kwao.", "Les billets sont vendus par l’organisateur. HangOwler ouvre sa page pour que vous achetiez directement chez lui.", "يبيع المنظّم التذاكر. يفتح HangOwler صفحته لتشتري منه مباشرة.", "Os bilhetes são vendidos pelo organizador. O HangOwler abre a página dele para comprar diretamente.", "El organizador vende las entradas. HangOwler abre su página para que compres directamente.", "票由主办方出售。HangOwler 会打开其页面，您可直接向其购买。", "票券由主辦方販售。HangOwler 會開啟其頁面，您可直接向其購買。", "티켓은 주최자가 판매합니다. HangOwler가 주최자 페이지를 열어 직접 구매할 수 있습니다.", "チケットは主催者が販売します。HangOwler が主催者のページを開くので、直接購入できます。"),
    "The organiser hasn’t shared a ticket link yet. Confirm the details with them before you go." to listOf("The organiser hasn’t shared a ticket link yet. Confirm the details with them before you go.", "Mwandaaji bado hajashiriki kiungo cha tiketi. Thibitisha maelezo naye kabla ya kwenda.", "L’organisateur n’a pas encore partagé de lien de billetterie. Confirmez les détails avec lui avant d’y aller.", "لم يشارك المنظّم رابط التذاكر بعد. تأكد من التفاصيل معه قبل الذهاب.", "O organizador ainda não partilhou um link de bilhetes. Confirme os detalhes com ele antes de ir.", "El organizador aún no ha compartido un enlace de entradas. Confirma los detalles con él antes de ir.", "主办方尚未分享购票链接。出发前请向其确认详情。", "主辦方尚未分享購票連結。出發前請向其確認詳情。", "주최자가 아직 티켓 링크를 공유하지 않았습니다. 가기 전에 세부 정보를 확인하세요.", "主催者はまだチケットのリンクを共有していません。行く前に詳細を確認してください。"),
    "Payments not available yet" to listOf("Payments not available yet","Malipo bado hayapatikani","Paiements indisponibles pour le moment","الدفع غير متاح بعد","Pagamentos ainda indisponíveis","Los pagos aún no están disponibles","付款暂不可用","付款尚未開放","결제를 아직 사용할 수 없습니다","支払いはまだ利用できません"),
    "Back to event" to listOf("Back to event","Rudi kwenye tukio","Retour à l’événement","العودة إلى الفعالية","Voltar ao evento","Volver al evento","返回活动","返回活動","이벤트로 돌아가기","イベントに戻る"),
    "Checking ticket availability…" to listOf("Checking ticket availability…","Inakagua upatikanaji wa tiketi…","Vérification des billets disponibles…","جارٍ التحقق من توفر التذاكر…","A verificar a disponibilidade de bilhetes…","Comprobando disponibilidad de entradas…","正在检查门票余量…","正在檢查門票餘量…","티켓 잔여 수량 확인 중…","チケットの空き状況を確認中…"),
    "The organiser has not published ticket types and availability for this event yet. You can review the event, but booking is not open." to listOf("The organiser has not published ticket types and availability for this event yet. You can review the event, but booking is not open.","Mwandaaji bado hajachapisha aina na upatikanaji wa tiketi za tukio hili. Unaweza kuona tukio, lakini nafasi bado hazijafunguliwa.","L’organisateur n’a pas encore publié les types de billets ni leur disponibilité. Vous pouvez consulter l’événement, mais les réservations ne sont pas ouvertes.","لم ينشر المنظم أنواع التذاكر أو مدى توفرها بعد. يمكنك مراجعة الفعالية، لكن الحجز غير مفتوح.","O organizador ainda não publicou os tipos nem a disponibilidade dos bilhetes. Pode consultar o evento, mas as reservas ainda não estão abertas.","El organizador aún no ha publicado los tipos ni la disponibilidad de entradas. Puedes consultar el evento, pero las reservas no están abiertas.","主办方尚未发布此活动的票种和余量。你可以查看活动，但暂未开放预订。","主辦方尚未公布此活動的票種與餘量。你可以查看活動，但尚未開放預訂。","주최자가 아직 티켓 종류와 잔여 수량을 공개하지 않았습니다. 이벤트는 볼 수 있지만 예약은 열리지 않았습니다.","主催者はまだチケット種別と空き状況を公開していません。イベントは確認できますが、予約は開始されていません。"),
    "tickets remaining" to listOf("tickets remaining","tiketi zimebaki","billets restants","تذاكر متبقية","bilhetes restantes","entradas restantes","剩余门票","剩餘門票","남은 티켓","残りチケット"),
    "Not available" to listOf("Not available","Haipatikani","Indisponible","غير متاح","Indisponível","No disponible","不可用","無法使用","사용할 수 없음","利用できません"),
    "Quantity" to listOf("Quantity","Idadi","Quantité","الكمية","Quantidade","Cantidad","数量","數量","수량","数量"),
    "Decrease ticket quantity" to listOf("Decrease ticket quantity","Punguza idadi ya tiketi","Réduire la quantité de billets","تقليل عدد التذاكر","Diminuir a quantidade de bilhetes","Reducir la cantidad de entradas","减少门票数量","減少門票數量","티켓 수량 줄이기","チケット数を減らす"),
    "Increase ticket quantity" to listOf("Increase ticket quantity","Ongeza idadi ya tiketi","Augmenter la quantité de billets","زيادة عدد التذاكر","Aumentar a quantidade de bilhetes","Aumentar la cantidad de entradas","增加门票数量","增加門票數量","티켓 수량 늘리기","チケット数を増やす")
)

internal fun appText(key: String, language: AppLanguage = activeAppLanguage): String {
    val translations = appTextTranslations[key] ?: return key
    return translations.getOrNull(language.ordinal) ?: translations.firstOrNull() ?: key
}


private fun localizedServerError(message: String?, language: AppLanguage): String {
    val normalized = message.orEmpty().trim().lowercase()
    val key = when {
        normalized.contains("email_exists") || normalized.contains("already exists with this email") || normalized.contains("already uses this email") || normalized.contains("email already in use") -> "An account already exists with this email. Sign in instead."
        normalized.contains("firebase sign-in could not be verified") -> "Firebase could not verify this sign-in. Check that the app is registered in the correct Firebase project and try again."
        normalized.contains("email address is not verified") || normalized.contains("email_not_verified") -> "Your email address is not verified. Open the verification link in your inbox, then sign in again."
        normalized.contains("sign-in provider is not supported") || normalized.contains("operation_not_allowed") -> "This sign-in method is not enabled for HangOwler. Enable Email/Password and Google in Firebase Authentication."
        normalized.contains("older hangowler account") -> "This email belongs to an older HangOwler account. Sign in with its original username and password, then contact support to link it."
        normalized.contains("invalid_email") || normalized.contains("badly formatted") -> "Enter a valid email address."
        normalized.contains("weak_password") || normalized.contains("password should be at least") -> "Choose a stronger password with at least 6 characters."
        normalized.contains("incorrect username or password") -> "Username or password is incorrect. Check your details and try again."
        normalized.contains("email_not_found") || normalized.contains("invalid_password") || normalized.contains("invalid_login_credentials") || normalized.contains("wrong-password") || normalized.contains("invalid credential") || normalized.contains("incorrect password") -> "Email or password is incorrect. Check your details and try again."
        normalized.contains("user_disabled") || normalized.contains("account has been disabled") -> "This account has been disabled. Contact support."
        normalized.contains("too_many_attempts") || normalized.contains("too many attempts") || normalized.contains("too many requests") || normalized.contains("quota exceeded") -> "Too many attempts. Wait a little and try again."
        normalized.contains("not found") || normalized.contains("does not exist") -> "This item could not be found. Refresh and try again."
        normalized.contains("network") || normalized.contains("timeout") || normalized.contains("unable to resolve host") || normalized.contains("connection") -> "Network request failed. Check your connection and try again."
        normalized.contains("call") || normalized.contains("websocket") || normalized.contains("signal") -> "Calls are unavailable right now. Try again later."
        normalized.contains("location") || normalized.contains("recipient has approved") -> "Location sharing couldn’t be updated. Try again."
        normalized.contains("channel") -> "This channel action couldn’t be completed. Try again."
        normalized.contains("attachment") || normalized.contains("file type") -> "Could not attach this file."
        normalized.contains("message") || normalized.contains("reaction") -> "Message action failed. Try again."
        normalized.contains("permission") || normalized.contains("forbidden") || normalized.contains("unauthorized") || normalized.startsWith("only ") -> "You don’t have permission to do that."
        normalized.contains("conversation") || normalized.contains("group") || normalized.contains("chat") || normalized.contains("cannot") || normalized.contains("can't") || normalized.contains("not allowed") -> "This action isn’t available right now. Check your details and try again."
        else -> "The request was rejected. Check your details and try again."
    }
    return appText(key, language)
}

private fun localizedExceptionError(error: Throwable?, language: AppLanguage): String {
    val message = error?.message?.trim().orEmpty()
    if (message.isNotEmpty() && error is IllegalArgumentException) return message
    val normalized = message.lowercase()
    return when {
        error is java.net.UnknownHostException || error is java.net.SocketTimeoutException || error is java.io.IOException || normalized.contains("network") || normalized.contains("timed out") || normalized.contains("unable to resolve host") || normalized.contains("connection reset") -> appText(appText("Network request failed. Check your connection and try again.", activeAppLanguage), language)
        error is SecurityException || normalized.contains("permission denied") -> appText(appText("You don’t have permission to do that.", activeAppLanguage), language)
        normalized.contains("firebase") || normalized.contains("email_exists") || normalized.contains("invalid_email") || normalized.contains("weak_password") || normalized.contains("invalid_login_credentials") || normalized.contains("too_many_attempts") -> localizedServerError(message, language)
        else -> appText(appText("Something went wrong. Please try again.", activeAppLanguage), language)
    }
}

private fun localizedAuthFailure(stage: String, result: ApiResult?, language: AppLanguage): String {
    if (result == null) return "$stage: no response was returned."
    val detail = result.errorMessage.trim().take(240)
    val status = if (result.status > 0) "HTTP ${result.status}" else "network/transport failure"
    return "$stage rejected ($status): ${detail.ifBlank { "No error detail was returned by the server." }}"
}

private fun localizedApiError(result: ApiResult?, language: AppLanguage): String {
    if (result == null) return appText(appText("The service is temporarily unavailable. Try again shortly.", activeAppLanguage), language)
    return when (result.status) {
        0 -> appText(appText("Network request failed. Check your connection and try again.", activeAppLanguage), language)
        401 -> localizedServerError(result.errorMessage, language)
        403 -> localizedServerError(result.errorMessage, language)
        404 -> appText(appText("This item could not be found. Refresh and try again.", activeAppLanguage), language)
        408 -> appText(appText("Network request failed. Check your connection and try again.", activeAppLanguage), language)
        429 -> appText(appText("Too many attempts. Wait a little and try again.", activeAppLanguage), language)
        in 500..599 -> appText(appText("The service is temporarily unavailable. Try again shortly.", activeAppLanguage), language)
        else -> localizedServerError(result.errorMessage, language)
    }
}
private enum class Destination(val label: String) {
    // The five bottom tabs, in display order. Calls, Contacts and Settings are sub-pages reached
    // from Chats (Calls, Contacts) and Profile (Settings); they keep every existing feature.
    Chats("Chats"), Discover("Discover"), Events("Events"), Groups("Groups"), Profile("Profile"),
    Calls("Calls"), Contacts("Contacts"), Settings("Settings");

    /** The bottom tab that should look selected while this page is showing. */
    val tab: Destination get() = when (this) {
        Calls, Contacts -> Chats
        Settings -> Profile
        else -> this
    }
    /** Where the system Back button / header arrow returns to from a sub-page, or null for a tab. */
    val parent: Destination? get() = when (this) {
        Calls, Contacts -> Chats
        Settings -> Profile
        else -> null
    }
}
private val BottomTabs = listOf(Destination.Chats, Destination.Discover, Destination.Events, Destination.Groups, Destination.Profile)

// Shared animated selection treatment for HangOwler filters and preference chips.
@Composable
private fun HangOwlerFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 900f),
        label = "filter-chip-press"
    )
    FilterChip(
        selected = selected,
        onClick = {
            if (enabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        label = label,
        modifier = modifier.graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
        enabled = enabled,
        shape = shape,
        interactionSource = interactionSource
    )
}

@Composable
private fun HangOwlerNativeApp(
    notificationIntent: Intent? = null,
    appLockEnabled: Boolean = false,
    appLocked: Boolean = false,
    appLockAvailable: Boolean = false,
    onAppLockChange: (Boolean) -> Unit = {},
    onUnlockRequest: () -> Unit = {},
    onUnlockSuccess: () -> Unit = {},
    onLockNow: () -> Unit = {}
) {
    val appContext = LocalContext.current
    val launchIntent = notificationIntent ?: (appContext as? Activity)?.intent
    val hapticFeedback = LocalHapticFeedback.current
    var selected by remember {
        mutableStateOf(if (launchIntent?.hasExtra(HangOwlerMessagingService.EXTRA_CALL_ID) == true) Destination.Calls else Destination.Chats)
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val preferences = remember(appContext) { appContext.getSharedPreferences("hangowler_preferences", android.content.Context.MODE_PRIVATE) }
    var appLanguage by remember { mutableStateOf(AppLanguage.fromCode(preferences.getString("app_language", "en") ?: "en")) }
    var appearanceMode by remember { mutableStateOf(AppearanceMode.fromKey(preferences.getString("appearance_mode", "System default") ?: "System default")) }
    var owlAccent by remember { mutableStateOf(OwlAccent.fromKey(preferences.getString("appearance_accent", "Violet") ?: "Violet")) }
    var reduceMotion by remember { mutableStateOf(preferences.getBoolean("appearance_reduce_motion", false)) }
    var textScale by remember { mutableStateOf(OwlTextScale.fromKey(preferences.getString("appearance_text_scale", "Standard") ?: "Standard")) }
    val darkTheme = when (appearanceMode) {
        AppearanceMode.System -> isSystemInDarkTheme()
        AppearanceMode.Light -> false
        AppearanceMode.Dark -> true
    }
    val basePalette = if (darkTheme) OwlDarkPalette else OwlLightPalette
    val palette = basePalette.copy(
        primary = if (darkTheme) owlAccent.dark else owlAccent.light,
        deepPurple = if (darkTheme) owlAccent.darkDeep else owlAccent.lightDeep,
        lilac = if (darkTheme) owlAccent.darkTint else owlAccent.lightTint
    )
    var openedConversation by remember {
        mutableStateOf(
            if (launchIntent?.hasExtra(HangOwlerMessagingService.EXTRA_CALL_ID) == true) null
            else launchIntent?.getStringExtra(HangOwlerMessagingService.EXTRA_CONVERSATION_ID)
                ?.takeIf { it.isNotBlank() }?.let { it to "Conversation" }
        )
    }
    LaunchedEffect(notificationIntent) {
        val updatedIntent = notificationIntent ?: return@LaunchedEffect
        if (updatedIntent.getBooleanExtra(OrionUpdateCheckWorker.EXTRA_OPEN_UPDATE_CENTER, false)) {
            selected = Destination.Settings
            openedConversation = null
        } else if (updatedIntent.hasExtra(HangOwlerMessagingService.EXTRA_CALL_ID)) {
            selected = Destination.Calls
            openedConversation = null
        } else {
            val conversationId = updatedIntent.getStringExtra(HangOwlerMessagingService.EXTRA_CONVERSATION_ID).orEmpty()
            if (conversationId.isNotBlank()) {
                selected = Destination.Chats
                openedConversation = conversationId to "Conversation"
            }
        }
    }
    var channelsOpen by remember { mutableStateOf(false) }
    BackHandler(enabled = openedConversation != null || channelsOpen || selected.parent != null) {
        when {
            openedConversation != null -> openedConversation = null
            channelsOpen -> channelsOpen = false
            else -> selected.parent?.let { selected = it }
        }
    }
    val api = remember(appContext) { HangOwlerApi(appContext) }
    var account by remember { mutableStateOf<ApiResult?>(null) }
    var chats by remember { mutableStateOf<ApiResult?>(null) }
    var loading by remember { mutableStateOf(true) }
    var initialStartup by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    // True while the screen is showing the last good account/chats because the latest refresh could not reach
    // the server (offline, flight mode, server error). Cleared as soon as a refresh succeeds.
    var connectionLost by remember { mutableStateOf(false) }
    var autoRetryCount by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val orionPrefs = remember(appContext) {
        appContext.getSharedPreferences("hangowler_notification_preferences", android.content.Context.MODE_PRIVATE)
    }
    var orionRelease by remember { mutableStateOf<OrionRelease?>(null) }
    var showOrionPrompt by remember { mutableStateOf(false) }
    var orionDownloadBusy by remember { mutableStateOf(false) }
    var orionDownloadProgress by remember { mutableStateOf(0) }
    var orionUpdateError by remember { mutableStateOf<String?>(null) }
    // Read this preference when a download starts so Settings changes apply immediately.
    val callEngine = remember(appContext) { NativeCallEngine(appContext, api, scope) }
    val callState by callEngine.state.collectAsState()
    val hasActiveCall = callState.phase in listOf(
        NativeCallPhase.INCOMING, NativeCallPhase.CALLING, NativeCallPhase.CONNECTING,
        NativeCallPhase.CONNECTED, NativeCallPhase.RECONNECTING
    )
    val sessionReady = account?.isSuccess == true && account?.usernameRequired != true
    LaunchedEffect(sessionReady) {
        if (sessionReady) {
            // FCM initializes from the matching com.hangowler.beta Firebase app config.
            // Keep authentication usable even if token registration is temporarily unavailable.
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { token ->
                        if (token.isNotBlank()) {
                            HangOwlerNotifications.rememberFcmToken(appContext, token)
                            scope.launch { api.registerFcmToken(token) }
                        }
                    }
                    .addOnFailureListener { error ->
                        android.util.Log.w("HangOwlerPush", "FCM token unavailable; check native Firebase configuration.", error)
                    }
            }
            callEngine.startInbox()
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else callEngine.stopInbox()
    }
    LaunchedEffect(callState.phase) {
        if (callState.phase == NativeCallPhase.INCOMING) {
            // Incoming calls always surface in the Calls destination, never inside a chat screen.
            selected = Destination.Calls
            openedConversation = null
            channelsOpen = false
        }
    }
    DisposableEffect(callEngine) { onDispose { callEngine.destroy() } }

    var refreshGeneration by remember { mutableIntStateOf(0) }
    val refresh: () -> Unit = {
        val generation = refreshGeneration + 1
        refreshGeneration = generation
        scope.launch {
            loading = true
            loadError = null
            try {
                // Ask for the account and the chat list at the same time instead of one after the other.
                val (refreshedAccount, prefetchedChats) = kotlinx.coroutines.coroutineScope {
                    val chatsRequest = async { runCatching { api.conversations() }.getOrNull() }
                    val accountResult = api.currentUser()
                    accountResult to chatsRequest.await()
                }
                if (generation != refreshGeneration) return@launch
                // status 0 = no connection / timeout, 5xx = server trouble. Neither means the account is gone, so
                // never let them replace an account that is already loaded (that blanked the whole app).
                val unreachable = refreshedAccount.status == 0 || refreshedAccount.status >= 500
                if (unreachable && account?.isSuccess == true) {
                    connectionLost = true
                    return@launch
                }
                account = refreshedAccount
                if (refreshedAccount.isSuccess && !refreshedAccount.usernameRequired) {
                    // A 401 here can just mean the chat request raced the session restore; ask again in that case.
                    val refreshedChats = prefetchedChats?.takeIf { !it.isUnauthorized && it.status != 0 } ?: api.conversations()
                    if (generation != refreshGeneration) return@launch
                    if (refreshedChats.isSuccess) {
                        chats = refreshedChats
                        connectionLost = false
                        autoRetryCount = 0
                    } else {
                        val chatsUnreachable = refreshedChats.status == 0 || refreshedChats.status >= 500
                        // Keep the conversations already on screen when the server could not be reached.
                        if (!(chatsUnreachable && chats?.isSuccess == true)) chats = refreshedChats
                        connectionLost = chatsUnreachable
                        if (chats?.isSuccess != true) loadError = localizedApiError(refreshedChats, activeAppLanguage)
                    }
                } else {
                    chats = null
                    connectionLost = unreachable
                    if (!unreachable) autoRetryCount = 0
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (generation == refreshGeneration) loadError = localizedExceptionError(error, appLanguage)
                    ?: appText("Check your connection and try again.", activeAppLanguage)
            } finally {
                if (generation == refreshGeneration) loading = false
            }
        }
    }

    val refreshChats: () -> Unit = {
        scope.launch {
            try {
                val latest = api.conversations()
                if (latest.isSuccess) chats = latest
                else loadError = localizedApiError(latest, activeAppLanguage)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                loadError = localizedExceptionError(failure, activeAppLanguage)
                    ?: appText("Check your connection and try again.", activeAppLanguage)
            }
        }
    }

    // Reconnect on its own. When nothing could be loaded, or the last refresh could not reach the server, try
    // again with a growing delay (3 s, 6 s ... 30 s) so the app recovers by itself once the phone is back online
    // instead of leaving the person on a dead error card until they find "Try again".
    val accountSnapshot = account
    val needsReconnect = connectionLost || accountSnapshot == null && !loading && loadError != null ||
        accountSnapshot != null && !accountSnapshot.isSuccess && (accountSnapshot.status == 0 || accountSnapshot.status >= 500)
    LaunchedEffect(needsReconnect, loading, autoRetryCount) {
        if (!needsReconnect || loading) return@LaunchedEffect
        kotlinx.coroutines.delay(minOf(3_000L * (autoRetryCount + 1), 30_000L))
        autoRetryCount += 1
        refresh()
    }
    LaunchedEffect(sessionReady, lifecycleOwner) {
        if (sessionReady) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    val heartbeat = api.heartbeatPresence()
                    if (heartbeat.isUnauthorized) refresh()
                    kotlinx.coroutines.delay(45_000L)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        // Register the periodic Orion check as well as the immediate launch check.
        OrionUpdateScheduler.schedule(appContext)
        refresh()
    }
    // The initial account load already covers a notification-selected destination. Avoid
    // firing a second concurrent refresh when that destination is selected during startup.
    LaunchedEffect(selected) {
        if (selected != Destination.Chats && !loading) refresh()
    }
    LaunchedEffect(loading) { if (!loading) initialStartup = false }
    LaunchedEffect(initialStartup) {
        if (!initialStartup) {
            OrionPrefs.migrateLegacy(appContext)
            try {
                when (val result = OrionUpdateEngine.check(appContext)) {
                    is OrionCheck.Available -> {
                        orionRelease = result.release
                        showOrionPrompt = OrionPrefs.autoCheck(appContext) && OrionPrefs.shouldNotify(appContext, result.release)
                    }
                    OrionCheck.Current, OrionCheck.NotPublished -> {
                        orionRelease = null
                        showOrionPrompt = false
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                android.util.Log.w("HangOwlerOrion", "Foreground update check failed.", failure)
            }
        }
    }

    SideEffect {
        activeAppLanguage = appLanguage
        (appContext as? Activity)?.window?.let { window ->
            window.statusBarColor = palette.canvas.toArgb()
            window.navigationBarColor = palette.surface.toArgb()
            window.decorView.systemUiVisibility = if (darkTheme) 0 else
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
    }
    MaterialTheme(
        colorScheme = if (darkTheme) darkColorScheme(
            primary = palette.primary, onPrimary = Color(0xFF211638), secondary = palette.deepPurple,
            background = palette.canvas, surface = palette.surface, onSurface = palette.ink,
            outline = palette.line, error = palette.danger
        ) else lightColorScheme(
            primary = palette.primary, onPrimary = Color.White, secondary = palette.deepPurple,
            background = palette.canvas, surface = palette.surface, onSurface = palette.ink,
            outline = palette.line, error = palette.danger
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(10.dp),
            small = RoundedCornerShape(14.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(26.dp),
            extraLarge = RoundedCornerShape(32.dp)
        )
    ) {
        val currentDensity = androidx.compose.ui.platform.LocalDensity.current
        CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(currentDensity.density, currentDensity.fontScale * textScale.factor),
            LocalOwlPalette provides palette,
            LocalOwlReduceMotion provides reduceMotion,
            LocalAppLanguage provides appLanguage,
            LocalLayoutDirection provides if (appLanguage == AppLanguage.Arabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
        if (SHOW_COMPOSE_STARTUP_SPLASH && initialStartup && loading) {
            HangOwlerStartupSplash()
        } else {
        Scaffold(
            containerColor = LocalOwlPalette.current.canvas,
            // Authentication and account-setup screens must not expose the app's
            // primary navigation. Show it only after a valid account is ready.
            bottomBar = {
                // A conversation is a focused full-screen destination: hide the five-tab
                // navigation while it is open, and restore it when the user returns to Chats.
                if (openedConversation == null && account?.let { it.isSuccess && !it.usernameRequired } == true) {
                  Column {
                    Box(Modifier.fillMaxWidth().height(0.5.dp).background(LocalOwlPalette.current.line))
                    NavigationBar(
                            modifier = Modifier.fillMaxWidth().height(68.dp),
                            containerColor = LocalOwlPalette.current.surface,
                            tonalElevation = 0.dp,
                            // Keep Android gesture/navigation-bar insets so the pill never overlaps system controls.
                            windowInsets = NavigationBarDefaults.windowInsets
                        ) {
                            BottomTabs.forEach { destination ->
                                val isSelected = selected.tab == destination
                                val icon = when (destination) {
                                    Destination.Chats -> if (isSelected) Icons.Rounded.NavChatRounded else Icons.Outlined.NavChatOutlined
                                    Destination.Discover -> if (isSelected) Icons.Rounded.NavExploreRounded else Icons.Outlined.NavExploreOutlined
                                    Destination.Events -> if (isSelected) Icons.Rounded.NavEventRounded else Icons.Outlined.NavEventOutlined
                                    Destination.Groups -> if (isSelected) Icons.Rounded.NavGroupsRounded else Icons.Outlined.NavGroupsOutlined
                                    else -> if (isSelected) Icons.Rounded.NavPersonRounded else Icons.Outlined.NavPersonOutlined
                                }
                                val iconScale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.08f else 1f,
                                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 800f),
                                    label = "nav-icon"
                                )
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = {
                                        if (!isSelected || selected != destination) {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selected = destination
                                            channelsOpen = false
                                            openedConversation = null
                                        }
                                    },
                                    icon = {
                                        Box(Modifier.graphicsLayer(scaleX = iconScale, scaleY = iconScale)) {
                                            Icon(icon, contentDescription = appText(destination.label, appLanguage))
                                        }
                                    },
                                    label = { Text(appText(destination.label, appLanguage), fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = LocalOwlPalette.current.primary,
                                        selectedTextColor = LocalOwlPalette.current.primary,
                                        unselectedIconColor = LocalOwlPalette.current.muted,
                                        unselectedTextColor = LocalOwlPalette.current.muted,
                                        indicatorColor = LocalOwlPalette.current.lilac
                                    )
                                )
                            }
                    }
                  }
                }
            },
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                if (hasActiveCall) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .clickable { selected = Destination.Calls },
                        color = LocalOwlPalette.current.deepPurple,
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                if (callState.video) Icons.Filled.VideoCall else Icons.Filled.Call,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    if (callState.phase == NativeCallPhase.INCOMING) appText(appText("Incoming call", activeAppLanguage), appLanguage)
                                    else appText(appText("Call in progress", activeAppLanguage), appLanguage),
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    callState.peerName.ifBlank { appText(appText("Tap to open call controls", activeAppLanguage), appLanguage) },
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 11.sp
                                )
                            }
                            Text(appText("OPEN", activeAppLanguage), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }
                }
                AnimatedContent(
                    targetState = selected,
                    transitionSpec = {
                    // A short crossfade keeps tab switches instant; sliding and scaling two full
                    // pages at once was the main source of stutter.
                    fadeIn(tween(120)) togetherWith fadeOut(tween(80))
                },
                    label = "hangowler-page-transition",
                    modifier = Modifier.weight(1f)
                ) { page ->
                    NativePage(
                        destination = page,
                        account = account,
                        chats = chats,
                        loading = loading,
                        loadError = loadError,
                        connectionLost = connectionLost,
                        refresh = refresh,
                        openedConversation = openedConversation,
                        openConversation = { id, title ->
                            // Starting a chat from Contacts must enter the Chats destination first.
                            selected = Destination.Chats
                            channelsOpen = false
                            openedConversation = id to title
                        },
                        closeConversation = { openedConversation = null; refreshChats() },
                        channelsOpen = channelsOpen,
                        openChannels = { channelsOpen = true },
                        closeChannels = { channelsOpen = false },
                        onNewChat = { selected = Destination.Contacts; channelsOpen = false; openedConversation = null },
                        navigate = { target -> selected = target; channelsOpen = false; openedConversation = null },
                        api = api,
                        callEngine = callEngine,
                        appLanguage = appLanguage,
                        onLanguageChange = { next ->
                            appLanguage = next
                            appContext.getSharedPreferences("hangowler_preferences", android.content.Context.MODE_PRIVATE).edit().putString("app_language", next.code).apply()
                        },
                        appearanceMode = appearanceMode,
                        onAppearanceChange = { next ->
                            appearanceMode = next
                            preferences.edit().putString("appearance_mode", next.key).apply()
                        },
                        owlAccent = owlAccent,
                        onAccentChange = { next ->
                            owlAccent = next
                            preferences.edit().putString("appearance_accent", next.key).apply()
                        },
                        reduceMotion = reduceMotion,
                        onReduceMotionChange = { enabled ->
                            reduceMotion = enabled
                            preferences.edit().putBoolean("appearance_reduce_motion", enabled).apply()
                        },
                        textScale = textScale,
                        onTextScaleChange = { next ->
                            textScale = next
                            preferences.edit().putString("appearance_text_scale", next.key).apply()
                        },
                        appLockEnabled = appLockEnabled,
                        appLockAvailable = appLockAvailable,
                        onAppLockChange = onAppLockChange,
                        onLockNow = onLockNow
                    )
                }
                if (showOrionPrompt && orionRelease != null) {
                    val release = orionRelease!!
                    AlertDialog(
                        onDismissRequest = { if (!orionDownloadBusy) showOrionPrompt = false },
                        title = { Text(appText("HangOwler update available", activeAppLanguage)) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(appText("Version %s is ready.", activeAppLanguage).replace("%s", release.versionName))
                                if (release.releaseNotes.isNotBlank()) Text(release.releaseNotes)
                                if (orionDownloadBusy) {
                                    LinearProgressIndicator(
                                        progress = orionDownloadProgress / 100f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(if (orionDownloadProgress == 0) appText("Preparing secure download…", activeAppLanguage) else appText("Downloading: %s%", activeAppLanguage).replace("%s", orionDownloadProgress.toString()))
                                }
                                orionUpdateError?.let { Text(appText(it, activeAppLanguage), color = MaterialTheme.colorScheme.error) }
                            }
                        },
                        confirmButton = {
                            Button(
                                enabled = !orionDownloadBusy,
                                onClick = {
                                    if (!OrionUpdateEngine.canInstallPackages(appContext)) {
                                        OrionUpdateEngine.requestInstallPermission(appContext)
                                        orionUpdateError = appText("Allow HangOwler to install updates, return here, then tap Update now again.", activeAppLanguage)
                                    } else {
                                        scope.launch {
                                            orionDownloadBusy = true
                                            orionDownloadProgress = 0
                                            orionUpdateError = null
                                            try {
                                                OrionUpdateEngine.downloadAndInstall(
                                                    appContext, release,
                                                    orionPrefs.getBoolean("update_wifi_only", true)
                                                ) { value ->
                                                    scope.launch { orionDownloadProgress = value }
                                                }
                                                showOrionPrompt = false
                                            } catch (cancelled: CancellationException) {
                                                throw cancelled
                                            } catch (failure: Exception) {
                                                orionUpdateError = failure.message ?: appText("Could not download the update.", activeAppLanguage)
                                            } finally {
                                                orionDownloadBusy = false
                                            }
                                        }
                                    }
                                }
                            ) { Text(appText(if (orionUpdateError != null && OrionUpdateEngine.canInstallPackages(appContext)) "Retry" else "Update now", activeAppLanguage)) }
                        },
                        dismissButton = {
                            TextButton(
                                enabled = !orionDownloadBusy,
                                onClick = {
                                    OrionPrefs.snooze(appContext, release)
                                    showOrionPrompt = false
                                }
                            ) { Text(appText("Later", activeAppLanguage)) }
                        }
                    )
                }
            }
        }
        }
        }
    }
    if (appLocked) {
        var enteredPin by remember { mutableStateOf("") }
        var enteredPassword by remember { mutableStateOf("") }
        var enteredTotp by remember { mutableStateOf("") }
        var secondFactorPending by remember { mutableStateOf(false) }
        var passwordVisible by remember { mutableStateOf(false) }
        var pinError by remember { mutableStateOf(false) }
        var lockoutRemaining by remember { mutableIntStateOf(0) }
        val lockContext = LocalContext.current
        val haptics = LocalHapticFeedback.current
        val securityPrefs = remember(lockContext) {
            lockContext.getSharedPreferences("hangowler_security_preferences", android.content.Context.MODE_PRIVATE)
        }
        val pinShake by animateFloatAsState(
            targetValue = if (pinError) 1f else 0f,
            animationSpec = tween(durationMillis = 220),
            label = "pin-error-shake"
        )
        LaunchedEffect(pinError) {
            if (pinError) {
                delay(450L)
                pinError = false
            }
        }
        LaunchedEffect(appLocked) {
            while (appLocked) {
                val until = securityPrefs.getLong("app_lock_blocked_until", 0L)
                lockoutRemaining = (((until - System.currentTimeMillis()).coerceAtLeast(0L) + 999L) / 1000L).toInt()
                if (lockoutRemaining == 0) break
                delay(500L)
            }
        }
        val lockColorScheme = if (darkTheme) darkColorScheme(
            primary = palette.primary, onPrimary = Color(0xFF211638), secondary = palette.deepPurple,
            background = palette.canvas, surface = palette.surface, onSurface = palette.ink,
            outline = palette.line, error = palette.danger
        ) else lightColorScheme(
            primary = palette.primary, onPrimary = Color.White, secondary = palette.deepPurple,
            background = palette.canvas, surface = palette.surface, onSurface = palette.ink,
            outline = palette.line, error = palette.danger
        )
        MaterialTheme(colorScheme = lockColorScheme) {
            CompositionLocalProvider(
                LocalOwlPalette provides palette,
                LocalAppLanguage provides appLanguage
            ) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Surface(Modifier.fillMaxSize(), color = palette.canvas) {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(painterResource(R.drawable.ic_launcher_art), contentDescription = "HangOwler", modifier = Modifier.size(82.dp))
                    Spacer(Modifier.height(22.dp))
                    Text(appText("HangOwler is locked", activeAppLanguage), color = palette.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    val passwordMode = securityPrefs.getString(APP_LOCK_METHOD_KEY, "pin") == "password"
                    Text(
                        appText(if (passwordMode) "Enter your App Lock password to continue" else "Enter your private PIN to continue", activeAppLanguage),
                        color = palette.muted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(26.dp))
                    if (!passwordMode) {
                        Row(
                            modifier = Modifier.graphicsLayer {
                                translationX = (kotlin.math.sin((pinShake * 18.8496f).toDouble()).toFloat() * (1f - pinShake) * 14f)
                            },
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            repeat(6) { index ->
                                Box(Modifier.size(13.dp).clip(CircleShape).background(if (pinError) palette.danger else if (index < enteredPin.length) palette.primary else palette.line))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    } else {
                        OutlinedTextField(
                            value = enteredPassword,
                            onValueChange = { enteredPassword = it.take(64); pinError = false },
                            modifier = Modifier.fillMaxWidth().graphicsLayer {
                                translationX = (kotlin.math.sin((pinShake * 18.8496f).toDouble()).toFloat() * (1f - pinShake) * 14f)
                            },
                            label = { Text(appText("App Lock password", activeAppLanguage)) },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = if (passwordVisible) "Hide password" else "Show password")
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            isError = pinError
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    if (lockoutRemaining > 0) {
                        Text("Too many attempts. Try again in ${lockoutRemaining}s.", color = palette.danger, fontSize = 12.sp)
                    } else if (pinError) {
                        Text(appText(if (passwordMode) "Incorrect password. Try again." else "Incorrect PIN. Try again.", activeAppLanguage), color = palette.danger, fontSize = 12.sp)
                    }
                    if (passwordMode) {
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = {
                                if (lockoutRemaining == 0 && enteredPassword.isNotEmpty()) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (verifyAppLockPassword(securityPrefs, enteredPassword)) {
                                        securityPrefs.edit().putInt("app_lock_failed_attempts", 0).putLong("app_lock_blocked_until", 0L).apply()
                                        vibrateAppLock(lockContext)
                                        enteredPassword = ""
                                        onUnlockSuccess()
                                    } else {
                                        val attempts = securityPrefs.getInt("app_lock_failed_attempts", 0) + 1
                                        val lockDuration = when {
                                            attempts >= 10 -> 5 * 60_000L
                                            attempts >= 5 -> 30_000L
                                            else -> 0L
                                        }
                                        securityPrefs.edit()
                                            .putInt("app_lock_failed_attempts", attempts)
                                            .putLong("app_lock_blocked_until", if (lockDuration > 0L) System.currentTimeMillis() + lockDuration else 0L)
                                            .apply()
                                        lockoutRemaining = (lockDuration / 1000L).toInt()
                                        pinError = true
                                        vibrateAppLock(lockContext, strong = true)
                                        enteredPassword = ""
                                    }
                                }
                            },
                            enabled = lockoutRemaining == 0 && enteredPassword.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(appText("Unlock HangOwler", activeAppLanguage)) }
                    } else {
                        Spacer(Modifier.height(24.dp))
                        val keypad = listOf("1","2","3","4","5","6","7","8","9","","0","⌫")
                        keypad.chunked(3).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                row.forEach { digit ->
                                    Box(Modifier.weight(1f).height(66.dp).padding(5.dp), contentAlignment = Alignment.Center) {
                                        if (digit.isNotEmpty()) {
                                            Surface(
                                                modifier = Modifier.fillMaxSize().clip(CircleShape).clickable(enabled = lockoutRemaining == 0) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    vibrateAppLock(lockContext)
                                                    pinError = false
                                                    if (digit == "⌫") enteredPin = enteredPin.dropLast(1)
                                                    else if (enteredPin.length < 6) {
                                                        enteredPin += digit
                                                        if (enteredPin.length == 6) {
                                                            if (verifyAppLockPin(securityPrefs, enteredPin)) {
                                                                securityPrefs.edit().putInt("app_lock_failed_attempts", 0).putLong("app_lock_blocked_until", 0L).apply()
                                                                vibrateAppLock(lockContext)
                                                                enteredPin = ""
                                                                onUnlockSuccess()
                                                            } else {
                                                                val attempts = securityPrefs.getInt("app_lock_failed_attempts", 0) + 1
                                                                val lockDuration = when {
                                                                    attempts >= 10 -> 5 * 60_000L
                                                                    attempts >= 5 -> 30_000L
                                                                    else -> 0L
                                                                }
                                                                securityPrefs.edit()
                                                                    .putInt("app_lock_failed_attempts", attempts)
                                                                    .putLong("app_lock_blocked_until", if (lockDuration > 0L) System.currentTimeMillis() + lockDuration else 0L)
                                                                    .apply()
                                                                lockoutRemaining = (lockDuration / 1000L).toInt()
                                                                pinError = true
                                                                vibrateAppLock(lockContext, strong = true)
                                                                enteredPin = ""
                                                            }
                                                        }
                                                    }
                                                },
                                                color = palette.surface,
                                                shape = CircleShape
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(digit, color = palette.ink, fontSize = 23.sp, fontWeight = FontWeight.Medium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        appText(if (passwordMode) "Your App Lock password is protected on this device." else "Your PIN is separate from your phone's lock screen.", activeAppLanguage),
                        color = palette.muted,
                        fontSize = 11.sp
                    )
                }
            }
        }
        if (secondFactorPending) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text(appText("Two-factor verification", activeAppLanguage)) },
                text = {
                    Column {
                        Text(appText("Enter the six-digit code from your authenticator app to finish unlocking HangOwler.", activeAppLanguage))
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = enteredTotp,
                            onValueChange = { enteredTotp = it.filter(Char::isDigit).take(6) },
                            label = { Text(appText("Authenticator code", activeAppLanguage)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = enteredTotp.length == 6 && lockoutRemaining == 0,
                        onClick = {
                            val secret = HangOwlerTotp.loadSecret(lockContext)
                            if (secret != null && HangOwlerTotp.verifyAndConsume(lockContext, secret, enteredTotp, System.currentTimeMillis() / 1000L)) {
                                securityPrefs.edit().putInt("app_lock_failed_attempts", 0).putLong("app_lock_blocked_until", 0L).apply()
                                enteredTotp = ""
                                secondFactorPending = false
                                onUnlockSuccess()
                            } else {
                                val attempts = securityPrefs.getInt("app_lock_failed_attempts", 0) + 1
                                val duration = when {
                                    attempts >= 10 -> 5 * 60_000L
                                    attempts >= 5 -> 30_000L
                                    else -> 0L
                                }
                                securityPrefs.edit()
                                    .putInt("app_lock_failed_attempts", attempts)
                                    .putLong("app_lock_blocked_until", if (duration > 0L) System.currentTimeMillis() + duration else 0L)
                                    .apply()
                                lockoutRemaining = (duration / 1000L).toInt()
                                enteredTotp = ""
                                vibrateAppLock(lockContext, strong = true)
                            }
                        }
                    ) { Text(appText("Verify and unlock", activeAppLanguage)) }
                }
            )
        }
            }
        }
    }
}

@Composable
private fun HangOwlerStartupSplash() {
    val transition = rememberInfiniteTransition(label = "hangowler-startup")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "owl-pulse"
    )
    val palette = LocalOwlPalette.current
    Column(
        modifier = Modifier.fillMaxSize().background(palette.canvas),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_art),
            contentDescription = appText("HangOwler owl", activeAppLanguage),
            modifier = Modifier.size(116.dp).graphicsLayer(scaleX = pulse, scaleY = pulse),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(22.dp))
        Text(
            appText("HangOwler", LocalAppLanguage.current),
            color = palette.ink,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.2.sp
        )
        Spacer(Modifier.height(28.dp))
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            color = palette.primary,
            strokeWidth = 2.5.dp
        )
    }
}

@Composable
private fun NativePage(
    destination: Destination,
    account: ApiResult?,
    chats: ApiResult?,
    loading: Boolean,
    loadError: String?,
    connectionLost: Boolean,
    refresh: () -> Unit,
    openedConversation: Pair<String, String>?,
    openConversation: (String, String) -> Unit,
    closeConversation: () -> Unit,
    channelsOpen: Boolean,
    openChannels: () -> Unit,
    closeChannels: () -> Unit,
    onNewChat: () -> Unit,
    navigate: (Destination) -> Unit,
    api: HangOwlerApi,
    callEngine: NativeCallEngine,
    appLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    appearanceMode: AppearanceMode,
    onAppearanceChange: (AppearanceMode) -> Unit,
    owlAccent: OwlAccent,
    onAccentChange: (OwlAccent) -> Unit,
    reduceMotion: Boolean,
    onReduceMotionChange: (Boolean) -> Unit,
    textScale: OwlTextScale,
    onTextScaleChange: (OwlTextScale) -> Unit,
    appLockEnabled: Boolean,
    appLockAvailable: Boolean,
    onAppLockChange: (Boolean) -> Unit,
    onLockNow: () -> Unit
) {
    if (account?.isUnauthorized == true) {
        NativeAuthPanel(api, refresh)
        return
    }
    if (account != null && !account.isSuccess) {
        // No connection is not a problem with the account, so say what is actually wrong and keep retrying.
        val noConnection = account.status == 0 || account.status >= 500
        ErrorPanel(appText(if (noConnection) "Couldn’t load your account" else "Account unavailable", activeAppLanguage),
            localizedApiError(account, activeAppLanguage), refresh)
        return
    }
    if (account?.isSuccess == true && account.usernameRequired) {
        UsernameSetupPanel(api, refresh)
        return
    }
    // Keep every destination behind the same account/session gate. This prevents
    // Contacts, Calls, Profile and Settings from rendering half-authenticated states.
    if (account == null) {
        if (loading) StartupSplash(appText("Getting things ready", activeAppLanguage), appText("Connecting securely to your account…", activeAppLanguage))
        else ErrorPanel(appText("Couldn’t load your account", activeAppLanguage), loadError ?: appText("Check your connection and try again.", activeAppLanguage), refresh)
        return
    }
    if (account.isUnauthorized) {
        NativeAuthPanel(api, refresh)
        return
    }
    if (!account.isSuccess) {
        ErrorPanel(appText("Account unavailable", activeAppLanguage), localizedApiError(account, activeAppLanguage), refresh)
        return
    }
    if (destination == Destination.Chats && openedConversation != null) {
        ConversationDetail(openedConversation.first, openedConversation.second, account?.json?.optJSONObject("user")?.optString("id").orEmpty(), api, callEngine, closeConversation)
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalOwlPalette.current.canvas)
            .animateContentSize()
    ) {
        val pageTitle = destination.label
        var headerMenuExpanded by remember { mutableStateOf(false) }
        var showArchivedChats by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = if (destination.parent != null) 8.dp else 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            destination.parent?.let { parent ->
                IconButton(onClick = { navigate(parent) }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = appText("Back", appLanguage), tint = LocalOwlPalette.current.ink)
                }
            }
            Text(
                appText(pageTitle, appLanguage),
                color = LocalOwlPalette.current.ink,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            if (destination == Destination.Chats) {
                // Calls and Contacts now live in Chats: phone icon opens Calls, pencil starts a new chat.
                IconButton(onClick = { navigate(Destination.Calls) }, modifier = Modifier.size(40.dp).clip(CircleShape).background(LocalOwlPalette.current.lilac)) {
                    Icon(Icons.Filled.Call, contentDescription = appText("Calls", appLanguage), tint = LocalOwlPalette.current.primary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onNewChat, modifier = Modifier.size(40.dp).clip(CircleShape).background(LocalOwlPalette.current.primary)) {
                    Icon(Icons.Filled.Edit, contentDescription = appText("New chat", appLanguage), tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(4.dp))
                Box {
                    IconButton(onClick = { headerMenuExpanded = true }, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Filled.MoreVert, contentDescription = appText("More", appLanguage), tint = LocalOwlPalette.current.ink)
                    }
                    DropdownMenu(
                        expanded = headerMenuExpanded,
                        onDismissRequest = { headerMenuExpanded = false },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = LocalOwlPalette.current.surface
                    ) {
                        DropdownMenuItem(
                            text = { Text(appText("Contacts", appLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.Contacts) },
                            onClick = { headerMenuExpanded = false; navigate(Destination.Contacts) }
                        )
                        DropdownMenuItem(
                            text = { Text(appText(if (showArchivedChats) "Chats" else "Archived", appLanguage)) },
                            leadingIcon = { OrionMenuIcon(if (showArchivedChats) Icons.Outlined.MenuChats else Icons.Outlined.MenuArchive) },
                            onClick = { headerMenuExpanded = false; showArchivedChats = !showArchivedChats }
                        )
                        DropdownMenuItem(
                            text = { Text(appText("Refresh", appLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.Refresh) },
                            enabled = !loading,
                            onClick = { headerMenuExpanded = false; refresh() }
                        )
                    }
                }
            }
            // Settings opens from the Settings card on Profile; a second gear here only duplicated it.
        }

        if (connectionLost) {
            // Slim status strip: the last loaded chats stay usable while the app reconnects by itself.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp)).background(LocalOwlPalette.current.lilac)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                CircularProgressIndicator(Modifier.size(13.dp), color = LocalOwlPalette.current.primary, strokeWidth = 2.dp)
                Text(appText("Reconnecting", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        when (destination) {
            Destination.Chats -> {
                if (channelsOpen) {
                    ChannelsPanel(api, closeChannels)
                    return@Column
                }
                when {
                    account == null && loading -> StartupSplash(appText("Getting things ready", activeAppLanguage), appText("Connecting securely to your account…", activeAppLanguage))
                    account == null -> ErrorPanel(appText("Couldn’t load your account", activeAppLanguage), loadError ?: appText("Check your connection and try again.", activeAppLanguage), refresh)
                    account.isUnauthorized -> NativeAuthPanel(api, refresh)
                    !account.isSuccess -> ErrorPanel(appText("Account unavailable", activeAppLanguage), localizedApiError(account, activeAppLanguage), refresh)
                    account.usernameRequired -> UsernameSetupPanel(api, refresh)
                    chats == null && loading -> LoadingPanel(appText("Loading conversations", activeAppLanguage), appText("Your account is connected. Getting your chats…", activeAppLanguage))
                    chats == null -> ErrorPanel(appText("Chats aren’t ready", activeAppLanguage), loadError ?: appText("We couldn’t retrieve your conversations.", activeAppLanguage), refresh)
                    !chats.isSuccess -> ErrorPanel(appText("Chats unavailable", activeAppLanguage), localizedApiError(chats, activeAppLanguage), refresh)
                    else -> ConversationList(chats, api, openConversation, onNewChat, showArchivedChats) { showArchivedChats = it }
                }
            }
            Destination.Discover -> DiscoveryMapPanel(api = api, onOpenEvents = { navigate(Destination.Events) })
            Destination.Events -> EventsPanel(api)
            Destination.Groups -> ChannelsPanel(api, {})
            Destination.Calls -> when {
                account == null && loading -> LoadingPanel(appText("Loading conversations", activeAppLanguage), appText("Your account is connected. Getting your chats…", activeAppLanguage))
                account == null -> ErrorPanel(appText("Couldn’t load your account", activeAppLanguage), loadError ?: appText("Check your connection and try again.", activeAppLanguage), refresh)
                account.isUnauthorized -> NativeAuthPanel(api, refresh)
                !account.isSuccess -> ErrorPanel(appText("Account unavailable", activeAppLanguage), localizedApiError(account, activeAppLanguage), refresh)
                account.usernameRequired -> UsernameSetupPanel(api, refresh)
                else -> CallsPanel(callEngine, appLanguage, api)
            }
            Destination.Contacts -> ContactsPanel(api, account?.isSuccess == true && account.usernameRequired != true, openConversation)
            Destination.Settings -> SettingsPanel(
                api, refresh, appLanguage, onLanguageChange, appearanceMode, onAppearanceChange,
                owlAccent, { selectedAccent ->
                    onAccentChange(selectedAccent)
                },
                reduceMotion, { enabled ->
                    onReduceMotionChange(enabled)
                },
                textScale, { selectedScale ->
                    onTextScaleChange(selectedScale)
                },
                appLockEnabled, appLockAvailable, onAppLockChange, onLockNow
            )
            Destination.Profile -> ProfilePanel(account, refresh, loading, api, chats) { navigate(Destination.Settings) }
        }
    }
}


@Composable
private fun FeatureEmptyPanel(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(88.dp).background(SignupViolet.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = SignupViolet, modifier = Modifier.size(40.dp)) }
        Spacer(Modifier.height(20.dp))
        Text(title, color = LocalOwlPalette.current.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(body, color = LocalOwlPalette.current.muted, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 20.sp)
    }
}

@Composable
private fun ChannelsPanel(api: HangOwlerApi, onBack: () -> Unit) {
    var channelsResult by remember { mutableStateOf<ApiResult?>(null) }
    var selectedChannel by remember { mutableStateOf<JSONObject?>(null) }
    var postsResult by remember { mutableStateOf<ApiResult?>(null) }
    var postDraft by remember { mutableStateOf("") }
    var inviteUsername by remember { mutableStateOf("") }
    var actionError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var showCreate by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newUsername by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var newChannelPublic by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    val reloadChannels: () -> Unit = {
        scope.launch {
            actionError = null
            try {
                channelsResult = api.channels()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                actionError = localizedExceptionError(failure, activeAppLanguage)
                    ?: appText("Check your connection and try again.", activeAppLanguage)
            }
        }
    }
    LaunchedEffect(Unit) { reloadChannels() }

    if (selectedChannel == null) {
        Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(appText("Discover channels", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(appText("Follow public channels or create your own.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                }
                FilledTonalButton(onClick = { showCreate = true }, shape = CircleShape) { Text(appText("Create", activeAppLanguage)) }
            }
            when {
                channelsResult == null && actionError != null -> ErrorPanel(
                    appText("Channels couldn’t load", activeAppLanguage), actionError!!, reloadChannels
                )
                channelsResult == null -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LocalOwlPalette.current.primary)
                }
                channelsResult?.isSuccess != true -> ErrorPanel(appText("Channels couldn’t load", activeAppLanguage), localizedApiError(channelsResult, activeAppLanguage) ?: appText("Try again.", activeAppLanguage), reloadChannels)
                else -> {
                    val array = channelsResult?.json?.optJSONArray("channels")
                    if (array == null || array.length() == 0) {
                        EmptyPanel(appText("No channels yet", activeAppLanguage), appText("Create a channel or check back later.", activeAppLanguage))
                    } else {
                        val rows = remember(channelsResult?.raw) { (0 until array.length()).mapNotNull { array.optJSONObject(it) } }
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
                            items(rows, key = { it.optString("id") }) { channel ->
                                val id = channel.optString("id")
                                val title = channel.optString("title").ifBlank { "Channel" }
                                val username = channel.optString("username")
                                val subscribed = channel.optBoolean("subscribed")
                                val invited = channel.optBoolean("invited")
                                val isPublic = channel.optInt("is_public", 1) == 1
                                val role = channel.optString("role")
                                Surface(modifier = Modifier.animateItem(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
                                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(LocalOwlPalette.current.lilac), contentAlignment = Alignment.Center) {
                                            Text(title.take(1).uppercase(), color = LocalOwlPalette.current.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(title, color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                                            Text(appText("@", activeAppLanguage) + username + " · " + channel.optInt("subscriber_count") + " followers" + if (isPublic) "" else " · Private", color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                                        }
                                        if (subscribed) {
                                            TextButton(onClick = {
                                                selectedChannel = channel
                                                postsResult = null
                                                actionError = null
                                                scope.launch {
                                                    try {
                                                        postsResult = api.channelPosts(id)
                                                    } catch (cancelled: CancellationException) {
                                                        throw cancelled
                                                    } catch (failure: Exception) {
                                                        actionError = localizedExceptionError(failure, activeAppLanguage)
                                                            ?: appText("Check your connection and try again.", activeAppLanguage)
                                                    }
                                                }
                                            }) { Text(if (role == "owner" || role == "admin") appText("Manage", activeAppLanguage) else appText("Open", activeAppLanguage), color = LocalOwlPalette.current.primary, fontWeight = FontWeight.SemiBold) }
                                        } else {
                                            TextButton(enabled = !busy, onClick = {
                                                scope.launch {
                                                    busy = true
                                                     try {
                                                         val followed = api.subscribeChannel(id)
                                                         if (followed.isSuccess) reloadChannels() else actionError = localizedApiError(followed, activeAppLanguage)
                                                     } catch (failure: Exception) {
                                                         actionError = localizedExceptionError(failure, activeAppLanguage)
                                                     } finally { busy = false }
                                                }
                                            }) { Text(if (invited) appText("Accept invite", activeAppLanguage) else appText("Follow", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            actionError?.let { Text(it, color = LocalOwlPalette.current.danger, fontSize = 12.sp) }
        }
    } else {
        val channel = selectedChannel!!
        val channelId = channel.optString("id")
        val role = channel.optString("role")
        val canPublish = role == "owner" || role == "admin"
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedChannel = null; postsResult = null; reloadChannels() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = appText("Back to channels", activeAppLanguage), tint = LocalOwlPalette.current.ink)
                }
                Column(Modifier.weight(1f)) {
                    Text(channel.optString("title"), color = LocalOwlPalette.current.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(appText("@", activeAppLanguage) + channel.optString("username"), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                }
                if (role != "owner") {
                    TextButton(enabled = !busy, onClick = {
                        scope.launch {
                            busy = true
                             try {
                                 val left = api.unsubscribeChannel(channelId)
                                 if (left.isSuccess) { selectedChannel = null; reloadChannels() } else actionError = localizedApiError(left, activeAppLanguage)
                             } catch (failure: Exception) {
                                 actionError = localizedExceptionError(failure, activeAppLanguage)
                             } finally { busy = false }
                        }
                    }) { Text(appText("Leave", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                }
            }
            Text(channel.optString("description"), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
            if (canPublish) {
                OutlinedTextField(
                    value = inviteUsername,
                    onValueChange = { inviteUsername = it.trim().removePrefix("@") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(appText("Invite by username", activeAppLanguage)) },
                    shape = RoundedCornerShape(15.dp),
                    trailingIcon = {
                        TextButton(enabled = inviteUsername.matches(Regex("^[A-Za-z0-9_]{3,24}$")) && !busy, onClick = {
                            scope.launch {
                                busy = true
                                 try {
                                     val invited = api.inviteToChannel(channelId, inviteUsername.trim())
                                     if (invited.isSuccess) inviteUsername = "" else actionError = localizedApiError(invited, activeAppLanguage)
                                 } catch (failure: Exception) {
                                     actionError = localizedExceptionError(failure, activeAppLanguage)
                                 } finally { busy = false }
                            }
                        }) { Text(appText("Invite", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                    }
                )
                OutlinedTextField(
                    value = postDraft,
                    onValueChange = { postDraft = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    label = { Text(appText("Write a channel post", activeAppLanguage)) },
                    shape = RoundedCornerShape(15.dp)
                )
                Button(enabled = postDraft.isNotBlank() && !busy, onClick = {
                    scope.launch {
                        busy = true
                         try {
                             val posted = api.createChannelPost(channelId, postDraft.trim())
                             if (posted.isSuccess) {
                                 postDraft = ""
                                 postsResult = api.channelPosts(channelId)
                                 if (postsResult?.isSuccess != true) actionError = localizedApiError(postsResult, activeAppLanguage) ?: appText("Post was published, but the feed couldn't refresh.", activeAppLanguage)
                             } else actionError = localizedApiError(posted, activeAppLanguage)
                         } catch (failure: Exception) {
                             actionError = localizedExceptionError(failure, activeAppLanguage)
                         } finally { busy = false }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(if (busy) appText("Publishing…", activeAppLanguage) else appText("Publish post", activeAppLanguage)) }
            }
            Text(appText("Recent posts", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            when {
                postsResult == null && actionError != null -> ErrorPanel(
                    appText("Posts couldn’t load", activeAppLanguage), actionError!!, {
                        actionError = null
                        scope.launch {
                            try {
                                postsResult = api.channelPosts(channelId)
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (failure: Exception) {
                                actionError = localizedExceptionError(failure, activeAppLanguage)
                                    ?: appText("Check your connection and try again.", activeAppLanguage)
                            }
                        }
                    }
                )
                postsResult == null -> CircularProgressIndicator(color = LocalOwlPalette.current.primary, modifier = Modifier.size(22.dp))
                postsResult?.isSuccess != true -> ErrorPanel(appText("Posts couldn’t load", activeAppLanguage), actionError ?: localizedApiError(postsResult, activeAppLanguage) ?: appText("Try again.", activeAppLanguage), {
                    actionError = null
                    scope.launch {
                        try {
                            postsResult = api.channelPosts(channelId)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            actionError = localizedExceptionError(failure, activeAppLanguage)
                                ?: appText("Check your connection and try again.", activeAppLanguage)
                        }
                    }
                })
                else -> {
                    val array = postsResult?.json?.optJSONArray("posts")
                    if (array == null || array.length() == 0) {
                        EmptyPanel(appText("No posts yet", activeAppLanguage), appText("New channel posts will appear here.", activeAppLanguage))
                    } else {
                        val posts = remember(postsResult?.raw) { (0 until array.length()).mapNotNull { array.optJSONObject(it) } }
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
                            items(posts, key = { it.optString("id") }) { post ->
                                Surface(modifier = Modifier.animateItem(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
                                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text(post.optString("author_name"), color = LocalOwlPalette.current.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Text(post.optString("text"), color = LocalOwlPalette.current.ink, fontSize = 14.sp, lineHeight = 20.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            actionError?.let { Text(it, color = LocalOwlPalette.current.danger, fontSize = 12.sp) }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { if (!busy) showCreate = false },
            title = { Text(appText("Create a channel", activeAppLanguage)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(newTitle, { newTitle = it }, label = { Text(appText("Channel name", activeAppLanguage)) }, singleLine = true)
                    OutlinedTextField(newUsername, { newUsername = it.trim().removePrefix("@") }, label = { Text(appText("Channel username", activeAppLanguage)) }, singleLine = true, leadingIcon = { Text(appText("@", activeAppLanguage)) })
                    OutlinedTextField(newDescription, { newDescription = it }, label = { Text(appText("Description", activeAppLanguage)) }, minLines = 2, maxLines = 3)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(appText("Public channel", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold)
                            Text(if (newChannelPublic) appText("Anyone can discover and follow", activeAppLanguage) else appText("Only invited people can join", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                        }
                        Switch(checked = newChannelPublic, onCheckedChange = { newChannelPublic = it })
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = newTitle.trim().length in 2..60 && newUsername.matches(Regex("^[A-Za-z0-9_]{3,24}$")) && !busy, onClick = {
                    scope.launch {
                        busy = true
                        actionError = null
                        try {
                            val created = api.createChannel(newTitle.trim(), newUsername, newDescription.trim(), newChannelPublic)
                            if (created.isSuccess) {
                                showCreate = false
                                newTitle = ""; newUsername = ""; newDescription = ""; newChannelPublic = true
                                reloadChannels()
                            } else actionError = localizedApiError(created, activeAppLanguage)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            actionError = localizedExceptionError(failure, activeAppLanguage)
                                ?: appText("Check your connection and try again.", activeAppLanguage)
                        } finally {
                            busy = false
                        }
                    }
                }) { Text(if (busy) appText("Creating…", activeAppLanguage) else appText("Create", activeAppLanguage), color = LocalOwlPalette.current.primary) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(appText("Cancel", activeAppLanguage)) } }
        )
    }
}


@Composable
private fun CallsPanel(engine: NativeCallEngine, appLanguage: AppLanguage, api: HangOwlerApi) {
    val state by engine.state.collectAsState()
    val accountHistoryVersion by engine.accountHistoryVersion.collectAsState()
    val remoteVideoTrack by engine.remoteVideoTrack.collectAsState()
    val localHistory by engine.history.collectAsState()
    var accountHistory by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    val displayedHistory = remember(accountHistory, localHistory) {
        val remoteKeys = accountHistory.map { record ->
            listOf(record.optString("media"), record.optString("direction"), record.optLong("endedAt").toString()).joinToString("|")
        }.toSet()
        val localRows = localHistory.map { record ->
            val media = if (record.media.equals("video", ignoreCase = true)) "video" else "audio"
            val outcome = record.outcome.lowercase()
            JSONObject()
                .put("peerName", record.peerName)
                .put("media", media)
                .put("direction", record.direction)
                .put("connectedAt", if (outcome == "completed") record.endedAt else 0L)
                .put("endedAt", record.endedAt)
                .put("error", when (outcome) {
                    "no answer" -> "no-answer"
                    "declined" -> "rejected"
                    "busy" -> "busy"
                    "completed" -> JSONObject.NULL
                    else -> "connection-failed"
                })
        }.filterNot { record ->
            listOf(record.optString("media"), record.optString("direction"), record.optLong("endedAt").toString()).joinToString("|") in remoteKeys
        }
        (accountHistory + localRows).sortedByDescending { it.optLong("endedAt") }
    }
    var historyLoading by remember { mutableStateOf(true) }
    var historyError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val refreshHistory: () -> Unit = {
        scope.launch {
            historyLoading = true
            historyError = null
            try {
                val result = api.callHistory()
                if (result.isSuccess) {
                    val rows = result.json?.optJSONArray("calls")
                    accountHistory = if (rows == null) emptyList() else
                        (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
                    historyError = null
                } else {
                    historyError = localizedApiError(result, appLanguage)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                historyError = localizedExceptionError(failure, appLanguage)
                    ?: appText("Check your connection and try again.", appLanguage)
            } finally {
                historyLoading = false
            }
        }
    }
    LaunchedEffect(Unit) { refreshHistory() }
    LaunchedEffect(accountHistoryVersion) {
        if (accountHistoryVersion > 0) refreshHistory()
    }
    var callCandidates by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var candidatesLoading by remember { mutableStateOf(true) }
    var candidatesError by remember { mutableStateOf<String?>(null) }
    var selectedCallTarget by remember { mutableStateOf<JSONObject?>(null) }
    var requestedCallVideo by remember { mutableStateOf(false) }
    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val audio = grants[Manifest.permission.RECORD_AUDIO] == true
        val camera = !state.video || grants[Manifest.permission.CAMERA] == true
        if (audio && camera) {
            engine.accept()
        } else {
            // Do not leave a call ringing indefinitely after Android denies the media permission.
            engine.reject()
            candidatesError = appText("Call permission was declined. Allow microphone and camera for video calls in Android settings to call.", activeAppLanguage)
        }
    }
    val outgoingPermissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val audio = grants[Manifest.permission.RECORD_AUDIO] == true
        val camera = !requestedCallVideo || grants[Manifest.permission.CAMERA] == true
        val target = selectedCallTarget
        if (audio && camera && target != null) {
            engine.startCall(
                target.optString("id"),
                target.optString("peer_id"),
                target.optString("title").ifBlank { appText("HangOwler user", activeAppLanguage) },
                requestedCallVideo
            )
        } else if (!audio || !camera) {
            candidatesError = appText("Call permission was declined. Allow microphone and camera for video calls in Android settings to call.", activeAppLanguage)
        }
        selectedCallTarget = null
    }
    val reloadCallCandidates: () -> Unit = {
        scope.launch {
            candidatesLoading = true
            candidatesError = null
            try {
                val result = api.conversations()
                if (result.isSuccess) {
                    val rows = result.json?.optJSONArray("conversations")
                    callCandidates = if (rows == null) emptyList() else
                        (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
                            .filter { !it.optBoolean("is_group", false) && it.optString("peer_id").isNotBlank() }
                } else {
                    candidatesError = localizedApiError(result, appLanguage)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                candidatesError = localizedExceptionError(failure, appLanguage)
                    ?: appText("Check your connection and try again.", appLanguage)
            } finally {
                candidatesLoading = false
            }
        }
    }
    LaunchedEffect(Unit) { reloadCallCandidates() }
    val startOutgoingCall: (JSONObject, Boolean) -> Unit = { target, video ->
        if (state.phase !in listOf(NativeCallPhase.IDLE, NativeCallPhase.ENDED, NativeCallPhase.FAILED)) {
            candidatesError = appText("A call is already in progress.", activeAppLanguage)
        } else {
            candidatesError = null
            selectedCallTarget = target
            requestedCallVideo = video
            engine.prepareOutgoing(video)
            val required = if (video) arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
                else arrayOf(Manifest.permission.RECORD_AUDIO)
            outgoingPermissions.launch(required)
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.phase in listOf(
            NativeCallPhase.INCOMING, NativeCallPhase.CALLING, NativeCallPhase.CONNECTING,
            NativeCallPhase.CONNECTED, NativeCallPhase.RECONNECTING
        )) {
        Surface(color = LocalOwlPalette.current.deepPurple, shape = RoundedCornerShape(28.dp), shadowElevation = 3.dp) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(LocalOwlPalette.current.lilac), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Call, contentDescription = null, tint = LocalOwlPalette.current.primary)
                }
                Text(appText("Your call space", activeAppLanguage), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (state.video && state.phase in listOf(
                    NativeCallPhase.CALLING, NativeCallPhase.CONNECTING,
                    NativeCallPhase.CONNECTED, NativeCallPhase.RECONNECTING
                )) {
                    Text(appText("Video", activeAppLanguage), color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    if (remoteVideoTrack != null) {
                        CallVideoTile(remoteVideoTrack, engine.eglContext, appText("Other participant", activeAppLanguage), mirror = false)
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            color = Color.White.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(appText("Waiting for the other participant’s video…", activeAppLanguage), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            }
                        }
                    }
                    if (engine.localVideoTrack != null) {
                        CallVideoTile(engine.localVideoTrack, engine.eglContext, "You", mirror = true)
                    }
                }
                when (state.phase) {
                    NativeCallPhase.INCOMING -> {
                        Text(appText(if (state.video) "Incoming video call" else "Incoming audio call", activeAppLanguage), color = Color.White, fontWeight = FontWeight.Bold)
                        Text(state.peerName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = {
                                val required = mutableListOf(Manifest.permission.RECORD_AUDIO)
                                if (state.video) required.add(Manifest.permission.CAMERA)
                                permissions.launch(required.toTypedArray())
                            }, modifier = Modifier.weight(1f)) { Text(appText("Answer", activeAppLanguage)) }
                            OutlinedButton(onClick = engine::reject, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))) { Text(appText("Decline", activeAppLanguage)) }
                        }
                    }
                    NativeCallPhase.CALLING, NativeCallPhase.CONNECTING, NativeCallPhase.CONNECTED, NativeCallPhase.RECONNECTING -> {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(76.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                                Text(state.peerName.trim().take(1).uppercase().ifBlank { "🦉" }, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(state.peerName.ifBlank { appText("Call in progress", activeAppLanguage) }, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(appText(when (state.phase) { NativeCallPhase.CALLING -> "Calling"; NativeCallPhase.CONNECTING -> "Connecting"; NativeCallPhase.CONNECTED -> "Connected"; NativeCallPhase.RECONNECTING -> "Reconnecting"; else -> "Call in progress" }, activeAppLanguage), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = engine::toggleMute,
                                    modifier = Modifier.weight(1f),
                                    shape = CircleShape,
 colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
 border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
                                ) {
                                    Text(if (state.muted) appText("Unmute", activeAppLanguage) else appText("Mute", activeAppLanguage))
                                }
                                OutlinedButton(
                                    onClick = engine::toggleSpeaker,
                                    modifier = Modifier.weight(1f),
                                    shape = CircleShape,
 colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
 border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
                                ) {
                                    Text(appText(if (state.speakerOn) "Earpiece" else "Speaker", activeAppLanguage))
                                }
                            }
                            if (state.video) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = engine::toggleCamera,
                                        modifier = Modifier.weight(1f),
                                        shape = CircleShape,
 colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
 border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
                                    ) {
                                        Text(if (state.cameraOff) appText("Camera on", activeAppLanguage) else appText("Camera off", activeAppLanguage))
                                    }
                                    OutlinedButton(
                                        onClick = engine::switchCamera,
                                        modifier = Modifier.weight(1f),
                                        shape = CircleShape,
 colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
 border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
                                    ) {
                                        Text(appText("Flip", activeAppLanguage))
                                    }
                                }
                            }
                        }
                        Button(onClick = engine::endCall, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCE454B), contentColor = Color.White)) { Text(appText("End call", activeAppLanguage)) }
                    }
                    NativeCallPhase.FAILED -> {
                        Text(state.error?.let { appText(it, activeAppLanguage) } ?: appText("The call could not connect.", activeAppLanguage), color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = engine::endCall) { Text(appText("Dismiss", activeAppLanguage)) }
                    }
                    NativeCallPhase.ENDED -> Text(state.error?.let { appText(it, activeAppLanguage) } ?: appText("Call ended", activeAppLanguage), color = LocalOwlPalette.current.muted)
                    else -> Text(appText("No active calls", activeAppLanguage), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                state.error?.takeIf { state.phase != NativeCallPhase.FAILED }?.let { Text(appText(it, activeAppLanguage), color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            }
        }
        }
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(appText("Start a call", activeAppLanguage),
                    color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                Text(appText("Private chats", activeAppLanguage),
                    color = LocalOwlPalette.current.muted, fontSize = 11.sp)
            }
            when {
                candidatesLoading -> LoadingPanel(appText("Loading contacts", activeAppLanguage),
                    appText("Finding people you can call…", activeAppLanguage))
                candidatesError != null -> ErrorPanel(
                    appText("Contacts couldn’t load", activeAppLanguage),
                    candidatesError!!,
                    reloadCallCandidates
                )
                callCandidates.isEmpty() -> EmptyPanel(appText("No people to call yet", activeAppLanguage),
                    appText("Start a private chat with a HangOwler user first. You can then call them here.", activeAppLanguage))
                else -> callCandidates.forEach { target ->
                    Surface(Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(22.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(38.dp).clip(CircleShape).background(LocalOwlPalette.current.lilac),
                                contentAlignment = Alignment.Center) {
                                Text(target.optString("title").trim().take(1).uppercase().ifBlank { "🦉" },
                                    color = LocalOwlPalette.current.primary, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(target.optString("title").ifBlank { appText("HangOwler user", activeAppLanguage) },
                                color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f), maxLines = 1)
                            val canStartCall = state.phase in listOf(NativeCallPhase.IDLE, NativeCallPhase.ENDED, NativeCallPhase.FAILED)
                            IconButton(
                                enabled = canStartCall,
                                onClick = { startOutgoingCall(target, false) },
                                modifier = Modifier.size(48.dp).clip(CircleShape)
                                    .background(if (canStartCall) LocalOwlPalette.current.lilac else LocalOwlPalette.current.canvas)
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = appText("Audio call", activeAppLanguage),
                                    tint = if (canStartCall) LocalOwlPalette.current.primary else LocalOwlPalette.current.muted)
                            }
                            IconButton(
                                enabled = canStartCall,
                                onClick = { startOutgoingCall(target, true) },
                                modifier = Modifier.size(48.dp).clip(CircleShape)
                                    .background(if (canStartCall) LocalOwlPalette.current.lilac else LocalOwlPalette.current.canvas)
                            ) {
                                Icon(Icons.Filled.VideoCall, contentDescription = appText("Video call", activeAppLanguage),
                                    tint = if (canStartCall) LocalOwlPalette.current.primary else LocalOwlPalette.current.muted)
                            }
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(appText("Call history", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = refreshHistory, enabled = !historyLoading) { Text(appText("Refresh", activeAppLanguage)) }
        }
        when {
            historyLoading && displayedHistory.isEmpty() -> LoadingPanel(appText("Loading call history", activeAppLanguage), appText("Syncing your calls from your account…", activeAppLanguage))
            historyError != null && displayedHistory.isEmpty() -> ErrorPanel(appText("Call history unavailable", activeAppLanguage), historyError!!, refreshHistory)
            displayedHistory.isEmpty() -> EmptyPanel(appText("No calls yet", activeAppLanguage), appText("Your call history will appear here on every device.", activeAppLanguage))
            else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (historyError != null) {
                    Text(appText("Showing saved on-device call history. Account sync is unavailable.", activeAppLanguage),
                        color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                }
                displayedHistory.forEach { record ->
                    val peerName = record.optString("peerName").ifBlank { appText("HangOwler user", activeAppLanguage) }
                    val media = record.optString("media")
                    val direction = record.optString("direction")
                    val connectedAt = record.optLong("connectedAt", 0L)
                    val outcomeKey = when (record.optString("error")) {
                        "no-answer" -> "Missed"
                        "rejected" -> "Declined"
                        "busy" -> "Busy"
                        "connection-failed" -> "Failed"
                        else -> if (connectedAt > 0L) "Completed" else "Missed"
                    }
                    val directionLabel = appText(if (direction == "incoming") "Incoming" else "Outgoing", activeAppLanguage)
                    val outcome = appText(outcomeKey, activeAppLanguage)
                    val mediaLabel = appText(if (media == "video") "Video call" else "Audio call", activeAppLanguage)
                    val endedAt = record.optLong("endedAt")
                    Surface(Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(22.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(LocalOwlPalette.current.lilac),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(if (media == "video") Icons.Filled.VideoCall else Icons.Filled.Call,
                                    contentDescription = null, tint = LocalOwlPalette.current.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(peerName, color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold)
                                Text(directionLabel + " · " + mediaLabel + " · " + outcome,
                                    color = if (outcomeKey == "Missed" || outcomeKey == "Failed") LocalOwlPalette.current.danger else LocalOwlPalette.current.muted, fontSize = 11.sp)
                            }
                            Text(java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT, java.util.Locale.forLanguageTag(appLanguage.code))
                                .format(java.util.Date(endedAt)), color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

private suspend fun fetchCurrentLocation(context: android.content.Context): Location? =
    suspendCancellableCoroutine { continuation ->
        val manager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
        val provider = when {
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> null
        }
        if (provider == null) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cancellation = CancellationSignal()
            continuation.invokeOnCancellation { cancellation.cancel() }
            manager.getCurrentLocation(provider, cancellation, context.mainExecutor) { location ->
                if (continuation.isActive) continuation.resume(location)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    manager.removeUpdates(this)
                    if (continuation.isActive) continuation.resume(location)
                }
                @Deprecated("Deprecated in Android API")
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {
                    manager.removeUpdates(this)
                    if (continuation.isActive) continuation.resume(null)
                }
            }
            continuation.invokeOnCancellation { manager.removeUpdates(listener) }
            try {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            } catch (_: SecurityException) {
                if (continuation.isActive) continuation.resume(null)
            }
        }
    }


@Composable
private fun CallVideoTile(track: VideoTrack?, eglContext: EglBase.Context?, label: String, mirror: Boolean) {
    if (eglContext == null || track == null) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.82f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        AndroidView(
            factory = { context ->
                SurfaceViewRenderer(context).apply {
                    init(eglContext, null)
                    setEnableHardwareScaler(true)
                    setMirror(mirror)
                }
            },
            update = { renderer ->
                val previous = renderer.tag as? VideoTrack
                if (previous !== track) {
                    previous?.removeSink(renderer)
                    track.addSink(renderer)
                    renderer.tag = track
                }
            },
            modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(18.dp)),
            onRelease = { renderer ->
                (renderer.tag as? VideoTrack)?.removeSink(renderer)
                renderer.release()
            }
        )
    }
}


// Web (type 3) OAuth client of the HangOwler Firebase project; public identifier, required by Credential Manager.
private const val GOOGLE_WEB_CLIENT_ID = "184282400124-bb59r6de26sbgj7l02569aeegdc7lku5.apps.googleusercontent.com"

private fun findHostActivity(context: android.content.Context): Activity? {
    var current: android.content.Context? = context
    while (current != null) {
        if (current is Activity) return current
        current = (current as? android.content.ContextWrapper)?.baseContext
    }
    return null
}

// ---------------------------------------------------------------------------------------------
// Signup and sign-in experience. One violet accent (#6D4AFF), one flow:
//   Welcome -> Email -> Details (handle + password) -> Verify email -> Done      (create account)
//   Welcome -> Sign in                                                          (returning people)
// Rules live in SignupLogic.kt so they are unit-tested; this file only renders and orchestrates.
// ---------------------------------------------------------------------------------------------
private val SignupViolet = Color(0xFF6D4AFF)
private val SignupVioletLight = Color(0xFF8B6CFF)
private val SignupAmber = Color(0xFFE0A02B)

private enum class AuthScreen { Welcome, SignUpEmail, SignUpDetails, SignUpVerify, SignUpDone, SignIn, TwoFactor }
private enum class UsernameCheckState { Idle, Checking, Available, Unavailable, Taken, Invalid, Reserved }
private data class UsernameCheck(val state: UsernameCheckState, val message: String = "")

private const val AUTH_PREFERENCES = "hangowler_auth_preferences"
private const val PENDING_USERNAME_KEY = "pending_signup_username"
private const val PENDING_EMAIL_KEY = "pending_signup_email"
private const val PENDING_USERNAME_ERROR_KEY = "pending_signup_username_error"

/** One clear, localised sentence for a failed Firebase or Worker call; real server errors keep a short diagnostic. */
private fun friendlyAuthMessage(result: ApiResult?, language: AppLanguage): String {
    if (result == null) return appText("The service is temporarily unavailable. Try again shortly.", language)
    val diagnostic = SignupRules.diagnostic(result.status, result.code)
    return when (SignupRules.classifyFailure(result.status, result.raw, result.code)) {
        AuthFailure.EmailExists -> appText("An account already exists with this email. Sign in instead.", language)
        AuthFailure.InvalidEmail -> appText("Enter a valid email address.", language)
        AuthFailure.WeakPassword -> appText("Password must be at least 8 characters.", language)
        AuthFailure.TooManyAttempts -> appText("Too many attempts. Wait a little and try again.", language)
        AuthFailure.NotEnabled -> appText("This sign-in method is not enabled for HangOwler. Enable Email/Password and Google in Firebase Authentication.", language)
        AuthFailure.WrongCredentials -> appText("Email or password is incorrect. Check your details and try again.", language)
        AuthFailure.Disabled -> appText("This account has been disabled. Contact support.", language)
        AuthFailure.Network -> appText("Network request failed. Check your connection and try again.", language)
        AuthFailure.ServerUpdatePending ->
            appText("HangOwler is finishing a server update. Your account is safe. Please try again in a few minutes.", language) + diagnostic
        AuthFailure.Unknown -> localizedApiError(result, language) + diagnostic
    }
}

/** Why saving a handle failed, in words that let the person simply pick another one. */
private fun usernameSaveError(result: ApiResult?, afterVerification: Boolean, language: AppLanguage): String {
    if (result != null && (result.status == 409 || result.code == "username_taken")) {
        return if (afterVerification) appText("That username was taken while you verified your email. Choose another one; your account is already created.", language)
        else appText("That username is already taken. Try another one.", language)
    }
    if (result != null && result.code == "username_reserved") return appText("That username is reserved. Try another one.", language)
    if (result != null && result.status == 400) return appText("Choose a username with 3–24 letters, numbers or underscores.", language)
    return friendlyAuthMessage(result, language)
}

/** Live availability for the handle being typed; debounced so the Worker is not asked on every keystroke. */
@Composable
private fun rememberUsernameCheck(api: HangOwlerApi, username: String): UsernameCheck {
    var check by remember { mutableStateOf(UsernameCheck(UsernameCheckState.Idle)) }
    LaunchedEffect(username) {
        val problem = SignupRules.usernameProblem(username)
        when {
            username.isBlank() -> check = UsernameCheck(UsernameCheckState.Idle)
            problem == UsernameProblem.Reserved ->
                check = UsernameCheck(UsernameCheckState.Reserved, appText("That username is reserved. Try another one.", activeAppLanguage))
            problem != null ->
                check = UsernameCheck(UsernameCheckState.Invalid, appText("3–24 letters, numbers or underscores", activeAppLanguage))
            else -> {
                check = UsernameCheck(UsernameCheckState.Checking, appText("Checking availability…", activeAppLanguage))
                delay(450)
                val result = api.usernameAvailability(SignupRules.normalizeUsername(username))
                val reason = result.json?.optString("reason").orEmpty()
                check = when {
                    !result.isSuccess ->
                        UsernameCheck(UsernameCheckState.Unavailable, appText("Couldn’t check availability right now. You can still continue.", activeAppLanguage))
                    result.json?.optBoolean("available", false) == true ->
                        UsernameCheck(UsernameCheckState.Available, appText("That username is available.", activeAppLanguage))
                    reason == "reserved" ->
                        UsernameCheck(UsernameCheckState.Reserved, appText("That username is reserved. Try another one.", activeAppLanguage))
                    reason == "invalid" ->
                        UsernameCheck(UsernameCheckState.Invalid, appText("3–24 letters, numbers or underscores", activeAppLanguage))
                    else ->
                        UsernameCheck(UsernameCheckState.Taken, appText("That username is already taken. Try another one.", activeAppLanguage))
                }
            }
        }
    }
    return check
}

@Composable
private fun UsernameStatusLine(check: UsernameCheck) {
    if (check.state == UsernameCheckState.Idle || check.message.isBlank()) return
    val palette = LocalOwlPalette.current
    val tint = when (check.state) {
        UsernameCheckState.Available -> OwlGreen
        UsernameCheckState.Taken, UsernameCheckState.Reserved, UsernameCheckState.Invalid -> palette.danger
        else -> palette.muted
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        when (check.state) {
            UsernameCheckState.Checking -> CircularProgressIndicator(Modifier.size(13.dp), color = SignupViolet, strokeWidth = 2.dp)
            UsernameCheckState.Available -> Icon(Icons.Filled.Check, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            else -> Unit
        }
        Text(check.message, color = tint, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    val palette = LocalOwlPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        isError = isError,
        label = { Text(label) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SignupViolet,
            focusedLabelColor = SignupViolet,
            cursorColor = SignupViolet,
            unfocusedBorderColor = palette.line,
            errorBorderColor = palette.danger,
            focusedTextColor = palette.ink,
            unfocusedTextColor = palette.ink
        )
    )
}

// Shared auth actions use the same spring press response so taps feel consistent.
@Composable
private fun AuthPrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true, loading: Boolean = false) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled && !loading) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 900f),
        label = "auth-primary-press"
    )
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        interactionSource = interactionSource,
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SignupViolet,
            contentColor = Color.White,
            disabledContainerColor = if (loading) SignupViolet else SignupViolet.copy(alpha = 0.38f),
            disabledContentColor = Color.White.copy(alpha = 0.85f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp, disabledElevation = 0.dp)
    ) {
        AnimatedContent(
            targetState = loading,
            transitionSpec = { fadeIn(tween(130)) togetherWith fadeOut(tween(90)) },
            label = "auth-primary-content"
        ) { isLoading ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (isLoading) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun AuthSecondaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 900f),
        label = "auth-secondary-press"
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SignupViolet.copy(alpha = if (enabled) 0.55f else 0.25f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = SignupViolet)
    ) { Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
}

@Composable
private fun GoogleGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = size.minDimension * 0.2f
        val topLeft = Offset(stroke / 2f, stroke / 2f)
        val arcSize = Size(size.width - stroke, size.height - stroke)
        fun arc(color: Color, start: Float, sweep: Float) = drawArc(
            color = color, startAngle = start, sweepAngle = sweep, useCenter = false,
            topLeft = topLeft, size = arcSize, style = Stroke(width = stroke)
        )
        arc(Color(0xFFEA4335), 220f, 95f)
        arc(Color(0xFFFBBC05), 140f, 80f)
        arc(Color(0xFF34A853), 45f, 95f)
        arc(Color(0xFF4285F4), -5f, 50f)
        drawRect(
            color = Color(0xFF4285F4),
            topLeft = Offset(size.width / 2f, size.height / 2f - stroke / 2f),
            size = Size(size.width / 2f - stroke / 4f, stroke)
        )
    }
}

@Composable
private fun AuthGoogleButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    val palette = LocalOwlPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 900f),
        label = "auth-google-press"
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.line),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surface, contentColor = palette.ink)
    ) {
        GoogleGlyph(Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
private fun AuthDivider(label: String) {
    val palette = LocalOwlPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalDivider(Modifier.weight(1f), color = palette.line)
        Text(label, color = palette.muted, fontSize = 12.sp)
        HorizontalDivider(Modifier.weight(1f), color = palette.line)
    }
}

@Composable
private fun AuthBanner(text: String, isError: Boolean) {
    val palette = LocalOwlPalette.current
    val tint = if (isError) palette.danger else OwlGreen
    Surface(color = tint.copy(alpha = 0.12f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Text(text, color = tint, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp))
    }
}

@Composable
private fun AuthProgress(step: Int, total: Int) {
    val palette = LocalOwlPalette.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { index ->
            val fill by animateFloatAsState(if (index < step) 1f else 0f, tween(320), label = "signup-progress")
            Box(Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(50)).background(palette.line)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(fill).background(SignupViolet))
            }
        }
    }
}

@Composable
private fun AuthTopBar(step: Int, total: Int, enabled: Boolean, onBack: () -> Unit) {
    val palette = LocalOwlPalette.current
    Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 24.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, enabled = enabled) {
            Icon(Icons.Filled.ArrowBack, contentDescription = appText("Back", activeAppLanguage), tint = palette.ink)
        }
        Spacer(Modifier.width(4.dp))
        if (total > 0) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AuthProgress(step, total)
                Text(
                    appText("Step %1 of %2", activeAppLanguage).replace("%1", step.toString()).replace("%2", total.toString()),
                    color = palette.muted, fontSize = 12.sp
                )
            }
        } else Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun PasswordRequirements(password: String) {
    val palette = LocalOwlPalette.current
    val strength = SignupRules.passwordStrength(password)
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(3) { index ->
                val color by animateColorAsState(
                    if (index < strength) when (strength) { 1 -> palette.danger; 2 -> SignupAmber; else -> OwlGreen } else palette.line,
                    tween(250), label = "password-strength"
                )
                Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(50)).background(color))
            }
        }
        Text(appText("Password requirements", activeAppLanguage), color = palette.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        SignupRules.passwordRules(password).forEach { rule ->
            val tint by animateColorAsState(if (rule.met) OwlGreen else palette.muted, tween(200), label = "password-rule")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(
                    Modifier.size(18.dp).clip(CircleShape).background(if (rule.met) OwlGreen else Color.Transparent)
                        .border(1.5.dp, tint, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (rule.met) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
                Text(appText(rule.label, activeAppLanguage), color = if (rule.met) palette.ink else palette.muted, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun AuthHeading(title: String, subtitle: String) {
    val palette = LocalOwlPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = palette.ink, fontSize = 28.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = palette.muted, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun AuthLogo(size: Dp) {
    val bob = rememberInfiniteTransition(label = "owl-float")
    val lift by bob.animateFloat(0f, 1f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "owl-lift")
    Box(contentAlignment = Alignment.Center) {
        // Soft violet glow behind the artwork.
        Box(
            Modifier.size(size * 1.9f).background(
                Brush.radialGradient(listOf(SignupViolet.copy(alpha = 0.28f), Color.Transparent)), CircleShape
            )
        )
        // The owl artwork is already a complete square tile: show it once, cropped to one rounded shape,
        // instead of nesting it inside a second coloured frame.
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_art),
            contentDescription = appText("HangOwler owl", activeAppLanguage),
            modifier = Modifier.size(size)
                .graphicsLayer { translationY = -6.dp.toPx() * lift }
                .clip(RoundedCornerShape(size * 0.26f)),
            contentScale = ContentScale.Crop
        )
    }
}

private fun authNextScreenIsForward(from: AuthScreen, to: AuthScreen) = to.ordinal > from.ordinal

@Composable
private fun NativeAuthPanel(api: HangOwlerApi, refresh: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(AuthScreen.Welcome) }
    var email by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    // Passwords are never saved across process death; the verify step falls back to Sign in if it is lost.
    var password by remember { mutableStateOf("") }
    var originalPassword by remember { mutableStateOf("") }
    var needsOriginalPassword by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var googleAccountMissing by remember { mutableStateOf(false) }
    var emailAlreadyRegistered by remember { mutableStateOf(false) }
    var verifySentAt by remember { mutableStateOf(0L) }
    var clock by remember { mutableStateOf(System.currentTimeMillis()) }
    var doneUsername by remember { mutableStateOf("") }
    var twoFactorChallengeId by remember { mutableStateOf("") }
    var twoFactorCode by remember { mutableStateOf("") }
    var twoFactorUseRecovery by remember { mutableStateOf(false) }
    var pendingFirebaseRefreshToken by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val authContext = LocalContext.current
    val focusManager = LocalFocusManager.current
    val palette = LocalOwlPalette.current
    val compact = LocalConfiguration.current.screenHeightDp < 700
    // Resolve the foreground Activity at tap time. A remembered Activity can become stale
    // after configuration changes or activity recreation, causing Credential Manager's sheet
    // to fail to launch even though the button appears responsive.
    val authPreferences = remember(authContext) {
        authContext.getSharedPreferences(AUTH_PREFERENCES, android.content.Context.MODE_PRIVATE)
    }
    val usernameCheck = rememberUsernameCheck(api, if (screen == AuthScreen.SignUpDetails) username else "")

    fun clearMessages() { error = null; message = null; emailAlreadyRegistered = false; googleAccountMissing = false }
    fun requireSecondFactorIfNeeded(result: ApiResult): Boolean {
        if (result.isSuccess && result.json?.optBoolean("twoFactorRequired", false) == true) {
            twoFactorChallengeId = result.json?.optString("challengeId").orEmpty()
            twoFactorCode = ""
            screen = AuthScreen.TwoFactor
            return true
        }
        return false
    }

    LaunchedEffect(screen, verifySentAt) {
        while (screen == AuthScreen.SignUpVerify) { clock = System.currentTimeMillis(); delay(1000) }
    }
    LaunchedEffect(screen) {
        if (screen == AuthScreen.SignUpDone) { delay(1400); refresh() }
    }

    BackHandler(enabled = screen != AuthScreen.Welcome && screen != AuthScreen.SignUpDone && !busy) {
        clearMessages()
        focusManager.clearFocus()
        screen = when (screen) {
            AuthScreen.SignUpDetails -> AuthScreen.SignUpEmail
            AuthScreen.SignUpVerify -> AuthScreen.SignUpEmail
            else -> AuthScreen.Welcome
        }
        if (screen == AuthScreen.Welcome || screen == AuthScreen.SignUpEmail) password = ""
    }

    // ---- Google (registration and sign-in share one flow; new accounts then choose a handle) ----
    val signInWithGoogle: () -> Unit = google@{
        if (busy) return@google
        scope.launch {
            busy = true; error = null; message = null; googleAccountMissing = false
            try {
                val activity = findHostActivity(authContext)
                    ?: throw IllegalStateException("HangOwler could not open Google sign-in because the Android activity is unavailable. Close and reopen the app, then try again.")
                // Show all Google accounts, including accounts that have never
                // signed into HangOwler. The dedicated button-only option could
                // return no credential on devices with no previously authorized account.
                val googleOption = com.google.android.libraries.identity.googleid.GetGoogleIdOption.Builder()
                    .setServerClientId(GOOGLE_WEB_CLIENT_ID)
                    .setFilterByAuthorizedAccounts(false)
                    .setAutoSelectEnabled(false)
                    .build()
                val googleRequest = androidx.credentials.GetCredentialRequest.Builder()
                    .addCredentialOption(googleOption)
                    .build()
                val credentialManager = androidx.credentials.CredentialManager.create(activity)
                // Credential Manager's account-picker flow can return NoCredentialException
                // even when the device has Google accounts. Use Google's explicit
                // Sign in with Google button flow as the documented fallback before
                // telling the user to add an account in Android Settings.
                val googleResult = try {
                    credentialManager.getCredential(activity, googleRequest)
                } catch (noPickerCredential: androidx.credentials.exceptions.NoCredentialException) {
                    val buttonOption = com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption.Builder(
                        GOOGLE_WEB_CLIENT_ID
                    ).build()
                    val buttonRequest = androidx.credentials.GetCredentialRequest.Builder()
                        .addCredentialOption(buttonOption)
                        .build()
                    credentialManager.getCredential(activity, buttonRequest)
                }
                val googleCredential = googleResult.credential
                if (googleCredential is androidx.credentials.CustomCredential &&
                    googleCredential.type == com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdToken = com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.createFrom(googleCredential.data).idToken
                    val signedIn = api.firebaseSignInWithGoogle(googleIdToken)
                    val firebaseToken = signedIn.json?.optString("idToken").orEmpty()
                    val firebaseRefreshToken = signedIn.json?.optString("refreshToken").orEmpty()
                    if (!signedIn.isSuccess || firebaseToken.isBlank()) {
                        error = friendlyAuthMessage(signedIn, activeAppLanguage)
                    } else {
                        val linked = api.signInWithFirebaseIdToken(firebaseToken)
                        if (!linked.isSuccess) {
                            error = friendlyAuthMessage(linked, activeAppLanguage)
                        } else {
                            pendingFirebaseRefreshToken = firebaseRefreshToken
                            if (requireSecondFactorIfNeeded(linked)) return@launch
                            api.rememberFirebaseRefreshToken(firebaseRefreshToken)
                            // A brand-new Google account has no handle yet: refresh() routes it to the
                            // username screen, which can be retried without signing in with Google again.
                            refresh()
                        }
                    }
                } else {
                    error = appText("Google sign-in could not be completed. Try again.", activeAppLanguage)
                }
            } catch (cancelled: androidx.credentials.exceptions.GetCredentialCancellationException) {
                // The person closed the account sheet. Nothing was created or changed.
                error = appText("Google sign-in was cancelled. Tap Continue with Google to try again.", activeAppLanguage)
            } catch (none: androidx.credentials.exceptions.NoCredentialException) {
                googleAccountMissing = true
                error = appText("No Google account is available on this device. Add an account or continue with email.", activeAppLanguage)
            } catch (cancelledJob: CancellationException) {
                throw cancelledJob
            } catch (failure: Exception) {
                error = localizedExceptionError(failure, activeAppLanguage) + " (Google Credential Manager)"
            } finally { busy = false }
        }
    }

    // ---- Create account: reserve nothing until the handle is confirmed free, then create + verify ----
    val createAccount: () -> Unit = create@{
        if (busy) return@create
        focusManager.clearFocus()
        scope.launch {
            busy = true; clearMessages()
            try {
                val handle = SignupRules.normalizeUsername(username)
                // Ask the Worker once more before creating the Firebase account, so a handle that was
                // just taken never leaves an orphaned account behind.
                val availability = api.usernameAvailability(handle)
                if (availability.isSuccess && availability.json?.optBoolean("available", true) == false) {
                    error = if (availability.json?.optString("reason") == "reserved") appText("That username is reserved. Try another one.", activeAppLanguage)
                        else appText("That username is already taken. Try another one.", activeAppLanguage)
                } else {
                    val created = api.firebaseSignUp(email.trim(), password)
                    val token = created.json?.optString("idToken").orEmpty()
                    if (!created.isSuccess || token.isBlank()) {
                        emailAlreadyRegistered = SignupRules.classifyFailure(created.status, created.raw, created.code) == AuthFailure.EmailExists
                        error = friendlyAuthMessage(created, activeAppLanguage)
                    } else {
                        // Keep the chosen public username on this device until the verified Firebase
                        // identity is linked to the HangOwler account.
                        authPreferences.edit()
                            .putString(PENDING_USERNAME_KEY, handle)
                            .putString(PENDING_EMAIL_KEY, email.trim())
                            .remove(PENDING_USERNAME_ERROR_KEY)
                            .apply()
                        val sent = api.sendVerificationEmail(token)
                        verifySentAt = System.currentTimeMillis()
                        if (sent.isSuccess) message = appText("Verification email sent.", activeAppLanguage)
                        else error = appText("Verification email couldn’t be sent. Tap Resend email to try again.", activeAppLanguage)
                        screen = AuthScreen.SignUpVerify
                    }
                }
            } catch (cancelledJob: CancellationException) {
                throw cancelledJob
            } catch (failure: Exception) {
                error = localizedExceptionError(failure, activeAppLanguage)
            } finally { busy = false }
        }
    }

    val resendVerification: () -> Unit = resend@{
        if (busy || SignupRules.resendSecondsLeft(verifySentAt, System.currentTimeMillis()) > 0) return@resend
        if (password.isBlank()) {
            screen = AuthScreen.SignIn
            message = appText("Verification email sent. Verify your email, then return here and sign in.", activeAppLanguage)
            return@resend
        }
        scope.launch {
            busy = true; clearMessages()
            try {
                val signed = api.firebaseSignIn(email.trim(), password)
                val token = signed.json?.optString("idToken").orEmpty()
                if (!signed.isSuccess || token.isBlank()) error = friendlyAuthMessage(signed, activeAppLanguage)
                else {
                    val sent = api.sendVerificationEmail(token)
                    if (sent.isSuccess) { verifySentAt = System.currentTimeMillis(); message = appText("Verification email sent.", activeAppLanguage) }
                    else error = friendlyAuthMessage(sent, activeAppLanguage)
                }
            } catch (cancelledJob: CancellationException) {
                throw cancelledJob
            } catch (failure: Exception) {
                error = localizedExceptionError(failure, activeAppLanguage)
            } finally { busy = false }
        }
    }

    // ---- "I've verified my email": sign in to Firebase, link to HangOwler, claim the chosen handle ----
    val finishVerification: () -> Unit = finish@{
        if (busy) return@finish
        if (password.isBlank()) {
            screen = AuthScreen.SignIn
            message = appText("Verification email sent. Verify your email, then return here and sign in.", activeAppLanguage)
            return@finish
        }
        scope.launch {
            busy = true; clearMessages()
            try {
                val signed = api.firebaseSignIn(email.trim(), password)
                val token = signed.json?.optString("idToken").orEmpty()
                if (!signed.isSuccess || token.isBlank()) {
                    error = friendlyAuthMessage(signed, activeAppLanguage)
                } else {
                    val info = api.firebaseAccountInfo(token)
                    val firebaseUser = info.json?.optJSONArray("users")?.optJSONObject(0)
                    if (!info.isSuccess || firebaseUser == null) {
                        error = friendlyAuthMessage(info, activeAppLanguage)
                    } else if (!firebaseUser.optBoolean("emailVerified", false)) {
                        error = appText("Your email isn’t verified yet. Open the link in your inbox, then try again.", activeAppLanguage)
                    } else {
                        val refreshToken = signed.json?.optString("refreshToken").orEmpty()
                        val linked = api.signInWithFirebaseIdToken(token)
                        if (!linked.isSuccess) {
                            error = friendlyAuthMessage(linked, activeAppLanguage)
                        } else if (requireSecondFactorIfNeeded(linked)) {
                            pendingFirebaseRefreshToken = refreshToken
                            // Finish account setup only after the required sign-in factor succeeds.
                        } else {
                            api.rememberFirebaseRefreshToken(refreshToken)
                            val pendingUsername = authPreferences.getString(PENDING_USERNAME_KEY, null)
                            val pendingEmail = authPreferences.getString(PENDING_EMAIL_KEY, null)
                            // A username chosen during signup belongs only to that exact Firebase email.
                            val pendingMatches = !pendingEmail.isNullOrBlank() &&
                                pendingEmail.equals(firebaseUser.optString("email"), ignoreCase = true)
                            password = ""
                            if (linked.usernameRequired && !pendingUsername.isNullOrBlank() && pendingMatches) {
                                val saved = api.setUsername(pendingUsername)
                                if (saved.isSuccess) {
                                    authPreferences.edit().remove(PENDING_USERNAME_KEY).remove(PENDING_EMAIL_KEY).remove(PENDING_USERNAME_ERROR_KEY).apply()
                                    doneUsername = pendingUsername
                                    screen = AuthScreen.SignUpDone
                                } else {
                                    // The account and its session exist. Let the person pick another handle on the
                                    // username screen instead of restarting signup.
                                    authPreferences.edit()
                                        .putString(PENDING_USERNAME_ERROR_KEY, usernameSaveError(saved, true, activeAppLanguage))
                                        .apply()
                                    refresh()
                                }
                            } else {
                                if (!linked.usernameRequired && pendingMatches) {
                                    authPreferences.edit().remove(PENDING_USERNAME_KEY).remove(PENDING_EMAIL_KEY).apply()
                                }
                                refresh()
                            }
                        }
                    }
                }
            } catch (cancelledJob: CancellationException) {
                throw cancelledJob
            } catch (failure: Exception) {
                error = localizedExceptionError(failure, activeAppLanguage)
            } finally { busy = false }
        }
    }

    // ---- Sign in: Firebase accounts, legacy username accounts and legacy email accounts being upgraded ----
    val signIn: () -> Unit = signin@{
        if (busy) return@signin
        if (email.trim().isBlank()) {
            error = appText("Enter your email address or old username.", activeAppLanguage); return@signin
        }
        if (password.length < 6) {
            error = appText("Password must be at least 6 characters.", activeAppLanguage); return@signin
        }
        focusManager.clearFocus()
        scope.launch {
            busy = true; clearMessages()
            try {
                val identifier = email.trim()
                if (!SignupRules.isValidEmail(identifier)) {
                    val legacy = api.legacySignIn(identifier, password)
                    if (legacy.isSuccess) { if (!requireSecondFactorIfNeeded(legacy)) refresh() }
                    else error = friendlyAuthMessage(legacy, activeAppLanguage)
                } else {
                    // Prove ownership of a pre-Firebase email account first. The Worker
                    // stores the legacy session cookie only after the original password matches.
                    // A legacy email session alone must NEVER open the app: Firebase email
                    // verification and identity linking are mandatory before activation.
                    val legacyProof = api.legacySignIn(identifier, if (needsOriginalPassword && originalPassword.isNotBlank()) originalPassword else password)
                    if (!legacyProof.isSuccess && legacyProof.status != 401) {
                        error = friendlyAuthMessage(legacyProof, activeAppLanguage)
                    } else {
                        val signed = api.firebaseSignIn(identifier, password)
                        val token = signed.json?.optString("idToken").orEmpty()
                        if (!signed.isSuccess || token.isBlank()) {
                            val firebaseError = signed.raw.uppercase()
                            if (legacyProof.isSuccess && firebaseError.contains("EMAIL_NOT_FOUND")) {
                                // Upgrade the existing account using the same password, but keep
                                // access blocked until the owner verifies the Firebase email.
                                val created = api.firebaseSignUp(identifier, password)
                                val createdToken = created.json?.optString("idToken").orEmpty()
                                if (created.isSuccess && createdToken.isNotBlank()) {
                                    val sent = api.sendVerificationEmail(createdToken)
                                    if (sent.isSuccess) {
                                        message = appText("Your old HangOwler account is recognized. We sent an email verification link. Verify it, then sign in again to finish upgrading your account.", activeAppLanguage)
                                    } else {
                                        error = friendlyAuthMessage(sent, activeAppLanguage)
                                    }
                                } else {
                                    error = friendlyAuthMessage(created, activeAppLanguage)
                                }
                            } else if (legacyProof.isSuccess &&
                                (firebaseError.contains("INVALID_PASSWORD") ||
                                 firebaseError.contains("INVALID_LOGIN_CREDENTIALS") ||
                                 firebaseError.contains("INVALID_CREDENTIAL"))) {
                                val reset = api.sendPasswordResetEmail(identifier)
                                if (reset.isSuccess) {
                                    message = appText("Your old account is recognized. We sent a password reset link so you can set a Firebase password, then verify your email and sign in again.", activeAppLanguage)
                                } else {
                                    error = friendlyAuthMessage(reset, activeAppLanguage)
                                }
                            } else {
                                error = friendlyAuthMessage(signed, activeAppLanguage)
                            }
                        } else {
                            val accountInfo = api.firebaseAccountInfo(token)
                            val firebaseUser = accountInfo.json?.optJSONArray("users")?.optJSONObject(0)
                            if (!accountInfo.isSuccess || firebaseUser == null) {
                                error = friendlyAuthMessage(accountInfo, activeAppLanguage)
                            } else if (!firebaseUser.optBoolean("emailVerified", false)) {
                                val sent = api.sendVerificationEmail(token)
                                if (sent.isSuccess) message = appText("Your email is not verified yet. We sent another verification email. Verify it, then sign in again.", activeAppLanguage)
                                else error = friendlyAuthMessage(sent, activeAppLanguage)
                            } else {
                                val refreshToken = signed.json?.optString("refreshToken").orEmpty()
                                val linked = api.signInWithFirebaseIdToken(token)
                                if (linked.isSuccess) {
                                    pendingFirebaseRefreshToken = refreshToken
                                    if (requireSecondFactorIfNeeded(linked)) return@launch
                                    api.rememberFirebaseRefreshToken(refreshToken)
                                    val pendingUsername = authPreferences.getString(PENDING_USERNAME_KEY, null)
                                    val pendingEmail = authPreferences.getString(PENDING_EMAIL_KEY, null)
                                    // A username chosen during signup belongs only to that exact
                                    // Firebase email. Never apply a stale choice to another account.
                                    val pendingMatches = !pendingEmail.isNullOrBlank() &&
                                        pendingEmail.equals(firebaseUser.optString("email"), ignoreCase = true)
                                    if (linked.usernameRequired && !pendingUsername.isNullOrBlank() && pendingMatches) {
                                        val saved = api.setUsername(pendingUsername)
                                        if (saved.isSuccess) {
                                            authPreferences.edit().remove(PENDING_USERNAME_KEY).remove(PENDING_EMAIL_KEY).remove(PENDING_USERNAME_ERROR_KEY).apply()
                                        } else {
                                            authPreferences.edit()
                                                .putString(PENDING_USERNAME_ERROR_KEY, usernameSaveError(saved, true, activeAppLanguage))
                                                .apply()
                                        }
                                    } else if (!linked.usernameRequired && pendingMatches) {
                                        authPreferences.edit().remove(PENDING_USERNAME_KEY).remove(PENDING_EMAIL_KEY).apply()
                                    }
                                    // Always refresh after linking. The account-level gate routes
                                    // usernameRequired accounts to UsernameSetupPanel, not the app.
                                    needsOriginalPassword = false
                                    originalPassword = ""
                                    refresh()
                                } else if (linked.status == 409 && linked.raw.contains("original HangOwler account", ignoreCase = true)) {
                                    // The Firebase password was changed, so the old HangOwler password no longer
                                    // matches. Ask for the ORIGINAL password once, prove ownership, then link.
                                    needsOriginalPassword = true
                                    error = appText("Enter your original HangOwler password below, then tap Sign in again to finish upgrading your account.", activeAppLanguage)
                                } else error = friendlyAuthMessage(linked, activeAppLanguage)
                            }
                        }
                    }
                }
            } catch (cancelledJob: CancellationException) {
                throw cancelledJob
            } catch (failure: Exception) {
                error = localizedExceptionError(failure, activeAppLanguage)
            } finally { busy = false }
        }
    }

    val sendPasswordReset: () -> Unit = reset@{
        if (busy) return@reset
        if (!SignupRules.isValidEmail(email)) {
            error = appText("Enter your email address first.", activeAppLanguage); return@reset
        }
        scope.launch {
            busy = true; clearMessages()
            try {
                val sent = api.sendPasswordResetEmail(email.trim())
                if (sent.isSuccess) message = appText("Password reset email sent. Check your inbox.", activeAppLanguage)
                else error = friendlyAuthMessage(sent, activeAppLanguage)
            } catch (cancelledJob: CancellationException) {
                throw cancelledJob
            } catch (failure: Exception) {
                error = localizedExceptionError(failure, activeAppLanguage)
            } finally { busy = false }
        }
    }

    val passwordToggle: @Composable () -> Unit = {
        IconButton(onClick = { passwordVisible = !passwordVisible }, enabled = !busy) {
            Icon(
                if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = if (passwordVisible) appText("Hide password", activeAppLanguage) else appText("Show password", activeAppLanguage),
                tint = palette.muted
            )
        }
    }
    val googleLabel = if (busy && screen == AuthScreen.Welcome) appText("Opening Google…", activeAppLanguage) else appText("Continue with Google", activeAppLanguage)
    val signupStep = when (screen) { AuthScreen.SignUpEmail -> 1; AuthScreen.SignUpDetails -> 2; AuthScreen.SignUpVerify -> 3; else -> 0 }

    Column(Modifier.fillMaxSize().imePadding()) {
        if (screen != AuthScreen.Welcome && screen != AuthScreen.SignUpDone) {
            AuthTopBar(step = signupStep, total = if (signupStep > 0) 3 else 0, enabled = !busy) {
                clearMessages()
                focusManager.clearFocus()
                screen = when (screen) {
                    AuthScreen.SignUpDetails -> AuthScreen.SignUpEmail
                    AuthScreen.SignUpVerify -> AuthScreen.SignUpEmail
                    else -> AuthScreen.Welcome
                }
                if (screen == AuthScreen.Welcome || screen == AuthScreen.SignUpEmail) password = ""
            }
        }
        AnimatedContent(
            targetState = screen,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                if (authNextScreenIsForward(initialState, targetState)) {
                    (slideInHorizontally(tween(280)) { it / 4 } + fadeIn(tween(240))) togetherWith
                        (slideOutHorizontally(tween(220)) { -it / 5 } + fadeOut(tween(160)))
                } else {
                    (slideInHorizontally(tween(280)) { -it / 4 } + fadeIn(tween(240))) togetherWith
                        (slideOutHorizontally(tween(220)) { it / 5 } + fadeOut(tween(160)))
                }
            },
            label = "signup-screens"
        ) { target ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (target) {
                    AuthScreen.Welcome -> {
                        Spacer(Modifier.height(if (compact) 8.dp else 36.dp))
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.height(if (compact) 150.dp else 200.dp), contentAlignment = Alignment.Center) {
                                AuthLogo(if (compact) 88.dp else 112.dp)
                            }
                            Text(
                                appText("Welcome to HangOwler", activeAppLanguage), color = palette.ink,
                                fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                            )
                            Text(
                                appText("Connect. Discover. Hang Out.", activeAppLanguage), color = palette.muted,
                                fontSize = 15.sp, textAlign = TextAlign.Center
                            )
                        }
                        Spacer(Modifier.height(if (compact) 4.dp else 16.dp))
                        AuthPrimaryButton(appText("Continue with Email", activeAppLanguage), enabled = !busy, onClick = {
                            clearMessages(); screen = AuthScreen.SignUpEmail
                        })
                        AuthDivider(appText("or", activeAppLanguage))
                        AuthGoogleButton(googleLabel, onClick = signInWithGoogle, enabled = !busy)
                        if (error != null) AuthBanner(error!!, true)
                        if (googleAccountMissing) {
                            TextButton(onClick = {
                                try {
                                    authContext.startActivity(Intent(android.provider.Settings.ACTION_ADD_ACCOUNT).putExtra(android.provider.Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google")))
                                } catch (_: Exception) {
                                    authContext.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                                }
                            }, enabled = !busy) {
                                Text(appText("Add Google account", activeAppLanguage), color = SignupViolet)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Text(appText("Already have an account?", activeAppLanguage), color = palette.muted, fontSize = 14.sp)
                            TextButton(onClick = { clearMessages(); screen = AuthScreen.SignIn }, enabled = !busy) {
                                Text(appText("Sign in", activeAppLanguage), color = SignupViolet, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = palette.muted, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(appText("Your email remains private", activeAppLanguage), color = palette.muted, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    AuthScreen.SignUpEmail -> {
                        val focus = remember { FocusRequester() }
                        LaunchedEffect(Unit) { delay(350); runCatching { focus.requestFocus() } }
                        val emailReady = SignupRules.isValidEmail(email)
                        val goNext: () -> Unit = {
                            if (emailReady) { clearMessages(); focusManager.clearFocus(); screen = AuthScreen.SignUpDetails }
                            else error = appText("Enter a valid email address.", activeAppLanguage)
                        }
                        Spacer(Modifier.height(if (compact) 4.dp else 16.dp))
                        AuthHeading(
                            appText("What’s your email?", activeAppLanguage),
                            appText("We’ll send a verification link. Your email stays private and is never your public username.", activeAppLanguage)
                        )
                        AuthTextField(
                            value = email,
                            onValueChange = { email = it.take(254); error = null },
                            label = appText("Email address", activeAppLanguage),
                            modifier = Modifier.focusRequester(focus),
                            isError = error != null,
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = palette.muted) },
                            trailingIcon = {
                                if (emailReady) Icon(Icons.Filled.Check, contentDescription = null, tint = OwlGreen)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { goNext() })
                        )
                        if (error != null) AuthBanner(error!!, true)
                        AuthPrimaryButton(appText("Continue", activeAppLanguage), onClick = goNext, enabled = email.isNotBlank())
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Text(appText("Already have an account?", activeAppLanguage), color = palette.muted, fontSize = 14.sp)
                            TextButton(onClick = { clearMessages(); screen = AuthScreen.SignIn }) {
                                Text(appText("Sign in", activeAppLanguage), color = SignupViolet, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    AuthScreen.SignUpDetails -> {
                        val focus = remember { FocusRequester() }
                        LaunchedEffect(Unit) { delay(350); runCatching { focus.requestFocus() } }
                        val handleOk = SignupRules.isUsernameFormatValid(username) &&
                            usernameCheck.state != UsernameCheckState.Taken &&
                            usernameCheck.state != UsernameCheckState.Reserved &&
                            usernameCheck.state != UsernameCheckState.Invalid &&
                            usernameCheck.state != UsernameCheckState.Checking
                        val canCreate = handleOk && SignupRules.passwordMeetsRequirements(password) && !busy
                        Spacer(Modifier.height(if (compact) 0.dp else 8.dp))
                        AuthHeading(
                            appText("Create your account", activeAppLanguage),
                            appText("Pick a unique username and a strong password.", activeAppLanguage)
                        )
                        AuthTextField(
                            value = username,
                            onValueChange = { username = SignupRules.normalizeUsername(it); error = null },
                            label = appText("Your username", activeAppLanguage),
                            modifier = Modifier.focusRequester(focus),
                            enabled = !busy,
                            isError = usernameCheck.state == UsernameCheckState.Taken || usernameCheck.state == UsernameCheckState.Reserved || usernameCheck.state == UsernameCheckState.Invalid,
                            leadingIcon = { Text("@", color = SignupViolet, fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )
                        if (usernameCheck.state == UsernameCheckState.Idle) {
                            Text(appText("3–24 letters, numbers or underscores", activeAppLanguage), color = palette.muted, fontSize = 12.sp)
                        } else UsernameStatusLine(usernameCheck)
                        AuthTextField(
                            value = password,
                            onValueChange = { password = it.take(256); error = null },
                            label = appText("Password", activeAppLanguage),
                            enabled = !busy,
                            trailingIcon = passwordToggle,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); if (canCreate) createAccount() })
                        )
                        PasswordRequirements(password)
                        if (error != null) AuthBanner(error!!, true)
                        if (emailAlreadyRegistered) {
                            AuthSecondaryButton(appText("Sign in instead", activeAppLanguage), onClick = { clearMessages(); screen = AuthScreen.SignIn })
                        }
                        AuthPrimaryButton(
                            if (busy) appText("Creating your account…", activeAppLanguage) else appText("Create account", activeAppLanguage),
                            onClick = createAccount, enabled = canCreate, loading = busy
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    AuthScreen.SignUpVerify -> {
                        val secondsLeft = SignupRules.resendSecondsLeft(verifySentAt, clock)
                        Spacer(Modifier.height(if (compact) 0.dp else 16.dp))
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(
                                Modifier.size(84.dp).clip(CircleShape).background(SignupViolet.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Filled.Email, contentDescription = null, tint = SignupViolet, modifier = Modifier.size(38.dp)) }
                            Text(appText("Check your inbox", activeAppLanguage), color = palette.ink, fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text(
                                appText("We sent a verification link to %1", activeAppLanguage).replace("%1", email.trim()),
                                color = palette.ink, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium
                            )
                            Text(
                                appText("Open the link, then come back and tap the button below.", activeAppLanguage),
                                color = palette.muted, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center
                            )
                        }
                        if (message != null) AuthBanner(message!!, false)
                        if (error != null) AuthBanner(error!!, true)
                        AuthPrimaryButton(
                            if (busy) appText("Checking…", activeAppLanguage) else appText("I’ve verified my email", activeAppLanguage),
                            onClick = finishVerification, loading = busy
                        )
                        AuthSecondaryButton(
                            if (secondsLeft > 0) appText("Resend in %1 s", activeAppLanguage).replace("%1", secondsLeft.toString())
                            else appText("Resend email", activeAppLanguage),
                            onClick = resendVerification, enabled = !busy && secondsLeft == 0
                        )
                        TextButton(
                            onClick = { clearMessages(); password = ""; screen = AuthScreen.SignUpEmail },
                            enabled = !busy, modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) { Text(appText("Use a different email", activeAppLanguage), color = SignupViolet) }
                        Spacer(Modifier.height(12.dp))
                    }

                    AuthScreen.SignUpDone -> {
                        val pop by animateFloatAsState(1f, spring(dampingRatio = 0.45f, stiffness = 220f), label = "done-pop")
                        Spacer(Modifier.height(if (compact) 40.dp else 96.dp))
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(
                                Modifier.size(96.dp).graphicsLayer { scaleX = pop; scaleY = pop }.clip(CircleShape).background(OwlGreen),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(54.dp)) }
                            Text(appText("You’re all set!", activeAppLanguage), color = palette.ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            if (doneUsername.isNotBlank()) {
                                Text("@" + doneUsername, color = SignupViolet, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(Modifier.size(14.dp), color = SignupViolet, strokeWidth = 2.dp)
                                Text(appText("Opening your chats…", activeAppLanguage), color = palette.muted, fontSize = 14.sp)
                            }
                        }
                    }

                    AuthScreen.TwoFactor -> {
                        val recoveryMode = twoFactorUseRecovery
                        val codeReady = if (recoveryMode) twoFactorCode.length == 10 else twoFactorCode.length == 6
                        AuthHeading(
                            appText("Two-step verification", activeAppLanguage),
                            if (recoveryMode) appText("Enter one of the 10-character recovery codes you saved when you turned on two-step verification. Each code works once.", activeAppLanguage)
                            else appText("Enter the six-digit code from your authenticator app to finish signing in.", activeAppLanguage)
                        )
                        AuthTextField(
                            value = twoFactorCode,
                            onValueChange = {
                                twoFactorCode = if (recoveryMode) normalizeRecoveryCodeInput(it) else it.filter(Char::isDigit).take(6)
                                error = null
                            },
                            label = if (recoveryMode) appText("Recovery code", activeAppLanguage) else appText("Authenticator code", activeAppLanguage),
                            enabled = !busy,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (recoveryMode) KeyboardType.Ascii else KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { /* Use the button below. */ })
                        )
                        if (error != null) AuthBanner(error!!, true)
                        AuthPrimaryButton(
                            if (busy) appText("Please wait…", activeAppLanguage) else appText("Verify and sign in", activeAppLanguage),
                            onClick = {
                                if (!busy && codeReady) scope.launch {
                                    busy = true; error = null
                                    try {
                                        val verified = api.verifyAccountTwoFactor(twoFactorChallengeId, twoFactorCode, recovery = recoveryMode)
                                        if (verified.isSuccess) {
                                            if (pendingFirebaseRefreshToken.isNotBlank()) api.rememberFirebaseRefreshToken(pendingFirebaseRefreshToken)
                                            pendingFirebaseRefreshToken = ""; twoFactorChallengeId = ""; twoFactorCode = ""; twoFactorUseRecovery = false; refresh()
                                        }
                                        else error = friendlyAuthMessage(verified, activeAppLanguage)
                                    } catch (failure: Exception) {
                                        error = localizedExceptionError(failure, activeAppLanguage)
                                    } finally { busy = false }
                                }
                            },
                            enabled = !busy && codeReady
                        )
                        TextButton(onClick = { twoFactorUseRecovery = !twoFactorUseRecovery; twoFactorCode = ""; error = null }, enabled = !busy) {
                            Text(
                                if (recoveryMode) appText("Use my authenticator app instead", activeAppLanguage) else appText("Lost your phone? Use a recovery code", activeAppLanguage),
                                color = SignupViolet
                            )
                        }
                        TextButton(onClick = {
                            twoFactorChallengeId = ""; twoFactorCode = ""; twoFactorUseRecovery = false; password = ""; screen = AuthScreen.SignIn
                        }, enabled = !busy) {
                            Text(appText("Cancel sign in", activeAppLanguage), color = SignupViolet)
                        }
                    }
                    AuthScreen.SignIn -> {
                        val focus = remember { FocusRequester() }
                        LaunchedEffect(Unit) { if (email.isBlank()) { delay(350); runCatching { focus.requestFocus() } } }
                        Spacer(Modifier.height(if (compact) 0.dp else 8.dp))
                        AuthHeading(
                            appText("Welcome back", activeAppLanguage),
                            appText("Sign in securely with your email. Your email is private and is never your public username.", activeAppLanguage)
                        )
                        AuthTextField(
                            value = email,
                            onValueChange = { email = it.take(254); error = null },
                            label = appText("Email or username", activeAppLanguage),
                            modifier = Modifier.focusRequester(focus),
                            enabled = !busy,
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = palette.muted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )
                        AuthTextField(
                            value = password,
                            onValueChange = { password = it.take(256); error = null },
                            label = appText("Password", activeAppLanguage),
                            enabled = !busy,
                            trailingIcon = passwordToggle,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = if (needsOriginalPassword) ImeAction.Next else ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { signIn() }, onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )
                        if (needsOriginalPassword) {
                            AuthTextField(
                                value = originalPassword,
                                onValueChange = { originalPassword = it; error = null },
                                label = appText("Original HangOwler password", activeAppLanguage),
                                enabled = !busy,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { signIn() })
                            )
                        }
                        TextButton(onClick = sendPasswordReset, enabled = !busy, modifier = Modifier.align(Alignment.End)) {
                            Text(appText("Forgot password?", activeAppLanguage), color = SignupViolet)
                        }
                        if (message != null) AuthBanner(message!!, false)
                        if (error != null) AuthBanner(error!!, true)
                        AuthPrimaryButton(
                            if (busy) appText("Please wait…", activeAppLanguage) else appText("Sign in", activeAppLanguage),
                            onClick = signIn, loading = busy
                        )
                        AuthDivider(appText("or", activeAppLanguage))
                        AuthGoogleButton(
                            if (busy) appText("Opening Google…", activeAppLanguage) else appText("Continue with Google", activeAppLanguage),
                            onClick = signInWithGoogle, enabled = !busy
                        )
                        if (googleAccountMissing) {
                            TextButton(onClick = {
                                try {
                                    authContext.startActivity(Intent(android.provider.Settings.ACTION_ADD_ACCOUNT).putExtra(android.provider.Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google")))
                                } catch (_: Exception) {
                                    authContext.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                                }
                            }, enabled = !busy) {
                                Text(appText("Add Google account", activeAppLanguage), color = SignupViolet)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Text(appText("New to HangOwler?", activeAppLanguage), color = palette.muted, fontSize = 14.sp)
                            TextButton(onClick = { clearMessages(); password = ""; screen = AuthScreen.SignUpEmail }, enabled = !busy) {
                                Text(appText("Create account", activeAppLanguage), color = SignupViolet, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}


@Composable
private fun SettingsPanel(
    api: HangOwlerApi,
    onSignedOut: () -> Unit,
    appLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    appearanceMode: AppearanceMode,
    onAppearanceChange: (AppearanceMode) -> Unit,
    owlAccent: OwlAccent,
    onAccentChange: (OwlAccent) -> Unit,
    reduceMotion: Boolean,
    onReduceMotionChange: (Boolean) -> Unit,
    textScale: OwlTextScale,
    onTextScaleChange: (OwlTextScale) -> Unit,
    appLockEnabled: Boolean,
    appLockAvailable: Boolean,
    onAppLockChange: (Boolean) -> Unit,
    onLockNow: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val darkAppearance = LocalOwlPalette.current.canvas == OwlDarkPalette.canvas
    var languageMenuOpen by remember { mutableStateOf(false) }
    var lastSeenVisible by remember { mutableStateOf(true) }
    var privacyLoading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var blocksResult by remember { mutableStateOf<ApiResult?>(null) }
    var blockLoading by remember { mutableStateOf(true) }
    var blockError by remember { mutableStateOf<String?>(null) }
    var deviceSessionsResult by remember { mutableStateOf<ApiResult?>(null) }
    var deviceSessionsLoading by remember { mutableStateOf(true) }
    var deviceSessionsError by remember { mutableStateOf<String?>(null) }
    var deviceActionBusy by remember { mutableStateOf(false) }
    var revokeOtherSessionsDialog by remember { mutableStateOf(false) }
    var showAppLockSettings by remember { mutableStateOf(false) }
    var appLockPin by remember { mutableStateOf("") }
    var appLockPinConfirm by remember { mutableStateOf("") }
    var appLockPassword by remember { mutableStateOf("") }
    var appLockPasswordConfirm by remember { mutableStateOf("") }
    var appLockCurrentCredential by remember { mutableStateOf("") }
    var appLockPasswordVisible by remember { mutableStateOf(false) }
    var appLockMethod by remember { mutableStateOf("pin") }
    var appLockSetupError by remember { mutableStateOf<String?>(null) }
    var accountTwoFactorEnabled by remember { mutableStateOf(false) }
    var accountTwoFactorStatusLoaded by remember { mutableStateOf(false) }
    var accountRecoveryRemaining by remember { mutableStateOf(0) }
    var accountTwoFactorUri by remember { mutableStateOf("") }
    var accountTwoFactorUseRecovery by remember { mutableStateOf(false) }
    var accountRecoveryCodes by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(api) {
        val status = runCatching { api.accountTwoFactorStatus() }.getOrNull()
        if (status?.isSuccess == true) {
            accountTwoFactorEnabled = status.json?.optBoolean("enabled", false) == true
            accountRecoveryRemaining = status.json?.optInt("recoveryCodesRemaining", 0) ?: 0
            accountTwoFactorStatusLoaded = true
        }
    }
    var accountTwoFactorDialog by remember { mutableStateOf(false) }
    var accountTwoFactorSecret by remember { mutableStateOf("") }
    var accountTwoFactorCode by remember { mutableStateOf("") }
    var accountTwoFactorError by remember { mutableStateOf<String?>(null) }
    var accountTwoFactorBusy by remember { mutableStateOf(false) }
    val settingsContext = LocalContext.current
    var totpSetupSecret by remember { mutableStateOf<String?>(null) }
    var totpVerificationCode by remember { mutableStateOf("") }
    var totpEnabled by remember(settingsContext) { mutableStateOf(settingsContext.getSharedPreferences("hangowler_security_preferences", android.content.Context.MODE_PRIVATE).getBoolean("app_lock_totp_enabled", false)) }
    val notificationPrefs = remember(settingsContext) { HangOwlerNotifications.prefs(settingsContext) }
    var messageAlerts by remember(notificationPrefs) { mutableStateOf(notificationPrefs.getBoolean("messages", true)) }
    var groupAlerts by remember(notificationPrefs) { mutableStateOf(notificationPrefs.getBoolean("groups", true)) }
    var callAlerts by remember(notificationPrefs) { mutableStateOf(notificationPrefs.getBoolean("calls", true)) }
    var notificationPreviews by remember(notificationPrefs) { mutableStateOf(notificationPrefs.getBoolean("previews", true)) }
    var notificationVibration by remember(notificationPrefs) { mutableStateOf(notificationPrefs.getBoolean("vibration", true)) }
    var notificationSound by remember(notificationPrefs) { mutableStateOf(notificationPrefs.getBoolean("sound", true)) }
    var soundChoice by remember(notificationPrefs) { mutableStateOf(notificationPrefs.getString("sound_choice", HangOwlerNotifications.SOUND_OWL) ?: HangOwlerNotifications.SOUND_OWL) }
    var callSoundChoice by remember(notificationPrefs) { mutableStateOf(notificationPrefs.getString("call_sound_choice", null) ?: HangOwlerNotifications.callSoundMode(settingsContext)) }
    var inChatSoundEnabled by remember(notificationPrefs) { mutableStateOf(HangOwlerNotifications.inChatSoundEnabled(settingsContext)) }
    var updateWifiOnly by remember(notificationPrefs) { mutableStateOf(notificationPrefs.getBoolean("update_wifi_only", true)) }
    var autoCheckUpdates by remember(settingsContext) { mutableStateOf(OrionPrefs.autoCheck(settingsContext)) }
    var installedVersion by remember(settingsContext) { mutableStateOf(OrionUpdateEngine.installedVersion(settingsContext).second) }
    var updateState by remember { mutableStateOf("Check whether a new HangOwler version is available.") }
    var updateRelease by remember { mutableStateOf<OrionRelease?>(null) }
    var updateChecking by remember { mutableStateOf(false) }
    var updateBusy by remember { mutableStateOf(false) }
    var updatePhase by remember { mutableStateOf("download") }
    var updateProgress by remember { mutableIntStateOf(0) }
    var updateError by remember { mutableStateOf<String?>(null) }
    var updateRetryable by remember { mutableStateOf(false) }
    var updateSnoozed by remember { mutableStateOf(false) }
    val runUpdateCheck: suspend () -> Unit = {
        updateChecking = true
        updateError = null
        try {
            installedVersion = OrionUpdateEngine.installedVersion(settingsContext).second
            when (val result = OrionUpdateEngine.check(settingsContext)) {
                is OrionCheck.Available -> {
                    updateRelease = result.release
                    updateState = "Version ${result.release.versionName} is ready to install."
                    updateSnoozed = !OrionPrefs.shouldNotify(settingsContext, result.release)
                }
                OrionCheck.Current -> {
                    updateRelease = null
                    updateState = "HangOwler is up to date."
                    updateSnoozed = false
                }
                OrionCheck.NotPublished -> {
                    updateRelease = null
                    updateState = "No new NativeBeta update is published yet."
                    updateSnoozed = false
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            updateError = OrionPolicy.friendlyMessage(failure)
            updateRetryable = OrionPolicy.isRetryable(failure)
            updateState = "Couldn't check for updates."
        } finally {
            updateChecking = false
        }
    }
    val runUpdateInstall: suspend (OrionRelease) -> Unit = { release ->
        updateBusy = true
        updateError = null
        updateProgress = 0
        updatePhase = "download"
        try {
            OrionUpdateEngine.downloadAndInstall(
                settingsContext,
                release,
                updateWifiOnly,
                onPhase = { phase -> updatePhase = phase },
                onProgress = { progress -> updateProgress = progress }
            )
            updateState = "Verified update ready. Android installer opened."
            updateRetryable = false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            updateError = OrionPolicy.friendlyMessage(failure)
            updateRetryable = OrionPolicy.isRetryable(failure)
            updateState = "Update wasn't installed. Your current app is unchanged."
        } finally {
            updateBusy = false
        }
    }
    val securityPrefs = remember(settingsContext) {
        settingsContext.getSharedPreferences("hangowler_security_preferences", android.content.Context.MODE_PRIVATE)
    }
    var lockOnScreenOff by remember(securityPrefs) { mutableStateOf(securityPrefs.getBoolean(APP_LOCK_ON_SCREEN_OFF_KEY, true)) }
    val loadPrivacy: () -> Unit = {
        scope.launch {
            privacyLoading = true
            error = null
            try {
                val result = api.privacySettings()
                if (result.isSuccess) {
                    lastSeenVisible = result.json?.optString("lastSeen", "everyone") != "nobody"
                } else {
                    error = localizedApiError(result, activeAppLanguage).ifBlank { appText("Privacy settings couldn't load.", activeAppLanguage) }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                error = localizedExceptionError(failure, activeAppLanguage) ?: appText("Check your connection and try again.", activeAppLanguage)
            } finally {
                privacyLoading = false
            }
        }
    }
    val loadBlockedUsers: () -> Unit = {
        scope.launch {
            blockLoading = true
            blockError = null
            try {
                blocksResult = api.blockedUsers()
                if (blocksResult?.isSuccess != true) {
                    blockError = localizedApiError(blocksResult!!, activeAppLanguage).ifBlank { appText("Blocked users couldn't load.", activeAppLanguage) }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                blockError = localizedExceptionError(failure, activeAppLanguage) ?: appText("Check your connection and try again.", activeAppLanguage)
            } finally {
                blockLoading = false
            }
        }
    }
    val loadDeviceSessions: () -> Unit = {
        scope.launch {
            deviceSessionsLoading = true
            deviceSessionsError = null
            try {
                deviceSessionsResult = api.deviceSessions()
                if (deviceSessionsResult?.isSuccess != true) {
                    deviceSessionsError = localizedApiError(deviceSessionsResult!!, activeAppLanguage).ifBlank { appText("Device sessions couldn't load.", activeAppLanguage) }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                deviceSessionsError = localizedExceptionError(failure, activeAppLanguage) ?: appText("Check your connection and try again.", activeAppLanguage)
            } finally {
                deviceSessionsLoading = false
            }
        }
    }
    LaunchedEffect(Unit) {
        loadPrivacy()
        loadBlockedUsers()
        loadDeviceSessions()
    }
    if (revokeOtherSessionsDialog) {
        AlertDialog(
            onDismissRequest = { if (!deviceActionBusy) revokeOtherSessionsDialog = false },
            title = { Text(appText("Sign out other devices?", activeAppLanguage)) },
            text = { Text(appText("This will end HangOwler sessions on every other device. This device will stay signed in.", activeAppLanguage)) },
            confirmButton = {
                TextButton(
                    enabled = !deviceActionBusy,
                    onClick = {
                        scope.launch {
                            deviceActionBusy = true
                            deviceSessionsError = null
                            try {
                                val revoked = api.revokeOtherDeviceSessions()
                                if (revoked.isSuccess) {
                                    revokeOtherSessionsDialog = false
                                    loadDeviceSessions()
                                } else {
                                    deviceSessionsError = localizedApiError(revoked, activeAppLanguage)
                                        .ifBlank { appText("Couldn't sign out other devices.", activeAppLanguage) }
                                }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (failure: Exception) {
                                deviceSessionsError = localizedExceptionError(failure, activeAppLanguage)
                                    ?: appText("Check your connection and try again.", activeAppLanguage)
                            } finally {
                                deviceActionBusy = false
                            }
                        }
                    }
                ) { Text(appText("Sign out", activeAppLanguage), color = LocalOwlPalette.current.danger) }
            },
            dismissButton = {
                TextButton(enabled = !deviceActionBusy, onClick = { revokeOtherSessionsDialog = false }) {
                    Text(appText("Cancel", activeAppLanguage))
                }
            }
        )
    }
    if (showAppLockSettings) {
        AlertDialog(
            onDismissRequest = { showAppLockSettings = false; appLockSetupError = null },
            title = { Text(appText("App lock", activeAppLanguage)) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        appText("Choose how you want to unlock HangOwler. This lock works independently of your phone's screen lock.", activeAppLanguage),
                        fontSize = 13.sp,
                        color = LocalOwlPalette.current.muted
                    )
                    if (appLockEnabled) {
                        OutlinedTextField(
                            value = appLockCurrentCredential,
                            onValueChange = { appLockCurrentCredential = it.take(64) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(appText("Current App Lock credential", activeAppLanguage)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if ((securityPrefs.getString(APP_LOCK_METHOD_KEY, "pin") ?: "pin") == "password") KeyboardType.Password else KeyboardType.NumberPassword
                            )
                        )
                    }
                    Text(appText("Choose lock type", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("pin", "password").forEach { method ->
                            HangOwlerFilterChip(
                                selected = appLockMethod == method,
                                onClick = {
                                    appLockMethod = method
                                    appLockPin = ""; appLockPinConfirm = ""
                                    appLockPassword = ""; appLockPasswordConfirm = ""
                                    appLockSetupError = null
                                },
                                label = { Text(appText(if (method == "pin") "6-digit PIN" else "Password", activeAppLanguage), maxLines = 1) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                    if (appLockMethod == "pin") {
                        OutlinedTextField(
                            value = appLockPin,
                            onValueChange = { value -> appLockPin = value.filter(Char::isDigit).take(6); appLockSetupError = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(appText("Create 6-digit PIN", activeAppLanguage)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                        OutlinedTextField(
                            value = appLockPinConfirm,
                            onValueChange = { value -> appLockPinConfirm = value.filter(Char::isDigit).take(6); appLockSetupError = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(appText("Confirm 6-digit PIN", activeAppLanguage)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                    } else {
                        OutlinedTextField(
                            value = appLockPassword,
                            onValueChange = { appLockPassword = it.take(64); appLockSetupError = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(appText("Create password (8+ characters)", activeAppLanguage)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (appLockPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                TextButton(onClick = { appLockPasswordVisible = !appLockPasswordVisible }) {
                                    Text(appText(if (appLockPasswordVisible) "Hide" else "Show", activeAppLanguage))
                                }
                            }
                        )
                        OutlinedTextField(
                            value = appLockPasswordConfirm,
                            onValueChange = { appLockPasswordConfirm = it.take(64); appLockSetupError = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(appText("Confirm password", activeAppLanguage)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                    }
                    if (appLockSetupError != null) {
                        Text(appLockSetupError!!, color = LocalOwlPalette.current.danger, fontSize = 12.sp)
                    }
                    Text(
                        appText("Your credential is protected with a salted PBKDF2 hash on this device, not stored as readable text.", activeAppLanguage),
                        color = LocalOwlPalette.current.muted,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val existingMethod = securityPrefs.getString(APP_LOCK_METHOD_KEY, "pin") ?: "pin"
                    val currentCredentialValid = !appLockEnabled || if (existingMethod == "password") {
                        verifyAppLockPassword(securityPrefs, appLockCurrentCredential)
                    } else {
                        verifyAppLockPin(securityPrefs, appLockCurrentCredential)
                    }
                    when {
                        appLockEnabled && !currentCredentialValid -> appLockSetupError = appText("Your current App Lock credential is incorrect.", activeAppLanguage)
                        appLockMethod == "pin" && appLockPin.length != 6 -> appLockSetupError = appText("Enter all 6 digits.", activeAppLanguage)
                        appLockMethod == "pin" && appLockPin != appLockPinConfirm -> appLockSetupError = appText("The PINs do not match.", activeAppLanguage)
                        appLockMethod == "password" && appLockPassword.length < 8 -> appLockSetupError = appText("Password must be at least 8 characters.", activeAppLanguage)
                        appLockMethod == "password" && appLockPassword != appLockPasswordConfirm -> appLockSetupError = appText("The passwords do not match.", activeAppLanguage)
                        else -> {
                            if (appLockMethod == "pin") saveAppLockPin(securityPrefs, appLockPin)
                            else saveAppLockPassword(securityPrefs, appLockPassword)
                            appLockPin = ""; appLockPinConfirm = ""
                            appLockPassword = ""; appLockPasswordConfirm = ""; appLockCurrentCredential = ""
                            appLockSetupError = null
                            onAppLockChange(true)
                            showAppLockSettings = false
                        }
                    }
                }) { Text(appText("Save lock", activeAppLanguage)) }
            },
            dismissButton = {
                Row {
                    if (appLockEnabled) TextButton(onClick = {
                        val existingMethod = securityPrefs.getString(APP_LOCK_METHOD_KEY, "pin") ?: "pin"
                        val valid = if (existingMethod == "password") verifyAppLockPassword(securityPrefs, appLockCurrentCredential) else verifyAppLockPin(securityPrefs, appLockCurrentCredential)
                        if (!valid) {
                            appLockSetupError = appText("Enter your current credential to turn off App Lock.", activeAppLanguage)
                        } else {
                            securityPrefs.edit()
                                .remove(APP_LOCK_PIN_KEY).remove(APP_LOCK_SALT_KEY)
                                .remove(APP_LOCK_PASSWORD_KEY).remove(APP_LOCK_PASSWORD_SALT_KEY)
                                .remove(APP_LOCK_METHOD_KEY)
                                .putBoolean("app_lock_enabled", false).apply()
                            totpEnabled = false
                            totpSetupSecret = null
                            totpVerificationCode = ""
                            onAppLockChange(false)
                            appLockPin = ""; appLockPinConfirm = ""
                            appLockPassword = ""; appLockPasswordConfirm = ""; appLockCurrentCredential = ""
                            showAppLockSettings = false
                        }
                    }) { Text(appText("Turn off", activeAppLanguage), color = LocalOwlPalette.current.danger) }
                    TextButton(onClick = {
                        showAppLockSettings = false
                        appLockPin = ""; appLockPinConfirm = ""
                        appLockPassword = ""; appLockPasswordConfirm = ""; appLockCurrentCredential = ""
                    }) { Text(appText("Cancel", activeAppLanguage)) }
                }
            }
        )
    }
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(appText(appText("Notifications", activeAppLanguage), appLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                @Composable fun NotificationToggle(title: String, detail: String, checked: Boolean, key: String, onChange: (Boolean) -> Unit) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(appText(title, appLanguage), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(appText(detail, appLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                        }
                        Switch(checked = checked, onCheckedChange = { next -> onChange(next); notificationPrefs.edit().putBoolean(key, next).apply() })
                    }
                }
                NotificationToggle("Message alerts", "Private chat notifications", messageAlerts, "messages") { messageAlerts = it }
                NotificationToggle("Group alerts", "Group conversation notifications", groupAlerts, "groups") { groupAlerts = it }
                NotificationToggle("Call alerts", "Incoming audio and video call alerts", callAlerts, "calls") { callAlerts = it }
                Divider(color = LocalOwlPalette.current.line)
                NotificationToggle("Message previews", "Show message text in notifications", notificationPreviews, "previews") { notificationPreviews = it }
                NotificationToggle("Vibration", "Vibrate for supported alerts", notificationVibration, "vibration") { notificationVibration = it }
                NotificationToggle("Notification sound", "For message notifications only", notificationSound, "sound") { notificationSound = it }
                Text(appText("Alert sound", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(HangOwlerNotifications.SOUND_OWL to "Owl hoot", HangOwlerNotifications.SOUND_SYSTEM to "System default").forEach { (value, label) ->
                        HangOwlerFilterChip(
                            selected = soundChoice == value,
                            enabled = notificationSound,
                            onClick = {
                                soundChoice = value
                                notificationPrefs.edit().putString("sound_choice", value).apply()
                            },
                            label = { Text(appText(label, activeAppLanguage), maxLines = 1, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape
                        )
                    }
                }
                Text(appText("For message notifications only", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                Divider(color = LocalOwlPalette.current.line)
                Text(appText("Call ringtone", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        HangOwlerNotifications.SOUND_OWL to "Owl hoot",
                        HangOwlerNotifications.SOUND_SYSTEM to "System default",
                        HangOwlerNotifications.SOUND_MUTE to "Mute"
                    ).forEach { (value, label) ->
                        HangOwlerFilterChip(
                            selected = callSoundChoice == value,
                            enabled = callAlerts,
                            onClick = {
                                callSoundChoice = value
                                notificationPrefs.edit().putString("call_sound_choice", callSoundChoice).apply()
                            },
                            label = { Text(appText(label, activeAppLanguage), maxLines = 1, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape
                        )
                    }
                }
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(appText("In-chat sound", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(appText("Play a sound for incoming chat messages", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(appText("Only plays while a conversation is open.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                    }
                    Switch(checked = inChatSoundEnabled, onCheckedChange = { enabled ->
                        inChatSoundEnabled = enabled
                        notificationPrefs.edit().putBoolean("in_chat_sound", enabled).apply()
                    })
                }
                OutlinedButton(onClick = { HangOwlerNotifications.playSoundPreview(settingsContext, soundChoice) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(appText("Sound preview", activeAppLanguage))
                }
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(appText("Looks & Feel", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(appText("Make HangOwler feel like yours. Changes are saved on this device.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                Surface(color = LocalOwlPalette.current.surfaceAlt, shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(42.dp).clip(CircleShape).background(LocalOwlPalette.current.lilac), contentAlignment = Alignment.Center) {
                            Text("H", color = LocalOwlPalette.current.primary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(appText("HangOwler preview", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(appText("Your chosen colors across the app", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                        }
                        Surface(color = LocalOwlPalette.current.primary, shape = RoundedCornerShape(50)) {
                            Text(appText("Preview", activeAppLanguage), color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                        }
                    }
                }
                Text(appText("Theme", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppearanceMode.entries.forEach { mode ->
                        HangOwlerFilterChip(selected = appearanceMode == mode, onClick = { onAppearanceChange(mode) },
                            label = { Text(appText(mode.key, activeAppLanguage), maxLines = 1, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                    }
                }
                Text(appText("System default follows your device appearance setting.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                Text(appText("Accent color", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    OwlAccent.entries.forEach { accent ->
                        val swatch = if (darkAppearance) accent.dark else accent.light
                        val isSelected = owlAccent == accent
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(Modifier.size(38.dp).clip(CircleShape).background(swatch)
                                .then(if (isSelected) Modifier.border(3.dp, LocalOwlPalette.current.ink, CircleShape) else Modifier)
                                .clickable { onAccentChange(accent) }, contentAlignment = Alignment.Center) {
                                if (isSelected) Icon(Icons.Filled.Check, contentDescription = appText("Selected", activeAppLanguage), tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                            Text(appText(accent.key, activeAppLanguage), color = if (isSelected) LocalOwlPalette.current.ink else LocalOwlPalette.current.muted, fontSize = 9.sp, maxLines = 1)
                        }
                    }
                }
                Text(appText("Text size", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OwlTextScale.entries.forEach { scale ->
                        HangOwlerFilterChip(
                            selected = textScale == scale,
                            onClick = { onTextScaleChange(scale) },
                            label = { Text(appText(scale.key, activeAppLanguage), fontSize = 11.sp, maxLines = 1) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
                Text(appText("Text size changes apply across the app and are saved on this device.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(appText("Reduce motion", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(appText("Use simpler, quicker page transitions.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                    }
                    Switch(checked = reduceMotion, onCheckedChange = onReduceMotionChange)
                }
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(appText(appText("Language", activeAppLanguage), appLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Box {
                    OutlinedButton(onClick = { languageMenuOpen = true }, modifier = Modifier.fillMaxWidth(), shape = CircleShape) {
                        Text(appLanguage.nativeName, modifier = Modifier.weight(1f))
                        Text(appText("⌄", activeAppLanguage), color = LocalOwlPalette.current.primary)
                    }
                    DropdownMenu(expanded = languageMenuOpen, onDismissRequest = { languageMenuOpen = false }, shape = RoundedCornerShape(20.dp), containerColor = LocalOwlPalette.current.surface) {
                        AppLanguage.entries.forEach { option ->
                            DropdownMenuItem(text = { Text(option.nativeName) }, onClick = { onLanguageChange(option); languageMenuOpen = false }, trailingIcon = { if (option == appLanguage) Text(appText("✓", activeAppLanguage), color = LocalOwlPalette.current.primary) })
                        }
                    }
                }
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(appText(appText("Privacy", activeAppLanguage), appLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(appText(appText("Control the activity information other people can see.", activeAppLanguage), appLanguage), color = LocalOwlPalette.current.muted, fontSize = 13.sp)
                when {
                    privacyLoading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = LocalOwlPalette.current.primary, strokeWidth = 2.dp)
                        Text(appText("Loading privacy settings…", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                    }
                    error != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(error.orEmpty(), color = LocalOwlPalette.current.danger, fontSize = 12.sp)
                        TextButton(onClick = loadPrivacy) { Text(appText("Try again", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                    }
                    else -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(appText("Show last seen", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold)
                            Text(if (lastSeenVisible) appText("Visible to everyone", activeAppLanguage) else appText("Hidden from everyone", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                        }
                        Switch(checked = lastSeenVisible, enabled = !busy, onCheckedChange = { next ->
                            scope.launch {
                                busy = true
                                error = null
                                info = null
                                val saved = api.setLastSeenVisibility(next)
                                if (saved.isSuccess) {
                                    lastSeenVisible = next
                                    info = appText("Privacy setting saved.", activeAppLanguage)
                                } else {
                                    error = localizedApiError(saved, activeAppLanguage).ifBlank { appText("Your privacy setting couldn't be saved.", activeAppLanguage) }
                                }
                                busy = false
                            }
                        })
                    }
                }
                if (busy) Text(appText("Saving…", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                info?.let { Text(it, color = OwlGreen, fontSize = 12.sp) }
                if (error != null && !privacyLoading) Text(error.orEmpty(), color = LocalOwlPalette.current.danger, fontSize = 12.sp)
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(appText(appText("Blocked users", activeAppLanguage), appLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                val blocked = blocksResult?.json?.optJSONArray("blocks")
                when {
                    blockLoading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = LocalOwlPalette.current.primary, strokeWidth = 2.dp)
                        Text(appText("Loading blocked users…", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                    }
                    blocksResult?.isSuccess != true -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(blockError ?: appText("Blocked users couldn't load.", activeAppLanguage), color = LocalOwlPalette.current.danger, fontSize = 12.sp)
                        TextButton(onClick = loadBlockedUsers) { Text(appText("Try again", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                    }
                    blocked == null || blocked.length() == 0 -> Text(appText("You haven't blocked anyone.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 13.sp)
                    else -> {
                        for (index in 0 until blocked.length()) {
                            val person = blocked.optJSONObject(index) ?: continue
                            val personId = person.optString("userId")
                            val personName = person.optString("displayName").ifBlank { person.optString("username", "HangOwler user") }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(personName, color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    person.optString("username").takeIf { it.isNotBlank() }?.let {
                                        Text("@$it", color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                                    }
                                }
                                TextButton(
                                    enabled = !busy && personId.isNotBlank(),
                                    onClick = {
                                        scope.launch {
                                            busy = true
                                            blockError = null
                                            try {
                                                val removed = api.unblockUser(personId)
                                                if (removed.isSuccess) loadBlockedUsers()
                                                else blockError = localizedApiError(removed, activeAppLanguage).ifBlank { appText("This user couldn't be unblocked.", activeAppLanguage) }
                                            } catch (cancelled: CancellationException) {
                                                throw cancelled
                                            } catch (failure: Exception) {
                                                blockError = localizedExceptionError(failure, activeAppLanguage)
                                                    ?: appText("Check your connection and try again.", activeAppLanguage)
                                            } finally {
                                                busy = false
                                            }
                                        }
                                    }
                                ) { Text(appText("Unblock", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                            }
                        }
                    }
                }
                if (busy) Text(appText("Updating…", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                blockError?.let { Text(it, color = LocalOwlPalette.current.danger, fontSize = 12.sp) }
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(appText("Device", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        appText("Review devices signed in to your HangOwler account.", activeAppLanguage),
                        modifier = Modifier.weight(1f),
                        color = LocalOwlPalette.current.muted,
                        fontSize = 12.sp
                    )
                    TextButton(
                        enabled = !deviceSessionsLoading && !deviceActionBusy,
                        onClick = loadDeviceSessions
                    ) { Text(appText("Refresh", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 12.sp) }
                }
                val sessions = deviceSessionsResult?.json?.optJSONArray("sessions")
                val currentSessionId = deviceSessionsResult?.json?.optString("currentSessionId").orEmpty()
                val otherSessionCount = if (sessions == null) 0 else (0 until sessions.length()).count { sessions.optJSONObject(it)?.optString("id") != currentSessionId }
                if (otherSessionCount > 0) {
                    TextButton(enabled = !deviceActionBusy, onClick = { revokeOtherSessionsDialog = true }) {
                        Text(appText("Sign out other devices", activeAppLanguage), color = LocalOwlPalette.current.danger, fontSize = 12.sp)
                    }
                }
                when {
                    deviceSessionsLoading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = LocalOwlPalette.current.primary, strokeWidth = 2.dp)
                        Text(appText("Loading devices…", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                    }
                    deviceSessionsResult?.isSuccess != true -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(deviceSessionsError ?: appText("Device sessions couldn't load.", activeAppLanguage), color = LocalOwlPalette.current.danger, fontSize = 12.sp)
                        TextButton(onClick = loadDeviceSessions) { Text(appText("Try again", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                    }
                    sessions == null || sessions.length() == 0 -> Text(appText("No active device sessions were found. Sign in again on this device to register it.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                    else -> {
                        for (index in 0 until sessions.length()) {
                            val session = sessions.optJSONObject(index) ?: continue
                            val sessionId = session.optString("id")
                            val isCurrent = sessionId == currentSessionId
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(session.optString("deviceName", "Unknown device"), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        if (isCurrent) Surface(color = LocalOwlPalette.current.lilac, shape = CircleShape) {
                                            Text(appText("This device", activeAppLanguage), modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), color = LocalOwlPalette.current.deepPurple, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(appText(session.optString("platform", "Device"), activeAppLanguage) + " · " + session.optString("lastSeenAt").replace("T", " ").take(16), color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                                }
                                if (!isCurrent) TextButton(enabled = !deviceActionBusy, onClick = {
                                    scope.launch {
                                        deviceActionBusy = true
                                        deviceSessionsError = null
                                        try {
                                            val revoked = api.revokeDeviceSession(sessionId)
                                            if (revoked.isSuccess) loadDeviceSessions()
                                            else deviceSessionsError = localizedApiError(revoked, activeAppLanguage).ifBlank { appText("Couldn't sign out this device.", activeAppLanguage) }
                                        } catch (cancelled: CancellationException) {
                                            throw cancelled
                                        } catch (failure: Exception) {
                                            deviceSessionsError = localizedExceptionError(failure, activeAppLanguage) ?: appText("Check your connection and try again.", activeAppLanguage)
                                        } finally {
                                            deviceActionBusy = false
                                        }
                                    }
                                }) { Text(appText("Sign out", activeAppLanguage), color = LocalOwlPalette.current.danger, fontSize = 11.sp) }
                            }
                            if (index < sessions.length() - 1) Divider(color = LocalOwlPalette.current.line)
                        }
                    }
                }
                deviceSessionsError?.takeIf { deviceSessionsResult?.isSuccess == true }?.let { Text(it, color = LocalOwlPalette.current.danger, fontSize = 11.sp) }
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(appText("App lock", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(
                    appText("Protect HangOwler with its own PIN or password, independently of your phone lock.", activeAppLanguage),
                    color = LocalOwlPalette.current.muted, fontSize = 12.sp
                )
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable {
                        appLockMethod = securityPrefs.getString(APP_LOCK_METHOD_KEY, "pin") ?: "pin"
                        appLockPin = ""; appLockPinConfirm = ""
                        appLockPassword = ""; appLockPasswordConfirm = ""
                        appLockCurrentCredential = ""; appLockSetupError = null
                        appLockPasswordVisible = false
                        showAppLockSettings = true
                    },
                    color = LocalOwlPalette.current.surfaceAlt,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = LocalOwlPalette.current.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(appText("App lock settings", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (appLockEnabled) appText("On · HangOwler is protected", activeAppLanguage) else appText("Off · Set up your app security", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = LocalOwlPalette.current.muted)
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(appText("Lock immediately when screen turns off", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(appText("Require your HangOwler PIN or password as soon as your phone screen goes off or the phone locks.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                    }
                    Switch(
                        checked = lockOnScreenOff,
                        enabled = appLockEnabled,
                        onCheckedChange = { enabled ->
                            lockOnScreenOff = enabled
                            securityPrefs.edit().putBoolean(APP_LOCK_ON_SCREEN_OFF_KEY, enabled).apply()
                            if (enabled && appLockEnabled) onLockNow()
                        }
                    )
                }
                if (!appLockEnabled) {
                    Text(appText("Set up App Lock to enable immediate locking.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                }
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(appText("App Lock: two-step verification", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(appText("Part of App Lock. Your PIN or password protects this device; two-step verification adds an authenticator-app code when someone signs in to your account on a new device.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (accountTwoFactorEnabled) appText("Two-factor authentication is on", activeAppLanguage) else appText("Two-factor authentication is off", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (accountTwoFactorEnabled) appText("An authenticator code is required at every new sign-in.", activeAppLanguage) else appText("No additional sign-in step is required.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                        if (accountTwoFactorEnabled && accountTwoFactorStatusLoaded) {
                            Text(
                                if (accountRecoveryRemaining > 0) "${appText("Recovery codes left:", activeAppLanguage)} $accountRecoveryRemaining"
                                else appText("No recovery codes left. Turn two-step verification off and on again to get new ones.", activeAppLanguage),
                                color = if (accountRecoveryRemaining > 2) LocalOwlPalette.current.muted else LocalOwlPalette.current.danger,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Switch(checked = accountTwoFactorEnabled, enabled = !accountTwoFactorBusy, onCheckedChange = { turnOn ->
                        scope.launch {
                            accountTwoFactorBusy = true; accountTwoFactorError = null; accountTwoFactorCode = ""
                            try {
                                if (turnOn) {
                                    val setup = api.beginAccountTwoFactorSetup()
                                    if (setup.isSuccess) {
                                        accountTwoFactorSecret = setup.json?.optString("secret").orEmpty()
                                        accountTwoFactorUri = setup.json?.optString("otpauthUri").orEmpty()
                                        accountTwoFactorUseRecovery = false
                                        accountTwoFactorDialog = accountTwoFactorSecret.isNotBlank()
                                        if (!accountTwoFactorDialog) accountTwoFactorError = appText("Could not start authenticator setup.", activeAppLanguage)
                                    } else accountTwoFactorError = localizedApiError(setup, activeAppLanguage)
                                } else {
                                    accountTwoFactorSecret = ""
                                    accountTwoFactorUri = ""
                                    accountTwoFactorUseRecovery = false
                                    accountTwoFactorDialog = true
                                }
                            } catch (failure: Exception) {
                                accountTwoFactorError = localizedExceptionError(failure, activeAppLanguage) ?: appText("Check your connection and try again.", activeAppLanguage)
                            } finally { accountTwoFactorBusy = false }
                        }
                    })
                }
                accountTwoFactorError?.let { Text(it, color = LocalOwlPalette.current.danger, fontSize = 11.sp) }
            }
        }
        if (accountTwoFactorDialog) {
            val closeTwoFactorDialog = { accountTwoFactorDialog = false; accountTwoFactorCode = ""; accountTwoFactorError = null; accountTwoFactorUseRecovery = false }
            val disabling = accountTwoFactorEnabled
            val codeReady = if (disabling && accountTwoFactorUseRecovery) accountTwoFactorCode.length == 10 else accountTwoFactorCode.length == 6
            AlertDialog(
                onDismissRequest = { if (!accountTwoFactorBusy) closeTwoFactorDialog() },
                title = { Text(if (disabling) appText("Turn off account 2FA", activeAppLanguage) else appText("Set up account 2FA", activeAppLanguage)) },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!disabling) {
                            Text(appText("1. Scan this QR code with your authenticator app (Google Authenticator, Microsoft Authenticator, Aegis, 1Password and similar).", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                            val qr = remember(accountTwoFactorUri) { runCatching { qrCodeBitmap(accountTwoFactorUri) }.getOrNull() }
                            if (qr != null) {
                                Image(
                                    bitmap = qr,
                                    contentDescription = appText("Authenticator setup QR code", activeAppLanguage),
                                    modifier = Modifier.size(188.dp).align(Alignment.CenterHorizontally).background(Color.White).padding(6.dp)
                                )
                            } else {
                                Text(appText("The QR code could not be drawn. Use the setup key below instead.", activeAppLanguage), color = LocalOwlPalette.current.danger, fontSize = 11.sp)
                            }
                            Text(appText("Can't scan? Enter this setup key manually (time-based, 6 digits):", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                            Text(accountTwoFactorSecret.chunked(4).joinToString(" "), color = LocalOwlPalette.current.primary, fontWeight = FontWeight.Bold)
                            TextButton(onClick = {
                                val clipboard = settingsContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                clipboard.setPrimaryClip(android.content.ClipData.newPlainText(appText("HangOwler authenticator setup key", activeAppLanguage), accountTwoFactorSecret))
                            }) { Text(appText("Copy setup key", activeAppLanguage)) }
                            Text(appText("2. Enter the six-digit code your app shows to confirm. Two-step verification is only turned on after this check passes.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                        } else {
                            Text(
                                if (accountTwoFactorUseRecovery) appText("Enter one of your unused recovery codes to turn off two-step verification.", activeAppLanguage)
                                else appText("Enter a current authenticator code to disable account sign-in verification.", activeAppLanguage),
                                color = LocalOwlPalette.current.muted, fontSize = 12.sp
                            )
                        }
                        OutlinedTextField(
                            value = accountTwoFactorCode,
                            onValueChange = {
                                accountTwoFactorCode = if (disabling && accountTwoFactorUseRecovery) normalizeRecoveryCodeInput(it) else it.filter(Char::isDigit).take(6)
                                accountTwoFactorError = null
                            },
                            label = { Text(if (disabling && accountTwoFactorUseRecovery) appText("Recovery code", activeAppLanguage) else appText("Six-digit code", activeAppLanguage)) },
                            singleLine = true,
                            enabled = !accountTwoFactorBusy,
                            keyboardOptions = KeyboardOptions(keyboardType = if (disabling && accountTwoFactorUseRecovery) KeyboardType.Ascii else KeyboardType.Number)
                        )
                        if (disabling) {
                            TextButton(enabled = !accountTwoFactorBusy, onClick = { accountTwoFactorUseRecovery = !accountTwoFactorUseRecovery; accountTwoFactorCode = ""; accountTwoFactorError = null }) {
                                Text(if (accountTwoFactorUseRecovery) appText("Use my authenticator app instead", activeAppLanguage) else appText("Lost your phone? Use a recovery code", activeAppLanguage))
                            }
                        }
                        if (accountTwoFactorBusy) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = LocalOwlPalette.current.primary, strokeWidth = 2.dp)
                                Text(appText("Checking…", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                            }
                        }
                        accountTwoFactorError?.let { Text(it, color = LocalOwlPalette.current.danger, fontSize = 11.sp) }
                    }
                },
                confirmButton = {
                    TextButton(enabled = !accountTwoFactorBusy && codeReady, onClick = {
                        scope.launch {
                            accountTwoFactorBusy = true; accountTwoFactorError = null
                            try {
                                val result = if (disabling) api.disableAccountTwoFactor(accountTwoFactorCode, recovery = accountTwoFactorUseRecovery) else api.enableAccountTwoFactor(accountTwoFactorCode)
                                if (result.isSuccess) {
                                    if (disabling) {
                                        accountTwoFactorEnabled = false
                                        accountRecoveryRemaining = 0
                                    } else {
                                        val codes = result.json?.optJSONArray("recoveryCodes")
                                        accountRecoveryCodes = if (codes == null) emptyList() else (0 until codes.length()).map { codes.optString(it) }.filter { it.isNotBlank() }
                                        accountRecoveryRemaining = accountRecoveryCodes.size
                                        accountTwoFactorEnabled = true
                                    }
                                    accountTwoFactorDialog = false; accountTwoFactorSecret = ""; accountTwoFactorUri = ""; accountTwoFactorCode = ""; accountTwoFactorUseRecovery = false
                                } else accountTwoFactorError = localizedApiError(result, activeAppLanguage)
                            } catch (failure: Exception) {
                                accountTwoFactorError = localizedExceptionError(failure, activeAppLanguage) ?: appText("Check your connection and try again.", activeAppLanguage)
                            } finally { accountTwoFactorBusy = false }
                        }
                    }) { Text(if (disabling) appText("Disable 2FA", activeAppLanguage) else appText("Verify and enable", activeAppLanguage)) }
                },
                dismissButton = { TextButton(enabled = !accountTwoFactorBusy, onClick = closeTwoFactorDialog) { Text(appText("Cancel", activeAppLanguage)) } }
            )
        }
        if (accountRecoveryCodes.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = { /* Require an explicit confirmation: these codes are shown only once. */ },
                title = { Text(appText("Save your recovery codes", activeAppLanguage)) },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(appText("Two-step verification is on. If you lose your phone, each of these codes lets you sign in once. They are shown only now, so store them somewhere safe and private.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                        accountRecoveryCodes.chunked(2).forEach { pair ->
                            Text(pair.joinToString("    "), color = LocalOwlPalette.current.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        TextButton(onClick = {
                            val clipboard = settingsContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText(appText("HangOwler recovery codes", activeAppLanguage), accountRecoveryCodes.joinToString("\n")))
                        }) { Text(appText("Copy codes", activeAppLanguage)) }
                    }
                },
                confirmButton = { TextButton(onClick = { accountRecoveryCodes = emptyList() }) { Text(appText("I saved them", activeAppLanguage)) } }
            )
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(appText(appText("Account", activeAppLanguage), appLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(appText("Sign out of this device. Your HangOwler account will not be deleted.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 13.sp)
                OutlinedButton(onClick = {
                    scope.launch {
                        busy = true
                        error = null
                        try {
                            val signedOut = api.logout()
                            if (signedOut.isSuccess) onSignedOut()
                            else error = localizedApiError(signedOut, activeAppLanguage).ifBlank { appText("Sign out failed. Please try again.", activeAppLanguage) }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            error = localizedExceptionError(failure, activeAppLanguage)
                                ?: appText("Check your connection and try again.", activeAppLanguage)
                        } finally {
                            busy = false
                        }
                    }
                }, enabled = !busy, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp)) {
                    Text(if (busy) appText(appText("Please wait…", activeAppLanguage), appLanguage) else appText(appText("Sign out", activeAppLanguage), appLanguage), color = LocalOwlPalette.current.primary)
                }
                error?.takeIf { !privacyLoading }?.let { Text(it, color = LocalOwlPalette.current.danger, fontSize = 12.sp) }
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(appText(appText("Update Center", activeAppLanguage), appLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            }
                    Surface(color = LocalOwlPalette.current.lilac, shape = CircleShape) {
                        Text("${appText("Version", activeAppLanguage)} $installedVersion", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = LocalOwlPalette.current.ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(appText(updateState, activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                updateRelease?.let { release ->
                    Text(appText("Version %s is available", activeAppLanguage).replace("%s", release.versionName), color = LocalOwlPalette.current.primary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    if (release.releaseNotes.isNotBlank()) Text(release.releaseNotes, color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                }
                if (updateChecking) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(appText("Checking for updates…", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                } else if (updateBusy) {
                    if (updatePhase == "download" && updateProgress > 0) {
                        LinearProgressIndicator(progress = updateProgress / 100f, modifier = Modifier.fillMaxWidth())
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Text(
                        when {
                            updatePhase == "verify" -> appText("Verifying the update's signature…", activeAppLanguage)
                            updatePhase == "install" -> appText("Opening Android's installer…", activeAppLanguage)
                            updateProgress == 0 -> appText("Preparing secure download…", activeAppLanguage)
                            else -> appText("Downloading: %s%", activeAppLanguage).replace("%s", updateProgress.toString())
                        },
                        color = LocalOwlPalette.current.muted, fontSize = 11.sp
                    )
                }
                updateError?.let { Text(appText(it, activeAppLanguage), color = LocalOwlPalette.current.danger, fontSize = 12.sp) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        enabled = !updateBusy && !updateChecking,
                        onClick = { scope.launch { runUpdateCheck() } },
                        modifier = Modifier.weight(1f)
                    ) { Text(appText(if (updateError != null && updateRelease == null) "Retry" else "Check for updates", activeAppLanguage)) }
                    if (updateRelease != null) {
                        Button(
                            enabled = !updateBusy && !updateChecking,
                            onClick = {
                                val release = updateRelease ?: return@Button
                                if (!OrionUpdateEngine.canInstallPackages(settingsContext)) {
                                    OrionUpdateEngine.requestInstallPermission(settingsContext)
                                    updateState = appText("Allow HangOwler to install updates, then tap Install again.", activeAppLanguage)
                                } else {
                                    scope.launch { runUpdateInstall(release) }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text(appText(if (updateError != null && updateRetryable) "Retry" else "Install", activeAppLanguage)) }
                    }
                }
                if (updateRelease != null && !updateBusy && !updateChecking) {
                    TextButton(onClick = {
                        updateRelease?.let { OrionPrefs.snooze(settingsContext, it) }
                        updateSnoozed = true
                    }) {
                        Text(appText(if (updateSnoozed) "Reminder snoozed for 24 hours" else "Remind me later", activeAppLanguage))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("Download network", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(
                        appText(if (updateWifiOnly) "Updates download on Wi-Fi only. Mobile data is not used." else "Updates can download over Wi-Fi or mobile data. Your carrier may charge for data.", activeAppLanguage),
                        color = LocalOwlPalette.current.muted,
                        fontSize = 11.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        HangOwlerFilterChip(
                            selected = updateWifiOnly,
                            onClick = {
                                updateWifiOnly = true
                                notificationPrefs.edit().putBoolean("update_wifi_only", true).apply()
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text(appText("Wi-Fi only", activeAppLanguage), fontSize = 11.sp) }
                        )
                        HangOwlerFilterChip(
                            selected = !updateWifiOnly,
                            onClick = {
                                updateWifiOnly = false
                                notificationPrefs.edit().putBoolean("update_wifi_only", false).apply()
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text(appText("Wi-Fi + mobile data", activeAppLanguage), fontSize = 11.sp) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(appText("Automatic update checks", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(appText("Look for new versions in the background and notify me.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                    }
                    Switch(checked = autoCheckUpdates, onCheckedChange = {
                        autoCheckUpdates = it
                        OrionPrefs.setAutoCheck(settingsContext, it)
                    })
                }
            }
        }

    }
}

@Composable
private fun ConversationList(
    result: ApiResult?, api: HangOwlerApi, openConversation: (String, String) -> Unit, onNewChat: () -> Unit,
    showArchived: Boolean, onShowArchivedChange: (Boolean) -> Unit
) {
    val list = result?.json?.optJSONArray("conversations")
    val scope = rememberCoroutineScope()
    var preferences by remember { mutableStateOf<Map<String, JSONObject>>(emptyMap()) }
    var preferencesLoaded by remember { mutableStateOf(false) }
    var preferenceError by remember { mutableStateOf<String?>(null) }
    var preferenceReload by remember { mutableIntStateOf(0) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var selectedFolder by remember { mutableStateOf<String?>(null) }
    var folderDialogConversation by remember { mutableStateOf<String?>(null) }
    var folderDraft by remember { mutableStateOf("") }
    LaunchedEffect(api, preferenceReload) {
        // Never render chats using an empty preference map: that briefly exposes
        // archived conversations in the main list after a cold app restart.
        preferencesLoaded = false
        preferenceError = null
        try {
            val loaded = api.conversationPreferences()
            if (loaded.isSuccess) {
                val prefs = loaded.json?.optJSONArray("prefs")
                preferences = if (prefs == null) emptyMap() else (0 until prefs.length()).mapNotNull { index ->
                    prefs.optJSONObject(index)?.let { it.optString("conversationId") to it }
                }.toMap()
                preferencesLoaded = true
            } else preferenceError = localizedApiError(loaded, activeAppLanguage)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            preferenceError = localizedExceptionError(failure, activeAppLanguage)
                ?: appText("Check your connection and try again.", activeAppLanguage)
        }
    }
    val conversations = remember(result?.raw) {
        if (list == null) emptyList() else (0 until list.length()).mapNotNull { index -> list.optJSONObject(index) }
    }
    val folders = remember(preferences) { preferences.values.mapNotNull { it.optString("folderName").takeUnless { name -> name.isBlank() || name == "null" } }.distinct().sorted() }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    // Switching between Chats and Archived (from the header menu) always starts from a clean view.
    LaunchedEffect(showArchived) {
        query = ""
        filter = "All"
        favoritesOnly = false
        selectedFolder = null
    }
    val visible = remember(conversations, query, filter, preferences, showArchived, favoritesOnly, selectedFolder) {
        conversations.filter { item ->
            val id = item.optString("id")
            val pref = preferences[id]
            val isGroup = item.optBoolean("is_group", false)
            val isArchived = pref?.optBoolean("archived") == true
            val matchesType = when (filter) {
                "Private" -> !isGroup
                "Groups" -> isGroup
                else -> true
            }
            val matchesFolder = selectedFolder == null || pref?.optString("folderName") == selectedFolder
            val searchable = listOf(item.optString("title"), item.optString("last_message"), item.optString("username")).joinToString(" ").lowercase()
            matchesType && (isArchived == showArchived) && (!favoritesOnly || pref?.optBoolean("isFavorite") == true) &&
                matchesFolder && (query.isBlank() || searchable.contains(query.trim().lowercase()))
        }
    }
    // Recent people: the latest private chats. Online dots use the same privacy-aware presence
    // endpoint as the conversation header, so nobody is shown online if they hide last seen.
    val recentPeople = remember(conversations, preferences) {
        conversations.filter { !it.optBoolean("is_group", false) && preferences[it.optString("id")]?.optBoolean("archived") != true }.take(8)
    }
    var onlineIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(api, recentPeople.joinToString { it.optString("id") }) {
        val found = mutableSetOf<String>()
        for (person in recentPeople) {
            val id = person.optString("id")
            val presence = try { api.conversationPresence(id) } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { null }
            val body = presence?.json
            if (presence?.isSuccess == true && body?.optBoolean("visible", false) == true && body.optBoolean("online", false)) found += id
        }
        onlineIds = found
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        preferenceError?.let { message ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(message, color = LocalOwlPalette.current.danger, fontSize = 12.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { preferenceReload++ }) {
                    Text(appText("Retry", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 12.sp)
                }
            }
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = appText("Search chats", activeAppLanguage), tint = LocalOwlPalette.current.muted) },
            placeholder = { Text(appText(if (showArchived) "Search archived chats" else "Search chats", activeAppLanguage), fontSize = 13.sp) },
            trailingIcon = { if (query.isNotBlank()) IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, contentDescription = appText("Clear", activeAppLanguage), tint = LocalOwlPalette.current.muted) } },
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = LocalOwlPalette.current.lilac, unfocusedContainerColor = LocalOwlPalette.current.lilac,
                focusedBorderColor = LocalOwlPalette.current.primary, unfocusedBorderColor = Color.Transparent
            )
        )
        if (!showArchived) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (if (showArchived) listOf("Archived") else listOf("All", "Private", "Groups", "Favorites")).forEach { option ->
                HangOwlerFilterChip(selected = if (option == "Favorites") favoritesOnly else filter == option,
                    onClick = { if (option == "Favorites") favoritesOnly = !favoritesOnly else { filter = option; if (option != "Archived") favoritesOnly = false } },
                    label = { Text(appText(option, activeAppLanguage), fontSize = 12.sp) }, shape = CircleShape)
            }
        }
        }
        if (!showArchived && folders.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HangOwlerFilterChip(selected = selectedFolder == null, onClick = { selectedFolder = null }, label = { Text(appText("All folders", activeAppLanguage), fontSize = 11.sp) }, shape = CircleShape)
                folders.forEach { folder ->
                    HangOwlerFilterChip(selected = selectedFolder == folder, onClick = { selectedFolder = if (selectedFolder == folder) null else folder },
                        label = { Text(folder, fontSize = 11.sp) }, shape = CircleShape)
                }
            }
        }
        if (showArchived) {
            Row(
                Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(appText("Archived chats", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("${visible.size} archived conversations", color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                }
                TextButton(onClick = {
                    onShowArchivedChange(false)
                    query = ""
                    filter = "All"
                    favoritesOnly = false
                    selectedFolder = null
                }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = LocalOwlPalette.current.primary)
                    Spacer(Modifier.width(4.dp))
                    Text(appText("Chats", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 12.sp)
                }
            }
        } else if (conversations.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(appText(if (favoritesOnly) "FAVORITES" else selectedFolder ?: "RECENT", activeAppLanguage),
                    color = LocalOwlPalette.current.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
                    modifier = Modifier.weight(1f).padding(start = 4.dp, bottom = 3.dp))
            }
        }
        if (!showArchived && query.isBlank() && filter == "All" && !favoritesOnly && selectedFolder == null && recentPeople.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                recentPeople.forEach { person ->
                    val personTitle = person.optString("title").ifBlank { "Conversation" }
                    Column(
                        modifier = Modifier.width(62.dp).clickable { openConversation(person.optString("id"), personTitle) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            Modifier.size(60.dp).border(2.dp, if (person.optInt("unread_count", 0) > 0) SignupViolet else LocalOwlPalette.current.line, CircleShape).padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) { ChatAvatar(personTitle, 50.dp, person.optString("id") in onlineIds, false) }
                        Text(personTitle, color = LocalOwlPalette.current.ink, fontSize = 11.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
            }
        }
        when {
            !preferencesLoaded -> Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (preferenceError == null) {
                    CircularProgressIndicator(color = LocalOwlPalette.current.primary)
                } else {
                    EmptyPanel(
                        appText("Couldn't load chat settings", activeAppLanguage),
                        appText("Check your connection and try again.", activeAppLanguage)
                    )
                    TextButton(onClick = { preferenceReload++ }) {
                        Text(appText("Retry", activeAppLanguage), color = LocalOwlPalette.current.primary)
                    }
                }
            }
            conversations.isEmpty() -> Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                EmptyPanel(
                    appText("It’s quiet in here", activeAppLanguage),
                    appText("Your conversations will show up here. Find someone in Contacts to start a chat.", activeAppLanguage)
                )
                Spacer(Modifier.height(14.dp))
                FilledTonalButton(onClick = onNewChat, shape = CircleShape) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(appText("Find people", activeAppLanguage), fontWeight = FontWeight.SemiBold)
                }
            }
            visible.isEmpty() -> Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                EmptyPanel(
                    appText(if (showArchived) "No archived chats" else "No chats match your search", activeAppLanguage),
                    appText(if (showArchived) "Your archived conversations will stay here until you bring them back to Chats." else "Try another name or switch the chat filter.", activeAppLanguage)
                )
                if (!showArchived) {
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = {
                        query = ""
                        filter = "All"
                        favoritesOnly = false
                        selectedFolder = null
                    }) { Text(appText("Clear filters", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                }
            }
            else -> LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(top = 2.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                items(visible, key = { it.optString("id") }) { item ->
                    val id = item.optString("id")
                    val pref = preferences[id]
                    val archived = pref?.optBoolean("archived") == true
                    val favorite = pref?.optBoolean("isFavorite") == true
                    val folder = pref?.optString("folderName")?.takeUnless { it.isBlank() || it == "null" }
                    ConversationRow(item, openConversation, archived, favorite, folder,
                        onArchive = {
                            scope.launch {
                                preferenceError = null
                                try {
                                    val saved = api.updateConversationPreferences(id, archived = !archived)
                                    if (saved.isSuccess) preferences = preferences + (id to ((preferences[id] ?: JSONObject()).put("conversationId", id).put("archived", !archived)))
                                    else preferenceError = localizedApiError(saved, activeAppLanguage)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (failure: Exception) {
                                    preferenceError = localizedExceptionError(failure, activeAppLanguage)
                                        ?: appText("Check your connection and try again.", activeAppLanguage)
                                }
                            }
                        },
                        onFavorite = {
                            scope.launch {
                                preferenceError = null
                                try {
                                    val saved = api.updateConversationPreferences(id, isFavorite = !favorite)
                                    if (saved.isSuccess) preferences = preferences + (id to ((preferences[id] ?: JSONObject()).put("conversationId", id).put("isFavorite", !favorite)))
                                    else preferenceError = localizedApiError(saved, activeAppLanguage)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (failure: Exception) {
                                    preferenceError = localizedExceptionError(failure, activeAppLanguage)
                                        ?: appText("Check your connection and try again.", activeAppLanguage)
                                }
                            }
                        },
                        onFolder = { folderDialogConversation = id; folderDraft = folder.orEmpty() },
                        modifier = Modifier.animateItem(),
                        online = id in onlineIds
                    )
                }
            }
        }
    }
    if (folderDialogConversation != null) {
        val id = folderDialogConversation!!
        AlertDialog(
            onDismissRequest = { folderDialogConversation = null },
            title = { Text(appText("Chat folder", activeAppLanguage)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = folderDraft, onValueChange = { folderDraft = it.take(32) }, singleLine = true,
                        label = { Text(appText("Folder name", activeAppLanguage)) },
                        placeholder = { Text(appText("e.g. Work, Family", activeAppLanguage)) })
                    if (preferences[id]?.optString("folderName")?.let { it.isNotBlank() && it != "null" } == true) {
                        TextButton(onClick = { folderDraft = "" }) { Text(appText("Remove folder", activeAppLanguage)) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        preferenceError = null
                        val name = folderDraft.trim()
                        try {
                            val saved = api.updateConversationPreferences(id, folderName = name.ifBlank { null }, clearFolder = name.isBlank())
                            if (saved.isSuccess) {
                                val updated = (preferences[id] ?: JSONObject()).put("conversationId", id)
                                if (name.isBlank()) updated.put("folderName", JSONObject.NULL) else updated.put("folderName", name)
                                preferences = preferences + (id to updated)
                                folderDialogConversation = null
                            } else preferenceError = localizedApiError(saved, activeAppLanguage)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            preferenceError = localizedExceptionError(failure, activeAppLanguage)
                                ?: appText("Check your connection and try again.", activeAppLanguage)
                        }
                    }
                }) { Text(appText("Save", activeAppLanguage)) }
            },
            dismissButton = { TextButton(onClick = { folderDialogConversation = null }) { Text(appText("Cancel", activeAppLanguage)) } }
        )
    }
}

private fun avatarTint(seed: String): Color {
    val colors = longArrayOf(0xFF6D4AFF, 0xFF2F9E8F, 0xFFE0703A, 0xFF3A7BD5, 0xFFC2477F, 0xFF7A8B2E)
    return Color(colors[(seed.hashCode() and 0x7fffffff) % colors.size])
}

/** Round avatar from the conversation title (no photos exist yet) with an optional online dot. */
@Composable
private fun ChatAvatar(title: String, size: Dp, online: Boolean, group: Boolean) {
    val tint = avatarTint(title)
    Box(Modifier.size(size)) {
        Box(Modifier.fillMaxSize().clip(CircleShape).background(tint.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
            if (group) Icon(Icons.Filled.Groups, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
            else Text(title.trim().take(1).uppercase().ifBlank { "?" }, color = tint, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.38f).sp)
        }
        if (online) {
            Box(
                Modifier.size(size * 0.28f).align(Alignment.BottomEnd)
                    .background(LocalOwlPalette.current.canvas, CircleShape).padding(2.dp).background(OwlGreen, CircleShape)
            )
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ConversationRow(
    item: JSONObject,
    openConversation: (String, String) -> Unit,
    archived: Boolean,
    favorite: Boolean,
    folder: String?,
    onArchive: () -> Unit,
    onFavorite: () -> Unit,
    onFolder: () -> Unit,
    modifier: Modifier = Modifier,
    online: Boolean = false
) {
    val title = item.optString("title").ifBlank { "Conversation" }
    val preview = item.optString("last_message").ifBlank { "No messages yet" }
    val isGroup = item.optBoolean("is_group", false)
    val unreadCount = item.optInt("unread_count", 0).coerceAtLeast(0)
    val updatedLabel = remember(item.optString("updated_at"), activeAppLanguage) {
        runCatching {
            val instant = java.time.Instant.parse(item.optString("updated_at"))
            val localDate = instant.atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            val locale = java.util.Locale.forLanguageTag(activeAppLanguage.code)
            if (localDate == java.time.LocalDate.now()) {
                java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT, locale).format(java.util.Date.from(instant))
            } else {
                java.text.DateFormat.getDateInstance(java.text.DateFormat.SHORT, locale).format(java.util.Date.from(instant))
            }
        }.getOrDefault("")
    }
    var actionsExpanded by remember { mutableStateOf(false) }
    // Quiet row: avatar, name, time, preview and unread badge. Favorite, folder and archive
    // live in a long-press menu instead of a ⋮ button on every row.
    Box(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth()
                .combinedClickable(onClick = { openConversation(item.optString("id"), title) }, onLongClick = { actionsExpanded = true })
                .padding(horizontal = 4.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChatAvatar(title, 52.dp, online && !isGroup, isGroup)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, color = LocalOwlPalette.current.ink, fontSize = 16.sp, fontWeight = if (unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                    if (favorite) Text("★", color = LocalOwlPalette.current.primary, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    if (updatedLabel.isNotBlank()) Text(updatedLabel, color = if (unreadCount > 0) SignupViolet else LocalOwlPalette.current.muted, fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(preview, color = LocalOwlPalette.current.muted, fontSize = 14.sp, maxLines = 1, modifier = Modifier.weight(1f))
                    if (unreadCount > 0) {
                        Surface(color = SignupViolet, shape = CircleShape) {
                            Text(if (unreadCount > 99) "99+" else unreadCount.toString(),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        DropdownMenu(expanded = actionsExpanded, onDismissRequest = { actionsExpanded = false }) {
            DropdownMenuItem(text = { Text(appText("Favorite", activeAppLanguage)) }, onClick = { actionsExpanded = false; onFavorite() })
            DropdownMenuItem(text = { Text(appText("Folder", activeAppLanguage)) }, onClick = { actionsExpanded = false; onFolder() })
            DropdownMenuItem(text = { Text(appText(if (archived) "Unarchive" else "Archive", activeAppLanguage)) }, onClick = { actionsExpanded = false; onArchive() })
        }
    }
}

@Composable
private fun DiscoverPanel(onOpenEvents: () -> Unit) {
    val context = LocalContext.current
    val palette = LocalOwlPalette.current
    Column(
        Modifier.fillMaxSize().background(palette.canvas).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(appText("Discover", activeAppLanguage), color = palette.ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(appText("Find real things to do and places to go.", activeAppLanguage), color = palette.muted, fontSize = 13.sp)
        }
        Surface(color = palette.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, palette.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(palette.lilac), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Event, contentDescription = null, tint = palette.primary, modifier = Modifier.size(27.dp))
                }
                Text(appText("Real events, not sample listings", activeAppLanguage), color = palette.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(appText("Explore upcoming events shared by HangOwler members. Book tickets in HangOwler when organisers publish availability. We never invent event listings or attendee counts.", activeAppLanguage), color = palette.muted, fontSize = 13.sp, lineHeight = 19.sp)
                Button(onClick = onOpenEvents, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = palette.primary)) {
                    Text(appText("Explore events in HangOwler", activeAppLanguage))
                }
            }
        }
        Surface(color = palette.surface, shape = RoundedCornerShape(22.dp), border = androidx.compose.foundation.BorderStroke(1.dp, palette.line)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(appText("Nearby places", activeAppLanguage), color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(appText("Verified venue listings and live check-ins are not connected yet. This section will stay honest rather than showing made-up places or fake live activity.", activeAppLanguage), color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

private fun JSONObject?.cleanString(key: String): String =
    this?.optString(key).orEmpty().takeIf { it != "null" }.orEmpty()

/** Maps an /api/events record onto the flat field names the Events screen already renders. */
private fun legacyEventShape(source: JSONObject): JSONObject {
    val organizer = source.optJSONObject("organizer")
    val ticket = source.optJSONObject("ticket")
    val location = source.optJSONObject("location")
    val origin = source.optJSONObject("source")
    val shaped = JSONObject()
        .put("id", source.cleanString("id"))
        .put("platform", true)
        .put("title", source.cleanString("title"))
        .put("description", source.cleanString("description"))
        .put("cover_image_url", source.cleanString("coverImageUrl"))
        .put("starts_at", source.cleanString("startsAt"))
        .put("ends_at", source.cleanString("endsAt"))
        .put("time_label", source.cleanString("timeLabel"))
        .put("venue", source.cleanString("venue"))
        .put("address", source.cleanString("address"))
        .put("city", source.cleanString("city"))
        .put("category", source.cleanString("category"))
        .put("organizer_name", organizer.cleanString("name"))
        .put("ticket_url", ticket.cleanString("url"))
        .put("organizer_url", organizer.cleanString("url"))
        .put("source_url", origin.cleanString("url"))
        .put("price_label", ticket.cleanString("priceLabel"))
        .put("status", source.cleanString("status"))
        .put("verification", source.cleanString("verification"))
        .put("source_name", origin.cleanString("name"))
    if (location != null && location.has("latitude") && location.has("longitude")) {
        shaped.put("latitude", location.optDouble("latitude")).put("longitude", location.optDouble("longitude"))
    }
    return shaped
}

private fun eventCategoryLabel(category: String): String = when (category.trim().lowercase()) {
    "music" -> "Music"
    "festival" -> "Festival"
    "concert" -> "Concert"
    "sports" -> "Sports"
    "beach_party" -> "Beach party"
    "social" -> "Social"
    "business" -> "Business"
    "cultural" -> "Cultural"
    "movies" -> "Movies"
    "arts" -> "Arts"
    "food" -> "Food"
    "", "other" -> "Community"
    else -> category.substringBefore(" & ")
}

/** Loads an HTTPS cover image off the main thread; shows nothing if it fails so the card keeps its icon. */
@Composable
private fun EventCoverImage(url: String, modifier: Modifier) {
    val bitmap by produceState<android.graphics.Bitmap?>(null, url) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (!url.startsWith("https://")) return@runCatching null
                val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                connection.inputStream.use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
        }
    }
    bitmap?.let { Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop) }
}

@Composable
private fun EventsPanel(api: HangOwlerApi) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalOwlPalette.current
    var result by remember { mutableStateOf<ApiResult?>(null) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var title by rememberSaveable { mutableStateOf("") }
    var venue by rememberSaveable { mutableStateOf("") }
    var startsAt by rememberSaveable { mutableStateOf("") }
    var ticketUrl by rememberSaveable { mutableStateOf("") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCity by rememberSaveable { mutableStateOf("All") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var selectedEvent by remember { mutableStateOf<JSONObject?>(null) }
    var showCheckout by rememberSaveable { mutableStateOf(false) }
    var ticketQuantity by rememberSaveable { mutableIntStateOf(1) }
    var selectedPaymentMethod by rememberSaveable { mutableStateOf("M-Pesa") }
    var ticketInventory by remember { mutableStateOf<JSONArray?>(null) }
    var ticketInventoryLoading by remember { mutableStateOf(false) }
    var selectedTicketTypeId by rememberSaveable { mutableStateOf("") }
    var selectedWhen by rememberSaveable { mutableStateOf("upcoming") }
    var showEventFilters by rememberSaveable { mutableStateOf(false) }
    var usingPlatform by remember { mutableStateOf(true) }

    suspend fun loadEvents() {
        loading = true
        error = null
        try {
            val platform = api.events(selectedWhen)
            if (platform.status == 404 || platform.status == 405) {
                // A server that predates the Events platform still serves the older listing; keep Events usable.
                usingPlatform = false
                result = api.discoveryEvents()
            } else {
                usingPlatform = true
                result = platform
            }
            if (result?.isSuccess != true) error = localizedApiError(result, activeAppLanguage)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            error = localizedExceptionError(failure, activeAppLanguage)
        } finally {
            loading = false
        }
    }
    LaunchedEffect(selectedWhen) { loadEvents() }
    LaunchedEffect(showCheckout, selectedEvent?.optString("id")) {
        val eventId = selectedEvent?.optString("id").orEmpty()
        if (showCheckout && eventId.isNotBlank() && selectedEvent?.optBoolean("platform", false) == true) {
            ticketInventoryLoading = true
            ticketInventory = null
            selectedTicketTypeId = ""
            try {
                val inventory = api.eventTicketTypes(eventId)
                if (inventory.isSuccess) {
                    ticketInventory = inventory.json?.optJSONArray("tickets") ?: JSONArray()
                    selectedTicketTypeId = ticketInventory?.optJSONObject(0)?.optString("id").orEmpty()
                } else {
                    ticketInventory = JSONArray()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                ticketInventory = JSONArray()
            } finally {
                ticketInventoryLoading = false
            }
        }
    }
    LaunchedEffect(selectedEvent?.optString("id")) {
        // Re-read the event so its status and details are current; a removed event is reported, not shown stale.
        val current = selectedEvent ?: return@LaunchedEffect
        if (!current.optBoolean("platform", false)) return@LaunchedEffect
        val currentId = current.optString("id")
        val fresh = runCatching { api.eventDetail(current.optString("id")) }.getOrNull() ?: return@LaunchedEffect
        if (fresh.isSuccess) {
            fresh.json?.optJSONObject("event")?.let { selectedEvent = legacyEventShape(it) }
        } else if (fresh.status == 404) {
            // A 404 from the detail lookup alone must not slam the sheet shut: the person just opened this event
            // from the list. Refresh the list and only close the sheet when the event has really left it. If the
            // refresh itself failed (offline, server error) keep showing the event they opened.
            loadEvents()
            val refreshed = result?.takeIf { it.isSuccess }?.json?.optJSONArray("events")
            val stillListed = refreshed == null ||
                (0 until refreshed.length()).any { refreshed.optJSONObject(it)?.optString("id") == currentId }
            if (!stillListed && selectedEvent?.optString("id") == currentId) {
                selectedEvent = null
                notice = appText("This event is no longer listed.", activeAppLanguage)
            }
        }
    }
    val events = remember(result?.raw, usingPlatform) {
        val array = result?.json?.optJSONArray("events")
        val raw = if (array == null) emptyList() else (0 until array.length()).mapNotNull { array.optJSONObject(it) }
        if (usingPlatform) raw.map { legacyEventShape(it) } else raw
    }
    val cities = remember(events) {
        listOf("All", "Zanzibar", "Dar es Salaam") + events.map { it.optString("city") }
            .filter { it.isNotBlank() && it !in setOf("Zanzibar", "Dar es Salaam", "Tanzania") }
            .distinct().sorted().let { other -> if (other.isEmpty()) emptyList() else listOf("Other Tanzania") }
    }
    val categories = listOf("All", "Music", "Festival", "Concert", "Sports", "Beach party", "Social", "Business", "Cultural", "Movies", "Arts", "Food")
    val visibleEvents = events.filter { event ->
        val titleAndVenue = (event.optString("title") + " " + event.optString("venue") + " " + event.optString("city")).lowercase()
        val matchesSearch = searchQuery.isBlank() || titleAndVenue.contains(searchQuery.trim().lowercase())
        val city = event.optString("city")
        val matchesCity = selectedCity == "All" ||
            (selectedCity == "Other Tanzania" && city !in setOf("Zanzibar", "Dar es Salaam", "Tanzania")) ||
            city.equals(selectedCity, ignoreCase = true)
        val category = event.optString("category").lowercase().replace("_", " ")
        val matchesCategory = selectedCategory == "All" || category.contains(selectedCategory.lowercase().take(5))
        matchesSearch && matchesCity && matchesCategory
    }
    fun openLink(link: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }
            .onFailure { error = appText("No browser is available to open this event link.", activeAppLanguage) }
    }
    fun dateLabel(event: JSONObject, includeTime: Boolean): String {
        val start = event.optString("starts_at")
        val parsed = runCatching {
            val patterns = listOf("yyyy-MM-dd'T'HH:mm:ss.SSSX", "yyyy-MM-dd'T'HH:mm:ssX")
            patterns.firstNotNullOfOrNull { pattern ->
                runCatching { java.text.SimpleDateFormat(pattern, java.util.Locale.US).parse(start) }.getOrNull()
            }
        }.getOrNull()
        val timeLabel = event.optString("time_label")
        val pattern = if (includeTime && timeLabel.isBlank()) "EEE, d MMM · h:mm a" else "EEE, d MMM yyyy"
        val date = parsed?.let { java.text.SimpleDateFormat(pattern, java.util.Locale.getDefault()).format(it) } ?: start
        return if (timeLabel.isNotBlank()) "$date · $timeLabel" else date
    }
    fun shareEvent(event: JSONObject) {
        val text = listOf(
            event.optString("title"), dateLabel(event, true),
            listOf(event.optString("venue"), event.optString("city")).filter { it.isNotBlank() }.joinToString(", "),
            event.optString("ticket_url")
        ).filter { it.isNotBlank() }.joinToString("\n")
        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
        runCatching { context.startActivity(Intent.createChooser(send, null)) }
    }
    fun openLink(url: String) {
        if (url.startsWith("https://")) runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
    fun openEventOnMap(event: JSONObject) {
        val venueQuery = listOf(event.optString("venue"), event.optString("city")).filter { it.isNotBlank() }.joinToString(" ")
        val geo = if (event.has("latitude") && event.has("longitude")) {
            "geo:" + event.optDouble("latitude") + "," + event.optDouble("longitude") + "?q=" + event.optDouble("latitude") + "," + event.optDouble("longitude") + "(" + Uri.encode(event.optString("title")) + ")"
        } else "geo:0,0?q=" + Uri.encode(venueQuery)
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(geo))) }
            .onFailure { openLink("https://www.openstreetmap.org/search?query=" + Uri.encode(venueQuery)) }
    }
    fun chooseEventDateTime() {
        val now = java.util.Calendar.getInstance()
        android.app.DatePickerDialog(context, { _, year, month, day ->
            val selectedDate = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.YEAR, year)
                set(java.util.Calendar.MONTH, month)
                set(java.util.Calendar.DAY_OF_MONTH, day)
            }
            android.app.TimePickerDialog(context, { _, hour, minute ->
                selectedDate.set(java.util.Calendar.HOUR_OF_DAY, hour)
                selectedDate.set(java.util.Calendar.MINUTE, minute)
                selectedDate.set(java.util.Calendar.SECOND, 0)
                selectedDate.set(java.util.Calendar.MILLISECOND, 0)
                startsAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", java.util.Locale.US).format(selectedDate.time)
            }, now.get(java.util.Calendar.HOUR_OF_DAY), now.get(java.util.Calendar.MINUTE), true).show()
        }, now.get(java.util.Calendar.YEAR), now.get(java.util.Calendar.MONTH), now.get(java.util.Calendar.DAY_OF_MONTH)).show()
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(11.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(appText("Events", activeAppLanguage), color = palette.ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text(appText("Real upcoming events shared by the community.", activeAppLanguage), color = palette.muted, fontSize = 12.sp)
                    Text(events.size.toString() + " · " + appText("Events", activeAppLanguage), color = palette.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = { scope.launch { loadEvents() } }, enabled = !loading) {
                    Icon(Icons.Filled.Refresh, contentDescription = appText("Refresh", activeAppLanguage), tint = palette.primary)
                }
            }
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text(appText("Search events, venues or cities", activeAppLanguage)) },
                shape = RoundedCornerShape(15.dp)
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("upcoming" to "Upcoming", "today" to "Today", "weekend" to "This weekend").forEach { (value, label) ->
                        OrionSelectCard(
                            title = appText(label, activeAppLanguage),
                            subtitle = "",
                            icon = Icons.Filled.Event,
                            modifier = Modifier.width(168.dp),
                            selected = selectedWhen == value,
                            onClick = { selectedWhen = value }
                        )
                    }
                }
                // City and category now live behind one Filters button, so the page is no longer three rows of chips.
                val activeFilterCount = (if (selectedCity != "All") 1 else 0) + (if (selectedCategory != "All") 1 else 0)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = activeFilterCount > 0,
                        onClick = { showEventFilters = true },
                        label = { Text(appText("Filters", activeAppLanguage) + if (activeFilterCount > 0) " · $activeFilterCount" else "") }
                    )
                    if (selectedCity != "All") FilterChip(selected = true, onClick = { selectedCity = "All" }, label = { Text(appText(selectedCity, activeAppLanguage) + "  ✕") })
                    if (selectedCategory != "All") FilterChip(selected = true, onClick = { selectedCategory = "All" }, label = { Text(appText(selectedCategory, activeAppLanguage) + "  ✕") })
                }
                if (showEventFilters) {
                    ModalBottomSheet(
                        onDismissRequest = { showEventFilters = false },
                        containerColor = palette.surface,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        dragHandle = { BottomSheetDefaults.DragHandle(color = palette.muted) }
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(appText("Filters", activeAppLanguage), color = palette.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(appText("Location", activeAppLanguage), color = palette.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                cities.forEach { city ->
                                    FilterChip(selected = selectedCity == city, onClick = { selectedCity = city }, label = { Text(appText(city, activeAppLanguage)) })
                                }
                            }
                            Text(appText("Category", activeAppLanguage), color = palette.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                categories.forEach { category ->
                                    FilterChip(selected = selectedCategory == category, onClick = { selectedCategory = category }, label = { Text(appText(category, activeAppLanguage)) })
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = { selectedCity = "All"; selectedCategory = "All" }, modifier = Modifier.weight(1f), shape = CircleShape) {
                                    Text(appText("Reset", activeAppLanguage))
                                }
                                Button(onClick = { showEventFilters = false }, modifier = Modifier.weight(1f), shape = CircleShape) {
                                    Text(appText("Done", activeAppLanguage))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (notice != null) item { Text(notice!!, color = Color(0xFF16865C), fontSize = 12.sp) }
        if (error != null) item {
            Surface(color = palette.surface, shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, palette.line)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(error!!, color = palette.danger, fontSize = 12.sp)
                    TextButton(onClick = { scope.launch { loadEvents() } }) { Text(appText("Try again", activeAppLanguage)) }
                }
            }
        }
        if (loading) item {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = palette.primary) }
        }
        if (!loading && visibleEvents.isEmpty() && error == null) item {
            Surface(color = palette.surface, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, palette.line)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(Icons.Filled.Event, contentDescription = null, tint = palette.primary, modifier = Modifier.size(30.dp))
                    Text(appText("No matching events", activeAppLanguage), color = palette.ink, fontWeight = FontWeight.Bold)
                    Text(appText("Try another city, category or search.", activeAppLanguage), color = palette.muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }
        items(visibleEvents, key = { it.optString("id") }) { event ->
            val eventTitle = event.optString("title").ifBlank { appText("Untitled event", activeAppLanguage) }
            val eventVenue = event.optString("venue")
            val city = event.optString("city").ifBlank { "Tanzania" }
            val category = event.optString("category").ifBlank { "Community" }
            val price = event.optString("price_label").ifBlank { appText("Confirm with organiser", activeAppLanguage) }
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { selectedEvent = event },
                color = palette.surface,
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.line)
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(palette.lilac), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Event, contentDescription = null, tint = palette.primary, modifier = Modifier.size(23.dp))
                        if (event.optString("cover_image_url").isNotBlank()) EventCoverImage(event.optString("cover_image_url"), Modifier.matchParentSize())
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(eventTitle, color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("$eventVenue · $city", color = palette.muted, fontSize = 12.sp)
                        Text(dateLabel(event, true), color = palette.muted, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(appText(eventCategoryLabel(category), activeAppLanguage), color = palette.primary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(3.dp))
                            Text(price, color = palette.muted, fontSize = 10.sp, maxLines = 2)
                        }
                        if (event.optBoolean("platform", false)) {
                            val eventStatus = event.optString("status")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                when (event.optString("verification")) {
                                    "verified" -> Text(appText("Verified", activeAppLanguage), color = Color(0xFF16865C), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    "source_listed" -> Text(appText("Source listed", activeAppLanguage), color = palette.primary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                    else -> Text(appText("Unverified", activeAppLanguage), color = palette.muted, fontSize = 10.sp)
                                }
                                if (eventStatus == "cancelled") Text(appText("Cancelled", activeAppLanguage), color = palette.danger, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                if (eventStatus == "postponed") Text(appText("Postponed", activeAppLanguage), color = palette.danger, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = palette.muted)
                }
            }
        }
        item {
            Surface(color = palette.surface, shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, palette.line)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(appText("Share an event", activeAppLanguage), color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(appText("Add an event from an organiser or public event page.", activeAppLanguage), color = palette.muted, fontSize = 11.sp)
                        }
                        TextButton(onClick = { showForm = !showForm }) {
                            Text(appText(if (showForm) "Close" else "Add", activeAppLanguage), color = palette.primary)
                        }
                    }
                    if (showForm) {
                        OutlinedTextField(title, { title = it; error = null }, Modifier.fillMaxWidth(), label = { Text(appText("Event name", activeAppLanguage)) }, singleLine = true)
                        OutlinedTextField(venue, { venue = it; error = null }, Modifier.fillMaxWidth(), label = { Text(appText("Venue / location", activeAppLanguage)) }, singleLine = true)
                        OutlinedButton(onClick = { chooseEventDateTime() }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (startsAt.isBlank()) appText("Choose date and time", activeAppLanguage) else startsAt)
                        }
                        OutlinedTextField(ticketUrl, { ticketUrl = it; error = null }, Modifier.fillMaxWidth(), label = { Text(appText("Event or organiser link", activeAppLanguage)) }, singleLine = true)
                        if (error != null) Text(error!!, color = palette.danger, fontSize = 12.sp)
                        Button(
                            onClick = {
                                scope.launch {
                                    busy = true
                                    error = null
                                    notice = null
                                    try {
                                        val saved = if (usingPlatform) api.submitEvent(title, venue, startsAt, ticketUrl) else api.shareDiscoveryEvent(title, venue, startsAt, ticketUrl)
                                        if (!saved.isSuccess) {
                                            error = localizedApiError(saved, activeAppLanguage)
                                        } else {
                                            title = ""; venue = ""; startsAt = ""; ticketUrl = ""
                                            showForm = false
                                            notice = appText("Event shared with HangOwler.", activeAppLanguage)
                                            loadEvents()
                                        }
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (failure: Exception) {
                                        error = localizedExceptionError(failure, activeAppLanguage)
                                    } finally {
                                        busy = false
                                    }
                                }
                            },
                            enabled = !busy && title.trim().length >= 3 && venue.trim().length >= 2 && startsAt.isNotBlank() && (ticketUrl.isBlank() && usingPlatform || ticketUrl.trim().startsWith("https://")),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                        ) { Text(appText(if (busy) "Sharing event…" else "Share event", activeAppLanguage)) }
                        Text(appText("Use a public HTTPS event or organiser page. Check event details with the organiser before travelling.", activeAppLanguage), color = palette.muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
    selectedEvent?.let { event ->
        Dialog(onDismissRequest = { selectedEvent = null }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = palette.surface,
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.line)
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(appText("EVENT DETAILS", activeAppLanguage), modifier = Modifier.weight(1f), color = palette.primary, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        IconButton(onClick = { selectedEvent = null }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = appText("Close", activeAppLanguage), tint = palette.muted)
                        }
                    }
                    if (event.optString("cover_image_url").isNotBlank()) {
                        Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)).background(palette.lilac)) {
                            EventCoverImage(event.optString("cover_image_url"), Modifier.fillMaxSize())
                        }
                    }
                    Text(event.optString("title").ifBlank { appText("Untitled event", activeAppLanguage) }, color = palette.ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                        Text(listOf(event.optString("venue"), event.optString("city")).filter { it.isNotBlank() }.joinToString(" · "), color = palette.muted, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Event, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                        Text(dateLabel(event, true), color = palette.muted, fontSize = 13.sp)
                    }
                    Text(appText(eventCategoryLabel(event.optString("category")), activeAppLanguage), color = palette.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    if (event.optBoolean("platform", false)) {
                        val eventStatus = event.optString("status")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            when (event.optString("verification")) {
                                "verified" -> Text(appText("Verified", activeAppLanguage), color = Color(0xFF16865C), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                "source_listed" -> Text(appText("Source listed", activeAppLanguage), color = palette.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                else -> Text(appText("Unverified", activeAppLanguage), color = palette.muted, fontSize = 12.sp)
                            }
                            if (eventStatus == "cancelled") Text(appText("Cancelled", activeAppLanguage), color = palette.danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            if (eventStatus == "postponed") Text(appText("Postponed", activeAppLanguage), color = palette.danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (event.optString("verification") != "verified") {
                            val confirmationNote = if (event.optString("verification") == "source_listed")
                                "Listed by a public source; organiser confirmation is pending."
                            else "Not confirmed by the organiser yet. Check details before you travel."
                            Text(appText(confirmationNote, activeAppLanguage), color = palette.muted, fontSize = 11.sp)
                        }
                    }
                    if (event.optString("description").isNotBlank()) {
                        Text(appText("About this event", activeAppLanguage), color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(event.optString("description"), color = palette.muted, fontSize = 13.sp, maxLines = 12)
                    }
                    if (event.optString("organizer_name").isNotBlank()) {
                        Text(appText("Organiser", activeAppLanguage) + ": " + event.optString("organizer_name"), color = palette.muted, fontSize = 12.sp)
                    }
                    Text(event.optString("price_label").ifBlank { appText("Confirm with organiser", activeAppLanguage) }, color = palette.ink, fontSize = 13.sp)
                    if (event.optString("source_name").isNotBlank()) {
                        Text(appText("Listing source: ", activeAppLanguage) + event.optString("source_name"), color = palette.muted, fontSize = 10.sp)
                    }
                    Button(
                        onClick = {
                            ticketQuantity = 1
                            selectedPaymentMethod = "M-Pesa"
                            showCheckout = true
                        },
                        enabled = event.optString("status") !in setOf("cancelled", "removed", "completed"),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                    ) { Text(appText("Book tickets", activeAppLanguage)) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { openEventOnMap(event) }, modifier = Modifier.weight(1f)) { Text(appText("Open in maps", activeAppLanguage)) }
                        OutlinedButton(onClick = { shareEvent(event) }, modifier = Modifier.weight(1f)) { Text(appText("Share", activeAppLanguage)) }
                    }
                    TextButton(onClick = { selectedEvent = null }, modifier = Modifier.fillMaxWidth()) {
                        Text(appText("Close", activeAppLanguage), color = palette.muted)
                    }
                }
            }
        }
    }
    if (showCheckout) {
        val checkoutEvent = selectedEvent
        if (checkoutEvent != null) {
            Dialog(onDismissRequest = { showCheckout = false }) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = palette.surface,
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.line)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                appText("CHECKOUT", activeAppLanguage),
                                modifier = Modifier.weight(1f),
                                color = palette.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            IconButton(onClick = { showCheckout = false }) {
                                Icon(Icons.Filled.Close, contentDescription = appText("Close", activeAppLanguage), tint = palette.muted)
                            }
                        }
                        Text(
                            checkoutEvent.optString("title").ifBlank { appText("Untitled event", activeAppLanguage) },
                            color = palette.ink,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            listOf(checkoutEvent.optString("venue"), checkoutEvent.optString("city"), dateLabel(checkoutEvent, true))
                                .filter { it.isNotBlank() }.joinToString(" · "),
                            color = palette.muted,
                            fontSize = 11.sp
                        )
                        Divider(color = palette.line)
                        Text(appText("Tickets", activeAppLanguage), color = palette.ink, fontWeight = FontWeight.SemiBold)
                        when {
                            ticketInventoryLoading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.primary)
                                Text(appText("Checking ticket availability…", activeAppLanguage), color = palette.muted, fontSize = 11.sp)
                            }
                            ticketInventory == null || ticketInventory?.length() == 0 -> Text(
                                appText("The organiser has not published ticket types and availability for this event yet. You can review the event, but booking is not open.", activeAppLanguage),
                                color = palette.muted,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                            else -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val tickets = ticketInventory!!
                                    (0 until tickets.length()).forEach { index ->
                                        val ticket = tickets.optJSONObject(index) ?: JSONObject()
                                        val ticketId = ticket.optString("id")
                                        val remaining = ticket.optInt("quantity_remaining")
                                        val available = ticket.optBoolean("available")
                                        Surface(
                                            modifier = Modifier.fillMaxWidth().clickable(enabled = available) {
                                                selectedTicketTypeId = ticketId
                                                ticketQuantity = 1
                                            },
                                            color = if (selectedTicketTypeId == ticketId) palette.lilac else palette.canvas,
                                            shape = RoundedCornerShape(13.dp),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedTicketTypeId == ticketId) palette.primary else palette.line)
                                        ) {
                                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(ticket.optString("name"), modifier = Modifier.weight(1f), color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                    Text(ticket.optString("currency") + " " + ticket.optLong("unit_amount"), color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                                if (ticket.optString("description").isNotBlank()) Text(ticket.optString("description"), color = palette.muted, fontSize = 10.sp)
                                                Text(if (available) "$remaining " + appText("tickets remaining", activeAppLanguage) else appText("Not available", activeAppLanguage), color = if (available) palette.primary else palette.danger, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(appText("Quantity", activeAppLanguage), modifier = Modifier.weight(1f), color = palette.ink, fontSize = 12.sp)
                                    OutlinedButton(onClick = { if (ticketQuantity > 1) ticketQuantity-- }, enabled = ticketQuantity > 1, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) { Icon(Icons.Filled.Remove, contentDescription = appText("Decrease ticket quantity", activeAppLanguage)) }
                                    Text(ticketQuantity.toString(), modifier = Modifier.padding(horizontal = 14.dp), color = palette.ink, fontWeight = FontWeight.Bold)
                                    OutlinedButton(onClick = { if (ticketQuantity < 10) ticketQuantity++ }, enabled = ticketQuantity < 10, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) { Icon(Icons.Filled.Add, contentDescription = appText("Increase ticket quantity", activeAppLanguage)) }
                                }
                            }
                        }
                        val hasInventory = !ticketInventoryLoading && (ticketInventory?.length() ?: 0) > 0
                        if (hasInventory) {
                            Divider(color = palette.line)
                            Text(appText("Payment method", activeAppLanguage), color = palette.ink, fontWeight = FontWeight.SemiBold)
                            listOf("M-Pesa", "Airtel Money", "Tigo Pesa").forEach { method ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth().clickable { selectedPaymentMethod = method },
                                    color = if (selectedPaymentMethod == method) palette.lilac else palette.canvas,
                                    shape = RoundedCornerShape(13.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selectedPaymentMethod == method) palette.primary else palette.line
                                    )
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(method, modifier = Modifier.weight(1f), color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        if (selectedPaymentMethod == method) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = palette.primary)
                                        }
                                    }
                                }
                            }
                            Surface(
                                color = palette.canvas,
                                shape = RoundedCornerShape(13.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, palette.line)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(appText("Payments are not connected yet", activeAppLanguage), color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        appText("HangOwler has not been given verified merchant credentials or ticket inventory for this event. No money will be requested or charged.", activeAppLanguage),
                                        color = palette.muted,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primary,
                                    disabledContainerColor = palette.line,
                                    disabledContentColor = palette.muted
                                )
                            ) { Text(appText("Payments not available yet", activeAppLanguage)) }
                        } else if (!ticketInventoryLoading) {
                            val ticketLink = checkoutEvent.optString("ticket_url")
                            val organizerLink = checkoutEvent.optString("organizer_url")
                            val sourceLink = checkoutEvent.optString("source_url")
                            val mainLink = listOf(ticketLink, organizerLink, sourceLink).firstOrNull { it.startsWith("https://") }.orEmpty()
                            Divider(color = palette.line)
                            if (mainLink.isNotBlank()) {
                                Text(appText("Tickets are sold by the organiser. HangOwler opens their page so you buy directly from them.", activeAppLanguage), color = palette.muted, fontSize = 12.sp, lineHeight = 17.sp)
                                Button(
                                    onClick = { openLink(mainLink) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                                ) { Text(appText("Get tickets from the organiser", activeAppLanguage), fontWeight = FontWeight.SemiBold) }
                                if (organizerLink.startsWith("https://") && organizerLink != mainLink) {
                                    OutlinedButton(onClick = { openLink(organizerLink) }, modifier = Modifier.fillMaxWidth(), shape = CircleShape) { Text(appText("Visit organiser page", activeAppLanguage)) }
                                }
                                if (sourceLink.startsWith("https://") && sourceLink != mainLink) {
                                    OutlinedButton(onClick = { openLink(sourceLink) }, modifier = Modifier.fillMaxWidth(), shape = CircleShape) { Text(appText("View original listing", activeAppLanguage)) }
                                }
                            } else {
                                Text(appText("The organiser hasn’t shared a ticket link yet. Confirm the details with them before you go.", activeAppLanguage), color = palette.muted, fontSize = 12.sp, lineHeight = 17.sp)
                            }
                        }
                        TextButton(onClick = { showCheckout = false }, modifier = Modifier.fillMaxWidth()) {
                            Text(appText("Back to event", activeAppLanguage), color = palette.muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePanel(account: ApiResult?, refresh: () -> Unit, loading: Boolean, api: HangOwlerApi, chats: ApiResult? = null, openSettings: () -> Unit = {}) {
    // Profile is a first-class entry point, so handle the same authentication and username
    // gates as Chats and Calls instead of showing a generic "H" error state.
    if (account?.isUnauthorized == true) {
        NativeAuthPanel(api, refresh)
        return
    }
    if (account?.usernameRequired == true) {
        UsernameSetupPanel(api, refresh)
        return
    }
    if (account != null && !account.isSuccess) {
        ErrorPanel(appText("Profile unavailable", activeAppLanguage), localizedApiError(account, activeAppLanguage), refresh)
        return
    }
    val user = account?.json?.optJSONObject("user")
    if (user == null) {
        if (account == null && loading) LoadingPanel(appText("Loading your profile", activeAppLanguage), appText("Fetching your account details…", activeAppLanguage))
        else ErrorPanel(appText("Profile unavailable", activeAppLanguage), appText("Something went wrong. Please try again.", activeAppLanguage), refresh)
        return
    }
    var displayName by remember(user.toString()) { mutableStateOf(user.optString("displayName").ifBlank { user.optString("username").ifBlank { appText("HangOwler member", activeAppLanguage) } }) }
    var bio by remember(user.toString()) { mutableStateOf(user.optString("bio")) }
    var status by remember(user.toString()) { mutableStateOf(user.optString("status", "Online").ifBlank { "Online" }) }
    var profileVisibility by remember(user.toString()) {
        mutableStateOf(user.optString("profileVisibility", "public").ifBlank { "public" })
    }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val statuses = listOf("Online", "Busy", "Idle")
    val statusColor = when (status.lowercase()) {
        "busy" -> Color(0xFFD94F52)
        "idle" -> Color(0xFF92909B)
        else -> OwlGreen
    }

    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val convList = chats?.json?.optJSONArray("conversations")
        val convs = if (convList == null) emptyList() else (0 until convList.length()).mapNotNull { convList.optJSONObject(it) }
        val groupCount = convs.count { it.optBoolean("is_group", false) }
        val privateCount = convs.size - groupCount
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(SignupViolet, Color(0xFF4B2FCF))))
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(84.dp).border(3.dp, Color.White.copy(alpha = 0.9f), CircleShape).padding(4.dp).clip(CircleShape)) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_art),
                        contentDescription = appText("HangOwler profile avatar", activeAppLanguage),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Text(displayName.ifBlank { appText("HangOwler member", activeAppLanguage) }, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("@${user.optString("username", "username-pending")}", color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                    Text(appText(status, activeAppLanguage), color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                }
                if (bio.isNotBlank()) Text(bio, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 3)
                if (convs.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf(privateCount to "Chats", groupCount to "Groups").forEach { (count, label) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(count.toString(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text(appText(label, activeAppLanguage), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        Surface(
            onClick = openSettings,
            color = LocalOwlPalette.current.surface,
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = null, tint = SignupViolet)
                Text(appText("Settings", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null, tint = LocalOwlPalette.current.muted)
            }
        }
        Surface(color = LocalOwlPalette.current.surface, shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(appText("Your details", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = displayName, onValueChange = { displayName = it.take(40); notice = null; error = null },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(appText("Display name", activeAppLanguage)) },
                    supportingText = { Text("${displayName.length}/40", color = LocalOwlPalette.current.muted) },
                    shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = bio, onValueChange = { bio = it.take(160); notice = null; error = null },
                    modifier = Modifier.fillMaxWidth(), label = { Text(appText("About you", activeAppLanguage)) }, minLines = 2, maxLines = 4,
                    supportingText = { Text("${bio.length}/160", color = LocalOwlPalette.current.muted) },
                    shape = RoundedCornerShape(14.dp))
                Text(appText("Profile visibility", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("public", "private").forEach { visibility ->
                        HangOwlerFilterChip(
                            selected = profileVisibility == visibility,
                            onClick = { profileVisibility = visibility; notice = null; error = null },
                            label = { Text(appText(if (visibility == "public") "Public" else "Private", activeAppLanguage), fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape
                        )
                    }
                }
                Text(appText("Presence", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                    statuses.forEach { option ->
                        val selected = status.equals(option, ignoreCase = true)
                        val color = when (option) {
                            "Busy" -> Color(0xFFD94F52)
                            "Idle" -> Color(0xFF92909B)
                            else -> OwlGreen
                        }
                        Surface(
                            onClick = { status = option; notice = null; error = null },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).animateContentSize(),
                            color = if (selected) color.copy(alpha = 0.12f) else LocalOwlPalette.current.canvas,
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) color else LocalOwlPalette.current.line)
                        ) {
                            Row(Modifier.padding(horizontal = 6.dp, vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(color))
                                Spacer(Modifier.width(5.dp))
                                Text(appText(option, activeAppLanguage), color = if (selected) color else LocalOwlPalette.current.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Button(onClick = {
                    scope.launch {
                        saving = true; error = null; notice = null
                        try {
                            val saved = api.updateProfile(displayName.trim(), bio.trim(), profileVisibility, status)
                            if (saved.isSuccess) {
                                notice = appText("Profile saved.", activeAppLanguage)
                                refresh()
                            } else error = localizedApiError(saved, activeAppLanguage)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            error = localizedExceptionError(failure, activeAppLanguage)
                                ?: appText("Check your connection and try again.", activeAppLanguage)
                        } finally {
                            saving = false
                        }
                    }
                }, enabled = !saving && displayName.trim().isNotEmpty() && displayName.trim().length <= 40,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = CircleShape) {
                    Text(if (saving) appText("Saving…", activeAppLanguage) else appText("Save changes", activeAppLanguage), fontWeight = FontWeight.SemiBold)
                }
                error?.let { Text(it, color = LocalOwlPalette.current.danger, fontSize = 12.sp) }
                notice?.let { Text(it, color = OwlGreen, fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun UsernameSetupPanel(api: HangOwlerApi, refresh: () -> Unit) {
    val setupContext = LocalContext.current
    val setupPreferences = remember(setupContext) { setupContext.getSharedPreferences(AUTH_PREFERENCES, android.content.Context.MODE_PRIVATE) }
    var username by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    // A handle that was taken while the person verified their email arrives here with an explanation;
    // the account already exists, so they only pick another handle instead of restarting signup.
    var error by remember { mutableStateOf(setupPreferences.getString(PENDING_USERNAME_ERROR_KEY, null)) }
    LaunchedEffect(Unit) {
        setupPreferences.edit().remove(PENDING_USERNAME_ERROR_KEY).remove(PENDING_USERNAME_KEY).remove(PENDING_EMAIL_KEY).apply()
    }
    val usernameCheck = rememberUsernameCheck(api, username)
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(color = LocalOwlPalette.current.deepPurple, shape = RoundedCornerShape(26.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    Modifier.size(52.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("@", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(appText("Choose your username", activeAppLanguage), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Surface(
            color = LocalOwlPalette.current.surface,
            shape = RoundedCornerShape(26.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Text(
                    appText("Your username is required before you can use HangOwler. Use 3–24 letters, numbers or underscores. Your email stays private.",
                        activeAppLanguage),
                    color = LocalOwlPalette.current.muted, fontSize = 13.sp, lineHeight = 19.sp
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.trim().removePrefix("@").take(24); error = null },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(appText("Your username", activeAppLanguage)) },
                    leadingIcon = { Text("@", color = LocalOwlPalette.current.primary, fontWeight = FontWeight.Bold) },
                    supportingText = {
                        if (usernameCheck.state == UsernameCheckState.Idle) {
                            Text(
                                appText("3–24 letters, numbers or underscores", activeAppLanguage),
                                color = LocalOwlPalette.current.muted
                            )
                        } else UsernameStatusLine(usernameCheck)
                    },
                    isError = usernameCheck.state == UsernameCheckState.Taken || usernameCheck.state == UsernameCheckState.Reserved || usernameCheck.state == UsernameCheckState.Invalid,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SignupViolet, focusedLabelColor = SignupViolet, cursorColor = SignupViolet),
                    shape = RoundedCornerShape(17.dp)
                )
                error?.let { Text(it, color = LocalOwlPalette.current.danger, fontSize = 12.sp) }
                Button(
                    onClick = {
                        scope.launch {
                            saving = true
                            error = null
                            try {
                                val result = api.setUsername(username.trim())
                                if (result.isSuccess) refresh()
                                else error = usernameSaveError(result, false, activeAppLanguage)
                            } catch (failure: Exception) {
                                error = localizedExceptionError(failure, activeAppLanguage)
                                    ?: appText("Username setup failed. Check your connection and try again.", activeAppLanguage)
                            } finally { saving = false }
                        }
                    },
                    enabled = !saving && SignupRules.isUsernameFormatValid(username) &&
                        usernameCheck.state != UsernameCheckState.Taken && usernameCheck.state != UsernameCheckState.Reserved &&
                        usernameCheck.state != UsernameCheckState.Invalid && usernameCheck.state != UsernameCheckState.Checking,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SignupViolet, contentColor = Color.White,
                        disabledContainerColor = SignupViolet.copy(alpha = 0.38f), disabledContentColor = Color.White.copy(alpha = 0.85f))
                ) {
                    Text(if (saving) appText("Saving…", activeAppLanguage) else appText("Continue", activeAppLanguage))
                }
            }
        }
    }
}

/** First screen while the account loads: the owl, a short message and a spinner, instead of a mostly empty card. */
@Composable
private fun StartupSplash(title: String, body: String) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 32.dp).padding(top = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_art),
            contentDescription = appText("HangOwler owl", activeAppLanguage),
            modifier = Modifier.size(112.dp).clip(RoundedCornerShape(30.dp)),
            contentScale = ContentScale.Fit
        )
        Text(title, color = LocalOwlPalette.current.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(body, color = LocalOwlPalette.current.muted, fontSize = 14.sp, textAlign = TextAlign.Center)
        CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp, color = LocalOwlPalette.current.primary)
    }
}

@Composable
private fun LoadingPanel(title: String, body: String) {
    StatePanel(title, body, loading = true)
}

@Composable
private fun EmptyPanel(title: String, body: String) {
    StatePanel(title, body)
}

@Composable
private fun ErrorPanel(title: String, body: String, retry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StatePanel(title, body, error = true)
        OutlinedButton(onClick = retry, modifier = Modifier.align(Alignment.End), shape = RoundedCornerShape(14.dp)) {
            Text(appText("Try again", activeAppLanguage), color = LocalOwlPalette.current.primary)
        }
    }
}

@Composable
private fun StatePanel(title: String, body: String, loading: Boolean = false, error: Boolean = false) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
        color = LocalOwlPalette.current.surface,
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)
    ) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(58.dp).clip(RoundedCornerShape(19.dp))
                    .background(if (error) LocalOwlPalette.current.danger.copy(alpha = 0.10f) else LocalOwlPalette.current.lilac),
                contentAlignment = Alignment.Center
            ) {
                when {
                    loading -> CircularProgressIndicator(
                        modifier = Modifier.size(25.dp),
                        strokeWidth = 2.5.dp,
                        color = LocalOwlPalette.current.primary
                    )
                    error -> {
                        val errorColor = LocalOwlPalette.current.danger
                        Canvas(Modifier.size(28.dp)) {
                            val centerX = size.width / 2f
                            drawLine(
                                color = errorColor,
                                start = Offset(centerX, size.height * 0.20f),
                                end = Offset(centerX, size.height * 0.62f),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = errorColor,
                                radius = 2.dp.toPx(),
                                center = Offset(centerX, size.height * 0.82f)
                            )
                        }
                    }
                    else -> Image(
                        painter = painterResource(id = R.drawable.ic_launcher_art),
                        contentDescription = appText("HangOwler owl", activeAppLanguage),
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            Spacer(Modifier.height(15.dp))
            Text(
                title,
                color = LocalOwlPalette.current.ink,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(7.dp))
            Text(
                body,
                color = LocalOwlPalette.current.muted,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}


@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ConversationDetail(
    conversationId: String,
    title: String,
    currentUserId: String,
    api: HangOwlerApi,
    callEngine: NativeCallEngine,
    onBack: () -> Unit
) {
    var isGroup by remember(conversationId) { mutableStateOf(false) }
    var peerPresence by remember(conversationId) { mutableStateOf<ApiResult?>(null) }
    var groupMembersResult by remember { mutableStateOf<ApiResult?>(null) }
    var showGroupMembers by remember { mutableStateOf(false) }
    var showPeerProfile by remember(conversationId) { mutableStateOf(false) }
    var groupInviteUsername by remember { mutableStateOf("") }
    var invitingGroupMember by remember { mutableStateOf(false) }
    var showGroupReport by remember { mutableStateOf(false) }
    var showLeaveGroup by remember { mutableStateOf(false) }
    var leavingGroup by remember { mutableStateOf(false) }
    var groupReportReason by remember { mutableStateOf("") }
    var result by remember(conversationId) { mutableStateOf<ApiResult?>(null) }
    var messageSearch by remember(conversationId) { mutableStateOf("") }
    var showPinnedOnly by remember(conversationId) { mutableStateOf(false) }
    val context = LocalContext.current
    val draftPreferences = remember(context) {
        context.getSharedPreferences("hangowler_message_drafts", android.content.Context.MODE_PRIVATE)
    }
    var draft by remember(conversationId) {
        mutableStateOf(draftPreferences.getString(conversationId, "").orEmpty())
    }
    var sending by remember { mutableStateOf(false) }
    var sendError by remember { mutableStateOf<String?>(null) }
    var attachmentName by remember(conversationId) {
        mutableStateOf(draftPreferences.getString("attachment_upload_name_$conversationId", null))
    }
    var attachmentDataUrl by remember { mutableStateOf<String?>(null) }
    var attachmentUri by remember(conversationId) {
        mutableStateOf(draftPreferences.getString("attachment_upload_uri_$conversationId", null)?.let { Uri.parse(it) })
    }
    var attachmentProgress by remember { mutableFloatStateOf(0f) }
    var sendJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var pendingAttachmentSave by remember { mutableStateOf<Pair<String, String>?>(null) }
    var recordingVoice by remember { mutableStateOf(false) }
    var voiceRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var voiceRecordingFile by remember { mutableStateOf<File?>(null) }
    var playingVoiceId by remember { mutableStateOf<String?>(null) }
    var voicePlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var replyToMessageId by remember { mutableStateOf<String?>(null) }
    var replyToText by remember { mutableStateOf<String?>(null) }
    var selectedMessage by remember { mutableStateOf<JSONObject?>(null) }
    var showForwardDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var scheduleAtDraft by remember { mutableStateOf(java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date(System.currentTimeMillis() + 5 * 60 * 1000))) }
    var schedulingMessage by remember { mutableStateOf(false) }
    var scheduleError by remember { mutableStateOf<String?>(null) }
    var showScheduledList by remember { mutableStateOf(false) }
    var scheduledRows by remember { mutableStateOf<org.json.JSONArray?>(null) }
    var showPollDialog by remember { mutableStateOf(false) }
    var showCreatePollDialog by remember { mutableStateOf(false) }
    var pollRows by remember { mutableStateOf<org.json.JSONArray?>(null) }
    var pollQuestion by remember { mutableStateOf("") }
    var pollOptions by remember { mutableStateOf(listOf("", "")) }
    var pollIsQuiz by remember { mutableStateOf(false) }
    var pollCorrectIndex by remember { mutableIntStateOf(0) }
    var pollExplanation by remember { mutableStateOf("") }
    var pollBusy by remember { mutableStateOf(false) }
    var pollError by remember { mutableStateOf<String?>(null) }
    var forwardTargets by remember { mutableStateOf<org.json.JSONArray?>(null) }
    var forwardingMessage by remember { mutableStateOf(false) }
    var forwardError by remember { mutableStateOf<String?>(null) }
    var messageMenuExpanded by remember { mutableStateOf(false) }
    var editingMessageId by remember { mutableStateOf<String?>(null) }
    var editText by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDisappearingDialog by remember { mutableStateOf(false) }
    var disappearingSeconds by remember(conversationId) { mutableIntStateOf(-1) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var locationRequests by remember { mutableStateOf<org.json.JSONArray?>(null) }
    var sharedLocations by remember { mutableStateOf<org.json.JSONArray?>(null) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    var locationBusy by remember { mutableStateOf(false) }
    var conversationMenuExpanded by remember { mutableStateOf(false) }
    var conversationMenuSection by remember { mutableStateOf(false) }
    var emojiMenuExpanded by remember { mutableStateOf(false) }
    var stickerMenuExpanded by remember { mutableStateOf(false) }
    var composerMenuExpanded by remember { mutableStateOf(false) }
    var attachmentMenuExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val chatCallState by callEngine.state.collectAsState()
    var pendingChatCallVideo by remember { mutableStateOf(false) }
    var pendingChatCallTarget by remember { mutableStateOf<JSONObject?>(null) }
    val chatCallPermissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val audioGranted = grants[Manifest.permission.RECORD_AUDIO] == true
        val cameraGranted = !pendingChatCallVideo || grants[Manifest.permission.CAMERA] == true
        val target = pendingChatCallTarget
        if (audioGranted && cameraGranted && target != null) {
            callEngine.startCall(conversationId, target.optString("peer_id"), title, pendingChatCallVideo)
        } else if (!audioGranted || !cameraGranted) {
            sendError = appText("Call permission was declined. Allow microphone and camera for video calls in Android settings to call.", activeAppLanguage)
        }
        pendingChatCallTarget = null
    }
    val startChatCall: (Boolean) -> Unit = { video ->
        if (chatCallState.phase !in listOf(NativeCallPhase.IDLE, NativeCallPhase.ENDED, NativeCallPhase.FAILED)) {
            sendError = appText("A call is already in progress.", activeAppLanguage)
        } else {
            scope.launch {
                val conversations = api.conversations()
                val rows = conversations.json?.optJSONArray("conversations")
                val target = if (conversations.isSuccess) (0 until (rows?.length() ?: 0))
                    .mapNotNull { rows?.optJSONObject(it) }
                    .firstOrNull { it.optString("id") == conversationId && it.optBoolean("is_group", false).not() } else null
                if (target == null || target.optString("peer_id").isBlank()) {
                    sendError = if (conversations.isSuccess) appText("Audio and video calls are available in private chats only.", activeAppLanguage)
                        else localizedApiError(conversations, activeAppLanguage)
                } else {
                    pendingChatCallVideo = video
                    pendingChatCallTarget = target
                    callEngine.prepareOutgoing(video)
                    val permissions = if (video) arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
                        else arrayOf(Manifest.permission.RECORD_AUDIO)
                    chatCallPermissions.launch(permissions)
                }
            }
        }
    }
    val launchConversationAction: (suspend () -> Unit) -> Unit = { action ->
        scope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                sendError = localizedExceptionError(failure, activeAppLanguage)
                    ?: appText("Check your connection and try again.", activeAppLanguage)
            }
        }
    }
    var myLocationExpiresAt by remember(conversationId) {
        mutableLongStateOf(
            context.getSharedPreferences("hangowler_location_shares", android.content.Context.MODE_PRIVATE)
                .getLong(conversationId, 0L)
        )
    }
    val refreshLocations: () -> Unit = {
        scope.launch {
            if (myLocationExpiresAt in 1 until System.currentTimeMillis()) {
                myLocationExpiresAt = 0L
                context.getSharedPreferences("hangowler_location_shares", android.content.Context.MODE_PRIVATE)
                    .edit().remove(conversationId).apply()
            }
            locationBusy = true
            locationMessage = null
            try {
                val pending = api.pendingLocationRequests(conversationId)
                val shared = api.sharedLocations(conversationId)
                if (pending.isSuccess) locationRequests = pending.json?.optJSONArray("requests") ?: org.json.JSONArray()
                if (shared.isSuccess) sharedLocations = shared.json?.optJSONArray("locations") ?: org.json.JSONArray()
                if (!pending.isSuccess) locationMessage = localizedApiError(pending, activeAppLanguage)
                else if (!shared.isSuccess) locationMessage = localizedApiError(shared, activeAppLanguage)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                locationMessage = localizedExceptionError(failure, activeAppLanguage)
                    ?: appText("Check your connection and try again.", activeAppLanguage)
            } finally {
                locationBusy = false
            }
        }
    }
    val locationPermissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val allowed = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (allowed) {
            scope.launch {
                locationBusy = true
                val current = runCatching {
                    kotlinx.coroutines.withTimeoutOrNull(20_000L) { fetchCurrentLocation(context) }
                }.getOrNull()
                if (current == null) {
                    locationMessage = appText("Could not get a current location. Check that Location is enabled and try again.", activeAppLanguage)
                } else {
                    val sent = api.publishLocation(conversationId, current.latitude, current.longitude, current.accuracy.toDouble(), 60)
                    if (sent.isSuccess) {
                        myLocationExpiresAt = System.currentTimeMillis() + 60L * 60L * 1000L
                        context.getSharedPreferences("hangowler_location_shares", android.content.Context.MODE_PRIVATE)
                            .edit().putLong(conversationId, myLocationExpiresAt).apply()
                    }
                    locationMessage = if (sent.isSuccess) appText("Your location is shared for up to 60 minutes.", activeAppLanguage) else localizedApiError(sent, activeAppLanguage)
                    refreshLocations()
                }
                locationBusy = false
            }
        } else locationMessage = appText("Location permission was declined. No location was shared.", activeAppLanguage)
    }
    val startVoiceRecording: () -> Unit = {
        try {
            val file = File(context.cacheDir, "hangowler-voice-" + System.currentTimeMillis() + ".m4a")
            @Suppress("DEPRECATION")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioEncodingBitRate(64000)
            recorder.setAudioSamplingRate(44100)
            recorder.setOutputFile(file.absolutePath)
            recorder.prepare()
            recorder.start()
            voiceRecorder = recorder
            voiceRecordingFile = file
            recordingVoice = true
            sendError = null
        } catch (cause: Exception) {
            runCatching { voiceRecorder?.reset(); voiceRecorder?.release() }
            voiceRecorder = null
            recordingVoice = false
            sendError = appText("Could not start voice recording. Check microphone permission.", activeAppLanguage)
        }
    }
    val voicePermissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startVoiceRecording()
        else sendError = appText("Microphone permission was declined. No recording was made.", activeAppLanguage)
    }
    val stopVoiceRecording: () -> Unit = {
        val recorder = voiceRecorder
        val file = voiceRecordingFile
        voiceRecorder = null
        recordingVoice = false
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        if (file != null && file.exists()) {
            scope.launch {
                try {
                    val bytes = withContext(Dispatchers.IO) { file.readBytes() }
                    if (bytes.isEmpty() || bytes.size > 1_000_000) {
                        sendError = appText("Voice messages must be shorter than 1 MB. Please record a shorter message.", activeAppLanguage)
                    } else {
                        attachmentName = "Voice message.m4a"
                        attachmentDataUrl = "data:audio/mp4;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
                        draft = ""
                        draftPreferences.edit().remove(conversationId).apply()
                    }
                } catch (cause: Exception) {
                    sendError = appText("Could not prepare this voice message.", activeAppLanguage)
                } finally {
                    file.delete()
                }
            }
        }
    }
    DisposableEffect(conversationId) {
        onDispose {
            runCatching { voiceRecorder?.stop() }
            runCatching { voiceRecorder?.release() }
            runCatching { voicePlayer?.stop() }
            runCatching { voicePlayer?.release() }
            voiceRecordingFile?.delete()
        }
    }
    val attachmentSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        val pending = pendingAttachmentSave
        pendingAttachmentSave = null
        if (uri != null && pending != null) {
            scope.launch {
                try {
                    val bytes = Base64.decode(pending.second.substringAfter(",", ""), Base64.DEFAULT)
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { output -> output.write(bytes) }
                            ?: throw IllegalStateException("Could not write the selected destination.")
                    }
                } catch (cause: Exception) {
                    sendError = "Could not save this attachment."
                }
            }
        }
    }
    val attachmentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    sendError = null
                    // WorkManager may run after this screen/process is gone; require the
                    // document provider's persisted read grant instead of silently ignoring failure.
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    val displayName = context.contentResolver.query(
                        uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
                    )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                    attachmentName = displayName?.substringAfterLast('/')?.take(180)?.ifBlank { "attachment" } ?: "attachment"
                    attachmentUri = uri
                    draftPreferences.edit()
                        .putString("attachment_upload_uri_$conversationId", uri.toString())
                        .putString("attachment_upload_name_$conversationId", attachmentName)
                        .apply()
                    attachmentDataUrl = null
                    attachmentProgress = 0f
                } catch (error: Exception) {
                    sendError = localizedExceptionError(error, activeAppLanguage)
                }
            }
        }
    }
    // Group membership is needed for group-only conversation actions. Outgoing calls
    // are initiated exclusively from the Calls destination, never from chat detail.
    LaunchedEffect(conversationId) {
        isGroup = false
        runCatching {
            val conversationsResult = api.conversations()
            if (conversationsResult.isSuccess) {
                val list = conversationsResult.json?.optJSONArray("conversations")
                val current = (0 until (list?.length() ?: 0))
                    .mapNotNull { list?.optJSONObject(it) }
                    .firstOrNull { it.optString("id") == conversationId }
                isGroup = current?.optBoolean("is_group", false) == true
            }
        }.onFailure {
            android.util.Log.w("HangOwlerChat", "Unable to determine conversation type.", it)
        }
    }

    LaunchedEffect(conversationId, isGroup) {
        if (isGroup) {
            peerPresence = null
            groupMembersResult = api.groupMembers(conversationId)
        } else {
            while (true) {
                try {
                    peerPresence = api.conversationPresence(conversationId)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    peerPresence = ApiResult(0, localizedExceptionError(failure, activeAppLanguage)
                        ?: appText("Check your connection and try again.", activeAppLanguage), null)
                }
                kotlinx.coroutines.delay(45_000L)
            }
        }
    }

    val refreshMessages: suspend () -> Unit = {
        try {
            val latest = api.conversationMessages(conversationId)
            if (latest.isSuccess) {
                val changed = result?.raw != latest.raw
                result = latest
                if (changed) api.markConversationRead(conversationId)
            } else if (result == null) {
                result = latest
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            if (result == null) {
                result = ApiResult(0, localizedExceptionError(failure, activeAppLanguage)
                    ?: appText("Check your connection and try again.", activeAppLanguage), null)
            }
        }
    }
    val loadMessages: () -> Unit = {
        scope.launch { refreshMessages() }
    }
    // Subscribe to the authenticated Durable Object room for immediate incoming messages.
    // Polling remains as a low-frequency fallback if Android suspends or drops the socket.
    DisposableEffect(conversationId, api) {
        HangOwlerNotifications.warmUpChatSound(context)
        val socket = api.connectConversationLive(
            conversationId = conversationId,
            onMessage = { packet ->
                scope.launch {
                    // Show the pushed message straight away; the refresh below then reconciles read receipts etc.
                    val current = result
                    val newId = packet.optString("id")
                    if (current != null && current.isSuccess && newId.isNotBlank()) {
                        val merged = withContext(Dispatchers.Default) {
                            runCatching {
                                val document = org.json.JSONObject(current.raw)
                                val list = document.optJSONArray("messages") ?: return@runCatching null
                                for (index in 0 until list.length()) if (list.optJSONObject(index)?.optString("id") == newId) return@runCatching null
                                list.put(org.json.JSONObject()
                                    .put("id", newId)
                                    .put("conversation_id", conversationId)
                                    .put("sender_id", packet.optString("senderId"))
                                    .put("text", packet.optString("text"))
                                    .put("created_at", packet.optString("createdAt"))
                                    .put("attachment_name", if (packet.isNull("attachmentName")) org.json.JSONObject.NULL else packet.optString("attachmentName"))
                                    .put("attachment_data_url", if (packet.isNull("attachmentDataUrl")) org.json.JSONObject.NULL else packet.optString("attachmentDataUrl"))
                                    .put("attachment_id", if (packet.isNull("attachmentId")) org.json.JSONObject.NULL else packet.optString("attachmentId"))
                                    .put("attachment_mime_type", if (packet.isNull("attachmentMimeType")) org.json.JSONObject.NULL else packet.optString("attachmentMimeType"))
                                    .put("read_by_count", 0))
                                ApiResult(current.status, document.toString(), document)
                            }.getOrNull()
                        }
                        if (merged != null && result?.raw == current.raw) result = merged
                    }
                    refreshMessages()
                }
            },
            onDisconnected = { failure ->
                if (failure != null) android.util.Log.w("HangOwlerChat", "Conversation live connection interrupted.", failure)
            }
        )
        onDispose { socket?.close(1000, "Conversation screen closed") }
    }
    LaunchedEffect(conversationId) {
        while (true) {
            refreshMessages()
            kotlinx.coroutines.delay(15_000L)
        }
    }

    val presenceData = peerPresence?.json
    val presenceVisible = peerPresence?.isSuccess == true && presenceData?.optBoolean("visible", false) == true
    val presenceOnline = presenceVisible && presenceData?.optBoolean("online", false) == true
    val peerStatus = presenceData?.optString("status").orEmpty()
    val presenceLabel = when {
        isGroup -> {
            val members = groupMembersResult?.json?.optJSONArray("members")
            val count = members?.length() ?: 0
            if (groupMembersResult?.isSuccess == true) "$count members · HangOwler group" else "HangOwler group"
        }
        !presenceVisible -> "HangOwler conversation"
        !presenceOnline -> "Offline"
        peerStatus == "Busy" || peerStatus == "Idle" -> peerStatus
        else -> "Active now"
    }
    val presenceColor = when {
        isGroup || !presenceVisible || !presenceOnline || peerStatus == "Idle" -> LocalOwlPalette.current.muted
        peerStatus == "Busy" -> LocalOwlPalette.current.danger
        else -> OwlGreen
    }
    Column(Modifier.fillMaxSize().background(LocalOwlPalette.current.canvas)) {
        Surface(color = LocalOwlPalette.current.surface, shadowElevation = 1.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = appText("Back", activeAppLanguage), tint = LocalOwlPalette.current.ink)
                }
                // Avatar and name open the profile card, the same way iOS Messages does.
                Row(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { showPeerProfile = true }.padding(vertical = 2.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                ChatAvatar(title, 42.dp, presenceOnline, isGroup)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (!isGroup && presenceVisible) Box(Modifier.size(6.dp).clip(CircleShape).background(presenceColor))
                        Text(appText(presenceLabel, activeAppLanguage), color = presenceColor, fontSize = 11.sp)
                    }
                }
                }
                val canStartChatCall = !isGroup && chatCallState.phase in listOf(NativeCallPhase.IDLE, NativeCallPhase.ENDED, NativeCallPhase.FAILED)
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { startChatCall(false) },
                    enabled = canStartChatCall,
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(if (canStartChatCall) LocalOwlPalette.current.lilac else LocalOwlPalette.current.canvas)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = appText("Start audio call", activeAppLanguage),
                        tint = if (canStartChatCall) LocalOwlPalette.current.primary else LocalOwlPalette.current.muted)
                }
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { startChatCall(true) },
                    enabled = canStartChatCall,
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(if (canStartChatCall) LocalOwlPalette.current.lilac else LocalOwlPalette.current.canvas)
                ) {
                    Icon(Icons.Filled.VideoCall, contentDescription = appText("Start video call", activeAppLanguage),
                        tint = if (canStartChatCall) LocalOwlPalette.current.primary else LocalOwlPalette.current.muted)
                }
                Box {
                    IconButton(onClick = { conversationMenuSection = false; conversationMenuExpanded = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = appText("Conversation options", activeAppLanguage), tint = LocalOwlPalette.current.ink)
                    }
                    DropdownMenu(
                        expanded = conversationMenuExpanded,
                        onDismissRequest = { conversationMenuExpanded = false; conversationMenuSection = false },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = LocalOwlPalette.current.surface
                    ) {
                        // One flat list: the old "More" / "Back" two-page menu hid every option behind an extra tap.
                        run {
                        DropdownMenuItem(
                            text = { Text(appText("Refresh messages", activeAppLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.Refresh) },
                            onClick = {
                                conversationMenuExpanded = false
                                loadMessages()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(appText("Mark as read", activeAppLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.Done) },
                            onClick = {
                                conversationMenuExpanded = false
                                launchConversationAction {
                                    val marked = api.markConversationRead(conversationId)
                                    if (!marked.isSuccess) sendError = localizedApiError(marked, activeAppLanguage).ifBlank { appText("Mark as read failed. Try again.", activeAppLanguage) }
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(appText("Clear read status", activeAppLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.Close) },
                            onClick = {
                                conversationMenuExpanded = false
                                launchConversationAction {
                                    val cleared = api.clearConversationRead(conversationId)
                                    if (!cleared.isSuccess) sendError = localizedApiError(cleared, activeAppLanguage).ifBlank { appText("Clear read status failed. Try again.", activeAppLanguage) }
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(appText("Mute for 8 hours", activeAppLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.Notifications) },
                            onClick = {
                                conversationMenuExpanded = false
                                launchConversationAction {
                                    val until = java.time.Instant.now().plusSeconds(8 * 60 * 60L).toString()
                                    val changed = api.updateConversationPreferences(conversationId, mutedUntil = until)
                                    if (!changed.isSuccess) sendError = localizedApiError(changed, activeAppLanguage)
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(appText("Polls and quizzes", activeAppLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.CheckCircle) },
                            onClick = {
                                conversationMenuExpanded = false
                                launchConversationAction {
                                    val loaded = api.conversationPolls(conversationId)
                                    if (loaded.isSuccess) {
                                        pollRows = loaded.json?.optJSONArray("polls") ?: org.json.JSONArray()
                                        showPollDialog = true
                                    } else sendError = localizedApiError(loaded, activeAppLanguage)
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(appText("Scheduled messages", activeAppLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.Schedule) },
                            onClick = {
                                conversationMenuExpanded = false
                                launchConversationAction {
                                    val pending = api.scheduledMessages(conversationId)
                                    if (pending.isSuccess) {
                                        scheduledRows = pending.json?.optJSONArray("scheduledMessages") ?: org.json.JSONArray()
                                        showScheduledList = true
                                    } else sendError = localizedApiError(pending, activeAppLanguage)
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(appText("Disappearing messages", activeAppLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.Visibility) },
                            onClick = {
                                conversationMenuExpanded = false
                                launchConversationAction {
                                    val current = api.disappearingMessages(conversationId)
                                    if (current.isSuccess) {
                                        disappearingSeconds = current.json?.optInt("seconds", 0) ?: 0
                                        showDisappearingDialog = true
                                    } else {
                                        sendError = localizedApiError(current, activeAppLanguage)
                                    }
                                }
                            }
                        )
                        if (isGroup) {
                            DropdownMenuItem(
                                text = { Text(appText("Group members", activeAppLanguage)) },
                                leadingIcon = { OrionMenuIcon(Icons.Filled.Person) },
                                onClick = {
                                    conversationMenuExpanded = false
                                    launchConversationAction {
                                        groupMembersResult = api.groupMembers(conversationId)
                                        showGroupMembers = true
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(appText("Report group", activeAppLanguage), color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { OrionMenuIcon(Icons.Filled.Warning, danger = true) },
                                onClick = {
                                    conversationMenuExpanded = false
                                    groupReportReason = ""
                                    showGroupReport = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(appText("Leave group", activeAppLanguage), color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { OrionMenuIcon(Icons.Filled.Delete, danger = true) },
                                onClick = {
                                    conversationMenuExpanded = false
                                    showLeaveGroup = true
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(appText("Location sharing", activeAppLanguage)) },
                            leadingIcon = { OrionMenuIcon(Icons.Filled.LocationOn) },
                            onClick = {
                                conversationMenuExpanded = false
                                showLocationDialog = true
                                locationMessage = null
                                refreshLocations()
                            }
                        )
                        }
                    }
                }
            }
        }

        val messages = result?.json?.optJSONArray("messages")
        val messageRows = remember(result?.raw) {
            // Deleted messages disappear completely: no bubble, no "Attachment" placeholder, no leftover text.
            if (messages == null) emptyList() else (0 until messages.length()).mapNotNull { messages.optJSONObject(it) }
                .filter { it.isNull("deleted_at") || it.optString("deleted_at").isBlank() }
        }
        val visibleMessages = remember(messageRows, messageSearch, showPinnedOnly) {
            messageRows.filter { message ->
                val text = message.optString("text").ifBlank { message.optString("attachment_name", "Attachment") }
                (!showPinnedOnly || message.optString("pinned_at").isNotBlank()) &&
                    (messageSearch.isBlank() || text.contains(messageSearch.trim(), ignoreCase = true))
            }
        }
        val messageListState = remember(conversationId) { androidx.compose.foundation.lazy.LazyListState() }
        var previousMessageCount by remember(conversationId) { mutableIntStateOf(0) }
        LaunchedEffect(conversationId, messageRows.size, visibleMessages.size) {
            val layout = messageListState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: -1
            val wasAtBottom = lastVisible < 0 || lastVisible >= layout.totalItemsCount - 2
            if (previousMessageCount == 0 || (messageRows.size > previousMessageCount && wasAtBottom)) {
                if (visibleMessages.isNotEmpty()) {
                    messageListState.animateScrollToItem(visibleMessages.lastIndex)
                }
            }
            previousMessageCount = messageRows.size
        }
        when {
            result == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LocalOwlPalette.current.primary)
            }
            result?.isSuccess != true -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(appText("Messages couldn't load", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.Bold)
                Text(localizedApiError(result, activeAppLanguage) ?: appText("Try again", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 13.sp)
                TextButton(onClick = loadMessages) { Text(appText("Retry", activeAppLanguage), color = LocalOwlPalette.current.primary) }
            }
            messages == null || messages.length() == 0 -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(appText("Say hello and start the conversation", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 13.sp)
            }
            else -> {
                Column(Modifier.weight(1f).fillMaxWidth()) {
                    // Search and the pinned filter only earn their space once a chat has some length; in a short
                    // chat they pushed the first messages down for nothing. Active filters always stay visible.
                    val showMessageTools = (messages?.length() ?: 0) >= 8 || messageSearch.isNotBlank() || showPinnedOnly
                    if (showMessageTools) OutlinedTextField(
                        value = messageSearch,
                        onValueChange = { messageSearch = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = appText("Search messages", activeAppLanguage), tint = LocalOwlPalette.current.muted) },
                        placeholder = { Text(appText("Search messages", activeAppLanguage), fontSize = 12.sp) },
                        shape = RoundedCornerShape(16.dp)
                    )
                    if (showMessageTools) Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HangOwlerFilterChip(
                            selected = !showPinnedOnly,
                            onClick = { showPinnedOnly = false },
                            label = { Text(appText("All messages", activeAppLanguage), fontSize = 11.sp) },
                            shape = CircleShape
                        )
                        HangOwlerFilterChip(
                            selected = showPinnedOnly,
                            onClick = { showPinnedOnly = true },
                            label = { Text(appText("Pinned", activeAppLanguage), fontSize = 11.sp) },
                            shape = CircleShape
                        )
                    }
                    if (visibleMessages.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                appText(if (showPinnedOnly) "No pinned messages" else "No messages match your search", activeAppLanguage),
                                color = LocalOwlPalette.current.muted,
                                fontSize = 13.sp
                            )
                        }
                    } else LazyColumn(
                        state = messageListState,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                    items(visibleMessages, key = { it.optString("id") }) { message ->
                        val bubbleText = message.optString("text").ifBlank { message.optString("attachment_name", "Attachment") }
                        val mine = currentUserId.isNotBlank() && message.optString("sender_id") == currentUserId
                        Row(Modifier.fillMaxWidth().animateItem(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                            Box {
                                val bubbleShape = RoundedCornerShape(
                                    topStart = 20.dp, topEnd = 20.dp,
                                    bottomStart = if (mine) 20.dp else 6.dp,
                                    bottomEnd = if (mine) 6.dp else 20.dp
                                )
                                val darkBubbles = LocalOwlPalette.current == OwlDarkPalette
                                val outgoingBrush = Brush.linearGradient(
                                    if (darkBubbles) listOf(Color(0xFF5B3FD9), Color(0xFF7A5CFF)) else listOf(Color(0xFF6D4AFF), Color(0xFF8A6DFF))
                                )
                                Surface(
                                    color = if (mine) Color.Transparent else LocalOwlPalette.current.surfaceAlt,
                                    // A transparent surface has no matching content colour, so set it
                                    // explicitly or un-coloured text would fall back to dark ink.
                                    contentColor = if (mine) Color.White else LocalOwlPalette.current.ink,
                                    shape = bubbleShape,
                                    border = if (mine) null else androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line),
                                    modifier = Modifier.widthIn(max = 300.dp).clip(bubbleShape)
                                        .then(if (mine) Modifier.background(outgoingBrush) else Modifier).combinedClickable(
                                        onClick = { },
                                        onLongClick = {
                                            selectedMessage = message
                                            messageMenuExpanded = true
                                        }
                                    )
                                ) {
                                    Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                                        if (isGroup && !mine) {
                                            val senderLabel = message.optString("sender_display_name")
                                                .ifBlank { message.optString("sender_username") }
                                                .ifBlank { message.optString("display_name") }
                                            if (senderLabel.isNotBlank()) {
                                                Text(senderLabel, color = LocalOwlPalette.current.primary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        if (message.optString("reply_to_text").isNotBlank()) {
                                            Text(appText("Replying to: ", activeAppLanguage) + message.optString("reply_to_text").take(90),
                                                color = if (mine) Color.White.copy(alpha = 0.88f) else LocalOwlPalette.current.primary, fontSize = 10.sp, maxLines = 1)
                                        }
                                        val audioData = message.optString("attachment_data_url")
                                        val eventLatitude = if (message.has("latitude")) message.optDouble("latitude", Double.NaN) else Double.NaN
                                        val eventLongitude = if (message.has("longitude")) message.optDouble("longitude", Double.NaN) else Double.NaN
                                        val hasEventLocation = eventLatitude.isFinite() && eventLongitude.isFinite() &&
                                            eventLatitude in -90.0..90.0 && eventLongitude in -180.0..180.0
                                        if (hasEventLocation) {
                                            val venue = message.optString("location_name")
                                                .ifBlank { message.optString("venue_name") }
                                                .ifBlank { message.optString("event_title") }
                                                .ifBlank { "Shared meetup location" }
                                            Column(
                                                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                                    .background(if (mine) Color.White.copy(alpha = 0.14f) else LocalOwlPalette.current.canvas)
                                                    .padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Icon(Icons.Filled.LocationOn, contentDescription = null,
                                                        tint = if (mine) Color.White else LocalOwlPalette.current.primary)
                                                    Text(venue, color = if (mine) Color.White else LocalOwlPalette.current.ink,
                                                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                                }
                                                Text("$eventLatitude, $eventLongitude",
                                                    color = if (mine) Color.White.copy(alpha = 0.82f) else LocalOwlPalette.current.muted, fontSize = 10.sp)
                                                OutlinedButton(
                                                    onClick = {
                                                        val mapUri = Uri.parse("geo:$eventLatitude,$eventLongitude?q=$eventLatitude,$eventLongitude(" + Uri.encode(venue) + ")")
                                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, mapUri)) }
                                                            .onFailure { sendError = appText("No map app is available to open this location.", activeAppLanguage) }
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                                        contentColor = if (mine) Color.White else LocalOwlPalette.current.primary
                                                    )
                                                ) {
                                                    Text(appText("View Details", activeAppLanguage), fontSize = 11.sp)
                                                }
                                            }
                                        } else if (audioData.startsWith("data:audio/")) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                IconButton(onClick = {
                                                    val messageId = message.optString("id")
                                                    if (playingVoiceId == messageId) {
                                                        runCatching { voicePlayer?.stop(); voicePlayer?.release() }
                                                        voicePlayer = null
                                                        playingVoiceId = null
                                                    } else {
                                                        scope.launch {
                                                            try {
                                                                runCatching { voicePlayer?.stop(); voicePlayer?.release() }
                                                                val encoded = audioData.substringAfter(",", "")
                                                                val bytes = Base64.decode(encoded, Base64.DEFAULT)
                                                                val audioFile = withContext(Dispatchers.IO) {
                                                                    File(context.cacheDir, "hangowler-play-" + messageId + ".m4a").apply { writeBytes(bytes) }
                                                                }
                                                                voicePlayer = MediaPlayer().apply {
                                                                    setDataSource(audioFile.absolutePath)
                                                                    setOnCompletionListener {
                                                                        playingVoiceId = null
                                                                        runCatching { release() }
                                                                        voicePlayer = null
                                                                        audioFile.delete()
                                                                    }
                                                                    prepare()
                                                                    start()
                                                                }
                                                                playingVoiceId = messageId
                                                            } catch (cause: Exception) {
                                                                playingVoiceId = null
                                                                sendError = appText("Could not play this voice message.", activeAppLanguage)
                                                            }
                                                        }
                                                    }
                                                }) {
                                                    Icon(if (playingVoiceId == message.optString("id")) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                        contentDescription = appText("Play voice message", activeAppLanguage),
                                                        tint = LocalOwlPalette.current.primary)
                                                }
                                                Column {
                                                    Text(appText("Voice message", activeAppLanguage), color = LocalOwlPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                    Text(message.optString("attachment_name"), color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                                                }
                                            }
                                        } else if (audioData.startsWith("data:image/")) {
                                            val previewBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, audioData) {
                                                value = withContext(Dispatchers.IO) {
                                                    runCatching { decodeSampledBitmap(Base64.decode(audioData.substringAfter(",", ""), Base64.DEFAULT), null, 1080)?.asImageBitmap() }.getOrNull()
                                                }
                                            }
                                            val shownBitmap = previewBitmap
                                            if (shownBitmap != null) {
                                                Image(bitmap = shownBitmap, contentDescription = message.optString("attachment_name"),
                                                    modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).clip(RoundedCornerShape(12.dp)),
                                                    contentScale = ContentScale.Fit)
                                                Text(message.optString("attachment_name"), color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                                            } else {
                                                Text(message.optString("attachment_name").ifBlank { "Attachment" }, color = LocalOwlPalette.current.ink, fontSize = 13.sp)
                                            }
                                        } else if (audioData.isNotBlank()) {
                                            val attachmentMime = audioData.substringAfter("data:", "").substringBefore(";")
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(Icons.Filled.AttachFile, contentDescription = null, tint = LocalOwlPalette.current.primary)
                                                Column(Modifier.weight(1f)) {
                                                    Text(message.optString("attachment_name").ifBlank { "Attachment" }, color = LocalOwlPalette.current.ink, fontSize = 12.sp, maxLines = 2)
                                                    Text(attachmentMime, color = LocalOwlPalette.current.muted, fontSize = 9.sp)
                                                }
                                                TextButton(onClick = {
                                                    scope.launch {
                                                        try {
                                                            val bytes = Base64.decode(audioData.substringAfter(",", ""), Base64.DEFAULT)
                                                            val safeName = message.optString("attachment_name").substringAfterLast('/').replace(Regex("[^A-Za-z0-9._-]"), "_").take(100).ifBlank { "attachment" }
                                                            val file = withContext(Dispatchers.IO) {
                                                                File(context.cacheDir, "shared-" + message.optString("id") + "-" + safeName).apply { writeBytes(bytes) }
                                                            }
                                                            val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
                                                            val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, attachmentMime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                            context.startActivity(Intent.createChooser(intent, "Open attachment"))
                                                        } catch (cause: Exception) {
                                                            sendError = "Could not open this attachment. Install a compatible app and try again."
                                                        }
                                                    }
                                                }) { Text(appText("Open", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 11.sp) }
                                                TextButton(onClick = {
                                                    val suggestedName = message.optString("attachment_name").substringAfterLast("/").take(100).ifBlank { "attachment" }
                                                    pendingAttachmentSave = suggestedName to audioData
                                                    attachmentSaveLauncher.launch(suggestedName)
                                                }) { Text(appText("Save", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 11.sp) }
                                            }
                                        } else if (message.optString("attachment_id").isNotBlank() && message.optString("attachment_mime_type").startsWith("image/")) {
                                            // Pictures sent as cloud attachments preview inline; tap to open full size.
                                            val cloudId = message.optString("attachment_id")
                                            val cloudMimeType = message.optString("attachment_mime_type")
                                            var cloudImagePath by remember(cloudId) { mutableStateOf<String?>(null) }
                                            var cloudImageFailed by remember(cloudId) { mutableStateOf(false) }
                                            var cloudImageRetry by remember(cloudId) { mutableIntStateOf(0) }
                                            val cloudBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, cloudId, cloudImageRetry) {
                                                cloudImageFailed = false
                                                val cached = File(context.filesDir, "cloud-attachments/hangowler-cloud-" + cloudId.replace(Regex("[^A-Za-z0-9_-]"), "").take(48))
                                                val path = if (cached.isFile && cached.length() > 0L) cached.absolutePath else {
                                                    val downloaded = api.downloadCloudAttachment(cloudId)
                                                    if (downloaded.isSuccess) downloaded.json?.optString("path").orEmpty() else ""
                                                }
                                                val decoded = if (path.isBlank()) null else withContext(Dispatchers.IO) {
                                                    runCatching { decodeSampledBitmap(null, path, 1080)?.asImageBitmap() }.getOrNull()
                                                }
                                                if (decoded != null) { cloudImagePath = path; value = decoded } else cloudImageFailed = true
                                            }
                                            val shownCloudBitmap = cloudBitmap
                                            when {
                                                shownCloudBitmap != null -> Image(
                                                    bitmap = shownCloudBitmap,
                                                    contentDescription = message.optString("attachment_name"),
                                                    modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp).clip(RoundedCornerShape(12.dp)).clickable {
                                                        val path = cloudImagePath
                                                        if (path != null) runCatching {
                                                            val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", File(path))
                                                            context.startActivity(Intent.createChooser(
                                                                Intent(Intent.ACTION_VIEW).setDataAndType(uri, cloudMimeType).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
                                                                appText("Open attachment", activeAppLanguage)))
                                                        }
                                                    },
                                                    contentScale = ContentScale.Fit
                                                )
                                                cloudImageFailed -> TextButton(onClick = { cloudImageRetry += 1 }) {
                                                    Text(appText("Tap to load picture", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 12.sp)
                                                }
                                                else -> Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)).background(LocalOwlPalette.current.lilac), contentAlignment = Alignment.Center) {
                                                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = LocalOwlPalette.current.primary)
                                                }
                                            }
                                        } else if (message.optString("attachment_id").isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(Icons.Filled.AttachFile, contentDescription = null, tint = LocalOwlPalette.current.primary)
                                                Column(Modifier.weight(1f)) {
                                                    Text(message.optString("attachment_name").ifBlank { "Attachment" }, color = LocalOwlPalette.current.ink, fontSize = 12.sp, maxLines = 2)
                                                    val cloudMime = message.optString("attachment_mime_type").ifBlank { "File" }
                                                    val cloudSize = message.optLong("attachment_size", 0L)
                                                    Text(if (cloudSize > 0L) "$cloudMime · ${android.text.format.Formatter.formatShortFileSize(context, cloudSize)}" else cloudMime,
                                                        color = LocalOwlPalette.current.muted, fontSize = 9.sp)
                                                }
                                                TextButton(onClick = {
                                                    scope.launch {
                                                        val downloaded = api.downloadCloudAttachment(message.optString("attachment_id"))
                                                        if (downloaded.isSuccess) {
                                                            try {
                                                                val file = File(downloaded.json?.optString("path").orEmpty())
                                                                val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
                                                                val mime = downloaded.json?.optString("mimeType").orEmpty().ifBlank { "application/octet-stream" }
                                                                val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                                context.startActivity(Intent.createChooser(intent, "Open attachment"))
                                                            } catch (cause: Exception) {
                                                                sendError = "Downloaded, but no compatible app could open this file."
                                                            }
                                                        } else sendError = localizedApiError(downloaded, activeAppLanguage)
                                                    }
                                                }) { Text(appText("Download", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 11.sp) }
                                            }
                                        } else {
                                            Text(bubbleText, color = if (mine) Color.White else LocalOwlPalette.current.ink, fontSize = 14.sp, lineHeight = 20.sp)
                                        }
                                        if (message.optString("edited_at").isNotBlank()) {
                                            Text(appText("Edited", activeAppLanguage), color = if (mine) Color.White.copy(alpha = 0.75f) else LocalOwlPalette.current.muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
                                        }
                                        if (message.optString("pinned_at").isNotBlank()) {
                                            Text(appText("Pinned", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
                                        }
                                        val messageTime = remember(message.optString("created_at"), activeAppLanguage) {
                                            runCatching {
                                                val instant = java.time.Instant.parse(message.optString("created_at"))
                                                java.text.DateFormat.getTimeInstance(
                                                    java.text.DateFormat.SHORT,
                                                    java.util.Locale.forLanguageTag(activeAppLanguage.code)
                                                ).format(java.util.Date.from(instant))
                                            }.getOrDefault("")
                                        }
                                        if (messageTime.isNotBlank() || mine) {
                                            val readByCount = message.optInt("read_by_count", 0).coerceAtLeast(0)
                                            Row(
                                                modifier = Modifier.align(Alignment.End),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                if (messageTime.isNotBlank()) {
                                                    Text(messageTime, color = if (mine) Color.White.copy(alpha = 0.82f) else LocalOwlPalette.current.muted, fontSize = 9.sp)
                                                }
                                                if (mine) {
                                                    Text(
                                                        when {
                                                            isGroup && readByCount > 0 -> "✓✓ $readByCount"
                                                            readByCount > 0 -> "✓✓"
                                                            else -> "✓"
                                                        },
                                                        color = if (mine) Color.White.copy(alpha = 0.9f) else if (readByCount > 0) LocalOwlPalette.current.primary else LocalOwlPalette.current.muted,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                val reactionRows = remember(message.optString("reactions")) {
                                    runCatching { org.json.JSONArray(message.optString("reactions")) }.getOrNull()
                                }
                                if (reactionRows != null && reactionRows.length() > 0) {
                                    Row(
                                        modifier = Modifier.padding(start = 6.dp, top = 3.dp).widthIn(max = 300.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        for (reactionIndex in 0 until reactionRows.length()) {
                                            val reaction = reactionRows.optJSONObject(reactionIndex) ?: continue
                                            val emoji = reaction.optString("emoji")
                                            val count = reaction.optInt("count")
                                            if (emoji.isNotBlank() && count > 0) {
                                                Surface(
                                                    color = LocalOwlPalette.current.surfaceAlt,
                                                    shape = RoundedCornerShape(50),
                                                    border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line),
                                                    modifier = Modifier.clickable {
                                                        scope.launch {
                                                            val changed = api.reactToMessage(conversationId, message.optString("id"), emoji)
                                                            if (changed.isSuccess) loadMessages()
                                                            else sendError = localizedApiError(changed, activeAppLanguage)
                                                        }
                                                    }
                                                ) {
                                                    Text("$emoji $count", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 11.sp, color = LocalOwlPalette.current.ink)
                                                }
                                            }
                                        }
                                    }
                                }
                                DropdownMenu(
                                    expanded = messageMenuExpanded && selectedMessage?.optString("id") == message.optString("id"),
                                    onDismissRequest = { messageMenuExpanded = false; selectedMessage = null },
                                    shape = RoundedCornerShape(20.dp),
                                    containerColor = LocalOwlPalette.current.surface
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf("👍", "❤️", "😂", "😮", "😢", "🙏").forEach { emoji ->
                                            Box(
                                                Modifier.size(40.dp).clip(CircleShape).clickable {
                                                    messageMenuExpanded = false
                                                    scope.launch {
                                                        val changed = api.reactToMessage(conversationId, message.optString("id"), emoji)
                                                        if (changed.isSuccess) loadMessages()
                                                        else sendError = localizedApiError(changed, activeAppLanguage).ifBlank { appText("Message action failed. Try again.", activeAppLanguage) }
                                                    }
                                                    selectedMessage = null
                                                },
                                                contentAlignment = Alignment.Center
                                            ) { Text(emoji, fontSize = 22.sp) }
                                        }
                                    }
                                    HorizontalDivider(color = LocalOwlPalette.current.line)
                                    DropdownMenuItem(
                                        text = { Text(appText("Copy text", activeAppLanguage)) },
                                        onClick = {
                                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText(appText("HangOwler message", activeAppLanguage), bubbleText))
                                            messageMenuExpanded = false
                                            selectedMessage = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(appText("Forward", activeAppLanguage)) },
                                        onClick = {
                                            messageMenuExpanded = false
                                            forwardError = null
                                            scope.launch {
                                                val targets = api.conversations()
                                                if (targets.isSuccess) {
                                                    forwardTargets = targets.json?.optJSONArray("conversations") ?: org.json.JSONArray()
                                                    showForwardDialog = true
                                                } else {
                                                    sendError = localizedApiError(targets, activeAppLanguage)
                                                }
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(appText("Share message", activeAppLanguage)) },
                                        onClick = {
                                            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(android.content.Intent.EXTRA_TEXT, bubbleText)
                                            }
                                            context.startActivity(android.content.Intent.createChooser(shareIntent, appText("Share message", activeAppLanguage)))
                                            messageMenuExpanded = false
                                            selectedMessage = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(appText("Reply", activeAppLanguage)) },
                                        onClick = {
                                            replyToMessageId = message.optString("id")
                                            replyToText = bubbleText.take(100)
                                            messageMenuExpanded = false
                                            selectedMessage = null
                                        }
                                    )
                                    if (reactionRows != null && reactionRows.length() > 0) {
                                    DropdownMenuItem(
                                        text = { Text(appText("Remove my reaction", activeAppLanguage)) },
                                        onClick = {
                                            messageMenuExpanded = false
                                            scope.launch {
                                                val changed = api.removeMessageReaction(conversationId, message.optString("id"))
                                                if (changed.isSuccess) loadMessages()
                                                else sendError = localizedApiError(changed, activeAppLanguage)
                                                    .ifBlank { appText("Message action failed. Try again.", activeAppLanguage) }
                                            }
                                            selectedMessage = null
                                        }
                                    )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(if (message.optString("pinned_at").isBlank()) appText("Pin message", activeAppLanguage) else appText("Unpin message", activeAppLanguage)) },
                                        onClick = {
                                            messageMenuExpanded = false
                                            scope.launch {
                                                val changed = api.pinMessage(conversationId, message.optString("id"), message.optString("pinned_at").isBlank())
                                                if (changed.isSuccess) loadMessages() else sendError = localizedApiError(changed, activeAppLanguage)
                                            }
                                            selectedMessage = null
                                        }
                                    )
                                    if (mine) {
                                        DropdownMenuItem(
                                            text = { Text(appText("Edit message", activeAppLanguage)) },
                                            onClick = {
                                                editText = message.optString("text")
                                                editingMessageId = message.optString("id")
                                                showEditDialog = true
                                                messageMenuExpanded = false
                                                selectedMessage = null
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(appText("Delete message", activeAppLanguage), color = MaterialTheme.colorScheme.error) },
                                            onClick = {
                                                messageMenuExpanded = false
                                                scope.launch {
                                                    val changed = api.deleteMessage(conversationId, message.optString("id"))
                                                    if (changed.isSuccess) loadMessages() else sendError = localizedApiError(changed, activeAppLanguage)
                                                }
                                                selectedMessage = null
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }
        }

        if (sendError != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(appText(sendError!!, activeAppLanguage), color = LocalOwlPalette.current.danger, fontSize = 11.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { sendError = null }) {
                    Text(appText("Dismiss", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 11.sp)
                }
            }
        }
        Surface(color = LocalOwlPalette.current.surface, tonalElevation = 2.dp) {
            Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = 10.dp, vertical = 8.dp)) {
                if (replyToMessageId != null) {
                    Row(Modifier.fillMaxWidth().padding(start = 6.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(appText("Replying to", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(replyToText.orEmpty(), color = LocalOwlPalette.current.muted, fontSize = 11.sp, maxLines = 1)
                        }
                        TextButton(onClick = { replyToMessageId = null; replyToText = null }) {
                            Text(appText("Cancel", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 11.sp)
                        }
                    }
                }
                if (recordingVoice) {
                    Row(Modifier.fillMaxWidth().padding(start = 8.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(LocalOwlPalette.current.danger))
                        Spacer(Modifier.width(8.dp))
                        Text(appText("Recording voice message… Tap the microphone to finish.", activeAppLanguage),
                            color = LocalOwlPalette.current.danger, fontSize = 11.sp)
                    }
                }
                if (attachmentName != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.AttachFile, contentDescription = null, tint = LocalOwlPalette.current.primary)
                        Text(attachmentName!!, color = LocalOwlPalette.current.ink, fontSize = 11.sp, maxLines = 1, modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            attachmentName = null
                            attachmentDataUrl = null
                            attachmentUri = null
                            attachmentProgress = 0f
                            draftPreferences.edit()
                                .remove("attachment_upload_id_$conversationId")
                                .remove("attachment_upload_uri_$conversationId")
                                .remove("attachment_upload_name_$conversationId")
                                .apply()
                        }) {
                            Text(appText("Remove", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 11.sp)
                        }
                    }
                    if (sending && attachmentUri != null) {
                        Column(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
                            Text("${appText("Uploading", activeAppLanguage)} ${(attachmentProgress * 100).toInt()}%", color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                            Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)).background(LocalOwlPalette.current.line)) {
                                Box(Modifier.fillMaxWidth(attachmentProgress.coerceIn(0f, 1f)).fillMaxHeight().background(LocalOwlPalette.current.primary))
                            }
                            if (attachmentProgress <= 0f) {
                                Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(appText("Waiting for a connection. The upload continues when you are back online.", activeAppLanguage),
                                        color = LocalOwlPalette.current.muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                    TextButton(onClick = {
                                        // The upload itself keeps running in WorkManager; this only stops the composer waiting on it.
                                        val pending = draft
                                        sendJob?.cancel()
                                        sendJob = null
                                        sending = false
                                        draft = ""
                                        draftPreferences.edit().remove(conversationId).apply()
                                        attachmentName = null
                                        attachmentDataUrl = null
                                        attachmentUri = null
                                        attachmentProgress = 0f
                                        if (pending.isBlank()) sendError = null
                                    }) { Text(appText("Continue in background", activeAppLanguage), fontSize = 11.sp, color = LocalOwlPalette.current.primary) }
                                }
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Voice and send share one slot (like other messengers): mic while there is nothing to send,
                    // send once there is text or an attachment. This frees the width the text box was missing.
                    val composerHasContent = draft.isNotBlank() || attachmentDataUrl != null || attachmentUri != null
                    val showMicSlot = recordingVoice || (!composerHasContent && !sending)
                    Box {
                        IconButton(onClick = { attachmentMenuExpanded = true }, enabled = !sending) {
                            Icon(Icons.Filled.AttachFile, contentDescription = appText("Attach file", activeAppLanguage), tint = LocalOwlPalette.current.primary)
                        }
                    }
                    if (attachmentMenuExpanded) {
                        ModalBottomSheet(
                            onDismissRequest = { attachmentMenuExpanded = false },
                            containerColor = LocalOwlPalette.current.surface,
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                            dragHandle = { BottomSheetDefaults.DragHandle(color = LocalOwlPalette.current.muted) }
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(appText("Add to your message", activeAppLanguage), color = LocalOwlPalette.current.ink,
                                    fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text(appText("Choose what you want to share", activeAppLanguage),
                                    color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                                Surface(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        attachmentMenuExpanded = false
                                        attachmentPicker.launch(arrayOf("image/*", "video/*"))
                                    },
                                    shape = RoundedCornerShape(20.dp), color = LocalOwlPalette.current.surfaceAlt,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)
                                ) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp))
                                            .background(LocalOwlPalette.current.lilac), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Photo, contentDescription = null, tint = LocalOwlPalette.current.primary)
                                        }
                                        Spacer(Modifier.width(13.dp))
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(appText("Photos and videos", activeAppLanguage), color = LocalOwlPalette.current.ink,
                                                fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text(appText("Share images and video clips", activeAppLanguage),
                                                color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                                        }
                                        Icon(Icons.Filled.ArrowBack, contentDescription = null,
                                            modifier = Modifier.graphicsLayer { rotationZ = 180f }, tint = LocalOwlPalette.current.muted)
                                    }
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        attachmentMenuExpanded = false
                                        attachmentPicker.launch(arrayOf("*/*"))
                                    },
                                    shape = RoundedCornerShape(20.dp), color = LocalOwlPalette.current.surfaceAlt,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)
                                ) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp))
                                            .background(LocalOwlPalette.current.lilac), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.AttachFile, contentDescription = null, tint = LocalOwlPalette.current.primary)
                                        }
                                        Spacer(Modifier.width(13.dp))
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(appText("Files and documents", activeAppLanguage), color = LocalOwlPalette.current.ink,
                                                fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text(appText("Choose a document or other file", activeAppLanguage),
                                                color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                                        }
                                        Icon(Icons.Filled.ArrowBack, contentDescription = null,
                                            modifier = Modifier.graphicsLayer { rotationZ = 180f }, tint = LocalOwlPalette.current.muted)
                                    }
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        attachmentMenuExpanded = false
                                        stickerMenuExpanded = true
                                    },
                                    shape = RoundedCornerShape(20.dp), color = LocalOwlPalette.current.surfaceAlt,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)
                                ) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp))
                                            .background(LocalOwlPalette.current.lilac), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.EmojiEmotions, contentDescription = null, tint = LocalOwlPalette.current.primary)
                                        }
                                        Spacer(Modifier.width(13.dp))
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(appText("Sticker emojis", activeAppLanguage), color = LocalOwlPalette.current.ink,
                                                fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text(appText("Choose one to add it to your message.", activeAppLanguage),
                                                color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                                        }
                                        Icon(Icons.Filled.ArrowBack, contentDescription = null,
                                            modifier = Modifier.graphicsLayer { rotationZ = 180f }, tint = LocalOwlPalette.current.muted)
                                    }
                                }
                                // Scheduling needs a typed message and no attachment, exactly as the old "more" menu required.
                                val canScheduleDraft = draft.isNotBlank() && attachmentDataUrl == null && attachmentUri == null && !sending
                                Surface(
                                    modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = if (canScheduleDraft) 1f else 0.7f }
                                        .clickable(enabled = canScheduleDraft) {
                                            attachmentMenuExpanded = false
                                            scheduleError = null
                                            scheduleAtDraft = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                                                .format(java.util.Date(System.currentTimeMillis() + 5 * 60 * 1000))
                                            showScheduleDialog = true
                                        },
                                    shape = RoundedCornerShape(20.dp), color = LocalOwlPalette.current.surfaceAlt,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)
                                ) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp))
                                            .background(LocalOwlPalette.current.lilac), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = LocalOwlPalette.current.primary)
                                        }
                                        Spacer(Modifier.width(13.dp))
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(appText("Schedule message", activeAppLanguage), color = LocalOwlPalette.current.ink,
                                                fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text(appText(if (canScheduleDraft) "Send at a time you choose" else "Write a message first to schedule it", activeAppLanguage),
                                                color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                                        }
                                        Icon(Icons.Filled.ArrowBack, contentDescription = null,
                                            modifier = Modifier.graphicsLayer { rotationZ = 180f }, tint = LocalOwlPalette.current.muted)
                                    }
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = {
                            draft = it
                            draftPreferences.edit().putString(conversationId, it).apply()
                            sendError = null
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(appText("Write a message…", activeAppLanguage), fontSize = 13.sp) },
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = LocalOwlPalette.current.surfaceAlt,
                            unfocusedContainerColor = LocalOwlPalette.current.surfaceAlt,
                            focusedBorderColor = LocalOwlPalette.current.primary.copy(alpha = 0.55f),
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                    Box {
                        IconButton(onClick = { emojiMenuExpanded = true }) {
                            Icon(Icons.Filled.EmojiEmotions, contentDescription = appText("Insert emoji", activeAppLanguage), tint = LocalOwlPalette.current.primary)
                        }
                        if (emojiMenuExpanded) {
                            AlertDialog(
                                onDismissRequest = { emojiMenuExpanded = false },
                                title = { Text(appText("Emoji picker", activeAppLanguage), color = LocalOwlPalette.current.ink) },
                                text = {
                                    Column(
                                        Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(appText("Frequently used", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        listOf(
                                            "😀","😃","😄","😁","😆","😅",
                                            "😂","🤣","🥹","😊","😍","🥰",
                                            "😘","😎","🤔","😭","😢","😡",
                                            "👍","👎","👏","🙌","🙏","🤝",
                                            "❤️","🧡","💛","💚","💙","💜",
                                            "🔥","🎉","✨","💯","👋","🤗",
                                            "🍕","☕","⚽","🎮","🎵","🌍"
                                        ).chunked(6).forEach { group ->
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                group.forEach { emoji ->
                                                    Surface(
                                                        modifier = Modifier.weight(1f).padding(2.dp).size(42.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .clickable {
                                                                draft += emoji
                                                                draftPreferences.edit().putString(conversationId, draft).apply()
                                                                sendError = null
                                                                emojiMenuExpanded = false
                                                            },
                                                        color = LocalOwlPalette.current.surfaceAlt,
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 23.sp) }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = { emojiMenuExpanded = false }) {
                                        Text(appText("Close", activeAppLanguage))
                                    }
                                },
                                shape = RoundedCornerShape(26.dp),
                                containerColor = LocalOwlPalette.current.surface
                            )
                        }
                    }
                    // Stickers are opened from the attach sheet; the sheet itself still lives here.
                    Box {
                        if (stickerMenuExpanded) {
                            ModalBottomSheet(
                                onDismissRequest = { stickerMenuExpanded = false },
                                containerColor = LocalOwlPalette.current.surface,
                                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                                dragHandle = { BottomSheetDefaults.DragHandle(color = LocalOwlPalette.current.muted) }
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(appText("Sticker emojis", activeAppLanguage), color = LocalOwlPalette.current.ink,
                                        fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                    Text(appText("Choose one to add it to your message.", activeAppLanguage),
                                        color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                                    listOf("🥰","😂","😍","😭","😎","🥳","🤗","😘","❤️","🔥","🎉","🫶","🤩","😴","🙌","💯")
                                        .chunked(4).forEach { group ->
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                                group.forEach { sticker ->
                                                    Surface(
                                                        modifier = Modifier.weight(1f).size(62.dp)
                                                            .clip(RoundedCornerShape(18.dp))
                                                            .clickable {
                                                                draft = if (draft.isBlank()) sticker else draft + " " + sticker
                                                                draftPreferences.edit().putString(conversationId, draft).apply()
                                                                sendError = null
                                                                stickerMenuExpanded = false
                                                            },
                                                        color = LocalOwlPalette.current.surfaceAlt,
                                                        shape = RoundedCornerShape(18.dp),
                                                        border = androidx.compose.foundation.BorderStroke(1.dp, LocalOwlPalette.current.line)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) { Text(sticker, fontSize = 29.sp) }
                                                    }
                                                }
                                                repeat(4 - group.size) { Spacer(Modifier.weight(1f)) }
                                            }
                                        }
                                }
                            }
                        }
                    }
                    if (showMicSlot) IconButton(
                        onClick = {
                            if (recordingVoice) stopVoiceRecording()
                            else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startVoiceRecording()
                            else voicePermissions.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        enabled = !sending && attachmentDataUrl == null && attachmentUri == null,
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(
                            if (recordingVoice) LocalOwlPalette.current.danger.copy(alpha = 0.14f) else LocalOwlPalette.current.lilac
                        )
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = appText(if (recordingVoice) "Stop recording" else "Record voice message", activeAppLanguage),
                            tint = if (recordingVoice) LocalOwlPalette.current.danger else LocalOwlPalette.current.primary)
                    } else IconButton(
                        enabled = (draft.isNotBlank() || attachmentDataUrl != null || attachmentUri != null) && !sending,
                        onClick = {
                            val message = draft.trim()
                            sendJob = scope.launch {
                                sending = true
                                sendError = null
                                // Plain text: empty the box immediately so typing feels instant, and put the text back if sending fails.
                                var restoreDraft: String? = null
                                if (attachmentUri == null && attachmentDataUrl == null && message.isNotBlank()) {
                                    restoreDraft = draft
                                    draft = ""
                                    draftPreferences.edit().remove(conversationId).apply()
                                }
                                try {
                                    val selectedUri = attachmentUri
                                    val sent = if (selectedUri != null) {
                                        CloudAttachmentUpload.enqueueAndAwait(
                                            context = context,
                                            conversationId = conversationId,
                                            uri = selectedUri,
                                            messageText = message
                                        ) { uploaded, total ->
                                            attachmentProgress = if (total > 0) uploaded.toFloat() / total.toFloat() else 0f
                                        }
                                    } else {
                                        api.sendMessage(conversationId, message, attachmentName, attachmentDataUrl, replyToMessageId)
                                    }
                                    if (sent.isSuccess) {
                                        draft = ""
                                        draftPreferences.edit().remove(conversationId).apply()
                                        attachmentName = null
                                        attachmentDataUrl = null
                                        attachmentUri = null
                                        draftPreferences.edit()
                                            .remove("attachment_upload_id_$conversationId")
                                            .remove("attachment_upload_uri_$conversationId")
                                            .remove("attachment_upload_name_$conversationId")
                                            .apply()
                                        attachmentProgress = 0f
                                        replyToMessageId = null
                                        replyToText = null
                                        loadMessages()
                                    } else {
                                        if (restoreDraft != null && draft.isBlank()) {
                                            draft = restoreDraft
                                            draftPreferences.edit().putString(conversationId, restoreDraft).apply()
                                        }
                                        if (sent.status == 404 || sent.status == 409) {
                                            // Expired or mismatched sessions cannot be resumed; let the next
                                            // send attempt create a fresh upload session.
                                            draftPreferences.edit()
                                                .remove("attachment_upload_id_$conversationId")
                                                .remove("attachment_upload_uri_$conversationId")
                                                .remove("attachment_upload_name_$conversationId")
                                                .apply()
                                        }
                                        sendError = localizedApiError(sent, activeAppLanguage).ifBlank { appText("Message action failed. Try again.", activeAppLanguage) }
                                    }
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (failure: Exception) {
                                    if (restoreDraft != null && draft.isBlank()) draft = restoreDraft
                                    sendError = localizedExceptionError(failure, activeAppLanguage)
                                        ?: appText("Check your connection and try again.", activeAppLanguage)
                                } finally {
                                    sending = false
                                }
                            }
                        },
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(
                            androidx.compose.animation.animateColorAsState(
                                targetValue = if ((draft.isNotBlank() || attachmentDataUrl != null || attachmentUri != null) && !sending) Color(0xFF6D4AFF) else LocalOwlPalette.current.lilac,
                                animationSpec = tween(durationMillis = 180),
                                label = "send-button"
                            ).value
                        )
                    ) {
                        if (sending) CircularProgressIndicator(Modifier.size(18.dp), color = LocalOwlPalette.current.primary, strokeWidth = 2.dp)
                        else Icon(
                            Icons.Filled.Send,
                            contentDescription = appText("Send message", activeAppLanguage),
                            tint = if (draft.isNotBlank() || attachmentDataUrl != null || attachmentUri != null) Color.White else LocalOwlPalette.current.muted
                        )
                    }
                }
            }
        }
    }
    if (showPeerProfile) {
        val canCall = !isGroup && chatCallState.phase in listOf(NativeCallPhase.IDLE, NativeCallPhase.ENDED, NativeCallPhase.FAILED)
        AlertDialog(
            onDismissRequest = { showPeerProfile = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = LocalOwlPalette.current.surface,
            title = null,
            text = {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChatAvatar(title, 88.dp, presenceOnline, isGroup)
                    Spacer(Modifier.height(6.dp))
                    Text(title, color = LocalOwlPalette.current.ink, fontWeight = FontWeight.Bold, fontSize = 20.sp, maxLines = 2)
                    Text(appText(presenceLabel, activeAppLanguage), color = presenceColor, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { showPeerProfile = false; startChatCall(false) }, enabled = canCall,
                                modifier = Modifier.size(54.dp).clip(CircleShape).background(LocalOwlPalette.current.lilac)
                            ) { Icon(Icons.Filled.Call, contentDescription = appText("Start audio call", activeAppLanguage), tint = if (canCall) LocalOwlPalette.current.primary else LocalOwlPalette.current.muted) }
                            Text(appText("Audio", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { showPeerProfile = false; startChatCall(true) }, enabled = canCall,
                                modifier = Modifier.size(54.dp).clip(CircleShape).background(LocalOwlPalette.current.lilac)
                            ) { Icon(Icons.Filled.VideoCall, contentDescription = appText("Start video call", activeAppLanguage), tint = if (canCall) LocalOwlPalette.current.primary else LocalOwlPalette.current.muted) }
                            Text(appText("Video", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPeerProfile = false }) { Text(appText("Done", activeAppLanguage), color = LocalOwlPalette.current.primary) } }
        )
    }
    if (showLocationDialog) {
        AlertDialog(
            onDismissRequest = { if (!locationBusy) showLocationDialog = false },
            title = { Text(appText("Location sharing", activeAppLanguage)) },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(appText("Your location is never shared until you request access, a recipient approves, and you choose to share. You can stop sharing at any time.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    OutlinedButton(
                        onClick = {
                            locationBusy = true
                            scope.launch {
                                val requested = api.requestLocationConsent(conversationId)
                                locationMessage = if (requested.isSuccess) appText("Request sent. Wait for at least one recipient to approve before sharing.", activeAppLanguage) else localizedApiError(requested, activeAppLanguage)
                                refreshLocations()
                            }
                        },
                        enabled = !locationBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(appText("Request permission from this chat", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                    Text(appText("Requests waiting for your decision", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    val requests = locationRequests
                    if (requests == null || requests.length() == 0) {
                        Text(appText("No pending requests.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                    } else {
                        for (index in 0 until requests.length()) {
                            val request = requests.optJSONObject(index) ?: continue
                            val ownerId = request.optString("owner_id")
                            val ownerName = request.optString("display_name").ifBlank { request.optString("public_username", "HangOwler user") }
                            Surface(color = LocalOwlPalette.current.canvas, shape = RoundedCornerShape(14.dp)) {
                                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(ownerName + " wants to share their location.", color = LocalOwlPalette.current.ink, fontSize = 12.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                scope.launch {
                                                    val decided = api.decideLocationRequest(conversationId, ownerId, false)
                                                    locationMessage = if (decided.isSuccess) appText("Request declined.", activeAppLanguage) else localizedApiError(decided, activeAppLanguage)
                                                    refreshLocations()
                                                }
                                            },
                                            enabled = !locationBusy,
                                            modifier = Modifier.weight(1f)
                                        ) { Text(appText("Decline", activeAppLanguage), color = LocalOwlPalette.current.muted) }
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    val decided = api.decideLocationRequest(conversationId, ownerId, true)
                                                    locationMessage = if (decided.isSuccess) appText("Approved. Their location will appear here if they choose to share.", activeAppLanguage) else localizedApiError(decided, activeAppLanguage)
                                                    refreshLocations()
                                                }
                                            },
                                            enabled = !locationBusy,
                                            modifier = Modifier.weight(1f)
                                        ) { Text(appText("Approve", activeAppLanguage)) }
                                    }
                                }
                            }
                        }
                    }
                    Text(appText("Your sharing", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Button(
                        onClick = {
                            locationPermissions.launch(arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ))
                        },
                        enabled = !locationBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (locationBusy) appText("Please wait…", activeAppLanguage) else appText("Share my current location", activeAppLanguage)) }
                    if (myLocationExpiresAt > System.currentTimeMillis()) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    locationBusy = true
                                    val stopped = api.stopLocationSharing(conversationId)
                                    if (stopped.isSuccess) {
                                        myLocationExpiresAt = 0L
                                        context.getSharedPreferences("hangowler_location_shares", android.content.Context.MODE_PRIVATE)
                                            .edit().remove(conversationId).apply()
                                    }
                                    locationMessage = if (stopped.isSuccess) appText("Location sharing stopped.", activeAppLanguage) else localizedApiError(stopped, activeAppLanguage)
                                    refreshLocations()
                                }
                            },
                            enabled = !locationBusy,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(appText("Stop sharing my location", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                    }
                    Text(appText("Locations shared with you", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    val locations = sharedLocations
                    if (locations == null || locations.length() == 0) {
                        Text(appText("No active shared locations.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                    } else {
                        for (index in 0 until locations.length()) {
                            val shared = locations.optJSONObject(index) ?: continue
                            val name = shared.optString("display_name").ifBlank { shared.optString("public_username", "HangOwler user") }
                            Text(name + " is sharing a location with you.", color = LocalOwlPalette.current.ink, fontSize = 12.sp)
                            Text(appText("Coordinates: ", activeAppLanguage) + shared.optDouble("latitude") + ", " + shared.optDouble("longitude"), color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                        }
                    }
                    locationMessage?.let { status -> Text(status, color = if (status in listOf(appText("Your location is shared for up to 60 minutes.", activeAppLanguage), appText("Approved. Their location will appear here if they choose to share.", activeAppLanguage), appText("Location sharing stopped.", activeAppLanguage))) OwlGreen else LocalOwlPalette.current.danger, fontSize = 11.sp) }
                }
            },
            confirmButton = {
                TextButton(onClick = { refreshLocations() }, enabled = !locationBusy) { Text(appText("Refresh", activeAppLanguage)) }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDialog = false }, enabled = !locationBusy) { Text(appText("Close", activeAppLanguage)) }
            }
        )
    }
    if (showDisappearingDialog) {
        AlertDialog(
            onDismissRequest = { showDisappearingDialog = false },
            title = { Text(appText("Disappearing messages", activeAppLanguage)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("Choose how long new messages remain in this conversation.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 13.sp)
                    val expiryOptions = listOf(0 to "Off", 3600 to "1 hour", 86400 to "1 day", 604800 to "7 days")
                    Text(
                        appText("Current setting:", activeAppLanguage) + " " +
                            appText(expiryOptions.firstOrNull { it.first == disappearingSeconds }?.second ?: "Loading…", activeAppLanguage),
                        color = LocalOwlPalette.current.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    expiryOptions.forEach { (seconds, label) ->
                        OutlinedButton(
                            onClick = {
                                showDisappearingDialog = false
                                scope.launch {
                                    val changed = api.setDisappearingMessages(conversationId, seconds)
                                    if (!changed.isSuccess) sendError = localizedApiError(changed, activeAppLanguage).ifBlank { appText("Message action failed. Try again.", activeAppLanguage) }
                                    else {
                                        disappearingSeconds = seconds
                                        sendError = appText("Disappearing messages updated:", activeAppLanguage) + " " + appText(label, activeAppLanguage)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = CircleShape
                        ) { Text(label, color = LocalOwlPalette.current.primary) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDisappearingDialog = false }) { Text(appText("Close", activeAppLanguage)) }
            }
        )
    }
    if (showGroupMembers) {
        val members = groupMembersResult?.json?.optJSONArray("members")
        val canInvite = groupMembersResult?.json?.optBoolean("canInvite") == true
        AlertDialog(
            onDismissRequest = { showGroupMembers = false },
            title = { Text(appText("Group members", activeAppLanguage)) },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        groupMembersResult == null -> CircularProgressIndicator(color = LocalOwlPalette.current.primary)
                        groupMembersResult?.isSuccess != true -> Text(localizedApiError(groupMembersResult, activeAppLanguage) ?: appText("Members could not load.", activeAppLanguage), color = LocalOwlPalette.current.danger, fontSize = 12.sp)
                        else -> {
                            Text("${members?.length() ?: 0} / 250 " + appText("participants", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                            for (index in 0 until (members?.length() ?: 0)) {
                                val member = members?.optJSONObject(index) ?: continue
                                val name = member.optString("displayName").ifBlank { member.optString("username", "HangOwler user") }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(34.dp).clip(CircleShape).background(LocalOwlPalette.current.lilac), contentAlignment = Alignment.Center) {
                                        Text(name.take(1).uppercase(), color = LocalOwlPalette.current.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Spacer(Modifier.width(9.dp))
                                    Column {
                                        Text(name, color = LocalOwlPalette.current.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text("@${member.optString("username")}", color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                                    }
                                }
                            }
                            if (canInvite) {
                                Divider(color = LocalOwlPalette.current.line)
                                OutlinedTextField(
                                    value = groupInviteUsername,
                                    onValueChange = { groupInviteUsername = it.trim().removePrefix("@").take(24) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    label = { Text(appText("Invite username", activeAppLanguage)) },
                                    supportingText = { Text("${groupInviteUsername.length}/24 · " + appText("3–24 letters, numbers or underscores", activeAppLanguage)) },
                                    leadingIcon = { Text(appText("@", activeAppLanguage), color = LocalOwlPalette.current.primary) },
                                    enabled = !invitingGroupMember
                                )
                                if (invitingGroupMember) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CircularProgressIndicator(Modifier.size(16.dp), color = LocalOwlPalette.current.primary, strokeWidth = 2.dp)
                                        Text(appText("Sending invitation…", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (canInvite) {
                    TextButton(
                        enabled = !invitingGroupMember && groupInviteUsername.matches(Regex("^[A-Za-z0-9_]{3,24}$")),
                        onClick = {
                            scope.launch {
                                invitingGroupMember = true
                                try {
                                    val invited = api.inviteToGroup(conversationId, groupInviteUsername.trim())
                                    if (invited.isSuccess) {
                                        groupInviteUsername = ""
                                        groupMembersResult = api.groupMembers(conversationId)
                                        if (!groupMembersResult!!.isSuccess) sendError = localizedApiError(groupMembersResult, activeAppLanguage)
                                    } else sendError = localizedApiError(invited, activeAppLanguage)
                                } finally {
                                    invitingGroupMember = false
                                }
                            }
                        }
                    ) { Text(appText("Invite", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                }
            },
            dismissButton = { TextButton(onClick = { showGroupMembers = false }) { Text(appText("Close", activeAppLanguage), color = LocalOwlPalette.current.muted) } }
        )
    }
    if (showGroupReport) {
        AlertDialog(
            onDismissRequest = { showGroupReport = false },
            title = { Text(appText("Report group", activeAppLanguage)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("Tell us why this group should be reviewed.", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                    OutlinedTextField(
                        value = groupReportReason,
                        onValueChange = { groupReportReason = it.take(1000) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        label = { Text(appText("Reason", activeAppLanguage)) }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = groupReportReason.trim().length in 5..1000,
                    onClick = {
                        scope.launch {
                            val reported = api.reportGroup(conversationId, groupReportReason.trim())
                            if (reported.isSuccess) {
                                showGroupReport = false
                                sendError = appText("Group report submitted.", activeAppLanguage)
                            } else sendError = localizedApiError(reported, activeAppLanguage)
                        }
                    }
                ) { Text(appText("Submit report", activeAppLanguage), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showGroupReport = false }) { Text(appText("Cancel", activeAppLanguage), color = LocalOwlPalette.current.muted) } }
        )
    }
    if (showLeaveGroup) {
        AlertDialog(
            onDismissRequest = { if (!leavingGroup) showLeaveGroup = false },
            title = { Text(appText("Leave this group?", activeAppLanguage)) },
            text = { Text(appText("You will stop receiving messages from this group. You can be invited back.", activeAppLanguage), color = LocalOwlPalette.current.muted) },
            confirmButton = {
                TextButton(
                    enabled = !leavingGroup,
                    onClick = {
                        scope.launch {
                            leavingGroup = true
                            try {
                                val left = api.leaveConversation(conversationId)
                                if (left.isSuccess) {
                                    showLeaveGroup = false
                                    onBack()
                                } else {
                                    showLeaveGroup = false
                                    sendError = localizedApiError(left, activeAppLanguage)
                                }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (failure: Exception) {
                                showLeaveGroup = false
                                sendError = localizedExceptionError(failure, activeAppLanguage)
                                    ?: appText("Check your connection and try again.", activeAppLanguage)
                            } finally {
                                leavingGroup = false
                            }
                        }
                    }
                ) { Text(appText("Leave group", activeAppLanguage), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(enabled = !leavingGroup, onClick = { showLeaveGroup = false }) { Text(appText("Cancel", activeAppLanguage), color = LocalOwlPalette.current.muted) } }
        )
    }
    if (showScheduledList) {
        val rows = scheduledRows
        AlertDialog(
            onDismissRequest = { showScheduledList = false },
            title = { Text(appText("Scheduled messages", activeAppLanguage)) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (rows == null || rows.length() == 0) {
                        Text(appText("No scheduled messages", activeAppLanguage), color = LocalOwlPalette.current.muted)
                    } else {
                        for (index in 0 until rows.length()) {
                            val item = rows.optJSONObject(index) ?: continue
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(LocalOwlPalette.current.surfaceAlt).padding(10.dp)) {
                                Text(item.optString("text"), color = LocalOwlPalette.current.ink, fontSize = 13.sp)
                                Text(item.optString("sendAt"), color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                                TextButton(onClick = {
                                    scope.launch {
                                        val cancelled = api.cancelScheduledMessage(item.optString("id"))
                                        if (cancelled.isSuccess) {
                                            val refreshed = api.scheduledMessages(conversationId)
                                            scheduledRows = refreshed.json?.optJSONArray("scheduledMessages") ?: org.json.JSONArray()
                                        } else sendError = localizedApiError(cancelled, activeAppLanguage)
                                    }
                                }) { Text(appText("Cancel scheduled message", activeAppLanguage), color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showScheduledList = false }) { Text(appText("Close", activeAppLanguage)) } }
        )
    }
    if (showScheduleDialog) {
        AlertDialog(
            onDismissRequest = { if (!schedulingMessage) showScheduleDialog = false },
            title = { Text(appText("Schedule message", activeAppLanguage)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("Choose a local date and time. Scheduled messages are sent when HangOwler's server reaches that time.", activeAppLanguage),
                        color = LocalOwlPalette.current.muted, fontSize = 12.sp)
                    OutlinedTextField(value = scheduleAtDraft, onValueChange = { scheduleAtDraft = it },
                        label = { Text(appText("Date and time", activeAppLanguage)) },
                        placeholder = { Text(appText("YYYY-MM-DD HH:MM", activeAppLanguage)) }, singleLine = true)
                    if (!scheduleError.isNullOrBlank()) Text(scheduleError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(enabled = !schedulingMessage && draft.isNotBlank(), onClick = {
                    val parsed = try {
                        java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).apply { isLenient = false }.parse(scheduleAtDraft.trim())
                    } catch (_: Exception) { null }
                    if (parsed == null) {
                        scheduleError = appText("Enter date and time as YYYY-MM-DD HH:MM.", activeAppLanguage)
                    } else if (parsed.time < System.currentTimeMillis() + 60_000L || parsed.time > System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000) {
                        scheduleError = appText("Choose a time at least one minute from now and within 30 days.", activeAppLanguage)
                    } else {
                        schedulingMessage = true
                        scope.launch {
                            val iso = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", java.util.Locale.US).format(parsed)
                            val scheduled = api.scheduleMessage(conversationId, draft.trim(), iso)
                            schedulingMessage = false
                            if (scheduled.isSuccess) {
                                draft = ""
                                draftPreferences.edit().remove(conversationId).apply()
                                showScheduleDialog = false
                                sendError = appText("Message scheduled.", activeAppLanguage)
                            } else scheduleError = localizedApiError(scheduled, activeAppLanguage)
                        }
                    }
                }) { Text(if (schedulingMessage) appText("Scheduling…", activeAppLanguage) else appText("Schedule", activeAppLanguage)) }
            },
            dismissButton = { TextButton(onClick = { showScheduleDialog = false }) { Text(appText("Cancel", activeAppLanguage)) } }
        )
    }
    if (showPollDialog) {
        val rows = pollRows
        AlertDialog(
            onDismissRequest = { showPollDialog = false },
            title = { Text(appText("Polls and quizzes", activeAppLanguage)) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextButton(onClick = {
                        pollQuestion = ""; pollOptions = listOf("", ""); pollIsQuiz = false
                        pollCorrectIndex = 0; pollExplanation = ""; pollError = null
                        showPollDialog = false; showCreatePollDialog = true
                    }) { Text(appText("Create poll or quiz", activeAppLanguage), color = LocalOwlPalette.current.primary) }
                    if (rows == null || rows.length() == 0) {
                        Text(appText("No polls yet", activeAppLanguage), color = LocalOwlPalette.current.muted)
                    } else {
                        for (index in 0 until rows.length()) {
                            val poll = rows.optJSONObject(index) ?: continue
                            val options = poll.optJSONArray("options") ?: org.json.JSONArray()
                            val myVote = poll.optString("myVote").takeIf { it.isNotBlank() && it != "null" }
                            val total = poll.optInt("totalVotes")
                            val isQuiz = poll.optBoolean("isQuiz")
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(LocalOwlPalette.current.surfaceAlt).padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(poll.optString("question"), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    Text(appText(if (isQuiz) "QUIZ" else "POLL", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                for (optionIndex in 0 until options.length()) {
                                    val option = options.optJSONObject(optionIndex) ?: continue
                                    val optionId = option.optString("id")
                                    val votes = option.optInt("votes")
                                    val percent = if (total > 0) votes * 100 / total else 0
                                    val selected = myVote == optionId
                                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) LocalOwlPalette.current.lilac else LocalOwlPalette.current.surface)
                                        .clickable(enabled = myVote == null) {
                                            scope.launch {
                                                val voted = api.votePoll(poll.optString("id"), optionId)
                                                if (voted.isSuccess) {
                                                    val refreshed = api.conversationPolls(conversationId)
                                                    if (refreshed.isSuccess) pollRows = refreshed.json?.optJSONArray("polls") ?: org.json.JSONArray()
                                                } else pollError = localizedApiError(voted, activeAppLanguage)
                                            }
                                        }.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(if (selected) "●" else "○", color = LocalOwlPalette.current.primary, fontSize = 13.sp)
                                        Spacer(Modifier.width(8.dp))
                                        Text(option.optString("text"), color = LocalOwlPalette.current.ink, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                        if (myVote != null) Text(percent.toString() + "% (" + votes + ")", color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                                    }
                                    if (isQuiz && myVote != null && optionId == poll.optString("correctOptionId")) {
                                        Text(appText("Correct answer", activeAppLanguage), color = LocalOwlPalette.current.primary, fontSize = 10.sp)
                                    }
                                }
                                Text(appText(if (myVote == null) "Tap an option to vote" else "Total votes", activeAppLanguage) +
                                    if (myVote == null) "" else ": " + total, color = LocalOwlPalette.current.muted, fontSize = 10.sp)
                                if (isQuiz && myVote != null && poll.optString("explanation").isNotBlank() && poll.optString("explanation") != "null") {
                                    Text(poll.optString("explanation"), color = LocalOwlPalette.current.muted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    if (!pollError.isNullOrBlank()) Text(pollError!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            },
            confirmButton = { TextButton(onClick = { showPollDialog = false }) { Text(appText("Close", activeAppLanguage)) } }
        )
    }
    if (showCreatePollDialog) {
        AlertDialog(
            onDismissRequest = { if (!pollBusy) showCreatePollDialog = false },
            title = { Text(appText("Create poll or quiz", activeAppLanguage)) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pollQuestion, onValueChange = { pollQuestion = it.take(300) },
                        label = { Text(appText("Question", activeAppLanguage)) }, modifier = Modifier.fillMaxWidth())
                    pollOptions.forEachIndexed { optionIndex, value ->
                        OutlinedTextField(value = value, onValueChange = { changed ->
                            pollOptions = pollOptions.toMutableList().also { it[optionIndex] = changed.take(120) }
                        }, label = { Text(appText("Option", activeAppLanguage) + " " + (optionIndex + 1)) },
                            singleLine = true, modifier = Modifier.fillMaxWidth())
                        if (pollIsQuiz) TextButton(onClick = { pollCorrectIndex = optionIndex }) {
                            Text(if (pollCorrectIndex == optionIndex) "● " + appText("Correct answer", activeAppLanguage) else "○ " + appText("Set as correct", activeAppLanguage),
                                color = LocalOwlPalette.current.primary, fontSize = 10.sp)
                        }
                    }
                    Row {
                        TextButton(enabled = pollOptions.size < 10, onClick = { pollOptions = pollOptions + "" }) { Text(appText("Add option", activeAppLanguage)) }
                        TextButton(enabled = pollOptions.size > 2, onClick = {
                            pollOptions = pollOptions.dropLast(1)
                            if (pollCorrectIndex >= pollOptions.size) pollCorrectIndex = pollOptions.lastIndex
                        }) { Text(appText("Remove option", activeAppLanguage)) }
                    }
                    HangOwlerFilterChip(selected = pollIsQuiz, onClick = { pollIsQuiz = !pollIsQuiz },
                        label = { Text(appText("Make this a quiz", activeAppLanguage)) }, shape = CircleShape)
                    if (pollIsQuiz) OutlinedTextField(value = pollExplanation, onValueChange = { pollExplanation = it.take(500) },
                        label = { Text(appText("Explanation (optional)", activeAppLanguage)) }, modifier = Modifier.fillMaxWidth())
                    if (!pollError.isNullOrBlank()) Text(pollError!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(enabled = !pollBusy, onClick = {
                    val cleaned = pollOptions.map { it.trim() }
                    when {
                        pollQuestion.isBlank() -> pollError = appText("Enter a question.", activeAppLanguage)
                        cleaned.any { it.isBlank() } || cleaned.distinctBy { it.lowercase() }.size != cleaned.size -> pollError = appText("Add unique, non-empty options.", activeAppLanguage)
                        pollIsQuiz && pollCorrectIndex !in cleaned.indices -> pollError = appText("Choose the correct quiz answer.", activeAppLanguage)
                        else -> {
                            pollBusy = true; pollError = null
                            scope.launch {
                                val created = api.createPoll(conversationId, pollQuestion.trim(), cleaned, pollIsQuiz, pollCorrectIndex, pollExplanation.trim())
                                pollBusy = false
                                if (created.isSuccess) {
                                    val refreshed = api.conversationPolls(conversationId)
                                    if (refreshed.isSuccess) pollRows = refreshed.json?.optJSONArray("polls") ?: org.json.JSONArray()
                                    showCreatePollDialog = false; showPollDialog = true
                                } else pollError = localizedApiError(created, activeAppLanguage)
                            }
                        }
                    }
                }) { Text(if (pollBusy) appText("Creating…", activeAppLanguage) else appText("Create", activeAppLanguage)) }
            },
            dismissButton = { TextButton(enabled = !pollBusy, onClick = { showCreatePollDialog = false }) { Text(appText("Cancel", activeAppLanguage)) } }
        )
    }
    if (showForwardDialog) {
        val targets = forwardTargets
        AlertDialog(
            onDismissRequest = { if (!forwardingMessage) showForwardDialog = false },
            title = { Text(appText("Forward message", activeAppLanguage)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!forwardError.isNullOrBlank()) Text(forwardError!!, color = MaterialTheme.colorScheme.error)
                    if (targets == null || targets.length() == 0) {
                        Text(appText("No conversations available.", activeAppLanguage))
                    } else {
                        for (index in 0 until targets.length()) {
                            val target = targets.optJSONObject(index) ?: continue
                            val targetId = target.optString("id")
                            if (targetId.isBlank() || targetId == conversationId) continue
                            val targetTitle = target.optString("title").ifBlank { appText("HangOwler conversation", activeAppLanguage) }
                            TextButton(
                                enabled = !forwardingMessage,
                                onClick = {
                                    val sourceMessage = selectedMessage
                                    if (sourceMessage != null) {
                                        forwardingMessage = true
                                        scope.launch {
                                            val forwarded = api.forwardMessage(conversationId, sourceMessage.optString("id"), targetId)
                                            forwardingMessage = false
                                            if (forwarded.isSuccess) {
                                                showForwardDialog = false
                                                selectedMessage = null
                                                loadMessages()
                                            } else {
                                                forwardError = localizedApiError(forwarded, activeAppLanguage)
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(targetTitle, color = LocalOwlPalette.current.ink)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showForwardDialog = false; selectedMessage = null }) {
                    Text(appText("Close", activeAppLanguage))
                }
            }
        )
    }

    if (showEditDialog && editingMessageId != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false; editingMessageId = null },
            title = { Text(appText("Edit message", activeAppLanguage)) },
            text = {
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 5
                )
            },
            confirmButton = {
                TextButton(
                    enabled = editText.isNotBlank(),
                    onClick = {
                        val id = editingMessageId!!
                        scope.launch {
                            val changed = api.editMessage(conversationId, id, editText.trim())
                            if (changed.isSuccess) {
                                showEditDialog = false
                                editingMessageId = null
                                loadMessages()
                            } else sendError = localizedApiError(changed, activeAppLanguage)
                        }
                    }
                ) { Text(appText("Save", activeAppLanguage)) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false; editingMessageId = null }) { Text(appText("Cancel", activeAppLanguage)) }
            }
        )
    }
}


/** Reads the email addresses from the device address book (caller must hold READ_CONTACTS). */
private fun readDeviceEmails(context: android.content.Context): List<String> {
    val found = LinkedHashSet<String>()
    runCatching {
        val address = android.provider.ContactsContract.CommonDataKinds.Email.ADDRESS
        context.contentResolver.query(
            android.provider.ContactsContract.CommonDataKinds.Email.CONTENT_URI, arrayOf(address), null, null, null
        )?.use { cursor ->
            val column = cursor.getColumnIndex(address)
            while (column >= 0 && cursor.moveToNext() && found.size < 500) {
                cursor.getString(column)?.trim()?.lowercase()?.takeIf { it.contains("@") }?.let(found::add)
            }
        }
    }
    return found.toList()
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ContactsPanel(
    api: HangOwlerApi,
    signedIn: Boolean,
    openConversation: (String, String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ApiResult?>(null) }
    var searching by remember { mutableStateOf(false) }
    var creatingGroup by remember { mutableStateOf(false) }
    var groupTitle by remember { mutableStateOf("") }
    var createdGroupId by remember { mutableStateOf<String?>(null) }
    var inviteUsername by remember { mutableStateOf("") }
    var actionError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val contactsContext = LocalContext.current
    var contactsMode by remember { mutableStateOf(false) }
    // Ignore late search/contact responses after the user changes the query or starts a new lookup.
    var requestGeneration by remember { mutableIntStateOf(0) }

    // Consent-first contact discovery: the email addresses in the person's address book are only
    // read after they tap the button and grant READ_CONTACTS, and are sent solely to find matches.
    val syncContacts: () -> Unit = {
        val generation = ++requestGeneration
        scope.launch {
            searching = true
            result = null
            actionError = null
            contactsMode = true
            try {
                val emails = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { readDeviceEmails(contactsContext) }
                val merged = org.json.JSONArray()
                var failure: ApiResult? = null
                val seen = HashSet<String>()
                for (chunk in emails.chunked(100)) {
                    if (generation != requestGeneration) return@launch
                    val response = api.matchContacts(chunk)
                    if (generation != requestGeneration) return@launch
                    if (!response.isSuccess) { failure = response; break }
                    val users = response.json?.optJSONArray("users") ?: continue
                    for (i in 0 until users.length()) {
                        val match = users.optJSONObject(i) ?: continue
                        if (seen.add(match.optString("id"))) merged.put(match)
                    }
                }
                if (generation == requestGeneration) {
                    result = failure ?: ApiResult(200, merged.toString(), JSONObject().put("users", merged))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                if (generation == requestGeneration) actionError = localizedExceptionError(failure, activeAppLanguage)
                    ?: appText("Check your connection and try again.", activeAppLanguage)
            } finally {
                if (generation == requestGeneration) searching = false
            }
        }
    }
    val contactsPermission = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) syncContacts()
        else actionError = appText("Contacts permission was declined. Nothing was read or uploaded.", activeAppLanguage)
    }
    val findFromContacts: () -> Unit = {
        contactsMode = true
        result = null
        actionError = null
        val granted = androidx.core.content.ContextCompat.checkSelfPermission(
            contactsContext, android.Manifest.permission.READ_CONTACTS
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (granted) syncContacts() else contactsPermission.launch(android.Manifest.permission.READ_CONTACTS)
    }
    val inviteFriends: () -> Unit = {
        val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, appText("Join me on HangOwler! Find me by my username and let's chat.", activeAppLanguage))
        }
        try {
            contactsContext.startActivity(android.content.Intent.createChooser(send, appText("Invite friends", activeAppLanguage)))
        } catch (failure: Exception) {
            actionError = localizedExceptionError(failure, activeAppLanguage)
                ?: appText("Check your connection and try again.", activeAppLanguage)
        }
    }

    val search: () -> Unit = {
        val searchTerm = query.trim()
        if (searchTerm.length >= 2) {
            val generation = ++requestGeneration
            scope.launch {
                searching = true
                result = null
                actionError = null
                contactsMode = false
                try {
                    val response = api.searchUsers(searchTerm)
                    if (generation == requestGeneration) result = response
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    if (generation == requestGeneration) actionError = localizedExceptionError(failure, activeAppLanguage)
                        ?: appText("Check your connection and try again.", activeAppLanguage)
                } finally {
                    if (generation == requestGeneration) searching = false
                }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        // The Contacts app bar is the only page heading; search is the first control.

        // One clean search control: full-width, easy to reach, and no separate oversized card.
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                requestGeneration += 1
                searching = false
                result = null
                actionError = null
                contactsMode = false
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = signedIn && !searching,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = LocalOwlPalette.current.lilac, unfocusedContainerColor = LocalOwlPalette.current.lilac,
                disabledContainerColor = LocalOwlPalette.current.lilac,
                focusedBorderColor = LocalOwlPalette.current.primary, unfocusedBorderColor = Color.Transparent, disabledBorderColor = Color.Transparent
            ),
            placeholder = { Text(appText("@username", activeAppLanguage), fontSize = 14.sp) },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = LocalOwlPalette.current.muted)
            },
            trailingIcon = {
                FilledIconButton(
                    onClick = search,
                    enabled = signedIn && query.trim().length >= 2 && !searching,
                    modifier = Modifier.size(42.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = LocalOwlPalette.current.primary,
                        contentColor = Color.White
                    )
                ) {
                    if (searching) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    else Icon(Icons.Filled.Search, contentDescription = appText("Find", activeAppLanguage))
                }
            },
            supportingText = {
                if (!signedIn) Text(appText("Sign in to find people", activeAppLanguage), color = LocalOwlPalette.current.muted)
            }
        )

        // A single pill switch keeps the two discovery sources obvious.
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = LocalOwlPalette.current.lilac,
            shape = RoundedCornerShape(50.dp)
        ) {
            Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(false, true).forEach { phoneContacts ->
                    val selectedMode = contactsMode == phoneContacts
                    Row(
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (selectedMode) LocalOwlPalette.current.primary else Color.Transparent)
                            .clickable(enabled = signedIn && !searching) {
                                if (phoneContacts) findFromContacts() else {
                                    requestGeneration += 1
                                    contactsMode = false
                                    result = null
                                    actionError = null
                                }
                            }.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            appText(if (phoneContacts) "Phone contacts" else "HangOwler users", activeAppLanguage),
                            color = if (selectedMode) Color.White else LocalOwlPalette.current.muted,
                            fontSize = 12.sp,
                            fontWeight = if (selectedMode) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // One quiet invite row; the privacy note is a single muted line instead of a card.
        Surface(
            onClick = inviteFriends,
            modifier = Modifier.fillMaxWidth(),
            color = Color.Transparent,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OrionMenuIcon(Icons.Filled.PersonAdd)
                Text(appText("Invite friends", activeAppLanguage), color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null, tint = LocalOwlPalette.current.muted)
            }
        }
        Text(
            appText("HangOwler checks the email addresses in your contacts for matching accounts and doesn't store them. You choose whether to allow access.", activeAppLanguage),
            color = LocalOwlPalette.current.muted, fontSize = 11.sp, lineHeight = 15.sp
        )

        when {
            !signedIn -> {
                EmptyPanel(appText("Sign in to find people", activeAppLanguage), appText("Your contacts and HangOwler user search will appear after you sign in.", activeAppLanguage))
            }
            searching && result == null -> {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(color = LocalOwlPalette.current.primary)
                        Text(appText("Loading contacts", activeAppLanguage), color = LocalOwlPalette.current.muted, fontSize = 13.sp)
                    }
                }
            }
            result == null -> {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptyPanel(
                        appText("Find your people", activeAppLanguage),
                        appText("Search by a public HangOwler username. Email addresses are never used as public usernames.", activeAppLanguage)
                    )
                }
            }
            result?.isSuccess != true -> {
                ErrorPanel(
                    appText("Search failed", activeAppLanguage),
                    localizedApiError(result, activeAppLanguage) ?: appText("Try again.", activeAppLanguage),
                    if (contactsMode) syncContacts else search
                )
            }
            else -> {
                val array = result?.json?.optJSONArray("users") ?: result?.json?.optJSONArray("results")
                if (array == null || array.length() == 0) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        if (contactsMode) EmptyPanel(
                            appText("No contacts on HangOwler yet", activeAppLanguage),
                            appText("None of your contacts have a discoverable HangOwler account yet. Invite them to join.", activeAppLanguage)
                        ) else EmptyPanel(
                            appText("No users found", activeAppLanguage),
                            appText("Try another username. Only discoverable HangOwler accounts appear here.", activeAppLanguage)
                        )
                    }
                } else {
                    val users = remember(result?.raw) { (0 until array.length()).mapNotNull { array.optJSONObject(it) } }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(top = 2.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text(
                                appText("HANGOWLER USERS", activeAppLanguage),
                                color = LocalOwlPalette.current.muted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                modifier = Modifier.padding(start = 4.dp, bottom = 3.dp)
                            )
                        }
                        items(users, key = { it.optString("id") }) { user ->
                            val username = user.optString("username")
                            val displayName = user.optString("displayName").ifBlank { username.ifBlank { "HangOwler user" } }
                            val userId = user.optString("id")
                            var userMenuExpanded by remember(userId) { mutableStateOf(false) }
                            Column(Modifier.fillMaxWidth().animateItem()) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier.size(46.dp).clip(CircleShape).background(LocalOwlPalette.current.lilac),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(displayName.take(1).uppercase(), color = LocalOwlPalette.current.primary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    }
                                    Spacer(Modifier.width(11.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(displayName, color = LocalOwlPalette.current.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                                        Text("@$username", color = LocalOwlPalette.current.muted, fontSize = 12.sp, maxLines = 1)
                                    }
                                    FilledTonalIconButton(
                                        enabled = !busy && username.isNotBlank(),
                                        onClick = {
                                            scope.launch {
                                                busy = true
                                                actionError = null
                                                try {
                                                    val created = api.createConversation(username, false)
                                                    if (created.isSuccess) {
                                                        val conversation = created.json?.optJSONObject("conversation")
                                                        val id = conversation?.optString("id").orEmpty()
                                                        if (id.isNotBlank()) openConversation(id, displayName)
                                                        else actionError = appText("Chat created, but its conversation ID was missing.", activeAppLanguage)
                                                    } else actionError = localizedApiError(created, activeAppLanguage)
                                                } catch (cancelled: CancellationException) {
                                                    throw cancelled
                                                } catch (failure: Exception) {
                                                    actionError = localizedExceptionError(failure, activeAppLanguage)
                                                        ?: appText("Check your connection and try again.", activeAppLanguage)
                                                } finally {
                                                    busy = false
                                                }
                                            }
                                        },
                                        modifier = Modifier.size(42.dp),
                                        shape = CircleShape
                                    ) {
                                        Icon(Icons.Filled.Chat, contentDescription = appText("Message contact", activeAppLanguage) + " $displayName", tint = LocalOwlPalette.current.primary)
                                    }
                                    Box {
                                        IconButton(onClick = { userMenuExpanded = true }, enabled = !busy) {
                                            Icon(Icons.Filled.MoreVert, contentDescription = appText("More contact actions", activeAppLanguage) + " $displayName", tint = LocalOwlPalette.current.muted)
                                        }
                                        DropdownMenu(
                                            expanded = userMenuExpanded,
                                            onDismissRequest = { userMenuExpanded = false },
                                            shape = RoundedCornerShape(18.dp),
                                            containerColor = LocalOwlPalette.current.surface
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(appText("Block user", activeAppLanguage), color = MaterialTheme.colorScheme.error) },
                                                onClick = {
                                                    userMenuExpanded = false
                                                    scope.launch {
                                                        busy = true
                                                        actionError = null
                                                        try {
                                                            val blocked = api.blockUser(userId)
                                                            if (blocked.isSuccess) {
                                                                if (contactsMode) syncContacts() else result = api.searchUsers(query.trim())
                                                            } else actionError = localizedApiError(blocked, activeAppLanguage)
                                                        } catch (cancelled: CancellationException) {
                                                            throw cancelled
                                                        } catch (failure: Exception) {
                                                            actionError = localizedExceptionError(failure, activeAppLanguage)
                                                                ?: appText("Check your connection and try again.", activeAppLanguage)
                                                        } finally {
                                                            busy = false
                                                        }
                                                    }
                                                },
                                                enabled = userId.isNotBlank() && !busy
                                            )
                                        }
                                    }
                                }
                                Divider(color = LocalOwlPalette.current.line.copy(alpha = 0.75f), thickness = 0.7.dp)
                            }
                        }
                    }
                }
            }
        }
        actionError?.let {
            Text(it, color = LocalOwlPalette.current.danger, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(vertical = 5.dp))
        }
        }
        FloatingActionButton(
            onClick = { creatingGroup = true; createdGroupId = null; inviteUsername = ""; groupTitle = ""; actionError = null },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            containerColor = LocalOwlPalette.current.primary,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Filled.Add, contentDescription = appText("Create group", activeAppLanguage))
        }
    }

    if (creatingGroup) {
        ModalBottomSheet(
            onDismissRequest = { if (!busy) creatingGroup = false },
            containerColor = LocalOwlPalette.current.surface,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            dragHandle = { BottomSheetDefaults.DragHandle(color = LocalOwlPalette.current.muted) }
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(LocalOwlPalette.current.lilac),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.GroupAdd, contentDescription = null, tint = LocalOwlPalette.current.primary, modifier = Modifier.size(24.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            appText(if (createdGroupId == null) "Create a group" else "Invite group members", activeAppLanguage),
                            color = LocalOwlPalette.current.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            appText(if (createdGroupId == null) "Choose a group name. You can invite members next. Groups support up to 250 participants." else "Invite people by their public HangOwler username. You can add more members later, up to 250 participants.", activeAppLanguage),
                            color = LocalOwlPalette.current.muted, fontSize = 12.sp, lineHeight = 17.sp
                        )
                    }
                }

                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(50.dp)).background(LocalOwlPalette.current.surfaceAlt).padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Create a group", "Invite group members").forEachIndexed { index, label ->
                        val active = if (createdGroupId == null) index == 0 else index == 1
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(50.dp))
                                .background(if (active) LocalOwlPalette.current.primary else Color.Transparent)
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                appText(label, activeAppLanguage),
                                color = if (active) Color.White else LocalOwlPalette.current.muted,
                                fontSize = 11.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (createdGroupId == null) {
                    OutlinedTextField(
                        value = groupTitle,
                        onValueChange = { groupTitle = it.take(60); actionError = null },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(appText("Group name", activeAppLanguage)) },
                        supportingText = { Text("${groupTitle.length}/60", color = LocalOwlPalette.current.muted) },
                        shape = RoundedCornerShape(20.dp)
                    )
                    FilledTonalButton(
                        onClick = {
                            scope.launch {
                                busy = true
                                actionError = null
                                try {
                                    val created = api.createConversation(groupTitle.trim(), true)
                                    if (created.isSuccess) {
                                        val conversation = created.json?.optJSONObject("conversation")
                                        val id = conversation?.optString("id").orEmpty()
                                        if (id.isNotBlank()) createdGroupId = id
                                        else actionError = appText("Group created, but its ID was missing.", activeAppLanguage)
                                    } else actionError = localizedApiError(created, activeAppLanguage)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (failure: Exception) {
                                    actionError = localizedExceptionError(failure, activeAppLanguage)
                                } finally { busy = false }
                            }
                        },
                        enabled = groupTitle.trim().isNotEmpty() && !busy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = LocalOwlPalette.current.primary, strokeWidth = 2.dp)
                        else Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (busy) appText("Creating…", activeAppLanguage) else appText("Create group", activeAppLanguage), fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    OutlinedTextField(
                        value = inviteUsername,
                        onValueChange = { inviteUsername = it.trim().removePrefix("@").take(24); actionError = null },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(appText("Member username", activeAppLanguage)) },
                        leadingIcon = { Text("@", color = LocalOwlPalette.current.primary, fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(20.dp)
                    )
                    Text(
                        appText("You can also finish now and invite members later.", activeAppLanguage),
                        color = LocalOwlPalette.current.muted, fontSize = 12.sp
                    )
                    FilledTonalButton(
                        onClick = {
                            scope.launch {
                                busy = true
                                actionError = null
                                try {
                                    val invited = api.inviteToGroup(createdGroupId!!, inviteUsername.trim())
                                    if (invited.isSuccess) inviteUsername = ""
                                    else actionError = localizedApiError(invited, activeAppLanguage)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (failure: Exception) {
                                    actionError = localizedExceptionError(failure, activeAppLanguage)
                                } finally { busy = false }
                            }
                        },
                        enabled = inviteUsername.matches(Regex("^[A-Za-z0-9_]{3,24}$")) && !busy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = LocalOwlPalette.current.primary, strokeWidth = 2.dp)
                        else Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (busy) appText("Inviting…", activeAppLanguage) else appText("Invite", activeAppLanguage), fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(
                        enabled = !busy,
                        onClick = {
                            val id = createdGroupId!!
                            creatingGroup = false
                            openConversation(id, groupTitle.trim())
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(appText("Done", activeAppLanguage), color = LocalOwlPalette.current.primary, fontWeight = FontWeight.SemiBold) }
                }

                actionError?.let {
                    Text(it, color = LocalOwlPalette.current.danger, fontSize = 12.sp, lineHeight = 17.sp)
                }

                TextButton(
                    enabled = !busy,
                    onClick = {
                        if (createdGroupId != null) {
                            val id = createdGroupId!!
                            creatingGroup = false
                            openConversation(id, groupTitle.trim())
                        } else creatingGroup = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        appText(if (createdGroupId == null) "Cancel" else "Finish later", activeAppLanguage),
                        color = LocalOwlPalette.current.muted
                    )
                }
            }
        }
    }
}


/** Round tinted icon tile used as the leading icon of menu rows (Orion-style menus). */
@Composable
internal fun OrionMenuIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, danger: Boolean = false) {
    val palette = LocalOwlPalette.current
    Box(
        Modifier.size(34.dp).clip(CircleShape).background(if (danger) palette.danger.copy(alpha = 0.12f) else palette.lilac),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = if (danger) palette.danger else palette.primary, modifier = Modifier.size(18.dp)) }
}


/** Decodes a picture at roughly screen size so large photos do not freeze the chat while it scrolls. */
internal fun decodeSampledBitmap(bytes: ByteArray?, path: String?, maxSide: Int): android.graphics.Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    if (bytes != null) BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds) else if (path != null) BitmapFactory.decodeFile(path, bounds) else return null
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxSide || bounds.outHeight / (sample * 2) >= maxSide) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return if (bytes != null) BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) else BitmapFactory.decodeFile(path, options)
}
