package com.dimje.zeroclock.screen.home.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.vectorResource
import com.dimje.zeroclock.R
import com.dimje.zeroclock.screen.Screen
import com.dimje.zeroclock.screen.home.HomeUiIntent
import com.dimje.zeroclock.screen.home.HomeGuideStep
import com.dimje.zeroclock.ui.theme.ZeroClockTheme

@Composable
fun HomeFabMenu(
    expanded: Boolean,
    hasTodayEntry: Boolean,
    onIntent: (HomeUiIntent) -> Unit,
    modifier: Modifier = Modifier,
    guideStep: HomeGuideStep? = null,
) {
    val targetBounds = remember { mutableStateMapOf<HomeGuideStep, Rect>() }
    LaunchedEffect(guideStep, guideStep?.let { targetBounds[it] }) {
        val step = guideStep ?: return@LaunchedEffect
        val bounds = targetBounds[step] ?: return@LaunchedEffect
        onIntent(HomeUiIntent.GuideTargetMeasured(step, bounds))
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(450)) + expandVertically(
                animationSpec = tween(450),
                expandFrom = Alignment.Bottom,
            ),
            exit = shrinkVertically(
                animationSpec = tween(450),
                shrinkTowards = Alignment.Bottom,
            ),
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HomeMenuFab(
                    if (hasTodayEntry) "오늘 얘기 보기" else "털어놓기",
                    ImageVector.vectorResource(R.drawable.ic_chat_bubble),
                    modifier = Modifier.onGloballyPositioned {
                        targetBounds[HomeGuideStep.WRITE] = it.boundsInRoot()
                    },
                ) {
                    onIntent(HomeUiIntent.SelectMenu(Screen.Write.route))
                }
                HomeMenuFab(
                    "지난 얘기",
                    Icons.Default.DateRange,
                    modifier = Modifier.onGloballyPositioned {
                        targetBounds[HomeGuideStep.CALENDAR] = it.boundsInRoot()
                    },
                ) {
                    onIntent(HomeUiIntent.SelectMenu(Screen.Calendar.route))
                }
                HomeMenuFab(
                    "들여다보기",
                    Icons.Default.Search,
                    modifier = Modifier.onGloballyPositioned {
                        targetBounds[HomeGuideStep.ANALYSIS] = it.boundsInRoot()
                    },
                ) {
                    onIntent(HomeUiIntent.SelectMenu(Screen.Analysis.route))
                }
            }
        }

        FloatingActionButton(
            modifier = Modifier.border(
                width = 1.5.dp,
                color = Color(0xFFB9C8FF),
                shape = FloatingActionButtonDefaults.shape,
            ).onGloballyPositioned {
                targetBounds[HomeGuideStep.MENU] = it.boundsInRoot()
            },
            onClick = { onIntent(HomeUiIntent.ToggleMenu) },
            containerColor = Color.Transparent,
            contentColor = Color(0xFFB9C8FF),
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp,
            ),
        ) {
            Icon(
                imageVector = if (expanded) Icons.Default.Close else Icons.Default.Add,
                contentDescription = if (expanded) "메뉴 닫기" else "메뉴 열기",
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

@Composable
private fun HomeMenuFab(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ExtendedFloatingActionButton(
        modifier = modifier,
        onClick = onClick,
        containerColor = Color(0xE61B2946),
        contentColor = Color.White,
        icon = { Icon(icon, contentDescription = null) },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label)
                Spacer(Modifier.width(2.dp))
            }
        },
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000618)
@Composable
private fun HomeFabMenuPreview() {
    ZeroClockTheme { HomeFabMenu(expanded = true, hasTodayEntry = false, onIntent = {}) }
}
