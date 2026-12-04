package com.example

import com.example.data.*
import org.junit.Assert.*
import org.junit.Test

class ExamAndPrepEngineTest {

    @Test
    fun verifyOfficialJut70MarkPaperStructureAndScoringRules() {
        val allQs = MasterBookMathData.questions + MasterBookScienceData.questions + MasterBookEceAndLabsData.questions
        val allAns = MasterBookMathData.answers + MasterBookScienceData.answers + MasterBookEceAndLabsData.answers
        val allLessons = MasterBookMathData.lessons + MasterBookScienceData.lessons + MasterBookEceAndLabsData.lessons
        val allFormulas = MasterBookMathData.formulas + MasterBookScienceData.formulas + MasterBookEceAndLabsData.formulas

        val paper = JutExamEngine.generateJutPaper("ECE101", allQs, allAns, allLessons, allFormulas)
        assertEquals(7, paper.compulsoryMcqs.size)
        assertEquals(6, paper.optionalBlocks.size) // Q2..Q7
        assertFalse(paper.optionalBlocks[0].isShortNotes)
        assertTrue(paper.optionalBlocks.last().isShortNotes)
        assertEquals(5, paper.optionalBlocks.last().shortNotes.size)

        // Perfect score on Q1 (7 x 2 = 14) + Q2, Q3, Q4, Q7 (4 x 14 = 56) -> 70/70
        val mcqAnswers = paper.compulsoryMcqs.associate { it.questionId to it.correctAnswer }
        val descScores = mutableMapOf<String, DescriptiveSelfScore>()
        paper.optionalBlocks.filter { !it.isShortNotes }.forEach { b ->
            b.partA?.let { descScores[it.partId] = DescriptiveSelfScore.FULL }
            b.partB?.let { descScores[it.partId] = DescriptiveSelfScore.FULL }
        }
        val shortScores = paper.optionalBlocks.last().shortNotes.take(4).associate {
            it.noteId to ShortNoteSelfScore.FULL
        }

        // Even if someone passes 5 optional blocks, engine strictly caps at 4 blocks (56M max)
        val resultCapped = JutExamEngine.gradeJutPaper(
            paper = paper,
            mcqSelections = mcqAnswers,
            selectedOptionalNumbers = setOf(2, 3, 4, 5, 7),
            descriptiveScores = descScores,
            shortNoteScores = shortScores
        )
        assertEquals(14, resultCapped.q1Marks)
        assertEquals(56, resultCapped.optionalMarks)
        assertEquals(70, resultCapped.totalObtainedMarks)
        assertTrue(resultCapped.passed)
        assertEquals(4, resultCapped.selectedOptionalNumbers.size)

        // Boundary pass check: 7 MCQs (14M) + 1 full descriptive part (7M) = 21/70 -> Pass!
        val minPassResult = JutExamEngine.gradeJutPaper(
            paper = paper,
            mcqSelections = mcqAnswers,
            selectedOptionalNumbers = setOf(2, 3, 4, 5),
            descriptiveScores = mapOf(paper.optionalBlocks[0].partA!!.partId to DescriptiveSelfScore.FULL),
            shortNoteScores = emptyMap()
        )
        assertEquals(21, minPassResult.totalObtainedMarks)
        assertTrue(minPassResult.passed)

        // Fail check: 20/70 -> Failed (<21)
        val almostPass = JutExamEngine.gradeJutPaper(
            paper = paper,
            mcqSelections = mcqAnswers.entries.take(6).associate { it.toPair() }, // 12M
            selectedOptionalNumbers = setOf(2, 3, 4, 5),
            descriptiveScores = mapOf(
                paper.optionalBlocks[0].partA!!.partId to DescriptiveSelfScore.PARTIAL, // 4M
                paper.optionalBlocks[0].partB!!.partId to DescriptiveSelfScore.PARTIAL // 4M
            ),
            shortNoteScores = emptyMap()
        )
        assertEquals(20, almostPass.totalObtainedMarks)
        assertFalse(almostPass.passed)
        assertTrue(almostPass.wrongOrWeakQuestions.isNotEmpty())
    }

    @Test
    fun verifyPrepAnalyticsWeakTopicRankingAndNumericalFiltering() {
        val subjects = MasterBookIndexData.subjects
        val chapters = (MasterBookMathData.chapters + MasterBookScienceData.chapters + MasterBookEceAndLabsData.chapters)
            .map { if (it.chapterId == "ece_u1") it.copy(isCompleted = true) else it }
        val questions = MasterBookMathData.questions + MasterBookScienceData.questions + MasterBookEceAndLabsData.questions
        val now = 1_700_000_000_000L
        val mistakes = listOf(
            MistakeEntryEntity("q_bsc101_2025_1i", "BSC101", "Cramer's Rule", "Q", "x=2, y=9", wrongCount = 3, nextReviewAtMillis = now - 1000L),
            MistakeEntryEntity("q_ece_2025_1iii", "ECE101", "Ripple Factor", "Q", "Bridge", wrongCount = 1, nextReviewAtMillis = now + 5 * 86_400_000L)
        )
        val attempts = listOf(
            ExamAttemptEntity("a1", "BSC101", "JUT BSC101 SEE", 70, 35, 1800, "Eigenvalues, Cramer's Rule", now)
        )
        val profile = UserStudyProfileEntity(weakSubjects = "BSC101,ECE101", activePlanType = "30_DAY")

        val insights = PrepAnalyticsEngine.computePrepInsights(
            subjects = subjects,
            chapters = chapters,
            questions = questions,
            mistakes = mistakes,
            attempts = attempts,
            studyPlans = MasterBookIndexData.studyPlans,
            profile = profile,
            nowMillis = now
        )

        assertEquals(1, insights.dueMistakesTotal)
        assertTrue(insights.topWeakTopics.isNotEmpty())
        assertEquals("Cramer's Rule", insights.topWeakTopics.first().topic)
        assertTrue(insights.unresolvedNumericals.isNotEmpty())
        assertTrue(insights.dailyActionTargets.any { it.contains("Mistake Book") })

        val eceInsight = insights.subjectInsights.first { it.subjectCode == "ECE101" }
        assertEquals(25, eceInsight.chapterProgressPct)
        val mathInsight = insights.subjectInsights.first { it.subjectCode == "BSC101" }
        assertEquals(50, mathInsight.examAccuracyPct)
    }
}
