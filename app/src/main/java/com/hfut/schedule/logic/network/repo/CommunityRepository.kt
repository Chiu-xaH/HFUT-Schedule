package com.hfut.schedule.logic.network.repo


import com.hfut.schedule.application.MyApplication
import com.hfut.schedule.network.api.model.request.community.CommunityLibraryContent
import com.hfut.schedule.network.api.model.response.json.community.CommunityApplyFriendResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityApplyingFriendRecord
import com.hfut.schedule.network.api.model.response.json.community.CommunityApplyingFriendResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityGradeAverage
import com.hfut.schedule.network.api.model.response.json.community.CommunityBookPosition
import com.hfut.schedule.network.api.model.response.json.community.CommunityBookPositionResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityBorrowRecord
import com.hfut.schedule.network.api.model.response.json.community.CommunityBorrowResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityBus
import com.hfut.schedule.network.api.model.response.json.community.CommunityBusResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityDormitory
import com.hfut.schedule.network.api.model.response.json.community.CommunityDormitoryInfoResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityDormitoryResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityDormitoryScore
import com.hfut.schedule.network.api.model.response.json.community.CommunityDormitoryScoreResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityDormitoryUser
import com.hfut.schedule.network.api.model.response.json.community.DormitoryWeeklyScoresDto
import com.hfut.schedule.network.api.model.response.json.community.WeekScore
import com.hfut.schedule.network.api.model.response.json.community.CommunityFailRateRecord
import com.hfut.schedule.network.api.model.response.json.community.CommunityFailRateResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityGradeAllResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityGradeAll
import com.hfut.schedule.network.api.model.response.json.community.CommunityGradeAverageResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityGradeResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityGrade
import com.hfut.schedule.network.api.model.response.json.community.CommunityLibraryRecord
import com.hfut.schedule.network.api.model.response.json.community.CommunityLibraryResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityLoginResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunitySchoolMap
import com.hfut.schedule.network.api.model.response.json.community.CommunitySchoolMapResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityStuAppDetail
import com.hfut.schedule.network.api.model.response.json.community.CommunityStuAppResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityTodayResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunityToday
import com.hfut.schedule.logic.util.network.launchRequestState
import com.hfut.schedule.logic.util.parse.SemesterParser
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.logic.state.UiStateHolder
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.network.api.impl.CommunityServiceCreator
import com.xah.common.logic.util.LogUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.hfut.schedule.network.api.inf.CommunityService
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.network.api.model.response.json.community.CommunityPlacesAppointment
import com.hfut.schedule.network.api.model.response.json.community.CommunityPlacesAppointmentResponse
import com.hfut.schedule.network.api.model.response.json.community.CommunitySeatsAppointment
import com.hfut.schedule.network.api.model.response.json.community.CommunitySeatsAppointmentResponse
import com.hfut.schedule.network.api.repo.CommunityRepositoryInf
import com.hfut.schedule.network.core.GsonInstance
import com.hfut.schedule.network.core.StatusCode
import com.hfut.schedule.ui.component.network.onListenStateHolderForNetwork
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

object CommunityRepository : CommunityRepositoryInf {
    private val community = CommunityServiceCreator.create(CommunityService::class.java)
    private var allSemestersRankingsToken: String? = null

    private const val SUCCESS_TAG = "操作成功"

    override suspend fun loginCommunity(ticket : String, holder : UiStateHolder<String>) = launchRequestState(
        holder = holder,
        request = { community.login(ticket) },
        transformSuccess = { _, json -> parseCommunity(json) }
    )
    @JvmStatic
    private fun parseCommunity(json : String) : String = try {
        if (json.contains(StatusCode.OK.code.toString())) {
            val token = GsonInstance.fromJson(json, CommunityLoginResponse::class.java).result.token!!
            SharedPrefs.saveString("TOKEN", token)
            showToast("智慧社区登陆成功")
            token
        } else {
            showToast("智慧社区登陆失败")
            throw Exception(json)
        }
    } catch (e : Exception) {
        showToast("智慧社区登陆失败")
        throw e
    }

