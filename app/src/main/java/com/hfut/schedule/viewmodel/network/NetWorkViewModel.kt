package com.hfut.schedule.viewmodel.network

import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import com.hfut.schedule.network.api.model.request.admission.AdmissionType
import com.xah.common.logic.model.Campus
import com.xah.common.logic.model.CampusRegion
import com.hfut.schedule.logic.util.helper.getCampusRegion
import com.hfut.schedule.network.api.model.response.html.news.AcademicNewsList
import com.hfut.schedule.network.api.model.response.html.news.AcademicNewsType
import com.hfut.schedule.network.api.model.response.html.news.AcademicNewsXuanChengType
import com.hfut.schedule.network.api.model.response.json.admission.AdmissionDetailBean
import com.hfut.schedule.network.api.model.response.json.admission.Admission
import com.hfut.schedule.network.api.model.response.json.admission.AdmissionTokenResponse
import com.hfut.schedule.network.api.model.response.json.github.GithubBuildingMapResponse
import com.hfut.schedule.network.api.model.response.html.Department
import com.hfut.schedule.network.api.model.response.json.gitee.GiteeReleaseResponse
import com.hfut.schedule.network.api.model.response.json.github.GithubFolderResponse
import com.hfut.schedule.network.api.model.response.json.github.GithubIssueResponse
import com.hfut.schedule.network.api.model.response.json.haile.HaiLeDeviceDetailBean
import com.hfut.schedule.network.api.model.response.json.haile.HaiLeNearPositionBean
import com.hfut.schedule.network.api.model.response.json.huixin.HuiXinHefeiBuilding
import com.hfut.schedule.network.api.model.response.html.news.News
import com.hfut.schedule.network.api.model.response.json.hall.OfficeHallSearchRecord
import com.hfut.schedule.network.api.model.response.json.one.OneFeeData
import com.hfut.schedule.network.api.model.response.json.second.SecondClassActivity
import com.hfut.schedule.logic.model.supabase.SupabaseEventOutput
import com.hfut.schedule.logic.model.supabase.SupabaseEventsInput
import com.hfut.schedule.network.api.model.response.json.supabase.SupabaseLoginResponse
import com.hfut.schedule.network.api.model.response.json.teacher.TeacherResponse
import com.hfut.schedule.network.api.model.response.json.work.WorkSearchResponse
import com.hfut.schedule.network.api.model.response.html.OldDormitoryXuanCheng
import com.hfut.schedule.network.api.model.response.json.community.CommunityApplyingFriendRecord
import com.hfut.schedule.network.api.model.response.json.community.CommunityGradeAverage
import com.hfut.schedule.network.api.model.response.json.community.CommunityBookPosition
import com.hfut.schedule.network.api.model.response.json.community.CommunityBorrowRecord
import com.hfut.schedule.network.api.model.response.json.community.CommunityBus
import com.hfut.schedule.network.api.model.response.json.community.CommunityDormitory
import com.hfut.schedule.network.api.model.response.json.community.CommunityDormitoryScore
import com.hfut.schedule.network.api.model.response.json.community.DormitoryWeeklyScoresDto
import com.hfut.schedule.network.api.model.response.json.jxglstu.program.competition.JxglstuProgramCompetitionResponse
import com.hfut.schedule.network.api.model.response.json.jxglstu.program.competition.JxglstuProgramSimpleCompletionResponse
import com.hfut.schedule.network.api.model.response.json.jxglstu.program.JxglstuProgramResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityDormitoryUser
import com.hfut.schedule.network.api.model.response.json.community.CommunityFailRateRecord
import com.hfut.schedule.network.api.model.response.json.community.CommunityGradeAll
import com.hfut.schedule.network.api.model.response.html.JxglstuTermGrade
import com.hfut.schedule.network.api.model.response.json.community.CommunityGrade
import com.hfut.schedule.network.api.model.response.json.community.CommunityLibraryRecord
import com.hfut.schedule.network.api.model.response.json.community.CommunitySchoolMap
import com.hfut.schedule.network.api.model.response.json.community.CommunityStuAppDetail
import com.hfut.schedule.network.api.model.response.json.community.CommunityToday
import com.hfut.schedule.network.api.model.response.json.guagua.GuaGuaLoginResponse
import com.hfut.schedule.network.api.model.response.json.guagua.GuaGuaBillResponse
import com.hfut.schedule.network.api.model.response.json.huixin.HuiXinMonthBill
import com.hfut.schedule.network.api.model.response.json.huixin.HuiXinFeeType
import com.hfut.schedule.network.api.model.response.json.jxglstu.lesson.JxglstuTextbook
import com.hfut.schedule.network.api.model.response.json.jxglstu.transfer.JxglstuTransferMajorMyApplyResponse
import com.hfut.schedule.network.api.model.response.json.jxglstu.select.JxglstuSelectCourseResponse
import com.hfut.schedule.network.api.model.response.json.jxglstu.select.JxglstuSelectCourseDetailResponse
import com.hfut.schedule.network.api.model.response.json.jxglstu.survey.JxglstuSurveyQuestionsResponse
import com.hfut.schedule.network.api.model.response.json.jxglstu.transfer.JxglstuTransferMajorResponse
import com.hfut.schedule.network.api.model.response.json.jxglstu.survey.JxglstuSurveyLesson
import com.hfut.schedule.network.api.model.response.json.jxglstu.lesson.JxglstuTermLessonResponse
import com.hfut.schedule.network.api.model.response.json.jxglstu.lesson.JxglstuLesson
import com.hfut.schedule.network.api.model.response.json.library.BorrowedStatus
import com.hfut.schedule.network.api.model.response.json.library.LibraryBorrowRecord
import com.hfut.schedule.network.api.model.response.json.library.LibrarySearchRow
import com.hfut.schedule.network.api.model.response.json.library.LibraryStatusDto
import com.hfut.schedule.network.api.model.response.json.one.OneBuilding
import com.hfut.schedule.network.api.model.response.json.one.OneClassroomRecord
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppBuilding
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppClassmate
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppClassroomCourse
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppEmptyClassroom
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppGrade
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppClassroomSearchResult
import com.hfut.schedule.network.api.model.response.json.wechat.WeChatZhiJianClassmates
import com.hfut.schedule.network.api.model.response.json.wechat.WeChatZhiJianPersonInfo
import com.hfut.schedule.logic.network.repo.QWeatherRepository
import com.hfut.schedule.logic.network.repo.SupabaseRepository
import com.hfut.schedule.logic.network.repo.CasLoginRepository
import com.hfut.schedule.logic.network.repo.CommunityRepository
import com.hfut.schedule.logic.network.repo.GuaGuaRepository
import com.hfut.schedule.logic.network.repo.HuiXinRepository
import com.hfut.schedule.logic.network.repo.JxglstuRepository
import com.hfut.schedule.logic.network.repo.LibraryRepository
import com.hfut.schedule.logic.network.repo.SchoolNetRepository
import com.hfut.schedule.logic.network.repo.SchoolNetSelfRepository
import com.hfut.schedule.network.api.model.response.html.SchoolNetMonthPayResult
import com.hfut.schedule.network.api.model.response.html.SchoolNetSemesterUsageResult
import com.hfut.schedule.network.api.model.response.json.xiaowuxing.XiaoWuXingFunction
import com.hfut.schedule.network.api.model.response.json.xiaowuxing.XiaoWuXingSchool
import com.hfut.schedule.logic.network.repo.NewsRepository
import com.hfut.schedule.logic.network.repo.OneRepository
import com.hfut.schedule.logic.network.repo.OthersRepository
import com.hfut.schedule.logic.network.repo.UniAppRepository
import com.hfut.schedule.logic.network.repo.WeChatZhiJianRepository
import com.hfut.schedule.logic.network.repo.XiaoWuXingRepository

