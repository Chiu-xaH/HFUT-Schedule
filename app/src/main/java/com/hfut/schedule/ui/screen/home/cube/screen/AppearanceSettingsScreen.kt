package com.hfut.schedule.ui.screen.home.cube.screen

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Colors
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.hfut.schedule.R
import com.hfut.schedule.application.MyApplication
import com.hfut.schedule.logic.util.other.AppVersion
import com.hfut.schedule.logic.util.parse.roundOff
import com.hfut.schedule.logic.util.parse.roundOffString
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.sys.ClipBoardHelper
import com.hfut.schedule.logic.util.sys.PermissionSet
import com.hfut.schedule.logic.util.sys.getWallpaper
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.input.CustomTextField
import com.hfut.schedule.ui.component.media.SimpleVideo
import com.hfut.schedule.ui.component.media.checkOrDownloadVideo
import com.hfut.schedule.ui.component.status.CustomSwitch
import com.hfut.schedule.ui.component.status.FancySwitch
import com.hfut.schedule.ui.component.text.DividerTextExpandedWith
import com.hfut.schedule.ui.model.ColorStyle
import com.hfut.schedule.ui.model.choice.ColorMode
import com.hfut.schedule.ui.model.choice.SharedContainerFilledStrategy
import com.hfut.schedule.ui.model.choice.SharedNavEffect
import com.hfut.schedule.ui.model.choice.SharedNavTilt
import com.hfut.schedule.ui.nav.destination.SettingsScreenCornerDestination
import com.hfut.schedule.ui.nav.effect.CONTROL_CENTER_ALPHA
import com.hfut.schedule.ui.style.shader.scaleMirror
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.enableEffect
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.theme.Theme
import com.hfut.schedule.ui.util.ICON_DEFAULT_SIZE
import com.hfut.schedule.ui.util.extractColor
import com.hfut.schedule.ui.util.hsvToLong
import com.hfut.schedule.ui.util.isLightColor
import com.hfut.schedule.ui.util.isThemeDark
import com.hfut.schedule.ui.util.loadBitmap
import com.hfut.schedule.ui.util.longToHexColor
import com.hfut.schedule.ui.util.longToHue
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.ui.util.parseColor
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.sharednav.common.manager.AnimationSpecManager
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.ui.component.slider.CustomSlider
import com.xah.common.ui.component.status.CustomSingleChoiceRow
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.align.ColumnVertical
import com.xah.common.ui.style.align.RowHorizontal
import com.xah.common.ui.style.mask
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.container.component.base.SharedContainer
import com.xah.container.component.base.sharedContainer
import com.xah.container.util.shader.pixelExtension
import com.xah.navigation.controller.NavigationController
import com.xah.navigation.model.anim.EffectLevel
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/* 本kt文件已完成多语言文案适配 */
@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
fun AppearanceSettingsScreen(innerPaddings : PaddingValues,) {
    val navController = LocalNavController.current
    SharedAppearanceSettingsScreen(
        Modifier.verticalScroll(rememberScrollState()),
        innerPaddings,
        false,
        navController
    )
}

private suspend fun persistImage(context: Context, uri: Uri): String? {
    return withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
            val file = File(context.filesDir, "custom_background_${System.currentTimeMillis()}.jpg")
            inputStream.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            LogUtil.error(e)
            null
        }
    }
}

// by ChatGPT
private suspend fun persistImage(
    context: Context,
    bitmap: Bitmap,
): String? {
    return withContext(Dispatchers.IO) {
        try {
            val file = File(
                context.filesDir,
                "custom_background_${System.currentTimeMillis()}.jpg"
            )

            FileOutputStream(file).use { output ->
                bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    95,
                    output
                )
            }

            file.absolutePath
        } catch (e: Exception) {
            LogUtil.error(e)
            null
        }
    }
}

private suspend fun deleteCustomBackground(context: Context) = withContext(Dispatchers.IO) {
    try {
        // 清空 DataStore 记录
        DataStoreManager.saveCustomBackground(null)
        // 批量删除所有以 custom_background_ 开头的文件
        context.filesDir.listFiles()?.forEach { file ->
            if (file.name.startsWith("custom_background_")) {
                file.delete()
            }
        }
    } catch (e: Exception) {
        LogUtil.error(e)
    }
}



