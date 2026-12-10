/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.util
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.data.INotificationRepository
import com.agupta07505.smartisland.model.IslandEvent
import com.agupta07505.smartisland.model.IslandMode
import com.agupta07505.smartisland.model.IslandNotification
import com.agupta07505.smartisland.model.IslandNotificationAction
import com.agupta07505.smartisland.model.TransferKind
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Sample cards for the Demo tab, posted straight into the notification repository; nothing touches the system shade.
 * Demo keys all start with [KEY_PREFIX].
 *
 * Demo cards follow the same rules as real ones: an event switched off on the Home tab is not shown, and short
 * events (plug-in, Wi-Fi, ...) leave by themselves after their usual time.
 */
object DemoEvents {
    const val KEY_PREFIX = "demo_"
    private const val NOOP_ACTION = "com.agupta07505.smartisland.action.DEMO_NOOP"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val dismissJobs = ConcurrentHashMap<String, Job>()

    /** Events that have a sample card. Face ID is an animation, not a card, so it still lists here and returns none. */
    val available: List<IslandEvent> = IslandEvent.entries.toList()

    fun isDemoKey(key: String): Boolean = key.startsWith(KEY_PREFIX)

    /** Posts the sample card for [event], replacing the previous sample of the same event. */
    fun show(
        context: Context,
        repo: INotificationRepository,
        event: IslandEvent,
        autoExpand: Boolean = true,
        batteryWarningMs: Long = IslandTimings.BATTERY_WARNING_CARD_MS
    ) {
        // The Face ID scan is not a card: the Demo tab starts it directly (see DemoSection).
        if (event == IslandEvent.FACE_UNLOCK) return
        val card = build(context, event) ?: return
        dismissJobs.remove(card.key)?.cancel()
        repo.postNotification(card, autoExpand = autoExpand)
        val lifetime = lifetimeMs(event, batteryWarningMs)
        if (lifetime > 0L) {
            dismissJobs[card.key] = scope.launch {
                delay(lifetime)
                repo.removeNotification(card.key)
                dismissJobs.remove(card.key)
            }
        }
    }

    fun clear(repo: INotificationRepository, event: IslandEvent) {
        val key = keyFor(event)
        dismissJobs.remove(key)?.cancel()
        repo.removeNotification(key)
    }

    fun clearAll(repo: INotificationRepository) {
        dismissJobs.values.forEach { it.cancel() }
        dismissJobs.clear()
        repo.notifications.value.filter { isDemoKey(it.key) }.forEach { repo.removeNotification(it.key) }
    }

    fun keyFor(event: IslandEvent): String = KEY_PREFIX + event.id

    internal fun lifetimeMs(
        event: IslandEvent,
        batteryWarningMs: Long = IslandTimings.BATTERY_WARNING_CARD_MS
    ): Long = when (event) {
        IslandEvent.PLUGGED_IN -> IslandTimings.PLUGGED_IN_CARD_MS
        IslandEvent.PLUGGED_OUT -> IslandTimings.UNPLUGGED_CARD_MS
        IslandEvent.LOW_BATTERY, IslandEvent.BATTERY_SAVER, IslandEvent.FULLY_CHARGED -> batteryWarningMs
        IslandEvent.WIFI, IslandEvent.VPN, IslandEvent.USB_CONNECTED, IslandEvent.HEADPHONES_CONNECTED ->
            IslandTimings.CONNECTIVITY_CARD_MS
        IslandEvent.WIFI_DISCONNECTED, IslandEvent.VPN_DISCONNECTED,
        IslandEvent.USB_DISCONNECTED, IslandEvent.HEADPHONES_DISCONNECTED -> IslandTimings.DISCONNECT_CARD_MS
        else -> 0L
    }