import com.xah.common.logic.state.UiStateHolder
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.network.api.model.request.haile.HaiLeDeviceDetailRequest
import com.hfut.schedule.network.api.model.response.json.github.GithubProgramSearchResponse
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppProgramData
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppProgramSearchData
import com.hfut.schedule.ui.component.network.onListenStateHolderForNetwork
import com.hfut.schedule.ui.screen.home.search.function.jxglstu.transfer.MyApplyInfoBean
import com.xah.bsdiffs.model.Patch
import com.xah.bsdiffs.util.parsePatch
import com.xah.common.logic.model.HuiXinBill
import com.consumption.forecast.model.result.TotalResult
import com.hfut.schedule.logic.model.enumeration.DeepSeekModel
import com.hfut.schedule.logic.network.repo.AdmissionRepository
import com.hfut.schedule.logic.network.repo.DeepSeekRepository
import com.hfut.schedule.logic.network.repo.GithubRepository
import com.hfut.schedule.network.api.model.response.html.FloorMap
import com.hfut.schedule.network.api.model.request.community.CommunityLibraryContent
import com.hfut.schedule.network.api.model.request.haile.HaiLeNearPositionRequestDto
import com.hfut.schedule.network.api.model.response.dto.SchoolNetInfo
import com.hfut.schedule.network.api.model.response.html.Bus
import com.hfut.schedule.network.api.model.response.html.JxglstuExam
import com.hfut.schedule.network.api.model.response.html.JxglstuTransferMajorDetail
import com.hfut.schedule.network.api.model.response.json.ai.AiChatChoice
import com.hfut.schedule.network.api.model.response.json.ai.AiChatMsg
import com.hfut.schedule.network.api.model.response.json.community.CommunityPlacesAppointment
import com.hfut.schedule.network.api.model.response.json.community.CommunitySeatsAppointment
import com.hfut.schedule.network.api.model.response.json.huixin.HuiXinSecureCode
import com.hfut.schedule.network.api.model.response.json.jxglstu.JxglstuSelectedCourseConfirmation
import com.hfut.schedule.network.api.model.response.json.jxglstu.JxglstuSelectedCourseConfirmationType
import com.hfut.schedule.network.api.model.response.json.jxglstu.lesson.JxglstuCourseTimeResult
import com.hfut.schedule.network.api.model.response.json.one.OneSchoolEmailResponse
import com.hfut.schedule.network.api.model.response.json.qweather.QWeatherNowResponse
import com.hfut.schedule.network.api.model.response.json.qweather.QWeatherWarnResponse
import com.hfut.schedule.network.api.model.response.json.zhijian.ZhiJianCourseTableDto
import com.xah.common.logic.util.EMPTY_STRING

class NetWorkViewModel : ViewModel() {
    val studentId = UiStateHolder<Int>()
    suspend fun getStudentId(cookie : String) = JxglstuRepository.getStudentId(cookie,studentId)

    //bizTypeId不是年级数！  //dataId为学生ID  //semesterId为学期Id，例如23-24第一学期为234
    val bizTypeIdResponse = UiStateHolder<Int>()
    suspend fun getBizTypeId(cookie: String,studentId : Int) = JxglstuRepository.getBizTypeId(cookie,studentId,bizTypeIdResponse)

    suspend fun checkJxglstuCanUse() = JxglstuRepository.checkJxglstuCanUse()

    val wxLoginResponse = UiStateHolder<String>()
    suspend fun wxLogin() = WeChatZhiJianRepository.wxLogin(wxLoginResponse)

    val wxPersonInfoResponse = UiStateHolder<WeChatZhiJianPersonInfo>()
    suspend fun wxGetPersonInfo(auth : String) = WeChatZhiJianRepository.wxGetPersonInfo(auth,wxPersonInfoResponse)

    val wxClassmatesResponse = UiStateHolder<WeChatZhiJianClassmates>()
    suspend fun wxGetClassmates(auth : String) = onListenStateHolderForNetwork(wxPersonInfoResponse,wxClassmatesResponse) { person ->
        WeChatZhiJianRepository.wxGetClassmates(person.orgId,auth,wxClassmatesResponse)
    }

    val wxLoginCasResponse = UiStateHolder<Pair<String, Boolean>>()
    suspend fun wxLoginCas(auth : String,url : String) = WeChatZhiJianRepository.wxLoginCas(url,auth,wxLoginCasResponse)

    val wxConfirmLoginResponse = UiStateHolder<String>()
    suspend fun wxConfirmLogin(auth : String,uuid : String) = WeChatZhiJianRepository.wxConfirmLogin(uuid,auth,wxConfirmLoginResponse)

    val haiLeNearPositionResp = UiStateHolder<List<HaiLeNearPositionBean>>()
    suspend fun getHaiLeNearPosition(bean : HaiLeNearPositionRequestDto) = OthersRepository.getHaiLeNear(bean,haiLeNearPositionResp)

