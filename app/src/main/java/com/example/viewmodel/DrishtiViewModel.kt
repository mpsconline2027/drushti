package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookFormat
import com.example.data.BookOrder
import com.example.data.CartItem
import com.example.data.CatalogBook
import com.example.data.CatalogCourse
import com.example.data.CatalogData
import com.example.data.CourseLesson
import com.example.data.CourseProgress
import com.example.data.DrishtiRepository
import com.example.data.DrustiaiConfig
import com.example.data.ExamTrack
import com.example.data.LiveClassNote
import com.example.data.LiveClassSession
import com.example.data.LiveStatus
import com.example.data.MockTestPaper
import com.example.data.RemoteBook
import com.example.data.RemoteCourse
import com.example.data.RemoteLiveSession
import com.example.data.StudyMedium
import com.example.data.SubjectAnalyticsSummary
import com.example.data.SubscriptionTier
import com.example.data.TestAttempt
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.R
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DrishtiViewModel(
    private val repository: DrishtiRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .toUiStateFlow("profile")

    val cartState: StateFlow<UiState<List<CartItem>>> = repository.observeCart(currentUserId)
        .toUiStateFlow("cart")

    val ordersState: StateFlow<UiState<List<BookOrder>>> = repository.observeOrders(currentUserId)
        .toUiStateFlow("orders")

    val courseProgressState: StateFlow<UiState<List<CourseProgress>>> =
        repository.observeCourseProgress(currentUserId).toUiStateFlow("courseProgress")

    val liveNotesState: StateFlow<UiState<List<LiveClassNote>>> =
        repository.observeLiveNotes(currentUserId).toUiStateFlow("liveNotes")

    val testAttemptsState: StateFlow<UiState<List<TestAttempt>>> =
        repository.observeTestAttempts(currentUserId).toUiStateFlow("testAttempts")

    val drustiaiConfig: StateFlow<DrustiaiConfig?> =
        repository.observeDrustiaiConfig(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val remoteBooks: StateFlow<List<RemoteBook>> =
        repository.observeRemoteBooks(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val remoteCourses: StateFlow<List<RemoteCourse>> =
        repository.observeRemoteCourses(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val remoteLiveSessions: StateFlow<List<RemoteLiveSession>> =
        repository.observeRemoteLiveSessions(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val booksList: StateFlow<List<CatalogBook>> = remoteBooks
        .map { remotes -> mergeBooks(CatalogData.books, remotes) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CatalogData.books)

    val coursesList: StateFlow<List<CatalogCourse>> = remoteCourses
        .map { remotes -> mergeCourses(CatalogData.courses, remotes) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CatalogData.courses)

    val liveSessionsList: StateFlow<List<LiveClassSession>> = remoteLiveSessions
        .map { remotes -> mergeLiveSessions(CatalogData.liveSessions, remotes) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CatalogData.liveSessions)

    val isDrustiaiAdmin: Boolean
        get() = initialEmail.equals(DRUSTIAI_ADMIN_EMAIL, ignoreCase = true)

    private val _selectedExamFilter = MutableStateFlow(ExamTrack.ALL)
    val selectedExamFilter: StateFlow<ExamTrack> = _selectedExamFilter.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _activeTestPaper = MutableStateFlow<MockTestPaper?>(null)
    val activeTestPaper: StateFlow<MockTestPaper?> = _activeTestPaper.asStateFlow()

    private val _reviewAttempt = MutableStateFlow<TestAttempt?>(null)
    val reviewAttempt: StateFlow<TestAttempt?> = _reviewAttempt.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(
                userId = currentUserId,
                displayName = initialDisplayName,
                email = initialEmail
            ).onFailure { err ->
                Log.w(TAG, "Failed ensuring profile exists: ${err.message}")
                _messages.tryEmit("प्रोफाइल सिंक करता आली नाही. इंटरनेट तपासा.")
            }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "माहिती लोड करता आली नाही"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val currentProfile: UserProfile?
        get() = (profileState.value as? UiState.Success)?.data

    val currentCart: List<CartItem>
        get() = (cartState.value as? UiState.Success)?.data.orEmpty()

    val currentProgressMap: Map<String, CourseProgress>
        get() = (courseProgressState.value as? UiState.Success)?.data
            ?.associateBy { it.courseId }.orEmpty()

    fun setExamFilter(track: ExamTrack) {
        _selectedExamFilter.value = track
    }

    fun selectTargetExam(track: ExamTrack) {
        _selectedExamFilter.value = track
        viewModelScope.launch {
            repository.updateTargetExam(currentUserId, track)
                .onSuccess { _messages.tryEmit("ध्येय परीक्षा निवडली: ${track.label}") }
                .onFailure { _messages.tryEmit("ध्येय परीक्षा अपडेट करता आली नाही.") }
        }
    }

    fun selectStudyMedium(medium: StudyMedium) {
        viewModelScope.launch {
            repository.updateStudyMedium(currentUserId, medium)
                .onSuccess { _messages.tryEmit("अभ्यासाचे माध्यम बदलले: ${medium.label}") }
                .onFailure { _messages.tryEmit("अभ्यासाचे माध्यम अपडेट करता आले नाही.") }
        }
    }

    fun activateSubscription(tier: SubscriptionTier) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateSubscriptionPlan(currentUserId, tier)
                .onSuccess {
                    val msg = if (tier == SubscriptionTier.FREE) {
                        "मोफत प्रीव्ह्यू प्लॅन सुरू केला."
                    } else {
                        "${tier.title} सक्रिय झाला! सर्व प्रो बॅचेस अनलॉक झाल्या."
                    }
                    _messages.tryEmit(msg)
                }
                .onFailure { _messages.tryEmit("सदस्यता प्लॅन अपडेट करता आला नाही.") }
            _isBusy.value = false
        }
    }

    // --- Books & Cart ---

    fun effectiveBookPrice(book: CatalogBook, activePlan: SubscriptionTier): Int =
        if (activePlan == SubscriptionTier.YEARLY) {
            ((book.price * 85) / 100).coerceAtLeast(1)
        } else {
            book.price
        }

    fun addBookToCart(book: CatalogBook) {
        val activePlan = SubscriptionTier.fromCode(currentProfile?.activePlan)
        val unitPrice = effectiveBookPrice(book, activePlan)
        val existingQty = currentCart.firstOrNull { it.bookId == book.id }?.quantity ?: 0L
        viewModelScope.launch {
            repository.addToCart(currentUserId, book, unitPrice, existingQty)
                .onSuccess { _messages.tryEmit("\"${book.title}\" कार्टमध्ये जोडले") }
                .onFailure { _messages.tryEmit("पुस्तक कार्टमध्ये जोडता आले नाही.") }
        }
    }

    fun updateCartItemQuantity(bookId: String, nextQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(currentUserId, bookId, nextQty)
                .onFailure { _messages.tryEmit("कार्टमधील संख्या अपडेट करता आली नाही.") }
        }
    }

    fun placeOrder(shippingAddress: String, phone: String, onSuccess: (String) -> Unit) {
        val items = currentCart
        if (items.isEmpty()) {
            _messages.tryEmit("ऑर्डर करण्यासाठी किमान एक पुस्तक कार्टमध्ये जोडा.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.placeBookOrder(currentUserId, items, shippingAddress, phone)
                .onSuccess { orderNum ->
                    _messages.tryEmit("ऑर्डर $orderNum निश्चित झाली!")
                    onSuccess(orderNum)
                }
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "ऑर्डर करता आली नाही.")
                }
            _isBusy.value = false
        }
    }

    // --- Video Courses ---

    fun enrollInCourse(course: CatalogCourse) {
        val enrolledIds = currentProfile?.enrolledCourseIds.orEmpty()
        viewModelScope.launch {
            _isBusy.value = true
            repository.enrollCourse(currentUserId, course, enrolledIds)
                .onSuccess { _messages.tryEmit("${course.title} मध्ये प्रवेश घेतला") }
                .onFailure { _messages.tryEmit("कोर्समध्ये प्रवेश घेता आला नाही.") }
            _isBusy.value = false
        }
    }

    fun toggleLessonComplete(course: CatalogCourse, lesson: CourseLesson) {
        val existing = currentProgressMap[course.id]
        val enrolledIds = currentProfile?.enrolledCourseIds.orEmpty()
        viewModelScope.launch {
            repository.toggleLessonComplete(
                userId = currentUserId,
                course = course,
                lesson = lesson,
                existingProgress = existing,
                currentEnrolledIds = enrolledIds
            ).onFailure { _messages.tryEmit("पाठाची प्रगती अपडेट करता आली नाही.") }
        }
    }

    // --- Live Teaching ---

    fun toggleLiveReminder(session: LiveClassSession) {
        val current = currentProfile?.remindedLiveIds.orEmpty()
        viewModelScope.launch {
            repository.toggleLiveReminder(currentUserId, session.id, current)
                .onSuccess { reminded ->
                    _messages.tryEmit(
                        if (reminded) "${session.timeLabel} साठी स्मरणपत्र सेट झाले"
                        else "स्मरणपत्र काढले"
                    )
                }
                .onFailure { _messages.tryEmit("स्मरणपत्र अपडेट करता आले नाही.") }
        }
    }

    fun postLiveNote(session: LiveClassSession, text: String, noteType: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveLiveNote(currentUserId, session, text, noteType)
                .onSuccess {
                    _messages.tryEmit(
                        if (noteType == "DOUBT") "शंका वर्ग डेस्ककडे पाठवली."
                        else "अभ्यास टीप जतन झाली."
                    )
                    onSuccess()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "टीप जतन करता आली नाही.")
                }
            _isBusy.value = false
        }
    }

    fun deleteLiveNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteLiveNote(currentUserId, noteId)
                .onFailure { _messages.tryEmit("टीप हटवता आली नाही.") }
        }
    }

    // --- Mock Tests & Analytics ---

    fun startMockTest(paper: MockTestPaper) {
        _reviewAttempt.value = null
        _activeTestPaper.value = paper
    }

    fun exitMockTest() {
        _activeTestPaper.value = null
    }

    fun openAttemptReview(attempt: TestAttempt) {
        _activeTestPaper.value = null
        _reviewAttempt.value = attempt
    }

    fun closeAttemptReview() {
        _reviewAttempt.value = null
    }

    fun toggleQuestionBookmark(questionId: String) {
        val current = currentProfile?.bookmarkedQuestionIds.orEmpty()
        viewModelScope.launch {
            repository.toggleBookmark(currentUserId, questionId, current)
                .onSuccess { saved ->
                    _messages.tryEmit(if (saved) "प्रश्न बुकमार्क केला" else "बुकमार्क काढला")
                }
                .onFailure { _messages.tryEmit("बुकमार्क अपडेट करता आला नाही.") }
        }
    }

    fun submitMockTest(
        paper: MockTestPaper,
        selectedAnswers: Map<String, Int>,
        durationSeconds: Int
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.submitMockTest(currentUserId, paper, selectedAnswers, durationSeconds)
                .onSuccess { attempt ->
                    _activeTestPaper.value = null
                    _reviewAttempt.value = attempt
                    _messages.tryEmit("चाचणी सबमिट झाली! अचूकता: ${attempt.accuracyPercent}%")
                }
                .onFailure {
                    _messages.tryEmit("चाचणी निकाल जतन करता आला नाही. इंटरनेट तपासा.")
                }
            _isBusy.value = false
        }
    }

    fun deleteAttempt(attemptId: String) {
        viewModelScope.launch {
            repository.deleteTestAttempt(currentUserId, attemptId)
                .onSuccess { _messages.tryEmit("चाचणी नोंद इतिहासातून हटवली.") }
                .onFailure { _messages.tryEmit("चाचणी नोंद हटवता आली नाही.") }
        }
    }

    // --- दृष्टी AI Remote Data Updates (`drustiai/data`) ---

    fun saveDrustiaiBanner(
        bannerTitle: String,
        bannerSubtitle: String,
        versionLabel: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveDrustiaiBanner(currentUserId, bannerTitle, bannerSubtitle, versionLabel)
                .onSuccess {
                    _messages.tryEmit("drustiai/data बॅनर अपडेट झाला!")
                    onSuccess()
                }
                .onFailure { _messages.tryEmit("बॅनर अपडेट करता आला नाही. ॲडमिन खाते तपासा.") }
            _isBusy.value = false
        }
    }

    fun saveRemoteBook(
        bookId: String,
        title: String,
        subtitle: String,
        examTrack: ExamTrack,
        format: BookFormat,
        price: Int,
        mrp: Int,
        edition: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertRemoteBook(
                userId = currentUserId,
                bookId = bookId,
                title = title,
                subtitle = subtitle,
                examTrack = examTrack,
                format = format,
                price = price,
                mrp = mrp,
                edition = edition
            ).onSuccess {
                _messages.tryEmit("पुस्तक drustiai/data/books मध्ये अपडेट झाले!")
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: "पुस्तक अपडेट करता आले नाही.")
            }
            _isBusy.value = false
        }
    }

    fun saveRemoteLiveSession(
        sessionId: String,
        title: String,
        subject: String,
        examTrack: ExamTrack,
        status: LiveStatus,
        timeLabel: String,
        durationMinutes: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertRemoteLiveSession(
                userId = currentUserId,
                sessionId = sessionId,
                title = title,
                subject = subject,
                examTrack = examTrack,
                status = status,
                timeLabel = timeLabel,
                durationMinutes = durationMinutes
            ).onSuccess {
                _messages.tryEmit("लाईव्ह वर्ग drustiai/data/live मध्ये अपडेट झाला!")
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: "लाईव्ह वर्ग अपडेट करता आला नाही.")
            }
            _isBusy.value = false
        }
    }

    companion object {
        private const val TAG = "DrishtiVM"
        private const val STOP_TIMEOUT_MS = 5000L
        const val DRUSTIAI_ADMIN_EMAIL = "mpsconline2027@gmail.com"

        private fun mergeBooks(base: List<CatalogBook>, remotes: List<RemoteBook>): List<CatalogBook> {
            if (remotes.isEmpty()) return base
            val map = linkedMapOf<String, CatalogBook>()
            base.forEach { map[it.id] = it }
            remotes.forEach { r ->
                val id = r.bookId.ifBlank { r.id }
                if (id.isBlank() || r.title.isBlank()) return@forEach
                val prev = map[id]
                map[id] = CatalogBook(
                    id = id,
                    title = r.title,
                    subtitle = r.subtitle.ifBlank { prev?.subtitle ?: "" },
                    author = "दृष्टी AI",
                    examTrack = ExamTrack.fromCode(r.examTrack).takeIf { it != ExamTrack.ALL } ?: (prev?.examTrack ?: ExamTrack.MPSC),
                    format = BookFormat.fromCode(r.format),
                    price = r.price.toInt().coerceAtLeast(0),
                    mrp = r.mrp.toInt().coerceAtLeast(r.price.toInt()),
                    rating = prev?.rating ?: 4.9,
                    reviewCount = prev?.reviewCount ?: 120,
                    pages = r.pages.toInt().coerceAtLeast(1),
                    edition = r.edition.ifBlank { prev?.edition ?: "२०२६ आवृत्ती" },
                    language = r.language.ifBlank { "मराठी" },
                    badge = r.badge.ifBlank { null },
                    description = r.description.ifBlank { prev?.description ?: "दृष्टी AI परीक्षा मार्गदर्शक पुस्तक." },
                    highlights = r.highlights.ifEmpty { prev?.highlights ?: listOf("दृष्टी AI अद्ययावत अभ्यास साहित्य") },
                    spineColorHex = prev?.spineColorHex ?: 0xFF0B2341,
                    imageRes = prev?.imageRes ?: R.drawable.img_books_collection
                )
            }
            return map.values.toList()
        }

        private fun mergeCourses(base: List<CatalogCourse>, remotes: List<RemoteCourse>): List<CatalogCourse> {
            if (remotes.isEmpty()) return base
            val map = linkedMapOf<String, CatalogCourse>()
            base.forEach { map[it.id] = it }
            remotes.forEach { r ->
                val id = r.courseId.ifBlank { r.id }
                if (id.isBlank() || r.title.isBlank()) return@forEach
                val prev = map[id]
                map[id] = CatalogCourse(
                    id = id,
                    title = r.title,
                    subtitle = r.subtitle.ifBlank { prev?.subtitle ?: "" },
                    instructor = "दृष्टी AI",
                    instructorTitle = r.tagline.ifBlank { prev?.instructorTitle ?: "दृष्टी AI बॅच" },
                    examTrack = ExamTrack.fromCode(r.examTrack).takeIf { it != ExamTrack.ALL } ?: (prev?.examTrack ?: ExamTrack.MPSC),
                    language = r.language.ifBlank { "मराठी + इंग्रजी" },
                    rating = prev?.rating ?: 4.9,
                    learnersLabel = prev?.learnersLabel ?: "नवीन बॅच",
                    durationHours = r.durationHours.toInt().coerceAtLeast(1),
                    badge = r.badge.ifBlank { "अद्ययावत" },
                    includedInPro = r.includedInPro,
                    singleCoursePrice = r.singleCoursePrice.toInt().coerceAtLeast(0),
                    overview = r.overview.ifBlank { prev?.overview ?: "" },
                    lessons = prev?.lessons ?: listOf(
                        CourseLesson("${id}_l1", "अभ्यासक्रम परिचय व नियोजन", "मार्गदर्शन", 30, true, "दृष्टी AI कडून परीक्षेची संपूर्ण रणनीती.")
                    ),
                    thumbnailRes = prev?.thumbnailRes ?: R.drawable.img_course_foundation
                )
            }
            return map.values.toList()
        }

        private fun mergeLiveSessions(
            base: List<LiveClassSession>,
            remotes: List<RemoteLiveSession>
        ): List<LiveClassSession> {
            if (remotes.isEmpty()) return base
            val map = linkedMapOf<String, LiveClassSession>()
            base.forEach { map[it.id] = it }
            remotes.forEach { r ->
                val id = r.sessionId.ifBlank { r.id }
                if (id.isBlank() || r.title.isBlank()) return@forEach
                val prev = map[id]
                val status = LiveStatus.entries.firstOrNull { it.name == r.status } ?: LiveStatus.UPCOMING
                map[id] = LiveClassSession(
                    id = id,
                    title = r.title,
                    subject = r.subject.ifBlank { prev?.subject ?: "सामान्य ज्ञान" },
                    educator = "दृष्टी AI",
                    examTrack = ExamTrack.fromCode(r.examTrack).takeIf { it != ExamTrack.ALL } ?: (prev?.examTrack ?: ExamTrack.MPSC),
                    status = status,
                    dayGroup = r.dayGroup.ifBlank { "आज" },
                    timeLabel = r.timeLabel.ifBlank { "आज" },
                    durationMinutes = r.durationMinutes.toInt().coerceAtLeast(1),
                    learnersCount = prev?.learnersCount ?: 450,
                    topicSummary = r.topicSummary.ifBlank { prev?.topicSummary ?: "" },
                    keyBoardNotes = r.keyBoardNotes.ifEmpty { prev?.keyBoardNotes ?: listOf("महत्त्वाचे मुद्दे येथे जतन करा.") },
                    thumbnailRes = prev?.thumbnailRes ?: R.drawable.img_live_class_studio
                )
            }
            return map.values.toList()
        }

        fun computeSubjectAnalytics(attempts: List<TestAttempt>): List<SubjectAnalyticsSummary> {
            val tally = linkedMapOf<String, Pair<Int, Int>>()
            attempts.forEach { att ->
                att.subjectStats.forEach { (subject, ratio) ->
                    val parts = ratio.split("/")
                    val c = parts.getOrNull(0)?.toIntOrNull() ?: 0
                    val t = parts.getOrNull(1)?.toIntOrNull() ?: 0
                    val prev = tally[subject] ?: (0 to 0)
                    tally[subject] = (prev.first + c) to (prev.second + t)
                }
            }
            return tally.map { (subject, pair) ->
                SubjectAnalyticsSummary(subject, pair.first, pair.second)
            }.sortedByDescending { it.accuracyPercent }
        }
    }
}
