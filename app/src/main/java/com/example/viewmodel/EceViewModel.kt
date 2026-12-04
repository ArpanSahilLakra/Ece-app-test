package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.firebase.FirestoreSyncRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.atomic.AtomicLong

private const val TAG = "EceViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

sealed interface AiChatState {
    data object Idle : AiChatState
    data object Loading : AiChatState
    data class Streaming(val text: String, val citations: List<RagChunk> = emptyList()) : AiChatState
    data class Success(val text: String, val citations: List<RagChunk> = emptyList()) : AiChatState
    data class Error(val message: String) : AiChatState
}

sealed interface CloudSyncState {
    data object Idle : CloudSyncState
    data object Syncing : CloudSyncState
    data class Synced(val count: Int, val atMillis: Long) : CloudSyncState
    data class Error(val message: String) : CloudSyncState
}

private val messageIdSeq = AtomicLong(1L)

data class GurujiMessage(
    val sender: String, // "Guruji" or "Student"
    val text: String,
    val mode: String = "Hinglish Step-by-Step",
    val citations: List<RagChunk> = emptyList(),
    val isGroundedInBook: Boolean = true,
    val isError: Boolean = false,
    val id: Long = messageIdSeq.getAndIncrement()
)

enum class GurujiTeachingMode(val label: String, val promptDirective: String) {
    FIVE_YEAR_OLD("5-Year-Old Intuition", "Explain using ultra-simple everyday toys/water/school analogies as if teaching a complete beginner."),
    HINGLISH_STEP("Hinglish Step-by-Step", "Explain naturally in friendly Hinglish (Hindi + English mix) with clear numbered steps."),
    VISUAL_INTUITION("Visual & Graph Intuition", "Describe how the waveform, circuit, or graph looks visually and how values move."),
    EXAM_7_MARK("7-Mark JUT Answer", "Format strictly as a crisp 7-mark JUT diploma exam answer: Definition, Formula, Diagram labels, Step-by-step Derivation/Example, and Final Conclusion."),
    NUMERICAL_SOLVER("Numerical Solver", "Solve step-by-step: Given -> Formula -> Substitution -> Unit Check -> Final Answer."),
    VIVA_COACH("Lab & Viva Coach", "Coach for external practical viva: concise 2-line punchy definition plus likely follow-up counter-questions."),
    MISTAKE_DEBUGGER("Mistake Debugger", "Spot the most common student misconception or sign/unit error first and correct it gently."),
    MEMORY_TRICK("Memory Trick / Mnemonic", "Give a sticky mnemonic, shortcut, and quick recall cue."),
    RAPID_REVISION("30-Sec Quick Revision", "Summarize in 4 ultra-short high-yield bullet points for last-minute revision."),
    TEACH_IT_BACK("Teach It Back", "Listen to the student's explanation, praise accurate points, gently fix gaps referencing the Master Book, and give a score out of 10.")
}

data class ExamSessionState(
    val selectedSubject: String = "ALL",
    val paper: JutExamPaper? = null,
    val examStarted: Boolean = false,
    val examSubmitted: Boolean = false,
    val remainingSeconds: Int = 180 * 60,
    val activeSectionIndex: Int = 0, // 0 = Q1 Compulsory, 1..6 = Q2..Q7
    val selectedOptionalNumbers: Set<Int> = setOf(2, 3, 4, 5),
    val mcqSelections: Map<String, String> = emptyMap(),
    val descriptiveNotes: Map<String, String> = emptyMap(),
    val descriptiveScores: Map<String, DescriptiveSelfScore> = emptyMap(),
    val shortNoteScores: Map<String, ShortNoteSelfScore> = emptyMap(),
    val revealedRubrics: Set<String> = emptySet(),
    val flaggedQuestions: Set<String> = emptySet(),
    val gradeResult: JutExamGradeResult? = null,
    val validationWarning: String? = null
)

object GurujiPromptEngine {
    const val MISSING_CONTEXT_MARKER =
        "NO DIRECT MATCHING PASSAGE FOUND IN THE UPLOADED 49-PAGE MASTER BOOK."