@Composable
fun SharedAppearanceSettingsScreen(
    modifier : Modifier = Modifier,
    innerPaddings: PaddingValues,
    isControlCenter : Boolean,
    navController: NavigationController,
) {
    val backgroundColor =  if(isControlCenter) {
        MaterialTheme.colorScheme.surface.copy(1- CONTROL_CENTER_ALPHA)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if(isControlCenter) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.primary
    }
    val styleList = remember { ColorStyle.entries }

    Column(modifier = modifier) {
        if(!isControlCenter) {
            InnerPaddingHeight(innerPaddings,true)
        }

        val blur by DataStoreManager.enableHazeBlur.collectAsState(initial = true)

        val webViewDark by DataStoreManager.enableForceWebViewDark.collectAsState(initial = true)
        val currentPureDark by DataStoreManager.enablePureDark.collectAsState(initial = false)
        val motionBlur by DataStoreManager.enableMotionBlur.collectAsState(initial = AppVersion.CAN_MOTION_BLUR)
        val transition by DataStoreManager.transitionLevel.collectAsState(initial = EffectLevel.LOW.levelNum)
        val containerSharedSpeed by DataStoreManager.sharedNavSpeedRadio.collectAsState(initial = 1f)
        val currentColorModeIndex by DataStoreManager.colorMode.collectAsState(initial = ColorMode.AUTO.code)
        val isDarkMode = isThemeDark()
        val currentContainerFilledModeIndex by DataStoreManager.containerFilledStrategy.collectAsState(initial = SharedContainerFilledStrategy.DEFAULT.code)
        val defaultTransitionEffectIndex by DataStoreManager.defaultTransitionEffect.collectAsState(initial = SharedNavEffect.DEFAULT.code)
        val customColor by DataStoreManager.customColor.collectAsState(initial = -1L)
        val customColorStyle by DataStoreManager.customColorStyle.collectAsState(initial = ColorStyle.DEFAULT.code)
        val showBottomBarLabel by DataStoreManager.showBottomBarLabel.collectAsState(initial = true)
        val enableLiquidGlass by DataStoreManager.enableLiquidGlass.collectAsState(initial = AppVersion.CAN_SHADER)
        val enableCameraDynamicRecord by DataStoreManager.enableCameraDynamicRecord.collectAsState(initial = false)
        val useDoubleExtension by DataStoreManager.useDoubleExtension.collectAsState(initial = false)
        val enableContainerTilt by DataStoreManager.enableContainerTilt.collectAsState(initial = SharedNavTilt.ROTATION.code)
        val enableQuadraticCornerLerp by DataStoreManager.enableQuadraticCornerLerp.collectAsState(initial = false)
//        val enableContainerShare by DataStoreManager.enableContainerShare.collectAsState(initial = true)
        val enableNavSplashScreen by DataStoreManager.enableNavSplashScreen.collectAsState(initial = false)
        val enableNewBottomBar by DataStoreManager.enableNewBottomBar.collectAsState(initial = false)
        val enableContainerShare = remember { true }

        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        val activity = LocalActivity.current

        var wallpaper by remember { mutableStateOf<Bitmap?>(null) }

        DisposableEffect(Unit) {
            onDispose {
                wallpaper?.recycle()
            }
        }

        LaunchedEffect(wallpaper) {
            // 修改颜色
            if(wallpaper == null) {
                return@LaunchedEffect
            }
            extractColor(wallpaper!!).let {
                DataStoreManager.saveCustomColor(it)
            }
        }

        val pickMultipleMediaForColor = rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            scope.launch {
                wallpaper = uri?.let { loadBitmap(it) }
            }
        }

        val transitionLevels = remember { EffectLevel.entries }
        val useDynamicColor = customColor == -1L
        var hue by remember { mutableFloatStateOf(180f) }


        LaunchedEffect(customColor) {
            hue = customColor.let {
                if(useDynamicColor) {
                    180f
                } else {
                    longToHue(it)
                }
            }
        }

        var showColorDialog by remember { mutableStateOf(false) }
        if(showColorDialog) {
            Dialog(
                onDismissRequest = { showColorDialog = false }
            ) {
                var input by remember { mutableStateOf(longToHexColor(customColor)) }
                val parse = parseColor(input)
                Column(modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                    .padding(vertical = APP_HORIZONTAL_DP)) {
                    CustomTextField(
                        label = { Text(stringResource(R.string.appearance_settings_tips_input_color)) },
                        input = input,
                        trailingIcon = {
                            parse?.let {
                                FilledTonalIconButton(
                                    onClick = {  },
                                    colors = IconButtonDefaults. filledTonalIconButtonColors(containerColor = Color(it) )
                                ) { }
                            }
                        }
                    ) { input = it }
                    Spacer(Modifier.height(APP_HORIZONTAL_DP/2))
                    Row(modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    DataStoreManager.saveCustomColor(parse!!)
                                    showColorDialog = false
                                }
                            },
                            enabled = parse != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(.5f)
                        ) {
                            Text(stringResource(R.string.appearance_settings_button_input_color_set))
                        }
                        Spacer(Modifier.width(APP_HORIZONTAL_DP))
                        FilledTonalButton (
                            onClick = {
                                showColorDialog = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(.5f)
                        ) {
                            Text(stringResource(R.string.appearance_settings_button_input_color_cancel))
                        }
                    }

                }
            }
        }

        if(!isControlCenter) {
            val navController = LocalNavController.current
            val video by produceState<String?>(initialValue = null) {
                scope.launch {
                    navController.awaitTransition()
                    value = checkOrDownloadVideo(context,"example_color.mp4","https://chiu-xah.github.io/videos/example_color.mp4")
                }
            }
            CustomCard (
                modifier = Modifier
                    .aspectRatio(16 / 9f)
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                video?.let {
                    SimpleVideo(
                        filePath = it,
                        aspectRatio = 16/9f,
                    )
                }
            }
        }


        DividerTextExpandedWith(stringResource(R.string.appearance_settings_theme_half_title),contentColor=contentColor) {
            CustomCard(color = backgroundColor) {
                TransplantListItem(
                    headlineContent = { Text(text = stringResource(R.string.appearance_settings_pure_black_background_title)) },
                    supportingContent = { Text(text = stringResource(R.string.appearance_settings_pure_black_background_description)) },
                    leadingContent = { Icon(painterResource(R.drawable.contrast), contentDescription = "Localized description") },
                    trailingContent = {
                        CustomSwitch(checked = currentPureDark, onCheckedChange = { scope.launch { DataStoreManager.savePureDark(!currentPureDark) } })
                    },
                    modifier = Modifier.clickable {
                        scope.launch { DataStoreManager.savePureDark(!currentPureDark) }
                    }
                )
                PaddingHorizontalDivider()
                TransplantListItem(
                    headlineContent = { Text(text = stringResource(R.string.appearance_settings_enforce_web_page_dark_theme_title)) },
                    supportingContent = { Text(text = stringResource(R.string.appearance_settings_enforce_web_page_dark_theme_description)) },
                    leadingContent = { Icon(painterResource(R.drawable.syringe), contentDescription = "Localized description") },
                    trailingContent = {
                        CustomSwitch(checked = webViewDark, onCheckedChange = { scope.launch { DataStoreManager.saveWebViewDark(!webViewDark) } })
                    },
                    modifier = Modifier.clickable {
                        scope.launch { DataStoreManager.saveWebViewDark(!webViewDark) }
                    }
                )
                PaddingHorizontalDivider()
                TransplantListItem(
                    headlineContent = { Text(text = stringResource(R.string.appearance_settings_theme_title)) },
                    leadingContent = {
                        Icon(
                            painterResource(
                                when(currentColorModeIndex) {
                                    ColorMode.DARK.code -> R.drawable.dark_mode
                                    ColorMode.LIGHT.code -> R.drawable.light_mode
                                    else -> R.drawable.routine
                                }
                            ),
                            contentDescription = "Localized description",
                        )
                    },
                    trailingContent = {
                        // FancySwitch: by@Today1337
                        FancySwitch(
                            checked = isDarkMode,
                            onCheckedChange = { checked ->
                                val newMode = if (checked) ColorMode.DARK else ColorMode.LIGHT
                                scope.launch {
                                    DataStoreManager.saveColorMode(newMode)
                                }
                            },
                            isDark = isDarkMode // 感觉这个好像也多此一举
                        )
                    },
                )
                CustomSingleChoiceRow<ColorMode>(
                    selected = currentColorModeIndex,
                    modifier = Modifier.padding(bottom = APP_HORIZONTAL_DP)
                ) {
                    scope.launch {
                        DataStoreManager.saveColorMode(it)
                    }
                }
            }
        }
        DividerTextExpandedWith(stringResource(R.string.appearance_settings_color_half_title),contentColor=contentColor) {
            CustomCard(color = backgroundColor) {
                Colors(isControlCenter)
                DividerTextExpandedWith(stringResource(R.string.appearance_settings_default_color_half_title)) {
                    TransplantListItem(
                        headlineContent = { Text(text = stringResource(R.string.appearance_settings_dynamic_color_title)) },
                        leadingContent = { Icon(painterResource(R.drawable.palette), contentDescription = "Localized description") },
                        trailingContent = {
                            if(useDynamicColor) {
                                Icon(painterResource(R.drawable.check),null)
                            }
                        },
                        modifier = Modifier.clickable {
                            scope.launch {
                                DataStoreManager.saveCustomColor(-1L)
                            }
                        }
                    )
                }
                DividerTextExpandedWith(stringResource(R.string.appearance_settings_pick_color_half_title)) {
                    if(!useDynamicColor) {
                        val d = styleList.find { it.code == customColorStyle }?.description?.asString()
                        TransplantListItem(
                            headlineContent = {
                                d?.let {
                                    Text(text = stringResource(
                                        R.string.appearance_settings_color_bright_title,
                                        it
                                    ))
                                }
                            },
                            leadingContent = { Icon(painterResource(R.drawable.invert_colors), contentDescription = "Localized description") },
                        )

                        CustomSlider(
                            value = customColorStyle.toFloat(),
                            onValueChange = { value ->
                                scope.launch {
                                    val target = styleList.find { it.code == value.roundOff(0).toInt() }
                                        ?: return@launch
                                    DataStoreManager.saveCustomColorStyle(target)
                                }
                            },
                            modifier = Modifier.padding(bottom = APP_HORIZONTAL_DP),
                            stepPadding = 1f,
                            valueRange = 0f..3f,
                            processText = d
                        )
                        if(wallpaper == null)
                            PaddingHorizontalDivider()
                    }

                    Box {
                        val backdrop = rememberLayerBackdrop()
                        val hazeState = rememberHazeBlur()
                        wallpaper?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .matchParentSize()
                                    .backDropSource(backdrop)
                                    .hazeSource(hazeState)
                                    .mask(MaterialTheme.colorScheme.surface.copy(.75f)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        TransplantListItem(
                            headlineContent = { Text(text = stringResource(R.string.appearance_settings_pick_color_by_photo_title)) },
                            leadingContent = { Icon(painterResource(R.drawable.image), contentDescription = "Localized description") },
                            supportingContent = {
                                Text("选择图片或以壁纸取色")
                            },
                            trailingContent = {
                                LiquidButton(
                                    backdrop = backdrop,
                                    hazeState = hazeState,
                                    isCircle = true,
                                    onClick = {
                                        activity?.let { PermissionSet.checkAndRequestStoragePermission(it) }
                                        wallpaper = getWallpaper()
                                    }
                                ) {
                                    Icon(painterResource(R.drawable.wallpaper),null)
                                }
                            },
                            modifier = Modifier.clickable {
                                scope.launch {
                                    pickMultipleMediaForColor.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            }
                        )
                    }
                    if(wallpaper == null) {
                        PaddingHorizontalDivider()
                    }
                    TransplantListItem(
                        headlineContent = { Text(text = stringResource(R.string.appearance_settings_pick_color_by_hue_band_title)) },
                        leadingContent = { Icon(painterResource(R.drawable.colorize), contentDescription = "Localized description") },
                        supportingContent = {
                            Text(stringResource(R.string.appearance_settings_pick_color_by_hue_band_description))
                        },
                        trailingContent = {
                            if(!useDynamicColor) {
                                val color = hsvToLong(hue,1f,1f)
                                val text = longToHexColor(color)
                                ColumnVertical {
                                    FilledTonalIconButton(
                                        onClick = { ClipBoardHelper.copy(text) },
                                        colors = IconButtonDefaults. filledTonalIconButtonColors(containerColor = Color(color) )
                                    ) { }
                                    Text(text)
                                }
                            }
                        },
                        modifier = Modifier.clickable {
                            showColorDialog = true
                        }
                    )
                    val extraSmall = MaterialTheme.shapes.extraSmall
                    val small = MaterialTheme.shapes.small
                    val density = LocalDensity.current
                    ColorHueSlider(
                        hueValue = hue,
                        onValueChange = {
                            hue = it
                            val color =  hsvToLong(hue,1f,1f)
                            scope.launch {
                                DataStoreManager.saveCustomColor(color)
                            }
                        },
                        thumbColor = if(useDynamicColor) Color.Transparent else MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .padding(horizontal = APP_HORIZONTAL_DP)
                            .padding(bottom = APP_HORIZONTAL_DP)
                    )
                }
            }
        }
        DividerTextExpandedWith(stringResource(R.string.appearance_settings_effect_half_title),contentColor=contentColor) {
            CustomCard(color = backgroundColor) {
                TransplantListItem(
                    headlineContent = { Text(text = stringResource(R.string.appearance_settings_motion_blur_title)) },
                    supportingContent = {
                        Text(text = stringResource(
                            R.string.appearance_settings_motion_blur_description_supported,
                            if (!AppVersion.CAN_MOTION_BLUR) stringResource(R.string.appearance_settings_motion_blur_description_unsupported) else EMPTY_STRING
                        ))
                    },
                    leadingContent = { MotionBlurIcon(motionBlur) },
                    trailingContent = {  CustomSwitch(checked = motionBlur, onCheckedChange = { scope.launch { DataStoreManager.saveMotionBlur(!motionBlur) } },enabled = AppVersion.CAN_MOTION_BLUR) },
                    modifier = Modifier.clickable {
                        if(AppVersion.CAN_MOTION_BLUR) {
                            scope.launch { DataStoreManager.saveMotionBlur(!motionBlur) }
                        }
                    }
                )
                PaddingHorizontalDivider()
                TransplantListItem(
                    headlineContent = {
                        Text(text = stringResource(R.string.appearance_settings_layer_blur_title))
                    },
                    supportingContent = {
                        Text(text = stringResource(R.string.appearance_settings_layer_blur_description))
                    },
                    leadingContent = {
                        HazeBlurIcon(blur)
                    },
                    modifier = Modifier.clickable {
                        scope.launch { DataStoreManager.saveHazeBlur(!blur) }
                    },
                    trailingContent = {  CustomSwitch(checked = blur, onCheckedChange = { scope.launch { DataStoreManager.saveHazeBlur(!blur) } }) },
               )
                PaddingHorizontalDivider()
                TransplantListItem(
                    headlineContent = {
                        Text(text = stringResource(R.string.appearance_settings_shader_title))
                    },
                    supportingContent = {
                        Text(text = stringResource(R.string.appearance_settings_shader_description_supported) + (
                                if(!AppVersion.CAN_SHADER)
                                    stringResource(R.string.appearance_settings_shader_description_unsupported)
                                else
                                    EMPTY_STRING
                        ) )
                    },
                    leadingContent = {
                        ShaderIcon(enableLiquidGlass)
                    },
                    trailingContent = {
                        CustomSwitch(checked = enableLiquidGlass, enabled = AppVersion.CAN_SHADER, onCheckedChange = {
                            scope.launch {
                                DataStoreManager.saveLiquidGlass(!enableLiquidGlass)
                            }
                        })
                    },
                    modifier = Modifier.clickable {
                        if(AppVersion.CAN_SHADER) {
                            scope.launch {
                                DataStoreManager.saveLiquidGlass(!enableLiquidGlass)
                            }
                        }
                    }
                )
                PaddingHorizontalDivider()
                TransplantListItem(
                    headlineContent = {
                        Text(text = stringResource(R.string.appearance_settings_camera_render_real_time_title))
                    },
                    supportingContent = {
                        Text(text = stringResource(R.string.appearance_settings_camera_render_real_time_description))
                    },
                    leadingContent = {
                        Icon(painterResource(R.drawable.monochrome_photos),null)
                    },
                    trailingContent = {
                        CustomSwitch(checked = enableCameraDynamicRecord, onCheckedChange = {
                            scope.launch {
                                DataStoreManager.saveCameraDynamicRecord(!enableCameraDynamicRecord)
                            }
                        })
                    },
                    modifier = Modifier.clickable {
                        scope.launch {
                            DataStoreManager.saveCameraDynamicRecord(!enableCameraDynamicRecord)
                        }
                    }
                )
            }
        }
        DividerTextExpandedWith(stringResource(R.string.appearance_settings_dynamic_effect_half_title),contentColor=contentColor) {
            CustomCard(color = backgroundColor) {
                TransplantListItem(
                    headlineContent = {
                        Column {
                            Text(text = stringResource(
                                R.string.appearance_settings_transition_level_title,
                                transition,
                            ))
                        }
                    },
                    supportingContent = {
                        Text(text = stringResource(R.string.appearance_settings_transition_level_description))
                    },
                    leadingContent = { Icon(painterResource(R.drawable.airline_stops), contentDescription = "Localized description") },
                )
                CustomSlider(
                    value = transition.toFloat(),
                    onValueChange = { value ->
                        scope.launch {
                            val target = transitionLevels.find { it.levelNum == value.roundOff(0).toInt() }
                                ?: return@launch
                            DataStoreManager.saveTransition(target)
                        }
                    },
                    stepPadding = 1f,
                    modifier = Modifier.padding(bottom = APP_HORIZONTAL_DP),
                    valueRange = 0f..(transitionLevels.size-1).toFloat(),
                )
                PaddingHorizontalDivider()
                val text = remember(containerSharedSpeed) { "${containerSharedSpeed.roundOffString(1)}x" }
                TransplantListItem(
                    headlineContent = {
                        Text("动画速率倍数 $text")
                    },
                    leadingContent = {
                        Icon(
                            painterResource(
                                // TODO 这里可以做动效，懒
                                when(containerSharedSpeed) {
                                    in 0.5f .. 0.875f -> R.drawable.speed_2
                                    in 0.875f .. 1.25f -> R.drawable.speed_3
                                    in 1.25f .. 1.625f -> R.drawable.speed_4
                                    in 1.625f .. 2f -> R.drawable.speed
                                    else -> R.drawable.timer
                                }
                            ),
                            null
                        )
                    },
                    supportingContent = {
                        Text("控制转场动画速率，默认为1.0x")
                    }
                )
                LoopingRectangleCenteredTrail2(AnimationSpecManager.getSharedTween())
                CustomSlider(
                    value = containerSharedSpeed,
                    onValueChange = {
                        scope.launch {
                            DataStoreManager.saveSharedNavSpeedRadio(it)
                        }
                    },
                    modifier = Modifier.padding(bottom = APP_HORIZONTAL_DP),
                    valueRange = 0.5f..2f,
                    stepPadding = 0.1f,
                    processText = text
                )
                PaddingHorizontalDivider()
                TransplantListItem(
                    headlineContent = { Text(text = stringResource(R.string.appearance_settings_transition_splash_title)) },
                    supportingContent = {
                        Text(stringResource(R.string.appearance_settings_transition_splash_description))
                    },
                    trailingContent = {
                        CustomSwitch(checked = enableNavSplashScreen, onCheckedChange = {
                            scope.launch {
                                DataStoreManager.saveNavSplashScreen(!enableNavSplashScreen)
                            }
                        })
                    },
                    leadingContent = { Icon(painterResource(R.drawable.resize), contentDescription = "Localized description") },
                )
                if(AppVersion.isDev) {
                    PaddingHorizontalDivider()
                    TransplantListItem(
                        headlineContent = { Text(text = "模糊特效采样率 ${navController.blurSamplingRate}") },
                        leadingContent = {
                            Icon(
                                painterResource(R.drawable.deblur),
                                contentDescription = "Localized description"
                            )
                        },
                    )
                    CustomSlider(
                        value = navController.blurSamplingRate,
                        onValueChange = {
                            navController.blurSamplingRate = it
                        },
                        modifier = Modifier.padding(bottom = APP_HORIZONTAL_DP),
                        valueRange = 0f..1f,
                        processText = navController.blurSamplingRate.toString()
                    )
                }
                if(transition != EffectLevel.NONE.levelNum) {
                    /*
                    PaddingHorizontalDivider()
                    TransplantListItem(
                        headlineContent = { Text(text = "容器共享") },
                        supportingContent = {
                            Text("过渡时使大多数容器带有一镜到底的连贯效果")
                        },
                        trailingContent = {
                            CustomSwitch(checked = enableContainerShare, onCheckedChange = {
                                scope.launch {
                                    DataStoreManager.saveContainerShare(!enableContainerShare)
                                }
                            })
                        },
                        leadingContent = { Icon(painterResource(R.drawable.responsive_layout), contentDescription = "Localized description") },
                    )
                     */
                    PaddingHorizontalDivider()
                    if(enableContainerShare) {
                        TransplantListItem(
                            headlineContent = { Text(text = "容器填充方案") },
                            leadingContent = { Icon(painterResource(R.drawable.responsive_layout), contentDescription = "Localized description") },
                        )
                        CustomSingleChoiceRow<SharedContainerFilledStrategy>(
                            selected = currentContainerFilledModeIndex,
                            modifier = Modifier.padding(bottom = APP_HORIZONTAL_DP)
                        ) {
                            scope.launch {
                                DataStoreManager.saveContainerFilledStrategy(it)
                            }
                        }
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "倾斜效果") },
                            supportingContent = {
                                Text("过渡时容器带有倾斜的视差效果")
                            },
                            leadingContent = { Icon(painterResource(R.drawable.ic_360), contentDescription = "Localized description") },
                        )
                        CustomSingleChoiceRow<SharedNavTilt> (
                            selected = enableContainerTilt,
                            modifier = Modifier.padding(bottom = APP_HORIZONTAL_DP),
                        ) {
                            scope.launch {
                                DataStoreManager.saveContainerTilt(it)
                            }
                        }
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = "二次形变") },
                            supportingContent = {
                                Text("过渡时容器先变为圆形，再变为最终形状")
                            },
                            trailingContent = {
                                CustomSwitch(checked = enableQuadraticCornerLerp, onCheckedChange = {
                                    scope.launch {
                                        DataStoreManager.saveQuadraticCornerLerp(!enableQuadraticCornerLerp)
                                    }
                                })
                            },
                            leadingContent = { Icon(painterResource(R.drawable.shapes), contentDescription = "Localized description") },
                        )
                        PaddingHorizontalDivider()
                        TransplantListItem(
                            headlineContent = { Text(text = stringResource(R.string.appearance_settings_transition_extension_title)) },
                            supportingContent = {
                                Text(stringResource(R.string.appearance_settings_transition_extension_description))
                            },
                            trailingContent = {
                                CustomSwitch(checked = useDoubleExtension, onCheckedChange = {
                                    scope.launch {
                                        DataStoreManager.saveUseDoubleExtension(!useDoubleExtension)
                                    }
                                })
                            },
                            leadingContent = { Icon(painterResource(R.drawable.responsive_layout), contentDescription = "Localized description") },
                        )
                        ExtensionSample()
                    } else {
                        TransplantListItem(
                            headlineContent = { Text(text = "默认转场动画") },
                            supportingContent = {
                                Text("强制全局的转场动效,部分场景下不会生效")
                            },
                            leadingContent = { Icon(painterResource(R.drawable.responsive_layout), contentDescription = "Localized description") },
                        )
                        CustomSingleChoiceRow<SharedNavEffect>(
                            selected = defaultTransitionEffectIndex,
                            modifier = Modifier.padding(bottom = APP_HORIZONTAL_DP)
                        ) {
                            scope.launch {
                                DataStoreManager.saveDefaultTransitionEffect(it)
                            }
                        }
                    }
                    PaddingHorizontalDivider()
                    TransplantListItem(
                        color = if(isControlCenter) null else backgroundColor,
                        headlineContent = { Text(text = stringResource(R.string.appearance_settings_transition_screen_corner_title)) },
                        supportingContent = {
                            Text(stringResource(R.string.appearance_settings_transition_screen_corner_description))
                        },
                        modifier = Modifier
                            .let {
                                if(!isControlCenter) {
                                    it.sharedContainer(
                                        key = SettingsScreenCornerDestination.key,
                                        shape = MaterialTheme.shapes.medium.copy(
                                            topEnd = CornerSize(0.dp),
                                            topStart = CornerSize(0.dp),
                                        ),
                                        containerColor = backgroundColor
                                    )
                                } else {
                                    it
                                }
                            }
                            .clickable {
                                scope.launch {
                                    if(isControlCenter) {
                                        navController.pop()
                                        delay(50)
                                        navController.awaitTransition()
                                    }
                                    navController.push(SettingsScreenCornerDestination)
                                }
                            },
                        leadingContent = { Icon(painterResource(SettingsScreenCornerDestination.icon), contentDescription = "Localized description") },
                    )
                }
            }
        }
        DividerTextExpandedWith(stringResource(R.string.appearance_settings_calendar_half_title),contentColor=contentColor) {
            CustomCard(color = backgroundColor) {
                CalendarUISettings()
            }
        }
        DividerTextExpandedWith(stringResource(R.string.appearance_settings_bottom_bar_half_title),contentColor=contentColor) {
            CustomCard(color = backgroundColor) {
                TransplantListItem(
                    headlineContent = {
                        Text("悬浮底栏样式")
                    },
                    leadingContent = {
                        Icon(painterResource(R.drawable.fiber_new),null)
                    },
                    trailingContent = {
                        CustomSwitch(
                            checked = enableNewBottomBar,
                            onCheckedChange = {
                                scope.launch {
                                    DataStoreManager.saveEnableNewBottomBar(!enableNewBottomBar)
                                }
                            }
                        )
                    },
                    modifier = Modifier.clickable {
                        scope.launch {
                            DataStoreManager.saveEnableNewBottomBar(!enableNewBottomBar)
                        }
                    }
                )
                PaddingHorizontalDivider()
                if(!enableNewBottomBar) {
                    TransplantListItem(
                        headlineContent = {
                            Text(stringResource(R.string.appearance_settings_always_display_bottom_bar_labels_title))
                        },
                        supportingContent = {
                            Text(stringResource(R.string.appearance_settings_always_display_bottom_bar_labels_description))
                        },
                        modifier = Modifier.clickable {
                            scope.launch { DataStoreManager.saveShowBottomBarLabel(!showBottomBarLabel) }
                        },
                        leadingContent = {
                            Icon(painterResource(R.drawable.label),null)
                        },
                        trailingContent = {  CustomSwitch(checked = showBottomBarLabel, onCheckedChange = { scope.launch { DataStoreManager.saveShowBottomBarLabel(!showBottomBarLabel) } }) },
                    )
                } else {
                    val enablePaddingSafely by DataStoreManager.enableNewBottomBarSafelyPadding.collectAsState(initial = false)
                    TransplantListItem(
                        headlineContent = {
                            Text("底部安全边距")
                        },
                        supportingContent = {
                            Text("抬高底部边距以避让导航栏")
                        },
                        modifier = Modifier.clickable {
                            scope.launch { DataStoreManager.saveEnableNewBottomBarSafelyPadding(!enablePaddingSafely) }
                        },
                        leadingContent = {
                            Icon(painterResource(R.drawable.height),null)
                        },
                        trailingContent = {  CustomSwitch(checked = enablePaddingSafely, onCheckedChange = { scope.launch { DataStoreManager.saveEnableNewBottomBarSafelyPadding(!enablePaddingSafely) } }) },
                    )
                }
            }
        }

        if(!isControlCenter) {
            InnerPaddingHeight(innerPaddings,false)
        } else {
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}
@Composable
private fun ExtensionSample() {
    val enableLiquidGlass by DataStoreManager.enableLiquidGlass.collectAsState(initial = AppVersion.CAN_SHADER)
    val useDoubleExtension by DataStoreManager.useDoubleExtension.collectAsState(initial = false)

    if(enableLiquidGlass) {
        val graphicsLayer = rememberGraphicsLayer()
        var rect by remember { mutableStateOf<Rect?>(null) }
//        var index by remember { mutableStateOf(0) }
//        val icons = remember { listOf(
//            R.drawable.wechat_icon,
//            R.drawable.amap_icon,
//            R.drawable.chao_xing_icon,
//            R.drawable.alipay_icon,
//            R.drawable.anhui_hall_icon,
//            R.drawable.hfut_schedule_icon,
//            R.drawable.le_pao_icon,
//            R.drawable.today_campus_icon,
//            R.drawable.mooc_icon,
//            R.drawable.rain_classroom_icon
//        ) }
//
//        LaunchedEffect(Unit) {
//            while(true) {
//                delay(5000L)
//                index = (index + 1) % icons.size
//            }
//        }

        val ui = @Composable {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = APP_HORIZONTAL_DP)
                    .height(100.dp)
                    .padding(bottom = APP_HORIZONTAL_DP)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Box(
                    modifier = Modifier
                        .align(
                            if (useDoubleExtension) {
                                Alignment.Center
                            } else {
                                Alignment.CenterStart
                            }
                        )
                        .onGloballyPositioned { coordinates ->
                            val position = coordinates.positionInRoot()
                            val size = coordinates.size

                            rect = Rect(
                                left = position.x,
                                top = position.y,
                                right = position.x + size.width,
                                bottom = position.y + size.height
                            )
                        }
                        .drawWithContent {
                            drawContent()
                            graphicsLayer.record {
                                this@drawWithContent.drawContent()
                            }
                        }
                ) {
                    Image(painterResource(R.drawable.alipay_icon),null)
                }
                Box(
                    modifier = Modifier
                        .zIndex(-1f)
                        .pixelExtension(graphicsLayer, rect, true, useDoubleExtension)
                )
            }
        }
        if(useDoubleExtension) {
            ui()
        } else {
            ui()
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = APP_HORIZONTAL_DP)
                .padding(bottom = APP_HORIZONTAL_DP)
        ) {
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(150.dp, 150.dp),
                color = cardNormalColor(),
                shape = MaterialTheme.shapes.small
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    TransplantListItem(
                        modifier = Modifier.align(
                            if(useDoubleExtension) {
                                Alignment.Center
                            } else {
                                Alignment.TopCenter
                            }
                        ),
                        headlineContent = {
                            Text("图书馆")
                        },
                        leadingContent = {
                            Icon(painterResource(R.drawable.book_5),null)
                        }
                    )
                }
            }
        }
    }
}


