package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ExamTrack(val code: String, val label: String, val shortLabel: String) {
    ALL("ALL", "सर्व परीक्षा", "सर्व"),
    UPSC("UPSC", "UPSC नागरी सेवा", "UPSC"),
    MPSC("MPSC", "MPSC राज्यसेवा", "राज्यसेवा"),
    GAT_BC("GAT_BC", "MPSC गट ब व क", "गट ब/क"),
    POLICE("POLICE", "पोलीस भरती", "पोलीस"),
    TALATHI("TALATHI", "तलाठी / सरळसेवा", "तलाठी");

    companion object {
        fun fromCode(raw: String?): ExamTrack =
            entries.firstOrNull { it.code == raw } ?: ALL
    }
}

enum class StudyMedium(val code: String, val label: String) {
    ENGLISH("ENGLISH", "इंग्रजी (English)"),
    MARATHI("MARATHI", "मराठी माध्यम"),
    BILINGUAL("BILINGUAL", "द्विभाषिक (मराठी + इंग्रजी)");

    companion object {
        fun fromCode(raw: String?): StudyMedium =
            entries.firstOrNull { it.code == raw } ?: BILINGUAL
    }
}

enum class SubscriptionTier(
    val code: String,
    val title: String,
    val priceInr: Int,
    val durationLabel: String,
    val savingsLabel: String,
    val perks: List<String>
) {
    FREE(
        code = "FREE",
        title = "मोफत पूर्वावलोकन",
        priceInr = 0,
        durationLabel = "कायम मोफत",
        savingsLabel = "",
        perks = listOf(
            "प्रत्येक बॅचमधील नमुना व्हिडिओ लेक्चर्स",
            "दररोजचे मोफत लाईव्ह मार्गदर्शन वर्ग",
            "सराव चाचण्यांचा प्रारंभिक संच"
        )
    ),
    MONTHLY(
        code = "MONTHLY",
        title = "मासिक पास",
        priceInr = 499,
        durationLabel = "/ महिना",
        savingsLabel = "लवचिक प्लॅन",
        perks = listOf(
            "सर्व रेकॉर्डेड व्हिडिओ बॅचेस अनलॉक",
            "लाईव्ह शिकवणी आणि PDF वर्ग नोट्स",
            "संपूर्ण मॉक टेस्ट सिरीज उपलब्ध"
        )
    ),
    HALF_YEARLY(
        code = "HALF_YEARLY",
        title = "६-माही यश पास",
        priceInr = 1999,
        durationLabel = "/ ६ महिने",
        savingsLabel = "३३% बचत",
        perks = listOf(
            "मासिक पासमधील सर्व सुविधा",
            "शंका निरसनास प्राधान्य",
            "विषयनिहाय PYQ प्रश्नसंच"
        )
    ),
    YEARLY(
        code = "YEARLY",
        title = "वार्षिक संकल्प पास",
        priceInr = 2999,
        durationLabel = "/ वर्ष",
        savingsLabel = "सर्वोत्तम • ५०% सूट",
        perks = listOf(
            "UPSC, MPSC, पोलीस व तलाठीचे सर्व कोर्सेस",
            "अमर्याद मॉक चाचण्या व सखोल विश्लेषण",
            "छापील पुस्तकांवर अतिरिक्त १५% सूट"
        )
    );

    companion object {
        fun fromCode(raw: String?): SubscriptionTier =
            entries.firstOrNull { it.code == raw } ?: FREE
    }
}

enum class BookFormat(val code: String, val label: String) {
    PAPERBACK("PAPERBACK", "छापील पुस्तक"),
    EBOOK("EBOOK", "ई-बुक PDF"),
    COMBO("COMBO", "प्रिंट + ई-बुक");

    companion object {
        fun fromCode(raw: String?): BookFormat =
            entries.firstOrNull { it.code == raw } ?: PAPERBACK
    }
}

