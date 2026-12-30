package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class DrishtiRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(expectedUserId: String): String {
        val currentUid = auth.currentUser?.uid
            ?: error("बदल जतन करण्यासाठी कृपया Google ने साइन इन करा.")
        check(currentUid == expectedUserId) { "खाते बदलले आहे; कृपया पुन्हा प्रयत्न करा." }
        return currentUid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    // --- Real-time Observation Flows ---

    fun observeProfile(userId: String): Flow<UserProfile?> =
        userDoc(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logIfActiveError(error, OperationType.GET, "users/$userId", userId)
                throw error
            }

    fun observeCart(userId: String): Flow<List<CartItem>> =
        userDoc(userId).collection("cart")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "users/$userId/cart", userId)
                throw error
            }

    fun observeOrders(userId: String): Flow<List<BookOrder>> =
        userDoc(userId).collection("orders")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(BookOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "users/$userId/orders", userId)
                throw error
            }

    fun observeCourseProgress(userId: String): Flow<List<CourseProgress>> =
        userDoc(userId).collection("courseProgress")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CourseProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "users/$userId/courseProgress", userId)
                throw error
            }

    fun observeLiveNotes(userId: String): Flow<List<LiveClassNote>> =
        userDoc(userId).collection("liveNotes")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LiveClassNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "users/$userId/liveNotes", userId)
                throw error
            }

    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> =
        userDoc(userId).collection("testAttempts")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "users/$userId/testAttempts", userId)
                throw error
            }

    private fun drustiaiDataDoc() = db.collection("drustiai").document("data")

    fun observeDrustiaiConfig(userId: String): Flow<DrustiaiConfig?> =
        drustiaiDataDoc()
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(DrustiaiConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logIfActiveError(error, OperationType.GET, "drustiai/data", userId)
                emit(null)
            }

    fun observeRemoteBooks(userId: String): Flow<List<RemoteBook>> =
        drustiaiDataDoc().collection("books")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(RemoteBook::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "drustiai/data/books", userId)
                emit(emptyList())
            }

    fun observeRemoteCourses(userId: String): Flow<List<RemoteCourse>> =
        drustiaiDataDoc().collection("courses")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(RemoteCourse::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "drustiai/data/courses", userId)
                emit(emptyList())
            }

    fun observeRemoteLiveSessions(userId: String): Flow<List<RemoteLiveSession>> =
        drustiaiDataDoc().collection("live")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(RemoteLiveSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logIfActiveError(error, OperationType.LIST, "drustiai/data/live", userId)
                emit(emptyList())
            }

    private fun logIfActiveError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        if (auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(firestoreError ?: error, op, path)
        }
    }

    // --- Profile Initialization & Mutations ---

    suspend fun ensureProfileExists(
        userId: String,
        displayName: String,
        email: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "users/$userId") {
        val uid = requireUserId(userId)
        val docRef = userDoc(uid)
        val snapshot = docRef.get().await()
        if (!snapshot.exists()) {
            val cleanName = displayName.trim().take(80).ifBlank { "विद्यार्थी" }
            val cleanEmail = email.trim().take(120)
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "displayName" to cleanName,
                "targetExam" to ExamTrack.MPSC.code,
                "medium" to StudyMedium.MARATHI.code,
                "activePlan" to SubscriptionTier.FREE.code,
                "studyStreak" to 1,
                "totalCorrect" to 0,
                "totalAttempted" to 0,
                "testsCompleted" to 0,
                "bookmarkedQuestionIds" to emptyList<String>(),
                "remindedLiveIds" to emptyList<String>(),
                "enrolledCourseIds" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanEmail.isNotEmpty()) {
                payload["email"] = cleanEmail
            }
            docRef.set(payload).await()
        }
    }

    suspend fun updateTargetExam(userId: String, track: ExamTrack): Result<Unit> =
        runMutation(OperationType.UPDATE, "users/$userId") {
            val uid = requireUserId(userId)
            userDoc(uid).update(
                mapOf(
                    "targetExam" to track.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun updateStudyMedium(userId: String, medium: StudyMedium): Result<Unit> =
        runMutation(OperationType.UPDATE, "users/$userId") {
            val uid = requireUserId(userId)
            userDoc(uid).update(
                mapOf(
                    "medium" to medium.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun updateSubscriptionPlan(userId: String, tier: SubscriptionTier): Result<Unit> =
        runMutation(OperationType.UPDATE, "users/$userId") {
            val uid = requireUserId(userId)
            userDoc(uid).update(
                mapOf(
                    "activePlan" to tier.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun toggleLiveReminder(
        userId: String,
        liveClassId: String,
        currentList: List<String>
    ): Result<Boolean> = runMutation(OperationType.UPDATE, "users/$userId") {
        val uid = requireUserId(userId)
        val alreadyReminded = liveClassId in currentList
        val updatedList = if (alreadyReminded) {
            currentList.filterNot { it == liveClassId }
        } else {
            (currentList + liveClassId).distinct().take(100)
        }
        userDoc(uid).update(
            mapOf(
                "remindedLiveIds" to updatedList,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        !alreadyReminded
    }

    suspend fun toggleBookmark(
        userId: String,
        questionId: String,
        currentList: List<String>
    ): Result<Boolean> = runMutation(OperationType.UPDATE, "users/$userId") {
        val uid = requireUserId(userId)
        val alreadySaved = questionId in currentList
        val updated = if (alreadySaved) {
            currentList.filterNot { it == questionId }
        } else {
            (currentList + questionId).distinct().take(200)
        }
        userDoc(uid).update(
            mapOf(
                "bookmarkedQuestionIds" to updated,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        !alreadySaved
    }

    // --- Cart & Orders ---

    suspend fun addToCart(
        userId: String,
        book: CatalogBook,
        discountedUnitPrice: Int,
        existingQty: Long = 0L
    ): Result<Unit> = runMutation(OperationType.WRITE, "users/$userId/cart/${book.id}") {
        val uid = requireUserId(userId)
        val ref = userDoc(uid).collection("cart").document(book.id)
        if (existingQty > 0L) {
            val nextQty = (existingQty + 1L).coerceAtMost(20L)
            ref.update(
                mapOf(
                    "quantity" to nextQty,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.set(
                mapOf(
                    "bookId" to book.id,
                    "title" to book.title.take(150),
                    "author" to book.author.take(100),
                    "examCategory" to book.examTrack.code.take(40),
                    "format" to book.format.code,
                    "unitPrice" to discountedUnitPrice.coerceIn(0, 50000),
                    "quantity" to 1,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun updateCartQuantity(
        userId: String,
        bookId: String,
        quantity: Int
    ): Result<Unit> = runMutation(OperationType.UPDATE, "users/$userId/cart/$bookId") {
        val uid = requireUserId(userId)
        val ref = userDoc(uid).collection("cart").document(bookId)
        if (quantity <= 0) {
            ref.delete().await()
        } else {
            ref.update(
                mapOf(
                    "quantity" to quantity.coerceIn(1, 20),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun placeBookOrder(
        userId: String,
        cartItems: List<CartItem>,
        shippingAddress: String,
        phone: String
    ): Result<String> = runMutation(OperationType.CREATE, "users/$userId/orders") {
        val uid = requireUserId(userId)
        require(cartItems.isNotEmpty()) { "तुमची कार्ट रिकामी आहे." }
        val cleanAddress = shippingAddress.trim()
        val cleanPhone = phone.trim()
        require(cleanAddress.length in 5..300) { "योग्य वितरण पत्ता प्रविष्ट करा (५–३०० अक्षरे)." }
        require(cleanPhone.length in 7..20) { "योग्य संपर्क क्रमांक प्रविष्ट करा." }

        val itemCount = cartItems.sumOf { it.quantity }.coerceIn(1L, 100L)
        val totalAmount = cartItems.sumOf { it.unitPrice * it.quantity }.coerceIn(0L, 500000L)
        val summary = cartItems.joinToString(", ") { "${it.title} ×${it.quantity}" }.take(500)
        val orderNum = "DR-${System.currentTimeMillis().toString().takeLast(6)}"
        val orderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(16)}"

        val batch = db.batch()
        val orderRef = userDoc(uid).collection("orders").document(orderId)
        batch.set(
            orderRef,
            mapOf(
                "orderNumber" to orderNum,
                "itemsSummary" to summary,
                "itemCount" to itemCount,
                "totalAmount" to totalAmount,
                "shippingAddress" to cleanAddress,
                "phone" to cleanPhone,
                "status" to "PLACED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        cartItems.forEach { item ->
            batch.delete(userDoc(uid).collection("cart").document(item.bookId))
        }
        batch.commit().await()
        orderNum
    }

    // --- Video Courses & Lesson Progress ---

    suspend fun enrollCourse(
        userId: String,
        course: CatalogCourse,
        currentEnrolledIds: List<String>
    ): Result<Unit> = runMutation(OperationType.WRITE, "users/$userId/courseProgress/${course.id}") {
        val uid = requireUserId(userId)
        val updatedIds = (currentEnrolledIds + course.id).distinct().take(100)
        val batch = db.batch()
        batch.update(
            userDoc(uid),
            mapOf(
                "enrolledCourseIds" to updatedIds,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        val progressRef = userDoc(uid).collection("courseProgress").document(course.id)
        val exists = progressRef.get().await().exists()
        if (!exists) {
            batch.set(
                progressRef,
                mapOf(
                    "courseId" to course.id,
                    "courseTitle" to course.title.take(150),
                    "completedLessonIds" to emptyList<String>(),
                    "totalLessons" to course.lessons.size.coerceAtLeast(1),
                    "lastLessonTitle" to (course.lessons.firstOrNull()?.title?.take(150) ?: ""),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    suspend fun toggleLessonComplete(
        userId: String,
        course: CatalogCourse,
        lesson: CourseLesson,
        existingProgress: CourseProgress?,
        currentEnrolledIds: List<String>
    ): Result<Unit> = runMutation(OperationType.WRITE, "users/$userId/courseProgress/${course.id}") {
        val uid = requireUserId(userId)
        val prev = existingProgress?.completedLessonIds ?: emptyList()
        val nextCompleted = if (lesson.id in prev) {
            prev.filterNot { it == lesson.id }
        } else {
            (prev + lesson.id).distinct().take(200)
        }
        val progressRef = userDoc(uid).collection("courseProgress").document(course.id)
        if (existingProgress == null) {
            val batch = db.batch()
            batch.set(
                progressRef,
                mapOf(
                    "courseId" to course.id,
                    "courseTitle" to course.title.take(150),
                    "completedLessonIds" to nextCompleted,
                    "totalLessons" to course.lessons.size.coerceAtLeast(1),
                    "lastLessonTitle" to lesson.title.take(150),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (course.id !in currentEnrolledIds) {
                batch.update(
                    userDoc(uid),
                    mapOf(
                        "enrolledCourseIds" to (currentEnrolledIds + course.id).distinct().take(100),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        } else {
            progressRef.update(
                mapOf(
                    "completedLessonIds" to nextCompleted,
                    "lastLessonTitle" to lesson.title.take(150),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Live Teaching Notes & Doubts ---

    suspend fun saveLiveNote(
        userId: String,
        session: LiveClassSession,
        text: String,
        noteType: String
    ): Result<Unit> = runMutation(OperationType.CREATE, "users/$userId/liveNotes") {
        val uid = requireUserId(userId)
        val cleanText = text.trim()
        require(cleanText.length in 1..500) { "१ ते ५०० अक्षरांपर्यंत मजकूर लिहा." }
        val safeType = if (noteType == "DOUBT") "DOUBT" else "NOTE"
        val noteId = "nt_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        userDoc(uid).collection("liveNotes").document(noteId).set(
            mapOf(
                "liveClassId" to session.id,
                "classTitle" to session.title.take(150),
                "text" to cleanText,
                "noteType" to safeType,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteLiveNote(userId: String, noteId: String): Result<Unit> =
        runMutation(OperationType.DELETE, "users/$userId/liveNotes/$noteId") {
            val uid = requireUserId(userId)
            userDoc(uid).collection("liveNotes").document(noteId).delete().await()
        }

    // --- Mock Test Submission & Analytics ---

    suspend fun submitMockTest(
        userId: String,
        paper: MockTestPaper,
        selectedAnswers: Map<String, Int>,
        durationSeconds: Int
    ): Result<TestAttempt> = runMutation(OperationType.CREATE, "users/$userId/testAttempts") {
        val uid = requireUserId(userId)
        var correct = 0
        var wrong = 0
        var skipped = 0
        val subjectCorrect = mutableMapOf<String, Int>()
        val subjectTotal = mutableMapOf<String, Int>()

        paper.questions.forEach { q ->
            subjectTotal[q.subject] = (subjectTotal[q.subject] ?: 0) + 1
            val chosen = selectedAnswers[q.id]
            when {
                chosen == null -> skipped++
                chosen == q.correctIndex -> {
                    correct++
                    subjectCorrect[q.subject] = (subjectCorrect[q.subject] ?: 0) + 1
                }
                else -> wrong++
            }
        }

        val rawScore = (correct * paper.positiveMarks) - (wrong * paper.negativeMarks)
        val roundedScore = kotlin.math.round(rawScore * 100.0) / 100.0
        val attempted = correct + wrong
        val accuracy = if (attempted == 0) 0 else ((correct * 100) / attempted).coerceIn(0, 100)
        val subjectStatsMap = subjectTotal.keys.take(20).associateWith { subj ->
            "${subjectCorrect[subj] ?: 0}/${subjectTotal[subj] ?: 0}"
        }
        val answersMap = selectedAnswers.mapValues { it.value.toLong() }
        val attemptId = "att_${UUID.randomUUID().toString().replace("-", "").take(16)}"

        val batch = db.batch()
        val attemptRef = userDoc(uid).collection("testAttempts").document(attemptId)
        batch.set(
            attemptRef,
            mapOf(
                "testId" to paper.id,
                "testTitle" to paper.title.take(150),
                "examCategory" to paper.examTrack.code.take(40),
                "score" to roundedScore,
                "maxScore" to paper.maxScore,
                "correctCount" to correct,
                "wrongCount" to wrong,
                "skippedCount" to skipped,
                "totalQuestions" to paper.questions.size,
                "durationSeconds" to durationSeconds.coerceIn(0, 86400),
                "accuracyPercent" to accuracy,
                "subjectStats" to subjectStatsMap,
                "answersMap" to answersMap,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            userDoc(uid),
            mapOf(
                "testsCompleted" to FieldValue.increment(1L),
                "totalCorrect" to FieldValue.increment(correct.toLong()),
                "totalAttempted" to FieldValue.increment(attempted.toLong()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()

        TestAttempt(
            id = attemptId,
            testId = paper.id,
            testTitle = paper.title,
            examCategory = paper.examTrack.code,
            score = roundedScore,
            maxScore = paper.maxScore,
            correctCount = correct.toLong(),
            wrongCount = wrong.toLong(),
            skippedCount = skipped.toLong(),
            totalQuestions = paper.questions.size.toLong(),
            durationSeconds = durationSeconds.toLong(),
            accuracyPercent = accuracy.toLong(),
            subjectStats = subjectStatsMap,
            answersMap = answersMap
        )
    }

    suspend fun deleteTestAttempt(userId: String, attemptId: String): Result<Unit> =
        runMutation(OperationType.DELETE, "users/$userId/testAttempts/$attemptId") {
            val uid = requireUserId(userId)
            userDoc(uid).collection("testAttempts").document(attemptId).delete().await()
        }

    // --- दृष्टी AI Remote Data Update Path (`/drustiai/data/...`) ---

    suspend fun saveDrustiaiBanner(
        userId: String,
        bannerTitle: String,
        bannerSubtitle: String,
        versionLabel: String
    ): Result<Unit> = runMutation(OperationType.WRITE, "drustiai/data") {
        requireUserId(userId)
        drustiaiDataDoc().set(
            mapOf(
                "bannerTitle" to bannerTitle.trim().take(120),
                "bannerSubtitle" to bannerSubtitle.trim().take(220),
                "versionLabel" to versionLabel.trim().take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun upsertRemoteBook(
        userId: String,
        bookId: String,
        title: String,
        subtitle: String,
        examTrack: ExamTrack,
        format: BookFormat,
        price: Int,
        mrp: Int,
        edition: String
    ): Result<Unit> = runMutation(OperationType.WRITE, "drustiai/data/books/$bookId") {
        requireUserId(userId)
        val cleanId = bookId.trim()
        require(cleanId.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) { "वैध पुस्तक ID टाका." }
        val cleanTitle = title.trim().take(150)
        require(cleanTitle.isNotEmpty()) { "पुस्तकाचे नाव आवश्यक आहे." }
        drustiaiDataDoc().collection("books").document(cleanId).set(
            mapOf(
                "bookId" to cleanId,
                "title" to cleanTitle,
                "subtitle" to subtitle.trim().take(200),
                "examTrack" to examTrack.code,
                "format" to format.code,
                "price" to price.coerceIn(0, 50000),
                "mrp" to mrp.coerceIn(0, 50000),
                "pages" to 320,
                "edition" to edition.trim().ifBlank { "२०२६ आवृत्ती" }.take(80),
                "language" to "मराठी",
                "badge" to "अद्ययावत",
                "description" to "दृष्टी AI मार्फत drustiai/data पाथवरून अपडेट केलेले पुस्तक.",
                "highlights" to listOf("दृष्टी AI अद्ययावत अभ्यास साहित्य"),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun upsertRemoteLiveSession(
        userId: String,
        sessionId: String,
        title: String,
        subject: String,
        examTrack: ExamTrack,
        status: LiveStatus,
        timeLabel: String,
        durationMinutes: Int
    ): Result<Unit> = runMutation(OperationType.WRITE, "drustiai/data/live/$sessionId") {
        requireUserId(userId)
        val cleanId = sessionId.trim()
        require(cleanId.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) { "वैध लाईव्ह वर्ग ID टाका." }
        val cleanTitle = title.trim().take(150)
        require(cleanTitle.isNotEmpty()) { "वर्गाचे शीर्षक आवश्यक आहे." }
        val groupLabel = when (status) {
            LiveStatus.LIVE_NOW -> "सध्या सुरू"
            LiveStatus.UPCOMING -> "आगामी"
            LiveStatus.RECORDED -> "मागील रेकॉर्डिंग्ज"
        }
        drustiaiDataDoc().collection("live").document(cleanId).set(
            mapOf(
                "sessionId" to cleanId,
                "title" to cleanTitle,
                "subject" to subject.trim().ifBlank { "सामान्य ज्ञान" }.take(80),
                "examTrack" to examTrack.code,
                "status" to status.name,
                "dayGroup" to groupLabel,
                "timeLabel" to timeLabel.trim().ifBlank { "आज" }.take(80),
                "durationMinutes" to durationMinutes.coerceIn(1, 600),
                "topicSummary" to "दृष्टी AI मार्फत drustiai/data पाथवरून अपडेट केलेले सत्र.",
                "keyBoardNotes" to listOf("वेळेवर वर्गात सामील व्हा व महत्त्वाच्या नोंदी जतन करा."),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private suspend inline fun <T> runMutation(
        operationType: OperationType,
        path: String,
        block: () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, operationType, path)
        Result.failure(e)
    }
}