    private fun noop(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(NOOP_ACTION).setPackage(context.packageName),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun build(context: Context, event: IslandEvent): IslandNotification? {
        val now = System.currentTimeMillis()
        val key = keyFor(event)
        val pi = noop(context)
        fun button(title: String) = IslandNotificationAction(title = title, pendingIntent = pi)
        fun battery(category: String, title: String, text: String) = IslandNotification(
            key = key, packageName = "com.android.systemui", appName = context.getString(R.string.de_001),
            title = title, text = text, category = category, mode = IslandMode.Battery, timeMillis = now
        )
        fun transfer(
            kind: TransferKind, pkg: String, app: String, title: String, text: String,
            progress: Int, detail: String
        ) = IslandNotification(
            key = key, packageName = pkg, appName = app, title = title, text = text,
            progress = progress, progressMax = if (progress > 0) 100 else 0,
            mode = IslandMode.DownloadUpload, transferKind = kind, transferDetail = detail, timeMillis = now
        )

        return when (event) {
            IslandEvent.PLUGGED_IN -> battery("battery_plugged_in", context.getString(R.string.de_002), "78%")
            IslandEvent.PLUGGED_OUT -> battery("battery_plugged_out", context.getString(R.string.de_003), "78%")
            IslandEvent.FULLY_CHARGED -> battery("battery_full", context.getString(R.string.de_004), "100%")
            IslandEvent.LOW_BATTERY -> battery("battery_low", context.getString(R.string.de_005), "15%")
            IslandEvent.BATTERY_SAVER -> battery("battery_saver", context.getString(R.string.de_006), "18%")

            IslandEvent.WIFI -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "Wi-Fi",
                title = context.getString(R.string.de_007), text = context.getString(R.string.de_008), category = "wifi",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.VPN -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "VPN",
                title = context.getString(R.string.de_009), text = context.getString(R.string.de_010), category = "vpn",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.WIFI_DISCONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "Wi-Fi",
                title = context.getString(R.string.de_011), text = context.getString(R.string.de_012), category = "wifi_disconnected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.VPN_DISCONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "VPN",
                title = context.getString(R.string.de_013), text = context.getString(R.string.de_014), category = "vpn_disconnected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.USB_CONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "USB",
                title = context.getString(R.string.de_015), text = context.getString(R.string.de_016), category = "usb_connected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.USB_DISCONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "USB",
                title = context.getString(R.string.de_017), text = context.getString(R.string.de_018), category = "usb_disconnected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.HEADPHONES_CONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.de_019),
                title = context.getString(R.string.de_020), text = context.getString(R.string.de_021), category = "headphones_connected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.HEADPHONES_DISCONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.de_022),
                title = context.getString(R.string.de_023), text = context.getString(R.string.de_024), category = "headphones_disconnected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.BLUETOOTH -> IslandNotification(
                key = key, packageName = "com.android.bluetooth", appName = context.getString(R.string.de_025),
                title = context.getString(R.string.de_026), text = context.getString(R.string.de_027), progress = 82, progressMax = 100,
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.HOTSPOT -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.de_028),
                title = context.getString(R.string.de_029), text = context.getString(R.string.de_030),
                actionIntents = listOf(button(context.getString(R.string.de_031))),
                mode = IslandMode.Hotspot, timeMillis = now
            )

            IslandEvent.CALL -> IslandNotification(
                key = key, packageName = "com.google.android.dialer", appName = context.getString(R.string.de_032),
                title = context.getString(R.string.de_033), text = context.getString(R.string.de_034),
                actionIntents = listOf(button(context.getString(R.string.de_035)), button(context.getString(R.string.de_036))),
                mode = IslandMode.IncomingCall, timeMillis = now
            )
            IslandEvent.MUSIC -> IslandNotification(
                key = key, packageName = "com.spotify.music", appName = context.getString(R.string.de_037),
                title = context.getString(R.string.de_038), text = "M83",
                actionIntents = listOf(button(context.getString(R.string.de_039)), button(context.getString(R.string.de_040)), button(context.getString(R.string.de_041))),
                mediaPositionMs = 92_000L, mediaDurationMs = 243_000L, mediaIsPlaying = true,
                mode = IslandMode.Music, timeMillis = now
            )
            IslandEvent.NOTIFICATION -> IslandNotification(
                key = key, packageName = "com.google.android.apps.messaging", appName = context.getString(R.string.de_042),
                title = context.getString(R.string.de_043), text = context.getString(R.string.de_044),
                bigText = context.getString(R.string.de_045),
                mode = IslandMode.Notification, timeMillis = now
            )
            IslandEvent.NAVIGATION -> IslandNotification(
                key = key, packageName = "com.google.android.apps.maps", appName = context.getString(R.string.de_046),
                title = context.getString(R.string.de_047), text = context.getString(R.string.de_048),
                mode = IslandMode.Navigation, timeMillis = now
            )
            IslandEvent.LIVE_ACTIVITY -> IslandNotification(
                key = key, packageName = "com.demo.delivery", appName = context.getString(R.string.de_049),
                title = context.getString(R.string.de_050), text = context.getString(R.string.de_051),
                progress = 60, progressMax = 100,
                mode = IslandMode.LiveActivity, timeMillis = now
            )

            IslandEvent.DOWNLOAD -> transfer(
                TransferKind.DOWNLOAD, "com.android.chrome", context.getString(R.string.de_052),
                context.getString(R.string.de_053), "62% • 4.2 MB/s", 62, context.getString(R.string.de_054)
            )
            IslandEvent.UPLOAD -> transfer(
                TransferKind.UPLOAD, "com.google.android.apps.photos", context.getString(R.string.de_055),
                context.getString(R.string.de_056), "35% • 1.8 MB/s", 35, context.getString(R.string.de_057)
            )
            IslandEvent.BACKUP -> transfer(
                TransferKind.BACKUP, "com.whatsapp", context.getString(R.string.de_058),
                context.getString(R.string.de_059), "48%", 48, ""
            )
            IslandEvent.FILE_COPY_MOVE -> transfer(
                TransferKind.COPY_MOVE, "com.google.android.apps.nbu.files", context.getString(R.string.de_060),
                context.getString(R.string.de_061), "71%", 71, ""
            )
            IslandEvent.FILE_DELETE -> transfer(
                TransferKind.DELETE, "com.google.android.apps.nbu.files", context.getString(R.string.de_062),
                context.getString(R.string.de_063), context.getString(R.string.de_064), 0, ""
            )
            IslandEvent.APP_INSTALL -> transfer(
                TransferKind.INSTALL, "com.android.vending", context.getString(R.string.de_065),
                context.getString(R.string.de_066), "55%", 55, ""
            )

            IslandEvent.FLASHLIGHT -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.de_067),
                title = context.getString(R.string.de_068), text = context.getString(R.string.de_069),
                actionIntents = listOf(button(context.getString(R.string.de_070))),
                mode = IslandMode.Flashlight, timeMillis = now
            )
            IslandEvent.SCREEN_RECORDING -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.de_071),
                title = context.getString(R.string.de_072), text = context.getString(R.string.de_073),
                actionIntents = listOf(button(context.getString(R.string.de_074)), button(context.getString(R.string.de_075))),
                mode = IslandMode.ScreenRecording, timeMillis = now - 12_000L
            )
            IslandEvent.AUDIO_RECORDING -> IslandNotification(
                key = key, packageName = "com.google.android.apps.recorder", appName = context.getString(R.string.de_076),
                title = context.getString(R.string.de_077), text = context.getString(R.string.de_078),
                actionIntents = listOf(button(context.getString(R.string.de_079)), button(context.getString(R.string.de_080))),
                mode = IslandMode.AudioRecording, timeMillis = now - 8_000L
            )
            IslandEvent.TIMER -> IslandNotification(
                key = key, packageName = "com.google.android.deskclock", appName = context.getString(R.string.de_081),
                title = context.getString(R.string.de_082), text = "05:00",
                actionIntents = listOf(button(context.getString(R.string.de_083)), button(context.getString(R.string.de_084))),
                mode = IslandMode.Timer, timeMillis = now + 300_000L
            )
            IslandEvent.STOPWATCH -> IslandNotification(
                key = key, packageName = "com.google.android.deskclock", appName = context.getString(R.string.de_085),
                title = context.getString(R.string.de_086), text = context.getString(R.string.de_087),
                actionIntents = listOf(button(context.getString(R.string.de_088)), button(context.getString(R.string.de_089)), button(context.getString(R.string.de_090))),
                mode = IslandMode.Stopwatch, timeMillis = now - 45_000L
            )

            IslandEvent.FACE_UNLOCK -> null
        }
    }
}