    val giteeApkSizeResp = UiStateHolder<Double>()
    suspend fun getGiteeApkSize(version : String) = GithubRepository.getUpdateFileSize("$version.apk",giteeApkSizeResp)
    val giteePatchSizeResp = UiStateHolder<Double>()
    suspend fun getGiteePatchSize(patch: Patch) = GithubRepository.getUpdateFileSize(parsePatch(patch),giteePatchSizeResp)

    val haiLeDeviceDetailResp = UiStateHolder<List<HaiLeDeviceDetailBean>>()
    suspend fun getHaiLeDeviceDetail(bean : HaiLeDeviceDetailRequest) = OthersRepository.getHaiLDeviceDetail(bean,haiLeDeviceDetailResp)

    val secondClassActivitiesResp = UiStateHolder<List<SecondClassActivity>>()
    suspend fun getSecondClassActivities(cookie: String, page: Int) = OthersRepository.getSecondClassActivities(cookie,page,secondClassActivitiesResp)

    val githubStarsData = UiStateHolder<Int>()
    suspend fun getStarNum() = GithubRepository.getStarNum(githubStarsData)

    val githubFolderResp = UiStateHolder<List<GithubFolderResponse>>()
    suspend fun getUpdateContents() = GithubRepository.getUpdateContents(githubFolderResp)

    val githubIssuesResp = UiStateHolder<List<GithubIssueResponse>>()
    suspend fun getIssues(page : Int) = GithubRepository.getIssues(page,githubIssuesResp)

    val githubBuildingMapsResp = UiStateHolder<List<GithubBuildingMapResponse>>()
    suspend fun getBuildingMaps() = GithubRepository.getBuildingMaps(githubBuildingMapsResp)

    val githubFloorXmlResp = UiStateHolder<FloorMap>()
    suspend fun getFloorXml(filename : String) = GithubRepository.getFloorXml(filename,githubFloorXmlResp)

    val workSearchResult = UiStateHolder<WorkSearchResponse>()
    suspend fun searchWorks(keyword: String?, page: Int = 1,type: Int,campus: CampusRegion) = OthersRepository.searchWorks(keyword,page,type,campus,workSearchResult)

    val supabaseTodayVisitResp = UiStateHolder<Int>()
    val supabaseUserCountResp = UiStateHolder<Int>()

    suspend fun getTodayVisit() = SupabaseRepository.getTodayVisit(supabaseTodayVisitResp)
    suspend fun getUserCount() = SupabaseRepository.getUserCount(supabaseUserCountResp)

    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val supabaseRegResp = MutableLiveData<String?>()
    fun supabaseReg(password: String) = SupabaseRepository.supabaseReg(password, supabaseRegResp)

    val supabaseLoginResp = UiStateHolder<SupabaseLoginResponse>()
    suspend fun supabaseLoginWithPassword(password : String) = SupabaseRepository.supabaseLoginWithPassword(password,supabaseLoginResp)
    suspend fun supabaseLoginWithRefreshToken(refreshToken : String) = SupabaseRepository.supabaseLoginWithRefreshToken(refreshToken,supabaseLoginResp)

    val supabaseDelResp = UiStateHolder<Boolean>()
    suspend fun supabaseDel(jwt : String,id : Int) = SupabaseRepository.supabaseDel(jwt,id,supabaseDelResp)

    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val supabaseAddResp = MutableLiveData<Pair<Boolean,String?>?>()
    fun supabaseAdd(jwt: String,event : SupabaseEventOutput) = SupabaseRepository.supabaseAdd(jwt,event, supabaseAddResp)

    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val supabaseAddCountResp = MutableLiveData<Boolean?>()
    fun supabaseAddCount(jwt: String,eventId : Int) = SupabaseRepository.supabaseAddCount(jwt,eventId, supabaseAddCountResp)

    // 默认 展示未过期日程&&符合自己班级的日程
    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val supabaseGetEventsResp = MutableLiveData<String?>()
    fun supabaseGetEvents() = SupabaseRepository.supabaseGetEvents(supabaseGetEventsResp)

    private val _eventForkCountCache = mutableStateMapOf<Int, String>()
    val eventForkCountCache: Map<Int, String> get() = _eventForkCountCache
    fun supabaseGetEventForkCount(jwt: String, eventId: Int) = SupabaseRepository.supabaseGetEventForkCount(jwt,eventId,_eventForkCountCache)

    val supabaseGetEventCountResp = UiStateHolder<String?>()
    suspend fun supabaseGetEventCount(jwt: String) = SupabaseRepository.supabaseGetEventCount(jwt,supabaseGetEventCountResp)

    val supabaseGetEventLatestResp = UiStateHolder<Boolean>()
    suspend fun supabaseGetEventLatest(jwt: String) = SupabaseRepository.supabaseGetEventLatest(jwt,supabaseGetEventLatestResp)

    // 定制 展示自己上传过的日程
    val supabaseGetMyEventsResp = UiStateHolder<List<SupabaseEventsInput>>()
    suspend fun supabaseGetMyEvents() = SupabaseRepository.supabaseGetMyEvents(supabaseGetMyEventsResp)

    val supabaseCheckResp = UiStateHolder<Boolean>()
    suspend fun supabaseCheckJwt(jwt: String) = SupabaseRepository.supabaseCheckJwt(jwt,supabaseCheckResp)

    val supabaseUpdateResp = UiStateHolder<Boolean>()
    suspend fun supabaseUpdateEvent(jwt: String, id: Int, body : Map<String,Any>) = SupabaseRepository.supabaseUpdateEvent(jwt,id,body,supabaseUpdateResp)

    val admissionTokenResp = UiStateHolder<AdmissionTokenResponse>()
    suspend fun getAdmissionToken() = AdmissionRepository.getAdmissionToken(admissionTokenResp)

    val admissionListResp = UiStateHolder<Pair<AdmissionType,Map<String, List<Admission>>>>()
    suspend fun getAdmissionList(type: AdmissionType) = AdmissionRepository.getAdmissionList(type,admissionListResp)

    val admissionDetailResp = UiStateHolder<AdmissionDetailBean>()
    suspend fun getAdmissionDetail(type : AdmissionType, bean : Admission, region: String) = AdmissionRepository.getAdmissionDetail(type,bean,region,admissionDetailResp,admissionTokenResp)

