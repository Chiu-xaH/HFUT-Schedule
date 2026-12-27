package com.hfut.schedule.ui.screen.home.search.function.jxglstu.person

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.hfut.schedule.R
import com.hfut.schedule.logic.util.parse.roundOffString
import com.hfut.schedule.logic.util.storage.file.LargeStringDataManager
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.sys.ClipBoardHelper
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.icon.CircleProgressIcon
import com.hfut.schedule.ui.component.icon.DepartmentIcons
import com.hfut.schedule.ui.component.icon.filterDepartmentName
import com.hfut.schedule.ui.component.text.DividerTextExpandedWith
import com.hfut.schedule.ui.nav.destination.ClassmatesDestination
import com.hfut.schedule.ui.nav.destination.PersonInfoDestination
import com.hfut.schedule.ui.nav.destination.SettingsHuiXinPasswordDestination
import com.hfut.schedule.ui.nav.destination.SettingsJxglstuPasswordDestination
import com.hfut.schedule.ui.screen.home.cube.sub.getJxglstuPassword
import com.hfut.schedule.ui.screen.home.getJxglstuCookie
import com.hfut.schedule.ui.screen.home.search.function.huiXin.loginWeb.getHuiXinPsk
import com.hfut.schedule.ui.screen.home.search.function.huiXin.loginWeb.getSchoolNetPsk
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.coverBlur
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.ui.component.status.LoadingScreen
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.container.component.base.SharedContainer
import com.xah.container.component.base.sharedContainer
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import org.jsoup.Jsoup

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PersonScreen(
    vm: NetWorkViewModel,
) {
    val hazeState = rememberHazeBlur()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val refreshNetwork  =  {
        scope.launch(Dispatchers.IO) {
            val cookie = getJxglstuCookie() ?: return@launch
            loading = true
            async {
                launch {
                    vm.getInfo(cookie)
                }
                launch {
                    vm.getPhoto(cookie)
                }
                launch {
                    vm.getAccount(cookie)
                }
            }.await()
            loading = false
        }
    }

    val backdrop = rememberLayerBackdrop()
    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                scrollBehavior = scrollBehavior,
                modifier = Modifier.topBarBlur(hazeState),
                colors = topBarTransplantColor(),
                title = { Text(PersonInfoDestination.title.asString(), style = topBarTitleStyle()) },
                navigationIcon = {
                    TopBarNavigationIcon()
                },
                actions = {
                    LiquidButton(
                        onClick = {
                            refreshNetwork()
                        },
                        modifier = Modifier.padding(end = BUTTON_END_PADDING),
                        isCircle = true,
                        hazeState = hazeState,
                        backdrop = backdrop
                    ) {
                        Icon(painterResource(R.drawable.rotate_right),null)
                    }
                }
            )
        },
    ) { innerPadding ->
        if(loading) {
            LoadingScreen()
        } else {
            Column(
                modifier = Modifier
                    .backDropSource(backdrop)
                    .hazeSource(hazeState)
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize()
            ) {
                InnerPaddingHeight(innerPadding,true)
                PersonItems()
                InnerPaddingHeight(innerPadding,false)
            }
        }
    }
}

