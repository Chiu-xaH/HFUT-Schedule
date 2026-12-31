package com.hfut.schedule.logic.util.storage.kv

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hfut.schedule.R
import com.hfut.schedule.application.MyApplication
import com.hfut.schedule.logic.model.enumeration.FocusSchoolCardQuickButton
import com.xah.common.logic.model.CampusRegion
import com.hfut.schedule.logic.model.enumeration.Language
import com.hfut.schedule.logic.util.helper.getCampusRegion
import com.hfut.schedule.logic.util.ocr.TesseractUtils.isExistModule
import com.hfut.schedule.logic.util.other.AppVersion
import com.hfut.schedule.logic.util.parse.SemesterParser
import com.hfut.schedule.logic.util.shortcut.AppShortcutManager
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.ui.screen.home.calendar.multi.CourseType
import com.hfut.schedule.ui.screen.home.cube.sub.getJxglstuDefaultPassword
import com.hfut.schedule.ui.screen.home.search.function.jxglstu.totalCourse.getDefaultStartTerm
import com.hfut.schedule.ui.model.choice.ColorMode
import com.hfut.schedule.ui.model.ColorStyle
import com.hfut.schedule.ui.model.choice.GradeAutoCheckMode
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.ui.model.choice.SharedContainerFilledStrategy
import com.hfut.schedule.ui.model.choice.SharedNavEffect
import com.hfut.schedule.ui.model.choice.SharedNavTilt
import com.hfut.schedule.ui.util.state.GlobalUiStateHolder
import com.xah.common.logic.util.CpuFreqUtil
import com.xah.common.ui.model.BaseChoice
import com.xah.common.ui.model.text.UiText
import com.xah.common.ui.util.res
import com.xah.navigation.model.anim.EffectLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

/**
 * 键值对存储
 *
 * 尽量别用[SharedPrefs]了，要弃用了，存键值对来这里存
 *
 * 需要数据变更时，在key的尾部添加版本号。例如  enable_new_style_bottom_bar_v2
 *
 * 对于多个选项的存储，有封装好的[BaseChoice]，可以去看一下怎么用的，然后子类就不要放在这里了目前已有的我后续也会清理出去
 *
 * 对于大文本的存储，建议去[LargeStringDataManager]
 *
 * 对于简单的List、Map等，允许在这里存储
 *
 * Boolean值一般前面加上enableXXX，有些早期字段没有加就没改
 *
 * 如果需要同步读取（不建议同步读取），需要使用flow的first即可
 *
 */
object DataStoreManager : IDataStore {

    /* 用法
    val XXX by DataStoreManager.XXX.collectAsState(initial = 默认值)
     */
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "DataStore")
    private val dataStore = MyApplication.context.dataStore

    val SEARCH_DEFAULT_STR = GlobalUiStateHolder.funcDefault.map { it.id }.joinToString(",")
    val SHORTCUT_DEFAULT_STR = AppShortcutManager.getStorageStr()

    private const val EMPTY_STRING = com.xah.common.logic.util.EMPTY_STRING

    override suspend fun <T> saveValue(key: Preferences.Key<T>, value: T) {
        dataStore.edit { it[key] = value }
    }
    override fun <T> getFlow(key: Preferences.Key<T>, default: T): Flow<T> = dataStore.data.map { it[key] ?: default }
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun <T> getFlowSuspend(
        key: Preferences.Key<T>,
        defaultProvider: suspend () -> T
    ): Flow<T> {
        return dataStore.data.flatMapLatest { preferences ->
            val value = preferences[key]
            if (value != null) {
                flowOf(value)
            } else {
                flow {
                    defaultProvider()?.let { emit(it) }
                }
            }
        }
    }

    private suspend fun moveTo(
        oldKey : String,
        newKey :  Preferences.Key<Boolean>
    ) {
        val originalValue = SharedPrefs.prefs.getBoolean(oldKey,false)
        saveValue(newKey,originalValue)
    }

    suspend fun moveToDataStore() = with(Dispatchers.IO) {
    }

    data class HefeiElectricStorage(
        val buildingNumber : String,
        val roomNumber : String,
        val name : String
    )

    enum class ShowTeacherConfig(override val code : Int,override val label: UiText) : BaseChoice {
        ONLY_MULTI(0,res(R.string.appearance_settings_choice_display_teachers_only_multi)),
        ALL(1,res(R.string.appearance_settings_choice_display_teachers_all)),
        NONE(2, res(R.string.appearance_settings_choice_display_teachers_none))
    }


    private val ANIMATION_TYPE = intPreferencesKey("animation_types")
    private val PURE_DARK = booleanPreferencesKey("pure_dark")
    private val COLOR_MODE = intPreferencesKey("color_mode")
    private val COLOR_MODE_FOR_CALENDAR = intPreferencesKey("color_mode_for_calendar")
    private val CONTAINER_FILLED_STRATEGY = intPreferencesKey("container_filled_strategy_2")
    private val DEFAULT_TRANSITION_EFFECT = intPreferencesKey("default_transition_effect")
    private val MOTION_BLUR = booleanPreferencesKey("motion_blur_2")
    private val HAZE_BLUR = booleanPreferencesKey("haze_blur_4")
    private val TRANSITION = intPreferencesKey("transitions_3")
    private val SUPABASE_JWT = stringPreferencesKey("supabase_jwt")
    private val SUPABASE_REFRESH_TOKEN = stringPreferencesKey("supabase_refresh_token")
    private val SUPABASE_FILTER_EVENT = booleanPreferencesKey("supabase_filter_event")
    private val SUPABASE_AUTO_CHECK = booleanPreferencesKey("supabase_auto_check")
    private val FOCUS_SHOW_WEATHER_WARN = booleanPreferencesKey("focus_show_weather_warn")
    private val CARD_PASSWORD = stringPreferencesKey("card_password")
    private val USE_DEFAULT_CARD_PASSWORD = booleanPreferencesKey("use_default_card_password")
    private val USE_DEFAULT_SCHOOL_NET_PASSWORD = booleanPreferencesKey("use_default_school_net_password")
    private val USE_DEFAULT_JXGLSTU_PASSWORD = booleanPreferencesKey("use_default_jxglstu_password")
    private val DEFAULT_CALENDAR_ACCOUNT = longPreferencesKey("default_calendar_account")
