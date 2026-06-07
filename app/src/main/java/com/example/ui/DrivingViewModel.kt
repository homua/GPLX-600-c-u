package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DrivingViewModel(
    private val repository: DrivingRepository,
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    // Selection properties
    val selectedLicense = MutableStateFlow("B2") // "B1", "B2", "C"
    val activeTab = MutableStateFlow("dashboard") // "dashboard", "practice", "test", "sahinh", "history", "ai_tutor"

    // --- Loading Questions & Filtering ---
    val allQuestions = repository.getQuestions()
    val selectedCategory = MutableStateFlow("Tất cả") // "Tất cả", "Khái niệm", "Văn hóa", "Kỹ thuật", "Biển báo", "Sa hình", "Điểm liệt"

    // Bookmarks set for instant lookup O(1)
    private val _bookmarkedIds = MutableStateFlow<Set<Int>>(emptySet())
    val bookmarkedIds: StateFlow<Set<Int>> = _bookmarkedIds.asStateFlow()

    // Persistent Exam History
    val examLogs = repository.allExamHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Practice Mode States
    val practiceQuestionIndex = MutableStateFlow(0)
    val chosenOptionIndex = MutableStateFlow<Int?>(null) // index of selected option
    val isAnswerRevealed = MutableStateFlow(false)
    val aiExplanation = MutableStateFlow<String?>(null)
    val isAiLoading = MutableStateFlow(false)

    // --- Mock Exam State ---
    val isExamActive = MutableStateFlow(false)
    val examQuestions = MutableStateFlow<List<Question>>(emptyList())
    val examAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap()) // QuestionId -> OptionIndex
    val examTimeSeconds = MutableStateFlow(0)
    val examResult = MutableStateFlow<ExamHistory?>(null)
    private var examTimerJob: Job? = null

    // --- Interactive Sa-hình Playground State ---
    val sahinhScenario = MutableStateFlow(0) // 0: Nhất Chớm, 1: Nhì Ưu, 2: Tam Đường, 3: Tứ Hướng
    val sahinhPlayState = MutableStateFlow(false) // Whether cars are currently moving
    val sahinhStepIndex = MutableStateFlow(0) // Explanatory step: 0, 1, 2, 3

    // --- AI Chat Tutor State ---
    val chatQuery = MutableStateFlow("")
    val chatHistory = MutableStateFlow<List<ChatMessage>>(emptyList())
    val isChatLoading = MutableStateFlow(false)

    init {
        // Collect bookmarks
        viewModelScope.launch {
            repository.allBookmarks.collect { bookmarks ->
                _bookmarkedIds.value = bookmarks.map { it.questionId }.toSet()
            }
        }
    }

    // Toggle Bookmarking
    fun toggleBookmark(questionId: Int) {
        viewModelScope.launch {
            repository.toggleBookmark(questionId)
        }
    }

    // Filtered questions in Practice
    fun getFilteredPracticeQuestions(): List<Question> {
        val cat = selectedCategory.value
        val list = when (cat) {
            "Tất cả" -> allQuestions
            "Điểm liệt" -> allQuestions.filter { it.isCritical }
            "Bookmarks" -> allQuestions.filter { bookmarkedIds.value.contains(it.id) }
            else -> allQuestions.filter { it.category == cat }
        }
        return list
    }

    fun selectCategory(category: String) {
        selectedCategory.value = category
        practiceQuestionIndex.value = 0
        resetPracticeAnswer()
    }

    fun resetPracticeAnswer() {
        chosenOptionIndex.value = null
        isAnswerRevealed.value = false
        aiExplanation.value = null
    }

    fun submitPracticeAnswer(question: Question, optionIndex: Int) {
        if (isAnswerRevealed.value) return
        chosenOptionIndex.value = optionIndex
        isAnswerRevealed.value = true
        val isCorrect = optionIndex == question.correctOptionIndex

        viewModelScope.launch {
            repository.updateQuestionProgress(question.id, isCorrect, optionIndex)
        }
    }

    // AI Explanation for Practice
    fun fetchAiExplanation(question: Question, optionIndex: Int) {
        isAiLoading.value = true
        aiExplanation.value = null
        viewModelScope.launch {
            val res = geminiRepository.explainQuestion(
                questionContent = question.content,
                chosenAnswer = question.options.getOrNull(optionIndex) ?: "Chưa chọn",
                isCorrect = optionIndex == question.correctOptionIndex
            )
            aiExplanation.value = res
            isAiLoading.value = false
        }
    }

    // --- Mock Exam controls ---
    fun startExam() {
        resetPracticeAnswer()
        val license = selectedLicense.value
        // Determine number of questions and timer
        val count = when (license) {
            "B1" -> 30
            "B2" -> 35
            "C" -> 40
            else -> 35
        }
        val durationMinutes = when (license) {
            "B1" -> 20
            "B2" -> 22
            "C" -> 24
            else -> 22
        }

        // Gather standard distribution:
        // Include at least 2 critical (điểm liệt) questions, and random of other categories
        val criticals = allQuestions.filter { it.isCritical }.shuffled()
        val normal = allQuestions.filter { !it.isCritical }.shuffled()

        val chosenQuestions = (criticals.take(2) + normal.take(count - 2)).shuffled()

        examQuestions.value = chosenQuestions
        examAnswers.value = emptyMap()
        examTimeSeconds.value = durationMinutes * 60
        examResult.value = null
        isExamActive.value = true

        examTimerJob?.cancel()
        examTimerJob = viewModelScope.launch {
            while (examTimeSeconds.value > 0 && isExamActive.value) {
                delay(1000)
                examTimeSeconds.value -= 1
            }
            if (examTimeSeconds.value == 0 && isExamActive.value) {
                submitExam()
            }
        }
    }

    fun submitExam() {
        examTimerJob?.cancel()
        isExamActive.value = false

        val license = selectedLicense.value
        val questions = examQuestions.value
        val answers = examAnswers.value

        var correctCount = 0
        var hasCriticalError = false

        questions.forEach { q ->
            val ans = answers[q.id]
            if (ans == q.correctOptionIndex) {
                correctCount++
            } else {
                if (q.isCritical) {
                    hasCriticalError = true // Wrong critical question fails the exam immediately
                }
            }
        }

        // Passing condition threshold in Vietnam
        val threshold = when (license) {
            "B1" -> 27
            "B2" -> 32
            "C" -> 36
            else -> 32
        }

        val passed = (correctCount >= threshold) && !hasCriticalError

        val resultHistory = ExamHistory(
            licenseType = license,
            totalQuestions = questions.size,
            correctAnswers = correctCount,
            isPassed = passed,
            hasCriticalError = hasCriticalError
        )

        viewModelScope.launch {
            repository.insertExamHistory(resultHistory)
            examResult.value = resultHistory
        }
    }

    fun cancelExam() {
        examTimerJob?.cancel()
        isExamActive.value = false
        examQuestions.value = emptyList()
        examAnswers.value = emptyMap()
        examResult.value = null
    }

    fun selectExamAnswer(questionId: Int, optionIndex: Int) {
        val current = examAnswers.value.toMutableMap()
        current[questionId] = optionIndex
        examAnswers.value = current
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearExamHistory()
        }
    }

    // --- AI Chat Bot functions ---
    fun sendChatMessage() {
        val text = chatQuery.value.trim()
        if (text.isEmpty()) return

        val userMsg = ChatMessage(text = text, isUser = true)
        val currentHistory = chatHistory.value.toMutableList()
        currentHistory.add(userMsg)
        chatHistory.value = currentHistory
        chatQuery.value = ""

        isChatLoading.value = true
        viewModelScope.launch {
            val reply = geminiRepository.askFreeForm(text)
            val assistantMsg = ChatMessage(text = reply, isUser = false)
            val updatedHistory = chatHistory.value.toMutableList()
            updatedHistory.add(assistantMsg)
            chatHistory.value = updatedHistory
            isChatLoading.value = false
        }
    }

    fun clearChat() {
        chatHistory.value = emptyList()
    }
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class DrivingViewModelFactory(
    private val repository: DrivingRepository,
    private val geminiRepository: GeminiRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DrivingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DrivingViewModel(repository, geminiRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
