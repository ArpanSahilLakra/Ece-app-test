package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object ContentLabel {
    const val ORIGINAL_BOOK = "ORIGINAL BOOK CONTENT"
    const val AI_EXPLANATION = "AI-GENERATED EXPLANATION"
    const val AI_PRACTICE = "AI-GENERATED PRACTICE"
}

object VerificationStatus {
    const val VERIFIED = "VERIFIED"
    const val TYPO_FLAGGED = "TYPO_FLAGGED"
    const val PARTIAL_SOURCE = "PARTIAL_SOURCE"
    const val BLANK_PAGE = "BLANK_PAGE"
    const val PENDING_EXAM = "PENDING_EXAM"
}

// 1. SubjectEntity
@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val subjectCode: String,
    val subjectName: String,
    val description: String,
    val totalUnits: Int,
    val completedUnits: Int,
    val iconName: String,
    val colorHex: String,
    val credits: Int = 4,
    val totalMarks: Int = 100,
    val courseCategory: String = "THEORY"
)

// 2. UnitEntity
@Entity(
    tableName = "units",
    indices = [Index(value = ["subjectCode", "unitNumber"])]
)
data class UnitEntity(
    @PrimaryKey val unitId: String,
    val subjectCode: String,
    val unitNumber: Int,
    val unitTitle: String,
    val officialSyllabusTopics: String,
    val sourcePdfPage: Int,
    val sourceBookPage: String,
    val verificationStatus: String = VerificationStatus.VERIFIED
)

// 3. ChapterEntity
@Entity(
    tableName = "chapters",
    indices = [Index(value = ["subjectCode", "unitNumber"])]
)
data class ChapterEntity(
    @PrimaryKey val chapterId: String,
    val subjectCode: String,
    val unitNumber: Int,
    val title: String,
    val summary: String,
    val isCompleted: Boolean = false,
    val sourcePdfPage: Int = 1,
    val sourceBookPage: String = "1",
    val contentLabel: String = ContentLabel.ORIGINAL_BOOK,
    val verificationStatus: String = VerificationStatus.VERIFIED
)

// 4. TopicEntity
@Entity(
    tableName = "topics",
    indices = [Index(value = ["chapterId"]), Index(value = ["subjectCode"])]
)
data class TopicEntity(
    @PrimaryKey val topicId: String,
    val chapterId: String,
    val subjectCode: String,
    val unitNumber: Int,
    val topicName: String,
    val topicSummary: String,
    val sourcePdfPage: Int,
    val sourceBookPage: String,
    val contentLabel: String = ContentLabel.ORIGINAL_BOOK
)

// 5. LessonEntity
@Entity(
    tableName = "lessons",
    indices = [Index(value = ["chapterId"]), Index(value = ["subjectCode", "unitNumber"])]
)
data class LessonEntity(
    @PrimaryKey val lessonId: String,
    val chapterId: String,
    val subjectCode: String = "",
    val unitNumber: Int = 1,
    val topicId: String = "",
    val title: String,
    val hinglishExplanation: String,
    val dailyLifeExample: String,
    val formalDefinition: String,
    val formula: String,
    val workedExample: String,
    val examTip: String,
    val diagramKey: String = "",
    val sourcePdfPage: Int = 1,
    val sourceBookPage: String = "1",
    val contentLabel: String = ContentLabel.ORIGINAL_BOOK,
    val verificationStatus: String = VerificationStatus.VERIFIED,
    val discrepancyNote: String = "",
    val isBookmarked: Boolean = false,
    val masteryScore: Int = 0
)

// 6. QuestionEntity
@Entity(
    tableName = "questions",
    indices = [Index(value = ["subjectCode", "unitNumber"]), Index(value = ["year"]), Index(value = ["questionType"])]
)
data class QuestionEntity(
    @PrimaryKey val questionId: String,
    val subjectCode: String,
    val unitNumber: Int,
    val chapterId: String = "",
    val topic: String = "",
    val questionType: String, // MCQ, SHORT, LONG, NUMERICAL, PYQ, MODEL
    val questionText: String,
    val optionA: String? = null,
    val optionB: String? = null,
    val optionC: String? = null,
    val optionD: String? = null,
    val correctAnswer: String,
    val explanation: String,
    val marks: Int,
    val year: String? = null,
    val isFavorite: Boolean = false,
    val sourcePdfPage: Int = 1,
    val sourceBookPage: String = "1",
    val contentLabel: String = ContentLabel.ORIGINAL_BOOK,
    val verificationStatus: String = VerificationStatus.VERIFIED,
    val discrepancyNote: String = ""
)

// 7. AnswerEntity
@Entity(
    tableName = "answers",
    indices = [Index(value = ["questionId"]), Index(value = ["subjectCode"])]
)
data class AnswerEntity(
    @PrimaryKey val answerId: String,
    val questionId: String,
    val subjectCode: String,
    val stepByStepSolution: String,
    val finalAnswer: String,
    val markingSchemeTip: String = "",
    val sourcePdfPage: Int,
    val sourceBookPage: String,
    val contentLabel: String = ContentLabel.ORIGINAL_BOOK,
    val verificationStatus: String = VerificationStatus.VERIFIED,
    val discrepancyNote: String = ""
)