//    private val COURSE_TABLE_TIME = stringPreferencesKey("course_table_time")
    private val WEBVPN_COOKIE = stringPreferencesKey("webvpn_cookie")
    private val AUTO_TERM = booleanPreferencesKey("auto_term")
    private val AUTO_TERM_VALUE = intPreferencesKey("auto_term_value")
    private val COURSE_BOOK = stringPreferencesKey("course_book")
    private val WEB_VIEW_DARK = booleanPreferencesKey("web_view_dark")
    private val PREDICTIVE = booleanPreferencesKey(if(AppVersion.sdkInt == 33) "predictive_v2" else "predictive")
    private val INFINITE_WHEEL_PICKER = booleanPreferencesKey("infinite")
    private val WX_AUTH = stringPreferencesKey("wx_auth")
    private val CUSTOM_COLOR = longPreferencesKey("custom_color")
    private val CUSTOM_BACKGROUND = stringPreferencesKey("custom_background")
    private val CUSTOM_COLOR_STYLE = intPreferencesKey("custom_color_style_2")
    private val CUSTOM_CALENDAR_SQUARE_ALPHA = floatPreferencesKey("custom_calendar_square_alpha")
    private val CUSTOM_CALENDAR_SQUARE_BLUR = floatPreferencesKey("custom_calendar_square_blur")
    private val SEARCH_SORT = stringPreferencesKey("search_sort")
    private val SHORTCUT_SORT = stringPreferencesKey("shortcut_sort")
    private val MAX_FLOW = intPreferencesKey("max_flow")
//    private val SHOW_BOTTOM_BAR_LABEL = booleanPreferencesKey("show_bottom_bar_label")
    private val HEFEI_ROOM_NUMBER = stringPreferencesKey("hefei_room_number")
    private val HEFEI_BUILDING_NUMBER = stringPreferencesKey("hefei_building_number")
    private val HEFEI_ELECTRIC = stringPreferencesKey("hefei_electric")
    private val HEFEI_ELECTRIC_FEE = stringPreferencesKey("hefei_electric_fee")
    private val USE_HEFEI_ELECTRIC = booleanPreferencesKey("use_hefei_electric")
    private val LIQUID_GLASS = booleanPreferencesKey("liquid_glass")
//    private val QUADRATIC_CORNER_LERP = booleanPreferencesKey("quadratic_corner_lerp")
//    private val CAMERA_DYNAMIC_RECORD = booleanPreferencesKey("camera_dynamic_record_2")
    private val USE_DOUBLE_EXTENSION = booleanPreferencesKey("use_double_extension")
    private val CONTAINER_TILT = intPreferencesKey("container_tilt_v2")
    private val CONTAINER_SHEAR = booleanPreferencesKey("container_share")
    private val NAV_SPLASH_SCREEN = booleanPreferencesKey("nav_splash_screen")
    private val NEW_ADD_EVENT = booleanPreferencesKey("new_add_event")
