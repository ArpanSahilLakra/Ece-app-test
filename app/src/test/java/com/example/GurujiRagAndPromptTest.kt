package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.viewmodel.GurujiPromptEngine
import com.example.viewmodel.GurujiTeachingMode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GurujiRagAndPromptTest {

    @Test
    fun verifyTwentyPlusRagAndPromptQueriesAcrossSubjectsAndEdgeCases() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = EceRepository(db.eceDao())
            repo.seedDatabaseIfNeeded()
            val profile = UserStudyProfileEntity(preferredLanguage = "Hinglish", knowledgeLevel = "Absolute Beginner")

            // 1-16: Core syllabus, formulas, numericals, diagrams, labs, vivas, PYQs, study plan
            val groundedQueries = listOf(
                "Cramer's rule matrix inverse" to "BSC101",
                "straight line double intercept slope" to "BSC101",
                "ASTC quadrant sin 2A compound angle" to "BSC101",
                "local maxima minima differentiation" to "BSC101",
                "LIATE integration by parts parabola area" to "BSC101",
                "2025 math Q1(i) typo x=2 y=9" to "BSC101",
                "Vernier calipers screw gauge least count" to "BSC102",
                "He-Ne laser 632.8 nm Coolidge X-ray" to "BSC102",
                "thermal conductivity 1250" to "BSC102",
                "Aufbau Cr Cu Faraday copper 1.184" to "BSC103",
                "German Silver Bakelite vulcanization BOD COD" to "BSC103",
                "resistor 4-band color code 27 kOhm soldering ESD" to "ECE101",
                "Zener avalanche breakdown bridge rectifier 81.2%" to "ECE101",
                "BJT CE saturation active cutoff MOSFET SCR" to "ECE101",
                "Stokes viscosity glycerin steel ball" to "BSC102",
                "30 day study plan week 1" to "BSC101"
            )

            groundedQueries.forEach { (query, expectedSub) ->
                val chunks = repo.retrieveGroundedChunks(query, maxChunks = 5)
                assertTrue("Expected hits for '$query'", chunks.isNotEmpty())
                assertTrue(
                    "Expected subject $expectedSub for '$query', got ${chunks.map { it.subjectCode }}",
                    chunks.any { it.subjectCode == expectedSub || it.subjectCode == "ALL" }
                )
                val augPrompt = GurujiPromptEngine.buildGurujiAugmentedPrompt(query, chunks)
                assertTrue("Augmented prompt must include PDF citation", augPrompt.contains("PDF p."))
                assertTrue("Augmented prompt must stay bounded (< 4000 chars), got ${augPrompt.length}", augPrompt.length < 4000)
            }

            // 17: Viva query
            val vivaChunks = repo.retrieveGroundedChunks("kinesics body language viva", maxChunks = 3)
            assertTrue(vivaChunks.any { it.id == "v14" })

            // 18: 2022 archived link-only limitation check
            val chunks2022 = repo.retrieveGroundedChunks("2022 mathematics question paper", maxChunks = 5)
            assertTrue(chunks2022.isNotEmpty())

            // 19: 2026 pending exam check
            val chunks2026 = repo.retrieveGroundedChunks("2026 exam paper pending", maxChunks = 5)
            assertTrue(chunks2026.isNotEmpty())

            // 20: Unsupported out-of-syllabus query must return empty chunks & trigger strict fallback marker
            val unsupportedChunks = repo.retrieveGroundedChunks("blockchain solidity smart contract ethereum", maxChunks = 5)
            assertTrue("Unsupported query should return empty chunks", unsupportedChunks.isEmpty())
            val relativityChunks = repo.retrieveGroundedChunks("theory of special relativity", maxChunks = 5)
            assertTrue("Stop-word + out-of-syllabus query should return empty chunks", relativityChunks.isEmpty())
            val unsupportedPrompt = GurujiPromptEngine.buildGurujiAugmentedPrompt("Explain blockchain solidity", unsupportedChunks)
            assertTrue(unsupportedPrompt.contains(GurujiPromptEngine.MISSING_CONTEXT_MARKER))

            // 21: Blank/punctuation-only vague query returns empty gracefully
            assertTrue(repo.retrieveGroundedChunks("??? !!!", maxChunks = 5).isEmpty())

            // 22: Offline fallback message never hallucinates live AI success
            val offlineWithHits = GurujiPromptEngine.buildOfflineFallbackReply(
                "zener diode",
                GurujiTeachingMode.HINGLISH_STEP,
                repo.retrieveGroundedChunks("zener diode", 3)
            )
            assertTrue(offlineWithHits.contains("Offline Mode Active"))
            assertTrue(offlineWithHits.contains("PDF p."))

            val offlineNoHits = GurujiPromptEngine.buildOfflineFallbackReply(
                "blockchain solidity",
                GurujiTeachingMode.FIVE_YEAR_OLD,
                emptyList()
            )
            assertTrue(offlineNoHits.contains("Offline Mode Active"))
            assertTrue(offlineNoHits.contains("nahi mila"))

            // System prompt rules verification
            val sysPrompt = GurujiPromptEngine.buildGurujiSystemPrompt(profile, GurujiTeachingMode.EXAM_7_MARK)
            assertTrue(sysPrompt.contains("ORIGINAL BOOK CONTENT"))
            assertTrue(sysPrompt.contains("AI-GENERATED EXPLANATION"))
            assertTrue(sysPrompt.contains("2026 exams are pending"))
            assertTrue(sysPrompt.contains("x=2, y=9"))

            val webSysPrompt = GurujiPromptEngine.buildGurujiSystemPrompt(profile, GurujiTeachingMode.EXAM_7_MARK, webSearchEnabled = true)
            assertTrue(webSysPrompt.contains("GOOGLE SEARCH GROUNDING ENABLED"))
            assertTrue(webSysPrompt.contains("ORIGINAL BOOK CONTENT"))
        } finally {
            db.close()
        }
    }

    @Test
    fun verifyViewModelOfflineGurujiSyncGuardAndExamSession() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.EceViewModel(app)
        vm.networkCheckOverride = { false }

        // Wait for DB seeding on IO + Main looper
        repeat(80) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            if (vm.isDbReady.value && vm.allQuestions.value.isNotEmpty()) return@repeat
            Thread.sleep(50)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        assertTrue("Expected ViewModel DB ready", vm.isDbReady.value)

        // Offline Guruji should NEVER hang on remote network; immediately emits grounded offline reply
        val initialSize = vm.chatMessages.value.size
        vm.askGuruji("Zener diode breakdown", GurujiTeachingMode.HINGLISH_STEP)
        repeat(60) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            if (vm.chatMessages.value.size >= initialSize + 2) return@repeat
            Thread.sleep(25)
        }
        assertTrue(vm.chatMessages.value.size >= initialSize + 2)
        val lastReply = vm.chatMessages.value.last()
        assertEquals("Guruji", lastReply.sender)
        assertTrue(lastReply.text.contains("Offline Mode Active"))
        assertTrue(lastReply.isGroundedInBook)

        // Offline cloud sync guard reports clear offline message without network crash
        vm.syncWithCloudNow()
        val offlineSyncErr = vm.cloudSyncState.value as? com.example.viewmodel.CloudSyncState.Error
        assertNotNull(offlineSyncErr)
        assertTrue(offlineSyncErr!!.message.contains("Offline"))

        // Online unauthenticated cloud sync requires Google Sign-In safely
        vm.networkCheckOverride = { true }
        vm.syncWithCloudNow()
        val authSyncErr = vm.cloudSyncState.value as? com.example.viewmodel.CloudSyncState.Error
        assertNotNull(authSyncErr)
        assertTrue(authSyncErr!!.message.contains("Sign in with Google"))

        // Exam simulator session transitions through ViewModel
        vm.selectExamSubject("ECE101")
        vm.startJutExam()
        repeat(60) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            if (vm.examSessionState.value.examStarted) return@repeat
            Thread.sleep(25)
        }
        val startedState = vm.examSessionState.value
        assertTrue(startedState.examStarted)
        assertNotNull(startedState.paper)
        assertEquals(7, startedState.paper!!.compulsoryMcqs.size)
        vm.toggleExamOptionalBlock(7) // blocked when 4 already selected -> validation warning
        assertNotNull(vm.examSessionState.value.validationWarning)
        vm.toggleExamOptionalBlock(5) // deselect Q5 -> now 3
        vm.toggleExamOptionalBlock(7) // select Q7 -> now {2,3,4,7}
        assertEquals(setOf(2, 3, 4, 7), vm.examSessionState.value.selectedOptionalNumbers)
    }
}
