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

import android.annotation.SuppressLint
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.padding

@SuppressLint("UnrememberedMutableState")
@Composable
fun ExpandableCard(
    isExpanded: Boolean,
    title: @Composable (Boolean) -> Unit,
    onExpand: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.cardColors(),
    shape: Shape = AppleShapes.Large,
    border: BorderStroke? = null,
    elevation: CardElevation = CardDefaults.cardElevation(),
    content: @Composable () -> Unit,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 0f else 180f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.28f, damping = 0.88f),
        label = "card_rotation",
    )
    Card(
        modifier = modifier.animateContentSize(),
        colors = colors,
        shape = shape,
        border = border,
        elevation = elevation,
    ) {
        Row(
            modifier = Modifier
                .applePressable(
                    pressedScale = 0.98f,
                    interactionSource = interactionSource,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = {
                        haptics.segmentTick()
                        onExpand(!isExpanded)
                    },
                )
                .padding(start = MaterialTheme.padding.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalTextStyle provides AppleTypography.headline) {
                title(isExpanded)
            }
            Spacer(Modifier.weight(1f))
            IconButton(
                modifier = Modifier.rotate(rotationState),
                onClick = {
                    haptics.segmentTick()
                    onExpand(!isExpanded)
                },
            ) {
                Icon(Icons.Default.ArrowDropDown, null)
            }
        }
        Box(Modifier.animateContentSize()) {
            if (isExpanded) content()
        }
    }
}

@Composable
@Preview
private fun PreviewExpandableCard() {
    var isExpanded by remember { mutableStateOf(true) }

    ExpandableCard(
        isExpanded,
        title = { Text("Hello World") },
        content = { Text("SPOjao;sjd") },
        onExpand = { isExpanded = it },
    )
}