    val programList = UiStateHolder<List<GithubProgramSearchResponse>>()
    suspend fun getProgramList(campus : CampusRegion) = GithubRepository.getProgramList(campus,programList)

    fun getMyApi() = GithubRepository.getMyApi()

    val programSearchData = UiStateHolder<UniAppProgramData>()
    suspend fun getProgramListInfo(id : Int,campus : CampusRegion) = GithubRepository.getProgramListInfo(id,campus,programSearchData)

    fun downloadHoliday()  = GithubRepository.downloadHoliday()

    val postTransferResponse = UiStateHolder<String>()
    suspend fun postTransfer(cookie: String, batchId: String, id : String, phoneNumber : String) = JxglstuRepository.postTransfer(cookie,batchId,id,phoneNumber,studentId,postTransferResponse)

    val fromCookie = UiStateHolder<String>()
    suspend fun getFormCookie(cookie: String, batchId: String, id : String) = JxglstuRepository.getFormCookie(cookie,batchId,id,studentId,fromCookie)

    // 响应 为 302代表成功 否则为失败
    val cancelTransferResponse = UiStateHolder<Boolean>()
    suspend fun cancelTransfer(cookie: String, batchId: String, id : String) = JxglstuRepository.cancelTransfer(cookie,batchId,id,studentId,cancelTransferResponse)

    suspend fun postUser() = SupabaseRepository.postUser()

// 选课 ////////////////////////////////////////////////////////////////////////////////////////////////
    suspend fun verify(cookie: String) = JxglstuRepository.verify(cookie)

    val selectCourseData = UiStateHolder<List<JxglstuSelectCourseResponse>>()
    suspend fun getSelectCourse(cookie: String) = JxglstuRepository.getSelectCourse(cookie,studentId, bizTypeIdResponse, selectCourseData)

    val selectCourseInfoData = UiStateHolder<List<JxglstuSelectCourseDetailResponse>>()
    suspend fun getSelectCourseInfo(cookie: String, id : Int) = JxglstuRepository.getSelectCourseInfo(cookie,id,selectCourseInfoData)

    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val stdCountData = MutableLiveData<String?>()
    fun getSCount(cookie: String,id : Int) = JxglstuRepository.getSCount(cookie,id, stdCountData)

    val requestIdData = UiStateHolder<String>()
    suspend fun getRequestID(cookie: String, lessonId : Int, courseId : Int, type : String) = JxglstuRepository.getRequestID(cookie,lessonId,courseId,type,studentId,requestIdData)

    val selectedData = UiStateHolder<List<JxglstuSelectCourseDetailResponse>>()
    suspend fun getSelectedCourse(cookie: String, courseId : Int) = JxglstuRepository.getSelectedCourse(cookie,courseId,studentId,selectedData)

    val selectResultData = UiStateHolder<Pair<Boolean, String>>()
    suspend fun postSelect(cookie: String,requestId : String) = JxglstuRepository.postSelect(cookie,requestId,studentId,selectResultData)

    suspend fun checkLibraryNetwork() = LibraryRepository.checkLibraryNetwork()
// 转专业 ////////////////////////////////////////////////////////////////////////////////////////////////
    val transferData = UiStateHolder<JxglstuTransferMajorResponse>()
    suspend fun getTransfer(cookie: String,batchId: String) = JxglstuRepository.getTransfer(cookie,batchId,studentId,transferData)

    val transferListData = UiStateHolder<List<JxglstuTransferMajorDetail>>()
    suspend fun getTransferList(cookie: String) = JxglstuRepository.getTransferList(cookie,studentId,transferListData)

    val myApplyData = UiStateHolder<JxglstuTransferMajorMyApplyResponse>()
    suspend fun getMyApply(cookie: String,batchId: String) = JxglstuRepository.getMyApply(cookie,batchId,studentId,myApplyData)

    val myApplyInfoData = UiStateHolder<MyApplyInfoBean>()
    suspend fun getMyApplyInfo(cookie: String, listId: Int) = JxglstuRepository.getMyApplyInfo(cookie,listId, studentId,myApplyInfoData)
// 新闻 ////////////////////////////////////////////////////////////////////////////////////////////////
    val newsResult = UiStateHolder<List<News>>()
    suspend fun searchNews(title : String,page: Int = 1) = NewsRepository.searchNews(title,page,newsResult)

    val newsXuanChengResult = UiStateHolder<List<News>>()
    fun searchXuanChengNews(title : String, page: Int = 1) = NewsRepository.searchXuanChengNews(title,page)
    suspend fun getXuanChengNews(page: Int) = NewsRepository.getXuanChengNews(page,newsXuanChengResult)

    val academicResp = UiStateHolder<AcademicNewsList>()
    suspend fun getAcademicNews(type: AcademicNewsType, page: Int = 1, totalPage : Int? = null) = NewsRepository.getAcademic(type,totalPage,page,academicResp)

    val academicXCResp = UiStateHolder<List<News>>()
    suspend fun getAcademicXCNews(type: AcademicNewsXuanChengType, page: Int = 1) = NewsRepository.getAcademicXC(type,page,academicXCResp)
// 核心业务 ////////////////////////////////////////////////////////////////////////////////////////////////
    suspend fun gotoCommunity(cookie : String) = CasLoginRepository.gotoCommunity(cookie)
    suspend fun gotoZhiJian(cookie : String) = CasLoginRepository.gotoZhiJian(cookie)
    suspend fun gotoSecondClass(cookie : String) = CasLoginRepository.gotoSecondClass(cookie)
    suspend fun gotoLibrary(cookie : String) = CasLoginRepository.gotoLibrary(cookie)
    suspend fun goToStu(cookie : String) = CasLoginRepository.goToStu(cookie)
    suspend fun goToPe(cookie : String) = CasLoginRepository.goToPe(cookie)

    val checkStuLoginResp = UiStateHolder<Boolean>()
    suspend fun checkStuLogin(cookie : String) = OthersRepository.checkStuLogin(cookie,checkStuLoginResp)

    val libraryStatusResp = UiStateHolder<LibraryStatusDto>()
    suspend fun getLibraryStatus(token : String) = LibraryRepository.getStatus(token,libraryStatusResp)