//    private val SHOW_OUT_OF_DATE_EVENT = booleanPreferencesKey("show_out_of_date_event")
    private val CALENDAR_SHOW_TEACHER = intPreferencesKey("calendar_show_teacher_2")
    private val SHARED_NAV_SPEED_RADIO = floatPreferencesKey("shared_nav_speed_radio")
    private val CALENDAR_SQUARE_HEIGHT = floatPreferencesKey("calendar_square_height_new")
    private val MERGE_SQUARE = booleanPreferencesKey("merge_square")
    private val CALENDAR_SQUARE_TEXT_SIZE = floatPreferencesKey("calendar_square_test_size")
    private val CALENDAR_SQUARE_TEXT_PADDING = floatPreferencesKey("calendar_square_test_padding_2")
    private val FOCUS_WIDGET_TEXT_SIZE = floatPreferencesKey("focus_widget_test_size")
    private val SCREEN_CORNER = floatPreferencesKey("screen_corner")
    private val XWX_PASSWORD = stringPreferencesKey("xwx_password")
    private val JXGLSTU_PASSWORD = stringPreferencesKey("jxglstu_password")
    private val SCHOOL_NET_PASSWORD = stringPreferencesKey("school_net_password")
    private val UNI_APP_JWT = stringPreferencesKey("uni_app_jwt")
    private val TERM_START_DATE = stringPreferencesKey("term_start_date")
    private val DEFAULT_CALENDAR = intPreferencesKey("default_calendar")
    private val LIVE_COURSE_REMINDER = booleanPreferencesKey("live_course_reminder")
    private val LIVE_COURSE_REMINDER_MINUTES = intPreferencesKey("live_course_reminder_minutes")
    private val READ_NOTIFICATIONS = stringPreferencesKey("read_notifications")
    private val API_KEY = stringPreferencesKey("llm_api_key")
    private val LANGUAGE = intPreferencesKey("language")
    private val DRAWER_OFFSET = floatPreferencesKey("drawer_offset")
    private val OCR_CAPTCHA = booleanPreferencesKey("ocr_captcha")
    private val SHOW_OVERDUE_FOCUS = booleanPreferencesKey("show_overdue_focus")
    private val USER_TRACK = booleanPreferencesKey("user_track")
    private val SHOW_FOCUS_ELECTRIC = booleanPreferencesKey("show_focus_electric")
    private val SHOW_FOCUS_SCHOOL_NET = booleanPreferencesKey("show_focus_school_net")
    private val SHOW_FOCUS_SCHOOL_CARD = booleanPreferencesKey("show_focus_school_card")
    private val SHOW_FOCUS_TODAY = booleanPreferencesKey("show_focus_today")
    private val FOCUS_SCHOOL_CARD_QUICK_BUTTON = intPreferencesKey("focus_school_card_quick_button")
    private val SHOW_FOCUS_GRADE = intPreferencesKey("show_focus_grade")
    private val CAN_USE = booleanPreferencesKey("can_use")
    private val UNI_APP_GRADE_COUNT = intPreferencesKey("uni_app_grade_count")
    private val NEW_BOTTOM_BAR = booleanPreferencesKey("new_bottom_bar")
