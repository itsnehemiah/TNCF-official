package com.example.data

import androidx.compose.runtime.staticCompositionLocalOf

enum class DevFlagCategory(val label: String) {
    ALL("All"),
    UPDATES_USB("Updates & USB"),
    DEBUGGING("Debugging"),
    NETWORKING("Networking"),
    GRAPHICS_HW("Graphics"),
    INPUT_TOUCH("Input"),
    STORAGE_CACHE("Storage"),
    MEDIA_AUDIO("Media"),
    APP_UI("App & UI"),
    SECURITY("Security"),
    MONITORING("Monitoring")
}

data class DevFeatureFlag(
    val id: String,
    val title: String,
    val description: String,
    val category: DevFlagCategory,
    val defaultEnabled: Boolean = false
)

/**
 * Resolves the effective state of any flag given a set of persisted override strings
 * encoded as `"<id>:1"` (forced on) or `"<id>:0"` (forced off).
 */
fun resolveDevFlag(
    flagId: String,
    overrides: Set<String>,
    defaultEnabled: Boolean = false
): Boolean {
    if ("$flagId:1" in overrides) return true
    if ("$flagId:0" in overrides) return false
    return defaultEnabled
}

fun Set<String>.withDevFlag(flagId: String, enabled: Boolean, defaultEnabled: Boolean = false): Set<String> {
    val cleaned = this.filterNot { it == "$flagId:1" || it == "$flagId:0" }.toMutableSet()
    if (enabled != defaultEnabled) {
        cleaned.add(if (enabled) "$flagId:1" else "$flagId:0")
    }
    return cleaned
}

data class ActiveDevFlags(
    val overrides: Set<String> = emptySet()
) {
    fun isOn(flagId: String): Boolean {
        val default = DeveloperFeatureCatalog.defaultFor(flagId)
        return resolveDevFlag(flagId, overrides, default)
    }

    val changedCount: Int get() = overrides.size
}

val LocalDevFlags = staticCompositionLocalOf { ActiveDevFlags() }

/**
 * 200 authentic Android-style Developer Options (10 categories × 20 options).
 */
object DeveloperFeatureCatalog {

