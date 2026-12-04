package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max

data class SearchHit(
    val id: String,
    val title: String,
    val subtitle: String,
    val subjectCode: String,
    val hitType: String, // LESSON, FORMULA, QUESTION, PRACTICAL, VIVA, PAGE
    val sourcePdfPage: Int,
    val sourceBookPage: String,
    val contentLabel: String,
    val targetChapterId: String = "",
    val targetLabId: String = ""
)

data class RagChunk(
    val id: String,
    val title: String,
    val subjectCode: String,
    val pdfPage: Int,
    val bookPage: String,
    val contentLabel: String,
    val body: String,
    val score: Int
)

data class ExtractionAuditSummary(
    val totalPdfPages: Int,
    val verifiedContentPages: Int,
    val blankPagesCount: Int,
    val typoFlaggedCount: Int,
    val subjectsCount: Int,
    val unitsCount: Int,
    val chaptersCount: Int,
    val topicsCount: Int,
    val lessonsCount: Int,
    val questionsCount: Int,
    val answersCount: Int,
    val formulasCount: Int,
    val practicalsCount: Int,
    val vivasCount: Int,
    val diagramsCount: Int,
    val studyPlansCount: Int
)

data class ReferentialIntegrityReport(
    val isHealthy: Boolean,
    val missingSubjectRefs: Int,
    val orphanTopicRefs: Int,
    val orphanLessonRefs: Int,
    val orphanAnswerRefs: Int,
    val missingPageNumbers: List<Int>,
    val blankRequiredFieldsCount: Int
)

class EceRepository(private val dao: EceDao) {

    companion object {
        const val CURRENT_CONTENT_VERSION = 4
        private const val MAX_RAG_BODY_CHARS = 420

        private val HINGLISH_SYNONYMS = mapOf(
            "avalanche" to listOf("zener", "breakdown", "reverse"),
            "zener" to listOf("avalanche", "regulator", "breakdown"),
            "rectifier" to listOf("bridge", "half-wave", "ripple", "diode", "hwr", "fwr"),
            "matrix" to listOf("determinant", "inverse", "cramer", "eigenvalue", "singular", "adjoint"),
            "matrices" to listOf("matrix", "determinant", "cramer", "adjoint"),
            "differentiation" to listOf("derivative", "calculus", "maxima", "minima"),
            "integration" to listOf("integral", "liate", "area", "calculus"),
            "bjt" to listOf("transistor", "emitter", "collector", "base", "ce", "saturation"),
            "resistor" to listOf("color", "band", "ohm", "resistance", "ldr"),
            "soldering" to listOf("pcb", "flux", "esd", "desoldering"),
            "laser" to listOf("he-ne", "632.8", "population", "inversion"),
            "battery" to listOf("lead-acid", "dry", "cell", "electrolysis", "faraday"),
            "bakelite" to listOf("thermosetting", "polymer", "vulcanization"),
            "fiber" to listOf("optical", "tir", "numerical", "aperture"),
            "corrosion" to listOf("rust", "galvanization", "zeolite", "electrochemical"),
            "hindi" to listOf("hinglish", "definition"),
            "formula" to listOf("equation", "si", "unit"),
            "2026" to listOf("pending", "pyq", "exam"),
            "2022" to listOf("link", "archived", "pyq"),
            "2023" to listOf("partial", "aec01", "pyq"),
            "lab" to listOf("practical", "experiment", "viva"),
            "syllabus" to listOf("unit", "nep", "credits", "weightage")
        )
    }

    val allSubjects: Flow<List<SubjectEntity>> = dao.getAllSubjects()
    val allChapters: Flow<List<ChapterEntity>> = dao.getAllChapters()
    val allLessons: Flow<List<LessonEntity>> = dao.getAllLessons()
    val allQuestions: Flow<List<QuestionEntity>> = dao.getAllQuestions()
    val allAnswers: Flow<List<AnswerEntity>> = dao.getAllAnswers()
    val allFormulas: Flow<List<FormulaEntity>> = dao.getAllFormulas()
    val allPracticals: Flow<List<PracticalEntity>> = dao.getAllPracticals()
    val allVivas: Flow<List<VivaEntity>> = dao.getAllVivas()
    val allDiagrams: Flow<List<DiagramEntity>> = dao.getAllDiagrams()
    val allStudyPlans: Flow<List<StudyPlanEntity>> = dao.getAllStudyPlans()
    val allSourcePages: Flow<List<SourcePageEntity>> = dao.getAllSourcePages()
    val allMistakes: Flow<List<MistakeEntryEntity>> = dao.getAllMistakes()
    val allExamAttempts: Flow<List<ExamAttemptEntity>> = dao.getAllExamAttempts()
    val userStudyProfile: Flow<UserStudyProfileEntity?> = dao.getUserStudyProfile()