//    private val NEW_BOTTOM_BAR_SAFELY_PADDING = booleanPreferencesKey("new_bottom_bar_safely_padding")
//    private val SHOW_CALENDAR_TIME_LINE = booleanPreferencesKey("show_calendar_time_line")
    private val UNJOINED_GRADE_ITEMS = stringPreferencesKey("unjoined_grade_items")
    private val IGNORE_UNJOINED_GRADE_ITEMS = booleanPreferencesKey("ignore_unjoined_grade_items")
    private val ENABLE_ROOM_DATA_STORE = booleanPreferencesKey("enable_room_data_store")
    private val DEGREE_BLUR = booleanPreferencesKey("degree_blur")
    private val DEGREE_SCALE = booleanPreferencesKey("degree_scale")

    suspend fun saveAnimationType(value: Int) = saveValue(ANIMATION_TYPE,value)
    suspend fun savePureDark(value: Boolean) = saveValue(PURE_DARK,value)
    suspend fun saveNavSplashScreen(value: Boolean) = saveValue(NAV_SPLASH_SCREEN,value)
    suspend fun saveEnableNewAddEvent(value: Boolean) = saveValue(NEW_ADD_EVENT,value)
    suspend fun saveColorMode(mode: ColorMode) = saveValue(COLOR_MODE,mode.code)
    suspend fun saveColorModeForCalendar(mode: ColorMode) = saveValue(COLOR_MODE_FOR_CALENDAR,mode.code)
    suspend fun saveContainerFilledStrategy(mode: SharedContainerFilledStrategy) = saveValue(CONTAINER_FILLED_STRATEGY,mode.code)
    suspend fun saveDefaultTransitionEffect(mode: SharedNavEffect) = saveValue(DEFAULT_TRANSITION_EFFECT,mode.code)
    suspend fun saveMotionBlur(value: Boolean) = saveValue(MOTION_BLUR,value)
    suspend fun saveHazeBlur(value: Boolean) = saveValue(HAZE_BLUR, value)
    suspend fun saveTransition(value: EffectLevel) = saveValue(TRANSITION,value.levelNum)
    suspend fun saveSupabaseJwt(value: String) = saveValue(SUPABASE_JWT,value)
    suspend fun saveSupabaseRefreshToken(value: String) = saveValue(SUPABASE_REFRESH_TOKEN,value)
    suspend fun saveSupabaseFilterEvent(value: Boolean) = saveValue(SUPABASE_FILTER_EVENT,value)
//    suspend fun saveSupabaseAutoCheck(value: Boolean) = saveValue(SUPABASE_AUTO_CHECK,value)
    suspend fun saveFocusShowWeatherWarn(value: Boolean) = saveValue(FOCUS_SHOW_WEATHER_WARN,value)
    suspend fun saveSchoolNetPassword(value: String) = saveValue(SCHOOL_NET_PASSWORD,value)
    suspend fun saveUseDefaultSchoolNetPassword(value: Boolean) = saveValue(USE_DEFAULT_SCHOOL_NET_PASSWORD,value)
    suspend fun saveCardPassword(value: String) = saveValue(CARD_PASSWORD,value)
    suspend fun saveUseDefaultCardPassword(value: Boolean) = saveValue(USE_DEFAULT_CARD_PASSWORD,value)
    suspend fun saveUseDefaultJxglstuPassword(value: Boolean) = saveValue(USE_DEFAULT_JXGLSTU_PASSWORD,value)
    suspend fun saveInfiniteWheelPicker(value: Boolean) = saveValue(INFINITE_WHEEL_PICKER,value)
    suspend fun saveDefaultCalendarAccount(value: Long) = saveValue(DEFAULT_CALENDAR_ACCOUNT,value)
//    suspend fun saveCourseTable(value: String) = saveValue(COURSE_TABLE_TIME,value)
    suspend fun saveWebVpnCookie(value: String) = saveValue(WEBVPN_COOKIE,value)
    suspend fun saveAutoTerm(value: Boolean) = saveValue(AUTO_TERM,value)
    suspend fun saveAutoTermValue(value: Int) = saveValue(AUTO_TERM_VALUE,value)
    suspend fun saveCourseBook(value: String) = saveValue(COURSE_BOOK,value)
    suspend fun saveCustomColorStyle(value: ColorStyle) = saveValue(CUSTOM_COLOR_STYLE,value.code)
    suspend fun saveWebViewDark(value: Boolean) = saveValue(WEB_VIEW_DARK,value)
    suspend fun savePredict(value: Boolean) = saveValue(PREDICTIVE,value)
    suspend fun saveWxAuth(value: String) = saveValue(WX_AUTH, "Bearer $value")
    suspend fun saveCustomColor(value: Long) = saveValue(CUSTOM_COLOR, value)
    suspend fun saveCustomBackground(value: String?) = saveValue(CUSTOM_BACKGROUND, value ?: EMPTY_STRING)
    suspend fun saveCustomSquareAlpha(value: Float) = saveValue(CUSTOM_CALENDAR_SQUARE_ALPHA,value)
    suspend fun saveCustomSquareBlur(value: Float) = saveValue(CUSTOM_CALENDAR_SQUARE_BLUR,value)
    suspend fun saveScreenCorner(value: Float) = saveValue(SCREEN_CORNER,value)
    suspend fun saveSearchSort(value: List<Int>) = saveValue(SEARCH_SORT, value.joinToString(","))
    suspend fun saveShortcutSort(value: List<String>?) = saveValue(SHORTCUT_SORT, value?.joinToString(",") ?: DataStoreManager.SHORTCUT_DEFAULT_STR)
    suspend fun saveReadNotifications(value: List<Int>) = saveValue(READ_NOTIFICATIONS, value.joinToString(","))
    suspend fun saveUnjoinedGrades(value: List<String>) = saveValue(UNJOINED_GRADE_ITEMS, value.joinToString(","))
    suspend fun saveMaxFlow(value: Int) = saveValue(MAX_FLOW, value)