    val allFlags: List<DevFeatureFlag> by lazy {
        buildList(200) {
            // 1. Updates & USB (20)
            addAll(
                listOf(
                    DevFeatureFlag("usb_update_mode", "Update via USB (ADB)", "Show adb install -r command helper for USB updates", DevFlagCategory.UPDATES_USB),
                    DevFeatureFlag("usb_debugging_shortcut", "USB Debugging Shortcut", "Show quick link to Android system Developer Options", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("usb_verify_apk_hash", "Verify APK Signature Hint", "Remind to match release keystore before sideloading", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("usb_keep_data_on_update", "Preserve Data (-r Flag)", "Keep Bible bookmarks & streaks during USB update", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("usb_downgrade_warning", "Warn on Version Downgrade", "Flag if target APK versionCode is lower", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("usb_default_mtp_note", "USB File Transfer Reminder", "Show hint for switching USB mode when copying APK", DevFlagCategory.UPDATES_USB),
                    DevFeatureFlag("usb_wireless_adb_hint", "Wireless Debugging Guide", "Display Android 11+ wireless ADB pairing tip", DevFlagCategory.UPDATES_USB),
                    DevFeatureFlag("usb_revoke_auth_note", "Revoke USB Auth Reminder", "Security reminder after finishing ADB sessions", DevFlagCategory.UPDATES_USB),
                    DevFeatureFlag("upd_wifi_apk_server", "Local Wi-Fi APK Server", "Allow sharing TNCF.apk over NanoHTTPD QR code", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("upd_wifi_token_lock", "Wi-Fi APK Session Token", "Require random URL token for local APK downloads", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("upd_wifi_auto_stop", "Auto-Stop Server on Exit", "Shut down local APK server when dialog closes", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("upd_show_apk_size", "Show APK Size in MB", "Display installed package size on share screen", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("upd_play_store_check", "Prefer Release Builds", "Recommend AAB Play Store distribution over debug", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("upd_changelog_banner", "Show Build Notes Banner", "Display version change summary after upgrading", DevFlagCategory.UPDATES_USB),
                    DevFeatureFlag("upd_check_signature_info", "Show Signing Cert Note", "Highlight debug vs release signing in diagnostics", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("upd_install_prompt_tip", "Unknown Sources Tip", "Explain browser install prompt on QR downloads", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("upd_stay_awake_usb", "Stay Awake During Update", "Reminder to keep screen on while sideloading", DevFlagCategory.UPDATES_USB),
                    DevFeatureFlag("upd_auto_clear_old_qr", "Clear Stale QR Exports", "Remove old generated QR images after sharing", DevFlagCategory.UPDATES_USB),
                    DevFeatureFlag("upd_ota_notice_check", "Check App Notice Updates", "Allow refreshing fellowship notices on launch", DevFlagCategory.UPDATES_USB, defaultEnabled = true),
                    DevFeatureFlag("upd_rollback_warning", "Backup Reminder Before Update", "Remind to note custom settings before reinstalling", DevFlagCategory.UPDATES_USB)
                )
            )

            // 2. Debugging (20)
            addAll(
                listOf(
                    DevFeatureFlag("dbg_bug_report_export", "Bug Report Summary", "Allow copying full device & app diagnostics", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_strict_json_parse", "Strict JSON Validation", "Reject malformed AI quiz responses safely", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_compose_route_log", "Route Change Indicator", "Track active NavHost route in diagnostics", DevFlagCategory.DEBUGGING),
                    DevFeatureFlag("dbg_show_test_tags", "Expose Test Tag Hints", "Include semantic testTag metadata for testing", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_layout_bounds_note", "Layout Bounds Shortcut", "Quick tip to enable bounds in phone Settings", DevFlagCategory.DEBUGGING),
                    DevFeatureFlag("dbg_gpu_overdraw_note", "GPU Overdraw Reminder", "Guide to inspect overdraw on Android devices", DevFlagCategory.DEBUGGING),
                    DevFeatureFlag("dbg_strict_mode_checks", "Main-Thread I/O Guard", "Keep disk and QR work off the UI thread", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_crash_safe_webview", "WebView Error Guard", "Catch renderer errors cleanly without crashing", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_appcheck_status", "Show App Check Mode", "Indicate Play Integrity / debug provider note", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_song_index_audit", "Songbook Dedup Audit", "Show unique VV & Other # ranges in diagnostics", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_bible_verse_audit", "Bible Line Count Audit", "Check loaded chapter verse count", DevFlagCategory.DEBUGGING),
                    DevFeatureFlag("dbg_ai_timeout_trace", "AI Timeout Guard", "Enforce primary + fallback model timeouts", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_ai_latency_note", "AI Latency Tracking", "Track elapsed time on challenge generations", DevFlagCategory.DEBUGGING),
                    DevFeatureFlag("dbg_safe_toast_queue", "Cancel Stale Toasts", "Replace older toast messages immediately", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_verbose_qr_errors", "Detailed QR Error Text", "Show exact local server startup error messages", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_keep_dev_unlocked", "Persist Dev Options", "Remember 50-tap unlock across app restarts", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_show_build_code", "Display Version Code", "Show numeric versionCode beside versionName", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_show_api_level", "Show Android SDK Level", "Include Build.VERSION.SDK_INT in diagnostics", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_show_device_model", "Show Device Hardware", "Display manufacturer & model in report", DevFlagCategory.DEBUGGING, defaultEnabled = true),
                    DevFeatureFlag("dbg_allow_flag_export", "Export Modified Flags", "Copy list of changed developer flags", DevFlagCategory.DEBUGGING, defaultEnabled = true)
                )
            )

            // 3. Networking (20)
            addAll(
                listOf(
                    DevFeatureFlag("net_https_only_client", "HTTPS-Only Client", "Enforce encrypted outgoing network traffic", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_wifi_status_check", "Check Network Transport", "Inspect Wi-Fi/cellular state before local share", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_offline_bible_first", "Offline-First Bible", "Serve bundled BSB/Malayalam without internet", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_offline_songs_first", "Offline-First Songbook", "Serve compressed local songbook instantly", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_retry_ai_fallback", "AI Fallback Retry", "Switch to secondary model on 429/503/timeout", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_video_rss_refresh", "Refresh YouTube RSS", "Pull latest Shalom Global Media feed", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_youtube_preconnect", "Fast Video Loading", "Optimize embed initialization on play", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_prefer_ipv4_local", "Prefer IPv4 for Wi-Fi QR", "Select site-local IPv4 for NanoHTTPD URL", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_hotspot_interface_scan", "Detect Hotspot Interface", "Include ap/swlan interfaces for offline sharing", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_ignore_link_local", "Skip 169.254 Addresses", "Exclude unusable link-local IPs from QR", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_cache_control_nostore", "No-Store Local Headers", "Prevent caching temporary APK server pages", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_short_read_timeout", "Fast Request Timeout", "Fail quickly when offline instead of hanging", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_graceful_offline_msg", "Friendly Offline Notices", "Show plain-language offline guidance", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_skip_metered_preload", "Respect Metered Data", "Avoid background image prefetch on mobile data", DevFlagCategory.NETWORKING),
                    DevFeatureFlag("net_tls_system_anchors", "System Trust Anchors", "Use OS root certificates only", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_zero_telemetry_ping", "Block Analytics Pings", "Do not send usage telemetry endpoints", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_restrict_webview_hosts", "Safe WebView Navigation", "Keep embedded pages strictly HTTPS", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_local_loopback_guard", "Block Loopback QR IPs", "Prevent 127.0.0.1 in shareable QR codes", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_head_request_support", "Support HTTP HEAD", "Respond cleanly to download manager probes", DevFlagCategory.NETWORKING, defaultEnabled = true),
                    DevFeatureFlag("net_stream_apk_chunks", "Streamed APK Transfer", "Stream APK bytes cleanly with low RAM usage", DevFlagCategory.NETWORKING, defaultEnabled = true)
                )
            )

            // 4. Graphics & Hardware (20)
            addAll(
                listOf(
                    DevFeatureFlag("gfx_disable_sky_motion", "Static Sky Backdrop", "Pause animated sky gradient background", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_reduce_transitions", "Reduce Animations", "Shorter screen and dialog transition timing", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_pure_oled_black", "OLED True Black Dark", "Prefer deepest dark backgrounds for OLED", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_gold_card_borders", "Luminous Gold Outlines", "Accent key cards with gold strokes", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_flat_surfaces", "Flat Minimal Surfaces", "Minimize card drop shadows and elevation", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_glass_bottom_bar", "Translucent Bottom Bar", "Semi-transparent glass surface on nav bar", DevFlagCategory.GRAPHICS_HW, defaultEnabled = true),
                    DevFeatureFlag("gfx_solid_top_bars", "Opaque Top Headers", "Solid surface backing for scrolling headers", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_hide_hero_glow", "Hide Hero Radial Glow", "Disable ambient radial spotlight on menu", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_bitmap_filtering", "Filtered Bitmap Scaling", "Smooth anti-aliased QR & art scaling", DevFlagCategory.GRAPHICS_HW, defaultEnabled = true),
                    DevFeatureFlag("gfx_crossfade_images", "Crossfade Loaded Art", "Fade in bundled & AI verse illustrations", DevFlagCategory.GRAPHICS_HW, defaultEnabled = true),
                    DevFeatureFlag("gfx_white_qr_surface", "Pure White QR Canvas", "High-contrast scan panel in dark mode", DevFlagCategory.GRAPHICS_HW, defaultEnabled = true),
                    DevFeatureFlag("gfx_warm_sepia_wash", "Warm Parchment Tint", "Soft warm reading tone on light cards", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_dim_dark_paintings", "Gentle Dark Art Dim", "Slightly soften artwork glare at night", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_soft_rounded_cards", "Extra Rounded Corners", "Softer corner radius on primary cards", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_sharp_corners", "Architectural Corners", "Crisp low-radius classic card styling", DevFlagCategory.GRAPHICS_HW),
                    DevFeatureFlag("gfx_confetti_gpu_canvas", "Canvas Confetti Layer", "Hardware-accelerated quiz celebration", DevFlagCategory.GRAPHICS_HW, defaultEnabled = true),
                    DevFeatureFlag("gfx_edge_to_edge_bars", "Edge-to-Edge Insets", "Transparent status and gesture bars", DevFlagCategory.GRAPHICS_HW, defaultEnabled = true),
                    DevFeatureFlag("gfx_smooth_stage_fade", "Stage Slide Crossfade", "Smooth lyric fade in presentation view", DevFlagCategory.GRAPHICS_HW, defaultEnabled = true),
                    DevFeatureFlag("gfx_high_contrast_gold", "Bold Gold Accent", "Higher accent visibility on dark surfaces", DevFlagCategory.GRAPHICS_HW, defaultEnabled = true),
                    DevFeatureFlag("gfx_adaptive_layout_grid", "Adaptive Tablet Grid", "Switch layouts cleanly on large screens", DevFlagCategory.GRAPHICS_HW, defaultEnabled = true)
                )
            )

            // 5. Input & Touch (20)
            addAll(
                listOf(
                    DevFeatureFlag("inp_touch_target_48", "48dp Touch Guard", "Keep all buttons at least 48dp tall", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_back_handler_sub", "Predictive Back Support", "Clean back navigation inside readers", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_song_keypad_fast", "Live # Keypad Preview", "Show matching song before pressing Open", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_stanza_quick_jump", "Stanza Quick-Jump Bar", "Tap Verse/Chorus pills to scroll instantly", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_auto_scroll_top", "Auto-Scroll on Song Change", "Jump to top when advancing songs", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_manual_scroll_only", "Manual Scroll Lock", "Disable automatic list jumping", DevFlagCategory.INPUT_TOUCH),
                    DevFeatureFlag("inp_clear_search_btn", "Quick Clear Search Icon", "Show X icon inside search fields", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_copy_url_feedback", "Instant Copy Confirm", "Switch Copy button label to Copied", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_big_quiz_buttons", "Taller Quiz Options", "Extra generous button height for kids", DevFlagCategory.INPUT_TOUCH),
                    DevFeatureFlag("inp_single_tap_stage", "Tap Stanza for Stage", "Open fullscreen slide view from any stanza", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_scroll_nav_phone", "Scrollable Bottom Bar", "Allow horizontal scrolling with many tabs", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_disable_double_submit", "Prevent Double Answer", "Lock trivia choice immediately on tap", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_50_tap_dev_unlock", "50-Tap Dev Unlock", "Keep Version tap counter active in About", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_tap_countdown_hints", "Unlock Countdown Toast", "Show remaining taps near tap 50", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_tap_image_fullscreen", "Tap Art to Zoom", "Open fullscreen view on verse paintings", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_photo_picker_zero_perm", "Android Photo Picker", "Use zero-permission system photo picker", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_keyboard_single_line", "Single-Line Search IME", "Prevent multi-line Enter in search boxes", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_stage_font_steppers", "Stage +/- Font Controls", "Adjust lyric slide size live", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_shuffle_answer_order", "Shuffle Quiz Choices", "Randomize A–D positions every round", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true),
                    DevFeatureFlag("inp_one_hand_bottom_nav", "Thumb-Friendly Controls", "Place Prev/Next buttons at screen bottom", DevFlagCategory.INPUT_TOUCH, defaultEnabled = true)
                )
            )

            // 6. Storage & Cache (20)
            addAll(
                listOf(
                    DevFeatureFlag("stg_datastore_prefs", "DataStore Preferences", "Persist settings cleanly in Proto/Preferences", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_qr_cache_dir", "Dedicated QR Cache Dir", "Isolate shared QR PNGs in cache/shared_qr", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_verse_art_cache", "Local Verse Art Cache", "Save custom AI paintings on device", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_atomic_art_write", "Atomic File Writes", "Prevent partial corrupted image files", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_gzip_songbook", "Compressed Songbook", "Load 12,120 songs from bundled gzip", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_gzip_mal_bible", "Compressed Mal. Bible", "Load 1910 Malayalam Bible from gzip", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_save_last_chapter", "Remember Bible Chapter", "Restore exact book & chapter on reopen", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_save_favorite_songs", "Persist Saved Songs", "Keep favorite song IDs across restarts", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_save_script_mode", "Persist Script Mode", "Remember Malayalam / Manglish / Both", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_save_challenge_streak", "Persist Daily Streak", "Store streak day, best score, and solved count", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_save_prayer_local", "Local Prayer Requests", "Store prayer notes privately on device", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_save_local_photos", "Local Gallery Storage", "Save fellowship photos without Google login", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_save_custom_theme", "Persist Custom Theme", "Remember generated its.ai color palette", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_compact_flag_set", "Compact Flag Encoding", "Store 200 flag overrides in one StringSet", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_fileprovider_scoped", "Scoped FileProvider", "Limit shared URIs strictly to QR PNG path", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_backup_disabled", "Cloud Backup Disabled", "Prevent auto-backup of private local state", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_cache_count_diag", "Count Saved Art Files", "Show verse image count in Diagnostics", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_auto_trim_temp", "Trim Temporary Buffers", "Recycle bitmaps after exporting QR PNG", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_history_cap_40", "Cap Anti-Repeat History", "Keep recent quiz history bounded at 40", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true),
                    DevFeatureFlag("stg_safe_reset_button", "One-Tap Reset Overrides", "Clear dev edits without wiping user data", DevFlagCategory.STORAGE_CACHE, defaultEnabled = true)
                )
            )

            // 7. Media & Audio (20)
            addAll(
                listOf(
                    DevFeatureFlag("med_audio_focus_mode", "Audio Focus Support", "Show listening option beside sermon video", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_stage_wake_lock", "Stage Keep Screen On", "Hint keeping display awake during worship", DevFlagCategory.MEDIA_AUDIO),
                    DevFeatureFlag("med_bible_wake_lock", "Reader Keep Screen On", "Prevent screen timeout during Bible study", DevFlagCategory.MEDIA_AUDIO),
                    DevFeatureFlag("med_show_video_cats", "Video Category Filters", "Show filter chips in Prayer Videos", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_compact_video_list", "Compact Video Cards", "Fit more sermon items per viewport", DevFlagCategory.MEDIA_AUDIO),
                    DevFeatureFlag("med_hd_preview_thumbs", "High-Quality Thumbnails", "Display crisp preview art in lists", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_live_feed_pill", "Live Feed Indicator", "Distinguish live RSS from cached sermons", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_photo_category_chips", "Photo Category Chips", "Filter VBS, Worship, Outreach, Trips", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_photo_count_pill", "Gallery Count Badge", "Show total fellowship photos count", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_clean_photo_grid", "Hide Photo Captions", "Image-only gallery grid style", DevFlagCategory.MEDIA_AUDIO),
                    DevFeatureFlag("med_editorial_photo_feed", "Large Single-Col Photos", "Big showcase layout for gallery photos", DevFlagCategory.MEDIA_AUDIO),
                    DevFeatureFlag("med_allow_local_photos", "Local Photo Uploads", "Enable adding device photos privately", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_allow_google_photos", "Google Shared Gallery", "Allow optional cloud-shared photos", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_bundled_bible_art", "10 Curated Oil Paintings", "Include offline storybook Bible scenes", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_keyword_scene_match", "EN/ML Scene Matching", "Match verses by English & Malayalam words", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_rotate_neighbor_art", "Vary Adjacent Paintings", "Avoid repeating same scene back-to-back", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_share_qr_png", "Export Branded QR PNG", "Render TNCF navy/gold card for sharing", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_qr_high_margin", "QR Quiet Zone Margin", "Keep clean scan border around QR modules", DevFlagCategory.MEDIA_AUDIO, defaultEnabled = true),
                    DevFeatureFlag("med_qr_default_website", "QR Defaults to Website", "Open Share QR directly on Website tab", DevFlagCategory.MEDIA_AUDIO),
                    DevFeatureFlag("med_qr_default_wifi", "QR Defaults to Wi-Fi APK", "Open Share QR directly on local APK tab", DevFlagCategory.MEDIA_AUDIO)
                )
            )

            // 8. App & UI Flags (20) — includes the live wired keys!
            addAll(
                listOf(
                    DevFeatureFlag("ui_dev_mode_badge", "DEV MODE Pill", "Show gold DEV MODE badge on Main Menu hero", DevFlagCategory.APP_UI),
                    DevFeatureFlag("nav_hide_labels", "Icon-Only Bottom Bar", "Hide text labels beneath bottom navigation icons", DevFlagCategory.APP_UI),
                    DevFeatureFlag("a11y_extra_large_text", "Extra-Large UI Text", "Boost reading font size across the whole app", DevFlagCategory.APP_UI),
                    DevFeatureFlag("chal_disable_confetti", "Disable End Confetti", "Skip confetti celebration after trivia quiz", DevFlagCategory.APP_UI),
                    DevFeatureFlag("chal_extra_confetti", "Double Confetti Burst", "Show 140 confetti particles on quiz finish", DevFlagCategory.APP_UI),
                    DevFeatureFlag("menu_hide_motto_card", "Hide Hero Motto Card", "Collapse the 1 Cor 1:23 card on Main Menu", DevFlagCategory.APP_UI),
                    DevFeatureFlag("menu_hide_subtitle", "Hide Welcome Subtitle", "Shorter welcome hero card", DevFlagCategory.APP_UI),
                    DevFeatureFlag("menu_hide_venue_footer", "Hide Venue Footer", "Remove street address footer on menu", DevFlagCategory.APP_UI),
                    DevFeatureFlag("menu_highlight_challenge", "Highlight Challenge Tile", "Give Bible Challenge tile gold emphasis", DevFlagCategory.APP_UI),
                    DevFeatureFlag("songs_highlight_chorus", "Gold Chorus Highlights", "Tint Chorus and Pallavi stanzas in gold", DevFlagCategory.APP_UI, defaultEnabled = true),
                    DevFeatureFlag("songs_hide_lyric_preview", "Hide First-Line Preview", "Show only song title & number in list", DevFlagCategory.APP_UI),
                    DevFeatureFlag("songs_show_sort_chip", "Show Song Sort Chip", "Cycle Number / Title A–Z / VV First", DevFlagCategory.APP_UI, defaultEnabled = true),
                    DevFeatureFlag("songs_show_keypad_button", "Show # Jump Keypad", "Quick dialpad beside song search bar", DevFlagCategory.APP_UI, defaultEnabled = true),
                    DevFeatureFlag("bible_serif_verses", "Serif Scripture Font", "Use serif style inside Bible chapters", DevFlagCategory.APP_UI),
                    DevFeatureFlag("bible_extra_line_height", "Wide Verse Line Height", "Extra spacing between scripture lines", DevFlagCategory.APP_UI),
                    DevFeatureFlag("pic_bible_hide_paint_ai", "Offline Pictures Only", "Hide Paint AI button in verse dialog", DevFlagCategory.APP_UI),
                    DevFeatureFlag("chal_hide_streak_badge", "Hide Streak Pill", "Hide streak counter from challenge header", DevFlagCategory.APP_UI),
                    DevFeatureFlag("chal_hide_hints", "Hard Mode (No Hints)", "Hide hint button in Memory Verse", DevFlagCategory.APP_UI),
                    DevFeatureFlag("ai_fast_model_first", "Flash-Lite AI Primary", "Use faster Gemini model before fallback", DevFlagCategory.APP_UI, defaultEnabled = true),
                    DevFeatureFlag("ai_stream_chat_replies", "Live Streaming Replies", "Stream its.ai chat replies progressively", DevFlagCategory.APP_UI, defaultEnabled = true)
                )
            )

            // 9. Security & Privacy (20)
            addAll(
                listOf(
                    DevFeatureFlag("sec_parental_gate_links", "Parental Gate: Links", "Check grown-up gate before external links", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_parental_gate_share", "Parental Gate: Share", "Check grown-up gate before share sheets", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_under13_safety", "Under-13 Safety Rules", "Keep all content and AI prompts kid-safe", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_low_harm_thresholds", "Strict AI Safety Filter", "Enforce LOW_AND_ABOVE harm blocking", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_no_ads_policy", "Zero Ads Policy", "No ad SDKs or tracking banners", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_no_analytics", "Zero Analytics Trackers", "No behavioral tracking or profiling", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_no_broad_storage", "Zero Storage Perms", "Never request READ_MEDIA_IMAGES/STORAGE", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_no_dcl", "Block Dynamic Code Load", "Never download executable .dex/.jar/.so", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_no_hardcoded_keys", "No Hardcoded API Keys", "Keep secrets out of source code", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_no_username_to_ai", "Strip Nickname From AI", "Keep display name off AI prompts", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_nosniff_local_http", "X-Content-Type-Options", "Send nosniff header on local APK server", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_escape_html_server", "Escape HTML Templates", "Sanitize text rendered by NanoHTTPD page", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_webview_no_file_access", "Block WebView File URI", "Disable local file access in WebViews", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_exported_minimized", "Minimal Exported Comps", "Only MainActivity exported in manifest", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_receiver_private", "Private Notification Rx", "Keep alarm receiver exported=false", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_intent_extras_clamped", "Clamp Intent Extras", "Validate notification extras safely", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_allow_backup_false", "allowBackup=false", "Disable unencrypted device backups", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_cleartext_false", "usesCleartextTraffic=false", "Block plain HTTP from app clients", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_appcheck_init_early", "Early App Check Init", "Configure App Check before setContent", DevFlagCategory.SECURITY, defaultEnabled = true),
                    DevFeatureFlag("sec_lock_dev_button", "Quick Lock Dev Options", "Re-hide Developer Options in one tap", DevFlagCategory.SECURITY, defaultEnabled = true)
                )
            )

            // 10. Monitoring & Performance (20)
            addAll(
                listOf(
                    DevFeatureFlag("mon_startup_timing", "Startup Trace Ready", "Track splash & initial load flow", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_song_load_bg", "Background Song Load", "Parse 12,120 songs on Dispatchers.Default", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_bible_load_bg", "Background Bible Load", "Read chapter text off the main thread", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_qr_render_bg", "Background QR Encode", "Generate ZXing bitmaps on worker thread", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_png_export_io", "IO Thread PNG Export", "Write shareable QR card on Dispatchers.IO", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_cache_scan_io", "IO Thread Cache Scan", "Count saved verse pictures asynchronously", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_remember_filtered", "Memoize Filtered Lists", "Avoid redundant sorting on recomposition", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_lazy_column_keys", "Stable LazyList Keys", "Use stable IDs for smooth scrolling", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_flow_distinct", "Distinct Flow Emissions", "Skip duplicate preference state updates", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_lifecycle_collect", "Lifecycle-Aware Flows", "Collect StateFlow safely when visible", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_memory_safe_bitmap", "Recycle Temp Bitmaps", "Free temporary Canvas bitmaps promptly", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_bounded_quiz_state", "Bounded Quiz Memory", "Cap seen trivia & verse history at 40", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_fps_hint_note", "60/120fps Profiling Tip", "Note for checking Profile HWUI Rendering", DevFlagCategory.MONITORING),
                    DevFeatureFlag("mon_anr_watchdog_note", "ANR Prevention Guard", "Keep blocking calls inside IO dispatchers", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_coroutine_cancel", "Propagate Cancellation", "Never swallow CancellationException", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_diag_song_count", "Diagnostics: Song Count", "Report loaded song total in Dev panel", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_diag_bible_trans", "Diagnostics: Translation", "Report active BSB/Malayalam translation", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_diag_streak_info", "Diagnostics: Streak", "Report Bible Challenge streak & best", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_diag_photo_mode", "Diagnostics: Photo Mode", "Report Local vs Google storage mode", DevFlagCategory.MONITORING, defaultEnabled = true),
                    DevFeatureFlag("mon_diag_flag_counter", "Diagnostics: Flag Count", "Report total modified flags out of 200", DevFlagCategory.MONITORING, defaultEnabled = true)
                )
            )
        }
    }

    private val defaultMap: Map<String, Boolean> by lazy {
        allFlags.associate { it.id to it.defaultEnabled }
    }

    fun defaultFor(flagId: String): Boolean = defaultMap[flagId] ?: false
}
