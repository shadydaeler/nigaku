/*
 * Copyright 2024 Abdallah Mehiz
 * https://github.com/abdallahmehiz/mpvKt
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.kanade.presentation.player.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import tachiyomi.presentation.core.apple.AppleSwitch
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.padding

@Composable
fun SwitchPreference(
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .applePressable(
                pressedScale = 0.98f,
                interactionSource = interactionSource,
            )
            .toggleable(
                value = value,
                enabled = true,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = { newValue ->
                    if (newValue) haptics.toggleOn() else haptics.toggleOff()
                    onValueChange(newValue)
                },
            )
            .padding(horizontal = MaterialTheme.padding.large, vertical = MaterialTheme.padding.small)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalTextStyle provides AppleTypography.subheadline) {
            content()
        }
        AppleSwitch(
            checked = value,
            onCheckedChange = null,
        )
    }
}
