package com.hfut.schedule.ui.screen.home.search.function.huiXin.shower


import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Observer

import com.hfut.schedule.R
import com.hfut.schedule.application.MyApplication
import com.xah.common.logic.model.CampusRegion
import com.hfut.schedule.logic.util.helper.getCampusRegion
import com.hfut.schedule.network.api.model.response.json.huixin.HuiXinFeeType
import com.hfut.schedule.network.api.model.response.json.huixin.HuiXinShowerFeeResponse
import com.hfut.schedule.logic.util.network.state.reEmptyLiveDta
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.saveString
import com.hfut.schedule.logic.util.sys.JumpTransitionEffectWallpaper
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.network.core.GsonInstance
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.LoadingLargeCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.screen.pager.CustomTabRow
import com.hfut.schedule.ui.component.text.DividerTextExpandedWith
import com.hfut.schedule.ui.component.text.HazeBottomSheetTopBar
import com.hfut.schedule.ui.nav.destination.GuaGuaDestination
import com.hfut.schedule.ui.nav.destination.GuaGuaLoginDestination
import com.hfut.schedule.ui.screen.card.bill.main.getHuiXinAuth
import com.hfut.schedule.ui.screen.home.search.function.huiXin.electric.PayFor
import com.hfut.schedule.ui.style.special.HazeBottomSheet
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.ui.component.status.LoadingUI
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.logic.util.LogUtil
import com.xah.common.logic.util.isNullOrEmptyOrBlank
import com.xah.navigation.controller.NavigationController
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.math.BigDecimal

