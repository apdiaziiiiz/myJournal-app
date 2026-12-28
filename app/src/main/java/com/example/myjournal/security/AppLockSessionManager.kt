package com.example.myjournal.security

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.myjournal.domain.model.LockBehavior
import com.example.myjournal.domain.model.UserProfile
import com.example.myjournal.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the in-memory unlock session for MyJournal using [ProcessLifecycleOwner].
 *
 * Session policy:
 * - Fresh process start: [_isUnlocked] always begins as `false`, so the app locks after any
 *   cold launch or OS process termination regardless of whether `onDestroy()` was called.
 * - [LockBehavior.IMMEDIATELY]: Locks in [onStop] whenever the entire application moves to the
 *   background (switching apps, pressing Home, locking the device). Navigating between Compose
 *   screens and configuration changes (screen rotation) do not trigger ProcessLifecycleOwner.onStop.
 * - [LockBehavior.WHEN_APP_CLOSES]: Does NOT lock in [onStop], keeping the user unlocked across
 *   temporary app switches while the process remains alive. Locks when the user explicitly finishes
 *   the root Activity ([onAppExplicitlyClosed]) or when the process is terminated/recreated.
 *
 * Limitation: Android cannot reliably distinguish every user-initiated app closure (e.g., swipe
 * away from Recents or force-stop) from OS background termination. Relying on fresh-process
 * initialization guarantees locking on the next launch after any termination.
 */
@Singleton
class AppLockSessionManager @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository
) : DefaultLifecycleObserver {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val started = AtomicBoolean(false)

    private var currentProfile: UserProfile = UserProfile()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    fun start() {
        if (!started.compareAndSet(false, true)) return

        scope.launch {
            preferencesRepository.getUserProfile().collect { profile ->
                currentProfile = profile
            }
        }

        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    fun unlock() {
        _isUnlocked.value = true
    }

    fun lock() {
        _isUnlocked.value = false
    }

    override fun onStop(owner: LifecycleOwner) {
        if (currentProfile.isJournalLocked && currentProfile.lockBehavior == LockBehavior.IMMEDIATELY) {
            lock()
        }
    }

    /**
     * Best-effort lock hook when the root Activity is explicitly finished (e.g., Back button out
     * of the app) rather than recreated for a configuration change.
     */
    fun onAppExplicitlyClosed() {
        if (currentProfile.isJournalLocked && currentProfile.lockBehavior == LockBehavior.WHEN_APP_CLOSES) {
            lock()
        }
    }
}
