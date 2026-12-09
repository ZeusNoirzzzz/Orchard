/*
 * Copyright (C) 2026 SFG545
 *
 * This file is part of Orchard.
 *
 * Orchard is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free
 * Software Foundation, either version 3 of the License, or (at your option) any
 * later version.
 *
 * Orchard is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR
 * A PARTICULAR PURPOSE. See the GNU Affero General Public License for more
 * details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with Orchard. If not, see <https://www.gnu.org/licenses/>.
 */

package dev.sfg.orchard.mobile.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sfg.orchard.mobile.model.AudioQuality
import dev.sfg.orchard.mobile.model.LocalQobuzLinked
import dev.sfg.orchard.mobile.model.audioQualityOptions
import dev.sfg.orchard.mobile.model.visibleAudioQuality
import dev.sfg.orchard.mobile.model.NonMusicSkipMode
import dev.sfg.orchard.mobile.ui.glass.GlassTone
import dev.sfg.orchard.mobile.ui.glass.glassPane
import dev.sfg.orchard.mobile.ui.motion.popOnChange
import dev.sfg.orchard.mobile.ui.motion.riseIn
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

/** Small caps caption above a panel. */
@Composable
internal fun SectionLabel(value: String, index: Int = 0) {
    Text(
        value.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.9.sp,
        ),
        color = SettingsStyle.Caption,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(start = 6.dp, top = 20.dp, bottom = 6.dp).riseIn(index, distance = 14f),
    )
}

/** Glass panel; rows inside separate themselves with [PanelDivider]. */
@Composable
internal fun SettingsPanel(index: Int = 0, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = Color.Transparent,
        shape = SettingsStyle.PanelShape,
        border = BorderStroke(1.dp, SettingsStyle.PanelBorder),
        // Glass outside the lift, so it crops its backdrop where it rests.
        modifier = Modifier.fillMaxWidth().glassPane(SettingsStyle.PanelShape).riseIn(index),
    ) {
        Column(content = content)
    }
}

/** Hairline between rows in the same panel. */
@Composable
internal fun PanelDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(SettingsStyle.Divider),
    )
}

/** Bare row icon in a fixed box so the left edge lines up; [fill] tints a highlighted row. */
@Composable
internal fun RowIcon(icon: ImageVector, tint: Color = SettingsStyle.TileIcon, fill: Color = Color.Transparent) {
    Box(
        modifier = Modifier.size(24.dp).background(fill, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
internal fun RowTitle(text: String, enabled: Boolean = true, color: Color = SettingsStyle.Title) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Normal),
        color = if (enabled) color else SettingsStyle.Caption,
    )
}

@Composable
internal fun RowSubtitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp, lineHeight = 16.sp),
        color = SettingsStyle.Description,
        modifier = Modifier.padding(top = 2.dp),
    )
}

/** Icon tile, title and description on the left, [trailing] control on the right. */
@Composable
internal fun SettingsRow(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    titleColor: Color = SettingsStyle.Title,
    iconTint: Color = SettingsStyle.TileIcon,
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (leading != null) leading() else if (icon != null) RowIcon(icon, tint = iconTint)
        Column(Modifier.weight(1f)) {
            RowTitle(title, enabled, titleColor)
            if (subtitle.isNotEmpty()) RowSubtitle(subtitle)
        }
        trailing()
    }
}

@Composable
internal fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    SettingsRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        enabled = enabled,
        // Tapping anywhere on the row toggles, not just the switch.
        modifier = Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChecked),
    ) {
        SettingsSwitch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            modifier = Modifier.popOnChange(checked, peak = 1.12f),
        )
    }
}

@Composable
internal fun ActionRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    value: String? = null,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    // The chevron leans toward where the tap is about to take you.
    val nudge by animateDpAsState(
        if (pressed) 6.dp else 0.dp,
        spring(dampingRatio = 0.4f, stiffness = 700f),
        label = "ChevronNudge",
    )
    SettingsRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        modifier = Modifier.clickable(interactionSource = source, indication = ripple(), onClick = onClick),
    ) {
        if (value != null) {
            Text(value, color = SettingsStyle.SageSoft, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = SettingsStyle.Chevron,
            modifier = Modifier.offset { IntOffset(nudge.roundToPx(), 0) }.size(20.dp),
        )
    }
}

