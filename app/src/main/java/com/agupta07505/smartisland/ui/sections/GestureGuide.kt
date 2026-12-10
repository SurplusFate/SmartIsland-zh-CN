/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui.sections
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.data.SmartIslandSettings
import com.agupta07505.smartisland.model.SwipeAction
import com.agupta07505.smartisland.ui.glass.Card

// What each gesture does right now.

private data class GestureLine(val icon: ImageVector, val gesture: String, val result: String)

private data class GestureGroup(val title: String, val note: String?, val lines: List<GestureLine>)

@Composable
private fun actionText(id: String, default: SwipeAction, enabled: Boolean): String =
    if (!enabled) stringResource(R.string.gesture_action_off) else getSwipeActionTitle(SwipeAction.fromId(id, default))

@Composable
private fun gestureGroups(settings: SmartIslandSettings): List<GestureGroup> {
    val pill = settings.enablePillSwipeActions
    val card = settings.enableSwipeActions
    val longPress = SwipeAction.fromId(settings.longPressAction, SwipeAction.TogglePill)
    val longPressTitle = getSwipeActionTitle(longPress)
    val longPressText = if (settings.enableAppShortcuts) {
        "On a glyph: opens your quick-launch apps (see Quick-launch window below). In the middle band: $longPressTitle. " +
            stringResource(R.string.gesture_note_long_press_opens_apps)
    } else {
        "$longPressTitle, anywhere on the pill."
    }
    return listOf(
        GestureGroup(
            title = stringResource(R.string.gesture_area_collapsed_island),
            note = stringResource(R.string.gesture_note_three_touch_areas),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_glyph), stringResource(R.string.gesture_note_glyph_tap_event_expansion)),
                GestureLine(
                    Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_middle_band),
                    stringResource(R.string.gesture_note_middle_band_portrait_card_dismissal) +
                        stringResource(R.string.gesture_note_middle_band_idle_card_restore) +
                        stringResource(R.string.gesture_note_middle_band_landscape_expansion)
                ),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.gesture_step_swipe_left), actionText(settings.pillSwipeLeftAction, SwipeAction.PreviousNotification, pill)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.gesture_step_swipe_right), actionText(settings.pillSwipeRightAction, SwipeAction.NextNotification, pill)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.gesture_step_swipe_up), actionText(settings.pillSwipeUpAction, SwipeAction.DismissCurrent, pill)),
                GestureLine(Icons.Rounded.ArrowDownward, stringResource(R.string.gesture_step_swipe_down), stringResource(R.string.gesture_note_island_expansion_fixed)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_long_press), longPressText),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_camera_hole),
            note = stringResource(R.string.gesture_note_camera_hole_touch_target),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_camera_hole), stringResource(R.string.gesture_note_camera_hole_tap_no_effect)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_long_press_camera_hole), "$longPressTitle. It never opens the quick-launch apps; that is the pill's own long press."),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_hold_middle_band_covered), "Same as the middle band above: tap puts the cards away, long press runs $longPressTitle, and the glyphs on either side open the apps."),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_secondary_pills),
            note = stringResource(R.string.gesture_note_secondary_pill_layout),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_second_pill), stringResource(R.string.gesture_note_second_pill_event_promotion)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_second_pill_siblings), stringResource(R.string.gesture_note_sibling_list_behaviour)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_third_pill), stringResource(R.string.gesture_note_third_pill_event_switch)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_area_landscape_pill_beside_card), stringResource(R.string.gesture_note_landscape_pill_behaviour)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_idle_circle),
            note = stringResource(R.string.gesture_note_idle_circle_description),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_idle_circle), stringResource(R.string.gesture_note_idle_circle_card_restore)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_action_long_press), "$longPressTitle (hides or shows the pill by default). It never opens the quick-launch apps."),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_idle_widgets),
            note = stringResource(R.string.gesture_note_idle_widgets_on_pill),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_idle_widget), stringResource(R.string.gesture_note_idle_widget_island_growth)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_middle_band), stringResource(R.string.gesture_note_middle_band_stored_card_restore)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_outside_widget_island), stringResource(R.string.gesture_note_outside_widget_island_closing)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.gesture_step_swipe_widget_pill), stringResource(R.string.gesture_note_widget_pill_swipe_always_active)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_hidden_pill),
            note = stringResource(R.string.gesture_note_hidden_pill_state),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_hidden_pill_spot), stringResource(R.string.gesture_note_hidden_pill_spot_tap_behaviour)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_expanded_card),
            note = stringResource(R.string.gesture_note_open_card_touch_area),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_card), stringResource(R.string.gesture_note_card_tap_app_launch)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_card_top_edge), "Portrait: that is the camera spot. It closes the island with the second pill's merge, then puts the cards away. A long press there runs $longPressTitle. The glyphs on either side keep switching cards."),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_outside_card), stringResource(R.string.gesture_note_outside_card_close_sequence)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.gesture_step_swipe_up), actionText(settings.swipeUpAction, SwipeAction.DismissCurrent, card) + stringResource(R.string.gesture_note_swipe_up_card_step_back)),
                GestureLine(Icons.Rounded.DeleteSweep, stringResource(R.string.gesture_step_hold_then_swipe_up_card), actionText(settings.swipeHoldUpAction, SwipeAction.DismissAll, card) + stringResource(R.string.gesture_note_hold_swipe_pulse_feedback)),
                GestureLine(Icons.Rounded.ArrowDownward, stringResource(R.string.gesture_step_swipe_down), stringResource(R.string.gesture_note_swipe_down_card_content_expansion)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.gesture_step_swipe_left), actionText(settings.swipeLeftAction, SwipeAction.None, card)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.gesture_step_swipe_right), actionText(settings.swipeRightAction, SwipeAction.None, card)),
                GestureLine(Icons.Rounded.ArrowDownward, stringResource(R.string.gesture_step_pull_card_handle), stringResource(R.string.gesture_note_handle_pull_floating_window)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_card_steps),
            note = stringResource(R.string.gesture_note_card_step_sequence),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_tap_arrow), stringResource(R.string.gesture_note_arrow_next_step)),
                GestureLine(Icons.Rounded.ArrowDownward, stringResource(R.string.gesture_step_swipe_down), stringResource(R.string.gesture_note_swipe_down_step_deeper)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.gesture_step_swipe_up), stringResource(R.string.gesture_note_swipe_up_step_back)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.gesture_area_card_swipe_horizontal), stringResource(R.string.gesture_note_no_action)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_action_tap_picture_picker), stringResource(R.string.gesture_note_picker_tap_conflict)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.gesture_action_scroll_reader_text), stringResource(R.string.gesture_note_reader_drag_consumed)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_sibling_list),
            note = stringResource(R.string.gesture_note_sibling_list_opened),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_action_tap_row), stringResource(R.string.gesture_note_shows_that_card)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.gesture_action_drag_rows), stringResource(R.string.gesture_note_list_scroll)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_action_tap_second_pill_or_outside), stringResource(R.string.gesture_note_closes_list)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_quick_launch_window),
            note = stringResource(R.string.gesture_note_quick_launch_window_opened),
            lines = listOf(
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.gesture_action_swipe_up_down), stringResource(R.string.gesture_note_switch_apps_utilities)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.gesture_area_card_swipe_horizontal), stringResource(R.string.gesture_note_switch_apps_recents)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_action_tap_app), stringResource(R.string.gesture_note_opens_full_screen)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_action_long_press_app), stringResource(R.string.gesture_note_long_press_app_options)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_action_tap_outside), stringResource(R.string.gesture_note_closes_window)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_area_utilities_page),
            note = null,
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.gesture_action_tap_tile), stringResource(R.string.gesture_note_runs_tile_action)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.gesture_action_swipe_widget_edge), stringResource(R.string.gesture_note_widget_edge_strip)),
            )
        ),
    )
}