//    suspend fun saveShowBottomBarLabel(value: Boolean) = saveValue(SHOW_BOTTOM_BAR_LABEL,value)
    private suspend fun saveHefeiBuildingNumber(value: String) = saveValue(HEFEI_BUILDING_NUMBER, value)
    private suspend fun saveHefeiElectricName(value: String) = saveValue(HEFEI_ELECTRIC, value)
    private suspend fun saveHefeiRoomNumber(value: String) = saveValue(HEFEI_ROOM_NUMBER, value)
    suspend fun saveHefeiElectricFee(value: String) = saveValue(HEFEI_ELECTRIC_FEE, value)
    suspend fun saveApiKey(value: String) = saveValue(API_KEY, value)
    suspend fun saveUseHefeiElectric(value: Boolean) = saveValue(USE_HEFEI_ELECTRIC, value)
    suspend fun saveLiquidGlass(value: Boolean) = saveValue(LIQUID_GLASS, value)
//    suspend fun saveQuadraticCornerLerp(value: Boolean) = saveValue(QUADRATIC_CORNER_LERP, value)
    suspend fun saveCalendarShowTeacher(value: ShowTeacherConfig) = saveValue(CALENDAR_SHOW_TEACHER, value.code)
    suspend fun saveSharedNavSpeedRadio(value: Float) = saveValue(SHARED_NAV_SPEED_RADIO, value)
//    suspend fun saveDrawerOffset(value: Float) = saveValue(DRAWER_OFFSET, value)
//    suspend fun saveCameraDynamicRecord(value: Boolean) = saveValue(CAMERA_DYNAMIC_RECORD, value)
//    suspend fun saveShowOutOdDateEvent(value: Boolean) = saveValue(SHOW_OUT_OF_DATE_EVENT, value)
//    suspend fun saveEnableKeepPreviousPage(value: Boolean) = saveValue(KEEP_PREVIOUS_PAGE, value)
    suspend fun saveCalendarSquareHeight(value: Float) = saveValue(CALENDAR_SQUARE_HEIGHT, value)
    suspend fun saveCalendarSquareTextSize(value: Float) = saveValue(CALENDAR_SQUARE_TEXT_SIZE, value)
    suspend fun saveCalendarSquareTextPadding(value: Float) = saveValue(CALENDAR_SQUARE_TEXT_PADDING, value)
    suspend fun saveFocusWidgetTextSize(value: Float) = saveValue(FOCUS_WIDGET_TEXT_SIZE, value)
    suspend fun saveDefaultCalendar(value: CourseType) = saveValue(DEFAULT_CALENDAR, value.code)
    suspend fun saveLiveCourseReminder(value: Boolean) = saveValue(LIVE_COURSE_REMINDER, value)
    suspend fun saveLiveCourseReminderMinutes(value: Int) = saveValue(LIVE_COURSE_REMINDER_MINUTES, value)
    suspend fun saveLanguage(value: Language) = saveValue(LANGUAGE, value.code)
    suspend fun saveDegreeBlur(value: Boolean) = saveValue(DEGREE_BLUR, value)
    suspend fun saveDegreeScale(value: Boolean) = saveValue(DEGREE_SCALE, value)
    suspend fun saveHefeiElectric(bean : HefeiElectricStorage)  = withContext(Dispatchers.IO) {
        with(bean) {
            launch { saveHefeiRoomNumber(roomNumber) }
            launch { saveHefeiBuildingNumber(buildingNumber) }
            launch { saveHefeiElectricName(name) }
        }
    }
    suspend fun saveMergeSquare(value: Boolean) = saveValue(MERGE_SQUARE,value)
    suspend fun saveContainerTilt(value: SharedNavTilt) = saveValue(CONTAINER_TILT,value.code)
    suspend fun saveContainerShare(value: Boolean) = saveValue(CONTAINER_SHEAR,value)
    suspend fun saveUseDoubleExtension(value: Boolean) = saveValue(USE_DOUBLE_EXTENSION,value)
    suspend fun saveXwxPassword(value: String) = saveValue(XWX_PASSWORD,value)
    suspend fun saveJxglstuPassword(value: String) = saveValue(JXGLSTU_PASSWORD,value)
    suspend fun saveTermStartDate(value: String)  {
        saveValue(TERM_START_DATE, value)
        DateTimeManager.initCurrentWeekValue()
    }
    suspend fun saveUniAppJwt(value: String) = saveValue(UNI_APP_JWT,value)
    suspend fun saveEnableOcrCaptcha(value: Boolean) = saveValue(OCR_CAPTCHA,value)
    suspend fun saveEnableShowOverdueFocus(value: Boolean) = saveValue(SHOW_OVERDUE_FOCUS, value)
    suspend fun saveEnableUserTrack(value: Boolean) = saveValue(USER_TRACK, value)
    suspend fun saveEnableShowFocusToday(value: Boolean) = saveValue(SHOW_FOCUS_TODAY, value)
    suspend fun saveEnableFocusElectric(value: Boolean) = saveValue(SHOW_FOCUS_ELECTRIC, value)
    suspend fun saveEnableFocusSchoolNet(value: Boolean) = saveValue(SHOW_FOCUS_SCHOOL_NET, value)
    suspend fun saveEnableFocusSchoolCard(value: Boolean) = saveValue(SHOW_FOCUS_SCHOOL_CARD, value)
    suspend fun saveFocusSchoolCardQuickButton(value: FocusSchoolCardQuickButton) = saveValue(FOCUS_SCHOOL_CARD_QUICK_BUTTON, value.code)
    suspend fun saveEnableUse(value: Boolean) = saveValue(CAN_USE, value)
    suspend fun saveEnableShowFocusGrade(value: GradeAutoCheckMode) = saveValue(SHOW_FOCUS_GRADE, value.code)
    suspend fun saveUniAppGradeCount(value: Int) = saveValue(UNI_APP_GRADE_COUNT, value)
    suspend fun saveEnableNewBottomBar(value: Boolean) = saveValue(NEW_BOTTOM_BAR, value)