    fun getUnits(code: String): Flow<List<UnitEntity>> = dao.getUnitsForSubject(code)
    fun getChapters(code: String): Flow<List<ChapterEntity>> = dao.getChaptersForSubject(code)
    suspend fun getAllChaptersSnapshot(): List<ChapterEntity> = dao.getAllChaptersOnce()
    suspend fun getAllQuestionsSnapshot(): List<QuestionEntity> = dao.getAllQuestionsOnce()
    suspend fun getAllAnswersSnapshot(): List<AnswerEntity> = dao.getAllAnswersOnce()
    suspend fun getAllLessonsSnapshot(): List<LessonEntity> = dao.getAllLessonsOnce()
    suspend fun getAllFormulasSnapshot(): List<FormulaEntity> = dao.getAllFormulasOnce()
    fun getLessons(chapId: String): Flow<List<LessonEntity>> = dao.getLessonsForChapter(chapId)
    fun getQuestions(code: String): Flow<List<QuestionEntity>> = dao.getQuestionsForSubject(code)
    fun getFormulas(code: String): Flow<List<FormulaEntity>> = dao.getFormulasForSubject(code)
    fun getStudyPlans(type: String): Flow<List<StudyPlanEntity>> = dao.getStudyPlansByType(type)

    private val shortTokenRegexCache = ConcurrentHashMap<String, Regex>()

    suspend fun seedDatabaseIfNeeded() = withContext(Dispatchers.IO) {
        val meta = dao.getImportMetadata()
        val existingPages = dao.getAllSourcePagesOnce()
        if (meta != null && meta.contentVersion >= CURRENT_CONTENT_VERSION && existingPages.size >= 49) {
            return@withContext
        }

        val allChapters = MasterBookMathData.chapters +
            MasterBookScienceData.chapters +
            MasterBookEceAndLabsData.chapters

        val allTopics = MasterBookMathData.topics +
            MasterBookScienceData.topics +
            MasterBookEceAndLabsData.topics

        val allLessonsList = MasterBookMathData.lessons +
            MasterBookScienceData.lessons +
            MasterBookEceAndLabsData.lessons

        val allQuestionsList = MasterBookMathData.questions +
            MasterBookScienceData.questions +
            MasterBookEceAndLabsData.questions

        val allAnswersList = MasterBookMathData.answers +
            MasterBookScienceData.answers +
            MasterBookEceAndLabsData.answers

        val allFormulasList = MasterBookMathData.formulas +
            MasterBookScienceData.formulas +
            MasterBookEceAndLabsData.formulas

        dao.performSafeContentImport(
            version = CURRENT_CONTENT_VERSION,
            subjects = MasterBookIndexData.subjects,
            units = MasterBookIndexData.units,
            chapters = allChapters,
            topics = allTopics,
            lessons = allLessonsList,
            questions = allQuestionsList,
            answers = allAnswersList,
            formulas = allFormulasList,
            practicals = MasterBookEceAndLabsData.practicals,
            vivas = MasterBookEceAndLabsData.vivas,
            diagrams = MasterBookIndexData.diagrams,
            studyPlans = MasterBookIndexData.studyPlans,
            sourcePages = MasterBookIndexData.sourcePages
        )

        if (dao.getUserStudyProfileOnce() == null) {
            dao.upsertUserStudyProfile(UserStudyProfileEntity())
        }
    }

    suspend fun updateChapterCompletion(chapId: String, completed: Boolean) {
        dao.updateChapterCompletion(chapId, completed)
        dao.refreshSubjectCompletedUnits()
    }

    suspend fun toggleLessonBookmark(lessonId: String, bookmarked: Boolean) {
        dao.updateLessonBookmark(lessonId, bookmarked)
    }

    suspend fun updateLessonMastery(lessonId: String, score: Int) {
        dao.updateLessonMastery(lessonId, score.coerceIn(0, 100))
    }

