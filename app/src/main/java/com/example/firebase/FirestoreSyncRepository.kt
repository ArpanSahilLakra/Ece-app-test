package com.example.firebase

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.*
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import androidx.annotation.Keep
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    val userId: String = "",
    val displayName: String = "ECE Student",
    val preferredLanguage: String = "Hinglish",
    val knowledgeLevel: String = "Absolute Beginner",
    val dailyStudyHours: Int = 2,
    val weakSubjects: List<String> = emptyList(),
    val examDateMillis: Long = 0L,
    val streakDays: Int = 1,
    val totalStudyMinutes: Int = 0,
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudExamAttempt(
    val userId: String = "",
    val subjectCode: String = "",
    val examTitle: String = "",
    val totalMarks: Int = 70,
    val obtainedMarks: Int = 0,
    val durationSeconds: Int = 0,
    val weakTopics: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CloudMistakeRecord(
    val questionId: String,
    val subjectCode: String,
    val topic: String,
    val wrongCount: Int,
    val reviewIntervalDays: Int,
    val nextReviewAtMillis: Long,
    val resolved: Boolean,
    val updatedAtMillis: Long
)

data class CloudExamAttemptRecord(
    val attemptId: String,
    val subjectCode: String,
    val examTitle: String,
    val totalMarks: Int,
    val obtainedMarks: Int,
    val durationSeconds: Int,
    val weakTopics: List<String>,
    val timestampMillis: Long
)

data class CloudSyncBundle(
    val profile: CloudUserProfile?,
    val completedChapterIds: Set<String>,
    val mistakes: List<CloudMistakeRecord>,
    val attempts: List<CloudExamAttemptRecord>,
    val completedPlanIds: Set<String>,
    val activePlanType: String?
)

class FirestoreSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun currentUidOrNull(): String? = auth.currentUser?.uid?.takeIf { it.isNotBlank() }

    private fun requireUserId(): String =
        currentUidOrNull() ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "item_1" }

    fun observeCloudProfile(): Flow<CloudUserProfile?> = flow {
        val uid = currentUidOrNull()
        if (uid == null) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun pullCloudProgressToMerge(): Result<CloudSyncBundle> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Not signed in"))
        val userDocPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val remoteProfile = if (userSnap.exists()) {
                userSnap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null

            val lpSnaps = userRef.collection("lessonProgress").get().await()
            val completedChapters = lpSnaps.documents
                .filter { it.getBoolean("completed") == true }
                .mapNotNull { it.getString("lessonId") ?: it.id }
                .toSet()

            val mistakeSnaps = userRef.collection("mistakeBook").get().await()
            val remoteMistakes = mistakeSnaps.documents.mapNotNull { doc ->
                val qId = doc.getString("questionId") ?: doc.id
                val sub = doc.getString("subjectCode") ?: return@mapNotNull null
                CloudMistakeRecord(
                    questionId = qId,
                    subjectCode = sub,
                    topic = doc.getString("topic") ?: "General",
                    wrongCount = (doc.getLong("wrongCount") ?: 1L).toInt().coerceAtLeast(1),
                    reviewIntervalDays = (doc.getLong("reviewIntervalDays") ?: 1L).toInt().coerceAtLeast(1),
                    nextReviewAtMillis = doc.getLong("nextReviewAtMillis") ?: System.currentTimeMillis(),
                    resolved = doc.getBoolean("resolved") ?: false,
                    updatedAtMillis = doc.getTimestamp("updatedAt")?.toDate()?.time ?: System.currentTimeMillis()
                )
            }

            val attemptSnaps = userRef.collection("examAttempts").get().await()
            val remoteAttempts = attemptSnaps.documents.mapNotNull { doc ->
                val sub = doc.getString("subjectCode") ?: return@mapNotNull null
                val title = doc.getString("examTitle") ?: "JUT Mock Exam"
                val weakList = (doc.get("weakTopics") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                CloudExamAttemptRecord(
                    attemptId = doc.id,
                    subjectCode = sub,
                    examTitle = title,
                    totalMarks = (doc.getLong("totalMarks") ?: 70L).toInt(),
                    obtainedMarks = (doc.getLong("obtainedMarks") ?: 0L).toInt(),
                    durationSeconds = (doc.getLong("durationSeconds") ?: 0L).toInt(),
                    weakTopics = weakList,
                    timestampMillis = doc.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis()
                )
            }

            val planSnaps = userRef.collection("studyPlans").get().await()
            val completedPlanIds = mutableSetOf<String>()
            var activePlan: String? = null
            planSnaps.documents.forEach { doc ->
                activePlan = doc.getString("planType") ?: activePlan
                val tasks = (doc.get("completedTasks") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
                completedPlanIds.addAll(tasks)
            }

            Result.success(
                CloudSyncBundle(
                    profile = remoteProfile,
                    completedChapterIds = completedChapters,
                    mistakes = remoteMistakes,
                    attempts = remoteAttempts,
                    completedPlanIds = completedPlanIds,
                    activePlanType = activePlan
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, userDocPath)
            Result.failure(e)
        }
    }

    suspend fun pushLocalProgressToCloud(
        profile: UserStudyProfileEntity,
        completedChapters: List<ChapterEntity>,
        mistakes: List<MistakeEntryEntity>,
        attempts: List<ExamAttemptEntity>,
        completedPlans: List<StudyPlanEntity>
    ): Result<Int> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Not signed in"))
        var syncedCount = 0
        val userDocPath = "users/$uid"
        return try {
            val userDocRef = db.collection("users").document(uid)
            val existingUser = userDocRef.get().await()
            val validLang = if (profile.preferredLanguage in listOf("Hinglish", "Hindi", "English")) profile.preferredLanguage else "Hinglish"
            val validLevel = if (profile.knowledgeLevel in listOf("Absolute Beginner", "Basic", "Exam Ready")) profile.knowledgeLevel else "Absolute Beginner"
            val weakList = profile.weakSubjects.split(",").map { it.trim().take(20) }.filter { it.isNotBlank() }.take(10)
            val safeDisplayName = (auth.currentUser?.displayName?.ifBlank { profile.studentName } ?: profile.studentName)
                .trim()
                .ifBlank { "ECE Student" }
                .take(80)

            if (!existingUser.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to safeDisplayName,
                    "preferredLanguage" to validLang,
                    "knowledgeLevel" to validLevel,
                    "dailyStudyHours" to profile.dailyStudyHours.coerceIn(1, 12),
                    "weakSubjects" to weakList,
                    "examDateMillis" to profile.examDateMillis.coerceAtLeast(0L),
                    "streakDays" to profile.streakDays.coerceIn(0, 3650),
                    "totalStudyMinutes" to profile.totalStudyMinutes.coerceIn(0, 1_000_000),
                    "onboardingCompleted" to profile.onboardingCompleted,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.set(createMap).await()
            } else {
                userDocRef.update(
                    mapOf(
                        "displayName" to safeDisplayName,
                        "preferredLanguage" to validLang,
                        "knowledgeLevel" to validLevel,
                        "dailyStudyHours" to profile.dailyStudyHours.coerceIn(1, 12),
                        "weakSubjects" to weakList,
                        "examDateMillis" to profile.examDateMillis.coerceAtLeast(0L),
                        "streakDays" to profile.streakDays.coerceIn(0, 3650),
                        "totalStudyMinutes" to profile.totalStudyMinutes.coerceIn(0, 1_000_000),
                        "onboardingCompleted" to profile.onboardingCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            syncedCount++

            // Sync completed chapters as lessonProgress entries
            for (ch in completedChapters.filter { it.isCompleted }) {
                val lessonKey = sanitizeId(ch.chapterId)
                val lpRef = userDocRef.collection("lessonProgress").document(lessonKey)
                val lpSnap = lpRef.get().await()
                if (!lpSnap.exists()) {
                    lpRef.set(
                        mapOf(
                            "userId" to uid,
                            "subjectCode" to ch.subjectCode.take(20),
                            "unitNumber" to ch.unitNumber.coerceIn(1, 10),
                            "lessonId" to lessonKey,
                            "completed" to true,
                            "masteryScore" to 100,
                            "bookmarked" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    lpRef.update(
                        mapOf(
                            "completed" to true,
                            "masteryScore" to 100,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                syncedCount++
            }

            // Sync Mistake Book
            for (m in mistakes) {
                val qKey = sanitizeId(m.questionId)
                val mRef = userDocRef.collection("mistakeBook").document(qKey)
                val mSnap = mRef.get().await()
                if (!mSnap.exists()) {
                    mRef.set(
                        mapOf(
                            "userId" to uid,
                            "questionId" to qKey,
                            "subjectCode" to m.subjectCode.take(20),
                            "topic" to m.topic.take(120).ifBlank { "General" },
                            "wrongCount" to m.wrongCount.coerceIn(1, 1000),
                            "reviewIntervalDays" to m.reviewIntervalDays.coerceIn(1, 60),
                            "nextReviewAtMillis" to m.nextReviewAtMillis.coerceAtLeast(0L),
                            "resolved" to m.resolved,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    mRef.update(
                        mapOf(
                            "wrongCount" to m.wrongCount.coerceIn(1, 1000),
                            "reviewIntervalDays" to m.reviewIntervalDays.coerceIn(1, 60),
                            "nextReviewAtMillis" to m.nextReviewAtMillis.coerceAtLeast(0L),
                            "resolved" to m.resolved,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                syncedCount++
            }

            // Sync Exam Attempts
            for (a in attempts) {
                val aKey = sanitizeId(a.attemptId)
                val aRef = userDocRef.collection("examAttempts").document(aKey)
                val aSnap = aRef.get().await()
                if (!aSnap.exists()) {
                    val weakTopicsList = a.weakTopics.split(",").map { it.trim().take(80) }.filter { it.isNotBlank() }.take(15)
                    aRef.set(
                        mapOf(
                            "userId" to uid,
                            "subjectCode" to a.subjectCode.ifBlank { "ECE101" }.take(20),
                            "examTitle" to a.examTitle.ifBlank { "JUT Mock Test" }.take(120),
                            "totalMarks" to a.totalMarks.coerceIn(1, 100),
                            "obtainedMarks" to a.obtainedMarks.coerceIn(0, a.totalMarks.coerceIn(1, 100)),
                            "durationSeconds" to a.durationSeconds.coerceIn(0, 20000),
                            "weakTopics" to weakTopicsList,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    syncedCount++
                }
            }

            // Sync Active Study Plan
            val planDocKey = sanitizeId(profile.activePlanType)
            val planRef = userDocRef.collection("studyPlans").document(planDocKey)
            val planSnap = planRef.get().await()
            val doneTasks = completedPlans.filter { it.isCompleted }.map { sanitizeId(it.planId).take(80) }.take(100)
            val validPlanType = if (profile.activePlanType in listOf("30_DAY", "15_DAY", "7_DAY")) profile.activePlanType else "30_DAY"
            if (!planSnap.exists()) {
                planRef.set(
                    mapOf(
                        "userId" to uid,
                        "planType" to validPlanType,
                        "dailyHours" to profile.dailyStudyHours.coerceIn(1, 12),
                        "prioritySubject" to "BSC101",
                        "completedTasks" to doneTasks,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                planRef.update(
                    mapOf(
                        "planType" to validPlanType,
                        "dailyHours" to profile.dailyStudyHours.coerceIn(1, 12),
                        "completedTasks" to doneTasks,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            syncedCount++

            Result.success(syncedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocPath)
            Result.failure(e)
        }
    }
}
