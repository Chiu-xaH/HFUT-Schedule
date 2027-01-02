# 快速开始

OpenJDK v17.0.0.1

SDK: 目标36(Android 16.0) \ 最低26(Android 8.0)

镜面效果、导航&转场动效、增量更新不在本仓库内，被解耦为库独立更新，如需修改请联系开发者

## 全局架构概览

正在制作...

## 新增页面

类即为页面，是聚在工大GUI体系的有机组成，所有新增页面必须在com.hfut.schedule.ui.nav.destination,并继承NavDestination。

![img_1.png](../src/img/developer/developer_navigation_1.png)

入参：使用 data class

无入参：使用 object

外部通过intent传参：用 deeplink，不要用 object，然后在内部通过activity.intent接收，直接走deeplink更直观。

入参决定页面的不同模式，才有必要作为入参，否则比如viewmodel、activity等无法决定页面行为的参数，只是作为页面运行的必要依赖，这种应该用DI。

不建议入参带有回调，如果确实需要这种跨页面复杂通信的场景，试试用GlobalEventHolder（类似RxBus）。

### 新增Destination
继承NavDestination
```Kotlin
object NewPageDestination : NavDestination() {
    override val key = "new_page"
    override val title = text("新页面")

    @Composable
    override fun Content() {
        val vm = LocalNavDependencies.current.get<NetWorkViewModel>()
        NewPageScreen(vm)
    }
}
```
在需要进入本界面的地方调用
```Kotlin
@Composable
fun FromScreen() {
    val navController = LocalNavController.current
    
    ListItem(
        onClick = {
            navController.push(NewPageDestination)
        }
    )
}
```

