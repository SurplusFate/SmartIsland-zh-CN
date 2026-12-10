/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.model
import com.agupta07505.smartisland.R

/**
 * Every activity the island can show, each with its own switch. `id` is persisted in
 * SmartIslandSettings.disabledEvents; `label` is the long description (Demo tab), `shortLabel` fits a Home tile.
 */
enum class IslandEvent(
    val id: String,
    val labelRes: Int,
    val shortRes: Int,
    val group: String,
    val groupRes: Int
) {
    PLUGGED_IN("battery_plugged_in", R.string.ev_001_label, R.string.ev_001_short, "Power", R.string.ev_grp_Power),
    PLUGGED_OUT("battery_plugged_out", R.string.ev_002_label, R.string.ev_002_short, "Power", R.string.ev_grp_Power),
    FULLY_CHARGED("battery_full", R.string.ev_003_label, R.string.ev_003_short, "Power", R.string.ev_grp_Power),
    LOW_BATTERY("battery_low", R.string.ev_004_label, R.string.ev_004_short, "Power", R.string.ev_grp_Power),
    BATTERY_SAVER("battery_saver", R.string.ev_005_label, R.string.ev_005_short, "Power", R.string.ev_grp_Power),

    WIFI("wifi", R.string.ev_006_label, R.string.ev_006_short, "Connectivity", R.string.ev_grp_Connectivity),
    VPN("vpn", R.string.ev_007_label, R.string.ev_007_short, "Connectivity", R.string.ev_grp_Connectivity),
    WIFI_DISCONNECTED("wifi_disconnected", R.string.ev_008_label, R.string.ev_008_short, "Connectivity", R.string.ev_grp_Connectivity),
    VPN_DISCONNECTED("vpn_disconnected", R.string.ev_009_label, R.string.ev_009_short, "Connectivity", R.string.ev_grp_Connectivity),
    BLUETOOTH("bluetooth", R.string.ev_010_label, R.string.ev_010_short, "Connectivity", R.string.ev_grp_Connectivity),
    USB_CONNECTED("usb_connected", R.string.ev_011_label, R.string.ev_011_short, "Connectivity", R.string.ev_grp_Connectivity),
    USB_DISCONNECTED("usb_disconnected", R.string.ev_012_label, R.string.ev_012_short, "Connectivity", R.string.ev_grp_Connectivity),
    HEADPHONES_CONNECTED("headphones_connected", R.string.ev_013_label, R.string.ev_013_short, "Connectivity", R.string.ev_grp_Connectivity),
    HEADPHONES_DISCONNECTED("headphones_disconnected", R.string.ev_014_label, R.string.ev_014_short, "Connectivity", R.string.ev_grp_Connectivity),
    HOTSPOT("hotspot", R.string.ev_015_label, R.string.ev_015_short, "Connectivity", R.string.ev_grp_Connectivity),

    CALL("call", R.string.ev_016_label, R.string.ev_016_short, "Activities", R.string.ev_grp_Activities),
    MUSIC("music", R.string.ev_017_label, R.string.ev_017_short, "Activities", R.string.ev_grp_Activities),
    NOTIFICATION("notification", R.string.ev_018_label, R.string.ev_018_short, "Activities", R.string.ev_grp_Activities),
    NAVIGATION("navigation", R.string.ev_019_label, R.string.ev_019_short, "Activities", R.string.ev_grp_Activities),
    LIVE_ACTIVITY("live_activity", R.string.ev_020_label, R.string.ev_020_short, "Activities", R.string.ev_grp_Activities),
    DOWNLOAD("download", R.string.ev_021_label, R.string.ev_021_short, "Activities", R.string.ev_grp_Activities),
    UPLOAD("upload", R.string.ev_022_label, R.string.ev_022_short, "Activities", R.string.ev_grp_Activities),
    BACKUP("backup", R.string.ev_023_label, R.string.ev_023_short, "Activities", R.string.ev_grp_Activities),
    FILE_COPY_MOVE("file_copy_move", R.string.ev_024_label, R.string.ev_024_short, "Activities", R.string.ev_grp_Activities),
    FILE_DELETE("file_delete", R.string.ev_025_label, R.string.ev_025_short, "Activities", R.string.ev_grp_Activities),
    APP_INSTALL("app_install", R.string.ev_026_label, R.string.ev_026_short, "Activities", R.string.ev_grp_Activities),
    FLASHLIGHT("flashlight", R.string.ev_027_label, R.string.ev_027_short, "Activities", R.string.ev_grp_Activities),
    SCREEN_RECORDING("screen_recording", R.string.ev_028_label, R.string.ev_028_short, "Activities", R.string.ev_grp_Activities),
    AUDIO_RECORDING("audio_recording", R.string.ev_029_label, R.string.ev_029_short, "Activities", R.string.ev_grp_Activities),
    TIMER("timer", R.string.ev_030_label, R.string.ev_030_short, "Activities", R.string.ev_grp_Activities),
    STOPWATCH("stopwatch", R.string.ev_031_label, R.string.ev_031_short, "Activities", R.string.ev_grp_Activities),
    // drawn by ui/FaceIdLayer.kt over the cutout, not as a card
    FACE_UNLOCK("face_unlock", R.string.ev_032_label, R.string.ev_032_short, "Activities", R.string.ev_grp_Activities);

    /**
     * True when the event has its own auto-expand switch on the Home tab. Calls always open the island, so they have
     * none.
     */
    val canSwitchAutoExpand: Boolean get() = this != CALL && this != FACE_UNLOCK

    /**
     * True when the event has its own "hide on the lock screen" switch. Calls never do: a ringing call must stay
     * reachable.
     */
    val canHideOnLockScreen: Boolean get() = this != CALL && this != FACE_UNLOCK

    companion object {
        /** Event for real app notifications (not system broadcasts). */
        fun forListenerMode(mode: IslandMode, transferKind: TransferKind = TransferKind.DOWNLOAD): IslandEvent? = when (mode) {
            IslandMode.Notification -> NOTIFICATION
            IslandMode.IncomingCall -> CALL
            IslandMode.Music -> MUSIC
            IslandMode.LiveActivity -> LIVE_ACTIVITY
            IslandMode.Navigation -> NAVIGATION
            IslandMode.DownloadUpload -> forTransfer(transferKind)
            IslandMode.Hotspot -> HOTSPOT
            IslandMode.ScreenRecording -> SCREEN_RECORDING
            IslandMode.AudioRecording -> AUDIO_RECORDING
            IslandMode.Timer -> TIMER
            IslandMode.Stopwatch -> STOPWATCH
            else -> null
        }

        fun forTransfer(kind: TransferKind): IslandEvent = when (kind) {
            TransferKind.DOWNLOAD -> DOWNLOAD
            TransferKind.UPLOAD -> UPLOAD
            TransferKind.BACKUP -> BACKUP
            TransferKind.COPY_MOVE -> FILE_COPY_MOVE
            TransferKind.DELETE -> FILE_DELETE
            TransferKind.INSTALL -> APP_INSTALL
        }

        /**
         * Event a posted island notification belongs to, for filtering against the user's switches; null for modes
         * that are never gated (Empty).
         */
        fun forNotification(n: IslandNotification): IslandEvent? = when (n.mode) {
            IslandMode.Empty -> null
            IslandMode.Notification -> NOTIFICATION
            IslandMode.IncomingCall -> CALL
            IslandMode.Music -> MUSIC
            IslandMode.Battery -> when (n.category) {
                "battery_plugged_in" -> PLUGGED_IN
                "battery_plugged_out" -> PLUGGED_OUT
                "battery_full" -> FULLY_CHARGED
                "battery_saver" -> BATTERY_SAVER
                "battery_low" -> LOW_BATTERY
                else -> PLUGGED_IN
            }
            IslandMode.LiveActivity -> LIVE_ACTIVITY
            IslandMode.Navigation -> NAVIGATION
            IslandMode.DownloadUpload ->
                if (n.transferKind == TransferKind.DOWNLOAD && n.key.contains("upload", ignoreCase = true)) {
                    UPLOAD
                } else {
                    forTransfer(n.transferKind)
                }
            IslandMode.Hotspot -> HOTSPOT
            IslandMode.Bluetooth -> when (n.category) {
                "wifi" -> WIFI
                "vpn" -> VPN
                "wifi_disconnected" -> WIFI_DISCONNECTED
                "vpn_disconnected" -> VPN_DISCONNECTED
                "usb_connected" -> USB_CONNECTED
                "usb_disconnected" -> USB_DISCONNECTED
                "headphones_connected" -> HEADPHONES_CONNECTED
                "headphones_disconnected" -> HEADPHONES_DISCONNECTED
                else -> BLUETOOTH
            }
            IslandMode.Flashlight -> FLASHLIGHT
            IslandMode.ScreenRecording -> SCREEN_RECORDING
            IslandMode.AudioRecording -> AUDIO_RECORDING
            IslandMode.Timer -> TIMER
            IslandMode.Stopwatch -> STOPWATCH
        }
    }
}
