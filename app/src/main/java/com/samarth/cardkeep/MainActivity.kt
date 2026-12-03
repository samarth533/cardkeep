package com.samarth.cardkeep

import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Fingerprint / phone-PIN gate for sensitive details (full number, CVV, PIN, secret key).
 * - [verify]: one check for one reveal (asked again every time details are shown).
 * - [unlock]: "Unlock all" from the header; no more checks until locked or the app leaves the screen.
 * Locking changes [epoch] so every open card hides its details.
 */
class Gate(private val activity: FragmentActivity) {
    var unlocked by mutableStateOf(false)
        private set
    var epoch by mutableIntStateOf(0)
        private set
    var noScreenLock by mutableStateOf(false)
        private set

    /** "Unlock all" lasts this long, then locks by itself. */
    val autoLockMs = 60_000L
    var unlockedAt by mutableLongStateOf(0L)
        private set
    private val handler = Handler(Looper.getMainLooper())
    private val autoLock = Runnable { if (unlocked) lock() }

    private fun unlockAllNow() {
        unlocked = true
        unlockedAt = SystemClock.elapsedRealtime()
        handler.removeCallbacks(autoLock)
        handler.postDelayed(autoLock, autoLockMs)
    }

    var authenticating = false
        private set
    private var pending: (() -> Unit)? = null
    private var pendingUnlocksAll = false

    private val authenticators =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) BIOMETRIC_STRONG or DEVICE_CREDENTIAL
        else BIOMETRIC_WEAK or DEVICE_CREDENTIAL

    // Must be created while the activity is being created.
    private val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                authenticating = false
                if (pendingUnlocksAll) unlockAllNow()
                pending?.invoke()
                pending = null
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                authenticating = false
                pending = null
                val userCancelled = errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                    errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON || errorCode == BiometricPrompt.ERROR_CANCELED
                if (!userCancelled) Toast.makeText(activity, errString, Toast.LENGTH_SHORT).show()
            }
        })

    /** One-off check for a single reveal. Skipped while everything is unlocked from the header. */
    fun verify(onSuccess: () -> Unit) = ask(onSuccess, unlockAll = false)

    /** "Unlock all": one check, then details open freely until locked again. */
    fun unlock(onSuccess: () -> Unit = {}) = ask(onSuccess, unlockAll = true)

    private fun ask(onSuccess: () -> Unit, unlockAll: Boolean) {
        if (unlocked) {
            onSuccess(); return
        }
        if (authenticating) return
        when (BiometricManager.from(activity).canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                pending = onSuccess
                pendingUnlocksAll = unlockAll
                authenticating = true
                prompt.authenticate(
                    BiometricPrompt.PromptInfo.Builder()
                        .setTitle(if (unlockAll) "Unlock all cards" else "Show card details")
                        .setSubtitle("Confirm it's you")
                        .setAllowedAuthenticators(authenticators)
                        .build()
                )
            }
            else -> {
                // The phone has no screen lock at all, so there is nothing to verify against.
                noScreenLock = true
                if (unlockAll) unlockAllNow()
                onSuccess()
            }
        }
    }

    fun lock() {
        handler.removeCallbacks(autoLock)
        unlocked = false
        epoch++
    }
}

val LocalGate = staticCompositionLocalOf<Gate> { error("Gate not provided") }

class MainActivity : FragmentActivity() {
    private val vm: VaultViewModel by viewModels()
    private lateinit var gate: Gate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No screenshots, screen recording, or preview in the recent-apps switcher.
        if (!BuildConfig.DEMO) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }

        gate = Gate(this)
        // Decide before the first frame, so a fresh install opens straight into the intro.
        val startWithIntro = !Onboarding.done(this) && !Store(this).hasAnyData()
        Reminders.schedule(this)
        vm.start()

        setContent {
            CardKeepTheme {
                CompositionLocalProvider(LocalGate provides gate) {
                    MainScreen(vm, gate.noScreenLock && !BuildConfig.DEMO, startWithIntro)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        vm.syncIfStale()
    }

    override fun onStop() {
        super.onStop()
        // Leaving the app locks details again (but not while the system PIN screen is up).
        if (!isChangingConfigurations && !gate.authenticating) gate.lock()
    }
}