    val checkLibraryLoginResp = UiStateHolder<Boolean>()
    suspend fun checkLibraryLogin(token : String) = LibraryRepository.checkLibraryLogin(token,checkLibraryLoginResp)

    val libraryBorrowedResp = UiStateHolder<List<LibraryBorrowRecord>>()
    suspend fun getBorrowed(token : String,page : Int,status : BorrowedStatus? = null,pageSize : Int = Constant.DEFAULT_PAGE_SIZE) = LibraryRepository.getBorrowed(token,page,status,pageSize,libraryBorrowedResp)

    val librarySearchResp = UiStateHolder<List<LibrarySearchRow>>()
    suspend fun searchLibrary(keyword : String,page : Int) = LibraryRepository.search(page,keyword,librarySearchResp)

    val loginCommunityData = UiStateHolder<String>()
    suspend fun loginCommunity(ticket : String) = CommunityRepository.loginCommunity(ticket,loginCommunityData)

    val zhiJianCourseResp = UiStateHolder<List<ZhiJianCourseTableDto>>()
    suspend fun getZhiJianCourses(studentId : String, mondayDate : String, token : String) = OthersRepository.getZhiJianCourses(studentId,mondayDate,token,zhiJianCourseResp)

    val zhiJianCheckLoginResp = UiStateHolder<Boolean>()
    suspend fun zhiJianCheckLogin(token : String) = OthersRepository.zhiJianCheckLogin(token,zhiJianCheckLoginResp)

    val jxglstuGradeData = UiStateHolder<List<JxglstuTermGrade>>()
    suspend fun getGradeFromJxglstu(cookie: String, semester: Int?) = JxglstuRepository.getGradeFromJxglstu(cookie,semester,studentId,jxglstuGradeData)

    fun jxglstuLogin(cookie : String) = JxglstuRepository.jxglstuLogin(cookie)

    val lessonIds = UiStateHolder<JxglstuTermLessonResponse>()
    suspend fun getLessonIds(cookie : String,studentId : Int,bizTypeId : Int) = JxglstuRepository.getLessonIds(cookie,studentId,bizTypeId,lessonIds)

    val datumData = UiStateHolder<String>()
    suspend fun getDatum(cookie : String,lessonIdList : List<Int>) = JxglstuRepository.getDatum(cookie,lessonIdList,studentId,datumData)

    suspend fun getInfo(cookie : String) = JxglstuRepository.getInfo(cookie,studentId)

    val jxglstuPasswordResp = UiStateHolder<String>()
    suspend fun getAccount(cookie : String) = JxglstuRepository.getAccount(cookie,jxglstuPasswordResp)

    val lessonTimesResponse = UiStateHolder<JxglstuCourseTimeResult>()
    suspend fun getLessonTimes(cookie: String,timeCampusId : Int) = JxglstuRepository.getLessonTimes(cookie,timeCampusId,lessonTimesResponse)

    val programData = UiStateHolder<JxglstuProgramResponse>()
    suspend fun getProgram(cookie: String) = JxglstuRepository.getProgram(cookie,studentId,programData)

    val programCompletionData = UiStateHolder<JxglstuProgramSimpleCompletionResponse>()
    suspend fun getProgramCompletion(cookie: String) = JxglstuRepository.getProgramCompletion(cookie,programCompletionData)

    val programPerformanceData = UiStateHolder<JxglstuProgramCompetitionResponse>()
    suspend fun getProgramPerformance(cookie: String) = JxglstuRepository.getProgramPerformance(cookie,studentId, programPerformanceData)

    val teacherSearchData = UiStateHolder<TeacherResponse>()
    suspend fun searchTeacher(name: String = EMPTY_STRING, direction: String = EMPTY_STRING) = OthersRepository.searchTeacher(name = name,direction = direction,teacherSearchData)

    val courseSearchResponse = UiStateHolder<List<JxglstuLesson>>()
    suspend fun searchCourse(cookie: String, className : String?, courseName : String?, semester : Int, courseId : String?) = JxglstuRepository.searchCourse(cookie,className,courseName,semester,courseId,studentId,courseSearchResponse)

    val surveyListData = UiStateHolder<List<JxglstuSurveyLesson>>()
    suspend fun getSurveyList(cookie: String, semester : Int) = JxglstuRepository.getSurveyList(cookie,semester,studentId, surveyListData)

    val surveyData = UiStateHolder<JxglstuSurveyQuestionsResponse>()
    suspend fun getSurvey(cookie: String, id : String) = JxglstuRepository.getSurvey(cookie,id,surveyData)

    val surveyToken = UiStateHolder<String>()
    suspend fun getSurveyToken(cookie: String, id : String) = JxglstuRepository.getSurveyToken(cookie,id, studentId,surveyToken)

    suspend fun postSurvey(cookie : String,json: JsonObject) : Int = JxglstuRepository.postSurvey(cookie,json)

    suspend fun getPhoto(cookie : String) = JxglstuRepository.getPhoto(cookie,studentId)

    val courseBookResponse = UiStateHolder<Pair<Int,Map<Long,JxglstuTextbook>>>()
    suspend fun getCourseBook(cookie: String,semester: Int) = JxglstuRepository.getCourseBook(cookie,semester,studentId,bizTypeIdResponse, courseBookResponse)

    suspend fun goToOne(cookie : String) = CasLoginRepository.goToOne(cookie)
    suspend fun goToHuiXin(cookie : String) = CasLoginRepository.goToHuiXin(cookie)

    val huiXinBillResult = UiStateHolder<HuiXinBill>()
    suspend fun getCardBill(
        auth : String,
        page : Int,
        size : Int = Constant.DEFAULT_PAGE_SIZE
    ) = HuiXinRepository.getCardBill(auth,page,size,huiXinBillResult)

    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val huiXinCardInfoResponse = MutableLiveData<String?>()
    fun getHuiXinCardInfo(auth : String) = HuiXinRepository.getHuiXinCardInfo(auth, huiXinCardInfoResponse)

    val huiXinCheckLoginResp = UiStateHolder<Boolean>()
    suspend fun checkHuiXinLogin(auth : String)= HuiXinRepository.checkHuiXinLogin(auth,huiXinCheckLoginResp)

    val checkPeLoginResp = UiStateHolder<Boolean>()
    suspend fun checkPeLogin(cookie : String) = OthersRepository.checkPeLogin(cookie,checkPeLoginResp)

