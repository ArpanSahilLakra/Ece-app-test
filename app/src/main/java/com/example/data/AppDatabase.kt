package com.example.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface EceDao {
    // Subjects & Units
    @Query("SELECT * FROM subjects ORDER BY courseCategory DESC, subjectCode ASC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects")
    suspend fun getAllSubjectsOnce(): List<SubjectEntity>

    @Query("SELECT * FROM units WHERE subjectCode = :code ORDER BY unitNumber ASC")
    fun getUnitsForSubject(code: String): Flow<List<UnitEntity>>

    @Query("SELECT * FROM units")
    suspend fun getAllUnitsOnce(): List<UnitEntity>

    // Chapters & Topics
    @Query("SELECT * FROM chapters WHERE subjectCode = :code ORDER BY unitNumber ASC")
    fun getChaptersForSubject(code: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY subjectCode ASC, unitNumber ASC")
    fun getAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters")
    suspend fun getAllChaptersOnce(): List<ChapterEntity>

    @Query("SELECT * FROM topics WHERE chapterId = :chapId")
    fun getTopicsForChapter(chapId: String): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics")
    suspend fun getAllTopicsOnce(): List<TopicEntity>

    // Lessons
    @Query("SELECT * FROM lessons WHERE chapterId = :chapId ORDER BY sourcePdfPage ASC")
    fun getLessonsForChapter(chapId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons ORDER BY sourcePdfPage ASC")
    fun getAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons")
    suspend fun getAllLessonsOnce(): List<LessonEntity>

    // Questions & Answers
    @Query("SELECT * FROM questions WHERE subjectCode = :code ORDER BY sourcePdfPage ASC")
    fun getQuestionsForSubject(code: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions ORDER BY sourcePdfPage ASC")
    fun getAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions")
    suspend fun getAllQuestionsOnce(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE year = :year ORDER BY subjectCode ASC")
    fun getQuestionsByYear(year: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM answers WHERE questionId = :questionId")
    suspend fun getAnswersForQuestion(questionId: String): List<AnswerEntity>

    @Query("SELECT * FROM answers")
    fun getAllAnswers(): Flow<List<AnswerEntity>>

    @Query("SELECT * FROM answers")
    suspend fun getAllAnswersOnce(): List<AnswerEntity>

    // Formulas
    @Query("SELECT * FROM formulas WHERE subjectCode = :code ORDER BY unitNumber ASC")
    fun getFormulasForSubject(code: String): Flow<List<FormulaEntity>>

    @Query("SELECT * FROM formulas ORDER BY subjectCode ASC, unitNumber ASC")
    fun getAllFormulas(): Flow<List<FormulaEntity>>

    @Query("SELECT * FROM formulas")
    suspend fun getAllFormulasOnce(): List<FormulaEntity>

    // Practicals & Viva
    @Query("SELECT * FROM practicals ORDER BY labCourseCode ASC, experimentNumber ASC")
    fun getAllPracticals(): Flow<List<PracticalEntity>>

    @Query("SELECT * FROM practicals")
    suspend fun getAllPracticalsOnce(): List<PracticalEntity>

    @Query("SELECT * FROM vivas ORDER BY sourcePdfPage ASC, vivaId ASC")
    fun getAllVivas(): Flow<List<VivaEntity>>

    @Query("SELECT * FROM vivas")
    suspend fun getAllVivasOnce(): List<VivaEntity>

    // Diagrams & Study Plans & Source Pages
    @Query("SELECT * FROM diagrams ORDER BY sourcePdfPage ASC")
    fun getAllDiagrams(): Flow<List<DiagramEntity>>

    @Query("SELECT * FROM diagrams")
    suspend fun getAllDiagramsOnce(): List<DiagramEntity>

    @Query("SELECT * FROM study_plans WHERE planType = :planType ORDER BY dayNumber ASC")
    fun getStudyPlansByType(planType: String): Flow<List<StudyPlanEntity>>

    @Query("SELECT * FROM study_plans ORDER BY planType ASC, dayNumber ASC")
    fun getAllStudyPlans(): Flow<List<StudyPlanEntity>>

    @Query("SELECT * FROM study_plans")
    suspend fun getAllStudyPlansOnce(): List<StudyPlanEntity>

    @Query("SELECT * FROM source_pages ORDER BY pdfPage ASC")
    fun getAllSourcePages(): Flow<List<SourcePageEntity>>

    @Query("SELECT * FROM source_pages ORDER BY pdfPage ASC")
    suspend fun getAllSourcePagesOnce(): List<SourcePageEntity>

    @Query("SELECT * FROM source_pages WHERE pdfPage = :pdfPage LIMIT 1")
    suspend fun getSourcePage(pdfPage: Int): SourcePageEntity?

    // Student Progress Tables
    @Query("SELECT * FROM mistake_entries ORDER BY resolved ASC, nextReviewAtMillis ASC")
    fun getAllMistakes(): Flow<List<MistakeEntryEntity>>

    @Query("SELECT * FROM mistake_entries")
    suspend fun getAllMistakesOnce(): List<MistakeEntryEntity>

    @Query("SELECT * FROM mistake_entries WHERE questionId = :questionId LIMIT 1")
    suspend fun getMistakeById(questionId: String): MistakeEntryEntity?

    @Query("SELECT * FROM exam_attempts ORDER BY timestampMillis DESC")
    fun getAllExamAttempts(): Flow<List<ExamAttemptEntity>>

    @Query("SELECT * FROM exam_attempts")
    suspend fun getAllExamAttemptsOnce(): List<ExamAttemptEntity>

    @Query("SELECT * FROM user_study_profile WHERE id = 1")
    fun getUserStudyProfile(): Flow<UserStudyProfileEntity?>

    @Query("SELECT * FROM user_study_profile WHERE id = 1")
    suspend fun getUserStudyProfileOnce(): UserStudyProfileEntity?

    @Query("SELECT * FROM import_metadata WHERE id = 1")
    suspend fun getImportMetadata(): ImportMetadataEntity?

    // Safe Upserts & Progress Updates
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(units: List<UnitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswers(answers: List<AnswerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFormulas(formulas: List<FormulaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPracticals(practicals: List<PracticalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVivas(vivas: List<VivaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiagrams(diagrams: List<DiagramEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyPlans(plans: List<StudyPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSourcePages(pages: List<SourcePageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistake(entry: MistakeEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamAttempt(attempt: ExamAttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserStudyProfile(profile: UserStudyProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertImportMetadata(meta: ImportMetadataEntity)

    @Query("UPDATE chapters SET isCompleted = :completed WHERE chapterId = :id")
    suspend fun updateChapterCompletion(id: String, completed: Boolean)

    @Query("UPDATE lessons SET isBookmarked = :bookmarked WHERE lessonId = :id")
    suspend fun updateLessonBookmark(id: String, bookmarked: Boolean)

    @Query("UPDATE lessons SET masteryScore = :score WHERE lessonId = :id")
    suspend fun updateLessonMastery(id: String, score: Int)

    @Query("UPDATE questions SET isFavorite = :fav WHERE questionId = :id")
    suspend fun updateQuestionFavorite(id: String, fav: Boolean)

    @Query("UPDATE formulas SET isFavorite = :fav WHERE formulaId = :id")
    suspend fun updateFormulaFavorite(id: String, fav: Boolean)

    @Query("UPDATE study_plans SET isCompleted = :completed WHERE planId = :planId")
    suspend fun updateStudyPlanCompletion(planId: String, completed: Boolean)

    @Query("UPDATE subjects SET completedUnits = (SELECT COUNT(*) FROM chapters WHERE chapters.subjectCode = subjects.subjectCode AND chapters.isCompleted = 1)")
    suspend fun refreshSubjectCompletedUnits()

    @Delete
    suspend fun deleteSubjects(items: List<SubjectEntity>)

    @Delete
    suspend fun deleteUnits(items: List<UnitEntity>)

    @Delete
    suspend fun deleteChapters(items: List<ChapterEntity>)

    @Delete
    suspend fun deleteTopics(items: List<TopicEntity>)

    @Delete
    suspend fun deleteLessons(items: List<LessonEntity>)

    @Delete
    suspend fun deleteQuestions(items: List<QuestionEntity>)

    @Delete
    suspend fun deleteAnswers(items: List<AnswerEntity>)

    @Delete
    suspend fun deleteFormulas(items: List<FormulaEntity>)

    @Delete
    suspend fun deletePracticals(items: List<PracticalEntity>)

    @Delete
    suspend fun deleteVivas(items: List<VivaEntity>)

    @Delete
    suspend fun deleteDiagrams(items: List<DiagramEntity>)

    @Delete
    suspend fun deleteStudyPlans(items: List<StudyPlanEntity>)

    @Delete
    suspend fun deleteSourcePages(items: List<SourcePageEntity>)

    @Transaction
    suspend fun performSafeContentImport(
        version: Int,
        subjects: List<SubjectEntity>,
        units: List<UnitEntity>,
        chapters: List<ChapterEntity>,
        topics: List<TopicEntity>,
        lessons: List<LessonEntity>,
        questions: List<QuestionEntity>,
        answers: List<AnswerEntity>,
        formulas: List<FormulaEntity>,
        practicals: List<PracticalEntity>,
        vivas: List<VivaEntity>,
        diagrams: List<DiagramEntity>,
        studyPlans: List<StudyPlanEntity>,
        sourcePages: List<SourcePageEntity>
    ) {
        // Snapshot existing student flags before transactional upsert + stale static cleanup
        val existingSubjects = getAllSubjectsOnce()
        val existingUnits = getAllUnitsOnce()
        val existingChapters = getAllChaptersOnce().associateBy { it.chapterId }
        val existingTopics = getAllTopicsOnce()
        val existingLessons = getAllLessonsOnce().associateBy { it.lessonId }
        val existingQuestions = getAllQuestionsOnce().associateBy { it.questionId }
        val existingAnswers = getAllAnswersOnce()
        val existingFormulas = getAllFormulasOnce().associateBy { it.formulaId }
        val existingPracticals = getAllPracticalsOnce()
        val existingVivas = getAllVivasOnce()
        val existingDiagrams = getAllDiagramsOnce()
        val existingPlans = getAllStudyPlansOnce().associateBy { it.planId }
        val existingPages = getAllSourcePagesOnce()

        // Remove stale static Master Book rows removed in newer verified content versions
        // Student progress tables (mistake_entries, exam_attempts, user_study_profile) remain untouched.
        val subjectIds = subjects.mapTo(HashSet()) { it.subjectCode }
        existingSubjects.filter { it.subjectCode !in subjectIds }.takeIf { it.isNotEmpty() }?.let { deleteSubjects(it) }

        val unitIds = units.mapTo(HashSet()) { it.unitId }
        existingUnits.filter { it.unitId !in unitIds }.takeIf { it.isNotEmpty() }?.let { deleteUnits(it) }

        val chapterIds = chapters.mapTo(HashSet()) { it.chapterId }
        existingChapters.values.filter { it.chapterId !in chapterIds }.takeIf { it.isNotEmpty() }?.let { deleteChapters(it) }

        val topicIds = topics.mapTo(HashSet()) { it.topicId }
        existingTopics.filter { it.topicId !in topicIds }.takeIf { it.isNotEmpty() }?.let { deleteTopics(it) }

        val lessonIds = lessons.mapTo(HashSet()) { it.lessonId }
        existingLessons.values.filter { it.lessonId !in lessonIds }.takeIf { it.isNotEmpty() }?.let { deleteLessons(it) }

        val questionIds = questions.mapTo(HashSet()) { it.questionId }
        existingQuestions.values.filter { it.questionId !in questionIds }.takeIf { it.isNotEmpty() }?.let { deleteQuestions(it) }

        val answerIds = answers.mapTo(HashSet()) { it.answerId }
        existingAnswers.filter { it.answerId !in answerIds }.takeIf { it.isNotEmpty() }?.let { deleteAnswers(it) }

        val formulaIds = formulas.mapTo(HashSet()) { it.formulaId }
        existingFormulas.values.filter { it.formulaId !in formulaIds }.takeIf { it.isNotEmpty() }?.let { deleteFormulas(it) }

        val practicalIds = practicals.mapTo(HashSet()) { it.labId }
        existingPracticals.filter { it.labId !in practicalIds }.takeIf { it.isNotEmpty() }?.let { deletePracticals(it) }

        val vivaIds = vivas.mapTo(HashSet()) { it.vivaId }
        existingVivas.filter { it.vivaId !in vivaIds }.takeIf { it.isNotEmpty() }?.let { deleteVivas(it) }

        val diagramIds = diagrams.mapTo(HashSet()) { it.diagramId }
        existingDiagrams.filter { it.diagramId !in diagramIds }.takeIf { it.isNotEmpty() }?.let { deleteDiagrams(it) }

        val planIds = studyPlans.mapTo(HashSet()) { it.planId }
        existingPlans.values.filter { it.planId !in planIds }.takeIf { it.isNotEmpty() }?.let { deleteStudyPlans(it) }

        val pageIds = sourcePages.mapTo(HashSet()) { it.pdfPage }
        existingPages.filter { it.pdfPage !in pageIds }.takeIf { it.isNotEmpty() }?.let { deleteSourcePages(it) }

        insertSubjects(subjects)
        insertUnits(units)
        insertChapters(chapters.map { ch ->
            ch.copy(isCompleted = existingChapters[ch.chapterId]?.isCompleted ?: ch.isCompleted)
        })
        insertTopics(topics)
        insertLessons(lessons.map { l ->
            val old = existingLessons[l.lessonId]
            l.copy(
                isBookmarked = old?.isBookmarked ?: l.isBookmarked,
                masteryScore = old?.masteryScore ?: l.masteryScore
            )
        })
        insertQuestions(questions.map { q ->
            q.copy(isFavorite = existingQuestions[q.questionId]?.isFavorite ?: q.isFavorite)
        })
        insertAnswers(answers)
        insertFormulas(formulas.map { f ->
            f.copy(isFavorite = existingFormulas[f.formulaId]?.isFavorite ?: f.isFavorite)
        })
        insertPracticals(practicals)
        insertVivas(vivas)
        insertDiagrams(diagrams)
        insertStudyPlans(studyPlans.map { p ->
            p.copy(isCompleted = existingPlans[p.planId]?.isCompleted ?: p.isCompleted)
        })
        insertSourcePages(sourcePages)
        refreshSubjectCompletedUnits()
        upsertImportMetadata(
            ImportMetadataEntity(
                id = 1,
                contentVersion = version,
                importedPagesCount = sourcePages.size,
                lastImportedAtMillis = System.currentTimeMillis(),
                status = "VERIFIED_COMPLETE"
            )
        )
    }
}

@Database(
    entities = [
        SubjectEntity::class,
        UnitEntity::class,
        ChapterEntity::class,
        TopicEntity::class,
        LessonEntity::class,
        QuestionEntity::class,
        AnswerEntity::class,
        FormulaEntity::class,
        PracticalEntity::class,
        VivaEntity::class,
        DiagramEntity::class,
        StudyPlanEntity::class,
        SourcePageEntity::class,
        MistakeEntryEntity::class,
        ExamAttemptEntity::class,
        UserStudyProfileEntity::class,
        ImportMetadataEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eceDao(): EceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Alter v1 subjects table preserving existing progress
                db.execSQL("ALTER TABLE subjects ADD COLUMN credits INTEGER NOT NULL DEFAULT 4")
                db.execSQL("ALTER TABLE subjects ADD COLUMN totalMarks INTEGER NOT NULL DEFAULT 100")
                db.execSQL("ALTER TABLE subjects ADD COLUMN courseCategory TEXT NOT NULL DEFAULT 'THEORY'")

                // Alter v1 chapters preserving isCompleted
                db.execSQL("ALTER TABLE chapters ADD COLUMN sourcePdfPage INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE chapters ADD COLUMN sourceBookPage TEXT NOT NULL DEFAULT '1'")
                db.execSQL("ALTER TABLE chapters ADD COLUMN contentLabel TEXT NOT NULL DEFAULT 'ORIGINAL BOOK CONTENT'")
                db.execSQL("ALTER TABLE chapters ADD COLUMN verificationStatus TEXT NOT NULL DEFAULT 'VERIFIED'")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_chapters_subjectCode_unitNumber ON chapters(subjectCode, unitNumber)")

                // Alter v1 lessons
                db.execSQL("ALTER TABLE lessons ADD COLUMN subjectCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE lessons ADD COLUMN unitNumber INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE lessons ADD COLUMN topicId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE lessons ADD COLUMN diagramKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE lessons ADD COLUMN sourcePdfPage INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE lessons ADD COLUMN sourceBookPage TEXT NOT NULL DEFAULT '1'")
                db.execSQL("ALTER TABLE lessons ADD COLUMN contentLabel TEXT NOT NULL DEFAULT 'ORIGINAL BOOK CONTENT'")
                db.execSQL("ALTER TABLE lessons ADD COLUMN verificationStatus TEXT NOT NULL DEFAULT 'VERIFIED'")
                db.execSQL("ALTER TABLE lessons ADD COLUMN discrepancyNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE lessons ADD COLUMN isBookmarked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE lessons ADD COLUMN masteryScore INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_lessons_chapterId ON lessons(chapterId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_lessons_subjectCode_unitNumber ON lessons(subjectCode, unitNumber)")

                // Alter v1 questions preserving isFavorite
                db.execSQL("ALTER TABLE questions ADD COLUMN chapterId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE questions ADD COLUMN topic TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE questions ADD COLUMN sourcePdfPage INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE questions ADD COLUMN sourceBookPage TEXT NOT NULL DEFAULT '1'")
                db.execSQL("ALTER TABLE questions ADD COLUMN contentLabel TEXT NOT NULL DEFAULT 'ORIGINAL BOOK CONTENT'")
                db.execSQL("ALTER TABLE questions ADD COLUMN verificationStatus TEXT NOT NULL DEFAULT 'VERIFIED'")
                db.execSQL("ALTER TABLE questions ADD COLUMN discrepancyNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_questions_subjectCode_unitNumber ON questions(subjectCode, unitNumber)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_questions_year ON questions(year)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_questions_questionType ON questions(questionType)")

                // Alter v1 formulas preserving isFavorite
                db.execSQL("ALTER TABLE formulas ADD COLUMN sourcePdfPage INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE formulas ADD COLUMN sourceBookPage TEXT NOT NULL DEFAULT '1'")
                db.execSQL("ALTER TABLE formulas ADD COLUMN contentLabel TEXT NOT NULL DEFAULT 'ORIGINAL BOOK CONTENT'")
                db.execSQL("ALTER TABLE formulas ADD COLUMN verificationStatus TEXT NOT NULL DEFAULT 'VERIFIED'")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_formulas_subjectCode_unitNumber ON formulas(subjectCode, unitNumber)")

                // Create new v2 tables
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS units (
                        unitId TEXT NOT NULL PRIMARY KEY,
                        subjectCode TEXT NOT NULL,
                        unitNumber INTEGER NOT NULL,
                        unitTitle TEXT NOT NULL,
                        officialSyllabusTopics TEXT NOT NULL,
                        sourcePdfPage INTEGER NOT NULL,
                        sourceBookPage TEXT NOT NULL,
                        verificationStatus TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_units_subjectCode_unitNumber ON units(subjectCode, unitNumber)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS topics (
                        topicId TEXT NOT NULL PRIMARY KEY,
                        chapterId TEXT NOT NULL,
                        subjectCode TEXT NOT NULL,
                        unitNumber INTEGER NOT NULL,
                        topicName TEXT NOT NULL,
                        topicSummary TEXT NOT NULL,
                        sourcePdfPage INTEGER NOT NULL,
                        sourceBookPage TEXT NOT NULL,
                        contentLabel TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_topics_chapterId ON topics(chapterId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_topics_subjectCode ON topics(subjectCode)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS answers (
                        answerId TEXT NOT NULL PRIMARY KEY,
                        questionId TEXT NOT NULL,
                        subjectCode TEXT NOT NULL,
                        stepByStepSolution TEXT NOT NULL,
                        finalAnswer TEXT NOT NULL,
                        markingSchemeTip TEXT NOT NULL,
                        sourcePdfPage INTEGER NOT NULL,
                        sourceBookPage TEXT NOT NULL,
                        contentLabel TEXT NOT NULL,
                        verificationStatus TEXT NOT NULL,
                        discrepancyNote TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_answers_questionId ON answers(questionId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_answers_subjectCode ON answers(subjectCode)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS practicals (
                        labId TEXT NOT NULL PRIMARY KEY,
                        subjectCode TEXT NOT NULL,
                        labCourseCode TEXT NOT NULL,
                        labCourseName TEXT NOT NULL,
                        experimentNumber INTEGER NOT NULL,
                        experimentName TEXT NOT NULL,
                        aim TEXT NOT NULL,
                        apparatus TEXT NOT NULL,
                        theory TEXT NOT NULL,
                        procedure TEXT NOT NULL,
                        precautions TEXT NOT NULL,
                        vivaQuestions TEXT NOT NULL,
                        sourcePdfPage INTEGER NOT NULL,
                        sourceBookPage TEXT NOT NULL,
                        contentLabel TEXT NOT NULL,
                        verificationStatus TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_practicals_subjectCode ON practicals(subjectCode)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_practicals_labCourseCode ON practicals(labCourseCode)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS vivas (
                        vivaId TEXT NOT NULL PRIMARY KEY,
                        subjectCode TEXT NOT NULL,
                        labCourseCode TEXT NOT NULL,
                        question TEXT NOT NULL,
                        answer TEXT NOT NULL,
                        topicTag TEXT NOT NULL,
                        sourcePdfPage INTEGER NOT NULL,
                        sourceBookPage TEXT NOT NULL,
                        contentLabel TEXT NOT NULL,
                        verificationStatus TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_vivas_subjectCode ON vivas(subjectCode)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_vivas_labCourseCode ON vivas(labCourseCode)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS diagrams (
                        diagramId TEXT NOT NULL PRIMARY KEY,
                        subjectCode TEXT NOT NULL,
                        unitNumber INTEGER NOT NULL,
                        figureRef TEXT NOT NULL,
                        title TEXT NOT NULL,
                        caption TEXT NOT NULL,
                        labelsList TEXT NOT NULL,
                        canvasKey TEXT NOT NULL,
                        sourcePdfPage INTEGER NOT NULL,
                        sourceBookPage TEXT NOT NULL,
                        contentLabel TEXT NOT NULL,
                        verificationStatus TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_diagrams_subjectCode_unitNumber ON diagrams(subjectCode, unitNumber)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS study_plans (
                        planId TEXT NOT NULL PRIMARY KEY,
                        planType TEXT NOT NULL,
                        dayNumber INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        subjectCode TEXT NOT NULL,
                        tasksText TEXT NOT NULL,
                        sourcePdfPage INTEGER NOT NULL,
                        sourceBookPage TEXT NOT NULL,
                        isCompleted INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_study_plans_planType_dayNumber ON study_plans(planType, dayNumber)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS source_pages (
                        pdfPage INTEGER NOT NULL PRIMARY KEY,
                        bookPageLabel TEXT NOT NULL,
                        chapterLabel TEXT NOT NULL,
                        subjectCode TEXT NOT NULL,
                        unitLabel TEXT NOT NULL,
                        topicSummary TEXT NOT NULL,
                        contentType TEXT NOT NULL,
                        extractionStatus TEXT NOT NULL,
                        discrepancyNote TEXT NOT NULL
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS mistake_entries (
                        questionId TEXT NOT NULL PRIMARY KEY,
                        subjectCode TEXT NOT NULL,
                        topic TEXT NOT NULL,
                        questionText TEXT NOT NULL,
                        correctAnswer TEXT NOT NULL,
                        wrongCount INTEGER NOT NULL,
                        reviewIntervalDays INTEGER NOT NULL,
                        nextReviewAtMillis INTEGER NOT NULL,
                        resolved INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_mistake_entries_subjectCode ON mistake_entries(subjectCode)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_mistake_entries_nextReviewAtMillis ON mistake_entries(nextReviewAtMillis)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS exam_attempts (
                        attemptId TEXT NOT NULL PRIMARY KEY,
                        subjectCode TEXT NOT NULL,
                        examTitle TEXT NOT NULL,
                        totalMarks INTEGER NOT NULL,
                        obtainedMarks INTEGER NOT NULL,
                        durationSeconds INTEGER NOT NULL,
                        weakTopics TEXT NOT NULL,
                        timestampMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_exam_attempts_subjectCode ON exam_attempts(subjectCode)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS user_study_profile (
                        id INTEGER NOT NULL PRIMARY KEY,
                        studentName TEXT NOT NULL,
                        preferredLanguage TEXT NOT NULL,
                        knowledgeLevel TEXT NOT NULL,
                        dailyStudyHours INTEGER NOT NULL,
                        weakSubjects TEXT NOT NULL,
                        examDateMillis INTEGER NOT NULL,
                        streakDays INTEGER NOT NULL,
                        totalStudyMinutes INTEGER NOT NULL,
                        onboardingCompleted INTEGER NOT NULL,
                        voiceTeacherEnabled INTEGER NOT NULL,
                        activePlanType TEXT NOT NULL
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS import_metadata (
                        id INTEGER NOT NULL PRIMARY KEY,
                        contentVersion INTEGER NOT NULL,
                        importedPagesCount INTEGER NOT NULL,
                        lastImportedAtMillis INTEGER NOT NULL,
                        status TEXT NOT NULL
                    )
                """.trimIndent())

                // Drop obsolete v1 labs table after safely preserving other tables
                db.execSQL("DROP TABLE IF EXISTS labs")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ece_saathi_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
