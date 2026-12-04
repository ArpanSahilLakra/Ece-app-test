package com.example.data

import kotlin.math.roundToInt

/**
 * Pure JUT 70-Mark 3-Hour Semester End Examination (SEE) Simulator Engine.
 *
 * Official Pattern (Master Book PDF p.8):
 * - Total Marks: 70 (Pass = 21/70; Combined with 30M CIE >= 40/100)
 * - Q1 Compulsory: 7 MCQs x 2 marks = 14 marks
 * - Q2 to Q6 Descriptive: 5 questions, each (a) 7M + (b) 7M = 14 marks
 * - Q7 Short Notes: Answer any 4 out of 5 sub-notes x 3.5M = 14 marks
 * - Student attempts Q1 (Compulsory) + ANY 4 of Q2..Q7 = 14 + (4 x 14) = 70 marks.
 */

enum class DescriptiveSelfScore(val label: String, val marks: Int) {
    UNATTEMPTED("Not Attempted (0M)", 0),
    PARTIAL("Partial Steps / Formula (4M)", 4),
    FULL("Complete Verified Steps (7M)", 7)
}

enum class ShortNoteSelfScore(val label: String, val marks: Double) {
    UNATTEMPTED("Skip (0M)", 0.0),
    PARTIAL("Key Formula Only (2M)", 2.0),
    FULL("Complete Short Note (3.5M)", 3.5)
}

data class JutDescriptivePart(
    val partId: String,
    val label: String, // "(a)" or "(b)"
    val question: QuestionEntity,
    val rubricSteps: String,
    val marks: Int = 7
)

data class JutShortNoteItem(
    val noteId: String,
    val label: String, // "i", "ii", "iii", "iv", "v"
    val subjectCode: String,
    val topicTitle: String,
    val prompt: String,
    val verifiedAnswer: String,
    val sourcePdfPage: Int,
    val sourceBookPage: String,
    val contentLabel: String
)

data class JutExamSectionBlock(
    val questionNumber: Int, // 2..7
    val title: String,
    val isShortNotes: Boolean,
    val partA: JutDescriptivePart? = null,
    val partB: JutDescriptivePart? = null,
    val shortNotes: List<JutShortNoteItem> = emptyList()
)

data class JutExamPaper(
    val subjectFilter: String,
    val title: String,
    val compulsoryMcqs: List<QuestionEntity>, // 7 MCQs x 2M = 14M
    val optionalBlocks: List<JutExamSectionBlock> // Q2..Q7 (6 blocks, choose any 4 x 14M = 56M)
)

data class JutExamGradeResult(
    val q1Marks: Int,
    val q1CorrectCount: Int,
    val optionalMarks: Int,
    val totalObtainedMarks: Int,
    val totalPossibleMarks: Int,
    val passed: Boolean,
    val selectedOptionalNumbers: Set<Int>,
    val perBlockMarks: Map<Int, Int>,
    val wrongOrWeakQuestions: List<QuestionEntity>
)

object JutExamEngine {

    const val FULL_MARKS = 70
    const val PASS_MARKS = 21
    const val MAX_OPTIONAL_BLOCKS = 4
    const val MAX_SHORT_NOTES = 4

