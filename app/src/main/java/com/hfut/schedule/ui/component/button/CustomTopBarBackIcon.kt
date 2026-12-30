package com.hfut.schedule.ui.component.button

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.hfut.schedule.R
import com.hfut.schedule.logic.util.other.AppVersion
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.text.DIVIDER_TEXT_VERTICAL_PADDING
import com.hfut.schedule.ui.nav.destination.ControlCenterDestination
import com.hfut.schedule.ui.nav.destination.base.NavDestination
import com.hfut.schedule.ui.nav.effect.ControlCenterTransitionEffect
import com.hfut.schedule.ui.nav.effect.rememberControlCenterTransitionEffect
import com.kyant.backdrop.Backdrop
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.navigation.controller.NavigationController
import com.xah.navigation.model.action.LaunchMode
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarNavigationIcon(
    tint : Color = MaterialTheme.colorScheme.primary,
    extra : (() -> Unit)? = null
) {
    val activity = LocalActivity.current
    val navController = LocalNavController.current
    val scope = rememberCoroutineScope()
    val queue = navController.stack.reversed()
    var displayDialog by remember { mutableStateOf(false) }
    val canPop = navController.canPop()
    val surfaceColor = MaterialTheme.colorScheme.surface

    if(displayDialog) {
        Dialog(
            onDismissRequest = { displayDialog = false }
        ) {
            Box(modifier = Modifier
                .fillMaxSize()
                .clickable(
                    // 去掉水波纹
                    interactionSource = null,
                    indication = null
                ){
                    displayDialog = false
                }
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(vertical = APP_HORIZONTAL_DP)
                        .align(Alignment.TopCenter)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f, fill = false),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        LazyColumn {
                            items(queue.size) { index ->
                                val item = queue[index]
                                val dest = item.destination as NavDestination
                                val desc = dest.description
                                val title = dest.title.asString()
                                val isCurrent = index == 0
                                TransplantListItem(
                                    headlineContent = {
                                        Text(title ,fontWeight = if(isCurrent) FontWeight.Bold else FontWeight.Normal)
                                    },
                                    supportingContent = {
                                        desc?.let {
                                            Text(it)
                                        }
                                    },
                                    leadingContent = {
                                        Icon(painterResource(dest.icon),null, tint = if(isCurrent) MaterialTheme.colorScheme.primary else  LocalContentColor. current)
                                    },

                                    trailingContent = {
                                        if(isCurrent) {
                                            Icon(painterResource(R.drawable.arrow_upward),null, modifier = Modifier.rotate(-90f))
                                        }
                                    },
                                    modifier = Modifier.clickable {
                                        if(isCurrent) {
                                            displayDialog = false
                                        } else {
                                            scope.launch {
                                                navController.push(item.destination, LaunchMode.PopToExisting())
                                                displayDialog = false
                                            }
                                        }
                                    }
                                )
                                if(index != queue.size-1) {
                                    PaddingHorizontalDivider()
                                }
                            }
                        }
                    }
//                    if(navController.stack.lastOrNull()?.destination != navController.startDestination) {
//                        LargeButton(
//                            containerColor = MaterialTheme.colorScheme.errorContainer,
//                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
//                            onClick = {
//                                scope.launch {
//                                    navController.backToHome()
//                                    showToast("已回到首页")
//                                    displayDialog = false
//                                }
//                            },
//                            modifier = Modifier
//                                .padding(top = APP_HORIZONTAL_DP)
//                                .fillMaxWidth()
//                            ,
//                            text = "回到首页",
//                            icon = R.drawable.home
//                        )
//                    }
                }
            }
        }
    }

    val effect = rememberControlCenterTransitionEffect(surfaceColor)

    Box(
        modifier = Modifier
            .padding(horizontal = CARD_NORMAL_DP/2)
            .clip(CircleShape)
            .openControlCenterByDrag(navController,effect)
            .combinedClickable(
                enabled = true,
                onClick = {
                    extra?.let { it() }
                    if(canPop) {
                        navController.pop()
                    } else {
                        activity?.finish()
                    }
                },
                onDoubleClick = null,
                onLongClick = if(canPop) {
                    { displayDialog = true }
                } else {
                    null
                }
            )
    ) {
        Box(
            modifier = Modifier
                .padding(DIVIDER_TEXT_VERTICAL_PADDING - 1.dp)
                .drawBehind {
                    // 低版本没有模糊，用渐变代替
                    if(!AppVersion.CAN_MOTION_BLUR) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0f to surfaceColor.copy(alpha = 0.9f),
                                    1f to surfaceColor.copy(alpha = 0f)
                                ),
                                center = this.center,
                                radius = size.minDimension / 2f
                            )
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            val icon = remember(canPop) {
                if(canPop) {
                    R.drawable.arrow_back
                } else {
                    R.drawable.close
                }
            }
            if(AppVersion.CAN_MOTION_BLUR) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint =  surfaceColor,
                    modifier = Modifier.blur(CARD_NORMAL_DP)
                )
            }
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint =  tint,
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun LiquidTopBarNavigateIcon(
    backdrop: Backdrop,
    hazeState: HazeState,
    extra : (() -> Unit)? = null
) {
    val activity = LocalActivity.current
    val navController = LocalNavController.current
    val canPop = navController.canPop()
    LiquidButton(
        onClick = {
            extra?.let { it() }
            if(canPop) {
                navController.pop()
            } else {
                activity?.finish()
            }
        },
        backdrop = backdrop,
        hazeState = hazeState,
        isCircle = true,
        modifier = Modifier.padding(start = BUTTON_END_PADDING, end = 9.dp)
    ) {
        Icon(
            painterResource(
                if(canPop) {
                    R.drawable.arrow_back
                } else {
                    R.drawable.close
                }
            ),
            contentDescription = null
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarNavigationIconForControlCenter(
    modifier : Modifier = Modifier,
    tint : Color = MaterialTheme.colorScheme.surface,
    extra : (() -> Unit)? = null
) {
    val navController = LocalNavController.current

    IconButton (
        modifier = modifier.padding(start = APP_HORIZONTAL_DP-8.dp),
        onClick = {
            extra?.let { it() }
            navController.pop()
        },
        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor =  MaterialTheme.colorScheme.surface.copy(.75f))
    ) {
        Icon(
            painterResource(R.drawable.arrow_back),
            null,
            tint = tint,
            modifier = Modifier.size(25.5.dp)
        )
    }
}

fun Modifier.openControlCenterByDrag(
    navController : NavigationController,
    effect : ControlCenterTransitionEffect,
    threshold : Float = 0f,
) = this.pointerInput(effect,threshold,navController) {
    var accumulated = 0f
    var started = false
    var endedUp = false

    fun reset() {
        accumulated = 0f
        started = false
    }

    detectVerticalDragGestures(
        onDragStart = { reset() },
        onDragEnd = {
            if (started) {
                if (endedUp) {
                    navController.confirmPredictivePush(null)
                } else {
                    navController.cancelPredictivePush(null)
                }
            }
            reset()
        },
        onDragCancel = {
            navController.cancelPredictivePush(null)
            reset()
        }
    ) { _, dragAmount ->
        if (dragAmount > 0f) {
            endedUp = true
            accumulated += dragAmount
            if (!started && accumulated >= threshold) {
                started = true
                navController.startPredictivePushOnly(
                    destination = ControlCenterDestination,
                    effect = effect,
                    launchMode = LaunchMode.Push(keepPreviousAlive = true),
                    enableMinValue = false
                )
            }
        } else if (dragAmount < 0f) {
            endedUp = false
            accumulated = (accumulated + dragAmount).coerceAtLeast(0f)
        }
        if (started) {
            val progress = FastOutSlowInEasing.transform((accumulated / 1000).coerceIn(0f, 1f))
            navController.updatePredictivePush(progress,Offset.Zero,null)
        }
    }
}