/** Single-choice pill; the selected segment is a lighter glass chip. */
@Composable
internal fun <T> SettingsSegmented(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: (T) -> Boolean = { true },
) {
    Row(
        modifier
            .fillMaxWidth()
            .glassPane(SegmentShape, GlassTone.CONTROL)
            .border(1.dp, SettingsStyle.TileBorder, SegmentShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val optionEnabled = isEnabled(value)
            Box(
                Modifier
                    .weight(1f)
                    .height(34.dp)
                    .background(if (isSelected) SettingsStyle.Sage else Color.Transparent, SegmentThumbShape)
                    .clickable(enabled = optionEnabled, role = Role.RadioButton) { onSelect(value) }
                    .alpha(if (optionEnabled) 1f else 0.4f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                    color = if (isSelected) SettingsStyle.OnAccent else SettingsStyle.SegmentIdle,
                )
            }
        }
    }
}

private val SegmentShape = RoundedCornerShape(8.dp)
private val SegmentThumbShape = RoundedCornerShape(6.dp)

/** Neutral outlined button; [destructive] swaps the label to the danger colour. */
@Composable
internal fun SettingsPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    Surface(
        onClick = onClick,
        shape = SegmentShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, SettingsStyle.ButtonBorder),
        modifier = modifier.defaultMinSize(minHeight = 40.dp),
    ) {
        // Glass on the content: the surface pads itself out to a 48dp touch target.
        Box(Modifier.glassPane(SegmentShape, GlassTone.CONTROL).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                color = if (destructive) CanopyColors.Danger else SettingsStyle.Title,
            )
        }
    }
}

/** Audio quality as one segmented control with the active tier described above it. */
@Composable
internal fun QualityRow(
    stored: AudioQuality,
    onChange: (AudioQuality) -> Unit,
    atmosAvailable: Boolean = false,
    title: String = stringResource(R.string.settings_wifi_quality),
    icon: ImageVector = Icons.Rounded.Headphones,
) {
    val linked = LocalQobuzLinked.current
    val value = visibleAudioQuality(stored, atmosAvailable, linked)
    Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RowIcon(icon)
            Column {
                RowTitle(title)
                RowSubtitle(
                    if (!linked) stringResource(R.string.settings_quality_max_needs_qobuz, value.description) else value.description,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        SettingsSegmented(
            options = audioQualityOptions(atmosAvailable).map { it to it.label },
            selected = value,
            onSelect = onChange,
            isEnabled = { it != AudioQuality.MAX || linked },
        )
    }
}

/** What to do about talking intros, skits and applause, as one segmented control. */
@Composable
internal fun NonMusicSkipRow(value: NonMusicSkipMode, onChange: (NonMusicSkipMode) -> Unit) {
    Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RowIcon(Icons.Rounded.SkipNext)
            Column {
                RowTitle(stringResource(R.string.settings_non_music_title))
                RowSubtitle(
                    stringResource(
                        R.string.settings_non_music_note,
                        stringResource(
                            when (value) {
                                NonMusicSkipMode.OFF -> R.string.settings_non_music_off_sub
                                NonMusicSkipMode.BUTTON -> R.string.settings_non_music_button_sub
                                NonMusicSkipMode.AUTO -> R.string.settings_non_music_auto_sub
                            },
                        ),
                    ),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        SettingsSegmented(
            options = listOf(
                NonMusicSkipMode.OFF to stringResource(R.string.common_off),
                NonMusicSkipMode.BUTTON to stringResource(R.string.settings_non_music_button),
                NonMusicSkipMode.AUTO to stringResource(R.string.settings_non_music_auto),
            ),
            selected = value,
            onSelect = onChange,
        )
    }
}

internal val AudioQuality.label: String
    @Composable get() = stringResource(
        when (this) {
            AudioQuality.DATA_SAVER -> R.string.settings_quality_saver
            AudioQuality.NORMAL -> R.string.settings_quality_normal
            AudioQuality.HIGH -> R.string.settings_quality_high
            AudioQuality.ATMOS -> R.string.settings_quality_atmos
            AudioQuality.MAX -> R.string.settings_quality_max
        },
    )

private val AudioQuality.description: String
    @Composable get() = stringResource(
        when (this) {
            AudioQuality.DATA_SAVER -> R.string.settings_quality_saver_sub
            AudioQuality.NORMAL -> R.string.settings_quality_normal_sub
            AudioQuality.HIGH -> R.string.settings_quality_high_sub
            AudioQuality.ATMOS -> R.string.settings_quality_atmos_sub
            AudioQuality.MAX -> R.string.settings_quality_max_sub
        },
    )
