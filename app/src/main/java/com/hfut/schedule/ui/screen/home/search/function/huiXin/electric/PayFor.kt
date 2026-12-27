package com.hfut.schedule.ui.screen.home.search.function.huiXin.electric

import android.annotation.SuppressLint
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hfut.schedule.R
import com.hfut.schedule.network.api.model.response.json.huixin.HuiXinFeeType
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.text.HazeBottomSheetTopBar
import com.hfut.schedule.ui.component.dialog.LittleDialog
import com.hfut.schedule.ui.component.status.StatusIcon
 
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.screen.card.bill.main.getHuiXinAuth
import com.hfut.schedule.ui.screen.home.cube.sub.CirclePoint
import com.hfut.schedule.ui.screen.home.cube.sub.KeyBoard
import com.hfut.schedule.ui.screen.home.search.function.huiXin.loginWeb.getHuiXinPsk
import com.hfut.schedule.ui.style.special.HazeBottomSheet
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.logic.util.isNullOrEmptyOrBlank
import com.xah.common.ui.style.padding.NavigationBarPaddingSpacer
import com.xah.common.ui.util.text
import dev.chrisbanes.haze.HazeState
import kotlin.collections.iterator


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayFor(vm : NetWorkViewModel, payNumber : Float, tipInfo : String, json : String, type : HuiXinFeeType, hazeState: HazeState = HazeState()) {
    var showDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f, // 按下时为0.9，松开时为1
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = EMPTY_STRING // 使用弹簧动画
    )

    if(showDialog) {
        LittleDialog(
            onDismissRequest = { showDialog = false },
            onConfirmation = {
                showDialog = false
                showBottomSheet = true
            },
            dialogTitle = "确认支付吗",
            dialogText = "是否核定好信息无误,交错后或者由于对方接口变动造成的损失请自行处理",
            hazeState = hazeState
        )
    }

    val psk = SharedPrefs.prefs.getString("pins",null)
    var password by remember { mutableStateOf(EMPTY_STRING) }
    var passwordStatus by remember { mutableStateOf("请输入密码") }
    var showBottomSheet_pin by remember { mutableStateOf(false) }

    if (showBottomSheet_pin) {
        if(password.length != 6) {
            HazeBottomSheet(
                onDismissRequest = {
                    showBottomSheet_pin = false
                },
                showBottomSheet = showBottomSheet_pin,
            ) {
                Column {
                    Spacer(Modifier.height(APP_HORIZONTAL_DP*1.5f))
                    CirclePoint(text = passwordStatus, password = password)
                    Spacer(modifier = Modifier.height(CARD_NORMAL_DP*8))
                    KeyBoard(
                        modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP),
                        onKeyClick = { num ->
                            if (password.length < 6) {
                                password += num.toString()
                            }
                        },
                        onBackspaceClick = {
                            if (password.isNotEmpty()) {
                                password = password.dropLast(1)
                            }
                        }
                    )
                    NavigationBarPaddingSpacer()
                }
            }
        } else {
            //验证密码
            if(psk == password) {
                showBottomSheet = true
            } else {
                //密码错了
                passwordStatus = "密码错误"
                password = EMPTY_STRING
            }
        }
    }

    if (showBottomSheet) {
        HazeBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            showBottomSheet = showBottomSheet,
        ) {
            Column(
                modifier = Modifier
            ) {
                HazeBottomSheetTopBar("支付结果", isPaddingStatusBar = false)
                PayStatusUI(vm,payNumber,json,type)
                NavigationBarPaddingSpacer()
            }
        }
    }



    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Icon(
            painter = painterResource(R.drawable.send_money),
            contentDescription = EMPTY_STRING,
            Modifier.size(100.dp),
            tint = MaterialTheme.colorScheme.primary
        )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Text(text = "￥${payNumber}", fontSize = 48.sp,)
    }
    Spacer(modifier = Modifier.height(CARD_NORMAL_DP*4))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Text(text = tipInfo,fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
    Spacer(modifier = Modifier.height(CARD_NORMAL_DP*8))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Button(onClick = {
//            if(!SharedPrefs.prefs.getBoolean("SWITCHPIN",false))
            showDialog = true
//            else {
//                showBottomSheet_pin = true
//            }
        },
            interactionSource = interactionSource,
            modifier = Modifier
                .weight(1f)
                .scale(scale.value)
                .padding(horizontal = APP_HORIZONTAL_DP)) {
            Text(text = "支付")
        }
    }
    NavigationBarPaddingSpacer()
}

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
private fun PayStatusUI(vm : NetWorkViewModel, payNumber : Float, json: String, type : HuiXinFeeType) {
    val auth = remember { getHuiXinAuth() }
    val uiState by vm.payResultData.state.collectAsState()

    LaunchedEffect(Unit) {
        vm.orderIdData.clear()
        vm.uuIdData.clear()
        vm.payResultData.clear()
        if(auth == null) {
            return@LaunchedEffect
        }
        // 开始
        vm.payStep1(auth,json, payNumber,type)
        val orderId = (vm.orderIdData.state.value as? NetworkUiState.Success)?.data ?: return@LaunchedEffect
        vm.payStep2(auth,orderId,type)
        val map = (vm.uuIdData.state.value as? NetworkUiState.Success)?.data ?: return@LaunchedEffect
        var uuid = EMPTY_STRING
        var passwordKey = EMPTY_STRING
        for((key,value) in map) {
            uuid = key
            passwordKey = value
        }
        val pwd = getPsk(passwordKey) ?: return@LaunchedEffect
        vm.payStep3(auth,orderId,pwd,uuid,type)
    }

    CommonNetworkScreen(uiState,isFullScreen = false, onReload = { showToast("禁止刷新") }) {
        val msg = (uiState as NetworkUiState.Success).data
        StatusIcon(R.drawable.send_money, text(msg))
    }
}

suspend fun getPsk(key : String) : String? {
    var result = EMPTY_STRING
    return try {
        val psk = getHuiXinPsk()
        if (psk != null) {
            for(i in psk.indices) {
                for(j in key.indices) {
                    if(key[j] == psk[i]) {
                        result = result.plus(j)
                    }
                }
            }
        }
        result
    } catch (e : Exception) {
        LogUtil.error(e)
        null
    }
}

suspend fun getSecurePskForLogin(key : String) : String? {
    var result = EMPTY_STRING
    return try {
        val psk = getHuiXinPsk()
        psk?.forEach { item ->
            result += key[item.toString().toInt()]
        }
        result
    } catch (e : Exception) {
        LogUtil.error(e)
        null
    }
}