    suspend fun toggleQuestionFavorite(id: String, fav: Boolean) {
        dao.updateQuestionFavorite(id, fav)
    }

    suspend fun toggleFormulaFavorite(id: String, fav: Boolean) {
        dao.updateFormulaFavorite(id, fav)
    }

    suspend fun toggleStudyPlanCompleted(planId: String, completed: Boolean) {
        dao.updateStudyPlanCompletion(planId, completed)
    }

    suspend fun saveUserStudyProfile(profile: UserStudyProfileEntity) {
        dao.upsertUserStudyProfile(profile)
    }

    // Mistake Book & Spaced Repetition (1 -> 3 -> 7 -> 14 -> 30 days)
    suspend fun recordWrongAnswer(question: QuestionEntity) {
        val existing = dao.getMistakeById(question.questionId)
        val now = System.currentTimeMillis()
        val updated = if (existing == null) {
            MistakeEntryEntity(
                questionId = question.questionId,
                subjectCode = question.subjectCode,
                topic = question.topic.ifBlank { "Unit ${question.unitNumber}" },
                questionText = question.questionText,
                correctAnswer = question.correctAnswer,
                wrongCount = 1,
                reviewIntervalDays = 1,
                nextReviewAtMillis = now + 86_400_000L,
                resolved = false,
                updatedAtMillis = now
            )
        } else {
            existing.copy(
                wrongCount = existing.wrongCount + 1,
                reviewIntervalDays = 1,
                nextReviewAtMillis = now + 86_400_000L,
                resolved = false,
                updatedAtMillis = now
            )
        }
        dao.upsertMistake(updated)
    }

    suspend fun advanceMistakeReview(questionId: String, wasCorrect: Boolean) {
        val existing = dao.getMistakeById(questionId) ?: return
        val now = System.currentTimeMillis()
        val nextDays = if (!wasCorrect) 1 else when (existing.reviewIntervalDays) {
            1 -> 3
            3 -> 7
            7 -> 14
            else -> 30
        }
        val resolved = wasCorrect && existing.reviewIntervalDays >= 30
        dao.upsertMistake(
            existing.copy(
                wrongCount = if (wasCorrect) existing.wrongCount else existing.wrongCount + 1,
                reviewIntervalDays = nextDays,
                nextReviewAtMillis = now + nextDays * 86_400_000L,
                resolved = resolved,
                updatedAtMillis = now
            )
        )
    }

    suspend fun recordExamAttempt(attempt: ExamAttemptEntity) {
        dao.insertExamAttempt(attempt)
    }

