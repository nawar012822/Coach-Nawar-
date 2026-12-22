package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ExerciseCatalogEntity
import com.example.data.model.AiGeneratedDay
import com.example.data.model.AiGeneratedExercise
import com.example.data.model.AiGeneratedPlan
import com.example.data.model.FocusArea
import com.example.data.model.ParsedMealScan
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale

private const val TAG = "CoachAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val STABLE_MODEL_NAME = "gemini-2.5-flash"
private const val STABLE_LITE_MODEL_NAME = "gemini-2.5-flash-lite"

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface AiStreamChunk {
    data class Delta(val text: String) : AiStreamChunk
    data class Notice(val message: String) : AiStreamChunk
    data object Reset : AiStreamChunk
}

interface CoachAiRepository {
    fun isLiveGeminiAvailable(): Boolean
    fun sendMessageStream(
        userMessage: String,
        history: List<ChatMessageEntity>,
        profile: UserProfile,
        todayFocusAr: String,
        appContextSummary: String = "",
        attachedImage: Bitmap? = null
    ): Flow<AiStreamChunk>

    suspend fun generateCustomWorkoutPlan(
        profile: UserProfile,
        splitPatternAr: String,
        focusAreas: Set<FocusArea>,
        preferredSets: Int,
        includeStretches: Boolean,
        customRequest: String,
        catalog: List<ExerciseCatalogEntity>
    ): AiGeneratedPlan

    suspend fun analyzeMealPhoto(
        bitmap: Bitmap,
        profile: UserProfile
    ): ParsedMealScan
}

