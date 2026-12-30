package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.CatalogBook
import com.example.data.CatalogCourse
import com.example.data.CatalogData
import com.example.data.DrishtiRepository
import com.example.data.LiveClassSession
import com.example.data.SubscriptionTier
import com.example.data.UiState
import com.example.ui.components.DrishtiTopBar
import com.example.ui.screens.AttemptReviewScreen
import com.example.ui.screens.BookDetailSheet
import com.example.ui.screens.BooksScreen
import com.example.ui.screens.CartCheckoutSheet
import com.example.ui.screens.CourseDetailSheet
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DrustiaiDataUpdateSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveClassroomSheet
import com.example.ui.screens.LiveScreen
import com.example.ui.screens.MockTestRunnerScreen
import com.example.ui.screens.ProfileSheet
import com.example.ui.screens.SubscriptionPlansSheet
import com.example.ui.screens.TestsAndAnalyticsScreen
import com.example.ui.theme.DrishtiAiTheme
import com.example.viewmodel.DrishtiViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DrishtiAiTheme {
                DrishtiAppRoot()
            }
        }
    }
}

private data class NavDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
    val headerTitle: String
)

private val destinations = listOf(
    NavDestination(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home", "दृष्टी AI"),
    NavDestination(R.string.nav_books, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_books", "पुस्तक भांडार"),
    NavDestination(R.string.nav_courses, Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle, "nav_courses", "व्हिडिओ कोर्सेस"),
    NavDestination(R.string.nav_live, Icons.Filled.LiveTv, Icons.Outlined.LiveTv, "nav_live", "लाईव्ह वर्ग"),
    NavDestination(R.string.nav_tests, Icons.Filled.Analytics, Icons.Outlined.Analytics, "nav_tests", "चाचण्या व विश्लेषण")
)

@Composable
private fun DrishtiAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedAppShell(
                uid = user.uid,
                displayName = user.displayName ?: "विद्यार्थी",
                email = user.email.orEmpty()
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    uid: String,
    displayName: String,
    email: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: DrishtiViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                DrishtiViewModel(
                    repository = DrishtiRepository(db),
                    currentUserId = uid,
                    initialDisplayName = displayName,
                    initialEmail = email
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val cartState by vm.cartState.collectAsStateWithLifecycle()
    val ordersState by vm.ordersState.collectAsStateWithLifecycle()
    val progressState by vm.courseProgressState.collectAsStateWithLifecycle()
    val liveNotesState by vm.liveNotesState.collectAsStateWithLifecycle()
    val attemptsState by vm.testAttemptsState.collectAsStateWithLifecycle()
    val booksList by vm.booksList.collectAsStateWithLifecycle()
    val coursesList by vm.coursesList.collectAsStateWithLifecycle()
    val sessionsList by vm.liveSessionsList.collectAsStateWithLifecycle()
    val drustiaiConfig by vm.drustiaiConfig.collectAsStateWithLifecycle()
    val remoteBooks by vm.remoteBooks.collectAsStateWithLifecycle()
    val remoteCourses by vm.remoteCourses.collectAsStateWithLifecycle()
    val remoteLive by vm.remoteLiveSessions.collectAsStateWithLifecycle()
    val selectedExam by vm.selectedExamFilter.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val activeTestPaper by vm.activeTestPaper.collectAsStateWithLifecycle()
    val reviewAttempt by vm.reviewAttempt.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        vm.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val cartItems = (cartState as? UiState.Success)?.data.orEmpty()
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val progressList = (progressState as? UiState.Success)?.data.orEmpty()
    val progressMap = remember(progressList) { progressList.associateBy { it.courseId } }
    val liveNotes = (liveNotesState as? UiState.Success)?.data.orEmpty()
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val activePlan = SubscriptionTier.fromCode(profile?.activePlan)
    val cartCount = cartItems.sumOf { it.quantity }.toInt()

    var currentTab by remember { mutableIntStateOf(0) }
    var selectedBook by remember { mutableStateOf<CatalogBook?>(null) }
    var selectedCourse by remember { mutableStateOf<CatalogCourse?>(null) }
    var selectedLiveSession by remember { mutableStateOf<LiveClassSession?>(null) }
    var showCartSheet by remember { mutableStateOf(false) }
    var showPlansSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showDataUpdateSheet by remember { mutableStateOf(false) }

    // Full-screen routes for active mock test and solution review
    val paper = activeTestPaper
    val review = reviewAttempt
    if (paper != null) {
        MockTestRunnerScreen(
            paper = paper,
            bookmarkedIds = profile?.bookmarkedQuestionIds.orEmpty(),
            isBusy = isBusy,
            onToggleBookmark = vm::toggleQuestionBookmark,
            onExit = vm::exitMockTest,
            onSubmit = { answers, durationSec ->
                vm.submitMockTest(paper, answers, durationSec)
            }
        )
        return
    }
    if (review != null) {
        AttemptReviewScreen(
            attempt = review,
            bookmarkedIds = profile?.bookmarkedQuestionIds.orEmpty(),
            onToggleBookmark = vm::toggleQuestionBookmark,
            onClose = vm::closeAttemptReview,
            onRetake = vm::startMockTest
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        destinations.forEachIndexed { index, dest ->
                            val selected = currentTab == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.padding(top = 12.dp))
                        destinations.forEachIndexed { index, dest ->
                            val selected = currentTab == index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    DrishtiTopBar(
                        title = destinations[currentTab].headerTitle,
                        activePlan = activePlan,
                        cartCount = cartCount,
                        displayName = profile?.displayName ?: displayName,
                        onCartClick = { showCartSheet = true },
                        onProfileClick = { showProfileSheet = true }
                    )

                    if (profileState is UiState.Loading && attemptsState is UiState.Loading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        when (currentTab) {
                            0 -> HomeScreen(
                                profile = profile,
                                selectedExam = selectedExam,
                                booksList = booksList,
                                coursesList = coursesList,
                                sessionsList = sessionsList,
                                bannerSubtitle = drustiaiConfig?.bannerSubtitle.orEmpty(),
                                progressList = progressList,
                                attempts = attempts,
                                onSelectExam = vm::setExamFilter,
                                onNavigateTab = { currentTab = it },
                                onOpenBook = { selectedBook = it },
                                onOpenCourse = { selectedCourse = it },
                                onOpenLiveSession = { selectedLiveSession = it },
                                onStartQuickMock = { vm.startMockTest(CatalogData.mockTests.first()) },
                                onOpenPlans = { showPlansSheet = true }
                            )
                            1 -> BooksScreen(
                                selectedExam = selectedExam,
                                activePlan = activePlan,
                                booksList = booksList,
                                cartItems = cartItems,
                                orders = orders,
                                onSelectExam = vm::setExamFilter,
                                onSelectBook = { selectedBook = it },
                                onAddToCart = vm::addBookToCart,
                                onOpenCart = { showCartSheet = true },
                                effectivePrice = { vm.effectiveBookPrice(it, activePlan) }
                            )
                            2 -> CoursesScreen(
                                selectedExam = selectedExam,
                                activePlan = activePlan,
                                coursesList = coursesList,
                                enrolledCourseIds = profile?.enrolledCourseIds.orEmpty(),
                                progressMap = progressMap,
                                onSelectExam = vm::setExamFilter,
                                onOpenCourse = { selectedCourse = it },
                                onOpenSubscriptionSheet = { showPlansSheet = true }
                            )
                            3 -> LiveScreen(
                                selectedExam = selectedExam,
                                sessionsList = sessionsList,
                                remindedLiveIds = profile?.remindedLiveIds.orEmpty(),
                                savedNotes = liveNotes,
                                onSelectExam = vm::setExamFilter,
                                onToggleReminder = vm::toggleLiveReminder,
                                onOpenSession = { selectedLiveSession = it }
                            )
                            4 -> TestsAndAnalyticsScreen(
                                selectedExam = selectedExam,
                                attempts = attempts,
                                onSelectExam = vm::setExamFilter,
                                onStartTest = vm::startMockTest,
                                onReviewAttempt = vm::openAttemptReview,
                                onDeleteAttempt = vm::deleteAttempt
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheets
    selectedBook?.let { book ->
        BookDetailSheet(
            book = book,
            displayPrice = vm.effectiveBookPrice(book, activePlan),
            onDismiss = { selectedBook = null },
            onAddToCart = vm::addBookToCart
        )
    }

    selectedCourse?.let { course ->
        CourseDetailSheet(
            course = course,
            activePlan = activePlan,
            isEnrolled = course.id in profile?.enrolledCourseIds.orEmpty(),
            progress = progressMap[course.id],
            onDismiss = { selectedCourse = null },
            onEnroll = vm::enrollInCourse,
            onToggleLesson = vm::toggleLessonComplete,
            onOpenPlans = {
                selectedCourse = null
                showPlansSheet = true
            }
        )
    }

    selectedLiveSession?.let { session ->
        val sessionNotes = liveNotes.filter { it.liveClassId == session.id }
        LiveClassroomSheet(
            session = session,
            notesForSession = sessionNotes,
            isReminded = session.id in profile?.remindedLiveIds.orEmpty(),
            isBusy = isBusy,
            onDismiss = { selectedLiveSession = null },
            onToggleReminder = vm::toggleLiveReminder,
            onSaveNote = vm::postLiveNote,
            onDeleteNote = vm::deleteLiveNote
        )
    }

    if (showCartSheet) {
        CartCheckoutSheet(
            cartItems = cartItems,
            isBusy = isBusy,
            onDismiss = { showCartSheet = false },
            onUpdateQty = vm::updateCartItemQuantity,
            onPlaceOrder = vm::placeOrder
        )
    }

    if (showPlansSheet) {
        SubscriptionPlansSheet(
            activePlan = activePlan,
            isBusy = isBusy,
            onDismiss = { showPlansSheet = false },
            onSelectPlan = vm::activateSubscription
        )
    }

    if (showProfileSheet) {
        ProfileSheet(
            profile = profile,
            emailFallback = email,
            orderCount = orders.size,
            attemptCount = attempts.size,
            onDismiss = { showProfileSheet = false },
            onSelectTargetExam = vm::selectTargetExam,
            onSelectMedium = vm::selectStudyMedium,
            onOpenPlans = { showPlansSheet = true },
            onOpenDataPath = { showDataUpdateSheet = true },
            onSignOut = {
                showProfileSheet = false
                signOutUser(credentialManager = credentialManager, scope = scope)
            }
        )
    }

    if (showDataUpdateSheet) {
        DrustiaiDataUpdateSheet(
            config = drustiaiConfig,
            remoteBookCount = remoteBooks.size,
            remoteCourseCount = remoteCourses.size,
            remoteLiveCount = remoteLive.size,
            isAdmin = vm.isDrustiaiAdmin,
            isBusy = isBusy,
            onDismiss = { showDataUpdateSheet = false },
            onSaveBanner = { title, subtitle, version ->
                vm.saveDrustiaiBanner(title, subtitle, version)
            },
            onSaveBook = { id, title, subtitle, exam, format, price, mrp, edition ->
                vm.saveRemoteBook(id, title, subtitle, exam, format, price, mrp, edition)
            },
            onSaveLiveSession = { id, title, subject, exam, status, time, mins ->
                vm.saveRemoteLiveSession(id, title, subject, exam, status, time, mins)
            }
        )
    }
}