@SuppressLint("SuspiciousIndentation")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class,
    ExperimentalSharedTransitionApi::class
)
@Composable
private fun PersonItems() {
    val scope = rememberCoroutineScope()
    val navController = LocalNavController.current
    val photo by produceState<String?>(initialValue = null) {
        value = LargeStringDataManager.read( LargeStringDataManager.PHOTO)
    }

    val info = getPersonInfo()

    val studentnumber = info.getStudentIdFinally()
    val name = info.name
    val chineseid = info.chineseID


    val studyType = info.educationLevel
    val yuanxi = info.department?.filterDepartmentName()
    val major = info.major
    val classes = info.className
    val school = info.campus
    val home = info.home
    val xueJiStatus = info.status
    val program = info.program
    val startDate = info.startDate
    val endDate = info.endDate
    val majorDirection = info.majorDirection
    val studyTime = info.studyTime

    var show by rememberSaveable { mutableStateOf(false) }
    var show2 by rememberSaveable() { mutableStateOf(chineseid == null) }
    val cardPsk by produceState(initialValue = EMPTY_STRING) {
        value = getHuiXinPsk() ?: EMPTY_STRING
    }
    val schoolNetPsk by produceState(initialValue = EMPTY_STRING) {
        value = getSchoolNetPsk() ?: EMPTY_STRING
    }
    val jxglstuPwd by produceState(initialValue = EMPTY_STRING) {
        value = getJxglstuPassword() ?: EMPTY_STRING
    }
    val context = LocalContext.current

    Column {
        DividerTextExpandedWith(text = "账号信息") {
            CustomCard(color = cardNormalColor()) {
                TransplantListItem(
                    headlineContent = { Text(text = name  ?: "---") },
                    overlineContent = { Text(text ="姓名" )},
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.signature),
                            contentDescription = "Localized description",
                        )
                    }
                )

                TransplantListItem(
                    headlineContent = {   Text(text = studentnumber ?: "----------")  },
                    overlineContent = { Text(text ="学号" )},
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.tag),
                            contentDescription = "Localized description",
                        )
                    },
                    modifier = Modifier.clickable {
                        studentnumber?.let { ClipBoardHelper.copy(it) }
                    }
                )

                Box() {
                    FilledTonalIconButton(onClick = { show2 = !show2 }, modifier = Modifier
                        .zIndex(1f)
                        .align(Alignment.CenterEnd)
                        .padding(horizontal = APP_HORIZONTAL_DP)) {
                        Icon(painter = painterResource(id = if(show2)R.drawable.visibility else R.drawable.visibility_off), contentDescription = EMPTY_STRING)
                    }
                    Column(modifier = Modifier.coverBlur(!show2)) {
                        TransplantListItem(
                            headlineContent = { Text(text = chineseid ?: "------------------")  },
                            overlineContent = { Text(text = "身份证号")},
                            leadingContent = {
                                Icon(
                                    painterResource(R.drawable.person),
                                    contentDescription = "Localized description",
                                )
                            },
                            modifier = Modifier.clickable {
                                chineseid?.let { ClipBoardHelper.copy(it) }
                            }
                        )
                    }
                }
            }

        }

        DividerTextExpandedWith(text = "就读信息") {
            CustomCard(
                shape = NoneRoundShape,
                color = cardNormalColor(),
                modifier = Modifier.sharedContainer(
                    ClassmatesDestination.key,
                    MaterialTheme.shapes.medium,
                    cardNormalColor()
                )
            ) {
                TransplantListItem(
                    headlineContent = { Text(text = school ?: "----") },
                    overlineContent = { Text(text = "校区")},
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.near_me),
                            contentDescription = "Localized description",
                        )
                    },
                )
                TransplantListItem(
                    headlineContent = { Text(text = yuanxi ?: "--------")  },
                    overlineContent = { Text(text = "学院")},
                    leadingContent = {
                        DepartmentIcons(name = yuanxi ?: EMPTY_STRING)
                    },
                    modifier = Modifier.clickable {
                        yuanxi?.let { ClipBoardHelper.copy(it) }
                    }
                )


                TransplantListItem(
                    headlineContent = {
                        Text(text = major ?: "--------")
                    },
                    overlineContent = { Text(text = "专业")},
                    supportingContent = { majorDirection?.let { if(it != EMPTY_STRING) Text(text = "方向 $it") else null } },
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.square_foot),
                            contentDescription = "Localized description",
                        )
                    },
                    modifier = Modifier.clickable {
                        major?.let { ClipBoardHelper.copy(it) }
                    }
                )

                TransplantListItem(
                    modifier = Modifier.clickable {
                        classes?.let { ClipBoardHelper.copy(it) }
                    },
                    headlineContent = {  Text(text = classes ?: "-------") },
                    overlineContent = { Text(text = "班级")},
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.sensor_door),
                            contentDescription = "Localized description",
                        )
                    },
                    trailingContent = {
                        FilledTonalButton(
                            onClick = {
                                navController.push(ClassmatesDestination)
                            }
                        ) {
                            Text(ClassmatesDestination.title.asString())
                        }
                    },
                )
            }
        }

        DividerTextExpandedWith(text = "密码信息") {
            CustomCard(color = cardNormalColor()) {
                TransplantListItem(
                    headlineContent = { Text(text = "密码") },
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.key),
                            contentDescription = "Localized description",
                        )
                    },
                    trailingContent = {
                        FilledTonalIconButton(onClick = { show = !show }) {
                            Icon(painter = painterResource(id = if(show)R.drawable.visibility else R.drawable.visibility_off), contentDescription = EMPTY_STRING)
                        }
                    }
                )
                PaddingHorizontalDivider()
                Column {
                    val pwd = remember { prefs.getString("Password", EMPTY_STRING) }
                    pwd?.let {
                        TransplantListItem(
                            headlineContent = { Text(text = it,modifier = Modifier.coverBlur(!show)) },
                            overlineContent = { Text(text = "CAS统一认证密码")},
                            modifier = Modifier.clickable {
                                ClipBoardHelper.copy(it)
                            },
                            trailingContent = {
                                FilledTonalIconButton(
                                    onClick = {
                                        scope.launch {
                                            Starter.startWebUrlInner(context,Constant.CAS_LOGIN_URL + "cas/forget","忘记密码",null,R.drawable.lock_reset)
                                        }
                                    }
                                ) {
                                    Icon(painterResource(R.drawable.edit),null)
                                }
                            },
                        )
                    }
                    SharedContainer(
                        SettingsJxglstuPasswordDestination.key,
                        NoneRoundShape,
                        cardNormalColor()
                    ) {
                        jxglstuPwd.let {
                            TransplantListItem(
                                headlineContent = {
                                    Text(text = it,modifier = Modifier.coverBlur(!show))
                                },
                                trailingContent = {
                                    FilledTonalIconButton(
                                        onClick = {
                                            navController.push(SettingsJxglstuPasswordDestination)
                                        }
                                    ) {
                                        Icon(painterResource(R.drawable.edit),null)
                                    }
                                },
                                overlineContent = { Text(text = "教务系统与合工大教务密码")},
                                modifier = Modifier.clickable {
                                    ClipBoardHelper.copy(it)
                                },
                                color = cardNormalColor()
                            )
                        }
                    }
                    SharedContainer(
                        SettingsHuiXinPasswordDestination.key,
                        MaterialTheme.shapes.medium.copy(
                            topStart = NoneRoundShape.topStart,
                            topEnd = NoneRoundShape.topEnd
                        ),
                        cardNormalColor()
                    ) {
                        Column {
                            cardPsk.let {
                                TransplantListItem(
                                    headlineContent = {  Text(text = it,modifier = Modifier.coverBlur(!show)) },
                                    overlineContent = {
                                        Text("一卡通密码")
                                    },
                                    trailingContent = {
                                        FilledTonalIconButton(
                                            onClick = {
                                                navController.push(SettingsHuiXinPasswordDestination)
                                            }
                                        ) {
                                            Icon(painterResource(R.drawable.edit),null)
                                        }
                                    },
                                    modifier = Modifier.clickable {
                                        ClipBoardHelper.copy(it)
                                    },
                                    color = cardNormalColor()
                                )
                            }
                            schoolNetPsk.let {
                                TransplantListItem(
                                    headlineContent = {  Text(text = it,modifier = Modifier.coverBlur(!show)) },
                                    overlineContent = { Text(text = "校园网密码")},
                                    trailingContent = {
                                        FilledTonalIconButton(
                                            onClick = {
                                                navController.push(SettingsHuiXinPasswordDestination)
                                            }
                                        ) {
                                            Icon(painterResource(R.drawable.edit),null)
                                        }
                                    },
                                    modifier = Modifier.clickable {
                                        ClipBoardHelper.copy(it)
                                    },
                                    color = cardNormalColor()
                                )
                            }
                        }
                    }
                }
            }
        }

        DividerTextExpandedWith(text = "学籍信息") {
            CustomCard(color = cardNormalColor()) {
                TransplantListItem(
                    headlineContent = { Text(text = studyType ?: "-----")  },
                    overlineContent = { Text(text = "类型")},
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.school),
                            contentDescription = "Localized description",
                        )
                    },
                )
                xueJiStatus.let {
                    TransplantListItem(
                        headlineContent = {  Text(text = it ?: "--") },
                        overlineContent = { Text(text = "学籍状态")},
                        leadingContent = {
                            Icon(
                                painterResource(
                                    if(it == null) {
                                        R.drawable.help
                                    } else if(it.contains("正常")) {
                                        R.drawable.check_circle
                                    } else if(it.contains("转专业")) {
                                        R.drawable.compare_arrows
                                    } else if(it.contains("毕业")) {
                                        R.drawable.verified
                                    } else {
                                        R.drawable.help
                                    }
                                ),
                                contentDescription = "Localized description",
                            )
                        },
                    )
                }

                val percent = remember(startDate,endDate) {
                    if (startDate != null && endDate != null && startDate != EMPTY_STRING && endDate != EMPTY_STRING) {
                        DateTimeManager.getPercent(startDate, endDate)
                    } else {
                        null
                    }
                }

                TransplantListItem(
                    headlineContent = { Text(text = "${startDate ?: "YYYY-MM-DD"}\n${endDate ?: "YYYY-MM-DD"}") },
                    overlineContent = { Text(text = "学制 ${studyTime ?: "-"} 年")},
                    leadingContent = {
                        if(percent != null && percent in 0.0 ..< 1.0) {
                            CircleProgressIcon(percent)
                        } else {
                            Icon(
                                painterResource(R.drawable.schedule),
                                contentDescription = "Localized description",
                            )
                        }
                    },
                    trailingContent = {
                        if(percent != null) {
                            val str = if(percent in 0.0 ..< 1.0) {
                                "已过 ${(percent*100).roundOffString(1)}%"
                            } else if(percent < 0f) {
                                "待入学"
                            } else {
                                "已毕业"
                            }
                            Text(text = str)
                        } else { null }
                    },
                    modifier = Modifier.clickable {
                        xueJiStatus?.let { ClipBoardHelper.copy(it) }
                    }
                )
                TransplantListItem(
                    headlineContent = {  Text(text = program ?: "----------------")  },
                    overlineContent = { Text(text = "培养方案")},
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.conversion_path),
                            contentDescription = "Localized description",
                        )
                    },
                    modifier = Modifier.clickable {}
                )
                TransplantListItem(
                    headlineContent = {  Text(text = home ?: "---省")  },
                    overlineContent = { Text(text = "来源")},
                    leadingContent = {
                        Icon(
                            painterResource(R.drawable.location_on),
                            contentDescription = "Localized description",
                        )
                    },
                    modifier = Modifier.clickable {}
                )
                photo.let {
                    var showPhoto by remember { mutableStateOf(false) }
                    TransplantListItem(
                        headlineContent = { Text(text = "学籍照") },
                        trailingContent = m@ {
                            if(it == null) {
                                FilledTonalButton(
                                    onClick = { },
                                ) {
                                    Text("--")
                                }
                                return@m
                            }
                            if(showPhoto) {
                                val byteArray = Base64.decode(it, Base64.DEFAULT)
                                val bitmap = BitmapFactory.decodeByteArray(byteArray , 0, byteArray.size)
                                val imageBitmap = bitmap.asImageBitmap()
                                Image(bitmap = imageBitmap,
                                    contentDescription = "Displayed image",
                                    modifier = Modifier
                                        .size(130.dp)
                                        .padding(CARD_NORMAL_DP*4))
                            } else {
                                FilledTonalButton(
                                    onClick = { showPhoto = !showPhoto },
                                ) {
                                    Text("显示")
                                }
                            }
                        },
                        leadingContent = {
                            Icon(
                                painterResource(R.drawable.background_replace),
                                contentDescription = "Localized description",
                            )
                        },
                        modifier = Modifier.clickable {
                            if(it != null) {
                                showPhoto = !showPhoto
                            }
                        }
                    )
                }
            }

        }

        DividerTextExpandedWith("私人信息") {
            CustomCard(color = cardNormalColor()) {
                info.gender.let {
                    TransplantListItem(
                        headlineContent = {  Text(it ?: "-")  },
                        overlineContent = { Text("性别") },
                        leadingContent = {
                            Icon(painterResource(
                                when(it) {
                                    "男" -> R.drawable.male
                                    "女" -> R.drawable.female
                                    else -> R.drawable.help
                                }
                            ),null)
                        },
                    )
                }
                info.politicalStatus.let {
                    TransplantListItem(
                        headlineContent = { Text(it ?: "--")  },
                        overlineContent = { Text("政治面貌") },
                        leadingContent = {
                            Icon(painterResource(R.drawable.groups),null)
                        },
                    )
                }
                val mobile = info.mobile
                val phone = info.phone
                if(mobile == phone) {
                    TransplantListItem(
                        headlineContent = {  Text(mobile ?: "-----------") },
                        overlineContent = { Text("手机号") },
                        leadingContent = {
                            Icon(painterResource(R.drawable.call),null)
                        },
                        modifier = Modifier.clickable {
                            mobile?.let { ClipBoardHelper.copy(it) }
                        }
                    )
                } else {
                    mobile?.let {
                        TransplantListItem(
                            headlineContent = {  Text(it) },
                            overlineContent = { Text("手机") },
                            leadingContent = {
                                Icon(painterResource(R.drawable.call),null)
                            },
                            modifier = Modifier.clickable {
                                ClipBoardHelper.copy(it)
                            }
                        )
                    }
                    phone?.let {
                        TransplantListItem(
                            headlineContent = { Text(it) },
                            overlineContent = { Text("电话") },
                            leadingContent = {
                                Icon(painterResource(R.drawable.call),null)
                            },
                            modifier = Modifier.clickable {
                                ClipBoardHelper.copy(it)
                            }
                        )
                    }
                }

                info.email.let {
                    TransplantListItem(
                        headlineContent = {  Text(it ?: "-------------") },
                        overlineContent = { Text("电子邮件") },
                        leadingContent = {
                            Icon(painterResource(R.drawable.alternate_email),null)
                        },
                        modifier = Modifier.clickable {
                            it?.let { str -> ClipBoardHelper.copy(str) }
                        }
                    )
                }
                info.address.let {
                    TransplantListItem(
                        headlineContent = {  Text(it ?: "----------------")  },
                        overlineContent = { Text("地址") },
                        leadingContent = {
                            Icon(painterResource(R.drawable.home),null)
                        },
                        modifier = Modifier.clickable {
                            it?.let { str -> ClipBoardHelper.copy(str) }
                        }
                    )
                }

                info.postalCode.let {
                    TransplantListItem(
                        headlineContent = { Text(it ?: "------") } ,
                        overlineContent = { Text("邮编") },
                        leadingContent = {
                            Icon(painterResource(R.drawable.mail),null)
                        },
                        modifier = Modifier.clickable {
                            it?.let { str -> ClipBoardHelper.copy(str) }
                        }
                    )
                }
            }


        }
    }
}

