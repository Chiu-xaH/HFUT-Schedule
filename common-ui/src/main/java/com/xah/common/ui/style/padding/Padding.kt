package com.xah.common.ui.style.padding

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.unit.dp
import com.xah.common.ui.style.APP_HORIZONTAL_DP

fun Modifier.navigationBarSupplementPadding(
    paddingSafely : Boolean = true
) = composed {
    val navigationBarHeight = getNavigationBarHeight()
    val finalPadding = if(paddingSafely) APP_HORIZONTAL_DP*2 else APP_HORIZONTAL_DP
    return@composed this.padding(
        bottom = if(navigationBarHeight > finalPadding) {
            0.dp
        } else {
            finalPadding - navigationBarHeight
        }
    )
}

/**
 * 组件需要避让底栏安全区？用这个！
 * 组件在底栏BottomBar的上侧？用Modifier.bottomBarPadding
 */
fun Modifier.appNavigationBarPadding(
    paddingSafely : Boolean = true
) = this
    .navigationBarSupplementPadding(paddingSafely)
    .navigationBarsPadding()

@Composable
fun NavigationBarPaddingSpacer() = Spacer(Modifier.appNavigationBarPadding())