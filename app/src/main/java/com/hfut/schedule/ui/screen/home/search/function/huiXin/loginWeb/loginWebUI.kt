package com.hfut.schedule.ui.screen.home.search.function.huiXin.loginWeb


import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.hfut.schedule.R
import com.hfut.schedule.application.MyApplication
import com.hfut.schedule.logic.util.helper.getCampusRegion
import com.hfut.schedule.logic.util.network.state.reEmptyLiveDta
import com.hfut.schedule.logic.util.parse.roundOffString
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.sys.JumpTransitionEffectWallpaper
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.network.api.model.response.json.huixin.HuiXinFeeType
import com.hfut.schedule.ui.component.button.BottomButton
import com.hfut.schedule.ui.component.button.LARGE_BUTTON_PADDING
import com.hfut.schedule.ui.component.button.LargeButton
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.LoadingLargeCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.text.DividerTextExpandedWith
import com.hfut.schedule.ui.component.text.HazeBottomSheetTopBar
import com.hfut.schedule.ui.nav.destination.SettingsHuiXinPasswordDestination
import com.hfut.schedule.ui.screen.card.bill.main.getHuiXinAuth
import com.hfut.schedule.ui.screen.home.search.function.huiXin.electric.PayFor
import com.hfut.schedule.ui.screen.home.search.function.jxglstu.person.getPersonInfo
import com.hfut.schedule.ui.style.special.HazeBottomSheet
import com.hfut.schedule.ui.util.state.GlobalUiStateHolder
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.common.logic.model.CampusRegion
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.logic.util.isNullOrEmptyOrBlank
import com.xah.common.logic.util.safeDiv
import com.xah.common.ui.component.status.LoadingUI
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.floating.util.LocalFloatingController
import com.xah.navigation.util.LocalNavController
import com.xah.navigation.util.windowToDestination
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import org.json.JSONObject


