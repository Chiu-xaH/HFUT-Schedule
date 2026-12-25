package com.hfut.schedule.ui.style.shader

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.hfut.schedule.logic.util.other.AppVersion
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.sharednav.common.modifier.ScaleMirrorLowerStrategy
import com.sharednav.common.modifier.scaleMirror

fun Modifier.scaleMirror(
    scale: Float
): Modifier = composed {
    val enableShader by DataStoreManager.enableLiquidGlass.collectAsState(initial = AppVersion.CAN_SHADER)
    this.scaleMirror(scale,enableShader, ScaleMirrorLowerStrategy.LAYERS)
}