@Composable
fun CalendarUISettings(
    isTiny : Boolean  = false
) {
    val enableShowCalendarTimeLine by DataStoreManager.enableShowCalendarTimeLine.collectAsState(initial = true)
    val calendarSquareHeightNew by DataStoreManager.calendarSquareHeight.collectAsState(initial = MyApplication.CALENDAR_SQUARE_HEIGHT)
    val calendarSquareTextSize by DataStoreManager.calendarSquareTextSize.collectAsState(initial = 1f)
    val calendarSquareTextPadding by DataStoreManager.calendarSquareTextPadding.collectAsState(initial = MyApplication.CALENDAR_SQUARE_TEXT_PADDING)
    val customBackground by DataStoreManager.customBackground.collectAsState(initial = EMPTY_STRING)
    val customSquareAlpha by DataStoreManager.customCalendarSquareAlpha.collectAsState(initial = MyApplication.CALENDAR_SQUARE_ALPHA)
    val customSquareBlur by DataStoreManager.customCalendarSquareBlur.collectAsState(initial = MyApplication.CALENDAR_SQUARE_BLUR)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val useCustomBackground = customBackground != EMPTY_STRING
    val pickMultipleMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { imageUri ->
            scope.launch {
                deleteCustomBackground(context)
                val savedPath = persistImage(context, imageUri)
                savedPath?.let {
                    DataStoreManager.saveCustomBackground(it)
                    showToast(context.getString(R.string.appearance_settings_toast_set_calendar_background))
                    extractColor(imageUri)?.let { color ->
                        DataStoreManager.saveCustomColor(color)
                        DataStoreManager.saveColorModeForCalendar(
                            if(isLightColor(color)) {
                                ColorMode.LIGHT
                            } else {
                                ColorMode.DARK
                            }
                        )
                    }
                }
            }
        }
    }

    var wallpaper by remember { mutableStateOf<Bitmap?>(null) }


    DisposableEffect(Unit) {
        onDispose {
            wallpaper?.recycle()
        }
    }
    // 更新壁纸
    LaunchedEffect(customBackground) {
        wallpaper = withContext(Dispatchers.IO) {
            loadBitmap(File(customBackground))
        }
    }


    val activity = LocalActivity.current
    val navController = LocalNavController.current
    val currentColorModeIndex by DataStoreManager.colorModeForCalendar.collectAsState(initial = ColorMode.AUTO.code)

    Column(
        modifier = Modifier.let {
            if(isTiny) it.verticalScroll(rememberScrollState())
            else it
        }
    ) {
        Theme(
            if(wallpaper == null) {
                isThemeDark()
            } else {
                when(currentColorModeIndex) {
                    ColorMode.DARK.code -> true
                    ColorMode.LIGHT.code -> false
                    else -> isThemeDark()
                }
            },
            enableAnimate = enableEffect()
        ) {
            Box {
                val backdrop = rememberLayerBackdrop()
                val hazeState = rememberHazeBlur()
                wallpaper?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .matchParentSize()
                            .backDropSource(backdrop)
                            .hazeSource(hazeState)
                            .mask(MaterialTheme.colorScheme.surface.copy(customSquareAlpha))
                            .blur(1.5.dp)
                        ,
                        contentScale = ContentScale.Crop
                    )
                }
                TransplantListItem(
                    headlineContent = {
                        Text(stringResource(R.string.appearance_settings_calendar_background_title))
                    },
                    supportingContent = {
                        if(!isTiny)
                            Text(stringResource(R.string.appearance_settings_calendar_background_description))
                    },
                    modifier = Modifier.clickable {
                        pickMultipleMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    leadingContent = {
                        Icon(painterResource(R.drawable.image),null)
                    },
                    trailingContent = {
                        if(useCustomBackground) {
                            LiquidButton(
                                backdrop = backdrop,
                                hazeState = hazeState,
                                isCircle = true,
                                onClick = {
                                    scope.launch {
                                        deleteCustomBackground(context)
                                    }
                                }
                            ) {
                                Icon(painterResource(R.drawable.delete),null)
                            }
                        } else {
                            LiquidButton(
                                backdrop = backdrop,
                                hazeState = hazeState,
                                isCircle = true,
                                onClick = {
                                    scope.launch {
                                        activity?.let { PermissionSet.checkAndRequestStoragePermission(it) }
                                        wallpaper = getWallpaper()
                                        if(wallpaper == null) {
                                            return@launch
                                        }
                                        deleteCustomBackground(context)
                                        val savedPath = persistImage(context, wallpaper!!)
                                        savedPath?.let {
                                            DataStoreManager.saveCustomBackground(it)
                                            showToast(context.getString(R.string.appearance_settings_toast_set_calendar_background))
                                            extractColor(wallpaper!!).let { color ->
                                                DataStoreManager.saveCustomColor(color)
                                            }
                                        }
                                    }
                                },
                            ) {
                                Icon(painterResource(R.drawable.wallpaper),null)
                            }
                        }
                    }
                )
            }
        }

        if(useCustomBackground) {
            if(!isTiny && (wallpaper == null || customSquareAlpha == 1f)) {
                PaddingHorizontalDivider()
            }
            TransplantListItem(
                headlineContent = { Text(text = stringResource(R.string.appearance_settings_theme_title)) },
                leadingContent = {
                    Icon(
                        painterResource(
                            when(currentColorModeIndex) {
                                ColorMode.DARK.code -> R.drawable.dark_mode
                                ColorMode.LIGHT.code -> R.drawable.light_mode
                                else -> R.drawable.routine
                            }
                        ),
                        contentDescription = "Localized description",
                    )
                }
            )
            CustomSingleChoiceRow<ColorMode>(
                selected = currentColorModeIndex,
                modifier = Modifier.let {
                    if(isTiny) it
                    else it.padding(bottom = APP_HORIZONTAL_DP)
                }
            ) {
                scope.launch {
                    DataStoreManager.saveColorModeForCalendar(it)
                }
            }
            if(!isTiny)
                PaddingHorizontalDivider()
            TransplantListItem(
                headlineContent = {
                    Text(
                        stringResource(
                            R.string.appearance_settings_calendar_square_alpha_title,
                            (customSquareAlpha * 100).roundOffString(0)
                        ))
                },
                leadingContent = {
                    Icon(painterResource(R.drawable.visibility),null)
                },
                supportingContent = {
                    if(!isTiny)
                        Text(stringResource(R.string.appearance_settings_calendar_square_alpha_description))
                }
            )
            CustomSlider(
                value = customSquareAlpha,
                onValueChange = {
                    scope.launch { DataStoreManager.saveCustomSquareAlpha(it) }
                },
                modifier = Modifier.let {
                    if(isTiny) it
                    else it.padding(bottom = APP_HORIZONTAL_DP)
                },
                valueRange = 0f..1f,
            )
            /*
            if(!isTiny) {
                PaddingHorizontalDivider()
            }
            TransplantListItem(
                headlineContent = {
                    Text("前景模糊 ${(customSquareBlur * 100).roundOffString(0)}%")
                },
                leadingContent = {
                    Icon(painterResource(R.drawable.visibility),null)
                },
                supportingContent = {
                    if(!isTiny)
                        Text(stringResource(R.string.appearance_settings_calendar_square_alpha_description))
                }
            )
            CustomSlider(
                value = customSquareBlur,
                onValueChange = {
                    scope.launch { DataStoreManager.saveCustomSquareBlur(it) }
                },
                modifier = Modifier.let {
                    if(isTiny) it
                    else it.padding(bottom = APP_HORIZONTAL_DP)
                },
                valueRange = 0f..1f,
            )
             */
            /*
            if(!isTiny) {
                PaddingHorizontalDivider()
            }
            TransplantListItem(
                headlineContent = {
                    Text("RefractionHeight ${GlobalUiStateHolder.calendarSquareRefractionHeight.roundOffString(1)}")
                },
                leadingContent = {
                    Icon(painterResource(R.drawable.visibility),null)
                },
            )
            CustomSlider(
                value = GlobalUiStateHolder.calendarSquareRefractionHeight,
                onValueChange = {
                    GlobalUiStateHolder.calendarSquareRefractionHeight = it
                },
                modifier = Modifier.let {
                    if(isTiny) it
                    else it.padding(bottom = APP_HORIZONTAL_DP)
                },
                valueRange = 0f..25f,
            )
            if(!isTiny) {
                PaddingHorizontalDivider()
            }
            TransplantListItem(
                headlineContent = {
                    Text("RefractionAmount ${GlobalUiStateHolder.calendarSquareRefractionAmount.roundOffString(1)}")
                },
                leadingContent = {
                    Icon(painterResource(R.drawable.visibility),null)
                },
            )
            CustomSlider(
                value = GlobalUiStateHolder.calendarSquareRefractionAmount,
                onValueChange = {
                    GlobalUiStateHolder.calendarSquareRefractionAmount = it
                },
                modifier = Modifier.let {
                    if(isTiny) it
                    else it.padding(bottom = APP_HORIZONTAL_DP)
                },
                valueRange = 0f..25f,
            )
             */
        }
        if(!isTiny)
            PaddingHorizontalDivider()

        TransplantListItem(
            headlineContent = {
                Text(
                    stringResource(
                        R.string.appearance_settings_calendar_square_height_title,
                        calendarSquareHeightNew.roundOffString(0)
                    ))
            },
            supportingContent = {
                if(!isTiny)
                    Text(
                        stringResource(
                            R.string.appearance_settings_calendar_square_height_description,
                            MyApplication.CALENDAR_SQUARE_HEIGHT.roundOffString(0)
                        ))
            },
            leadingContent = {
                Icon(painterResource(R.drawable.height),null)
            },
        )

        CustomSlider(
            value = calendarSquareHeightNew,
            onValueChange = {
                scope.launch { DataStoreManager.saveCalendarSquareHeight(it) }
            },
            modifier = Modifier.let {
                if(isTiny) it
                else it.padding(bottom = APP_HORIZONTAL_DP)
            },
            valueRange = 25f..125f,
            stepPadding = 1f,
            processText = calendarSquareHeightNew.roundOffString(1)
        )
        if(!isTiny)
            PaddingHorizontalDivider()
        TransplantListItem(
            headlineContent = {
                Text(
                    stringResource(
                        R.string.appearance_settings_calendar_square_text_size_title,
                        (calendarSquareTextSize * 100).roundOffString(0)
                    ))
            },
            supportingContent = {
                if(!isTiny)
                    Text(stringResource(R.string.appearance_settings_calendar_square_text_size_description))
            },
            leadingContent = {
                Icon(painterResource(R.drawable.translate),null)
            },
        )

        CustomSlider(
            value = calendarSquareTextSize,
            onValueChange = {
                scope.launch { DataStoreManager.saveCalendarSquareTextSize(it) }
            },
            modifier = Modifier.let {
                if(isTiny) it
                else it.padding(bottom = APP_HORIZONTAL_DP)
            },
            valueRange = 0.25f..2f,
            processText = (calendarSquareTextSize * 100).roundOffString(0)
        )
        if(!isTiny)
            PaddingHorizontalDivider()
        TransplantListItem(
            headlineContent = {
                Text(
                    stringResource(
                        R.string.appearance_settings_calendar_square_text_line_padding_title,
                        calendarSquareTextPadding.roundOffString(2)
                    ))
            },
            supportingContent = {
                if(!isTiny)
                    Text(stringResource(R.string.appearance_settings_calendar_square_text_line_padding_description))
            },
            leadingContent = {
                Icon(painterResource(R.drawable.translate),null)
            },
        )

        CustomSlider(
            value = calendarSquareTextPadding,
            onValueChange = {
                scope.launch { DataStoreManager.saveCalendarSquareTextPadding(it) }
            },
            modifier = Modifier.padding(bottom = APP_HORIZONTAL_DP),
            valueRange = 1f..2f,
            processText = calendarSquareTextPadding.roundOffString(2)
        )
        if(!isTiny) {
            PaddingHorizontalDivider()
            TransplantListItem(
                headlineContent = {
                    Text("显示横轴时间线")
                },
                supportingContent = {
                    if (!isTiny)
                        Text("显示横向的直线以标注今天的进度")
                },
                trailingContent = {
                    CustomSwitch(
                        checked = enableShowCalendarTimeLine,
                        onCheckedChange = {
                            scope.launch {
                                DataStoreManager.saveEnableSHowCalendarTimeLine(!enableShowCalendarTimeLine)
                            }
                        }
                    )
                },
                leadingContent = {
                    Icon(painterResource(R.drawable.line_end_circle), null)
                },
            )
        }
    }
}