    override suspend fun searchFailRate(token : String, name: String, page : Int, code : String?, holder : UiStateHolder<Pair<String?,List<CommunityFailRateRecord>>>) =
        launchRequestState(
            holder = holder,
            request = {
                community.getFailRate(
                    token,
                    name,
                    page,
                )
            },
            transformSuccess = { _, json -> Pair(code,parseFailRate(json)) }
        )
    @JvmStatic
    private fun parseFailRate(json : String) : List<CommunityFailRateRecord> = try {
        if(json.contains(SUCCESS_TAG)) {
            GsonInstance.fromJson(json, CommunityFailRateResponse::class.java).result.records.map {
                it.copy(
                    courseName = it.courseName.trim(),
                )
            }
        } else
            throw Exception(json)
    } catch (e : Exception) { throw e }

    override suspend fun checkCommunityLogin(token: String, holder : UiStateHolder<Boolean>) =
        launchRequestState(
            holder = holder,
            request = { community.getExam(token) },
            transformSuccess = { _, _ -> true }
        )

    override suspend fun getGrade(token: String, year : String, term : String, holder : UiStateHolder<CommunityGrade>) =
        launchRequestState(
            holder = holder,
            request = { community.getGrade(token, year, term) },
            transformSuccess = { _, json -> parseGradeFromCommunity(json) }
        )

    // 仅用于智慧社区独有的班级、专业排名，成绩主体仍由教务数据源提供。
    override suspend fun getAllSemestersRankings(
        token: String,
        semesters: List<Int>,
        holder: UiStateHolder<Map<Int, CommunityGrade>>
    ) {
        try {
            val requestedSemesters = semesters.toSet()
            val currentState = holder.state.value
            if (
                token == allSemestersRankingsToken &&
                currentState is NetworkUiState.Success &&
                currentState.data.keys.containsAll(requestedSemesters)
            ) {
                return
            }

            allSemestersRankingsToken = token
            holder.setLoading()
            val result = buildMap {
                semesters.distinct().forEach { semester ->
                    val (year, term) = SemesterParser.parseSemesterForCommunity(semester)
                        ?: return@forEach
                    val gradeHolder = UiStateHolder<CommunityGrade>()
                    getGrade(token, year, term, gradeHolder)
                    currentCoroutineContext().ensureActive()
                    val grade = (gradeHolder.state.value as? NetworkUiState.Success)?.data
                        ?: return@forEach
                    put(semester, grade)
                }
            }
            currentCoroutineContext().ensureActive()
            if (result.isEmpty()) {
                holder.emitError(IllegalStateException("智慧社区各学期排名请求失败"), null)
            } else {
                holder.emitData(result)
            }
        } catch(e : Exception) {
            holder.emitError(e)
        }
    }

    @JvmStatic
    private fun parseGradeFromCommunity(json : String) : CommunityGrade = try {
        if(json.contains("success"))
            GsonInstance.fromJson(json, CommunityGradeResponse::class.java).result
        else
            throw Exception(json)
    } catch (e : Exception) { throw e }

    override suspend fun getAvgGrade(token: String, holder : UiStateHolder<CommunityGradeAverage>) = launchRequestState(
        holder = holder,
        request = { community.getAvgGrade(token) },
        transformSuccess = { _, json -> parseAvgGradeFromCommunity(json) }
    )
    @JvmStatic
    private fun parseAvgGradeFromCommunity(result : String) : CommunityGradeAverage = try {
        if(result.contains("success"))
            GsonInstance.fromJson(result, CommunityGradeAverageResponse::class.java).result
        else
            throw Exception(result)
    } catch (e : Exception) { throw e }

    override suspend fun getAllAvgGrade(token: String, holder : UiStateHolder<List<CommunityGradeAll>>) =
        launchRequestState(
            holder = holder,
            request = { community.getAllAvgGrade(token) },
            transformSuccess = { _, json -> parseAllAvgGradeFromCommunity(json) }
        )
    @JvmStatic
    private fun parseAllAvgGradeFromCommunity(result : String) : List<CommunityGradeAll> = try {
        if(result.contains("success"))
            GsonInstance.fromJson(result, CommunityGradeAllResponse::class.java).result
        else
            throw Exception(result)
    } catch (e : Exception) { throw e }