    val checkSecondClassLoginResp = UiStateHolder<Boolean>()
    suspend fun checkSecondClassLogin(cookie : String) = OthersRepository.checkSecondClassLogin(cookie,checkSecondClassLoginResp)
    val huiXinLoginResp = UiStateHolder<String>()
    suspend fun huiXinSingleLogin(studentId : String,password: String) = HuiXinRepository.huiXinSingleLogin(studentId,password,huiXinLoginResp)
    suspend fun huiXinSingleLoginV2(studentId : String,password: String) = HuiXinRepository.huiXinSingleLoginV2(studentId,password,huiXinLoginResp)

    val huiXinSecureCodeResp = UiStateHolder<HuiXinSecureCode>()
    suspend fun getHuiXinSecureCode() = HuiXinRepository.getSecureCode(huiXinSecureCodeResp)

    val cardPredictedResponse = UiStateHolder<TotalResult>()
    suspend fun getCardPredicted(auth: String) = HuiXinRepository.getCardPredicted(auth,huiXinBillResult,cardPredictedResponse)

    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val infoValue = MutableLiveData<String?>()
    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val electricData = MutableLiveData<String?>()
    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val showerData = MutableLiveData<String?>()
    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val hefeiElectric = MutableLiveData<String?>()
    fun getFee(auth: String, type : HuiXinFeeType, room : String? = null, phoneNumber : String? = null, building : String? = null) = HuiXinRepository.getFee(auth,type,room,phoneNumber, building,hefeiElectric,infoValue, electricData, showerData)

    @Deprecated("LiveData已不再作为本项目主力，请使用UiStateHolder")
    val guaGuaUserInfo = MutableLiveData<String?>()
    fun getGuaGuaUserInfo() = GuaGuaRepository.getGuaGuaUserInfo(guaGuaUserInfo)

    val orderIdData = UiStateHolder<String>()
    suspend fun payStep1(auth: String,json: String,pay : Float,type: HuiXinFeeType) = HuiXinRepository.payStep1(auth,json,pay,type,orderIdData)

    val uuIdData = UiStateHolder<Map<String, String>>()
    suspend fun payStep2(auth: String,orderId : String,type : HuiXinFeeType) = HuiXinRepository.payStep2(auth,orderId,type,uuIdData)

    val payResultData = UiStateHolder<String>()
    suspend fun payStep3(auth: String,orderId : String,password : String,uuid : String,type: HuiXinFeeType) = HuiXinRepository.payStep3(auth,orderId,password,uuid,type,payResultData)

    val changeLimitResponse = UiStateHolder<String>()
    suspend fun changeLimit(auth: String,json: JsonObject) = HuiXinRepository.changeLimit(auth,json,changeLimitResponse)

    val huiXinRangeResult = UiStateHolder<Float>()
    suspend fun searchDate(auth : String, timeFrom : String, timeTo : String) = HuiXinRepository.searchDate(auth,timeFrom,timeTo,huiXinRangeResult)

    val huiXinSearchBillsResult = UiStateHolder<HuiXinBill>()
    suspend fun searchBills(auth : String, info: String,page : Int) = HuiXinRepository.searchBills(auth,info,page,huiXinSearchBillsResult)

    val huiXinMonthBillResult = UiStateHolder<List<HuiXinMonthBill>>()
    suspend fun getMonthBills(auth : String, dateStr: String) = HuiXinRepository.getMonthBills(auth,dateStr,huiXinMonthBillResult)

    fun loginOne(code : String) = OneRepository.loginOne(code)

    val checkOneLoginResp = UiStateHolder<Boolean>()
    suspend fun checkOneLogin(token : String) = OneRepository.checkOneLogin(token,checkOneLoginResp)

    val buildingsResponse = UiStateHolder<Pair<Campus,List<OneBuilding>>>()
    suspend fun getBuildings(campus : Campus, token : String)  = OneRepository.getBuildings(campus,token,buildingsResponse)

    val classroomResponse = UiStateHolder<List<OneClassroomRecord>>()
    suspend fun getClassroomInfo(code : String,token : String)  = OneRepository.getClassroomInfo(code,token,classroomResponse)

    val mailData = UiStateHolder<OneSchoolEmailResponse>()
    suspend fun getMailURL(token : String)  = OneRepository.getMailURL(token,mailData)

    val hefeiRoomsResp = UiStateHolder<List<HuiXinHefeiBuilding>>()
    suspend fun getHefeiRooms(auth : String,building : String) = HuiXinRepository.getHefeiRooms(auth,building,hefeiRoomsResp)

    val hefeiBuildingsResp = UiStateHolder<List<HuiXinHefeiBuilding>>()
    suspend fun getHefeiBuildings(auth : String) = HuiXinRepository.getHefeiRooms(auth,null,hefeiBuildingsResp)

    val payFeeResponse = UiStateHolder<OneFeeData>()
    suspend fun getPay() = OneRepository.getPay(payFeeResponse)

    val dormitoryResult = UiStateHolder<List<OldDormitoryXuanCheng>>()
    suspend fun searchDormitoryXuanCheng(code : String) = OthersRepository.searchDormitoryXuanCheng(code,dormitoryResult)

    val failRateData = UiStateHolder<Pair<String?,List<CommunityFailRateRecord>>>()
    suspend fun searchFailRate(token : String, name: String, page : Int, code : String?) = CommunityRepository.searchFailRate(token,name,page,code,failRateData)

    val checkCommunityResponse = UiStateHolder<Boolean>()
    suspend fun checkCommunityLogin(token: String) = CommunityRepository.checkCommunityLogin(token,checkCommunityResponse)

    val examResponse = UiStateHolder<List<JxglstuExam>>()
    suspend fun getExamJXGLSTU(cookie: String) = JxglstuRepository.getExam(cookie,studentId,examResponse)

    val gradeFromCommunityResponse = UiStateHolder<CommunityGrade>()
    suspend fun getGrade(token: String, year : String, term : String) = CommunityRepository.getGrade(token,year,term,gradeFromCommunityResponse)

    val allSemestersRankingsFromCommunityResponse = UiStateHolder<Map<Int, CommunityGrade>>()
    suspend fun getAllSemestersRankings(token: String, semesters: List<Int>) =
        CommunityRepository.getAllSemestersRankings(
            token,
            semesters,
            allSemestersRankingsFromCommunityResponse
        )

