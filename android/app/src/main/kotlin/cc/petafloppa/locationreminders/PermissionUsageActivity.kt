package cc.petafloppa.locationreminders

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle

class PermissionUsageActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val permissionGroup = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            intent?.getStringExtra(Intent.EXTRA_PERMISSION_GROUP_NAME)
        } else {
            null
        }

        val (title, message) = buildRationale(permissionGroup)

        val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val dialogTheme = if (isDark) {
            android.R.style.Theme_DeviceDefault_Dialog_Alert
        } else {
            android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
        }

        AlertDialog.Builder(this, dialogTheme)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok) { _, _ -> finish() }
            .setNeutralButton("Privacy Policy") { _, _ ->
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://support.sominemo.com/article/en/knopyt-privacy")
                    )
                )
                finish()
            }
            .setOnDismissListener { finish() }
            .show()
    }

    private fun buildRationale(permissionGroup: String?): Pair<String, String> {
        return when (permissionGroup) {
            Manifest.permission_group.LOCATION -> Pair(
                "How Knopyt uses Location",
                "• Foreground location: Centers the map on your current location when picking a place for a reminder.\n\n" +
                    "• Background location: Monitors your saved geofences so Knopyt can notify you when you approach a chosen location, even when the app is closed.\n\n" +
                    "Your location is processed on-device and is never sent to developer servers."
            )

            Manifest.permission_group.NOTIFICATIONS -> Pair(
                "How Knopyt uses Notifications",
                "Knopyt uses notifications to alert you when you approach a saved reminder location."
            )

            else -> Pair(
                "How Knopyt uses permissions",
                "• Location (foreground): Centers the map on your current location when creating a reminder.\n\n" +
                    "• Background location: Monitors your saved geofences to trigger reminders when you approach a place, even when the app is closed.\n\n" +
                    "• Notifications: Alerts you when a location reminder is triggered.\n\n" +
                    "All reminders and location checks stay on your device."
            )
        }
    }
}