@Composable
private fun LoopingRectangleCenteredTrail2(animationSpeed: Int) {
    if(animationSpeed == 0) return
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp - APP_HORIZONTAL_DP*4
    val boxSize = 65.dp
    val delta = (screenWidth - boxSize) / 2  // 偏移范围：中心左右最多偏移量

    val offsetX = remember { Animatable(-delta.value) } // 从左边开始（相对中心）

    val trailList = remember { mutableStateListOf<Float>() }
    val maxTrailCount = 10

    val primary = MaterialTheme.colorScheme.primary
    val container = MaterialTheme.colorScheme.primaryContainer


    LaunchedEffect(animationSpeed) {
        delay(AppAnimationManager.ANIMATION_SPEED*1L)
        while (true) {
            offsetX.animateTo(
                targetValue = delta.value,
                animationSpec = tween(animationSpeed, easing = FastOutSlowInEasing)
            )
            delay(animationSpeed.toLong())

            offsetX.animateTo(
                targetValue = -delta.value,
                animationSpec = tween(animationSpeed, easing = FastOutSlowInEasing)
            )
            delay(animationSpeed.toLong())
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            trailList.add(0, offsetX.value)
            if (trailList.size > maxTrailCount) {
                trailList.removeAt(trailList.lastIndex)
            }
            delay(15L)
        }
    }

    // 容器为中心对称坐标系
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(boxSize + APP_HORIZONTAL_DP),
        contentAlignment = Alignment.Center
    ) {
        // 拖影
        trailList.forEachIndexed { index, trail ->
            val alpha = ((maxTrailCount - index).toFloat() / maxTrailCount).coerceIn(0f, 1f)
            val sizeFactor = 1f - (index * 0.015f)

            Box(
                modifier = Modifier
                    .offset { IntOffset(trail.dp.roundToPx(), 0) }
                    .size(boxSize)
                    .graphicsLayer {
                        this.alpha = alpha * 0.4f
                    }
                    .clip(MaterialTheme.shapes.medium)
                    .background(lerp(container, primary, alpha))
            )
        }

        // 主体
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.dp.roundToPx(), 0) }
                .size(boxSize)
                .clip(MaterialTheme.shapes.medium)
                .background(primary)
        )
    }
}