    val avgData = UiStateHolder<CommunityGradeAverage>()
    suspend fun getAvgGrade(token: String) = CommunityRepository.getAvgGrade(token,avgData)

    val allAvgData = UiStateHolder<List<CommunityGradeAll>>()
    suspend fun getAllAvgGrade(token: String) = CommunityRepository.getAllAvgGrade(token,allAvgData)

    val libraryData = UiStateHolder<List<CommunityLibraryRecord>>()
    suspend fun searchBooks(token: String, name: String, page: Int) = CommunityRepository.searchBooks(token,name,page,libraryData)

    val bookPositionData = UiStateHolder<List<CommunityBookPosition>>()
    suspend fun getBookPosition(token: String,callNo: String) = CommunityRepository.getBookPosition(token,callNo,bookPositionData)

    fun getCoursesFromCommunity(token : String, studentId: String? = null) = CommunityRepository.getCoursesFromCommunity(token,studentId)

    fun openFriend(token : String) = CommunityRepository.openFriend(token)

    val dormitoryFromCommunityResp = UiStateHolder<CommunityDormitory>()
    suspend fun getDormitory(token : String) = CommunityRepository.getDormitory(token,dormitoryFromCommunityResp)

    val dormitoryInfoFromCommunityResp = UiStateHolder<List<CommunityDormitoryUser>>()
    suspend fun getDormitoryInfo(token : String) = CommunityRepository.getDormitoryInfo(token,dormitoryFromCommunityResp,dormitoryInfoFromCommunityResp)

    val addFriendApplyResponse = UiStateHolder<String>()
    suspend fun addFriendApply(token : String, username : String) = CommunityRepository.addFriendApply(token,username,addFriendApplyResponse)

    val applyFriendsResponse = UiStateHolder<List<CommunityApplyingFriendRecord?>>()
    suspend fun getApplying(token : String) = CommunityRepository.getApplying(token,applyFriendsResponse)

    val mapsResponse = UiStateHolder<List<CommunitySchoolMap>>()
    suspend fun getMaps(token : String) = CommunityRepository.getMaps(token,mapsResponse)

    val officeHallSearchResponse = UiStateHolder<List<OfficeHallSearchRecord>>()
    suspend fun officeHallSearch(text : String, page : Int) = OthersRepository.officeHallSearch(text,page,officeHallSearchResponse)

    val stuAppsResponse = UiStateHolder<List<CommunityStuAppDetail>>()
    suspend fun getStuApps(token : String) = CommunityRepository.getStuApps(token,stuAppsResponse)

    val busResponse = UiStateHolder<List<CommunityBus>>()
    suspend fun getBus(token : String) = CommunityRepository.getBus(token,busResponse)

    val busResponseV2 = UiStateHolder<Map<String,List<Bus>>>()
    suspend fun getBusV2() = OthersRepository.getBus(busResponseV2)

    val booksChipData = UiStateHolder<List<CommunityBorrowRecord>>()
    suspend fun communityBooks(token : String, type : CommunityLibraryContent, page : Int = 1) = CommunityRepository.communityBooks(token,type,page,booksChipData)

    val todayFormCommunityResponse = UiStateHolder<CommunityToday>()
    suspend fun getToday(token : String) = CommunityRepository.getToday(token,todayFormCommunityResponse)

    fun getFriends(token : String) = CommunityRepository.getFriends(token)

    fun checkApplying(token : String, id : String, isOk : Boolean) = CommunityRepository.checkApplying(token,id,isOk)

    val weatherWarningData = UiStateHolder<QWeatherWarnResponse>()
    suspend fun getWeatherWarn(campus: CampusRegion) = QWeatherRepository.getWeatherWarn(campus,weatherWarningData)
    val qWeatherResult = UiStateHolder<QWeatherNowResponse>()
    suspend fun getWeather(campus: CampusRegion) = QWeatherRepository.getWeather(campus,qWeatherResult)

    val loginSchoolNetResponse = UiStateHolder<Boolean>()
    suspend fun loginSchoolNet(campus: CampusRegion = getCampusRegion()) = SchoolNetRepository.loginSchoolNet(campus,loginSchoolNetResponse)
    suspend fun logoutSchoolNet(campus: CampusRegion = getCampusRegion()) = SchoolNetRepository.logoutSchoolNet(campus,loginSchoolNetResponse)

    val infoWebValue = UiStateHolder<SchoolNetInfo>()
    suspend fun getWebInfo() = SchoolNetRepository.getWebInfo(infoWebValue)
    suspend fun getWebInfo2() = SchoolNetRepository.getWebInfo2(infoWebValue)

    val schoolNetMonthPayResp = UiStateHolder<SchoolNetMonthPayResult>()
    suspend fun loginAndGetSchoolNetMonthPay(year: Int) = SchoolNetSelfRepository.loginAndGetMonthPay(year, schoolNetMonthPayResp)
    suspend fun getSchoolNetMonthPayAfterLogin(year: Int) = SchoolNetSelfRepository.getMonthPayAfterLogin(year, schoolNetMonthPayResp)

    val schoolNetSemesterUsageResp = UiStateHolder<SchoolNetSemesterUsageResult>()
    suspend fun loginAndGetSchoolNetSemesterUsage(semester: Int) = SchoolNetSelfRepository.loginAndGetSemesterUsage(semester, schoolNetSemesterUsageResp)
    suspend fun loginAndGetSchoolNetAllSemestersUsage(allSemesters: List<Int>) = SchoolNetSelfRepository.loginAndGetAllSemestersUsage(allSemesters, schoolNetSemesterUsageResp)

    val huiXinSchoolNetInfoResp = UiStateHolder<SchoolNetInfo>()
    suspend fun getHuiXinSchoolNetInfo(auth: String) =
        HuiXinRepository.getSchoolNetInfo(auth, huiXinSchoolNetInfoResp)

    val giteeUpdatesResp = UiStateHolder<GiteeReleaseResponse>()
    suspend fun getUpdate() = GithubRepository.getUpdate(giteeUpdatesResp)

    val classmatesResp = UiStateHolder<List<UniAppClassmate>>()
    suspend fun getClassmates(lessonId : String,token : String) = UniAppRepository.getClassmates(lessonId,token,classmatesResp)

