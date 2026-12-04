package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomMigrationAndIntegrityTest {

    private fun createVersion1Database(context: Context, dbName: String) {
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("""
                        CREATE TABLE subjects (
                            subjectCode TEXT NOT NULL PRIMARY KEY,
                            subjectName TEXT NOT NULL,
                            description TEXT NOT NULL,
                            totalUnits INTEGER NOT NULL,
                            completedUnits INTEGER NOT NULL,
                            iconName TEXT NOT NULL,
                            colorHex TEXT NOT NULL
                        )
                    """.trimIndent())
                    db.execSQL("""
                        CREATE TABLE chapters (
                            chapterId TEXT NOT NULL PRIMARY KEY,
                            subjectCode TEXT NOT NULL,
                            unitNumber INTEGER NOT NULL,
                            title TEXT NOT NULL,
                            summary TEXT NOT NULL,
                            isCompleted INTEGER NOT NULL
                        )
                    """.trimIndent())
                    db.execSQL("""
                        CREATE TABLE lessons (
                            lessonId TEXT NOT NULL PRIMARY KEY,
                            chapterId TEXT NOT NULL,
                            title TEXT NOT NULL,
                            hinglishExplanation TEXT NOT NULL,
                            dailyLifeExample TEXT NOT NULL,
                            formalDefinition TEXT NOT NULL,
                            formula TEXT NOT NULL,
                            workedExample TEXT NOT NULL,
                            examTip TEXT NOT NULL
                        )
                    """.trimIndent())
                    db.execSQL("""
                        CREATE TABLE questions (
                            questionId TEXT NOT NULL PRIMARY KEY,
                            subjectCode TEXT NOT NULL,
                            unitNumber INTEGER NOT NULL,
                            questionType TEXT NOT NULL,
                            questionText TEXT NOT NULL,
                            optionA TEXT,
                            optionB TEXT,
                            optionC TEXT,
                            optionD TEXT,
                            correctAnswer TEXT NOT NULL,
                            explanation TEXT NOT NULL,
                            marks INTEGER NOT NULL,
                            year TEXT,
                            isFavorite INTEGER NOT NULL
                        )
                    """.trimIndent())
                    db.execSQL("""
                        CREATE TABLE formulas (
                            formulaId TEXT NOT NULL PRIMARY KEY,
                            subjectCode TEXT NOT NULL,
                            unitNumber INTEGER NOT NULL,
                            title TEXT NOT NULL,
                            formulaExpression TEXT NOT NULL,
                            symbolMeanings TEXT NOT NULL,
                            siUnit TEXT NOT NULL,
                            memoryTrick TEXT NOT NULL,
                            isFavorite INTEGER NOT NULL
                        )
                    """.trimIndent())
                    db.execSQL("CREATE TABLE labs (id TEXT NOT NULL PRIMARY KEY)")

                    // Seed v1 student progress before upgrade
                    db.execSQL("INSERT INTO subjects VALUES ('ECE101', 'ECE', 'Desc', 4, 1, 'memory', '#0D9488')")
                    db.execSQL("INSERT INTO chapters VALUES ('ece_u2', 'ECE101', 2, 'Semiconductor Devices', 'Old summary', 1)")
                    db.execSQL("INSERT INTO questions VALUES ('q_ece_2025_1i', 'ECE101', 1, 'PYQ', 'Old text', 'A', 'B', 'C', 'D', 'A', 'Old exp', 2, '2025', 1)")
                    db.execSQL("INSERT INTO formulas VALUES ('f_ece_3', 'ECE101', 2, 'Rectifier', 'eta=81.2%', 'sym', 'dim', 'trick', 1)")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        helper.writableDatabase.close()
        helper.close()
    }

    @Test
    fun migration1To2AndV3ContentImportPreserveProgressAndCleanStaleRows() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_ece_${System.currentTimeMillis()}.db"
        context.deleteDatabase(dbName)
        createVersion1Database(context, dbName)

        val db = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.eceDao()
            val repo = EceRepository(dao)

            // Inject a stale v2 row (e.g. removed 'v15') that must be cleaned during v3 transactional import
            dao.insertVivas(
                listOf(
                    VivaEntity("v15", "ALL", "LABS", "Stale Viva", "Should be removed", "Stale", 43, "37")
                )
            )
            // Simulate interrupted earlier import (version = 1)
            dao.upsertImportMetadata(ImportMetadataEntity(1, 1, 10, 1234L, "INCOMPLETE"))

            repo.seedDatabaseIfNeeded()

            // 1. Verify v1 student progress survived migration + v3 import!
            val chapters = dao.getAllChaptersOnce()
            assertTrue("v1 chapter completion must survive", chapters.first { it.chapterId == "ece_u2" }.isCompleted)

            val qFav = dao.getAllQuestionsOnce().first { it.questionId == "q_ece_2025_1i" }
            assertTrue("v1 question favorite must survive", qFav.isFavorite)
            assertEquals("LCR meter", qFav.correctAnswer) // Updated content applied safely

            val fFav = dao.getAllFormulasOnce().first { it.formulaId == "f_ece_3" }
            assertTrue("v1 formula favorite must survive", fFav.isFavorite)

            // 2. Verify stale 'v15' was removed cleanly during diff-cleanup
            val vivas = dao.getAllVivasOnce()
            assertEquals(14, vivas.size)
            assertFalse(vivas.any { it.vivaId == "v15" })

            // 3. Verify import metadata finalized & referential integrity healthy
            val meta = dao.getImportMetadata()
            assertNotNull(meta)
            assertEquals(EceRepository.CURRENT_CONTENT_VERSION, meta!!.contentVersion)
            assertEquals(49, meta.importedPagesCount)
            assertEquals("VERIFIED_COMPLETE", meta.status)

            val integrity = repo.verifyReferentialIntegrity()
            assertTrue("Referential integrity check failed: $integrity", integrity.isHealthy)
        } finally {
            db.close()
            context.deleteDatabase(dbName)
        }
    }
}