/** The full list of gestures, grouped by where they happen. Shows the actions as they are set right now. */
@Composable
fun GestureReferenceCard(settings: SmartIslandSettings) {
    val groups = gestureGroups(settings)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconBadge(Icons.Rounded.Gesture, size = 36)
                Column {
                    Text(stringResource(R.string.gesture_section_all_gestures), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.gesture_note_all_gestures_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            groups.forEachIndexed { index, group ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Text(group.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                group.note?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                group.lines.forEach { line ->
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconBadge(line.icon, size = 30)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(line.gesture, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(line.result, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IconBadge(icon: ImageVector, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size((size * 0.55f).dp))
    }
}

// The tour for new users: a few steps, one idea each, in the order a person meets them.

private data class TourStep(val icon: ImageVector, val title: String, val points: List<String>, val tip: String)

@Composable
private fun tourSteps(settings: SmartIslandSettings): List<TourStep> {
    val left = getSwipeActionTitle(SwipeAction.fromId(settings.pillSwipeLeftAction, SwipeAction.PreviousNotification))
    val right = getSwipeActionTitle(SwipeAction.fromId(settings.pillSwipeRightAction, SwipeAction.NextNotification))
    val up = getSwipeActionTitle(SwipeAction.fromId(settings.pillSwipeUpAction, SwipeAction.DismissCurrent))
    val cardUp = getSwipeActionTitle(SwipeAction.fromId(settings.swipeUpAction, SwipeAction.DismissCurrent))
    val cardHold = getSwipeActionTitle(SwipeAction.fromId(settings.swipeHoldUpAction, SwipeAction.DismissAll))
    return listOf(
        TourStep(
            Icons.Rounded.Gesture, stringResource(R.string.gesture_section_meet_your_island),
            listOf(
                stringResource(R.string.gesture_note_island_overview),
                stringResource(R.string.gesture_note_pill_start),
                stringResource(R.string.gesture_note_permissions_needed)
            ),
            stringResource(R.string.gesture_note_no_cards_yet)
        ),
        TourStep(
            Icons.Rounded.TouchApp, stringResource(R.string.gesture_action_tap_to_open),
            listOf(
                stringResource(R.string.gesture_note_tap_glyph_expands),
                stringResource(R.string.gesture_note_empty_middle_closes),
                stringResource(R.string.gesture_note_tap_card_opens_app),
                stringResource(R.string.gesture_note_tap_outside_closes),
                stringResource(R.string.gesture_note_smaller_pill_event)
            ),
            stringResource(R.string.gesture_note_hidden_pill_tap)
        ),
        TourStep(
            Icons.Rounded.Swipe, stringResource(R.string.gesture_action_swipe_pill),
            listOf(
                "Swipe left: $left.",
                "Swipe right: $right.",
                "Swipe up: $up.",
                stringResource(R.string.gesture_note_swipe_down_expands)
            ),
            stringResource(R.string.gesture_note_island_follows_finger)
        ),
        TourStep(
            Icons.Rounded.TouchApp, stringResource(R.string.gesture_step_long_press),
            listOf(
                if (settings.enableAppShortcuts) {
                    stringResource(R.string.gesture_note_long_press_quick_launch)
                } else {
                    stringResource(R.string.gesture_note_long_press_hide_show)
                },
                stringResource(R.string.gesture_note_long_press_camera_hole),
                stringResource(R.string.gesture_note_long_press_idle_circle)
            ),
            stringResource(R.string.gesture_note_hide_show_preference)
        ),
        TourStep(
            Icons.Rounded.ArrowUpward, stringResource(R.string.gesture_area_open_card),
            listOf(
                "Swipe up: $cardUp.",
                "Hold for a moment until you feel a pulse, then swipe up: $cardHold.",
                stringResource(R.string.gesture_note_open_card_steps),
                stringResource(R.string.gesture_note_handle_floating_window)
            ),
            stringResource(R.string.gesture_note_card_buttons)
        ),
        TourStep(
            Icons.Rounded.Apps, stringResource(R.string.gesture_section_quick_launch_and_utilities),
            listOf(
                stringResource(R.string.gesture_note_quick_launch_swipe_up_down),
                stringResource(R.string.gesture_note_quick_launch_swipe_left_right),
                stringResource(R.string.gesture_note_utilities_tiles),
                stringResource(R.string.gesture_note_widget_edge_strip_back)
            ),
            stringResource(R.string.gesture_note_app_shortcuts_grid)
        ),
        TourStep(
            Icons.Rounded.Tune, stringResource(R.string.gesture_section_make_it_yours),
            listOf(
                stringResource(R.string.gesture_note_swipe_actions_configurable),
                stringResource(R.string.gesture_note_sensitivity_setting),
                stringResource(R.string.gesture_note_settings_vibration_colours)
            ),
            stringResource(R.string.gesture_note_reopen_tour)
        ),
    )
}

/**
 * The new-user tour: a dialog of steps with Back / Next. Reached from the welcome dialog and from the top of the
 * Gestures screen. [onFinish] is called by Done, by Skip and by tapping outside.
 */
@Composable
fun NewUserTour(settings: SmartIslandSettings, onFinish: () -> Unit) {
    val steps = tourSteps(settings)
    var index by rememberSaveable { mutableIntStateOf(0) }
    val step = steps[index.coerceIn(0, steps.lastIndex)]
    val last = index >= steps.lastIndex
    Dialog(onDismissRequest = onFinish, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(12.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Step ${index + 1} of ${steps.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!last) TextButton(onClick = onFinish) { Text(stringResource(R.string.gesture_action_skip)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    steps.indices.forEach { i ->
                        Box(
                            Modifier
                                .height(4.dp)
                                .weight(1f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (i <= index) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconBadge(step.icon, size = 48)
                    Text(step.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    step.points.forEach { point ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .padding(top = 7.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(point, style = MaterialTheme.typography.bodyMedium, lineHeight = 20.sp, modifier = Modifier.weight(1f))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(step.tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (index > 0) {
                        TextButton(onClick = { index -= 1 }) { Text(stringResource(R.string.home_action_back)) }
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { if (last) onFinish() else index += 1 }, shape = RoundedCornerShape(14.dp)) {
                        Text(if (last) stringResource(R.string.gesture_action_done) else stringResource(R.string.gesture_action_next), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** The card at the top of the Gestures screen that opens the tour. */
@Composable
fun NewUserTourCard(onStart: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onStart),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadge(Icons.Rounded.Lightbulb, size = 40)
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.gesture_step_new_to_smart_island_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    stringResource(R.string.gesture_step_tour_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(stringResource(R.string.faceid_action_start), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