### 引入容器共享动效
见SharedNav仓库开发文档：[跳转](https://github.com/Chiu-xaH/SharedNav?tab=readme-ov-file#%E6%B7%BB%E5%8A%A0%E5%AE%B9%E5%99%A8%E5%85%B1%E4%BA%AB%E5%8A%A8%E6%95%88)，写完后务必测试无问题

### 新增渐进式模糊
```Kotlin
val hazeState = rememberHazeBlur()
val bgColor = MaterialTheme.colorScheme.surfaceContainer

Scaffold(
    containerColor = bgColor,
    modifier = ...,
    topBar = {
        MediumTopAppBar(
            modifier = Modifier.topBarBlur(hazeState, bgColor),
            ...,
        colors = topBarTransplantColor(),
        )
    },
    bottomBar = {
        ...,
        modifier = Modifier.bottomBarBlur(hazeState, bgColor)
    }
) { innerPadding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .hazeSource(hazeState)
    ) {
        LazyColumn {
            item { InnerPaddingHeight(innerPadding,true) }
            item { ... }
            item { InnerPaddingHeight(innerPadding,false) }
        }
    }
}
```

### 新增液态玻璃效果
和HazeBlur差不多
```Kotlin
val backDrop = rememberLayerbackDrop()

Scaffold(
    containerColor = bgColor,
    modifier = ...,
    topBar = {
        MediumTopAppBar(
            actions = {
                LiquidButton(
                    backdrop = backDrop,
                    ...
                )
            }
        )
    }
) { innerPadding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .backDropSource(backDrop)
    ) {
        ...
    }
}
```

### 增加下拉刷新
看com.hfut.schedule.ui.component.screen.Material3RefreshIndicatorKt.RefreshIndicator的调用点，直接复制粘贴就行。

## 新增持久化存储
聚在工大的持久化存储有很多方式：
1. Room
2. SP
3. DataStore
4. java.io.File

### 数据库
全部都在com.hfut.schedule.logic.database中，按已有内容，摆放好数据类、Dao等即可，然后务必升级版本号并写迁移函数。

### 键值对
存量使用SP，具体类：com.hfut.schedule.logic.util.storage.kv.SharedPrefs。新业务不再继续使用了。

目前使用com.hfut.schedule.logic.util.storage.kv.DataStoreManager。只允许存放小内容，大内容例如JSON、XML、Base64图片可移步下面。

### 大文本缓存（JSON、XML等）
使用com.hfut.schedule.logic.util.storage.file.LargeStringDataManager，每次懒加载读取，读后放置在内存中（无需担心溢出，类里面有淘汰机制）

## 新增网络API
待书写...

## 新增CAS登录平台
待书写...

## 课程表适配器
待书写...

## 新增查询中心功能
待书写...

## 应用内部打开网页
待书写...

## 跳转至外部

### 打开App
待书写...

### 打开网页
待书写...

## 添加日志
待书写...

## 添加Toast
showToast函数

## 多语言适配
待书写...

## 安全除法
踩过坑，而且每次判断除数是否是0太麻烦了，干脆用safeDiv运算符，示例：
```Kotlin
val avgGpa = totalGpa safeDiv totalCredits
```
等价于
```Kotlin
val avgGpa = if(totalCredits == 0) {
    0
} else {
    totalGpa / totalCredits
}
```

## 四舍五入
Float和Double有扩展函数roundOff、roundOffString，入参传入保留到小数点后几位，示例：
```Kotlin
3.14159.roundOff(0)   // 3
3.14159.roundOff(1)   // 3.1
3.14159.roundOff(2)   // 3.14
3.14159.roundOff(3)   // 3.142
3.14159.roundOff(4)   // 3.1416
3.14159.roundOff(5)   // 3.14159
```

## 应用外功能

### 快速打开某Destination
待写...
如果需要快速测试某页面，可使用本方法。
### 新增桌面小组件
待书写...

### 新增控制中心磁贴
待书写...

### 新增Shortcut（长按桌面图标菜单）
看com.hfut.schedule.logic.util.shortcut.AppShortcutManager

### 新增对外接口（AIDL）
待书写...
### 底栏避让处理
待书写...
## 常用自定义组件
聚在工大拥有较长时间的维护周期，拥有完备的自定义组件，请优先使用已有组件，以保持应用内风格统一
### 圆环进度条
待书写...
### 布尔开关
待书写...
![switch.jpg](../src/img/developer/switch.jpg)
### 镜面效果
待书写...
### 模糊遮盖效果
待书写...
### 模糊v2效果
待书写...
### 遮罩效果
待书写...
### 染色Icon
待书写...
![brush_icon.jpg](../src/img/developer/brush_icon.jpg)
### 进度条 
![developer_line_progress.jpg](../src/img/developer/line_progress.jpg)
com.hfut.schedule.ui.component.status.CustomLineProgressIndicator
### 滑块 
![developer_slider.jpg](../src/img/developer/slider.jpg)
com.xah.common.ui.component.slider.CustomSlider
### 通用弹窗 Dialog.kt
待书写...
![simple_dialog.jpg](../src/img/developer/simple_dialog.jpg)
### 下推内容 HazeBottomSheet
待书写...
### 大按钮 LargeButton.kt
待书写...
![large_button.jpg](../src/img/developer/large_button.jpg)
### 卡片 & 卡片项目 & 大卡片 CustomCard.kt
待书写...
### 卡片按钮 BottomButton.kt & BottomTextButtonGroup.kt
待书写...
![bottom_buttons.jpg](../src/img/developer/bottom_buttons.jpg)
![bottom_button.jpg](../src/img/developer/bottom_button.jpg)
### 液态玻璃按钮 LiquidButton.kt
待书写...
![button.jpg](../src/img/developer/button.jpg)
### 底栏 BottomBar.kt
待书写...
![bottom_bar.jpg](../src/img/developer/bottom_bar.jpg)
### 副标题 DividerText.kt
待书写...
![second_title.jpg](../src/img/developer/second_title.jpg)
### 共享容器 SharedContainer.kt
待书写...
### 时间 & 日期选择器 DateRangePickerModal.kt
待书写...
![time_picker.jpg](../src/img/developer/time_picker.jpg)
### 分割线 PaddingDivider
待书写...
![hash_divier.jpg](../src/img/developer/hash_divier.jpg)
### 图标集 DepartmentIcons
待书写...
### 滚轮选择器 WheelPicker.kt
待书写...
![wheel_picker.jpg](../src/img/developer/wheel_picker.jpg)
### 输入框 & 搜索框 CustomTextField.kt
待书写...
![input.jpg](../src/img/developer/input.jpg)
### 网络图片显示 UrlImage,kt
待书写...
### 通用网络加载器 CommonNetworkScreen.kt
待书写...
### 分页器 CustomTabRow.kt
待书写...
![tab_row.jpg](../src/img/developer/tab_row.jpg)
### 翻页器 PageController.kt
待书写...
![page_controller.jpg](../src/img/developer/page_controller.jpg)
### 指示器 PageIndicator.kt
待书写...
![page_indictor.jpg](../src/img/developer/page_indictor.jpg)
### 礼花 Party.kt
待书写...
### 下拉刷新指示器 Material3RefreshIndicator.kt
待书写...
![refresh_indictor.jpg](../src/img/developer/refresh_indictor.jpg)
### 大图标状态 StatusIcon.kt
待书写...
![status_icon.jpg](../src/img/developer/status_icon.jpg)
### 加载图标 RotatingIcons.kt 
待书写...
### 加载态 LoadingIcon
待书写...
![loading.jpg](../src/img/developer/loading.jpg)
### 二级菜单 MenuChip.kt
待书写...
![more.jpg](../src/img/developer/more.jpg)
### 返回图标 CustomTopBarBackIcon.kt
待书写...
### 全局边距 AppDp.kt
待书写...
### 3D按压 OnCLick.kt
待书写...
### 安全区边距 /padding
待书写...
### 布局器 CustomRowColumn.kt
待书写...
### 小提示文本 BottomTip.kt
待书写...
### 滚动文本 ScrollText.kt
待书写...
### 亮色滚动效果 Shimmer.kt
待书写...
### 多选一开关 CustomSingleChoiceRow.kt
待书写...
### 浮窗
待书写...
![multi_select.jpg](../src/img/developer/multi_select.jpg)
### 图表 BarChart.kt LineChart.kt PieChart.kt RadarChart.kt
待书写...
### ...

## 未来适配

开发者将在2027年毕业，App大部分功能都是端侧处理，可以独立运行，如果学校抽风了换接口，可以联系我，应该可以修，或者有能力者提交PR

- **低于Android 8的设备**有使用需求可以**联系我**，可以向下适配
- **鸿蒙NEXT**可以用**卓易通**运行本App
- **iOS**，理解iOS用户的呼声，我自己主力机就是苹果，但是我没苹果本子，就为了开发一个App太贵了... iOS在大学某些方面不如安卓便利，建议**搞一台安卓**，日常很方便的
- **桌面端**，电脑用学校的网页体验也很好了，非要用也是可以的，Windows 10+可以用**WSA**运行本App，后续可能会出PC版集成一些WebVpn、校园网功能
- 唯一的跨平台适配可能性交给**Kotlin/Compose Multiplatform**，这是最低成本的方案了，可以将现有Android项目改造成跨平台项目，但是这其中需要完全重写网络层，由Retrofit&OkHttp换为Ktor，而且逻辑层很多内容都需要做分平台适配，好在这项技术可以让本App已有的Compose写的UI能够跨平台，UI层改动小一些

