package com.hfut.schedule.ui.screen.home.search.function.other

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hfut.schedule.R
import com.hfut.schedule.logic.model.enumeration.ChatRole
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.sys.ClipBoardHelper
import com.hfut.schedule.logic.util.sys.showDevelopingToast
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.network.api.model.response.json.ai.AiChatChoice
import com.hfut.schedule.network.api.model.response.json.ai.AiChatMsg
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.BUTTON_PADDING
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.NoPadding
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.button.containerBackDrop
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.dialog.LittleDialog
import com.hfut.schedule.ui.component.input.CustomTextField
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.status.StatusIcon
import com.hfut.schedule.ui.nav.destination.AiDestination
import com.hfut.schedule.ui.nav.destination.SettingsAiApiKeyDestination
import com.xah.common.ui.style.padding.appNavigationBarPadding
import com.hfut.schedule.ui.style.color.textFiledAllTransplant
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.bottomBarBlur
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.ui.util.ICON_DEFAULT_SIZE
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.logic.state.UiStateHolder
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.logic.util.isNotNullAndEmptyAndBlank
import com.xah.common.logic.util.isNullOrEmptyOrBlank
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.align.CenterScreen
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.common.ui.util.text
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.Locale.getDefault

/*
TODO

输入框：模型切换

右上角：TOken情况、上下文情况、保存（三期规划）

我的对话：复制、编辑并重发（二期规划）

对方对话：复制，顶部思考（四期规划）
 */

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun AI() {
    val navController = LocalNavController.current
    TransplantListItem(
        headlineContent = { ScrollText(text = AiDestination.TITLE.asString()) },
        leadingContent = {
            Box() {
                Icon(painterResource(AiDestination.ICON), contentDescription = null)
            }
        },
        modifier = Modifier.clickable {
            navController.push(AiDestination())
        }
    )
}