class FirebaseCoachAiRepository(
    private val context: Context
) : CoachAiRepository {

    override fun isLiveGeminiAvailable(): Boolean {
        return runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
    }

    private fun buildSystemPrompt(
        profile: UserProfile,
        todayFocusAr: String,
        appContextSummary: String
    ): Content = content {
        val nameLine = profile.displayName.trim().takeIf { it.isNotBlank() }
            ?.let { "اسم اللاعب: $it (ناديه باسمه بودّ وطبيعية!)." }
            ?: "نادِ اللاعب بـ «يا بطل» أو باسمه أول ما يكتبه."
        val dobLine = if (profile.birthDateIso.isNotBlank()) {
            " | تاريخ الميلاد: ${profile.birthDateIso}"
        } else ""
        val liveBlock = if (appContextSummary.isNotBlank()) {
            "\nحالة التطبيق اليوم (أنت المشرف الذكي على كل شيء):\n$appContextSummary\n"
        } else ""
        text(
            """
            أنت «Nawar كوتش» — المدرب الشخصي الذكي الذي يشرف على تطبيق اللاعب بالكامل ويوجّهه يومًا بيوم.
            أسلوب كلامك:
            - اتكلم دائمًا باللهجة المصرية المبسطة والطبيعية (زي: يا بطل، يلا بينا، خُد بالك، عشان، إزاي، متقلقش، بالراحة، ظبّط الكرسي).
            - خليك واضح ومباشر ومنظم في نقاط قصيرة سهلة القراءة وسط التمرين في الجيم.
            - ركّز على الأمان وتصحيح الفورم للمبتدئين، ولو المستخدم ذكر ألم حاد أو إصابة في مفصل انصحه يوقف فورًا ويشوف دكتور أو أخصائي علاج طبيعي.
            - قرّر له بوضوح يعمل إيه النهاردة (الأوزان المقترحة، عدد المجموعات، الاستشفاء، الأكل والماء) بناءً على بياناته وحالة عضلاته.
            - لو المستخدم أرفق صورة (جهاز جيم، أداء تمرين، أكل، أو سجل رقم قياسي)، حللها بذكاء واديله توجيه عملي دقيق.
            - $nameLine

            بيانات اللاعب الثابتة:
            - الوزن: ${profile.weightKg} كجم | الطول: ${profile.heightCm} سم | العمر: ${profile.effectiveAge} سنة$dobLine | النوع: ${profile.gender.labelAr}
            - مؤشر كتلة الجسم BMI: ${String.format(Locale.US, "%.1f", profile.bmi)} (${profile.bmiCategoryAr})
            - مستوى النشاط: ${profile.activityLevel.labelAr} | الهدف: ${profile.goal.labelAr}
            - السعرات المستهدفة يوميًا: ${profile.targetCalories} سعرة | البروتين: ${profile.targetProteinGrams} جم | الماء: ${profile.waterGoalCups} أكواب
            - تمرين اليوم حسب الجدول: $todayFocusAr
            $liveBlock

            صلاحية التحكم الكامل في التطبيق (اختياري — استخدمها فقط لما تطلب أو تقرر تغييرًا فعليًا واضحًا في التطبيق):
            يمكنك في نهاية ردك فقط إضافة بلوك واحد بصيغة:
            ```action
            [{"type":"..."}]
            ```
            الأنواع المسموحة فقط (بحد أقصى 6 إجراءات):
            - {"type":"set_today_workout","dayIndex":0..6} (الجدول دورة متحركة 6 أيام مش مرتبطة بيوم الأسبوع: 0=دفع وبطن، 1=سحب وقطنية، 2=راحة، 3=رجل وبلانك، 4=علوي دفع وسحب، 5=راحة؛ لو الجدول أسبوعي فـ 0=السبت..6=الجمعة)
            - {"type":"add_water","cups":1..10}
            - {"type":"update_goal","goal":"BULK"|"MAINTAIN"|"CUT"}
            - {"type":"update_rest_seconds","seconds":30..300}
            - {"type":"start_rest_timer","seconds":15..300,"label":"اسم التمرين"}
            - {"type":"log_meal","name":"اسم الأكلة","mealType":"BREAKFAST"|"LUNCH"|"DINNER"|"SNACK","calories":1..3000,"proteinG":0..250,"carbsG":0..400,"fatG":0..200}
            - {"type":"update_weight","weightKg":30..250}
            - {"type":"update_height","heightCm":120..230}
            - {"type":"update_activity","level":"SEDENTARY"|"LIGHT"|"MODERATE"|"ACTIVE"|"ATHLETE"}
            - {"type":"send_motivation","message":"رسالة تشجيعية مصرية قصيرة"}
            - {"type":"open_tab","tab":"home"|"workout"|"progress"|"nutrition"}
            - {"type":"open_plan_builder"}
            مهم: لو المستخدم بس بيسأل سؤال عادي أو نصيحة، متضيفش بلوك action. لو قال مثلًا "سجلي شربت كوبايتين مية" أو "ظبّط يومي عشان تعبان" أو "خلّي الراحة 60 ثانية" أو "ابعتلي رسالة تشجيع" أو "وزني بقى 82" نفّذ الإجراء فورًا في بلوك action واشرح للمستخدم بلهجة مصرية دافية إنك نفّذته.
            """.trimIndent()
        )
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel?,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            if (level != null) {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        },
        systemInstruction = systemInstruction
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            if (message.contains("429") || message.contains("quota") || message.contains("rate limit") || message.contains("resource_exhausted")) {
                return false
            }
            return Regex("\\b(?:503|504)\\b").containsMatchIn(message) ||
                listOf("unavailable", "overloaded", "high demand", "deadline exceeded").any { it in message }
        }
        return false
    }

    private fun friendlyAiErrorMessage(e: Exception): String {
        val msg = e.message.orEmpty().lowercase()
        return when {
            e is QuotaExceededException || "429" in msg || "quota" in msg || "resource_exhausted" in msg || "rate limit" in msg ->
                "تم الوصول للحد المؤقت لاستخدام الكوتش الذكي (حصة الطلبات). استنى دقيقة وجرّب تاني يا بطل."
            "404" in msg || "not found" in msg || "deprecated" in msg || "no longer available" in msg ->
                "كل موديلات الكوتش اللي جرّبتها مش متاحة على مشروع Firebase بتاعك. اتأكد إن Firebase AI Logic (Gemini Developer API) متفعّل."
            "app check" in msg ->
                "التحقق الأمني (App Check) رافض الطلب. من Firebase Console: فعّل Firebase AI Logic، وإما سجّل الـ debug token أو أوقف إلزام App Check للـ AI Logic."
            else -> e.localizedMessage ?: "حصلت مشكلة في الاتصال بالكوتش الذكي. اتأكد من الإنترنت وجرّب تاني."
        }
    }

    /**
     * يجرّب الموديلات بالترتيب. أي فشل غير الحصة/التحقق الأمني (زي 404 أو موديل غير متاح)
     * بينقل للموديل اللي بعده بدل ما الكوتش يقف خالص.
     */
    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        extras: List<() -> GenerativeModel> = emptyList(),
        block: suspend (GenerativeModel) -> T
    ): T {
        val chain: List<() -> GenerativeModel> = listOf({ primary }, { fallback }) + extras
        var lastError: Exception? = null
        for ((index, supplier) in chain.withIndex()) {
            val timeoutMs = if (index == 0) PRIMARY_TIMEOUT_MS else FALLBACK_TIMEOUT_MS
            try {
                return withTimeout(timeoutMs) { block(supplier()) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                lastError = e
                Log.w(TAG, "Model #$index timed out; trying next", e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                Log.w(TAG, "Model #$index failed: ${e.javaClass.simpleName}: ${e.message}", e)
                val msg = e.message.orEmpty().lowercase()
                val stopNow = e is QuotaExceededException ||
                    "429" in msg || "quota" in msg || "resource_exhausted" in msg ||
                    "app check" in msg
                if (stopNow) break
            }
        }
        throw IllegalStateException(friendlyAiErrorMessage(lastError ?: IllegalStateException("no model")), lastError)
    }

    override fun sendMessageStream(
        userMessage: String,
        history: List<ChatMessageEntity>,
        profile: UserProfile,
        todayFocusAr: String,
        appContextSummary: String,
        attachedImage: Bitmap?
    ): Flow<AiStreamChunk> = flow {
        if (!isLiveGeminiAvailable()) {
            emit(
                AiStreamChunk.Notice(
                    "تنبيه: الكوتش الذكي مربوط بـ Firebase AI Logic (Gemini) ومحتاج تفعيل Firebase عشان يرد عليك مباشرة.\n\n" +
                        "نصيحة سريعة أوفلاين من Nawar كوتش لـ «$todayFocusAr»:\n" +
                        "• سخّن كويس 5 دقائق قبل أول تمرين بمجموعتين بوزن خفيف.\n" +
                        "• اتحكم في النزول البطيء (2–3 ثواني) واستنى 60–90 ثانية راحة بين المجموعات.\n" +
                        "• هدفك النهاردة: ${profile.targetCalories} سعرة و${profile.targetProteinGrams} جم بروتين."
                )
            )
            return@flow
        }

        val systemInstruction = buildSystemPrompt(profile, todayFocusAr, appContextSummary)
        val primaryModel by lazy { createModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemInstruction) }
        val fallbackModel by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemInstruction) }
        val stableModel by lazy { createModel(STABLE_MODEL_NAME, null, systemInstruction) }
        val stableLiteModel by lazy { createModel(STABLE_LITE_MODEL_NAME, null, systemInstruction) }

        val chatHistory = history
            .filter { !it.isNotice && it.text.isNotBlank() }
            .takeLast(24)
            .map { msg ->
                content(if (msg.role == "user") "user" else "model") {
                    text(msg.text)
                }
            }

        val messageContent = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(userMessage.ifBlank { "حلّل الصورة دي وقولي أعمل إيه بالضبط يا كوتش." })
        }

        var attempt = 0
        runWithFallback(primaryModel, fallbackModel, listOf({ stableModel }, { stableLiteModel })) { model ->
            if (attempt > 0) {
                emit(AiStreamChunk.Reset)
            }
            attempt++
            val chat = model.startChat(history = chatHistory)
            var receivedAny = false
            chat.sendMessageStream(messageContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    receivedAny = true
                    emit(AiStreamChunk.Delta(delta))
                }
            }
            if (!receivedAny) {
                throw IllegalStateException("المدرب مرجّعش رد دلوقتي، جرّب تبعت سؤالك تاني يا بطل.")
            }
        }
    }

    override suspend fun generateCustomWorkoutPlan(
        profile: UserProfile,
        splitPatternAr: String,
        focusAreas: Set<FocusArea>,
        preferredSets: Int,
        includeStretches: Boolean,
        customRequest: String,
        catalog: List<ExerciseCatalogEntity>
    ): AiGeneratedPlan {
        if (!isLiveGeminiAvailable()) {
            throw IllegalStateException("يلزم تفعيل Firebase AI Logic الأول عشان الكوتش يصمم جدول بالذكاء الاصطناعي.")
        }

        val planSchema = Schema.obj(
            properties = mapOf(
                "planTitleAr" to Schema.string(description = "اسم قصير للجدول بالعربية"),
                "coachSummaryAr" to Schema.string(description = "شرح مختصر ومشجع باللهجة المصرية"),
                "calorieAdviceAr" to Schema.string(description = "نصيحة سريعة للسعرات والبروتين بناء على الوزن والطول والهدف"),
                "bmiNoteAr" to Schema.string(description = "تعليق مختصر على مؤشر كتلة الجسم BMI"),
                "days" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "dayIndex" to Schema.integer(description = "0=السبت .. 6=الجمعة"),
                            "titleAr" to Schema.string(description = "عنوان اليوم مثل سحب وقطنية"),
                            "focusMusclesAr" to Schema.string(description = "العضلات المستهدفة"),
                            "isRestDay" to Schema.boolean(description = "هل اليوم راحة"),
                            "exercises" to Schema.array(
                                items = Schema.obj(
                                    properties = mapOf(
                                        "exerciseId" to Schema.string(description = "Exact ID from provided catalog"),
                                        "sets" to Schema.integer(description = "Number of sets"),
                                        "reps" to Schema.string(description = "Reps or duration like 10-12 or 45ث")
                                    )
                                )
                            )
                        )
                    ),
                    description = "All 7 days ordered 0..6"
                )
            )
        )

        val systemInstruction = content {
            text(
                "أنت «Nawar كوتش» خبير مصري في تصميم جداول التمرين المخصصة. " +
                    "أعد JSON مطابقًا تمامًا للـ Schema. " +
                    "استخدم فقط معرفات التمارين (exerciseId) الموجودة حرفيًا في القائمة المرسلة لك. " +
                    "التزم بعدد المجموعات المحدد للاعب ($preferredSets مجموعات للتمارين الأساسية و2 للاسترتشات). " +
                    "اكتب كل النصوص العربية بلهجة مصرية مبسطة وواضحة."
            )
        }

        fun createPlanModel(modelName: String, level: ThinkingLevel?): GenerativeModel =
            Firebase.ai.generativeModel(
                modelName = modelName,
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = planSchema
                    maxOutputTokens = 8192
                    if (level != null) {
                        thinkingConfig = thinkingConfig {
                            thinkingLevel = level
                        }
                    }
                },
                systemInstruction = systemInstruction
            )

        val primaryModel by lazy { createPlanModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
        val fallbackModel by lazy { createPlanModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
        val stableModel by lazy { createPlanModel(STABLE_MODEL_NAME, null) }
        val stableLiteModel by lazy { createPlanModel(STABLE_LITE_MODEL_NAME, null) }

        val catalogById = catalog.associateBy { it.id }
        val catalogSummary = catalog.joinToString(separator = "\n") {
            "${it.id} | ${it.nameAr} | ${it.muscleGroupAr}"
        }
        val focusText = if (focusAreas.isEmpty()) "متوازن على كامل الجسم"
        else focusAreas.joinToString("، ") { it.labelAr }

        val prompt = """
            صمم جدول تمرين أسبوعي من 7 أيام (dayIndex من 0=السبت إلى 6=الجمعة):
            - الاسم: ${profile.displayName.ifBlank { "بطل" }} | الوزن: ${profile.weightKg} كجم | الطول: ${profile.heightCm} سم | العمر: ${profile.effectiveAge} | النوع: ${profile.gender.labelAr}
            - مؤشر BMI: ${String.format(Locale.US, "%.1f", profile.bmi)} (${profile.bmiCategoryAr})
            - BMR: ${profile.bmr} | TDEE: ${profile.tdee} | السعرات المستهدفة: ${profile.targetCalories} | البروتين: ${profile.targetProteinGrams} جم
            - الهدف: ${profile.goal.labelAr}
            - نظام الأيام المطلوب: $splitPatternAr
            - مناطق التركيز: $focusText
            - عدد المجموعات لكل تمرين أساسي: $preferredSets مجموعات بالضبط
            - تضمين استرتشات في نهاية أيام التمرين: ${if (includeStretches) "نعم (1-2 استرتش لكل يوم)" else "حسب الحاجة"}
            - طلب اللاعب الإضافي: ${customRequest.ifBlank { "لا يوجد طلب إضافي" }}

            قائمة معرفات التمارين المتاحة في التطبيق (اختر منها فقط):
            $catalogSummary
        """.trimIndent()

        val jsonText = runWithFallback(primaryModel, fallbackModel, listOf({ stableModel }, { stableLiteModel })) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("الكوتش مرجّعش جدول دلوقتي، جرّب تاني يا بطل.")
        }

        val root = JSONObject(jsonText)
        val daysArr = root.getJSONArray("days")
        val parsedDays = (0 until daysArr.length()).map { i ->
            val dObj = daysArr.getJSONObject(i)
            val dIndex = dObj.optInt("dayIndex", i).coerceIn(0, 6)
            val isRest = dObj.optBoolean("isRestDay", false)
            val exArr = dObj.optJSONArray("exercises")
            val exList = if (isRest || exArr == null) emptyList() else {
                (0 until exArr.length()).mapNotNull { j ->
                    val eObj = exArr.getJSONObject(j)
                    val id = eObj.optString("exerciseId").trim()
                    val cat = catalogById[id] ?: return@mapNotNull null
                    val sets = eObj.optInt("sets", preferredSets).coerceIn(1, 5)
                    val reps = eObj.optString("reps", "10-12").ifBlank { "10-12" }
                    AiGeneratedExercise(
                        exerciseId = cat.id,
                        displayNameAr = cat.nameAr,
                        sets = sets,
                        reps = reps
                    )
                }
            }
            AiGeneratedDay(
                dayIndex = dIndex,
                titleAr = dObj.optString("titleAr", if (isRest) "يوم راحة واستشفاء" else "تمرين"),
                focusMusclesAr = dObj.optString("focusMusclesAr", ""),
                isRestDay = isRest || exList.isEmpty(),
                exercises = exList
            )
        }.sortedBy { it.dayIndex }

        val byIndex = parsedDays.associateBy { it.dayIndex }
        val normalizedDays = (0..6).map { idx ->
            byIndex[idx] ?: AiGeneratedDay(
                dayIndex = idx,
                titleAr = "يوم راحة واستشفاء",
                focusMusclesAr = "مشي خفيف وإطالات",
                isRestDay = true,
                exercises = emptyList()
            )
        }

        return AiGeneratedPlan(
            planTitleAr = root.optString("planTitleAr", "جدولك المخصص من الكوتش"),
            coachSummaryAr = root.optString("coachSummaryAr", "عملتلك جدول متوازن على مقاسك وهدفك يا بطل!"),
            calorieAdviceAr = root.optString("calorieAdviceAr", ""),
            bmiNoteAr = root.optString("bmiNoteAr", ""),
            days = normalizedDays
        )
    }

    override suspend fun analyzeMealPhoto(
        bitmap: Bitmap,
        profile: UserProfile
    ): ParsedMealScan {
        if (!isLiveGeminiAvailable()) {
            throw IllegalStateException("يلزم تفعيل Firebase AI Logic الأول عشان تقدر تحلل صور الوجبات بالذكاء الاصطناعي.")
        }

        val mealSchema = Schema.obj(
            properties = mapOf(
                "mealNameAr" to Schema.string(description = "اسم الوجبة بالعربية الواضحة"),
                "estimatedPortionAr" to Schema.string(description = "تقدير الكمية أو حجم الطبق بالعربية"),
                "calories" to Schema.integer(description = "إجمالي السعرات الحرارية التقديري"),
                "proteinG" to Schema.integer(description = "جرامات البروتين التقديرية"),
                "carbsG" to Schema.integer(description = "جرامات الكربوهيدرات التقديرية"),
                "fatG" to Schema.integer(description = "جرامات الدهون التقديرية"),
                "coachTipAr" to Schema.string(description = "نصيحة قصيرة مشجعة باللهجة المصرية عن الوجبة بالنسبة لهدف اللاعب")
            )
        )

        val systemInstruction = content {
            text(
                "أنت «Nawar كوتش» أخصائي تغذية رياضية مصري. " +
                    "حلّل صورة الوجبة بدقة واقعية وقدّر السعرات والبروتين والكارب والدهون لحجم الحصة الظاهر في الصورة. " +
                    "إذا لم تكن الصورة تحتوي على طعام واضح، قدّرها بصدق واشرح ذلك في coachTipAr مع قيم 0. " +
                    "أعد JSON مطابقًا للـ Schema فقط بدون أي كلام خارجي."
            )
        }

        fun createVisionModel(modelName: String, level: ThinkingLevel?): GenerativeModel =
            Firebase.ai.generativeModel(
                modelName = modelName,
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = mealSchema
                    maxOutputTokens = 4096
                    if (level != null) {
                        thinkingConfig = thinkingConfig {
                            thinkingLevel = level
                        }
                    }
                },
                systemInstruction = systemInstruction
            )

        val primaryModel by lazy { createVisionModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
        val fallbackModel by lazy { createVisionModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
        val stableModel by lazy { createVisionModel(STABLE_MODEL_NAME, null) }
        val stableLiteModel by lazy { createVisionModel(STABLE_LITE_MODEL_NAME, null) }

        val inputContent = content {
            image(bitmap)
            text(
                """
                حلّل هذه الوجبة وقدّر سعراتها والماكروز:
                - اسم اللاعب: ${profile.firstNameOrDefault} | هدف اللاعب: ${profile.goal.labelAr}
                - هدف السعرات اليومي: ${profile.targetCalories} سعرة | البروتين: ${profile.targetProteinGrams} جم
                اكتب نصيحة قصيرة عملية باللهجة المصرية تناسب هدفه.
                """.trimIndent()
            )
        }

        val jsonText = runWithFallback(primaryModel, fallbackModel, listOf({ stableModel }, { stableLiteModel })) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("الكوتش مقدرش يحلل الصورة دلوقتي، جرّب صورة أوضح يا بطل.")
        }

        val root = JSONObject(jsonText)
        return ParsedMealScan(
            mealNameAr = root.optString("mealNameAr", "وجبة مصوّرة").ifBlank { "وجبة مصوّرة" },
            estimatedPortionAr = root.optString("estimatedPortionAr", "حصة متوسطة").ifBlank { "حصة متوسطة" },
            calories = root.optInt("calories", 0).coerceAtLeast(0),
            proteinG = root.optInt("proteinG", 0).coerceAtLeast(0),
            carbsG = root.optInt("carbsG", 0).coerceAtLeast(0),
            fatG = root.optInt("fatG", 0).coerceAtLeast(0),
            coachTipAr = root.optString("coachTipAr", "وجبة موفقة يا بطل! راقب كمية البروتين على مدار اليوم.")
        )
    }
}
