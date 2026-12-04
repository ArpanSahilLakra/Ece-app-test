package com.example.data

data class WeakTopicRank(
    val topic: String,
    val subjectCode: String,
    val priorityScore: Int,
    val sourceReason: String
)

data class SubjectPrepInsight(
    val subjectCode: String,
    val subjectName: String,
    val chapterProgressPct: Int,
    val unresolvedMistakesCount: Int,
    val dueMistakesCount: Int,
    val examAccuracyPct: Int?,
    val readinessScorePct: Int,
    val weakTopics: List<WeakTopicRank>
)

data class PrepDashboardInsights(
    val overallReadinessPct: Int,
    val dueMistakesTotal: Int,
    val subjectInsights: List<SubjectPrepInsight>,
    val topWeakTopics: List<WeakTopicRank>,
    val unresolvedNumericals: List<QuestionEntity>,
    val dailyActionTargets: List<String>
)

object PrepAnalyticsEngine {

    private val NUMERICAL_KEYWORDS = listOf(
        "numerical", "calculate", "evaluate", "solve", "find", "determine",
        "faraday", "ohm", "wavelength", "conductivity", "cramer", "inverse", "determinant", "eigen"
    )

    fun isNumericalQuestion(q: QuestionEntity): Boolean {
        if (q.questionType.equals("NUMERICAL", ignoreCase = true)) return true
        val haystack = "${q.topic} ${q.questionText}".lowercase()
        return NUMERICAL_KEYWORDS.any { it in haystack }
    }

    fun computePrepInsights(
        subjects: List<SubjectEntity>,
        chapters: List<ChapterEntity>,
        questions: List<QuestionEntity>,
        mistakes: List<MistakeEntryEntity>,
        attempts: List<ExamAttemptEntity>,
        studyPlans: List<StudyPlanEntity>,
        profile: UserStudyProfileEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): PrepDashboardInsights {
        val weakProfileSubjects = profile.weakSubjects
            .split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }
            .toSet()

        val unresolvedMistakes = mistakes.filter { !it.resolved }
        val dueMistakes = unresolvedMistakes.filter { it.nextReviewAtMillis <= nowMillis + 86_400_000L }

        val allWeakTopics = mutableListOf<WeakTopicRank>()
        val subjectInsights = subjects.map { subject ->
            val subChapters = chapters.filter { it.subjectCode == subject.subjectCode }
            val completedCh = subChapters.count { it.isCompleted }
            val chapterPct = if (subChapters.isNotEmpty()) {
                (completedCh * 100) / subChapters.size
            } else if (subject.totalUnits > 0) {
                (subject.completedUnits * 100) / subject.totalUnits
            } else 0

            val subMistakes = unresolvedMistakes.filter { it.subjectCode == subject.subjectCode }
            val subDue = dueMistakes.count { it.subjectCode == subject.subjectCode }

            val subAttempts = attempts.filter {
                it.subjectCode == subject.subjectCode || it.subjectCode == "ALL"
            }
            val examAccPct = if (subAttempts.isNotEmpty()) {
                val totalObtained = subAttempts.sumOf { it.obtainedMarks }
                val totalMax = subAttempts.sumOf { it.totalMarks }.coerceAtLeast(1)
                ((totalObtained * 100) / totalMax).coerceIn(0, 100)
            } else null

            // Aggregate topic weights from Mistake Book, Exam Attempts, and Incomplete Chapters
            val topicScoreMap = mutableMapOf<String, Pair<Int, String>>()

            subMistakes.forEach { m ->
                val cleanTopic = m.topic.trim().ifBlank { "Unit Revision" }
                val boost = m.wrongCount * 3 + if (m.nextReviewAtMillis <= nowMillis + 86_400_000L) 2 else 0
                val prev = topicScoreMap[cleanTopic]
                topicScoreMap[cleanTopic] = ((prev?.first ?: 0) + boost) to "Mistake Book (${m.wrongCount}x)"
            }

            subAttempts.forEach { a ->
                a.weakTopics.split(",")
                    .map { it.trim() }
                    .filter { it.isNotBlank() && !it.equals("None", ignoreCase = true) }
                    .forEach { wt ->
                        val prev = topicScoreMap[wt]
                        val reason = prev?.second?.let { "$it + Exam Sim" } ?: "Exam Simulator"
                        topicScoreMap[wt] = ((prev?.first ?: 0) + 2) to reason
                    }
            }

            if (subject.subjectCode in weakProfileSubjects) {
                subChapters.filter { !it.isCompleted }.take(2).forEach { ch ->
                    val prev = topicScoreMap[ch.title]
                    val reason = prev?.second ?: "Weak Subject Focus"
                    topicScoreMap[ch.title] = ((prev?.first ?: 0) + 1) to reason
                }
            }

            val rankedForSub = topicScoreMap.entries
                .map { (topic, pair) ->
                    WeakTopicRank(
                        topic = topic,
                        subjectCode = subject.subjectCode,
                        priorityScore = pair.first,
                        sourceReason = pair.second
                    )
                }
                .sortedByDescending { it.priorityScore }

            allWeakTopics.addAll(rankedForSub)

            // Honest readiness computation (weighted syllabus completion + exam performance - unresolved mistake drag)
            val baseCompletion = chapterPct
            val blended = if (examAccPct != null) {
                ((baseCompletion * 0.6f) + (examAccPct * 0.4f)).toInt()
            } else {
                baseCompletion
            }
            val readiness = (blended - (subMistakes.size * 4)).coerceIn(0, 100)

            SubjectPrepInsight(
                subjectCode = subject.subjectCode,
                subjectName = subject.subjectName,
                chapterProgressPct = chapterPct,
                unresolvedMistakesCount = subMistakes.size,
                dueMistakesCount = subDue,
                examAccuracyPct = examAccPct,
                readinessScorePct = readiness,
                weakTopics = rankedForSub.take(3)
            )
        }