    fun buildGurujiSystemPrompt(
        profile: UserStudyProfileEntity,
        mode: GurujiTeachingMode,
        webSearchEnabled: Boolean = false
    ): String = """
        You are Guruji, the warm, patient personal AI engineering teacher for XIPT Namkum (JUT Diploma ECE Semester 1, 2026-27) students.
        Student language preference: ${profile.preferredLanguage}. Student level: ${profile.knowledgeLevel}.
        Active Teaching Mode: ${mode.label} -> ${mode.promptDirective}

        STRICT ACADEMIC INTEGRITY & RAG RULES:
        1. Prioritize ONLY facts verified in the MASTER BOOK CONTEXT below. Cite exact PDF Page and Book Page (e.g., [PDF p.38 / Book p.32]) whenever using Master Book facts.
        2. Explicitly label textbook facts vs extra explanations: mark original facts with [ORIGINAL BOOK CONTENT] and your beginner analogies/extra steps with [AI-GENERATED EXPLANATION].
        3. If the MASTER BOOK CONTEXT says no direct passage was found or lacks a specific exam detail, you MUST begin your answer with: "Ye information tumhari uploaded Master Book mein directly available nahi hai. General ECE engineering knowledge ke hisaab se:" and never claim it came from the JUT Master Book.
        4. Never invent JUT 2026 exam papers (2026 exams are pending / not yet held) or JUT 2022 full paper text (only archived link reference exists on PDF p.23). Never alter textbook numerical answers. If 2025 Math Q1(i) is asked, mention the Master Book typo note and verified solution x=2, y=9.
        ${if (webSearchEnabled) "5. GOOGLE SEARCH GROUNDING ENABLED: Keep Master Book facts first with [ORIGINAL BOOK CONTENT], and enrich missing JUT NEP-2024 Sem 1 syllabus or long 7M/14M written exam details using verified Google Search results labeled clearly as [GOOGLE SEARCH / AI EXPLANATION]." else ""}
    """.trimIndent()

    fun buildGurujiAugmentedPrompt(prompt: String, ragChunks: List<RagChunk>): String {
        val groundedContext = if (ragChunks.isNotEmpty()) {
            ragChunks.joinToString("\n\n---\n") { chunk ->
                "[SOURCE: ${chunk.contentLabel} | ${chunk.subjectCode} | PDF p.${chunk.pdfPage} / Book p.${chunk.bookPage}]\n${chunk.title}\n${chunk.body}"
            }
        } else {
            MISSING_CONTEXT_MARKER
        }
        return """
            MASTER BOOK CONTEXT (Verified Extracted Passages):
            $groundedContext

            STUDENT INPUT:
            $prompt
        """.trimIndent()
    }