@Composable
private fun MotionBlurIcon(motionBlur : Boolean) {
    //MaterialTheme.colorScheme.surfaceContainer
    Box(modifier = Modifier
        .size(ICON_DEFAULT_SIZE)
        .background(Color.Transparent, shape = CircleShape)){
        val infiniteTransition = rememberInfiniteTransition()
        val scale by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = AppAnimationManager.ANIMATION_SPEED * 3,
                    easing = FastOutSlowInEasing,
                    delayMillis = AppAnimationManager.ANIMATION_SPEED
                ),
                repeatMode = RepeatMode.Reverse
            )
        )
        // 模糊 2.5 ~ 0
        val blur by infiniteTransition.animateFloat(
            initialValue = 5f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = AppAnimationManager.ANIMATION_SPEED * 3,
                    easing = FastOutSlowInEasing,
                    delayMillis = AppAnimationManager.ANIMATION_SPEED
                ),
                repeatMode = RepeatMode.Reverse
            )
        )

        // 旋转，每个周期旋转固定角度（累加效果）
        val rotation by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 60f, // 一圈
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = AppAnimationManager.ANIMATION_SPEED * 3 / 2,
                    easing = LinearEasing
                ), // 线性旋转
                repeatMode = RepeatMode.Restart
            )
        )

        Icon(
            painter = painterResource(R.drawable.filter_vintage),
            contentDescription = "Localized description",
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = rotation
                }
                .blur(radius = if (motionBlur) blur.dp else 0.dp)
                .scale(scale)
        )
        Icon(
            painter = painterResource(R.drawable.filter_vintage),
            contentDescription = "Localized description",
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = -rotation
                }
                .blur(radius = if (motionBlur) (2.5 - blur).dp else 0.dp)
                .scale(1 - scale)
        )
    }
}