//    suspend fun saveEnableNewBottomBarSafelyPadding(value: Boolean) = saveValue(NEW_BOTTOM_BAR_SAFELY_PADDING, value)
//    suspend fun saveEnableSHowCalendarTimeLine(value: Boolean) = saveValue(SHOW_CALENDAR_TIME_LINE, value)
    suspend fun saveEnableIgnoreUnjoinedGradeItems(value: Boolean) = saveValue(IGNORE_UNJOINED_GRADE_ITEMS, value)
    suspend fun saveEnableDataStore(value: Boolean) = saveValue(ENABLE_ROOM_DATA_STORE, value)


    private val hefeiBuildingNumber = getFlow(HEFEI_BUILDING_NUMBER,EMPTY_STRING)
    private val hefeiRoomNumber = getFlow(HEFEI_ROOM_NUMBER,EMPTY_STRING)
    private val hefeiElectric = getFlow(HEFEI_ELECTRIC,EMPTY_STRING)
    suspend fun getHefeiElectric(): HefeiElectricStorage? = withContext(Dispatchers.IO) {
        val hefeiBuildingNumber = hefeiBuildingNumber.first()
        val hefeiRoomNumber = hefeiRoomNumber.first()
        val hefeiElectric = hefeiElectric.first()
        if (hefeiRoomNumber == EMPTY_STRING || hefeiElectric == EMPTY_STRING || hefeiBuildingNumber == EMPTY_STRING) {
            return@withContext null
        }
        return@withContext HefeiElectricStorage(hefeiBuildingNumber, hefeiRoomNumber, hefeiElectric)
    }
    val animationType = getFlow(ANIMATION_TYPE, AppAnimationManager.AnimationTypes.CenterAnimation.code)
    val enablePureDark = getFlow(PURE_DARK,false)
    val colorMode = getFlow(COLOR_MODE,ColorMode.AUTO.code)
    val colorModeForCalendar = getFlow(COLOR_MODE_FOR_CALENDAR,ColorMode.AUTO.code)
    val containerFilledStrategy = getFlow(CONTAINER_FILLED_STRATEGY, SharedContainerFilledStrategy.DEFAULT.code)
    val defaultTransitionEffect = getFlow(DEFAULT_TRANSITION_EFFECT, SharedNavEffect.DEFAULT.code)
    val enableMotionBlur = getFlow(MOTION_BLUR, AppVersion.CAN_MOTION_BLUR)
    val enableHazeBlur = getFlow(HAZE_BLUR, true)
    val transitionLevel = getFlow(TRANSITION, if(CpuFreqUtil.isNotLowerPerformance()) EffectLevel.MEDIUM.levelNum else EffectLevel.LOW.levelNum)
    val supabaseJwt = getFlow(SUPABASE_JWT,EMPTY_STRING)
    val supabaseRefreshToken = getFlow(SUPABASE_REFRESH_TOKEN,EMPTY_STRING)
    val enableSupabaseFilterEvent = getFlow(SUPABASE_FILTER_EVENT,false)
    val enableInfiniteWheelPicker = getFlow(INFINITE_WHEEL_PICKER,true)
    val enableSupabaseAutoCheck = getFlow(SUPABASE_AUTO_CHECK,true)
    val enableShowFocusWeatherWarn = getFlow(FOCUS_SHOW_WEATHER_WARN,false)
    val customCardPassword = getFlow(CARD_PASSWORD,EMPTY_STRING)
    val enableUseDefaultCardPassword = getFlow(USE_DEFAULT_CARD_PASSWORD,true)
    val enableUseDefaultJxglstuPassword = getFlow(USE_DEFAULT_JXGLSTU_PASSWORD,true)
    val enableUseDefaultSchoolNetPassword = getFlow(USE_DEFAULT_SCHOOL_NET_PASSWORD,true)
