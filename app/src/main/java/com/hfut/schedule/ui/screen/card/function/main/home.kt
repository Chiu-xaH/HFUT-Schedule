package com.hfut.schedule.ui.screen.card.function.main


import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.hfut.schedule.R
import com.hfut.schedule.logic.model.enumeration.CardBarItems
import com.hfut.schedule.logic.network.repo.UniAppRepository
import com.hfut.schedule.logic.util.parse.roundOffString
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.logic.util.sys.Starter.refreshLogin
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.largeCardColor
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.icon.LoadingIcon
import com.hfut.schedule.ui.component.screen.RefreshIndicator
import com.hfut.schedule.ui.component.text.DividerTextExpandedWith
import com.hfut.schedule.ui.component.text.HazeBottomSheetTopBar
import com.hfut.schedule.ui.nav.destination.SearchBillsDestination
import com.hfut.schedule.ui.screen.card.bill.TodayBills
import com.hfut.schedule.ui.screen.card.bill.main.getHuiXinAuth
import com.hfut.schedule.ui.screen.card.function.CardLimit
import com.hfut.schedule.ui.screen.card.function.SelecctDateRange
import com.hfut.schedule.ui.screen.home.calendar.jxglstu.loginHuiXin
import com.hfut.schedule.ui.screen.home.focus.funiction.initCardNetwork
import com.hfut.schedule.ui.screen.home.search.function.huiXin.electric.EleUI
import com.hfut.schedule.ui.screen.home.search.function.huiXin.loginWeb.LoginWebScaUI
import com.hfut.schedule.ui.screen.home.search.function.huiXin.shower.ShowerUI
import com.hfut.schedule.ui.screen.home.search.function.huiXin.washing.WashingUI
import com.hfut.schedule.ui.screen.home.search.function.jxglstu.person.getPersonInfo
import com.xah.common.ui.style.padding.NavigationBarPaddingSpacer
import com.xah.common.ui.style.padding.appNavigationBarPadding
import com.hfut.schedule.ui.style.special.HazeBottomSheet
import com.hfut.schedule.ui.style.special.coverBlur
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.ui.util.navigation.navigateForBottomBar
import com.hfut.schedule.ui.util.state.GlobalUiStateHolder
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.container.component.base.SharedContainer
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun loadTodayPay(vm: NetWorkViewModel) : State<String> = produceState(initialValue = "--") {
    var total = 0.0
    try {
        val uiState = vm.huiXinBillResult.state.first { it !is NetworkUiState.Loading }
        if(uiState is NetworkUiState.Success) {
            val list = uiState.data.records
            for (item in list) {
                val get = item.jndatetimeStr
                val name = item.resume
                val todayDate = get.substringBefore(" ")
                var num = item.tranamt.toString()
                // 优化0.0X元Bug
                if(num.length == 1)
                    num = "00$num"
                num = num.substring(0, num.length - 2) + "." + num.substring(num.length - 2)
                if (DateTimeManager.Date_yyyy_MM_dd == todayDate) {
                    if (!name.contains("充值")) total += num.toFloat()
                }
            }
            value = total.roundOffString(2)
        }
    } catch (e : Exception) {
        LogUtil.error(e)
        value = total.roundOffString(2)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun CardHomeScreen(innerPadding : PaddingValues, vm : NetWorkViewModel, navController :  NavHostController, hazeState: HazeState) {
    //刷新
    var refreshing by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    // 用协程模拟一个耗时加载
    val scope = rememberCoroutineScope()
    val states = rememberPullRefreshState(refreshing = refreshing, onRefresh = {
        scope.launch {
            async {
                refreshing = true
                loading = true
            }.await()
            async { initCardNetwork(vm) }.await()
            async {
                delay(500)
                refreshing = false
                loading = false
            }
        }
    })
    val context = LocalContext.current
    val navTopController = LocalNavController.current

    var showBottomSheet_Range by remember { mutableStateOf(false) }
    var showBottomSheet_Search by remember { mutableStateOf(false) }
    var showBottomSheet_Settings by remember { mutableStateOf(false) }
    var showBottomSheet_ELectric by remember { mutableStateOf(false) }
    var showBottomSheet_Web by remember { mutableStateOf(false) }
    val sheetState_Web = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetState_Shower = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetState_Washing = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet_Shower by remember { mutableStateOf(false) }
    var showBottomSheet_Washing by remember { mutableStateOf(false) }
    var showBottomSheet_Fee by remember { mutableStateOf(false) }
    var showBottomSheet_Toady by remember { mutableStateOf(false) }
    var showBottomSheet_Lost by remember { mutableStateOf(false) }

    val cardValue by remember { derivedStateOf { GlobalUiStateHolder.cardValue } }
    val str by loadTodayPay(vm)

    var text by remember { mutableStateOf(cardValue?.balance ?: prefs.getString("card","00")) }
    var name by remember { mutableStateOf(cardValue?.name ?: getPersonInfo().getNameFinally()) }
    var nows by remember { mutableStateOf(cardValue?.now ?: prefs.getString("card_now","00")) }
    var settles by remember { mutableStateOf(cardValue?.settle ?: prefs.getString("card_settle","00")) }

    val auth = remember { getHuiXinAuth() }
    val payUrl = remember(auth) { Constant.HUI_XIN_URL + "plat/pay" + "?synjones-auth=" + auth }
    val urlHuiXin = remember(auth)  { Constant.HUI_XIN_URL + "plat" + "?synjones-auth=" + auth }

    LaunchedEffect(cardValue) {
        text = cardValue?.balance ?: prefs.getString("card","00")
        name = cardValue?.name ?: getPersonInfo().getNameFinally()
        nows = cardValue?.now ?: prefs.getString("card_now","00")
        settles = cardValue?.settle ?: prefs.getString("card_settle","00")
    }

    if(showBottomSheet_Fee) {
        HazeBottomSheet(
            onDismissRequest = {
                showBottomSheet_Fee = false
            },
            showBottomSheet = showBottomSheet_Fee,
//            isFullScreen = false
        ) {
            Column(
            ) {
                HazeBottomSheetTopBar("缴费与查询", isPaddingStatusBar = false)

//                    MyCustomCard {
                CardListItem(
                    headlineContent = { Text(text = "电费") },
                    leadingContent = {
                        Icon(painterResource(id = R.drawable.flash_on), contentDescription = EMPTY_STRING)
                    },
                    modifier = Modifier.clickable { showBottomSheet_ELectric = true }
                )
//                    }
//                    MyCustomCard{
                CardListItem(
                    headlineContent = { Text(text = "网费"  ) },
                    leadingContent = {
                        Icon(painterResource(id = R.drawable.net), contentDescription = EMPTY_STRING)
                    },
                    modifier = Modifier.clickable { showBottomSheet_Web= true }
                )
//                    }
//                    MyCustomCard {
                CardListItem(
                    headlineContent = { Text(text = "洗浴" ) },
                    leadingContent = {
                        Icon(painterResource(id = R.drawable.bathtub), contentDescription = EMPTY_STRING)
                    },
                    modifier = Modifier.clickable { showBottomSheet_Shower = true }
                )
//                    }
                CardListItem(
                    headlineContent = { Text(text = "洗衣机") },
                    leadingContent = {
                        Icon(painterResource(id = R.drawable.local_laundry_service), contentDescription = EMPTY_STRING)
                    },
                    modifier = Modifier.clickable {
                        showBottomSheet_Washing = true
                    }
                )

                CardListItem(
                    headlineContent = { Text("慧新易校平台") },
                    leadingContent = {
                        Icon(painterResource(R.drawable.arrow_forward), contentDescription = EMPTY_STRING)
                    },
                    modifier = Modifier.clickable {
                        scope.launch {
                            Starter.startWebUrlInner(context,urlHuiXin,"慧新易校")
                        }
                    }
                )
                NavigationBarPaddingSpacer()
            }
        }
    }

    if (showBottomSheet_ELectric) {
        HazeBottomSheet(
            onDismissRequest = {
                showBottomSheet_ELectric = false
            },
            showBottomSheet = showBottomSheet_ELectric,
        ) {
            EleUI(vm = vm,hazeState)
        }
    }

    if (showBottomSheet_Web) {
        HazeBottomSheet(
            onDismissRequest = {
                showBottomSheet_Web = false
            },
            showBottomSheet = showBottomSheet_Web
        ) {
            LoginWebScaUI( vm,)
        }
    }

    if (showBottomSheet_Shower) {
        HazeBottomSheet(
            onDismissRequest = {
                showBottomSheet_Shower = false
            },
            showBottomSheet = showBottomSheet_Web,
        ) {
            ShowerUI(vm,hazeState = hazeState)
        }
    }

    if (showBottomSheet_Washing) {
        HazeBottomSheet(
            showBottomSheet = showBottomSheet_Web,
            onDismissRequest = {
                showBottomSheet_Washing = false
            },
        ) {
            WashingUI()
        }
    }

    if(showBottomSheet_Range) {
        HazeBottomSheet(
            onDismissRequest = {
                showBottomSheet_Range = false
            },
            showBottomSheet = showBottomSheet_Range
//            sheetState = sheetState_Range,
//            shape = bottomSheetRound(sheetState_Range)
        ) { SelecctDateRange(vm) }
    }

    if (showBottomSheet_Settings) {
        HazeBottomSheet(
            onDismissRequest = {
                showBottomSheet_Settings = false
            },
            showBottomSheet = showBottomSheet_Settings,
//            expandFully = false
//            sheetState = sheetState_Settings,
//            shape = bottomSheetRound(sheetState_Settings)
        ) { CardLimit(vm) }
    }

    if(showBottomSheet_Toady) {
        HazeBottomSheet(
            onDismissRequest = { showBottomSheet_Toady = false },
//            sheetState = sheetState_Today,
//            shape = bottomSheetRound(sheetState_Today),
//            expandFully = false,
            showBottomSheet = showBottomSheet_Toady,
        ){
            TodayBills(vm)
        }
    }
    if(showBottomSheet_Lost) {
        HazeBottomSheet(
            onDismissRequest = { showBottomSheet_Lost = false },
            showBottomSheet = showBottomSheet_Lost,
        ){
            CardLostScreen(vm)
        }
    }

    val scale = animateFloatAsState(
        targetValue = if (refreshing) 0.9f else 1f, // 按下时为0.9，松开时为1
        //animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        animationSpec = tween(AppAnimationManager.ANIMATION_SPEED / 2, easing = LinearOutSlowInEasing),
        label = EMPTY_STRING // 使用弹簧动画
    )
    val scale2 = animateFloatAsState(
        targetValue = if (refreshing) 0.97f else 1f, // 按下时为0.9，松开时为1
        //animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        animationSpec = tween(AppAnimationManager.ANIMATION_SPEED / 2, easing = LinearOutSlowInEasing),
        label = EMPTY_STRING // 使用弹簧动画
    )

    Box(modifier = Modifier
        .fillMaxHeight()
        .pullRefresh(states)) {
        LazyColumn {
            item {
                //////////////////////////////////////////////////////////////////////////////
                InnerPaddingHeight(innerPadding,true)
                Spacer(modifier = Modifier.height(CARD_NORMAL_DP*2))

                DividerTextExpandedWith(text = "校园卡") {
                    Card(
//                        elevation = CardDefaults.cardElevation(defaultElevation = APP_HORIZONTAL_DP),
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(scale2.value)
                            .padding(horizontal = APP_HORIZONTAL_DP, vertical = CARD_NORMAL_DP*2),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(largeCardColor(MaterialTheme.colorScheme.surfaceContainer))
                    ) {
                        Column(modifier = Modifier
                            .coverBlur(loading)
                            .scale(scale.value)
                            ) {
                            TransplantListItem(
                                headlineContent = { Text(text = "校园一卡通") },
                                trailingContent = {
                                    FilledTonalIconButton(onClick = {
                                        scope.launch {
                                            Starter.startWebUrlInner(context,payUrl,"付款码", icon = R.drawable.barcode)
                                        }
                                    }) {
                                        Icon(painter = painterResource(id = R.drawable.barcode), contentDescription = EMPTY_STRING)
                                    }
                                }
                            )
                            TransplantListItem(headlineContent = { Text(text = "￥$text", fontSize = 28.sp) },
                                trailingContent = {
                                    Text(text = "待圈存 ￥${settles}\n卡余额 ￥${nows}")
                                })
                            Row {
                                TransplantListItem(
                                    modifier = Modifier
                                        .weight(.5f)
                                        .clickable {
                                            if (text != null) {
                                                //余额不足//未登录//正常
                                                if (text != "00" && text!!.toDouble() < 10) {
                                                    Starter.startAppUrl(
                                                        context,
                                                        Constant.ALIPAY_CARD_URL
                                                    )
                                                } else if (text == "00") {
                                                    refreshLogin(context)
                                                } else {
                                                    showToast("未检测出问题,若卡仍异常请咨询有关人士")
                                                }
                                            }
                                        },
                                    headlineContent = {
                                        if (text != null)
                                            Text(text = if(text != "00" && text!!.toDouble() < 10) "余额不足"  else if(text == "00") "未登录" else "正常")
                                    },
                                    overlineContent = { Text(text = "状态")},
                                    leadingContent = {
                                        if (text != null) {
                                            Icon(painter =
                                            painterResource(id =
                                            if(text != "00" && text!!.toDouble() < 10) R.drawable.add_circle  else if(text == "00") R.drawable.login else R.drawable.check_circle
                                            )  , contentDescription = EMPTY_STRING)
                                        }
                                    })
                                TransplantListItem(
                                    modifier = Modifier
                                        .weight(.5f)
                                        .clickable { showBottomSheet_Toady = true },
                                    headlineContent = { Text(text = "￥$str",fontWeight = FontWeight.Bold) },
                                    overlineContent = { Text(text = "今日支出")},
                                    leadingContent = { Icon(painter = painterResource(id = R.drawable.send_money), contentDescription = EMPTY_STRING)})
                            }
                            //  limitRow(vmUI)
                        }
                    }
                }

                DividerTextExpandedWith(text = "功能") {
                    CustomCard(color = MaterialTheme.colorScheme.surface) {
                        TransplantListItem(
                            headlineContent = { Text(text = "账单") },
                            supportingContent = { Text(text = "按消费先后查看交易记录")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.receipt_long), contentDescription = EMPTY_STRING) },
                            modifier = Modifier.clickable { navController.navigateForBottomBar(CardBarItems.BILLS.name) }
                        )
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "统计") },
                            supportingContent = { Text(text = "按时间段归纳统计消费")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.leaderboard), contentDescription = EMPTY_STRING) },
                            modifier = Modifier.clickable { navController.navigateForBottomBar(CardBarItems.COUNT.name) }
                        )
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "充值") },
                            supportingContent = { Text(text = "跳转至支付宝校园卡页面")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.add_card), contentDescription = EMPTY_STRING)},
                            modifier = Modifier.clickable { Starter.startAppUrl(context,Constant.ALIPAY_CARD_URL) }
                        )
                        PaddingHorizontalDivider()
                        SharedContainer(
                            key = SearchBillsDestination.key,
                            shape = NoneRoundShape,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            TransplantListItem(
                                color = MaterialTheme.colorScheme.surface,
                                headlineContent = { Text(text = "搜索") },
                                supportingContent = { Text(text = "仅检索流水的标题")},
                                leadingContent = { Icon(painter = painterResource(id = R.drawable.search), contentDescription = EMPTY_STRING)},
                                modifier = Modifier.clickable { navTopController.push(SearchBillsDestination) }
                            )
                        }
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "状态") },
                            supportingContent = { Text(text = "挂失 解挂")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.pie_chart), contentDescription = EMPTY_STRING)},
                            modifier = Modifier.clickable {
                                scope.launch {
                                    Starter.startWebUrlInner(context,"${Constant.HUI_XIN_URL}campus-card/cardOperation" + "?synjones-auth=" + auth,"挂失 解挂", icon = R.drawable.pie_chart)
                                }
                            }
                        )
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "付款码") },
                            supportingContent = { Text(text = "在支持扫码的食堂支付机使用以替代实体卡")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.barcode), contentDescription = EMPTY_STRING)},
                            modifier = Modifier.clickable {
                                scope.launch {
                                    Starter.startWebUrlInner(context,payUrl,"付款码", icon = R.drawable.barcode)
                                }
                            }
                        )
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "生活缴费") },
                            supportingContent = { Text(text = "查询网费、宿舍电费、洗浴使用情况并缴费")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.paid), contentDescription = EMPTY_STRING)},
                            modifier = Modifier.clickable { showBottomSheet_Fee = true }
                        )
                        PaddingHorizontalDivider()
                        RefreshHuiXin(vm,false)
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "修改密码") },
                            supportingContent = { Text(text = "修改一卡通及其校园网的密码，初始密码为身份证后六位(末尾为X则为X的前六位)")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.lock_reset), contentDescription = EMPTY_STRING)},
                            modifier = Modifier.clickable {
                                scope.launch {
                                    Starter.startWebUrlInner(context,"${Constant.HUI_XIN_URL}campus-card/cardSetPwd" + "?synjones-auth=" + auth,"修改密码", icon = R.drawable.lock_reset)
                                }
                            }
                        )
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "慧新易校") },
                            supportingContent = { Text(text = "进入慧新易校平台进行更多操作")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.corporate_fare), contentDescription = EMPTY_STRING)},
                            modifier = Modifier.clickable {
                                scope.launch {
                                    Starter.startWebUrlInner(context,urlHuiXin,"慧新易校", icon = R.drawable.corporate_fare)
                                }
                            }
                        )
                        /*
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "限额(接口废弃)") },
                            supportingContent = { Text(text = "超出设置的日额度后需在支付机输入密码")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.block), contentDescription = EMPTY_STRING)},
                            modifier = Modifier.clickable { showBottomSheet_Settings = true }
                        )
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "范围支出(接口废弃)") },
                            supportingContent = { Text(text = "手动点选范围查询总消费")},
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.arrow_range), contentDescription = EMPTY_STRING)},
                            modifier = Modifier.clickable { showBottomSheet_Range = true }
                        )
                         */
                    }
                }
                InnerPaddingHeight(innerPadding,false)
            }
        }
        RefreshIndicator(refreshing, states,
            Modifier
                .align(Alignment.TopCenter)
                .padding(innerPadding))
    }
}