    suspend fun mergeCloudProgress(
        remoteProfile: com.example.firebase.CloudUserProfile?,
        remoteCompletedChapterIds: Set<String>,
        remoteMistakes: List<com.example.firebase.CloudMistakeRecord>,
        remoteAttempts: List<com.example.firebase.CloudExamAttemptRecord>,
        remoteCompletedPlanIds: Set<String>,
        remoteActivePlanType: String?
    ) {
        // 1. Merge completed chapters (union: never erase local completions)
        val localChapters = dao.getAllChaptersOnce()
        localChapters.forEach { ch ->
            if (!ch.isCompleted && ch.chapterId in remoteCompletedChapterIds) {
                dao.updateChapterCompletion(ch.chapterId, true)
            }
        }
        dao.refreshSubjectCompletedUnits()

        // 2. Merge completed study plans (union)
        val localPlans = dao.getAllStudyPlansOnce()
        localPlans.forEach { p ->
            if (!p.isCompleted && p.planId in remoteCompletedPlanIds) {
                dao.updateStudyPlanCompletion(p.planId, true)
            }
        }

        // 3. Merge Mistake Book SRS entries
        val localMistakesById = dao.getAllMistakesOnce().associateBy { it.questionId }
        val questionsById = dao.getAllQuestionsOnce().associateBy { it.questionId }
        remoteMistakes.forEach { rm ->
            val local = localMistakesById[rm.questionId]
            if (local == null) {
                val q = questionsById[rm.questionId]
                dao.upsertMistake(
                    MistakeEntryEntity(
                        questionId = rm.questionId,
                        subjectCode = rm.subjectCode,
                        topic = rm.topic,
                        questionText = q?.questionText ?: "Question ${rm.questionId} (${rm.topic})",
                        correctAnswer = q?.correctAnswer ?: "See Master Book solution",
                        wrongCount = rm.wrongCount,
                        reviewIntervalDays = rm.reviewIntervalDays,
                        nextReviewAtMillis = rm.nextReviewAtMillis,
                        resolved = rm.resolved,
                        updatedAtMillis = rm.updatedAtMillis
                    )
                )
            } else if (rm.wrongCount > local.wrongCount || rm.reviewIntervalDays > local.reviewIntervalDays) {
                dao.upsertMistake(
                    local.copy(
                        wrongCount = maxOf(local.wrongCount, rm.wrongCount),
                        reviewIntervalDays = maxOf(local.reviewIntervalDays, rm.reviewIntervalDays),
                        nextReviewAtMillis = maxOf(local.nextReviewAtMillis, rm.nextReviewAtMillis),
                        resolved = local.resolved || rm.resolved,
                        updatedAtMillis = maxOf(local.updatedAtMillis, rm.updatedAtMillis)
                    )
                )
            }
        }

        // 4. Merge missing Exam Attempts
        val localAttemptIds = dao.getAllExamAttemptsOnce().mapTo(HashSet()) { it.attemptId }
        remoteAttempts.forEach { ra ->
            if (ra.attemptId !in localAttemptIds) {
                dao.insertExamAttempt(
                    ExamAttemptEntity(
                        attemptId = ra.attemptId,
                        subjectCode = ra.subjectCode,
                        examTitle = ra.examTitle,
                        totalMarks = ra.totalMarks,
                        obtainedMarks = ra.obtainedMarks,
                        durationSeconds = ra.durationSeconds,
                        weakTopics = ra.weakTopics.joinToString(", ").ifBlank { "None" },
                        timestampMillis = ra.timestampMillis
                    )
                )
            }
        }

        // 5. Merge UserStudyProfile non-destructively
        val localProfile = dao.getUserStudyProfileOnce() ?: UserStudyProfileEntity()
        if (remoteProfile != null) {
            val mergedWeak = (localProfile.weakSubjects.split(",") + remoteProfile.weakSubjects)
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(",")
            dao.upsertUserStudyProfile(
                localProfile.copy(
                    studentName = if (localProfile.studentName == "ECE Student" && remoteProfile.displayName.isNotBlank()) remoteProfile.displayName else localProfile.studentName,
                    streakDays = maxOf(localProfile.streakDays, remoteProfile.streakDays),
                    totalStudyMinutes = maxOf(localProfile.totalStudyMinutes, remoteProfile.totalStudyMinutes),
                    onboardingCompleted = localProfile.onboardingCompleted || remoteProfile.onboardingCompleted,
                    weakSubjects = mergedWeak.ifBlank { localProfile.weakSubjects },
                    activePlanType = remoteActivePlanType?.takeIf { it in listOf("30_DAY", "15_DAY", "7_DAY") } ?: localProfile.activePlanType
                )
            )
        }
    }

    suspend fun getExtractionAuditSummary(): ExtractionAuditSummary {
        val pages = dao.getAllSourcePagesOnce()
        val blankCount = pages.count { it.extractionStatus == VerificationStatus.BLANK_PAGE }
        val typoCount = pages.count { it.extractionStatus == VerificationStatus.TYPO_FLAGGED }
        return ExtractionAuditSummary(
            totalPdfPages = pages.size,
            verifiedContentPages = pages.size - blankCount,
            blankPagesCount = blankCount,
            typoFlaggedCount = typoCount,
            subjectsCount = dao.getAllSubjectsOnce().size,
            unitsCount = dao.getAllUnitsOnce().size,
            chaptersCount = dao.getAllChaptersOnce().size,
            topicsCount = dao.getAllTopicsOnce().size,
            lessonsCount = dao.getAllLessonsOnce().size,
            questionsCount = dao.getAllQuestionsOnce().size,
            answersCount = dao.getAllAnswersOnce().size,
            formulasCount = dao.getAllFormulasOnce().size,
            practicalsCount = dao.getAllPracticalsOnce().size,
            vivasCount = dao.getAllVivasOnce().size,
            diagramsCount = dao.getAllDiagramsOnce().size,
            studyPlansCount = dao.getAllStudyPlansOnce().size
        )
    }