//    val enableKeepPreviousPage = getFlow(KEEP_PREVIOUS_PAGE,false)
    val defaultCalendarAccountId = getFlow(DEFAULT_CALENDAR_ACCOUNT,1)
    val webVpnCookies = getFlow(WEBVPN_COOKIE,EMPTY_STRING)
    val enableAutoTerm = getFlow(AUTO_TERM,true)
    val enableNavSplashScreen = getFlow(NAV_SPLASH_SCREEN,false)
    val enableNewAddEvent = getFlow(NEW_ADD_EVENT,false)
    val enablePredictive = getFlow(PREDICTIVE, AppVersion.CAN_PREDICTIVE)
    val enableForceWebViewDark = getFlow(WEB_VIEW_DARK,true)
    val courseBookJson = getFlow(COURSE_BOOK,EMPTY_STRING)
    val wxAuth = getFlow(WX_AUTH,EMPTY_STRING)
    val searchSort = getFlow(SEARCH_SORT, SEARCH_DEFAULT_STR)
    val shortcutSort = getFlow(SHORTCUT_SORT, SHORTCUT_DEFAULT_STR)
    val readNotifications = getFlow(READ_NOTIFICATIONS, EMPTY_STRING)
    val unjoinedGradeItems = getFlow(UNJOINED_GRADE_ITEMS, EMPTY_STRING)
    val customColor = getFlow(CUSTOM_COLOR,-1)
    val customBackground = getFlow(CUSTOM_BACKGROUND,EMPTY_STRING)
    val customCalendarSquareAlpha = getFlow(CUSTOM_CALENDAR_SQUARE_ALPHA,MyApplication.CALENDAR_SQUARE_ALPHA)
    val customCalendarSquareBlur = getFlow(CUSTOM_CALENDAR_SQUARE_BLUR,MyApplication.CALENDAR_SQUARE_BLUR)
    val customColorStyle = getFlow(CUSTOM_COLOR_STYLE, ColorStyle.DEFAULT.code)
    val customTermValue: Flow<Int> =  dataStore.data.map { it[AUTO_TERM_VALUE] ?: SemesterParser.getSemester() }
    val maxFlow = getFlow(MAX_FLOW, MyApplication.DEFAULT_MAX_FREE_FLOW)
//    val showBottomBarLabel = getFlow(SHOW_BOTTOM_BAR_LABEL,true)
//    val enableCameraDynamicRecord = getFlow(CAMERA_DYNAMIC_RECORD,false)
    val useDoubleExtension = getFlow(USE_DOUBLE_EXTENSION,false)
    val enableContainerTilt = getFlow(CONTAINER_TILT,SharedNavTilt.ROTATION.code)
    val enableContainerShare = getFlow(CONTAINER_SHEAR,true)
    val enableCalendarShowTeacher = getFlow(CALENDAR_SHOW_TEACHER,ShowTeacherConfig.ONLY_MULTI.code)
    val sharedNavSpeedRadio = getFlow(SHARED_NAV_SPEED_RADIO,1f)
    val drawerOffset = getFlow(DRAWER_OFFSET,0f)
    val enableLiquidGlass = getFlow(LIQUID_GLASS, AppVersion.CAN_SHADER)
