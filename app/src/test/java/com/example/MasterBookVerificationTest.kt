package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.ui.components.calculateFourBandOhms
import com.example.ui.components.formatResistanceOhms
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasterBookVerificationTest {

    @Test
    fun verifyAll49PdfPagesIndexedWithExactBlankAndStatusMapping() {
        val pages = MasterBookIndexData.sourcePages
        assertEquals(49, pages.size)
        assertEquals((1..49).toList(), pages.map { it.pdfPage })

        val blankPages = pages
            .filter { it.extractionStatus == VerificationStatus.BLANK_PAGE }
            .map { it.pdfPage }
        assertEquals(listOf(2, 6, 9, 11, 12, 18, 22, 28, 36, 44, 46, 48), blankPages)
        assertEquals(12, blankPages.size)
        assertEquals(37, pages.size - blankPages.size)

        val p5 = pages.first { it.pdfPage == 5 }
        assertEquals("iii", p5.bookPageLabel)

        val p10 = pages.first { it.pdfPage == 10 }
        assertEquals(VerificationStatus.PARTIAL_SOURCE, p10.extractionStatus)

        val typoPage = pages.first { it.pdfPage == 24 }
        assertEquals(VerificationStatus.TYPO_FLAGGED, typoPage.extractionStatus)
        assertTrue(typoPage.discrepancyNote.contains("x=2, y=9"))
    }

    @Test
    fun verifyTextbookCalculationsAndFourBandResistorLogic() {
        // Physics 2025 Q6(b) thermal conductivity: k = (200 * 0.5) / (1e-4 * 40 * 20) = 1250 W/(m*K)
        val k = (200.0 * 0.5) / (1e-4 * 40.0 * 20.0)
        assertTrue(abs(k - 1250.0) < 1e-6)

        // Chemistry Unit 2 Faraday copper deposition: W = (31.75 * 2 * 1800) / 96500 = 1.18445 g
        val wCu = (31.75 * 2.0 * 1800.0) / 96500.0
        assertTrue(abs(wCu - 1.184) < 0.001)

        // ECE101 Unit 1 Red-Violet-Orange-Gold = 27 kOhm, Brown-Black-Red-NoBand = 1 kOhm (+/-20%), 47 Ohm, 10 MOhm
        assertEquals(27_000.0, calculateFourBandOhms(2, 7, 3), 1e-6)
        assertEquals("27 kOhm", formatResistanceOhms(27_000.0))
        assertEquals(1_000.0, calculateFourBandOhms(1, 0, 2), 1e-6)
        assertEquals("1 kOhm", formatResistanceOhms(1_000.0))
        assertEquals(47.0, calculateFourBandOhms(4, 7, 0), 1e-6)
        assertEquals("47 Ohm", formatResistanceOhms(47.0))
        assertEquals(10_000_000.0, calculateFourBandOhms(1, 0, 6), 1e-6)
        assertEquals("10 MOhm", formatResistanceOhms(10_000_000.0))
    }

    @Test
    fun verifyMasterBookExtractionAccuracyAcrossSubjectsAndLabs() {
        // German Silver exact composition (PDF p.34 / Book p.28)
        val germanSilverQ = MasterBookScienceData.questions.first {
            it.questionText.contains("German Silver", ignoreCase = true)
        }
        assertTrue(germanSilverQ.explanation.contains("Cu (50%)") && germanSilverQ.explanation.contains("Zn (30%)") && germanSilverQ.explanation.contains("Ni (20%)"))

        // 2025 Math Q1(i) typo flag & exact verified answer x=2, y=9
        val math2025Q1i = MasterBookMathData.questions.first { it.questionId == "q_bsc101_2025_1i" }
        assertEquals(VerificationStatus.TYPO_FLAGGED, math2025Q1i.verificationStatus)
        assertTrue(math2025Q1i.correctAnswer.contains("x=2, y=9"))

        // 2025 ECE101 Q1(i)..(vii) exact MCQs from PDF p.40
        val ece2025Q1Ids = listOf(
            "q_ece_2025_1i", "q_ece_2025_1ii", "q_ece_2025_1iii",
            "q_ece_2025_1iv", "q_ece_2025_1v", "q_ece_2025_1vi", "q_ece_2025_1vii"
        )
        ece2025Q1Ids.forEach { id ->
            assertTrue("Missing $id", MasterBookEceAndLabsData.questions.any { it.questionId == id && it.year == "2025" })
        }

        // Exact 17 Practicals across 6 labs & 14 Viva Q&As
        assertEquals(17, MasterBookEceAndLabsData.practicals.size)
        assertEquals(6, MasterBookEceAndLabsData.practicals.map { it.labCourseCode }.distinct().size)
        assertEquals(14, MasterBookEceAndLabsData.vivas.size)

        // No 2026 regular JUT PYQ invented
        val invented2026Pyq = (MasterBookMathData.questions + MasterBookScienceData.questions + MasterBookEceAndLabsData.questions)
            .filter { it.year == "2026" && it.questionType == "PYQ" }
        assertTrue("2026 exams are pending and must never be invented as PYQs", invented2026Pyq.isEmpty())
    }

    @Test
    fun verifyRoomSeedingRagAndMistakeSrsPreservingProgress() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = EceRepository(db.eceDao())
            repo.seedDatabaseIfNeeded()

            // Verify audit completeness from live Room DAO counts
            val audit = repo.getExtractionAuditSummary()
            assertEquals(49, audit.totalPdfPages)
            assertEquals(37, audit.verifiedContentPages)
            assertEquals(12, audit.blankPagesCount)
            assertEquals(4, audit.subjectsCount)
            assertEquals(19, audit.unitsCount)
            assertEquals(19, audit.chaptersCount)
            val expectedTopics = MasterBookMathData.topics.size +
                MasterBookScienceData.topics.size +
                MasterBookEceAndLabsData.topics.size
            val expectedLessons = MasterBookMathData.lessons.size +
                MasterBookScienceData.lessons.size +
                MasterBookEceAndLabsData.lessons.size
            val expectedQuestions = MasterBookMathData.questions.size +
                MasterBookScienceData.questions.size +
                MasterBookEceAndLabsData.questions.size
            val expectedAnswers = MasterBookMathData.answers.size +
                MasterBookScienceData.answers.size +
                MasterBookEceAndLabsData.answers.size
            val expectedFormulas = MasterBookMathData.formulas.size +
                MasterBookScienceData.formulas.size +
                MasterBookEceAndLabsData.formulas.size

            assertEquals(expectedTopics, audit.topicsCount)
            assertEquals(expectedLessons, audit.lessonsCount)
            assertEquals(expectedQuestions, audit.questionsCount)
            assertEquals(expectedAnswers, audit.answersCount)
            assertEquals(expectedFormulas, audit.formulasCount)
            assertTrue("Expected >= 16 lessons, got ${audit.lessonsCount}", audit.lessonsCount >= 16)
            assertTrue("Expected >= 55 questions, got ${audit.questionsCount}", audit.questionsCount >= 55)
            assertTrue("Expected >= 35 step-by-step written answers, got ${audit.answersCount}", audit.answersCount >= 35)
            assertTrue("Expected >= 20 formulas, got ${audit.formulasCount}", audit.formulasCount >= 20)
            assertEquals(17, audit.practicalsCount)
            assertEquals(14, audit.vivasCount)
            assertEquals(10, audit.diagramsCount)
            assertEquals(14, audit.studyPlansCount)
            println("AUDIT_SUMMARY=$audit")

            val allQs = db.eceDao().getAllQuestionsOnce()
            val allAnsIds = db.eceDao().getAllAnswersOnce().mapTo(HashSet()) { it.questionId }
            listOf("BSC101", "BSC102", "BSC103", "ECE101").forEach { code ->
                val writtenQs = allQs.filter { it.subjectCode == code && it.optionA == null && it.marks >= 7 }
                assertTrue("Subject $code must have >= 5 long written Q&As, got ${writtenQs.size}", writtenQs.size >= 5)
                assertTrue(
                    "All $code long written Qs must have full written AnswerEntity",
                    writtenQs.all { it.questionId in allAnsIds }
                )
            }

            val integrity = repo.verifyReferentialIntegrity()
            assertTrue("Referential integrity failed: $integrity", integrity.isHealthy)

            // Mark a chapter complete and re-run import: progress must be preserved!
            repo.updateChapterCompletion("ece_u1", true)
            db.eceDao().upsertImportMetadata(
                ImportMetadataEntity(1, 0, 0, 0L, "RETEST")
            )
            repo.seedDatabaseIfNeeded()
            val chapters = db.eceDao().getAllChaptersOnce()
            assertTrue(chapters.first { it.chapterId == "ece_u1" }.isCompleted)

            // Verify Mistake Book SRS progression (1 -> 3 -> 7 -> 14 -> 30 -> resolved)
            val q = db.eceDao().getAllQuestionsOnce().first()
            repo.recordWrongAnswer(q)
            assertEquals(1, db.eceDao().getMistakeById(q.questionId)?.reviewIntervalDays)
            repo.advanceMistakeReview(q.questionId, wasCorrect = true)
            assertEquals(3, db.eceDao().getMistakeById(q.questionId)?.reviewIntervalDays)
            repo.advanceMistakeReview(q.questionId, wasCorrect = true)
            assertEquals(7, db.eceDao().getMistakeById(q.questionId)?.reviewIntervalDays)
            repo.advanceMistakeReview(q.questionId, wasCorrect = true)
            assertEquals(14, db.eceDao().getMistakeById(q.questionId)?.reviewIntervalDays)
            repo.advanceMistakeReview(q.questionId, wasCorrect = true)
            assertEquals(30, db.eceDao().getMistakeById(q.questionId)?.reviewIntervalDays)
            repo.advanceMistakeReview(q.questionId, wasCorrect = true)
            assertTrue(db.eceDao().getMistakeById(q.questionId)?.resolved == true)
        } finally {
            db.close()
        }
    }
}