    suspend fun verifyReferentialIntegrity(): ReferentialIntegrityReport {
        val subjectCodes = dao.getAllSubjectsOnce().mapTo(HashSet()) { it.subjectCode }
        val chapters = dao.getAllChaptersOnce()
        val chapterIds = chapters.mapTo(HashSet()) { it.chapterId }
        val topics = dao.getAllTopicsOnce()
        val lessons = dao.getAllLessonsOnce()
        val questions = dao.getAllQuestionsOnce()
        val questionIds = questions.mapTo(HashSet()) { it.questionId }
        val answers = dao.getAllAnswersOnce()
        val formulas = dao.getAllFormulasOnce()
        val practicals = dao.getAllPracticalsOnce()
        val vivas = dao.getAllVivasOnce()
        val pages = dao.getAllSourcePagesOnce().mapTo(HashSet()) { it.pdfPage }

        val missingSubRefs = chapters.count { it.subjectCode !in subjectCodes } +
            questions.count { it.subjectCode !in subjectCodes } +
            formulas.count { it.subjectCode !in subjectCodes }
        val orphanTopics = topics.count { it.chapterId !in chapterIds }
        val orphanLessons = lessons.count { it.chapterId !in chapterIds }
        val orphanAnswers = answers.count { it.questionId !in questionIds }
        val missingPages = (1..49).filter { it !in pages }
        val blankFields = lessons.count { it.title.isBlank() || it.formalDefinition.isBlank() } +
            questions.count { it.questionText.isBlank() || it.correctAnswer.isBlank() } +
            formulas.count { it.title.isBlank() || it.formulaExpression.isBlank() } +
            practicals.count { it.experimentName.isBlank() || it.aim.isBlank() } +
            vivas.count { it.question.isBlank() || it.answer.isBlank() }

        val healthy = missingSubRefs == 0 && orphanTopics == 0 && orphanLessons == 0 &&
            orphanAnswers == 0 && missingPages.isEmpty() && blankFields == 0

        return ReferentialIntegrityReport(
            isHealthy = healthy,
            missingSubjectRefs = missingSubRefs,
            orphanTopicRefs = orphanTopics,
            orphanLessonRefs = orphanLessons,
            orphanAnswerRefs = orphanAnswers,
            missingPageNumbers = missingPages,
            blankRequiredFieldsCount = blankFields
        )
    }

    private fun compactChunkBody(raw: String): String {
        val clean = raw.trim().replace(Regex("\\s+"), " ")
        return if (clean.length <= MAX_RAG_BODY_CHARS) clean else clean.take(MAX_RAG_BODY_CHARS - 3) + "..."
    }