private fun getUrl(page : Int,) : String {
    val auth = getHuiXinAuth()
    return Constant.HUI_XIN_URL + "charge-app/?name=pays&appsourse=ydfwpt&id=${ if(page == XUANCHENG_TAB)HuiXinFeeType.SHOWER_XUANCHENG.code else HuiXinFeeType.SHOWER_HEFEI.code}&name=pays&paymentUrl=${Constant.HUI_XIN_URL}plat&token=" + auth
}
fun getInGuaGua(vm: NetWorkViewModel,navController: NavigationController,onResult : (Boolean) -> Unit) {

    lateinit var guaguaUserInfoObserver: Observer<String?> // 延迟初始化观察者

    guaguaUserInfoObserver = Observer { result ->
        if(result != null) {
            onResult(false)
            if (result.contains("成功")) {
                saveString("GuaGuaPersonInfo", result)
                vm.guaGuaUserInfo.removeObserver(guaguaUserInfoObserver) // 正常移除观察者
                navController.push(GuaGuaDestination, effect = JumpTransitionEffectWallpaper())
            } else if (result.contains("error")) {
                vm.guaGuaUserInfo.removeObserver(guaguaUserInfoObserver) // 正常移除观察者
                navController.push(GuaGuaLoginDestination, effect = JumpTransitionEffectWallpaper())
            }
        }
    }

    CoroutineScope(Job()).launch {
        async { reEmptyLiveDta(vm.guaGuaUserInfo) }.await()
        async { onResult(true) }.await()
        async { vm.getGuaGuaUserInfo() }.await()
        launch {
            Handler(Looper.getMainLooper()).post {
                vm.guaGuaUserInfo.observeForever(guaguaUserInfoObserver)
            }
        }
    }
}
private const val HEFEI_TAB = 0
private const val XUANCHENG_TAB = 1
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowerUI(vm : NetWorkViewModel, isInGuagua : Boolean = false, hazeState: HazeState) {
    val titles = remember { listOf("合肥","宣城") }
    val navController = LocalNavController.current

    val pagerState = rememberPagerState(pageCount = { titles.size }, initialPage =
        when(getCampusRegion()) {
            CampusRegion.XUANCHENG -> XUANCHENG_TAB
            CampusRegion.HEFEI -> HEFEI_TAB
        }
    )
    val auth = remember { getHuiXinAuth() }

    val savedPhoneNumber = prefs.getString("PhoneNumber",EMPTY_STRING)
    var phoneNumber by remember { mutableStateOf(savedPhoneNumber ?: EMPTY_STRING) }
    var balance by remember { mutableIntStateOf(0) }
    var givenBalance by remember { mutableStateOf(0) }
    var studentID by remember { mutableStateOf(EMPTY_STRING) }


    var showitem4 by remember { mutableStateOf(false) }

    var showButton by remember { mutableStateOf(false) }
    val showAdd by remember { mutableStateOf(false) }
    var payNumber by remember { mutableStateOf(EMPTY_STRING) }
    var showBottomSheet by remember { mutableStateOf(false) }

    var show by remember { mutableStateOf(false) }
    var json by remember { mutableStateOf(EMPTY_STRING) }

    var showDialog2 by remember { mutableStateOf(false) }

    if (showBottomSheet) {

        HazeBottomSheet (
            onDismissRequest = { showBottomSheet = false },
            showBottomSheet = showBottomSheet,
        ) {
            Column(
            ) {
                HazeBottomSheetTopBar("支付订单确认", isPaddingStatusBar = false)
                val info by remember { mutableStateOf("手机号 $phoneNumber") }
                var int by remember { mutableStateOf(payNumber.toFloat()) }
                if(int > 0) {
                    PayFor(vm,int,info,json, HuiXinFeeType.SHOWER_XUANCHENG, hazeState)
                } else showToast("输入数值")
            }

        }
    }

    if(showDialog2)
        Dialog(onDismissRequest = { showDialog2 = false }) {
            Column {
                Row(modifier = Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.Center) {
                    OutlinedCard{
                        LazyColumn(modifier = Modifier.padding(horizontal = 10.dp)) {
                            item {
                                Text(text = "选取金额 ￥${payNumber}", modifier = Modifier.padding(10.dp))
                            }
                            item {
                                LazyRow {
                                    items(5) { items ->
                                        IconButton(onClick = {
                                            if (payNumber.length < 3)
                                                payNumber += items.toString()
                                            else Toast.makeText(
                                                MyApplication.context,
                                                "最高999元",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }) { Text(text = items.toString()) }
                                    }
                                }
                            }
                            item {
                                LazyRow {
                                    items(5) { items ->
                                        val num = items + 5
                                        IconButton(onClick = {
                                            if (payNumber.length < 3)
                                                payNumber += num
                                            else Toast.makeText(MyApplication.context, "最高999元", Toast.LENGTH_SHORT).show()
                                        }) { Text(text = num.toString()) }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.Center) {
                    FilledTonalIconButton(
                        onClick = {payNumber = payNumber.replaceFirst(".$".toRegex(), EMPTY_STRING)},
                        modifier = Modifier.padding(horizontal = 5.dp)
                    ) {
                        Icon(painter = painterResource(R.drawable.backspace), contentDescription = "description")
                    }

                    FilledTonalIconButton(
                        onClick = {
                            showDialog2 = false
                            if(payNumber != EMPTY_STRING && payNumber != "0" && payNumber != "00" && payNumber != "000")
                                showBottomSheet = true
                        },
                        modifier = Modifier.padding(horizontal = 5.dp)
                    ) {
                        Icon(painterResource(R.drawable.check), contentDescription = "description")
                    }

                    FilledTonalButton(
                        onClick = {
                            showDialog2 = false
                            payNumber = "0.01"
                            showBottomSheet = true
                        },
                        modifier = Modifier.padding(horizontal = 5.dp)
                    ) {
                        Text("尝试充值0.01")
                    }
                }
            }
        }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }

    //布局///////////////////////////////////////////////////////////////////////////
    Column() {
        HazeBottomSheetTopBar("洗浴", isPaddingStatusBar = false) {
            if(pagerState.currentPage == XUANCHENG_TAB) {
                Row {
                    if(showitem4)
                        IconButton(onClick = {phoneNumber = phoneNumber.replaceFirst(".$".toRegex(), EMPTY_STRING)}) {
                            Icon(painter = painterResource(R.drawable.backspace), contentDescription = "description") }
                    FilledTonalIconButton(onClick = {
                        show = false
                        CoroutineScope(Job()).launch {
                            async {
                                showitem4 = false
                                Handler(Looper.getMainLooper()).post{
                                    vm.electricData.value = "{}"
                                }
                                saveString("PhoneNumber",phoneNumber )
                            }.await()
                            async {
                                if(auth == null) {
                                    return@async
                                }
                                vm.getFee(auth, HuiXinFeeType.SHOWER_XUANCHENG, phoneNumber = phoneNumber)
                            }.await()
                            async {
                                Handler(Looper.getMainLooper()).post{
                                    vm.showerData.observeForever { result ->
                                        if (result?.contains("success") == true) {
                                            showButton = true
                                            try {
                                                val jsons = GsonInstance.fromJson(result, HuiXinShowerFeeResponse::class.java).map.data

                                                studentID = jsons.identifier.toString()
                                                balance = jsons.accountMoney
                                                givenBalance = jsons.accountGivenMoney
                                                val jsonObject = JSONObject(result)
                                                val dataObject = jsonObject.getJSONObject("map").getJSONObject("data")
                                                dataObject.put("myCustomInfo", "undefined：$phoneNumber")
                                                json = dataObject.toString()
                                                show = true
                                            } catch (e:Exception) {
                                                LogUtil.error(e)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }) { Icon(painter = painterResource(R.drawable.search), contentDescription = "description") }

                    FilledTonalButton(
                        onClick = {
                            scope.launch {
                                Starter.startWebUrlInner(context,url = getUrl(XUANCHENG_TAB), title = "慧新易校")
                            }
                        }
                    ) {
                        Text("官方充值")
                    }
                }
            }
        }



        CustomTabRow(pagerState,titles)
        if(!isInGuagua) {
            if(loading) {
                LoadingUI("正在核对登录")
            } else {
                CardListItem(
                    headlineContent = { Text("进入呱呱物联") },
                    modifier = Modifier.clickable {
                        getInGuaGua(vm,navController) { loading = it }
                    },
                    trailingContent = {
                        Icon(painterResource(R.drawable.arrow_forward),null)
                    },
                    color = MaterialTheme.colorScheme.secondaryContainer
                )
            }
        }

        HorizontalPager(state = pagerState) { page ->
            Column() {
                when(page) {
                    HEFEI_TAB -> {
//                        Spacer(Modifier.height(APP_HORIZONTAL_DP*3))
                        CardListItem(
                            headlineContent = { Text("官方充值查询入口") },
                            modifier = Modifier.clickable {
                                scope.launch {
                                    Starter.startWebUrlInner(context,url = getUrl(HEFEI_TAB), title = "慧新易校")
                                }
                            },
                            trailingContent = {
                                Icon(painterResource(R.drawable.arrow_forward),null)
                            },
                            leadingContent = {
                                Icon(painterResource(R.drawable.search),null)
                            },
                            color = MaterialTheme.colorScheme.secondaryContainer
                        )
                        Spacer(Modifier.height(APP_HORIZONTAL_DP*3))
                    }
                    XUANCHENG_TAB -> {
                        Column {
                            Row(modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = APP_HORIZONTAL_DP), horizontalArrangement = Arrangement.Start) {
                                AssistChip(
                                    onClick = { showitem4 = !showitem4 },
                                    label = { Text(text = "手机号 ${phoneNumber}") },
                                )
                            }

                            AnimatedVisibility(
                                visible = showitem4,
                                enter = slideInVertically(
                                    initialOffsetY = { -40 }
                                ) + expandVertically(
                                    expandFrom = Alignment.Top
                                ) + scaleIn(
                                    // Animate scale from 0f to 1f using the top center as the pivot point.
                                    transformOrigin = TransformOrigin(0.5f, 0f)
                                ) + fadeIn(initialAlpha = 0.3f),
                                exit = slideOutVertically() + shrinkVertically() + fadeOut() + scaleOut(targetScale = 1.2f)
                            ) {
                                Column {
                                    Spacer(modifier = Modifier.height(7.dp))
                                    Row (modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP)){
                                        OutlinedCard{
                                            LazyColumn(modifier = Modifier.padding(horizontal = 10.dp)) {
                                                item {
                                                    Text(
                                                        text = " 选取手机号",
                                                        modifier = Modifier.padding(10.dp)
                                                    )
                                                }
                                                item {
                                                    LazyRow {
                                                        items(5) { items ->
                                                            IconButton(onClick = {
                                                                if (phoneNumber.length < 11)
                                                                    phoneNumber += items.toString()
                                                                else Toast.makeText(
                                                                    MyApplication.context,
                                                                    "11位数",
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }) { Text(text = items.toString()) }
                                                        }
                                                    }
                                                }
                                                item {
                                                    LazyRow {
                                                        items(5) { items ->
                                                            val num = items + 5
                                                            IconButton(onClick = {
                                                                if (phoneNumber.length < 11)
                                                                    phoneNumber += num
                                                                else Toast.makeText(MyApplication.context, "11位数", Toast.LENGTH_SHORT).show()
                                                            }) { Text(text = num.toString()) }
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                        }
                                    }
                                }
                            }


                            DividerTextExpandedWith(text = "查询结果") {
                                Row(modifier = Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.Center) {
                                    Spacer(modifier = Modifier.height(100.dp))
                                    LoadingLargeCard(
                                        title = if(!show)"￥XX.XX" else {     "￥${tranamt(balance)}"},
                                        loading = !show,
                                        prepare = true,
                                        rightTop = {
                                            if(show) {
                                                if(showButton)
                                                    FilledTonalButton(onClick = { if(showAdd && payNumber != EMPTY_STRING) showBottomSheet = true   else showDialog2 = true  }) { Text(text = if(showAdd && payNumber != EMPTY_STRING) "提交订单" else "快速充值") }
                                            } else FilledTonalButton(onClick = { null }) { Text(text = "快速充值") }
                                        }
                                    ) {
                                        TransplantListItem(
                                            overlineContent = {
                                                Text("手机号")
                                            },
                                            headlineContent = { Text(text = (if(!show)"1XXXXXXXXXX" else phoneNumber)) },
                                            leadingContent = { Icon(painter = painterResource(id = R.drawable.call), contentDescription = EMPTY_STRING) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(APP_HORIZONTAL_DP*3))
                            }
                        }
                    }
                }
            }
        }
    }
}
//适配
fun tranamt(bills : Int) : Float {
    return try {
        var num =( bills ).toString()
        //优化0.0X元Bug
        if(num.length == 1)
            num = "000$num"
        if(num.length == 2)
            num = "00$num"
        num = num.substring(0, num.length - 3) + "." + num.substring(num.length - 3)
        val big = BigDecimal(num)
        val num_float = big.toFloat()
        num_float
    }catch (e:Exception) {
        LogUtil.error(e)
        0.0f
    }
}