@Composable
fun RotatingRainbowGlow(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f

        // 角度方向彩虹渐变
        val sweepBrush = Brush.sweepGradient(
            colors = listOf(
                Color.Red.copy(.2f),
                Color.Yellow.copy(.2f),
                Color.Green.copy(.2f),
                Color.Cyan.copy(.2f),
                Color.Blue.copy(.2f),
                Color.Magenta.copy(.2f),
                Color.Red.copy(.2f) // 闭环
            ),
            center = center
        )

        // 画彩色光晕
        drawCircle(
            brush = sweepBrush,
            radius = radius,
            center = center
        )

        // 叠加一层“向外透明”的遮罩
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.Black
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center,
            blendMode = BlendMode.DstIn
        )
    }
}


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AiScreen(
    vm : NetWorkViewModel,
    keyword : String? = null,
    immediatelyRequest : Boolean = false,
) {
    val hazeState = rememberHazeBlur()
    val backdrop = rememberLayerBackdrop()
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val navController = LocalNavController.current

    var input by remember { mutableStateOf(keyword ?: EMPTY_STRING) }
    val uiState by vm.aiChatResp.state.collectAsState()
    val apiKey by DataStoreManager.apiKey.collectAsState(initial = EMPTY_STRING)

    LaunchedEffect(apiKey,keyword) {
        // ApiKey
        if(apiKey.isNullOrEmptyOrBlank()) {
            return@LaunchedEffect
        }
        // 注入对话
        if(keyword.isNotNullAndEmptyAndBlank()) {
            if(immediatelyRequest) {
                // 直接开始
                val newMsg = AiChatMsg(
                    role = ChatRole.USER.name.lowercase(),
                    content = keyword!!
                )
                vm.chatWithAi(apiKey, listOf(newMsg))
                when(val uiState = vm.aiChatResp.state.first()) {
                    is NetworkUiState.Success -> {
                        val newData = uiState.data
                        vm.aiChatResp.emitData(
                            listOf(AiChatChoice(newMsg,EMPTY_STRING)) + newData
                        )
                        input = EMPTY_STRING
                    }
                    else -> Unit
                }
                return@LaunchedEffect
            } else {
                // 注入到system
                vm.aiChatResp.inject(keyword!!)
                input = EMPTY_STRING
                return@LaunchedEffect
            }
        }
        // 非注入对话
        if(uiState is NetworkUiState.Success) {
            if(uiState.existInjected()) {
                vm.aiChatResp.emitPrepare()
            }
            return@LaunchedEffect
        }
        vm.aiChatResp.emitPrepare()
    }

    var showDeleteDialog by remember { mutableStateOf(false) }
    if(showDeleteDialog) {
        LittleDialog(
            onConfirmation = {
                input = EMPTY_STRING
                if(uiState.existInjected()) {
                    // 注入到system
                    vm.aiChatResp.inject(keyword!!)
                } else {
                    vm.aiChatResp.emitPrepare()
                }
                showDeleteDialog = false
            },
            onDismissRequest = {
                showDeleteDialog = false
            },
            dialogText = "是否清除本对话?",
            hazeState = hazeState
        )
    }

    Scaffold (
        containerColor = if(navController.previousIsAlive) Color.Transparent else MaterialTheme.colorScheme.surface,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                scrollBehavior = scrollBehavior,
                modifier = Modifier.topBarBlur(hazeState),
                colors = topBarTransplantColor(),
                title = { Text(AiDestination.TITLE.asString(), style = topBarTitleStyle()) },
                navigationIcon = {
                    TopBarNavigationIcon()
                },
                actions = {
                    val display = if(uiState is NetworkUiState.Success) {
                        !uiState.isInjected()
                    } else {
                        false
                    }
                    if(display) {
                        LiquidButton(
                            onClick = {
                                // TODO TOken、上下文情况
                                showDevelopingToast()
                            },
                            isCircle = true,
                            backdrop = backdrop,
                            hazeState = hazeState,
                            modifier = Modifier.padding(end = BUTTON_PADDING)
                        ) {
                            Icon(
                                painterResource(R.drawable.planner_review),
                                null,
                            )
                        }
                        LiquidButton(
                            onClick = {
                                // TODO 保存
                                showDevelopingToast()
                            },
                            isCircle = true,
                            backdrop = backdrop,
                            hazeState = hazeState,
                            modifier = Modifier.padding(end = BUTTON_PADDING)
                        ) {
                            Icon(
                                painterResource(R.drawable.save),
                                null,
                            )
                        }
                        LiquidButton(
                            onClick = {
                                showDeleteDialog = true
                            },
                            isCircle = true,
                            backdrop = backdrop,
                            hazeState = hazeState,
                            modifier = Modifier.padding(end = BUTTON_END_PADDING)
                        ) {
                            Icon(
                                painterResource(R.drawable.delete),
                                null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            val display = uiState !is NetworkUiState.Loading
            AnimatedVisibility(
                visible = display,
                enter = AppAnimationManager.toBottomAnimation.enter,
                exit = AppAnimationManager.toBottomAnimation.exit,
                modifier = Modifier.bottomBarBlur(hazeState)
            ) {
                CustomTextField(
                    colors = textFiledAllTransplant(),
                    modifier = Modifier
                        .appNavigationBarPadding()
                        .padding(horizontal = APP_HORIZONTAL_DP)
                        .containerBackDrop(backdrop,hazeState, MaterialTheme.shapes.medium),
                    input = input,
                    singleLine = false,
                    leadingIcon = {
                        if(false) {
                            IconButton(
                                modifier = Modifier.padding(start = CARD_NORMAL_DP*2),
                                onClick = {
                                    // TODO 切换模型
                                    showToast("更多模型支持开发中")
                                }
                            ) {
                                Icon(
                                    painterResource(R.drawable.swap_vert),
                                    null
                                )
                            }
                        } else {
                            NoPadding {
                                IconButton(
                                    modifier = Modifier.padding(start = CARD_NORMAL_DP*2),
                                    onClick = {
                                        // TODO 切换模型
                                        showToast("更多模型支持开发中")
                                    }
                                ) {
                                    Image(
                                        painterResource(R.drawable.deepseek_icon),
                                        null,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .size(ICON_DEFAULT_SIZE+4.dp)
                                    )
                                }
                            }
                        }
                    },
                    trailingIcon = {
                        IconButton(
                            enabled = input.isNotEmpty() && uiState !is NetworkUiState.Loading,
                            onClick = {
                                scope.launch {
                                    val oldList = (uiState as? NetworkUiState.Success)?.data ?: emptyList()
                                    val newMsg = AiChatMsg(
                                        role = ChatRole.USER.name.lowercase(),
                                        content = input
                                    )
                                    vm.chatWithAi(
                                        apiKey,
                                        oldList.map { it.message } + newMsg
                                    )
                                    when(val uiState = vm.aiChatResp.state.first()) {
                                        is NetworkUiState.Success -> {
                                            val newData = uiState.data
                                            vm.aiChatResp.emitData(
                                                oldList + AiChatChoice(newMsg,EMPTY_STRING) + newData
                                            )
                                            input = EMPTY_STRING
                                        }
                                        is NetworkUiState.Error -> {
                                            val errorData = uiState
                                            // 复原对话
                                            vm.aiChatResp.emitData(oldList)
                                            showToast(errorData.exception?.message ?: "错误")
                                            errorData.exception?.let {
                                                LogUtil.error(it)
                                            }
                                        }
                                        else -> Unit
                                    }
                                }
                            }
                        ) {
                            Icon(
                                painterResource(R.drawable.arrow_upward),
                                null
                            )
                        }
                    },
                    label = {
//                        Text("输入内容后发送")
                        Text("DeepSeek v4 Flash")
                    }
                ) {
                    input = it
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .backDropSource(backdrop)
        ) {
            if(apiKey.isNullOrEmptyOrBlank()) {
                CenterScreen {
                    StatusIcon(
                        R.drawable.settings,
                        text("请先点击配置ApiKey"),
                        onTextClick = {
                            navController.push(SettingsAiApiKeyDestination)
                        }
                    )
                }
                return@Column
            }
            CommonNetworkScreen(
                uiState,
                onReload = {
                    input = EMPTY_STRING
                    vm.aiChatResp.emitPrepare()
                },
                prepareContent = {
                    StatusIcon(
                        R.drawable.waving_hand,
                        text("发送消息以开始对话")
                    )
                }
            ) {
                val data = (uiState as NetworkUiState.Success).data
                LazyColumn {
                    item { InnerPaddingHeight(innerPadding,true) }
                    items(data.size, key = { it }) { index ->
                        val item = data[index]
                        var fold by rememberSaveable { mutableStateOf(index == 0 && keyword.isNotNullAndEmptyAndBlank()) }
                        ChatMsgUI(item,fold) {
                            fold = it
                        }
                    }
                    item { InnerPaddingHeight(innerPadding,false) }
                }
            }
        }
    }
}

@Composable
private fun ChatMsgUI(
    item: AiChatChoice,
    fold : Boolean,
    onFoldChange : (Boolean) -> Unit
) {
    val role = when (item.message.role.uppercase()) {
        ChatRole.USER.name -> ChatRole.USER
        ChatRole.ASSISTANT.name -> ChatRole.ASSISTANT
        ChatRole.SYSTEM.name -> ChatRole.SYSTEM
        else -> null
    }

    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = APP_HORIZONTAL_DP)) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = when(role) {
                ChatRole.USER -> MaterialTheme.colorScheme.secondaryContainer
                ChatRole.ASSISTANT -> cardNormalColor()
                else -> MaterialTheme.colorScheme.errorContainer
            },
            modifier = Modifier
                .align(
                    if(role == ChatRole.USER) {
                        Alignment.CenterEnd
                    } else {
                        Alignment.CenterStart
                    }
                )
                .padding(vertical = CARD_NORMAL_DP*2)
                .combinedClickable(
                    onClick = {
                        if(role == ChatRole.USER) {
                            // TODO 编辑
                            showToast("编辑功能开发中")
                        } else {
                            onFoldChange(!fold)
                        }
                    },
                    onLongClick = {
                        ClipBoardHelper.copy(item.message.content)
                    }
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = APP_HORIZONTAL_DP/3, horizontal = APP_HORIZONTAL_DP/2)
            ) {
                Text(
                    item.message.content,
                    maxLines = if(fold) 3 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun NetworkUiState<List<AiChatChoice>>.existInjected() =
    this is NetworkUiState.Success &&
    this.data.isNotEmpty() &&
    this.data[0].message.role.uppercase(getDefault()) == ChatRole.SYSTEM.name

private fun NetworkUiState<List<AiChatChoice>>.isInjected() =
    this is NetworkUiState.Success &&
    this.data.size == 1 &&
    this.data[0].message.role.uppercase(getDefault()) == ChatRole.SYSTEM.name

// 注入到system
private fun UiStateHolder<List<AiChatChoice>>.inject(keyword : String) {
    val newMsg = AiChatMsg(
        role = ChatRole.SYSTEM.name.lowercase(),
        content = keyword
    )
    this.emitData(
        listOf(AiChatChoice(newMsg,EMPTY_STRING))
    )
}