private const val HEFEI_TAB = 0
private const val XUANCHENG_TAB = 1
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginWebScaUI(vm : NetWorkViewModel) {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
            .fillMaxSize()
    ) {
        LoginWebUI(vm,)
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class, DelicateCoroutinesApi::class)
@Composable
fun LoginWebUI(vm : NetWorkViewModel) {
    val auth = remember { getHuiXinAuth() }
    val zjgdUrl = remember { Constant.HUI_XIN_URL + "charge-app/?name=pays&appsourse=ydfwpt&id=${HuiXinFeeType.NET_XUANCHENG.code}&name=pays&paymentUrl=${Constant.HUI_XIN_URL}plat&token=" + auth }
    val zjgdHfUrl = remember { Constant.HUI_XIN_URL + "charge-app/?name=pays&appsourse=ydfwpt&id=${HuiXinFeeType.NET_HEFEI.code}&name=pays&paymentUrl=${Constant.HUI_XIN_URL}plat&token=" + auth }
    val maxFlow by DataStoreManager.maxFlow.collectAsState(initial = MyApplication.DEFAULT_MAX_FREE_FLOW)

    // 支付用的变量
    var showDialog2 by remember { mutableStateOf(false) }
    var payNumber by remember { mutableStateOf(EMPTY_STRING) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var json by remember { mutableStateOf(EMPTY_STRING) }
    // 校园网用的变量
    val memoryWeb = prefs.getString("memoryWeb","0")
    var flow by remember { mutableStateOf(GlobalUiStateHolder.webValue.value?.flow ?: memoryWeb) }
    var fee by remember { mutableStateOf(GlobalUiStateHolder.webValue.value?.fee?: "0") }

    // 百分比
    val percent = try {
        (((flow?.toDoubleOrNull() ?: 0.0) safeDiv (1024 * maxFlow)) * 100).roundOffString(2)
    } catch (e:Exception) {
        LogUtil.error(e)
        "未知"
    }

    val str = try {
        ((flow?.toDoubleOrNull() ?: 0.0) / 1024).roundOffString(2)
    } catch (e:Exception) {
        LogUtil.error(e)
        0.0
    }

    var loading by  remember { mutableStateOf(true)}
    var refresh by  remember { mutableStateOf(true)}
    val campus = remember { getCampusRegion() }

    fun refreshFlow() {
        refresh = true
        loading = true
        CoroutineScope(Job()).launch {
            async { reEmptyLiveDta(vm.infoValue) }.await()
            async {
                if(auth == null) {
                    return@async
                }
                vm.getFee(
                    auth,
                    when(campus) {
                        CampusRegion.HEFEI -> HuiXinFeeType.NET_HEFEI
                        CampusRegion.XUANCHENG -> HuiXinFeeType.NET_XUANCHENG
                    }
                )
            }.await()
            async {
                Handler(Looper.getMainLooper()).post {
                    vm.infoValue.observeForever { result ->
                        if (result != null)
                            if(result.contains("success")&&!result.contains("账号不存在")) {
                                val webInfo = getWebInfo(vm)
                                GlobalUiStateHolder.webValue.value = webInfo
                                if (webInfo != null) {
                                    val jsonObject = JSONObject(result)
                                    val dataObject = jsonObject.getJSONObject("map").getJSONObject("data")
                                    dataObject.put("myCustomInfo", "undefined：undefined")
                                    json = dataObject.toString()
//                                    json = webInfo.postJson
                                    flow = webInfo.flow
                                    fee = webInfo.fee
                                    loading = false
                                    refresh = false
                                }
                            }
                    }
                }
            }
        }
    }

    val scope = rememberCoroutineScope()
    val uiState by vm.loginSchoolNetResponse.state.collectAsState()
    var textLogin by  remember { mutableStateOf("登录") }
    var textLogout by  remember { mutableStateOf("注销") }
    LaunchedEffect(Unit) {
        vm.loginSchoolNetResponse.emitPrepare()
    }
    val loadingLogin = uiState is NetworkUiState.Loading

    LaunchedEffect(uiState) {
        when(uiState) {
            is NetworkUiState.Error -> {
                textLogin = "登录失败"
                textLogout = "注销失败"
            }
            is NetworkUiState.Success -> {
                val data = (uiState as NetworkUiState.Success).data
                if(data) {
                    textLogin = "已登录"
                    textLogout = "注销"
                } else {
                    textLogout = "已注销"
                    textLogin   = "登录"
                }
            }
            else -> {}
        }
    }

    val context = LocalContext.current
    val navController = LocalNavController.current
    val floatingController = LocalFloatingController.current

    if(refresh) {
        refreshFlow()
    }
///////////////////////////////充值弹窗/////////////////////////////////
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

    if (showBottomSheet) {

        HazeBottomSheet (
            onDismissRequest = { showBottomSheet = false },
            showBottomSheet = showBottomSheet
        ) {
            Column(
            ) {
                HazeBottomSheetTopBar("支付订单确认", isPaddingStatusBar = false)
//                val info by remember { mutableStateOf(EMPTY_STRING) }
                var int by remember { mutableFloatStateOf(payNumber.toFloat()) }
                if(int > 0) {
                    PayFor(vm,int,"学号 ${getPersonInfo().getStudentIdFinally()}",json, HuiXinFeeType.NET_XUANCHENG)
                } else showToast("输入数值")
            }

        }
    }
    val loginUi = @Composable { campus : CampusRegion ->
        DividerTextExpandedWith("登录") {
            if(loadingLogin) {
                LoadingUI()
            } else {
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = APP_HORIZONTAL_DP)) {
                    LargeButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(.5f),
                        onClick = {
                            scope.launch {
                                vm.loginSchoolNetResponse.clear()
                                vm.loginSchoolNet(campus)
                            }
                        },
                        text = textLogin,
                        icon = R.drawable.login
                    )
                    Spacer(Modifier.width(LARGE_BUTTON_PADDING))
                    LargeButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(.5f),
                        onClick = {
                            scope.launch {
                                vm.loginSchoolNetResponse.clear()
                                vm.logoutSchoolNet(campus)
                            }
                        },
                        text = textLogout,
                        icon = R.drawable.logout,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            if(textLogin == "已登录") {
                Spacer(Modifier.height(APP_HORIZONTAL_DP/2- CARD_NORMAL_DP))
                OutlinedButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = APP_HORIZONTAL_DP),
                    shape = MaterialTheme.shapes.medium,
                    onClick = {
                        scope.launch {
                            Starter.startWebUrlInner(context,"https://www.bing.cn/")
                        }
                    }
                ) {
                    Text("测试连通性")
                }
            }
            Spacer(Modifier.height(APP_HORIZONTAL_DP/2- CARD_NORMAL_DP*(if(textLogin == "已登录")2 else 1)))
        }
    }