@Composable
private fun ShaderIcon(shader : Boolean) {
    val scale by animateFloatAsState(
        if(shader) 0.6f else 1f
    )
    val color = MaterialTheme.colorScheme.onSurface

    Box(modifier = Modifier
        .size(ICON_DEFAULT_SIZE)
        .background(Color.Transparent, shape = CircleShape)){
        Icon(
            painter = painterResource(R.drawable.filter_vintage),
            contentDescription = "Localized description",
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize()
                .clip(CircleShape)
                .scaleMirror(scale)
                .mask(
                    color = MaterialTheme.colorScheme.onSurface,
                    targetAlpha = 0.1f,
                    show = shader
                )
        )
    }
}


@Composable
private fun HazeBlurIcon(blur : Boolean) {
    val size = ICON_DEFAULT_SIZE
    Box(modifier = Modifier.size(size)) {
        Icon(
            painter = painterResource(R.drawable.filter_vintage),
            contentDescription = "Localized description",
            modifier = Modifier
                .matchParentSize()
                .drawWithContent {
                    // 只绘制左半部分原图
                    val halfWidth = size.toPx() / 2
                    clipRect(right = halfWidth) {
                        this@drawWithContent.drawContent()
                    }
                }
        )
        Icon(
            painter = painterResource(R.drawable.filter_vintage),
            contentDescription = null,
            modifier = Modifier
                .matchParentSize()
                .drawWithContent {
                    val halfWidth = size.toPx() / 2
                    // 只绘制右半部分，并加模糊
                    clipRect(left = halfWidth) {
                        this@drawWithContent.drawContent()
                    }
                }
                .blur(if (blur) 2.5.dp else 0.dp) // 模糊半径
        )
    }
}