    fun generateJutPaper(
        subjectFilter: String,
        allQuestions: List<QuestionEntity>,
        allAnswers: List<AnswerEntity>,
        allLessons: List<LessonEntity>,
        allFormulas: List<FormulaEntity>
    ): JutExamPaper {
        val answerByQId = allAnswers.associateBy { it.questionId }
        val subjectScopedQs = if (subjectFilter == "ALL") {
            allQuestions
        } else {
            val exact = allQuestions.filter { it.subjectCode == subjectFilter }
            if (exact.size >= 14) exact else exact + allQuestions.filter { it.subjectCode != subjectFilter }
        }

        // Q1: 7 MCQs (2 marks each = 14M), prefer verified PYQ MCQs first
        val mcqCandidates = subjectScopedQs
            .filter { it.optionA != null && it.optionB != null }
            .sortedWith(
                compareByDescending<QuestionEntity> { it.subjectCode == subjectFilter }
                    .thenByDescending { it.year == "2025" || it.year == "2024" }
                    .thenBy { it.unitNumber }
            )
        val mcqs = mcqCandidates.take(7)
        val usedIds = mcqs.mapTo(HashSet()) { it.questionId }

        // Descriptive pool for Q2..Q6 (need 10 parts: 5 questions x (a)+(b))
        val descriptivePool = subjectScopedQs
            .filter { it.questionId !in usedIds && it.optionA == null }
            .sortedWith(
                compareByDescending<QuestionEntity> { it.subjectCode == subjectFilter }
                    .thenByDescending { it.year == "2025" || it.year == "2024" }
                    .thenByDescending { it.marks >= 7 }
                    .thenBy { it.unitNumber }
            )

        // Fallback to any remaining questions if descriptive pool < 10
        val fallbackPool = subjectScopedQs.filter { it.questionId !in usedIds && it !in descriptivePool }
        val combinedDesc = (descriptivePool + fallbackPool).take(10)

        val blocks = mutableListOf<JutExamSectionBlock>()
        for (qIdx in 0 until 5) {
            val qNumber = qIdx + 2 // Q2..Q6
            val qA = combinedDesc.getOrNull(qIdx * 2) ?: mcqs.firstOrNull()
            val qB = combinedDesc.getOrNull(qIdx * 2 + 1) ?: mcqs.lastOrNull() ?: qA
            val rubricA = qA?.let { q ->
                answerByQId[q.questionId]?.stepByStepSolution?.takeIf { it.isNotBlank() }
                    ?: "${q.correctAnswer}\n${q.explanation}"
            } ?: ""
            val rubricB = qB?.let { q ->
                answerByQId[q.questionId]?.stepByStepSolution?.takeIf { it.isNotBlank() }
                    ?: "${q.correctAnswer}\n${q.explanation}"
            } ?: ""

            blocks.add(
                JutExamSectionBlock(
                    questionNumber = qNumber,
                    title = "Q$qNumber. Descriptive (7 + 7 = 14 Marks)",
                    isShortNotes = false,
                    partA = qA?.let { JutDescriptivePart("${qNumber}_a", "(a)", it, rubricA, 7) },
                    partB = qB?.let { JutDescriptivePart("${qNumber}_b", "(b)", it, rubricB, 7) }
                )
            )
        }

        // Q7: Short Notes (5 sub-items, pick any 4 x 3.5M = 14M)
        val scopedLessons = if (subjectFilter == "ALL") {
            allLessons
        } else {
            allLessons.filter { it.subjectCode == subjectFilter } + allLessons.filter { it.subjectCode != subjectFilter }
        }
        val scopedFormulas = if (subjectFilter == "ALL") {
            allFormulas
        } else {
            allFormulas.filter { it.subjectCode == subjectFilter } + allFormulas.filter { it.subjectCode != subjectFilter }
        }

        val roman = listOf("i", "ii", "iii", "iv", "v")
        val shortNotes = mutableListOf<JutShortNoteItem>()
        scopedLessons.take(3).forEachIndexed { idx, lesson ->
            shortNotes.add(
                JutShortNoteItem(
                    noteId = "sn_${idx}_${lesson.lessonId}",
                    label = roman[idx],
                    subjectCode = lesson.subjectCode,
                    topicTitle = lesson.title,
                    prompt = "Write a short note on ${lesson.title} with formula and example.",
                    verifiedAnswer = "${lesson.formalDefinition}\nFormula: ${lesson.formula}\nTip: ${lesson.examTip}",
                    sourcePdfPage = lesson.sourcePdfPage,
                    sourceBookPage = lesson.sourceBookPage,
                    contentLabel = lesson.contentLabel
                )
            )
        }
        scopedFormulas.take(5 - shortNotes.size).forEach { formula ->
            val idx = shortNotes.size
            shortNotes.add(
                JutShortNoteItem(
                    noteId = "sn_${idx}_${formula.formulaId}",
                    label = roman[idx],
                    subjectCode = formula.subjectCode,
                    topicTitle = formula.title,
                    prompt = "Explain ${formula.title}, state its SI unit and symbol meanings.",
                    verifiedAnswer = "${formula.formulaExpression}\nSymbols: ${formula.symbolMeanings}\nSI Unit: ${formula.siUnit}",
                    sourcePdfPage = formula.sourcePdfPage,
                    sourceBookPage = formula.sourceBookPage,
                    contentLabel = formula.contentLabel
                )
            )
        }

        blocks.add(
            JutExamSectionBlock(
                questionNumber = 7,
                title = "Q7. Short Notes (Any 4 of 5 × 3.5 = 14 Marks)",
                isShortNotes = true,
                shortNotes = shortNotes
            )
        )

        val title = if (subjectFilter == "ALL") {
            "JUT Sem 1 Combined 70M SEE Paper"
        } else {
            "JUT $subjectFilter 70M SEE Paper"
        }

        return JutExamPaper(
            subjectFilter = subjectFilter,
            title = title,
            compulsoryMcqs = mcqs,
            optionalBlocks = blocks
        )
    }