    // Deterministic Local RAG Retriever over Master Book Knowledge Base
    suspend fun retrieveGroundedChunks(query: String, maxChunks: Int = 5): List<RagChunk> = withContext(Dispatchers.Default) {
        val tokens = tokenizeQuery(query)
        if (tokens.isEmpty()) return@withContext emptyList()
        val minHits = if (extractBaseTokens(query).size >= 2) 2 else 1

        val candidates = mutableListOf<RagChunk>()

        dao.getAllUnitsOnce().forEach { u ->
            val searchable = "${u.subjectCode} unit ${u.unitNumber} ${u.unitTitle} ${u.officialSyllabusTopics} syllabus nep"
            val score = scoreText(searchable, tokens, minHits)
            if (score > 0) {
                candidates.add(
                    RagChunk(
                        id = u.unitId,
                        title = "${u.subjectCode} Unit ${u.unitNumber}: ${u.unitTitle}",
                        subjectCode = u.subjectCode,
                        pdfPage = u.sourcePdfPage,
                        bookPage = u.sourceBookPage,
                        contentLabel = ContentLabel.ORIGINAL_BOOK,
                        body = compactChunkBody("Official Topics: ${u.officialSyllabusTopics}"),
                        score = score + 1
                    )
                )
            }
        }

        dao.getAllLessonsOnce().forEach { l ->
            val searchable = "${l.subjectCode} unit ${l.unitNumber} ${l.title} ${l.formalDefinition} ${l.formula} ${l.hinglishExplanation} ${l.workedExample}"
            val score = scoreText(searchable, tokens, minHits)
            if (score > 0) {
                candidates.add(
                    RagChunk(
                        id = l.lessonId,
                        title = l.title,
                        subjectCode = l.subjectCode,
                        pdfPage = l.sourcePdfPage,
                        bookPage = l.sourceBookPage,
                        contentLabel = l.contentLabel,
                        body = compactChunkBody("Definition: ${l.formalDefinition} | Formula: ${l.formula} | Worked Example: ${l.workedExample} | Exam Tip: ${l.examTip}"),
                        score = score + 2
                    )
                )
            }
        }

        dao.getAllFormulasOnce().forEach { f ->
            val searchable = "${f.subjectCode} unit ${f.unitNumber} ${f.title} ${f.formulaExpression} ${f.symbolMeanings} ${f.siUnit}"
            val score = scoreText(searchable, tokens, minHits)
            if (score > 0) {
                candidates.add(
                    RagChunk(
                        id = f.formulaId,
                        title = "Formula: ${f.title}",
                        subjectCode = f.subjectCode,
                        pdfPage = f.sourcePdfPage,
                        bookPage = f.sourceBookPage,
                        contentLabel = f.contentLabel,
                        body = compactChunkBody("${f.formulaExpression} (${f.symbolMeanings}, SI: ${f.siUnit})"),
                        score = score + 1
                    )
                )
            }
        }

        val answersByQ = dao.getAllAnswersOnce().associateBy { it.questionId }
        dao.getAllQuestionsOnce().forEach { q ->
            val linkedAns = answersByQ[q.questionId]
            val searchable = "${q.subjectCode} ${q.year.orEmpty()} ${q.topic} ${q.questionText} ${q.correctAnswer} ${q.explanation} ${q.discrepancyNote} ${linkedAns?.stepByStepSolution.orEmpty()}"
            val score = scoreText(searchable, tokens, minHits)
            if (score > 0) {
                val solutionText = linkedAns?.let { " | Steps: ${it.stepByStepSolution}" } ?: ""
                val noteText = q.discrepancyNote.takeIf { it.isNotBlank() }?.let { " | Book Note: $it" } ?: ""
                candidates.add(
                    RagChunk(
                        id = q.questionId,
                        title = "${q.year ?: q.questionType} Question (${q.topic})",
                        subjectCode = q.subjectCode,
                        pdfPage = q.sourcePdfPage,
                        bookPage = q.sourceBookPage,
                        contentLabel = q.contentLabel,
                        body = compactChunkBody("Q: ${q.questionText} | Answer: ${q.correctAnswer} | Note: ${q.explanation}$solutionText$noteText"),
                        score = score + if (q.discrepancyNote.isNotBlank()) 2 else 0
                    )
                )
            }
        }

        dao.getAllPracticalsOnce().forEach { p ->
            val searchable = "${p.labCourseCode} ${p.experimentName} ${p.aim} ${p.theory} ${p.procedure} ${p.vivaQuestions}"
            val score = scoreText(searchable, tokens, minHits)
            if (score > 0) {
                candidates.add(
                    RagChunk(
                        id = p.labId,
                        title = "${p.labCourseCode} Exp ${p.experimentNumber}: ${p.experimentName}",
                        subjectCode = p.subjectCode,
                        pdfPage = p.sourcePdfPage,
                        bookPage = p.sourceBookPage,
                        contentLabel = p.contentLabel,
                        body = compactChunkBody("Aim: ${p.aim} | Theory: ${p.theory} | Viva: ${p.vivaQuestions}"),
                        score = score
                    )
                )
            }
        }

        dao.getAllVivasOnce().forEach { v ->
            val searchable = "${v.subjectCode} ${v.labCourseCode} ${v.topicTag} ${v.question} ${v.answer}"
            val score = scoreText(searchable, tokens, minHits)
            if (score > 0) {
                candidates.add(
                    RagChunk(
                        id = v.vivaId,
                        title = "Viva Q&A: ${v.topicTag}",
                        subjectCode = v.subjectCode,
                        pdfPage = v.sourcePdfPage,
                        bookPage = v.sourceBookPage,
                        contentLabel = v.contentLabel,
                        body = compactChunkBody("Q: ${v.question} | A: ${v.answer}"),
                        score = score
                    )
                )
            }
        }

        dao.getAllDiagramsOnce().forEach { d ->
            val searchable = "${d.subjectCode} ${d.figureRef} ${d.title} ${d.caption} ${d.labelsList} diagram graph chart"
            val score = scoreText(searchable, tokens, minHits)
            if (score > 0) {
                candidates.add(
                    RagChunk(
                        id = d.diagramId,
                        title = "${d.figureRef}: ${d.title}",
                        subjectCode = d.subjectCode,
                        pdfPage = d.sourcePdfPage,
                        bookPage = d.sourceBookPage,
                        contentLabel = d.contentLabel,
                        body = compactChunkBody("${d.caption} | Labels: ${d.labelsList}"),
                        score = score
                    )
                )
            }
        }

        dao.getAllStudyPlansOnce().forEach { p ->
            val searchable = "${p.planType} day ${p.dayNumber} ${p.title} ${p.subjectCode} ${p.tasksText} study plan schedule"
            val score = scoreText(searchable, tokens, minHits)
            if (score > 0) {
                candidates.add(
                    RagChunk(
                        id = p.planId,
                        title = "${p.planType} Day ${p.dayNumber}: ${p.title}",
                        subjectCode = p.subjectCode,
                        pdfPage = p.sourcePdfPage,
                        bookPage = p.sourceBookPage,
                        contentLabel = ContentLabel.ORIGINAL_BOOK,
                        body = compactChunkBody(p.tasksText),
                        score = score
                    )
                )
            }
        }

        dao.getAllSourcePagesOnce().forEach { sp ->
            val searchable = "page ${sp.pdfPage} ${sp.bookPageLabel} ${sp.chapterLabel} ${sp.subjectCode} ${sp.unitLabel} ${sp.topicSummary} ${sp.discrepancyNote} ${sp.extractionStatus}"
            val score = scoreText(searchable, tokens, minHits)
            if (score > 0) {
                candidates.add(
                    RagChunk(
                        id = "page_${sp.pdfPage}",
                        title = "Master Book PDF p.${sp.pdfPage} (Book p.${sp.bookPageLabel}) • ${sp.chapterLabel}",
                        subjectCode = sp.subjectCode,
                        pdfPage = sp.pdfPage,
                        bookPage = sp.bookPageLabel,
                        contentLabel = ContentLabel.ORIGINAL_BOOK,
                        body = compactChunkBody("${sp.topicSummary} ${sp.discrepancyNote}".trim()),
                        score = score
                    )
                )
            }
        }

        return@withContext candidates
            .distinctBy { it.id }
            .sortedByDescending { it.score }
            .take(maxChunks)
    }