        val topWeak = allWeakTopics
            .sortedWith(
                compareByDescending<WeakTopicRank> { it.priorityScore }
                    .thenByDescending { it.subjectCode in weakProfileSubjects }
            )
            .distinctBy { "${it.subjectCode}:${it.topic.lowercase()}" }
            .take(6)

        val mistakeQIds = unresolvedMistakes.mapTo(HashSet()) { it.questionId }
        val weakTopicTokens = topWeak.map { it.topic.lowercase() }

        val numericals = questions
            .filter { isNumericalQuestion(it) }
            .sortedWith(
                compareByDescending<QuestionEntity> { it.questionId in mistakeQIds }
                    .thenByDescending { q -> weakTopicTokens.any { wt -> q.topic.lowercase().contains(wt) } }
                    .thenByDescending { it.subjectCode in weakProfileSubjects }
                    .thenBy { it.subjectCode }
            )
            .take(15)

        val targets = mutableListOf<String>()
        if (dueMistakes.isNotEmpty()) {
            targets.add("Revise ${dueMistakes.size} due Mistake Book SRS question(s) (${dueMistakes.first().subjectCode}: ${dueMistakes.first().topic}).")
        }
        val nextPlan = studyPlans
            .filter { it.planType == profile.activePlanType && !it.isCompleted }
            .minByOrNull { it.dayNumber }
        if (nextPlan != null) {
            targets.add("Complete ${profile.activePlanType.replace('_', '-')} Day ${nextPlan.dayNumber}: ${nextPlan.title} (${nextPlan.subjectCode}).")
        }
        val nextIncompleteChapter = chapters
            .sortedByDescending { it.subjectCode in weakProfileSubjects }
            .firstOrNull { !it.isCompleted }
        if (nextIncompleteChapter != null) {
            targets.add("Study ${nextIncompleteChapter.subjectCode} Unit ${nextIncompleteChapter.unitNumber}: ${nextIncompleteChapter.title} (PDF p.${nextIncompleteChapter.sourcePdfPage}).")
        }
        if (numericals.isNotEmpty()) {
            val topNum = numericals.first()
            targets.add("Solve Numerical Drill: ${topNum.subjectCode} • ${topNum.topic} (PDF p.${topNum.sourcePdfPage}).")
        }

        val overallReadiness = if (subjectInsights.isNotEmpty()) {
            subjectInsights.sumOf { it.readinessScorePct } / subjectInsights.size
        } else 0

        return PrepDashboardInsights(
            overallReadinessPct = overallReadiness,
            dueMistakesTotal = dueMistakes.size,
            subjectInsights = subjectInsights,
            topWeakTopics = topWeak,
            unresolvedNumericals = numericals,
            dailyActionTargets = targets
        )
    }
}
