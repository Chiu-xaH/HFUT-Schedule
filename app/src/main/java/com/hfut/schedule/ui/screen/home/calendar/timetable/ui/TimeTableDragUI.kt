package com.hfut.schedule.ui.screen.home.calendar.timetable.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.hfut.schedule.R
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.nav.destination.AddEventDestination
import com.hfut.schedule.ui.util.layout.onSizeChangedPx
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.container.component.base.sharedContainer
import com.xah.container.util.LocalSharedRegistry
import com.xah.navigation.util.LocalNavController
import com.xah.navigation.util.LocalNavDependencies
import kotlin.math.roundToInt

@Composable
fun TimeTableDragUI(
    offset: Offset?,
    time: String?,
    widthPx: Float,
    containerWidthPx: Float,
    containerHeightPx: Float,
    scrollState: ScrollState?,
) {
    val visible = offset != null && time != null
    // 保留最后一次非空值，fadeOut期间继续用旧位置和时间绘制
    var lastOffset by remember { mutableStateOf(Offset.Zero) }
    var lastTime by remember { mutableStateOf(EMPTY_STRING) }
    var lastScrollOffset by remember { mutableStateOf(0f) }
    val scrollOffset = if (visible) {
        (scrollState?.value ?: 0).toFloat()
    } else {
        lastScrollOffset
    }
    SideEffect {
        if (offset != null) {
            lastOffset = offset
        }
        if (time != null) {
            lastTime = time
        }
        if (visible) {
            lastScrollOffset = scrollOffset
        }
    }

    val displayOffset = offset ?: lastOffset
    val displayTime = time ?: lastTime

    var bubbleSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val maxX = (containerWidthPx - bubbleSize.width).coerceAtLeast(0f)
    val maxY = (containerHeightPx - bubbleSize.height).coerceAtLeast(0f)
    val x = (displayOffset.x - bubbleSize.width / 2f).coerceIn(0f, maxX)
    // 以手指位置作为气泡顶部
    val y = displayOffset.y.coerceIn(0f, maxY)

    val color = Pair(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.onPrimary.copy(.6f)
    )

    val finalWidth = with(density) { widthPx.toDp() }

    val dependencies = LocalNavDependencies.current
    val timeTextSize = dependencies.get<TextUnit>("timeTextSize")
    val timeTextLineHeight = dependencies.get<TextUnit>("timeTextLineHeight")
    val textSize = dependencies.get<TextUnit>("textSize")
    val lineHeight = dependencies.get<TextUnit>("lineHeight")

    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(transformOrigin = TransformOrigin(0.5f,0f)) + fadeIn(),
        exit = scaleOut(targetScale = 1.5f,transformOrigin = TransformOrigin(0.5f,0f)) + fadeOut(),
        modifier = Modifier
            .offset { IntOffset(x.roundToInt(), y.roundToInt()) },
    ) {
        val sharedRegistry = LocalSharedRegistry.current
        val navController = LocalNavController.current
        val sharedKey = remember { AddEventDestination(origin = TimeTableDragBubbleOriginKey).key }
        val hapticFeedback = LocalHapticFeedback.current

        DisposableEffect(Unit) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
            // 一次性，用后（PUSH后）即可销毁
            onDispose {
                sharedRegistry.unregister(sharedKey)
            }
        }

        if(navController.isTransitioning) {
            BackHandler {
                showToast("受场景限制，此处禁止打断动画")
                LogUtil.debug("禁止打断动画")
            }
        }

        Surface(
            modifier = Modifier
                .width(finalWidth)
                .onSizeChangedPx {
                    bubbleSize = it
                }
                .shadow(
                    elevation = APP_HORIZONTAL_DP,
                    shape = MaterialTheme.shapes.extraSmall,
                    ambientColor = MaterialTheme.colorScheme.surface,
                    spotColor = MaterialTheme.colorScheme.surface
                )
                .sharedContainer(
                    sharedKey,
                    containerColor = color.first,
                    shape = MaterialTheme.shapes.extraSmall
                )
            ,
            shape = NoneRoundShape,
            color = color.first,
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = displayTime,
                    fontSize = timeTextSize,
                    textAlign = TextAlign.Center,
                    lineHeight = timeTextLineHeight,
                    maxLines = 1,
                    color = color.second,
                )
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.add),
                        null,
                    )
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 时间气泡 顶部中央
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically { height -> height }  + fadeIn(),
            exit = scaleOut(targetScale = 1.5f) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, scrollOffset.roundToInt()) },
        ) {
            val isAnimating = this.transition.isRunning

            Text(
                text = displayTime,
                fontSize = textSize,
                textAlign = TextAlign.Center,
                lineHeight = lineHeight,
                color = color.second,
                modifier = Modifier
                    .shadow(
                        elevation = if(isAnimating) 0.dp else APP_HORIZONTAL_DP,
                        shape = CircleShape,
                        ambientColor = MaterialTheme.colorScheme.surface,
                        spotColor = MaterialTheme.colorScheme.surface
                    )
                    .background(color.first, CircleShape)
                    .padding(horizontal = CARD_NORMAL_DP * 2, vertical = CARD_NORMAL_DP),
            )
        }
    }
}

const val TimeTableDragBubbleOriginKey = "TimeTableDragBubbleOriginKey"