    fun gradeJutPaper(
        paper: JutExamPaper,
        mcqSelections: Map<String, String>,
        selectedOptionalNumbers: Set<Int>,
        descriptiveScores: Map<String, DescriptiveSelfScore>,
        shortNoteScores: Map<String, ShortNoteSelfScore>
    ): JutExamGradeResult {
        val wrongOrWeak = mutableListOf<QuestionEntity>()

        // Q1: 7 MCQs x 2M = 14M
        var q1Correct = 0
        paper.compulsoryMcqs.forEach { q ->
            if (mcqSelections[q.questionId] == q.correctAnswer) {
                q1Correct++
            } else {
                wrongOrWeak.add(q)
            }
        }
        val q1Marks = q1Correct * 2

        // Enforce strict max 4 optional blocks out of Q2..Q7
        val validOptionalSelection = selectedOptionalNumbers
            .filter { it in 2..7 }
            .sorted()
            .take(MAX_OPTIONAL_BLOCKS)
            .toSet()

        val perBlockMarks = mutableMapOf<Int, Int>()
        var optionalMarksSum = 0

        paper.optionalBlocks.forEach { block ->
            if (block.questionNumber !in validOptionalSelection) {
                perBlockMarks[block.questionNumber] = 0
                return@forEach
            }
            if (!block.isShortNotes) {
                val partA = block.partA
                val partB = block.partB
                val scoreA = partA?.let { descriptiveScores[it.partId]?.marks ?: 0 } ?: 0
                val scoreB = partB?.let { descriptiveScores[it.partId]?.marks ?: 0 } ?: 0
                if (partA != null && scoreA < 5) wrongOrWeak.add(partA.question)
                if (partB != null && scoreB < 5) wrongOrWeak.add(partB.question)
                val blockScore = (scoreA + scoreB).coerceIn(0, 14)
                perBlockMarks[block.questionNumber] = blockScore
                optionalMarksSum += blockScore
            } else {
                // Q7: best/selected up to 4 short notes x 3.5M = max 14M
                val activeScores = block.shortNotes
                    .map { shortNoteScores[it.noteId]?.marks ?: 0.0 }
                    .filter { it > 0.0 }
                    .sortedDescending()
                    .take(MAX_SHORT_NOTES)
                val blockScore = activeScores.sum().roundToInt().coerceIn(0, 14)
                perBlockMarks[7] = blockScore
                optionalMarksSum += blockScore
            }
        }

        val totalObtained = (q1Marks + optionalMarksSum).coerceIn(0, FULL_MARKS)
        return JutExamGradeResult(
            q1Marks = q1Marks,
            q1CorrectCount = q1Correct,
            optionalMarks = optionalMarksSum,
            totalObtainedMarks = totalObtained,
            totalPossibleMarks = FULL_MARKS,
            passed = totalObtained >= PASS_MARKS,
            selectedOptionalNumbers = validOptionalSelection,
            perBlockMarks = perBlockMarks,
            wrongOrWeakQuestions = wrongOrWeak.distinctBy { it.questionId }
        )
    }
}