    suspend fun smartSearch(query: String): List<SearchHit> = withContext(Dispatchers.Default) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()
        val tokens = tokenizeQuery(trimmed)
        val pageQuery = Regex("\\d+").find(trimmed)?.value?.toIntOrNull()
            ?.takeIf { trimmed.contains("page", ignoreCase = true) || trimmed.contains("p.", ignoreCase = true) }

        val hits = mutableListOf<Pair<Int, SearchHit>>()

        dao.getAllSourcePagesOnce().forEach { p ->
            val pageMatch = pageQuery != null && p.pdfPage == pageQuery
            val score = if (pageMatch) 100 else scoreText("page ${p.pdfPage} book ${p.bookPageLabel} ${p.chapterLabel} ${p.subjectCode} ${p.topicSummary}", tokens)
            if (score > 0) {
                hits.add(
                    score to SearchHit(
                        id = "page_${p.pdfPage}",
                        title = "PDF p.${p.pdfPage} (Book ${p.bookPageLabel}) • ${p.chapterLabel}",
                        subtitle = p.topicSummary,
                        subjectCode = p.subjectCode,
                        hitType = "PAGE",
                        sourcePdfPage = p.pdfPage,
                        sourceBookPage = p.bookPageLabel,
                        contentLabel = p.extractionStatus
                    )
                )
            }
        }

        dao.getAllLessonsOnce().forEach { l ->
            val score = scoreText("${l.subjectCode} ${l.title} ${l.hinglishExplanation} ${l.formula} ${l.formalDefinition}", tokens)
            if (score > 0) {
                hits.add(
                    (score + 3) to SearchHit(
                        id = l.lessonId,
                        title = l.title,
                        subtitle = l.hinglishExplanation,
                        subjectCode = l.subjectCode,
                        hitType = "LESSON",
                        sourcePdfPage = l.sourcePdfPage,
                        sourceBookPage = l.sourceBookPage,
                        contentLabel = l.contentLabel,
                        targetChapterId = l.chapterId
                    )
                )
            }
        }