    override suspend fun searchBooks(token: String, name: String, page: Int, holder : UiStateHolder<List<CommunityLibraryRecord>>) =
        launchRequestState(
            holder = holder,
            request = {
                community.searchBooks(
                    token,
                    name,
                    page
                )
            },
            transformSuccess = { _, json -> parseSearchBooks(json) }
        )
    @JvmStatic
    private fun parseSearchBooks(json : String) : List<CommunityLibraryRecord> = try {
        if(json.contains(SUCCESS_TAG))
            GsonInstance.fromJson(json, CommunityLibraryResponse::class.java).result.records
        else
            throw Exception(json)
    } catch (e : Exception) { throw e }

    override suspend fun getBookPosition(token: String, callNo: String, holder : UiStateHolder<List<CommunityBookPosition>>) =
        launchRequestState(
            holder = holder,
            request = { community.getBookPosition(token, callNo) },
            transformSuccess = { _, json -> parseBookPosition(json) }
        )
    @JvmStatic
    private fun parseBookPosition(json : String) : List<CommunityBookPosition> = try {
        if(json.contains("成功"))
            GsonInstance.fromJson(json, CommunityBookPositionResponse::class.java).result
        else
            throw Exception(json)
    } catch (e : Exception) { throw e }

    override fun getCoursesFromCommunity(token : String, studentId: String?) {
        val call = token.let { community.getCourse(it,studentId) }
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if(studentId == null)
                    SharedPrefs.saveString("Course", response.body()?.string())
                else
                    SharedPrefs.saveString("Course${studentId}", response.body()?.string())
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) { LogUtil.error(t) }
        })
    }

    override fun openFriend(token : String) {
        val call = token.let { community.switchShare(it,  com.hfut.schedule.network.api.inf.CommunityService.RequestJson(1)) }
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {}

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) { LogUtil.error(t) }
        })
    }

    override suspend fun getDormitory(token : String, holder : UiStateHolder<CommunityDormitory>) =
        launchRequestState(
            holder = holder,
            request = { community.getDormitory(token) },
            transformSuccess = { _, json -> parseDormitory(json) }
        )
    @JvmStatic
    private fun parseDormitory(result : String) : CommunityDormitory = try {
        if (result.contains(SUCCESS_TAG)) {
            GsonInstance.fromJson(result, CommunityDormitoryResponse::class.java).result ?: throw Exception("无住宿信息")
        }
        else
            throw Exception(result)
    } catch (e : Exception) { throw e }

    override suspend fun getDormitoryInfo(token : String, dormitoryFromCommunityResp : UiStateHolder<CommunityDormitory>, dormitoryInfoFromCommunityResp : UiStateHolder<List<CommunityDormitoryUser>>) =
        onListenStateHolderForNetwork(
            dormitoryFromCommunityResp,
            dormitoryInfoFromCommunityResp
        ) { d ->
            launchRequestState(
                holder = dormitoryInfoFromCommunityResp,
                request = {
                    community.getDormitoryInfo(token, d.campus, d.room, d.dormitory)
                },
                transformSuccess = { _, json -> parseDormitoryInfo(json) }
            )
        }
    @JvmStatic
    private fun parseDormitoryInfo(result : String) : List<CommunityDormitoryUser> = try {
        if (result.contains(SUCCESS_TAG)) {
            val list1 = GsonInstance.fromJson(result, CommunityDormitoryInfoResponse::class.java).result?.profileList ?: throw Exception("未查询到宿舍")
            list1.flatMap { it.userList }.distinct()
        }
        else
            throw Exception(result)
    } catch (e : Exception) { throw e }

    override suspend fun addFriendApply(token : String, username : String, holder : UiStateHolder<String>) =
        launchRequestState(
            holder = holder,
            request = {
                community.applyAdd(token, CommunityService.RequestJsonApply(username))

            },
            transformSuccess = { _, json -> parseApplyFriend(json) }
        )
    @JvmStatic
    private fun parseApplyFriend(result : String) : String = try {
        if (result.contains("success"))
            GsonInstance.fromJson(result, CommunityApplyFriendResponse::class.java).message
        else
            throw Exception(result)
    } catch (e : Exception) { throw e }

    override suspend fun getApplying(token : String, holder : UiStateHolder<List<CommunityApplyingFriendRecord?>>) =
        launchRequestState(
            holder = holder,
            request = {
                community.getApplyingList(
                    token,
                )
            },
            transformSuccess = { _, json -> parseApplyFriends(json) }
        )
    @JvmStatic
    private fun parseApplyFriends(result : String) : List<CommunityApplyingFriendRecord?> = try {
        if(result.contains("success"))
            GsonInstance.fromJson(result, CommunityApplyingFriendResponse::class.java).result.records
        else
            throw Exception(result)
    } catch (e : Exception) { throw e }

    override suspend fun getMaps(token : String, holder : UiStateHolder<List<CommunitySchoolMap>>) = launchRequestState(
        holder = holder,
        request = { community.getCampusMap(token) },
        transformSuccess = { _, json -> parseMaps(json) }
    )
    @JvmStatic
    private fun parseMaps(result : String) : List<CommunitySchoolMap> = try {
        if(result.contains(SUCCESS_TAG))
            GsonInstance.fromJson(result, CommunitySchoolMapResponse::class.java).result
        else
            throw Exception(result)
    } catch (e : Exception) { throw e }

    override suspend fun getStuApps(token : String, holder : UiStateHolder<List<CommunityStuAppDetail>>) =
        launchRequestState(
            holder = holder,
            request = { community.getStuApps(token) },
            transformSuccess = { _, json -> parseStuApps(json) }
        )
    @JvmStatic
    private fun parseStuApps(result : String) : List<CommunityStuAppDetail> = try {
        if(result.contains(SUCCESS_TAG)) {
            val list = GsonInstance.fromJson(result, CommunityStuAppResponse::class.java).result
            val totalList = list.flatMap { it.subList }
            totalList.filter { it.url?.startsWith(Constant.STU_URL) == true }
        }
        else
            throw Exception(result)
    } catch (e : Exception) { throw e }

    override suspend fun getBus(token : String, holder : UiStateHolder<List<CommunityBus>>) = launchRequestState(
        holder = holder,
        request = { community.getBus(token) },
        transformSuccess = { _, json -> parseBus(json) }
    )
    @JvmStatic
    private fun parseBus(result : String) : List<CommunityBus> = try {
        if(result.contains(SUCCESS_TAG)) {
            GsonInstance.fromJson(result, CommunityBusResponse::class.java).result
        }
        else
            throw Exception(result)
    } catch (e : Exception) { throw e }

    override suspend fun communityBooks(token : String, type : CommunityLibraryContent, page : Int, booksChipData : UiStateHolder<List<CommunityBorrowRecord>>) =
        launchRequestState(
            holder = booksChipData,
            request = {
                val size = 500
                when (type) {
                    CommunityLibraryContent.OVERDUE -> community.getOverDueBook(
                        token,
                        page.toString(),
                        size.toString()
                    )

                    CommunityLibraryContent.HISTORY -> community.getHistoryBook(
                        token,
                        page.toString(),
                        size.toString()
                    )

                    CommunityLibraryContent.BORROWED -> community.getBorrowedBook(
                        token,
                        page.toString(),
                        size.toString()
                    )
                }
            },
            transformSuccess = { _, json -> parseMyBookFromCommunity(json) }
        )
    @JvmStatic
    private fun parseMyBookFromCommunity(json : String) : List<CommunityBorrowRecord> = try {
        if(json.contains("success"))
            GsonInstance.fromJson(json, CommunityBorrowResponse::class.java).result.records
        else
            throw Exception(json)
    } catch (e : Exception) { throw e }

    override suspend fun getToday(token : String, holder : UiStateHolder<CommunityToday>) = launchRequestState(
        holder = holder,
        request = { community.getToday(token) },
        transformSuccess = { _, json -> parseTodayFromCommunity(json) }
    )
    @JvmStatic
    private fun parseTodayFromCommunity(result : String) : CommunityToday = try {
        GsonInstance.fromJson(result, CommunityTodayResponse::class.java).result
    } catch (e : Exception) { throw e }

    override fun getFriends(token : String) {
        val call = token.let { community.getFriends(it) }
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                SharedPrefs.saveString("feiends", response.body()?.string())
            }
            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                LogUtil.error(t)
            }
        })
    }

    override fun checkApplying(token : String, id : String, isOk : Boolean) {
        val call = token.let { community.checkApplying(it,
            CommunityService.RequestApplyingJson(id,if(isOk) 1 else 0)) }
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {}
            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                LogUtil.error(t)
            }
        })
    }

    override suspend fun getDormitoryScore(
        token : String,
        week : Int?,
        semester : String?,
        holder : UiStateHolder<List<CommunityDormitoryScore>>
    ) = launchRequestState(
        holder = holder,
        request = { community.getDormitoryScoreDetail(token, week, semester) },
        transformSuccess = { _, json -> parseDormitoryScore(json) }
    )

    override suspend fun getAllDormitoryScores(
        token : String,
        semester : String,
        semesterInt : Int,
        holder : UiStateHolder<DormitoryWeeklyScoresDto>,
    ) =
        launchRequestState(
            holder = holder,
            request = { community.getDormitoryScoreDetail(token, 1, semester) },
            transformSuccess = { _, _ ->
                val weekScores = fetchAllWeekScores(token, semester)
                LogUtil.debug("DormitoryScore: total weeks with data=${weekScores.size}")
                if (weekScores.isNotEmpty()) {
                    DormitoryWeeklyScoresDto(semester, weekScores)
                } else {
                    throw Exception("无卫生评分数据")
                }
            }
        )

    @JvmStatic
    private suspend fun fetchAllWeekScores(
        token : String,
        semester : String,
    ) : List<WeekScore> = withContext(Dispatchers.IO) {
        val scores = mutableListOf<WeekScore>()

        for (week in 1..MyApplication.MAX_WEEK) {
            currentCoroutineContext().ensureActive()

            try {
                val call = community.getDormitoryScoreDetail(token, week, semester)
                val response = call.execute()

                if (response.isSuccessful) {
                    val json = response.body()?.string() ?: continue

                    if (json.contains(SUCCESS_TAG)) {
                        val allScores = parseDormitoryScore(json)
                        val totalItem = allScores.find { it.title == "评分" }
                        val totalValue = totalItem?.value?.toDoubleOrNull()

                        if (totalValue != null) {
                            scores.add(WeekScore(week, allScores, totalValue))
                            LogUtil.debug("DormitoryScore: week=$week, 评分=$totalValue")
                        }
                    }
                }
            } catch (e: Exception) {
                LogUtil.error(e)
            }
        }

        scores
    }
 
    @JvmStatic
    private fun parseDormitoryScore(result : String) : List<CommunityDormitoryScore> = try {
        if (result.contains(SUCCESS_TAG)) {
            GsonInstance.fromJson(result, CommunityDormitoryScoreResponse::class.java)?.result ?: emptyList()
        } else {
            throw Exception(result)
        }
    } catch (e : Exception) { throw e }

    override suspend fun getAppointmentSeats(
        token : String,
        page : Int,
        holder : UiStateHolder<List<CommunitySeatsAppointment>>
    ) = launchRequestState(
        holder = holder,
        request = { community.getAppointmentSeats(token,page) },
        transformSuccess = { _, json -> parseAppointmentSeats(json) }
    )
    @JvmStatic
    private fun parseAppointmentSeats(json : String) : List<CommunitySeatsAppointment> = try {
        if(json.contains(SUCCESS_TAG)) {
            GsonInstance.fromJson(json, CommunitySeatsAppointmentResponse::class.java).result.records
        } else
            throw Exception(json)
    } catch (e : Exception) { throw e }

    override suspend fun getAppointmentPlaces(
        token : String,
        date : String,
        page : Int,
        holder : UiStateHolder<List<CommunityPlacesAppointment>>
    ) = launchRequestState(
        holder = holder,
        request = { community.getAppointmentPlaces(token,date,page) },
        transformSuccess = { _, json -> parseAppointmentPlaces(json) }
    )
    @JvmStatic
    private fun parseAppointmentPlaces(json : String) : List<CommunityPlacesAppointment> = try {
        if(json.contains(SUCCESS_TAG)) {
            GsonInstance.fromJson(json, CommunityPlacesAppointmentResponse::class.java).result.records
        } else
            throw Exception(json)
    } catch (e : Exception) { throw e }
}