//////////////////////////////布局区///////////////////////////////////
    Column() {
        HazeBottomSheetTopBar("校园网", isPaddingStatusBar = false) {
            Row {
                FilledTonalIconButton(
                    onClick = {
                        refreshFlow()
                    },
                ) {
                    Icon(painterResource(R.drawable.rotate_right),null)
                }
                FilledTonalButton(
                    onClick = {
                        scope.launch {
                            Starter.startWebUrlInner(
                                context,
                                url = when(campus) {
                                    CampusRegion.HEFEI -> zjgdHfUrl
                                    CampusRegion.XUANCHENG -> zjgdUrl
                                },
                                title = "慧新易校"
                            )
                        }
                    },
                ) {
                    Text("官方充值")
                }
            }
        }
        when(campus) {
            CampusRegion.HEFEI -> {
                Column {
                    LoadingLargeCard(
                        title = "已用 $str GiB",
                        loading = loading,
                        prepare = false,
                        rightTop =  {
                            Text(text = "$flow MiB")
                        }
                    ) {
                        Row {
                            TransplantListItem(
                                headlineContent = { Text(text = "余额 ￥${fee}") },
                                overlineContent = { Text("售价未知") },
                                leadingContent = { Icon(painter = painterResource(id = R.drawable.paid), contentDescription = EMPTY_STRING)},
                                modifier = Modifier.weight(.5f)
                            )
                            TransplantListItem(
                                overlineContent = { Text(text = "免费额度未知") },
                                headlineContent = { Text(text = "已用 $percent%", fontWeight = FontWeight.Bold)},
                                leadingContent = { Icon(painterResource(R.drawable.percent), contentDescription = "Localized description",) },
                                modifier = Modifier.weight(.5f)
                            )
                        }
                        BottomButton(
                            onClick = {
                                showDialog2 = true
                            },
                            enable = loading == false,
                            text = "快速充值"
                        )
                    }
                    loginUi(CampusRegion.HEFEI)
                    SchoolNetHistoryUsage(vm)
                    DividerTextExpandedWith(text = "使用说明") {
                        CustomCard(color = cardNormalColor()) {
                            TransplantListItem(
                                headlineContent = { Text(text = "密码查看与修改") },
                                supportingContent = {
                                    Text("如您修改了校园网默认密码，请录入新的密码")
                                },
                                leadingContent = {
                                    Icon(painter = painterResource(id = R.drawable.lock), contentDescription = EMPTY_STRING)
                                },
                                modifier = Modifier.clickable {
                                    windowToDestination(
                                        floatingController,
                                        navController,
                                        SettingsHuiXinPasswordDestination,
                                        effect = JumpTransitionEffectWallpaper()
                                    )
                                }
                            )
                        }
                    }
                }
            }
            CampusRegion.XUANCHENG -> {
                Column {
                    LoadingLargeCard(
                        title = "已用 $str GiB",
                        loading = loading,
                        prepare = false,
                        rightTop =  {
                            Text(text = "$flow MiB")
                        }
                    ) {
                        Row {
                            TransplantListItem(
                                headlineContent = { Text(text = "余额 ￥${fee}") },
                                overlineContent = { Text("1GiB / ￥1") },
                                leadingContent = { Icon(painter = painterResource(id = R.drawable.paid), contentDescription = EMPTY_STRING)},
                                modifier = Modifier.weight(.5f)
                            )
                            TransplantListItem(
                                overlineContent = { Text(text = "月免费 ${maxFlow}GiB") },
                                headlineContent = { Text(text = "已用 $percent%", fontWeight = FontWeight.Bold)},
                                leadingContent = { Icon(painterResource(R.drawable.percent), contentDescription = "Localized description",) },
                                modifier = Modifier.weight(.5f)
                            )
                        }
                        BottomButton(
                            onClick = {
                                showDialog2 = true
                            },
                            enable = loading == false,
                            text = "快速充值"
                        )
                    }

                    loginUi(CampusRegion.XUANCHENG)

                    SchoolNetHistoryUsage(vm)

                    DividerTextExpandedWith(text = "使用说明") {
                        CustomCard(color = cardNormalColor()) {
                            TransplantListItem(
                                headlineContent = { Text(text = "密码查看与修改") },
                                supportingContent = {
                                    Text("如您修改了一卡通默认密码，请录入新的密码")
                                },
                                leadingContent = {
                                    Icon(painter = painterResource(id = R.drawable.lock), contentDescription = EMPTY_STRING)
                                },
                                modifier = Modifier.clickable {
                                    windowToDestination(
                                        floatingController,
                                        navController,
                                        SettingsHuiXinPasswordDestination,
                                        effect = JumpTransitionEffectWallpaper()
                                    )
                                }
                            )
                            PaddingHorizontalDivider()
                            TransplantListItem(
                                headlineContent = { Text(text = "免费时期") },
                                supportingContent = {
                                    Text(text = "假期不限额度与时间，其余时间限额月${maxFlow}GiB，且熄灯期间禁用")
                                },
                                leadingContent = {
                                    Icon(painter = painterResource(id = R.drawable.paid), contentDescription = EMPTY_STRING)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


// Compose 嵌套用lambda
// 普通函数 嵌套用嵌套函数