//    val enableQuadraticCornerLerp = getFlow(QUADRATIC_CORNER_LERP, false)
    val hefeiElectricFee = getFlow(HEFEI_ELECTRIC_FEE,"0.0")
    val useHefeiElectric = getFlow(USE_HEFEI_ELECTRIC, getCampusRegion() == CampusRegion.HEFEI)
//    val enableShowOutOfDateEvent = getFlow(SHOW_OUT_OF_DATE_EVENT, false)
    val calendarSquareHeight = getFlow(CALENDAR_SQUARE_HEIGHT, MyApplication.CALENDAR_SQUARE_HEIGHT)
    val calendarSquareTextSize = getFlow(CALENDAR_SQUARE_TEXT_SIZE, 1f)
    val focusWidgetTextSize = getFlow(FOCUS_WIDGET_TEXT_SIZE, 1f)
    val screenCorner = getFlow(SCREEN_CORNER, -1f)
    val language = getFlow(LANGUAGE, Language.AUTO.code)
    val calendarSquareTextPadding = getFlow(CALENDAR_SQUARE_TEXT_PADDING, MyApplication.CALENDAR_SQUARE_TEXT_PADDING)
    val xwxPassword = getFlow(XWX_PASSWORD, EMPTY_STRING)
    val jxglstuPassword = getFlow(JXGLSTU_PASSWORD, getJxglstuDefaultPassword() ?: EMPTY_STRING)
    val schoolNetPassword = getFlow(SCHOOL_NET_PASSWORD, EMPTY_STRING)
    val uniAppJwt = getFlow(UNI_APP_JWT,  EMPTY_STRING)
    val apiKey = getFlow(API_KEY,  EMPTY_STRING)
    val defaultCalendar = getFlow(DEFAULT_CALENDAR, CourseType.UNI_APP.code)
    val enableLiveCourseReminder = getFlow(LIVE_COURSE_REMINDER, false)
    val liveCourseReminderMinutes = getFlow(LIVE_COURSE_REMINDER_MINUTES, 20)
    val enableOcrCaptcha = getFlow(OCR_CAPTCHA, isExistModule())
    val enableShowOverdueFocus = getFlow(SHOW_OVERDUE_FOCUS, false)
    val enableUserTrack = getFlow(USER_TRACK, true)
    val termStartDate = getFlow(TERM_START_DATE, getDefaultStartTerm())
    val enableShowFocusToday = getFlow(SHOW_FOCUS_TODAY,true)
    val enableShowFocusElectric = getFlow(SHOW_FOCUS_ELECTRIC,true)
    val enableShowFocusSchoolNet = getFlow(SHOW_FOCUS_SCHOOL_NET,true)
    val enableShowFocusSchoolCard = getFlow(SHOW_FOCUS_SCHOOL_CARD,true)
    val focusSchoolCardQuickButton = getFlow(FOCUS_SCHOOL_CARD_QUICK_BUTTON,FocusSchoolCardQuickButton.NONE.code)
    val enableShowFocusGrade = getFlow(SHOW_FOCUS_GRADE,GradeAutoCheckMode.ONLY_VACATION.code)
    val enableMergeSquare = getFlow(MERGE_SQUARE,false)
    val enableUse = getFlow(CAN_USE, false)
    val enableDegreeBlur = getFlow(DEGREE_BLUR, true)
    val enableDegreeScale = getFlow(DEGREE_SCALE, true)
    val uniAppGradeCount = getFlow(UNI_APP_GRADE_COUNT, -1)
    val enableNewBottomBar = getFlow(NEW_BOTTOM_BAR, false)
//    val enableNewBottomBarSafelyPadding = getFlow(NEW_BOTTOM_BAR_SAFELY_PADDING, false)
//    val enableShowCalendarTimeLine = getFlow(SHOW_CALENDAR_TIME_LINE, true)
    val enableIgnoreUnjoinedGradeItems = getFlow(IGNORE_UNJOINED_GRADE_ITEMS, false)
    val enableDataStore = getFlow(ENABLE_ROOM_DATA_STORE, true)

    fun getSyncDefaultCalendar(): Int? {
        return runBlocking {
            val preferences = dataStore.data.first()
            preferences[DEFAULT_CALENDAR]
        }
    }
    fun getSyncEnableUse(): Boolean {
        return runBlocking {
            val preferences = dataStore.data.first()
            preferences[CAN_USE] ?: false
        }
    }
}