data class PersonInfo(val name : String?,
                      val studentId: String?,
                      val chineseID : String?,
                      val className : String?,
                      val major : String?,
                      val department : String?,
                      val campus : String?,
                      val educationLevel : String?,
                      val home: String?,
                      val status : String?,
                      val program : String?,
                      val startDate : String?,
                      val endDate : String?,
                      val majorDirection : String?,
                      val studyTime : String?,
                      val gender: String?,
                      val politicalStatus: String?, // 政治面貌
                      val email: String?,
                      val phone: String?,
                      val mobile: String?,
                      val address: String?,
                      val postalCode: String? // 邮编

) {
    fun getStudentIdFinally(): String? {
        return this.studentId ?: prefs.getString("Username",null)
    }
    fun getNameFinally(): String {
        return this.name ?: prefs.getString("Username",null) ?: "游客"
    }

    /**
     * 是否是游客，登陆成功之后回保存学号，没登陆成功过就是游客
     */
    fun isAnonymous() = getStudentIdFinally() == null
}


fun getPersonInfo() : PersonInfo {
    try {
        val info = prefs.getString("info",EMPTY_STRING)

        val doc = info?.let { Jsoup.parse(it) }
        val studentnumber = doc?.select("li.list-group-item.text-right:contains(学号) span")?.last()?.text()
        val name = doc?.select("li.list-group-item.text-right:contains(中文姓名) span")?.last()?.text()
        val chineseid = doc?.select("li.list-group-item.text-right:contains(证件号) span")?.last()?.text()
        val elements = doc?.select("dl dt, dl dd")

        val infoMap = mutableMapOf<String, String>()
        if (elements != null) {
            for (i in 0 until elements.size step 2) {
                val key = elements[i].text()
                val value = elements[i+1].text()
                infoMap[key] = value
            }
        }

        val benorsshuo =infoMap[elements?.get(8)?.text()]
        val department =infoMap[elements?.get(10)?.text()]?.filterDepartmentName()
        val zhuanye =infoMap[elements?.get(12)?.text()]
        val classes =infoMap[elements?.get(16)?.text()]
        val school =infoMap[elements?.get(18)?.text()]
        val home =infoMap[elements?.get(80)?.text()]


        val xueJiStatus =infoMap[elements?.get(20)?.text()]//学籍状态 正常 转专业
        val program =infoMap[elements?.get(22)?.text()]
        val startDate = infoMap[elements?.get(38)?.text()]
        val endDate = infoMap[elements?.get(86)?.text()]
        val majorDirection = infoMap[elements?.get(14)?.text()] //专业方向
        val studyTime = infoMap[elements?.get(36)?.text()]//学制 4.0

        val profileJson = prefs.getString("profile",EMPTY_STRING) ?: EMPTY_STRING
        val doc2 = Jsoup.parse(profileJson)
        val items = doc2.select(".list-group-item")

        val dataMap = mutableMapOf<String, String>()
        items.forEach { item ->
            val key = item.select("div.col-md-3 strong").text().trim() // 直接选 strong 避免干扰
            val value = item.select("div.col-md-6 span").first()?.ownText()?.trim() ?: EMPTY_STRING // 只取第一个 span 并用 ownText()

            if (key.isNotEmpty() && value.isNotEmpty()) {
                dataMap[key] = value
            }
        }
        val gender = dataMap["性别"]
        val politicalStatus = dataMap["政治面貌"]
        val email = dataMap["邮箱"]
        val phone = dataMap["电话"]
        val mobile = dataMap["手机"]
        val address = dataMap["地址"]
        val postalCode = dataMap["邮编"]

        return PersonInfo(name,studentnumber,chineseid,classes,zhuanye,department, school,benorsshuo,home,xueJiStatus,program, startDate, endDate, majorDirection, studyTime,gender, politicalStatus, email, phone, mobile, address, postalCode)
    } catch (e:Exception) {
        LogUtil.error(e)
        return PersonInfo(null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null)
    }
}