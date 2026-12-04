package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.configureAppCheck
import com.example.ui.screens.*
import com.example.ui.theme.EceSaathiTheme
import com.example.viewmodel.EceViewModel
import com.example.viewmodel.GurujiTeachingMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure App Check BEFORE setContent, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            EceSaathiTheme {
                EceSaathiRootApp()
            }
        }
    }
}

private val TOP_CHROME_ROUTES = setOf(
    "home", "subject_library", "practice", "labs", "progress"
)

@Composable
private fun EceSaathiRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    val navController = rememberNavController()
    val viewModel: EceViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showChrome = currentRoute in TOP_CHROME_ROUTES

    val navigateTopTab = remember(navController) {
        { route: String ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showChrome && !useNavRail) {
                    NavigationBar {
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home") },
                            selected = currentRoute == "home",
                            onClick = { navigateTopTab("home") }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Learn") },
                            label = { Text("Learn") },
                            selected = currentRoute == "subject_library",
                            onClick = { navigateTopTab("subject_library") }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Quiz, contentDescription = "PYQs") },
                            label = { Text("PYQs") },
                            selected = currentRoute == "practice",
                            onClick = { navigateTopTab("practice") }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Science, contentDescription = "Labs") },
                            label = { Text("Labs") },
                            selected = currentRoute == "labs",
                            onClick = { navigateTopTab("labs") }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.BarChart, contentDescription = "Progress") },
                            label = { Text("Progress") },
                            selected = currentRoute == "progress",
                            onClick = { navigateTopTab("progress") }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (showChrome) {
                    FloatingActionButton(
                        onClick = { navController.navigate("ai_guruji") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("fab_ai_guruji")
                    ) {
                        Icon(Icons.Default.SmartToy, contentDescription = "Ask Guruji AI", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (showChrome && useNavRail) {
                    NavigationRail {
                        NavigationRailItem(
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home") },
                            selected = currentRoute == "home",
                            onClick = { navigateTopTab("home") }
                        )
                        NavigationRailItem(
                            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Learn") },
                            label = { Text("Learn") },
                            selected = currentRoute == "subject_library",
                            onClick = { navigateTopTab("subject_library") }
                        )
                        NavigationRailItem(
                            icon = { Icon(Icons.Default.Quiz, contentDescription = "PYQs") },
                            label = { Text("PYQs") },
                            selected = currentRoute == "practice",
                            onClick = { navigateTopTab("practice") }
                        )
                        NavigationRailItem(
                            icon = { Icon(Icons.Default.Science, contentDescription = "Labs") },
                            label = { Text("Labs") },
                            selected = currentRoute == "labs",
                            onClick = { navigateTopTab("labs") }
                        )
                        NavigationRailItem(
                            icon = { Icon(Icons.Default.BarChart, contentDescription = "Progress") },
                            label = { Text("Progress") },
                            selected = currentRoute == "progress",
                            onClick = { navigateTopTab("progress") }
                        )
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    enterTransition = { fadeIn(tween(180)) },
                    exitTransition = { fadeOut(tween(140)) },
                    popEnterTransition = { fadeIn(tween(160)) },
                    popExitTransition = { fadeOut(tween(140)) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    composable("splash") {
                        val isDbReady by viewModel.isDbReady.collectAsStateWithLifecycle()
                        val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
                        SplashScreen(
                            isReady = isDbReady,
                            onNavigateToHome = {
                                val next = if (userProfile.onboardingCompleted) "home" else "onboarding"
                                navController.navigate(next) {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("onboarding") {
                        OnboardingScreen(
                            onFinishOnboarding = { lang, level, hours, weak, name ->
                                viewModel.updateOnboardingProfile(lang, level, hours, weak, name)
                                navController.navigate("home") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("home") {
                        val subjects by viewModel.subjects.collectAsStateWithLifecycle()
                        HomeScreen(
                            viewModel = viewModel,
                            subjects = subjects,
                            onNavigateToSubject = { code ->
                                viewModel.selectSubject(code)
                                navController.navigate("chapter_list")
                            },
                            onNavigateToAiGuruji = { navController.navigate("ai_guruji") },
                            onNavigateToPractice = {
                                viewModel.setPracticeWeakTopicFilter(false)
                                navController.navigate("practice")
                            },
                            onNavigateToWeakDrill = {
                                viewModel.setPracticeWeakTopicFilter(true)
                                navController.navigate("practice")
                            },
                            onNavigateToExam = { navController.navigate("exam_simulator") },
                            onNavigateToFormulas = { navController.navigate("formula_vault") },
                            onNavigateToMistakeBook = { navController.navigate("mistake_book") },
                            onNavigateToStudyPlanner = { navController.navigate("study_planner") },
                            onNavigateToBookLibrary = { navController.navigate("book_library") },
                            onNavigateToSettings = { navController.navigate("settings") },
                            onSearchHitClick = { hit ->
                                when (hit.hitType) {
                                    "LESSON" -> {
                                        if (hit.targetChapterId.isNotBlank()) {
                                            viewModel.loadLessonsForChapter(hit.targetChapterId)
                                            navController.navigate("lesson")
                                        }
                                    }
                                    "FORMULA" -> navController.navigate("formula_vault")
                                    "QUESTION" -> {
                                        viewModel.setPracticeWeakTopicFilter(false)
                                        navController.navigate("practice")
                                    }
                                    "PRACTICAL" -> {
                                        if (hit.targetLabId.isNotBlank()) {
                                            viewModel.selectLab(hit.targetLabId)
                                            navController.navigate("lab_detail")
                                        } else {
                                            navController.navigate("labs")
                                        }
                                    }
                                    "VIVA" -> navController.navigate("labs")
                                    else -> navController.navigate("book_library")
                                }
                            }
                        )
                    }
                    composable("subject_library") {
                        val subjects by viewModel.subjects.collectAsStateWithLifecycle()
                        SubjectLibraryScreen(
                            subjects = subjects,
                            onSelectSubject = { code ->
                                viewModel.selectSubject(code)
                                navController.navigate("chapter_list")
                            },
                            onNavigateToLabs = { navController.navigate("labs") }
                        )
                    }
                    composable("chapter_list") {
                        val currentSub by viewModel.currentSubjectCode.collectAsStateWithLifecycle()
                        val units by viewModel.units.collectAsStateWithLifecycle()
                        val chapters by viewModel.chapters.collectAsStateWithLifecycle()
                        ChapterListScreen(
                            subjectCode = currentSub,
                            units = units,
                            chapters = chapters,
                            onBack = { navController.popBackStack() },
                            onSelectChapter = { chapId ->
                                viewModel.loadLessonsForChapter(chapId)
                                navController.navigate("lesson")
                            },
                            onToggleChapterDone = { id, done -> viewModel.toggleChapterCompletion(id, done) }
                        )
                    }
                    composable("lesson") {
                        val lessons by viewModel.lessons.collectAsStateWithLifecycle()
                        LessonScreen(
                            lessons = lessons,
                            onBack = { navController.popBackStack() },
                            onToggleBookmark = { id, fav -> viewModel.toggleLessonBookmark(id, fav) },
                            onAskGuruji = { prompt ->
                                viewModel.askGuruji(prompt, GurujiTeachingMode.HINGLISH_STEP)
                                navController.navigate("ai_guruji")
                            },
                            onTeachItBack = {
                                viewModel.setTeachingMode(GurujiTeachingMode.TEACH_IT_BACK)
                                navController.navigate("ai_guruji")
                            }
                        )
                    }
                    composable("ai_guruji") {
                        AiGurujiScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                    }
                    composable("practice") {
                        val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
                        val questions by viewModel.questions.collectAsStateWithLifecycle()
                        val answersList by viewModel.allAnswers.collectAsStateWithLifecycle()
                        PracticeScreen(
                            viewModel = viewModel,
                            questions = allQuestions.ifEmpty { questions },
                            answers = answersList,
                            onBack = { navController.popBackStack() },
                            onAskGuruji = { prompt, mode ->
                                viewModel.askGuruji(prompt, mode)
                                navController.navigate("ai_guruji")
                            }
                        )
                    }
                    composable("labs") {
                        val practicals by viewModel.allPracticals.collectAsStateWithLifecycle()
                        val vivas by viewModel.allVivas.collectAsStateWithLifecycle()
                        LabsScreen(
                            labs = practicals,
                            vivas = vivas,
                            onBack = { navController.popBackStack() },
                            onSelectLab = { lab ->
                                viewModel.selectLab(lab.labId)
                                navController.navigate("lab_detail")
                            }
                        )
                    }
                    composable("lab_detail") {
                        val practicals by viewModel.allPracticals.collectAsStateWithLifecycle()
                        val selectedLabId by viewModel.selectedLabId.collectAsStateWithLifecycle()
                        val selectedLab = remember(practicals, selectedLabId) {
                            practicals.firstOrNull { it.labId == selectedLabId }
                        }
                        selectedLab?.let { lab ->
                            LabDetailScreen(lab = lab, onBack = { navController.popBackStack() })
                        }
                    }
                    composable("formula_vault") {
                        val allFormulas by viewModel.allFormulas.collectAsStateWithLifecycle()
                        val formulas by viewModel.formulas.collectAsStateWithLifecycle()
                        FormulaVaultScreen(
                            formulas = allFormulas.ifEmpty { formulas },
                            onToggleFavorite = { id, fav -> viewModel.toggleFormulaFavorite(id, fav) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("exam_simulator") {
                        val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
                        ExamSimulatorScreen(
                            viewModel = viewModel,
                            allQuestions = allQuestions,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("mistake_book") {
                        val mistakes by viewModel.mistakes.collectAsStateWithLifecycle()
                        MistakeBookScreen(
                            mistakes = mistakes,
                            onReviewMistake = { qId, right -> viewModel.reviewMistakeEntry(qId, right) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("study_planner") {
                        val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
                        val studyPlans by viewModel.allStudyPlans.collectAsStateWithLifecycle()
                        StudyPlannerScreen(
                            activePlanType = userProfile.activePlanType,
                            allPlans = studyPlans,
                            onSelectPlanType = { viewModel.setActiveStudyPlanType(it) },
                            onToggleTaskDone = { id, done -> viewModel.toggleStudyPlanDone(id, done) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("progress") {
                        val subjects by viewModel.subjects.collectAsStateWithLifecycle()
                        val examAttempts by viewModel.examAttempts.collectAsStateWithLifecycle()
                        val mistakes by viewModel.mistakes.collectAsStateWithLifecycle()
                        ProgressScreen(
                            viewModel = viewModel,
                            subjects = subjects,
                            attempts = examAttempts,
                            mistakes = mistakes,
                            isSignedIn = currentUser != null,
                            onNavigateToWeakDrill = {
                                viewModel.setPracticeWeakTopicFilter(true)
                                navController.navigate("practice")
                            }
                        )
                    }
                    composable("book_library") {
                        val sourcePages by viewModel.allSourcePages.collectAsStateWithLifecycle()
                        BookLibraryScreen(
                            sourcePages = sourcePages,
                            onAskGurujiAboutPage = { _, prompt ->
                                viewModel.askGuruji(prompt, GurujiTeachingMode.HINGLISH_STEP)
                                navController.navigate("ai_guruji")
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            viewModel = viewModel,
                            isSignedIn = currentUser != null,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