@Composable
private fun Colors(isControlCenter : Boolean) {
    val list = listOf(
        Pair(MaterialTheme.colorScheme.primary,"Primary"),
        Pair(MaterialTheme.colorScheme.secondary,"Secondary"),
        Pair(MaterialTheme.colorScheme.primaryContainer,"PrimaryContainer"),
        Pair(MaterialTheme.colorScheme.secondaryContainer,"SecondaryContainer"),
        Pair(MaterialTheme.colorScheme.surfaceVariant,"SurfaceVariant"),
        Pair(
            if(isControlCenter)
                MaterialTheme.colorScheme.surface
            else
                MaterialTheme.colorScheme.surfaceContainer,
            if(isControlCenter)
                "Surface"
            else
                "SurfaceContainer"
        )
    )
    RowHorizontal(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = APP_HORIZONTAL_DP, bottom = APP_HORIZONTAL_DP - CARD_NORMAL_DP*4)) {
        val size = 40.dp
        val padding = APP_HORIZONTAL_DP/2

        LazyRow {
            items(list.size,key = { list[it].second}) { index ->
                val item = list[index]
                Surface(
                    color = item.first,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(
                            end =
                                if (index == list.size - 1) 0.dp
                                else padding
                        )
                        .size(size)
                        .clip(CircleShape)
                        .clickable {
                            showToast(item.second)
                        }
                ) {}
            }
        }
    }
}

