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
            key = key, packageName = "com.android.systemui", appName = context.getString(R.string.demo_app_system),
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
            IslandEvent.PLUGGED_IN -> battery("battery_plugged_in", context.getString(R.string.demo_battery_state_plugged_in), "78%")
            IslandEvent.PLUGGED_OUT -> battery("battery_plugged_out", context.getString(R.string.demo_battery_state_unplugged), "78%")
            IslandEvent.FULLY_CHARGED -> battery("battery_full", context.getString(R.string.demo_battery_state_fully_charged), "100%")
            IslandEvent.LOW_BATTERY -> battery("battery_low", context.getString(R.string.demo_battery_state_low), "15%")
            IslandEvent.BATTERY_SAVER -> battery("battery_saver", context.getString(R.string.demo_battery_state_saver), "18%")

            IslandEvent.WIFI -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "Wi-Fi",
                title = context.getString(R.string.demo_wifi_network_name), text = context.getString(R.string.demo_usb_status_connected), category = "wifi",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.VPN -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "VPN",
                title = context.getString(R.string.demo_vpn_status_connected), text = context.getString(R.string.demo_vpn_location), category = "vpn",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.WIFI_DISCONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "Wi-Fi",
                title = context.getString(R.string.demo_wifi_network_name), text = context.getString(R.string.demo_usb_status_disconnected), category = "wifi_disconnected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.VPN_DISCONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "VPN",
                title = context.getString(R.string.demo_vpn_status_disconnected), text = context.getString(R.string.demo_vpn_note_traffic_unprotected), category = "vpn_disconnected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.USB_CONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "USB",
                title = context.getString(R.string.demo_usb_device), text = context.getString(R.string.demo_usb_status_connected), category = "usb_connected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.USB_DISCONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = "USB",
                title = context.getString(R.string.demo_usb_device), text = context.getString(R.string.demo_usb_status_disconnected), category = "usb_disconnected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.HEADPHONES_CONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.demo_headphone_device),
                title = context.getString(R.string.demo_headphone_wired), text = context.getString(R.string.demo_usb_status_connected), category = "headphones_connected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.HEADPHONES_DISCONNECTED -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.demo_headphone_device),
                title = context.getString(R.string.demo_headphone_wired), text = context.getString(R.string.demo_usb_status_disconnected), category = "headphones_disconnected",
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.BLUETOOTH -> IslandNotification(
                key = key, packageName = "com.android.bluetooth", appName = context.getString(R.string.demo_bluetooth_device),
                title = context.getString(R.string.demo_bluetooth_wireless_earbuds), text = context.getString(R.string.demo_bluetooth_status_battery), progress = 82, progressMax = 100,
                mode = IslandMode.Bluetooth, timeMillis = now
            )
            IslandEvent.HOTSPOT -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.demo_hotspot_device),
                title = context.getString(R.string.demo_hotspot_state_on), text = context.getString(R.string.demo_hotspot_devices_connected),
                actionIntents = listOf(button(context.getString(R.string.demo_hotspot_action_turn_off))),
                mode = IslandMode.Hotspot, timeMillis = now
            )

            IslandEvent.CALL -> IslandNotification(
                key = key, packageName = "com.google.android.dialer", appName = context.getString(R.string.demo_call_app_phone),
                title = context.getString(R.string.demo_call_caller_name), text = context.getString(R.string.demo_call_state_incoming),
                actionIntents = listOf(button(context.getString(R.string.demo_call_action_decline)), button(context.getString(R.string.demo_call_action_answer))),
                mode = IslandMode.IncomingCall, timeMillis = now
            )
            IslandEvent.MUSIC -> IslandNotification(
                key = key, packageName = "com.spotify.music", appName = context.getString(R.string.demo_music_app),
                title = context.getString(R.string.demo_music_song_title), text = "M83",
                actionIntents = listOf(button(context.getString(R.string.demo_music_action_previous)), button(context.getString(R.string.demo_action_pause_timer)), button(context.getString(R.string.gesture_action_next))),
                mediaPositionMs = 92_000L, mediaDurationMs = 243_000L, mediaIsPlaying = true,
                mode = IslandMode.Music, timeMillis = now
            )
            IslandEvent.NOTIFICATION -> IslandNotification(
                key = key, packageName = "com.google.android.apps.messaging", appName = context.getString(R.string.demo_messages_app),
                title = context.getString(R.string.demo_messages_sender_name), text = context.getString(R.string.demo_messages_preview),
                bigText = context.getString(R.string.demo_messages_big_text),
                mode = IslandMode.Notification, timeMillis = now
            )
            IslandEvent.NAVIGATION -> IslandNotification(
                key = key, packageName = "com.google.android.apps.maps", appName = context.getString(R.string.demo_maps_app),
                title = context.getString(R.string.demo_maps_guidance), text = context.getString(R.string.demo_maps_route_summary),
                mode = IslandMode.Navigation, timeMillis = now
            )
            IslandEvent.LIVE_ACTIVITY -> IslandNotification(
                key = key, packageName = "com.demo.delivery", appName = context.getString(R.string.demo_delivery_app),
                title = context.getString(R.string.demo_delivery_state_arriving), text = context.getString(R.string.demo_delivery_courier_eta),
                progress = 60, progressMax = 100,
                mode = IslandMode.LiveActivity, timeMillis = now
            )

            IslandEvent.DOWNLOAD -> transfer(
                TransferKind.DOWNLOAD, "com.android.chrome", context.getString(R.string.demo_chrome_app),
                context.getString(R.string.demo_download_file_name), "62% • 4.2 MB/s", 62, context.getString(R.string.demo_download_progress_detail)
            )
            IslandEvent.UPLOAD -> transfer(
                TransferKind.UPLOAD, "com.google.android.apps.photos", context.getString(R.string.demo_photos_app),
                context.getString(R.string.demo_upload_state_photos), "35% • 1.8 MB/s", 35, context.getString(R.string.demo_upload_progress_detail)
            )
            IslandEvent.BACKUP -> transfer(
                TransferKind.BACKUP, "com.whatsapp", context.getString(R.string.demo_whatsapp_app),
                context.getString(R.string.demo_backup_state_chats), "48%", 48, ""
            )
            IslandEvent.FILE_COPY_MOVE -> transfer(
                TransferKind.COPY_MOVE, "com.google.android.apps.nbu.files", context.getString(R.string.demo_files_app_copy),
                context.getString(R.string.demo_copy_state_items), "71%", 71, ""
            )
            IslandEvent.FILE_DELETE -> transfer(
                TransferKind.DELETE, "com.google.android.apps.nbu.files", context.getString(R.string.demo_files_app_copy),
                context.getString(R.string.demo_delete_state_files), context.getString(R.string.demo_state_please_wait), 0, ""
            )
            IslandEvent.APP_INSTALL -> transfer(
                TransferKind.INSTALL, "com.android.vending", context.getString(R.string.demo_play_store_app),
                context.getString(R.string.demo_install_state_app), "55%", 55, ""
            )

            IslandEvent.FLASHLIGHT -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.demo_flashlight_app),
                title = context.getString(R.string.demo_flashlight_state_on), text = context.getString(R.string.demo_flashlight_hint_tap_to_turn_off),
                actionIntents = listOf(button(context.getString(R.string.demo_flashlight_action_turn_off))),
                mode = IslandMode.Flashlight, timeMillis = now
            )
            IslandEvent.SCREEN_RECORDING -> IslandNotification(
                key = key, packageName = "com.android.systemui", appName = context.getString(R.string.demo_screen_recorder_app),
                title = context.getString(R.string.demo_screen_recording_state), text = context.getString(R.string.demo_screen_recording_timer),
                actionIntents = listOf(button(context.getString(R.string.demo_action_pause_timer)), button(context.getString(R.string.faceid_action_stop))),
                mode = IslandMode.ScreenRecording, timeMillis = now - 12_000L
            )
            IslandEvent.AUDIO_RECORDING -> IslandNotification(
                key = key, packageName = "com.google.android.apps.recorder", appName = context.getString(R.string.demo_recorder_app),
                title = context.getString(R.string.demo_label_voice_recording), text = context.getString(R.string.demo_state_recording_elapsed),
                actionIntents = listOf(button(context.getString(R.string.demo_action_pause_timer)), button(context.getString(R.string.faceid_action_stop))),
                mode = IslandMode.AudioRecording, timeMillis = now - 8_000L
            )
            IslandEvent.TIMER -> IslandNotification(
                key = key, packageName = "com.google.android.deskclock", appName = context.getString(R.string.demo_item_clock),
                title = context.getString(R.string.demo_item_timer), text = "05:00",
                actionIntents = listOf(button(context.getString(R.string.demo_action_pause_timer)), button(context.getString(R.string.faceid_action_stop))),
                mode = IslandMode.Timer, timeMillis = now + 300_000L
            )
            IslandEvent.STOPWATCH -> IslandNotification(
                key = key, packageName = "com.google.android.deskclock", appName = context.getString(R.string.demo_item_clock),
                title = context.getString(R.string.demo_item_stopwatch), text = context.getString(R.string.demo_state_running),
                actionIntents = listOf(button(context.getString(R.string.demo_action_lap)), button(context.getString(R.string.demo_action_pause_timer)), button(context.getString(R.string.demo_action_reset))),
                mode = IslandMode.Stopwatch, timeMillis = now - 45_000L
            )

            IslandEvent.FACE_UNLOCK -> null
        }
    }
}
