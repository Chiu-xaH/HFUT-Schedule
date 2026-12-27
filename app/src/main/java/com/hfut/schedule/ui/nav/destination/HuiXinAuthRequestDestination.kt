package com.hfut.schedule.ui.nav.destination

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.hfut.schedule.R
import com.hfut.schedule.logic.util.sys.getAppIconByUid
import com.hfut.schedule.logic.util.sys.getAppNameByUid
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.provider.HuiXinAuthRequestHandler
import com.hfut.schedule.ui.component.button.BUTTON_PADDING
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.dialog.LittleDialog
import com.hfut.schedule.ui.component.icon.LoadingIcon
import com.hfut.schedule.ui.component.status.StatusIcon
import com.hfut.schedule.ui.nav.destination.base.NavDestination
import com.hfut.schedule.ui.screen.card.bill.main.getHuiXinAuth
import com.hfut.schedule.ui.screen.home.calendar.jxglstu.loginHuiXin
import com.xah.common.ui.style.padding.appNavigationBarPadding
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.ui.model.text.UiText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.align.CenterScreen
import com.xah.common.ui.style.align.ColumnVertical
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.util.text
import com.xah.navigation.util.LocalNavController
import com.xah.navigation.util.LocalNavDependencies
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch

object HuiXinAuthRequestDestination : NavDestination() {

    override val key: String = "huixin_auth_request"
    override val title: UiText = text("慧新易校登录授权")
    override val icon = R.drawable.login

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun Content() {
        val vm = LocalNavDependencies.current.get<NetWorkViewModel>()
        val hazeState = rememberHazeBlur()
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
        val navController = LocalNavController.current
        val activity = LocalActivity.current
        val pending = HuiXinAuthRequestHandler.request
        val hasPending = pending != null

        LaunchedEffect(activity) {
            activity?.let {
                HuiXinAuthRequestHandler.request(it)
            }
        }

        fun close() {
            if(navController.canPop()) {
                navController.pop()
            } else {
                activity?.finishAndRemoveTask()
            }
        }

        var showWarnDialog by remember { mutableStateOf(false) }
        if(showWarnDialog) {
            LittleDialog(
                onDismissRequest = {
                    showWarnDialog = false
                },
                onConfirmation = {
                    HuiXinAuthRequestHandler.handle(true)
                    close()
                },
                hazeState = hazeState,
                dialogText = "本应用无法甄别发起方应用的意图与安全性，如果同意授权，可能会造成风险，且后续与本应用无关，是否继续？"
            )
        }

        val uiState by vm.huiXinCheckLoginResp.state.collectAsState()
        val scope = rememberCoroutineScope()
        val auth = remember { getHuiXinAuth() }
        val neverLogin = remember(auth) { auth == null }

        val refreshNetwork = suspend {
            getHuiXinAuth()?.let {
                vm.huiXinCheckLoginResp.clear()
                vm.checkHuiXinLogin(it)
            }
        }

        LaunchedEffect(Unit) {
            if(auth == null) {
                return@LaunchedEffect
            }
            if(vm.huiXinCheckLoginResp.state.value !is NetworkUiState.Success) {
                refreshNetwork()
            }
        }

        BackHandler {
            HuiXinAuthRequestHandler.handle(false)
            close()
        }

        Scaffold (
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                Column(
                    modifier = Modifier.topBarBlur(hazeState),
                ) {
                    MediumTopAppBar(
                        scrollBehavior = scrollBehavior,
                        colors = topBarTransplantColor(),
                        title = { Text(title.asString(), style = topBarTitleStyle()) },
                        navigationIcon = {
                            TopBarNavigationIcon {
                                HuiXinAuthRequestHandler.handle(false)
                            }
                        },
                    )
                }
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .appNavigationBarPadding()
                ) {
                    if(neverLogin) {
                        // 从没登陆过
                        return@Row
                    }
                    when(uiState) {
                        is NetworkUiState.Error -> {
                            var loading by remember { mutableStateOf(false) }

                            LaunchedEffect(Unit) {
                                showToast("无法检查登陆状态(${(uiState as NetworkUiState.Error).code})")
                            }

                            Button (
                                onClick = {
                                    scope.launch {
                                        refreshNetwork()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(.5f),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            ) {
                                Text("重试")
                            }
                            Spacer(Modifier.width(BUTTON_PADDING))
                            Button(
                                onClick = {
                                    scope.launch {
                                        loading = true
                                        loginHuiXin(vm)
                                        refreshNetwork()
                                        loading = false
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(.5f)
                            ) {
                                if(loading) {
                                    LoadingIcon()
                                } else {
                                    Text("刷新登录")
                                }
                            }
                        }
                        is NetworkUiState.Success -> {
                            val result = (uiState as NetworkUiState.Success).data
                            if(result) {
                                // 可以
                                Button (
                                    onClick = {
                                        HuiXinAuthRequestHandler.handle(false)
                                        close()
                                    },
                                    enabled = hasPending,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(.5f),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                ) {
                                    Text("取消")
                                }
                                Spacer(Modifier.width(BUTTON_PADDING))
                                Button(
                                    onClick = {
                                        showWarnDialog = true
                                    },
                                    enabled = hasPending,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(.5f)
                                ) {
                                    Text("允许")
                                }
                            } else {
                                var loading by remember { mutableStateOf(false) }
                                // 登陆过期了
                                Button(
                                    onClick = {
                                        scope.launch {
                                            loading = true
                                            loginHuiXin(vm)
                                            loading = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if(loading) {
                                        LoadingIcon()
                                    } else {
                                        Text("一键刷新登录")
                                    }
                                }
                            }
                        }
                        is NetworkUiState.Loading -> {
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("正在检查登录状态")
                            }
                        }
                        is NetworkUiState.Prepare -> Unit
                    }
                }
            },
        ) { innerPadding ->
            val appName = remember(pending) {
                pending?.uid?.let { uid ->
                    getAppNameByUid(uid) ?: "未知应用"
                }
            }
            Box(
                modifier = Modifier
                    .hazeSource(hazeState)
                    .fillMaxSize()
            ) {
                CenterScreen {
                    if(neverLogin) {
                        StatusIcon(
                            R.drawable.close,
                            text("未登陆过，无法为其他应用授权")
                        )
                        return@CenterScreen
                    }
                    if(hasPending) {
                        val appIcon = remember(pending) {
                            pending.uid?.let {
                                getAppIconByUid(it)
                            }
                        }
                        val size = with(LocalDensity.current) {
                            100.dp.toPx()
                        }
                        val iconBitmap = remember(appIcon) {
                            appIcon?.toBitmap(size.toInt(), size.toInt())?.asImageBitmap()
                        }
                        val text = remember(appName) { "授权给 $appName" }
                        if(iconBitmap != null) {
                            StatusIcon(iconBitmap,text)
                        } else {
                            StatusIcon(
                                R.drawable.link,
                                text(text)
                            )
                        }
                    } else {
                        StatusIcon(
                            R.drawable.link_off,
                            text("无法链接授权应用")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusIcon(
    iconBitmap : ImageBitmap,
    text : String
) {
    ColumnVertical(modifier = Modifier.fillMaxWidth().padding(top = CARD_NORMAL_DP*3)) {
        Surface(
            modifier = Modifier.size(100.dp),
            shape = MaterialTheme.shapes.largeIncreased,
        ) {
            Image(
                bitmap = iconBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(
            text = text,
            color = MaterialTheme.colorScheme.secondary.copy(.75f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = CARD_NORMAL_DP*4)
                .padding(horizontal = APP_HORIZONTAL_DP)
        )
    }
}