@Composable
fun limitRow() {
    val cardValue by remember { derivedStateOf { GlobalUiStateHolder.cardValue } }

    val limit by remember { mutableStateOf(cardValue?.autoTransLimit ?: 0) }
    val amt by remember { mutableStateOf(cardValue?.autoTransAmt?: 0) }


    Row {
        TransplantListItem(
            modifier = Modifier
                .weight(.5f)
                .clickable { },
            headlineContent = { Text(text = "￥${limit}") },
            overlineContent = { Text(text = "自动转账限额")},
            leadingContent = { Icon(painter = painterResource(id = R.drawable.block), contentDescription = EMPTY_STRING)})
        TransplantListItem(
            modifier = Modifier
                .weight(.5f)
                .clickable { },
            headlineContent = { Text(text = "￥${amt}") },
            overlineContent = { Text(text = "自动转账金额")},
            leadingContent = { Icon(painter = painterResource(id = R.drawable.do_not_disturb_on), contentDescription = EMPTY_STRING)})
    }
}

@Composable
fun CardLostScreen(vm : NetWorkViewModel) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            HazeBottomSheetTopBar("挂失 解挂")
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

        }
    }
}


@Composable
fun RefreshHuiXin(vm: NetWorkViewModel,showOnCas : Boolean = false) {
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    TransplantListItem(
        headlineContent = { Text(text = if(!showOnCas)"刷新登录状态" else "一键刷新登陆状态(慧新易校)") },
        supportingContent = { Text(text = "若慧新易校(一卡通)相关功能(包括缴费)登录失效,可点击刷新")},
        leadingContent = {
            if(loading) {
                LoadingIcon()
            } else {
                Icon(painter = painterResource(id = R.drawable.rotate_right), contentDescription = EMPTY_STRING)
            }
        },
        modifier = Modifier.clickable {
            scope.launch {
                loading = true
                loginHuiXin(vm)
                loading = false
            }
        }
    )
}

@Composable
fun RefreshUniApp(showOnCas : Boolean = false) {
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    TransplantListItem(
        headlineContent = { Text(text = if(!showOnCas)"刷新登录状态" else "一键刷新登陆状态(合工大教务)") },
        supportingContent = { Text(text = "若同班同学、教室、全校培养方案登录失效,可点击刷新")},
        leadingContent = {
            if(loading) {
                LoadingIcon()
            } else {
                Icon(painter = painterResource(id = R.drawable.rotate_right), contentDescription = EMPTY_STRING)
            }
        },
        modifier = Modifier.clickable {
            scope.launch {
                loading = true
                UniAppRepository.login()
                loading = false
            }
        }
    )
}

