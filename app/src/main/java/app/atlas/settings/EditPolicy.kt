package app.atlas.settings

private val toggles =
    setOf(
        "global/navigationbar_switch_apps_when_hint_hidden",
        "global/navigation_bar_gesture_hint",
        "global/navigation_bar_button_to_hide_keyboard",
        "global/taskbar_recent_apps_enabled",
        "global/flex_mode_panel_enabled",
        "global/multi_window_menu_in_full_screen",
        "global/accessibility_reduce_transparency",
        "secure/touch_and_hold_to_search",
        "secure/show_keyboard_button",
        "secure/show_ime_with_hard_keyboard",
        "secure/double_tap_to_wake",
        "secure/charging_vibration_enabled",
        "secure/charging_sounds_enabled",
        "secure/notification_badging",
        "secure/one_handed_mode_enabled",
        "secure/edge_enable",
        "system/double_tap_to_sleep",
        "system/accelerometer_rotation",
        "system/haptic_feedback_enabled",
        "system/sound_effects_enabled",
        "system/display_battery_percentage",
        "system/surface_palm_swipe",
        "system/navigation_gestures_vibrate",
        "system/keyboard_vibration_enabled",
        "system/enable_smart_capture",
        "system/screen_brightness_mode",
        "system/charging_info_always",
        "system/swipe_to_call_message",
        "system/vibrate_when_ringing",
    )
val options =
    toggles.associateWith { listOf("0", "1") } +
        mapOf(
            "system/screen_off_timeout" to
                listOf("15000", "30000", "60000", "120000", "300000", "600000"),
            "system/font_scale" to listOf("0.9", "1.0", "1.1", "1.2", "1.3"),
            "secure/long_press_timeout" to listOf("300", "400", "500", "750", "1000"),
            "global/taskbar_max_recent_count" to listOf("2", "3", "4"),
        ) +
        listOf("animator_duration_scale", "window_animation_scale", "transition_animation_scale")
            .associate { "global/" + it to listOf("0", "0.5", "1", "1.5", "2") }

fun same(a: String?, b: String?) =
    a == b || (a?.toDoubleOrNull() != null && a.toDoubleOrNull() == b?.toDoubleOrNull())
