package com.example.myjournal.domain.model

enum class AppThemeMode {
    LIGHT, BLACK, FOREST, OCEAN, LAVENDER, ROSE, SAND, SYSTEM, DARK
}

/**
 * Defines when MyJournal should require authentication again after being unlocked.
 *
 * - [IMMEDIATELY]: Locks whenever the app moves to the background (via ProcessLifecycleOwner onStop).
 * - [WHEN_APP_CLOSES]: Remains unlocked across temporary app switches while the process stays alive.
 *   Locks on explicit Activity finish (isFinishing && !isChangingConfigurations) and on every fresh
 *   process start (cold launch / OS process termination). Note: Android cannot guarantee callbacks
 *   for every user-initiated force-stop or swipe-away, so starting locked in a new process is the
 *   primary enforcement mechanism.
 */
enum class LockBehavior(val title: String, val description: String) {
    IMMEDIATELY(
        title = "Immediately",
        description = "Lock whenever you leave the app or switch to another app."
    ),
    WHEN_APP_CLOSES(
        title = "When App Closes",
        description = "Stay unlocked when switching apps. Lock when the app closes or restarts."
    )
}

data class UserProfile(
    val username: String = "",
    val profilePictureUri: String? = null,
    val isJournalLocked: Boolean = true,
    val pinCode: String = "",
    val pinLength: Int = 4,
    val isBiometricEnabled: Boolean = false,
    val lockBehavior: LockBehavior = LockBehavior.WHEN_APP_CLOSES,
    val autoLockTimeoutMinutes: Int = 5,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val isSetupCompleted: Boolean = false
)