// 8. FormulaEntity
@Entity(
    tableName = "formulas",
    indices = [Index(value = ["subjectCode", "unitNumber"])]
)
data class FormulaEntity(
    @PrimaryKey val formulaId: String,
    val subjectCode: String,
    val unitNumber: Int,
    val title: String,
    val formulaExpression: String,
    val symbolMeanings: String,
    val siUnit: String,
    val memoryTrick: String,
    val isFavorite: Boolean = false,
    val sourcePdfPage: Int = 1,
    val sourceBookPage: String = "1",
    val contentLabel: String = ContentLabel.ORIGINAL_BOOK,
    val verificationStatus: String = VerificationStatus.VERIFIED
)

// 9. PracticalEntity
@Entity(
    tableName = "practicals",
    indices = [Index(value = ["subjectCode"]), Index(value = ["labCourseCode"])]
)
data class PracticalEntity(
    @PrimaryKey val labId: String,
    val subjectCode: String,
    val labCourseCode: String,
    val labCourseName: String,
    val experimentNumber: Int,
    val experimentName: String,
    val aim: String,
    val apparatus: String,
    val theory: String,
    val procedure: String,
    val precautions: String,
    val vivaQuestions: String,
    val sourcePdfPage: Int = 41,
    val sourceBookPage: String = "35",
    val contentLabel: String = ContentLabel.ORIGINAL_BOOK,
    val verificationStatus: String = VerificationStatus.VERIFIED
)

// 10. VivaEntity
@Entity(
    tableName = "vivas",
    indices = [Index(value = ["subjectCode"]), Index(value = ["labCourseCode"])]
)
data class VivaEntity(
    @PrimaryKey val vivaId: String,
    val subjectCode: String,
    val labCourseCode: String = "",
    val question: String,
    val answer: String,
    val topicTag: String,
    val sourcePdfPage: Int = 43,
    val sourceBookPage: String = "37",
    val contentLabel: String = ContentLabel.ORIGINAL_BOOK,
    val verificationStatus: String = VerificationStatus.VERIFIED
)

// 11. DiagramEntity
@Entity(
    tableName = "diagrams",
    indices = [Index(value = ["subjectCode", "unitNumber"])]
)
data class DiagramEntity(
    @PrimaryKey val diagramId: String,
    val subjectCode: String,
    val unitNumber: Int,
    val figureRef: String,
    val title: String,
    val caption: String,
    val labelsList: String,
    val canvasKey: String,
    val sourcePdfPage: Int,
    val sourceBookPage: String,
    val contentLabel: String = ContentLabel.ORIGINAL_BOOK,
    val verificationStatus: String = VerificationStatus.VERIFIED
)

// 12. StudyPlanEntity
@Entity(
    tableName = "study_plans",
    indices = [Index(value = ["planType", "dayNumber"])]
)
data class StudyPlanEntity(
    @PrimaryKey val planId: String,
    val planType: String, // 30_DAY, 15_DAY, 7_DAY
    val dayNumber: Int,
    val title: String,
    val subjectCode: String,
    val tasksText: String,
    val sourcePdfPage: Int = 47,
    val sourceBookPage: String = "41",
    val isCompleted: Boolean = false
)

// 13. SourcePageEntity
@Entity(tableName = "source_pages")
data class SourcePageEntity(
    @PrimaryKey val pdfPage: Int,
    val bookPageLabel: String,
    val chapterLabel: String,
    val subjectCode: String,
    val unitLabel: String,
    val topicSummary: String,
    val contentType: String,
    val extractionStatus: String,
    val discrepancyNote: String = ""
)

// Student Progress & Tracking Entities
@Entity(
    tableName = "mistake_entries",
    indices = [Index(value = ["subjectCode"]), Index(value = ["nextReviewAtMillis"])]
)
data class MistakeEntryEntity(
    @PrimaryKey val questionId: String,
    val subjectCode: String,
    val topic: String,
    val questionText: String,
    val correctAnswer: String,
    val wrongCount: Int = 1,
    val reviewIntervalDays: Int = 1,
    val nextReviewAtMillis: Long = System.currentTimeMillis() + 86_400_000L,
    val resolved: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "exam_attempts",
    indices = [Index(value = ["subjectCode"])]
)
data class ExamAttemptEntity(
    @PrimaryKey val attemptId: String,
    val subjectCode: String,
    val examTitle: String,
    val totalMarks: Int,
    val obtainedMarks: Int,
    val durationSeconds: Int,
    val weakTopics: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_study_profile")
data class UserStudyProfileEntity(
    @PrimaryKey val id: Int = 1,
    val studentName: String = "ECE Student",
    val preferredLanguage: String = "Hinglish",
    val knowledgeLevel: String = "Absolute Beginner",
    val dailyStudyHours: Int = 2,
    val weakSubjects: String = "BSC101,ECE101",
    val examDateMillis: Long = 0L,
    val streakDays: Int = 1,
    val totalStudyMinutes: Int = 0,
    val onboardingCompleted: Boolean = false,
    val voiceTeacherEnabled: Boolean = false,
    val activePlanType: String = "30_DAY"
)

@Entity(tableName = "import_metadata")
data class ImportMetadataEntity(
    @PrimaryKey val id: Int = 1,
    val contentVersion: Int,
    val importedPagesCount: Int,
    val lastImportedAtMillis: Long,
    val status: String
)