// --- Firestore Persisted User Models ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "विद्यार्थी",
    val email: String = "",
    val targetExam: String = ExamTrack.MPSC.code,
    val medium: String = StudyMedium.MARATHI.code,
    val activePlan: String = SubscriptionTier.FREE.code,
    val studyStreak: Long = 1L,
    val totalCorrect: Long = 0L,
    val totalAttempted: Long = 0L,
    val testsCompleted: Long = 0L,
    val bookmarkedQuestionIds: List<String> = emptyList(),
    val remindedLiveIds: List<String> = emptyList(),
    val enrolledCourseIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val bookId: String = "",
    val title: String = "",
    val author: String = "",
    val examCategory: String = "",
    val format: String = BookFormat.PAPERBACK.code,
    val unitPrice: Long = 0L,
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookOrder(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val itemsSummary: String = "",
    val itemCount: Long = 1L,
    val totalAmount: Long = 0L,
    val shippingAddress: String = "",
    val phone: String = "",
    val status: String = "PLACED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseProgress(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val totalLessons: Long = 1L,
    val lastLessonTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveClassNote(
    @DocumentId val id: String = "",
    val liveClassId: String = "",
    val classTitle: String = "",
    val text: String = "",
    val noteType: String = "NOTE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val examCategory: String = "",
    val score: Double = 0.0,
    val maxScore: Double = 0.0,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val skippedCount: Long = 0L,
    val totalQuestions: Long = 1L,
    val durationSeconds: Long = 0L,
    val accuracyPercent: Long = 0L,
    val subjectStats: Map<String, String> = emptyMap(),
    val answersMap: Map<String, Long> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Firestore Remote Catalog Update Models (`drustiai/data/...`) ---

@Keep
@IgnoreExtraProperties
data class DrustiaiConfig(
    @DocumentId val id: String = "",
    val bannerTitle: String = "",
    val bannerSubtitle: String = "",
    val versionLabel: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RemoteBook(
    @DocumentId val id: String = "",
    val bookId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val examTrack: String = ExamTrack.MPSC.code,
    val format: String = BookFormat.PAPERBACK.code,
    val price: Long = 0L,
    val mrp: Long = 0L,
    val pages: Long = 100L,
    val edition: String = "",
    val language: String = "मराठी",
    val badge: String = "",
    val description: String = "",
    val highlights: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RemoteCourse(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val tagline: String = "दृष्टी AI बॅच",
    val examTrack: String = ExamTrack.MPSC.code,
    val language: String = "मराठी + इंग्रजी",
    val durationHours: Long = 100L,
    val badge: String = "",
    val includedInPro: Boolean = true,
    val singleCoursePrice: Long = 0L,
    val overview: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RemoteLiveSession(
    @DocumentId val id: String = "",
    val sessionId: String = "",
    val title: String = "",
    val subject: String = "",
    val examTrack: String = ExamTrack.MPSC.code,
    val status: String = "UPCOMING",
    val dayGroup: String = "आज",
    val timeLabel: String = "",
    val durationMinutes: Long = 60L,
    val topicSummary: String = "",
    val keyBoardNotes: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Static Catalog Domain Models ---

data class CatalogBook(
    val id: String,
    val title: String,
    val subtitle: String,
    val author: String,
    val examTrack: ExamTrack,
    val format: BookFormat,
    val price: Int,
    val mrp: Int,
    val rating: Double,
    val reviewCount: Int,
    val pages: Int,
    val edition: String,
    val language: String,
    val badge: String?,
    val description: String,
    val highlights: List<String>,
    val spineColorHex: Long,
    @DrawableRes val imageRes: Int
)

data class CourseLesson(
    val id: String,
    val title: String,
    val module: String,
    val durationMinutes: Int,
    val freePreview: Boolean,
    val keyTakeaways: String
)

data class CatalogCourse(
    val id: String,
    val title: String,
    val subtitle: String,
    val instructor: String,
    val instructorTitle: String,
    val examTrack: ExamTrack,
    val language: String,
    val rating: Double,
    val learnersLabel: String,
    val durationHours: Int,
    val badge: String,
    val includedInPro: Boolean,
    val singleCoursePrice: Int,
    val overview: String,
    val lessons: List<CourseLesson>,
    @DrawableRes val thumbnailRes: Int
)

enum class LiveStatus(val label: String) {
    LIVE_NOW("सध्या लाईव्ह"),
    UPCOMING("आगामी"),
    RECORDED("रेकॉर्डेड")
}

data class LiveClassSession(
    val id: String,
    val title: String,
    val subject: String,
    val educator: String,
    val examTrack: ExamTrack,
    val status: LiveStatus,
    val dayGroup: String,
    val timeLabel: String,
    val durationMinutes: Int,
    val learnersCount: Int,
    val topicSummary: String,
    val keyBoardNotes: List<String>,
    @DrawableRes val thumbnailRes: Int
)

data class MockQuestion(
    val id: String,
    val subject: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class MockTestPaper(
    val id: String,
    val title: String,
    val examTrack: ExamTrack,
    val difficulty: String,
    val durationMinutes: Int,
    val positiveMarks: Double,
    val negativeMarks: Double,
    val description: String,
    val badge: String?,
    val questions: List<MockQuestion>
) {
    val maxScore: Double get() = questions.size * positiveMarks
}

data class SubjectAnalyticsSummary(
    val subject: String,
    val correct: Int,
    val total: Int
) {
    val accuracyPercent: Int
        get() = if (total == 0) 0 else ((correct * 100f) / total).toInt().coerceIn(0, 100)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