@Composable
private fun ColorHueSlider(
    hueValue: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    thumbColor : Color = MaterialTheme.colorScheme.outline,
) {
    val extraSmall = MaterialTheme.shapes.extraSmall
    val small = MaterialTheme.shapes.small
    val density = LocalDensity.current
    Slider(
        value = hueValue,
        onValueChange = onValueChange,
        valueRange = 0f..360f,
        colors = SliderDefaults.colors(
            thumbColor = thumbColor,
            activeTrackColor = Color.Transparent,
            inactiveTrackColor = Color.Transparent
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(APP_HORIZONTAL_DP * 2)
            .drawBehind {
                val trackHeight = (APP_HORIZONTAL_DP*2 - CARD_NORMAL_DP*2).toPx()
                val centerY = size.height / 2f
                val top = centerY - trackHeight / 2f
                val rect = Rect(0f, top, size.width, top + trackHeight)
                // 在滑轨上绘制渐变色相带
                val colors = (0..360 step 10).map { hue ->
                    Color.hsv(hue.toFloat(), 1f, 1f)
                }
                val gradient = Brush.horizontalGradient(colors = colors)
                val cornerRadius =  (extraSmall.topStart.toPx(rect.size,density) + small.topStart.toPx(rect.size,density)) / 2f
                drawRoundRect(
                    brush = gradient,
                    size = rect.size,
                    topLeft = rect.topLeft,
                    cornerRadius = CornerRadius(cornerRadius)
                )
            }
    )
}