        dao.getAllFormulasOnce().forEach { f ->
            val score = scoreText("${f.subjectCode} ${f.title} ${f.formulaExpression} ${f.symbolMeanings}", tokens)
            if (score > 0) {
                hits.add(
                    (score + 2) to SearchHit(
                        id = f.formulaId,
                        title = f.title,
                        subtitle = f.formulaExpression,
                        subjectCode = f.subjectCode,
                        hitType = "FORMULA",
                        sourcePdfPage = f.sourcePdfPage,
                        sourceBookPage = f.sourceBookPage,
                        contentLabel = f.contentLabel
                    )
                )
            }
        }

        dao.getAllQuestionsOnce().forEach { q ->
            val score = scoreText("${q.subjectCode} ${q.year.orEmpty()} ${q.topic} ${q.questionText} ${q.correctAnswer}", tokens)
            if (score > 0) {
                hits.add(
                    (score + 1) to SearchHit(
                        id = q.questionId,
                        title = "${q.year ?: q.questionType} • ${q.topic}",
                        subtitle = q.questionText,
                        subjectCode = q.subjectCode,
                        hitType = "QUESTION",
                        sourcePdfPage = q.sourcePdfPage,
                        sourceBookPage = q.sourceBookPage,
                        contentLabel = q.contentLabel
                    )
                )
            }
        }

        dao.getAllPracticalsOnce().forEach { p ->
            val score = scoreText("${p.labCourseCode} ${p.experimentName} ${p.aim} ${p.apparatus}", tokens)
            if (score > 0) {
                hits.add(
                    score to SearchHit(
                        id = p.labId,
                        title = "${p.labCourseCode}: ${p.experimentName}",
                        subtitle = p.aim,
                        subjectCode = p.subjectCode,
                        hitType = "PRACTICAL",
                        sourcePdfPage = p.sourcePdfPage,
                        sourceBookPage = p.sourceBookPage,
                        contentLabel = p.contentLabel,
                        targetLabId = p.labId
                    )
                )
            }
        }

        dao.getAllVivasOnce().forEach { v ->
            val score = scoreText("${v.subjectCode} ${v.topicTag} ${v.question} ${v.answer}", tokens)
            if (score > 0) {
                hits.add(
                    score to SearchHit(
                        id = v.vivaId,
                        title = "Viva: ${v.question}",
                        subtitle = v.answer,
                        subjectCode = v.subjectCode,
                        hitType = "VIVA",
                        sourcePdfPage = v.sourcePdfPage,
                        sourceBookPage = v.sourceBookPage,
                        contentLabel = v.contentLabel
                    )
                )
            }
        }

        return@withContext hits.sortedByDescending { it.first }.map { it.second }.take(30)
    }

    private val QUERY_STOP_WORDS = setOf(
        "of", "in", "on", "at", "to", "by", "an", "or", "as", "it", "be", "do",
        "no", "so", "up", "if", "my", "me", "ka", "ki", "ke", "ko", "se", "par",
        "aur", "ya", "what", "is", "the", "are", "was", "were", "how", "why",
        "when", "where", "explain", "define", "theory", "write", "note", "notes",
        "about", "with", "from", "into", "this", "that", "and", "for", "can",
        "you", "give", "tell", "kya", "hai", "mein", "batao", "kaise", "karo", "samjhao"
    )

    private fun extractBaseTokens(query: String): List<String> =
        query.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in QUERY_STOP_WORDS }
            .distinct()

    private fun tokenizeQuery(query: String): List<String> {
        val base = extractBaseTokens(query)
        val expanded = mutableSetOf<String>()
        expanded.addAll(base)
        base.forEach { token ->
            HINGLISH_SYNONYMS[token]?.let { expanded.addAll(it) }
        }
        return expanded.toList()
    }

    private fun scoreText(haystack: String, tokens: List<String>, minDistinctHits: Int = 1): Int {
        val lower = haystack.lowercase()
        var score = 0
        var hits = 0
        var maxHitLen = 0
        for (t in tokens) {
            val matched = if (t.length <= 3) {
                val regex = shortTokenRegexCache.getOrPut(t) { Regex("\\b${Regex.escape(t)}\\b") }
                regex.containsMatchIn(lower)
            } else {
                lower.contains(t)
            }
            if (matched) {
                hits++
                if (t.length > maxHitLen) maxHitLen = t.length
                score += max(1, t.length / 2)
            }
        }
        if (hits < minDistinctHits && maxHitLen < 8) return 0
        return score
    }
}
