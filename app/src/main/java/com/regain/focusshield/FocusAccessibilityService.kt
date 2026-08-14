package com.regain.focusshield

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class FocusAccessibilityService : AccessibilityService() {

    private val alwaysAllowedPackages = mutableSetOf(
        "com.regain.focusshield",
        "com.android.systemui"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        // Resolve the phone, SMS and camera handlers on this device instead of
        // relying on one manufacturer's package names.
        addResolvedPackages(Intent(Intent.ACTION_DIAL))
        addResolvedPackages(Intent(Intent.ACTION_SENDTO).apply { data = android.net.Uri.parse("smsto:") })
        addResolvedPackages(Intent("android.media.action.IMAGE_CAPTURE"))
        // Keep common launchers available so the user can navigate normally.
        addResolvedPackages(Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        })
    }

    private fun addResolvedPackages(intent: Intent) {
        try {
            packageManager.queryIntentActivities(intent, 0).forEach {
                alwaysAllowedPackages.add(it.activityInfo.packageName)
            }
        } catch (_: Exception) {
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!Prefs.enabled(this)) return
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString() ?: return
        if (pkg in alwaysAllowedPackages) return
        if (pkg in Prefs.allowed(this)) return

        // Only block normal launchable user apps.
        if (packageManager.getLaunchIntentForPackage(pkg) == null) return

        try {
            val intent = Intent(this, BlockActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    override fun onInterrupt() = Unit
}