    val uniAppGradesResp = UiStateHolder<Map<String, List<UniAppGrade>>>()
    suspend fun getUniAppGrades(token : String) = UniAppRepository.getGrades(token,uniAppGradesResp)

    val searchProgramsResp = UiStateHolder<List<UniAppProgramSearchData>>()
    suspend fun searchPrograms(token : String, page : Int , keyword : String) = UniAppRepository.searchPrograms(token,page,keyword,searchProgramsResp)

    val uniAppMyProgramsResp = UiStateHolder<List<UniAppProgramSearchData>>()
    suspend fun getMyProgramsByUniApp(token : String) = UniAppRepository.getMyPrograms(token,uniAppMyProgramsResp)

    val departmentsResp = UiStateHolder<List<Department>>()
    suspend fun getDepartments() = OthersRepository.getDepartments(departmentsResp)

    val getProgramByIdResp = UiStateHolder<UniAppProgramData>()
    suspend fun getProgramById(id : Int, token: String) = UniAppRepository.getProgramById(id,token,getProgramByIdResp)

    val dormitoryScoreResp = UiStateHolder<List<CommunityDormitoryScore>>()
    suspend fun getDormitoryScore(token : String, week : Int? = null, semester : String? = null) = CommunityRepository.getDormitoryScore(token,week,semester,dormitoryScoreResp)

    val allDormitoryScoresResp = UiStateHolder<DormitoryWeeklyScoresDto>()
    suspend fun getAllDormitoryScores(token : String, semester : String, semesterInt : Int) = CommunityRepository.getAllDormitoryScores(token,semester,semesterInt,allDormitoryScoresResp)

    val uniAppBuildingsResp = UiStateHolder<List<UniAppBuilding>>()
    suspend fun getBuildings(token : String) = UniAppRepository.getBuildings(token,uniAppBuildingsResp)

    val uniAppEmptyClassroomsResp = UiStateHolder<List<UniAppEmptyClassroom>>()
    suspend fun getEmptyClassrooms(page : Int, date : String, campus: Campus?, buildings : List<Int>?, floors : List<Int>?, token : String) = UniAppRepository.getEmptyClassrooms(page,date,campus,buildings,floors,token,uniAppEmptyClassroomsResp)

    val uniAppSearchClassroomsResp = UiStateHolder<List<UniAppClassroomSearchResult>>()
    suspend fun searchClassrooms(input : String, token : String, page : Int) = UniAppRepository.searchClassrooms(input,token,page,uniAppSearchClassroomsResp)

    val uniAppClassroomLessonsResp = UiStateHolder<List<UniAppClassroomCourse>>()
    suspend fun getClassroomLessons(semester: Int, roomId : Int, token : String) = UniAppRepository.getClassroomLessons(semester,roomId,token,uniAppClassroomLessonsResp)

    val xwxSchoolListResp = UiStateHolder<List<XiaoWuXingSchool>>()
    suspend fun getXwxSchoolList() = XiaoWuXingRepository.getSchoolList(xwxSchoolListResp)

    val xwxLoginResp = UiStateHolder<Boolean>()
    suspend fun loginXwx(schoolCode : Long, username : String, password : String) = XiaoWuXingRepository.login(schoolCode,username,password,xwxLoginResp)

    val xwxFunctionsResp = UiStateHolder<List<XiaoWuXingFunction>>()
    suspend fun getXwxFunctions(schoolCode : Long, username : String, token : String) = XiaoWuXingRepository.getFunctions(schoolCode,username,token,xwxFunctionsResp)

    val xwxDocPreviewResp = UiStateHolder<Bitmap>()
    suspend fun getXwxDocPreview(schoolCode : Long, username : String, filePropertyType : Int, fileProperty : String, token : String) = XiaoWuXingRepository.getDocPreview(schoolCode, username, filePropertyType, fileProperty, token, xwxDocPreviewResp)

    var loginGuaGuaResp = UiStateHolder<GuaGuaLoginResponse>()
    suspend fun loginGuaGua(phoneNumber : String, password : String) = GuaGuaRepository.guaGuaLogin(phoneNumber,password,loginGuaGuaResp)

    val startGuaGuaShowerResp = UiStateHolder<String>()
    suspend fun startGuaGuaShower(phoneNumber: String, macLocation : String, loginCode : String) = GuaGuaRepository.guaGuaStartShower(phoneNumber,macLocation,loginCode,startGuaGuaShowerResp)

    var guaGuaBillsResp = UiStateHolder<GuaGuaBillResponse>()
    suspend fun getGuaGuaBills() = GuaGuaRepository.guaGuaGetBills(guaGuaBillsResp)

    var useCodeResp = UiStateHolder<String>()
    suspend fun getGuaGuaUseCode() = GuaGuaRepository.guaGuaGetUseCode(useCodeResp)

    var resetCodeResp = UiStateHolder<String>()
    suspend fun resetGuaGuaUseCode(newCode : String) = GuaGuaRepository.guaGuaReSetUseCode(newCode,resetCodeResp)

    val jxglstuSelectedCourseConfirmationResp = UiStateHolder<Map<JxglstuSelectedCourseConfirmationType, List<JxglstuSelectedCourseConfirmation>>>()
    suspend fun getSelectCourseConfirmation(cookie : String) = JxglstuRepository.getSelectCourseConfirmation(cookie,studentId,jxglstuSelectedCourseConfirmationResp)

    val aiChatResp = UiStateHolder<List<AiChatChoice>>()
    suspend fun chatWithAi(apiKey : String,msgs : List<AiChatMsg>,model : DeepSeekModel = DeepSeekModel.FLASH) = DeepSeekRepository.chat(apiKey,msgs,model,aiChatResp)

    val communitySeatsAppointmentResp = UiStateHolder<List<CommunitySeatsAppointment>>()
    suspend fun getCommunitySeatsAppointment(token: String,page: Int) = CommunityRepository.getAppointmentSeats(token,page,communitySeatsAppointmentResp)

    val communityPlacesAppointmentResp = UiStateHolder<List<CommunityPlacesAppointment>>()
    suspend fun getCommunityPlacesAppointment(token: String,date : String,page: Int) = CommunityRepository.getAppointmentPlaces(token,date,page,communityPlacesAppointmentResp)
}