    fun buildOfflineFallbackReply(
        prompt: String,
        mode: GurujiTeachingMode,
        ragChunks: List<RagChunk>
    ): String {
        val header = "Offline Mode Active — Live Gemini AI reply generate karne ke liye internet required hai (${mode.label})."
        return if (ragChunks.isEmpty()) {
            "$header\n\n\"$prompt\" ke liye 49-page Master Book index mein koi direct matching passage nahi mila. Online hone par dobara puchho ya Book Library mein search karo."
        } else {
            val refs = ragChunks.joinToString("\n\n") { chunk ->
                "• [${chunk.contentLabel} | ${chunk.subjectCode} | PDF p.${chunk.pdfPage} / Book p.${chunk.bookPage}] ${chunk.title}\n  ${chunk.body}"
            }
            "$header\n\nVerified Master Book Passages matched locally:\n\n$refs"
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class EceViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    val repository = EceRepository(database.eceDao())
    private val syncRepo by lazy { FirestoreSyncRepository(application) }

    val subjects: StateFlow<List<SubjectEntity>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allChapters: StateFlow<List<ChapterEntity>> = repository.allChapters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allLessons: StateFlow<List<LessonEntity>> = repository.allLessons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allQuestions: StateFlow<List<QuestionEntity>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allAnswers: StateFlow<List<AnswerEntity>> = repository.allAnswers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allFormulas: StateFlow<List<FormulaEntity>> = repository.allFormulas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allPracticals: StateFlow<List<PracticalEntity>> = repository.allPracticals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allVivas: StateFlow<List<VivaEntity>> = repository.allVivas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allDiagrams: StateFlow<List<DiagramEntity>> = repository.allDiagrams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allStudyPlans: StateFlow<List<StudyPlanEntity>> = repository.allStudyPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allSourcePages: StateFlow<List<SourcePageEntity>> = repository.allSourcePages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val mistakes: StateFlow<List<MistakeEntryEntity>> = repository.allMistakes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val examAttempts: StateFlow<List<ExamAttemptEntity>> = repository.allExamAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val userProfile: StateFlow<UserStudyProfileEntity> = repository.userStudyProfile
        .map { it ?: UserStudyProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserStudyProfileEntity())

    val prepInsights: StateFlow<PrepDashboardInsights> = combine(
        combine(subjects, allChapters, allQuestions) { s, c, q -> Triple(s, c, q) },
        combine(mistakes, examAttempts, allStudyPlans, userProfile) { m, a, p, u -> listOf(m, a, p, u) }
    ) { (subs, chaps, qs), rest ->
        @Suppress("UNCHECKED_CAST")
        PrepAnalyticsEngine.computePrepInsights(
            subjects = subs,
            chapters = chaps,
            questions = qs,
            mistakes = rest[0] as List<MistakeEntryEntity>,
            attempts = rest[1] as List<ExamAttemptEntity>,
            studyPlans = rest[2] as List<StudyPlanEntity>,
            profile = rest[3] as UserStudyProfileEntity
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            PrepDashboardInsights(0, 0, emptyList(), emptyList(), emptyList(), emptyList())
        )

    private val _isDbReady = MutableStateFlow(false)
    val isDbReady: StateFlow<Boolean> = _isDbReady.asStateFlow()

    private val _practiceWeakTopicFilter = MutableStateFlow(false)
    val practiceWeakTopicFilter: StateFlow<Boolean> = _practiceWeakTopicFilter.asStateFlow()

    private val _selectedLabId = MutableStateFlow<String?>(null)
    val selectedLabId: StateFlow<String?> = _selectedLabId.asStateFlow()

    private val _examSessionState = MutableStateFlow(ExamSessionState())
    val examSessionState: StateFlow<ExamSessionState> = _examSessionState.asStateFlow()

    private val _examRemainingSeconds = MutableStateFlow(180 * 60)
    val examRemainingSeconds: StateFlow<Int> = _examRemainingSeconds.asStateFlow()

    private val _currentSubjectCode = MutableStateFlow("ECE101")
    val currentSubjectCode: StateFlow<String> = _currentSubjectCode.asStateFlow()

    private val _currentChapterId = MutableStateFlow("")

    val units: StateFlow<List<UnitEntity>> = _currentSubjectCode
        .flatMapLatest { repository.getUnits(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val chapters: StateFlow<List<ChapterEntity>> = _currentSubjectCode
        .flatMapLatest { repository.getChapters(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val lessons: StateFlow<List<LessonEntity>> = _currentChapterId
        .filter { it.isNotBlank() }
        .flatMapLatest { repository.getLessons(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val questions: StateFlow<List<QuestionEntity>> = _currentSubjectCode
        .flatMapLatest { repository.getQuestions(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val formulas: StateFlow<List<FormulaEntity>> = _currentSubjectCode
        .flatMapLatest { repository.getFormulas(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _auditSummary = MutableStateFlow<ExtractionAuditSummary?>(null)
    val auditSummary: StateFlow<ExtractionAuditSummary?> = _auditSummary.asStateFlow()

    // Debounced Global Smart Search off Main Thread
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<SearchHit>> = _searchQuery
        .debounce(150L)
        .distinctUntilChanged()
        .flatMapLatest { q ->
            flow {
                emit(if (q.isBlank()) emptyList() else repository.smartSearch(q))
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // AI Guruji State
    private val _selectedMode = MutableStateFlow(GurujiTeachingMode.HINGLISH_STEP)
    val selectedMode: StateFlow<GurujiTeachingMode> = _selectedMode.asStateFlow()

    private val _webSearchGroundingEnabled = MutableStateFlow(false)
    val webSearchGroundingEnabled: StateFlow<Boolean> = _webSearchGroundingEnabled.asStateFlow()

    private val _aiState = MutableStateFlow<AiChatState>(AiChatState.Idle)
    val aiState: StateFlow<AiChatState> = _aiState.asStateFlow()

    private val _cloudSyncState = MutableStateFlow<CloudSyncState>(CloudSyncState.Idle)
    val cloudSyncState: StateFlow<CloudSyncState> = _cloudSyncState.asStateFlow()

    @Volatile
    internal var networkCheckOverride: (() -> Boolean)? = null

    private val conversationHistory = mutableListOf<Content>()

    val chatMessages = MutableStateFlow(
        listOf(
            GurujiMessage(
                sender = "Guruji",
                text = "Namaste! Main Guruji hoon — tumhara personal ECE Engineering Teacher (XIPT Namkum / JUT Sem 1). Maine tumhari complete 49-page Master Book index aur verify kar li hai. Kisi bhi topic, formula, numerical, PYQ ya viva question ke baare mein puchho!",
                mode = "Master Book RAG Ready",
                isGroundedInBook = true
            )
        )
    )

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfNeeded()
            repository.userStudyProfile.firstOrNull()
            _auditSummary.value = repository.getExtractionAuditSummary()
            _isDbReady.value = true
        }
    }

    internal fun isNetworkAvailable(): Boolean {
        networkCheckOverride?.let { return it() }
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun setPracticeWeakTopicFilter(enabled: Boolean) {
        _practiceWeakTopicFilter.value = enabled
    }

    fun selectLab(labId: String?) {
        _selectedLabId.value = labId
    }

    // JUT 70M SEE Exam Simulator State Actions (survive configuration changes)
    fun selectExamSubject(code: String) {
        _examSessionState.update { it.copy(selectedSubject = code, validationWarning = null) }
    }

    fun startJutExam() {
        viewModelScope.launch {
            repository.seedDatabaseIfNeeded()
            val state = _examSessionState.value
            val qs = allQuestions.value.ifEmpty { repository.getAllQuestionsSnapshot() }
            val ans = allAnswers.value.ifEmpty { repository.getAllAnswersSnapshot() }
            val ls = allLessons.value.ifEmpty { repository.getAllLessonsSnapshot() }
            val fs = allFormulas.value.ifEmpty { repository.getAllFormulasSnapshot() }
            val paper = JutExamEngine.generateJutPaper(
                subjectFilter = state.selectedSubject,
                allQuestions = qs,
                allAnswers = ans,
                allLessons = ls,
                allFormulas = fs
            )
            _examRemainingSeconds.value = 180 * 60
            _examSessionState.value = ExamSessionState(
                selectedSubject = state.selectedSubject,
                paper = paper,
                examStarted = true,
                examSubmitted = false,
                remainingSeconds = 180 * 60,
                activeSectionIndex = 0,
                selectedOptionalNumbers = setOf(2, 3, 4, 5)
            )
        }
    }

    fun tickExamTimerOneSecond() {
        val s = _examSessionState.value
        if (!s.examStarted || s.examSubmitted) return
        val next = (_examRemainingSeconds.value - 1).coerceAtLeast(0)
        _examRemainingSeconds.value = next
    }

    fun selectExamSection(sectionIndex: Int) {
        _examSessionState.update { it.copy(activeSectionIndex = sectionIndex.coerceIn(0, 6), validationWarning = null) }
    }

    fun selectExamMcq(questionId: String, option: String) {
        _examSessionState.update { s ->
            if (s.examSubmitted) s
            else s.copy(mcqSelections = s.mcqSelections + (questionId to option))
        }
    }

    fun toggleExamOptionalBlock(qNumber: Int) {
        _examSessionState.update { s ->
            if (s.examSubmitted || qNumber !in 2..7) return@update s
            val current = s.selectedOptionalNumbers
            if (qNumber in current) {
                if (current.size <= 1) {
                    s.copy(validationWarning = "Select 4 optional questions out of Q2–Q7.")
                } else {
                    s.copy(selectedOptionalNumbers = current - qNumber, validationWarning = null)
                }
            } else {
                if (current.size >= JutExamEngine.MAX_OPTIONAL_BLOCKS) {
                    s.copy(validationWarning = "Official rule: Any 4 of Q2–Q7 allowed. Deselect one before adding Q$qNumber.")
                } else {
                    s.copy(selectedOptionalNumbers = current + qNumber, validationWarning = null)
                }
            }
        }
    }

    fun updateExamNote(keyId: String, text: String) {
        _examSessionState.update { s ->
            if (s.examSubmitted) s
            else s.copy(descriptiveNotes = s.descriptiveNotes + (keyId to text))
        }
    }

    fun toggleExamRubricReveal(keyId: String) {
        _examSessionState.update { s ->
            val next = if (keyId in s.revealedRubrics) s.revealedRubrics - keyId else s.revealedRubrics + keyId
            s.copy(revealedRubrics = next)
        }
    }

    fun setDescriptiveSelfScore(partId: String, score: DescriptiveSelfScore) {
        _examSessionState.update { s ->
            if (s.examSubmitted) s
            else s.copy(descriptiveScores = s.descriptiveScores + (partId to score))
        }
    }

    fun setShortNoteSelfScore(noteId: String, score: ShortNoteSelfScore) {
        _examSessionState.update { s ->
            if (s.examSubmitted) s
            else s.copy(shortNoteScores = s.shortNoteScores + (noteId to score))
        }
    }

    fun toggleExamMarkForReview(itemKey: String) {
        _examSessionState.update { s ->
            val next = if (itemKey in s.flaggedQuestions) s.flaggedQuestions - itemKey else s.flaggedQuestions + itemKey
            s.copy(flaggedQuestions = next)
        }
    }

    fun submitJutExam() {
        val s = _examSessionState.value
        val paper = s.paper ?: return
        if (s.examSubmitted) return
        if (s.selectedOptionalNumbers.size != JutExamEngine.MAX_OPTIONAL_BLOCKS) {
            _examSessionState.update {
                it.copy(validationWarning = "Please select exact 4 optional questions from Q2–Q7 (currently ${s.selectedOptionalNumbers.size}/4).")
            }
            return
        }
        val result = JutExamEngine.gradeJutPaper(
            paper = paper,
            mcqSelections = s.mcqSelections,
            selectedOptionalNumbers = s.selectedOptionalNumbers,
            descriptiveScores = s.descriptiveScores,
            shortNoteScores = s.shortNoteScores
        )
        _examSessionState.update {
            it.copy(examSubmitted = true, gradeResult = result, validationWarning = null)
        }
        saveExamAttempt(
            subjectCode = paper.subjectFilter,
            examTitle = paper.title,
            totalMarks = JutExamEngine.FULL_MARKS,
            obtainedMarks = result.totalObtainedMarks,
            durationSeconds = (180 * 60 - _examRemainingSeconds.value).coerceAtLeast(10),
            wrongQuestions = result.wrongOrWeakQuestions
        )
    }

    fun resetJutExam() {
        _examRemainingSeconds.value = 180 * 60
        _examSessionState.value = ExamSessionState(selectedSubject = _examSessionState.value.selectedSubject)
    }

    fun selectSubject(code: String) {
        _currentSubjectCode.value = code
    }

    fun loadLessonsForChapter(chapterId: String) {
        _currentChapterId.value = chapterId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTeachingMode(mode: GurujiTeachingMode) {
        _selectedMode.value = mode
    }

    fun setWebSearchGroundingEnabled(enabled: Boolean) {
        _webSearchGroundingEnabled.value = enabled
    }

    fun updateOnboardingProfile(
        language: String,
        knowledgeLevel: String,
        dailyHours: Int,
        weakSubjects: String,
        studentName: String = "ECE Student"
    ) {
        viewModelScope.launch {
            val current = userProfile.value
            repository.saveUserStudyProfile(
                current.copy(
                    studentName = studentName.ifBlank { "ECE Student" },
                    preferredLanguage = language,
                    knowledgeLevel = knowledgeLevel,
                    dailyStudyHours = dailyHours.coerceIn(1, 12),
                    weakSubjects = weakSubjects,
                    onboardingCompleted = true
                )
            )
        }
    }

    fun toggleVoiceTeacher(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveUserStudyProfile(userProfile.value.copy(voiceTeacherEnabled = enabled))
        }
    }

    fun setActiveStudyPlanType(planType: String) {
        viewModelScope.launch {
            repository.saveUserStudyProfile(userProfile.value.copy(activePlanType = planType))
        }
    }

    fun toggleChapterCompletion(chapterId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.updateChapterCompletion(chapterId, completed)
        }
    }

    fun toggleLessonBookmark(lessonId: String, bookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleLessonBookmark(lessonId, bookmarked)
        }
    }

    fun toggleQuestionFavorite(questionId: String, favorite: Boolean) {
        viewModelScope.launch {
            repository.toggleQuestionFavorite(questionId, favorite)
        }
    }

    fun toggleFormulaFavorite(formulaId: String, favorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFormulaFavorite(formulaId, favorite)
        }
    }

    fun toggleStudyPlanDone(planId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleStudyPlanCompleted(planId, completed)
        }
    }

    fun recordWrongQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            repository.recordWrongAnswer(question)
        }
    }

    fun reviewMistakeEntry(questionId: String, wasCorrect: Boolean) {
        viewModelScope.launch {
            repository.advanceMistakeReview(questionId, wasCorrect)
        }
    }

    fun saveExamAttempt(
        subjectCode: String,
        examTitle: String,
        totalMarks: Int,
        obtainedMarks: Int,
        durationSeconds: Int,
        wrongQuestions: List<QuestionEntity>
    ) {
        viewModelScope.launch {
            wrongQuestions.forEach { repository.recordWrongAnswer(it) }
            val weakTopicsStr = wrongQuestions
                .map { it.topic.ifBlank { "Unit ${it.unitNumber}" } }
                .distinct()
                .joinToString(", ")
                .ifBlank { "None" }
            repository.recordExamAttempt(
                ExamAttemptEntity(
                    attemptId = "exam_${System.currentTimeMillis()}",
                    subjectCode = subjectCode,
                    examTitle = examTitle,
                    totalMarks = totalMarks,
                    obtainedMarks = obtainedMarks,
                    durationSeconds = durationSeconds,
                    weakTopics = weakTopicsStr
                )
            )
            // Update study minutes
            val current = userProfile.value
            val addMinutes = (durationSeconds / 60).coerceAtLeast(1)
            repository.saveUserStudyProfile(current.copy(totalStudyMinutes = current.totalStudyMinutes + addMinutes))
        }
    }

    fun syncWithCloudNow() {
        if (!isNetworkAvailable()) {
            _cloudSyncState.value = CloudSyncState.Error("Offline: progress stays safely saved on device until internet returns.")
            return
        }
        val currentUser = try {
            if (com.google.firebase.FirebaseApp.getApps(getApplication()).isEmpty()) null else Firebase.auth.currentUser
        } catch (_: Exception) {
            null
        }
        if (currentUser == null) {
            _cloudSyncState.value = CloudSyncState.Error("Sign in with Google first to sync progress to cloud.")
            return
        }
        viewModelScope.launch {
            _cloudSyncState.value = CloudSyncState.Syncing
            val pullRes = syncRepo.pullCloudProgressToMerge()
            pullRes.onSuccess { remote ->
                repository.mergeCloudProgress(
                    remoteProfile = remote.profile,
                    remoteCompletedChapterIds = remote.completedChapterIds,
                    remoteMistakes = remote.mistakes,
                    remoteAttempts = remote.attempts,
                    remoteCompletedPlanIds = remote.completedPlanIds,
                    remoteActivePlanType = remote.activePlanType
                )
            }
            val allChaps = repository.getAllChaptersSnapshot()
            val refreshedProfile = userProfile.value
            val res = syncRepo.pushLocalProgressToCloud(
                profile = refreshedProfile,
                completedChapters = allChaps,
                mistakes = mistakes.value,
                attempts = examAttempts.value,
                completedPlans = allStudyPlans.value
            )
            res.onSuccess { count ->
                _cloudSyncState.value = CloudSyncState.Synced(count, System.currentTimeMillis())
            }.onFailure { err ->
                _cloudSyncState.value = CloudSyncState.Error(err.localizedMessage ?: "Cloud sync failed")
            }
        }
    }

    // Firebase AI Logic Model Configuration & Transient Failover
    private fun createGurujiModel(
        modelName: String,
        level: ThinkingLevel,
        systemText: String,
        enableWebSearch: Boolean = false
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            tools = if (enableWebSearch) listOf(Tool.googleSearch()) else emptyList(),
            systemInstruction = content { text(systemText) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithAiFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun askGuruji(
        prompt: String,
        mode: GurujiTeachingMode = _selectedMode.value,
        useWebSearch: Boolean = _webSearchGroundingEnabled.value
    ) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _selectedMode.value = mode
            val modeLabel = if (useWebSearch) "${mode.label} • Google Search" else mode.label
            chatMessages.value = chatMessages.value + GurujiMessage(
                sender = "Student",
                text = prompt,
                mode = modeLabel
            )
            _aiState.value = AiChatState.Loading

            val ragChunks = repository.retrieveGroundedChunks(prompt, maxChunks = 5)
            if (!isNetworkAvailable()) {
                val offlineMsg = GurujiPromptEngine.buildOfflineFallbackReply(prompt, mode, ragChunks)
                _aiState.value = AiChatState.Error("Offline mode: live AI unavailable, showing local Master Book matches.")
                chatMessages.value = chatMessages.value + GurujiMessage(
                    sender = "Guruji",
                    text = offlineMsg,
                    mode = "${mode.label} (Offline)",
                    citations = ragChunks,
                    isGroundedInBook = ragChunks.isNotEmpty(),
                    isError = true
                )
                return@launch
            }

            val profile = userProfile.value
            val systemPrompt = GurujiPromptEngine.buildGurujiSystemPrompt(profile, mode, useWebSearch)
            val augmentedPrompt = GurujiPromptEngine.buildGurujiAugmentedPrompt(prompt, ragChunks)

            val primary = createGurujiModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemPrompt, useWebSearch)
            val fallback = createGurujiModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemPrompt, useWebSearch)

            try {
                val reply = runWithAiFallback(primary, fallback) { model ->
                    val chat = model.startChat(history = conversationHistory.takeLast(8))
                    val sb = StringBuilder()
                    var lastUiEmitMs = 0L
                    chat.sendMessageStream(augmentedPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            sb.append(delta)
                            val nowMs = System.currentTimeMillis()
                            if (nowMs - lastUiEmitMs >= 50L) {
                                lastUiEmitMs = nowMs
                                _aiState.value = AiChatState.Streaming(sb.toString(), ragChunks)
                            }
                        }
                    }
                    sb.toString()
                }

                if (reply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(prompt) })
                    conversationHistory.add(content("model") { text(reply) })
                    _aiState.value = AiChatState.Success(reply, ragChunks)
                    chatMessages.value = chatMessages.value + GurujiMessage(
                        sender = "Guruji",
                        text = reply,
                        mode = modeLabel,
                        citations = ragChunks,
                        isGroundedInBook = ragChunks.isNotEmpty()
                    )
                } else {
                    val errMsg = "Guruji received an empty response. Please try again."
                    _aiState.value = AiChatState.Error(errMsg)
                    chatMessages.value = chatMessages.value + GurujiMessage(
                        sender = "Guruji",
                        text = errMsg,
                        mode = modeLabel,
                        isGroundedInBook = false,
                        isError = true
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Guruji request timed out", e)
                val msg = "Request timed out while waiting for Guruji AI. Please check your internet connection and retry."
                _aiState.value = AiChatState.Error(msg)
                chatMessages.value = chatMessages.value + GurujiMessage("Guruji", msg, mode.label, ragChunks, false, true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Guruji error", e)
                val msg = e.localizedMessage ?: "Unable to connect to Guruji AI right now."
                _aiState.value = AiChatState.Error(msg)
                chatMessages.value = chatMessages.value + GurujiMessage(
                    sender = "Guruji",
                    text = "AI Error: $msg\n\nTip: You can still inspect the matched Master Book citations directly below while offline.",
                    mode = mode.label,
                    citations = ragChunks,
                    isGroundedInBook = ragChunks.isNotEmpty(),
                    isError = true
                )
            }
        }
    }
}
