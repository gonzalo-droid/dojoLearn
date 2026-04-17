package com.gondroid.dojolearn.feature.quiz.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.quiz.domain.usecase.GetQuizDetailUseCase
import com.gondroid.dojolearn.feature.quiz.domain.usecase.GetQuizzesUseCase
import com.gondroid.dojolearn.feature.quiz.domain.usecase.SubmitQuizUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuizzesUseCase: GetQuizzesUseCase,
    private val getQuizDetailUseCase: GetQuizDetailUseCase,
    private val submitQuizUseCase: SubmitQuizUseCase,
) : ViewModel() {

    private val _listState = MutableStateFlow(QuizListUiState())
    val listState = _listState.asStateFlow()

    private val _takingState = MutableStateFlow(QuizTakingUiState())
    val takingState = _takingState.asStateFlow()

    private var timerJob: Job? = null

    fun loadQuizzes(courseId: Int) {
        viewModelScope.launch {
            getQuizzesUseCase(courseId).collect { result ->
                when (result) {
                    is ApiResult.Loading -> _listState.update { it.copy(isLoading = true, error = null) }
                    is ApiResult.Success -> _listState.update { it.copy(isLoading = false, quizzes = result.data) }
                    is ApiResult.Error -> _listState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    fun loadQuizDetail(quizId: Int) {
        viewModelScope.launch {
            getQuizDetailUseCase(quizId).collect { result ->
                when (result) {
                    is ApiResult.Loading -> _takingState.update { it.copy(isLoading = true, error = null) }
                    is ApiResult.Success -> _takingState.update {
                        it.copy(
                            isLoading = false,
                            quizDetail = result.data,
                            remainingSeconds = result.data.durationSeconds,
                        )
                    }
                    is ApiResult.Error -> _takingState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            _takingState.update { it.copy(isTimerRunning = true) }
            while (_takingState.value.remainingSeconds > 0) {
                delay(1_000L)
                _takingState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
            }
            submitQuiz()
        }
    }

    fun selectAnswer(questionId: Int, optionId: Int) {
        _takingState.update { it.copy(selectedAnswers = it.selectedAnswers + (questionId to optionId)) }
    }

    fun navigateToQuestion(index: Int) {
        _takingState.update { it.copy(currentQuestionIndex = index) }
    }

    fun nextQuestion() {
        val state = _takingState.value
        val nextIndex = state.currentQuestionIndex + 1
        if (nextIndex < (state.quizDetail?.questions?.size ?: 0)) {
            _takingState.update { it.copy(currentQuestionIndex = nextIndex) }
        } else {
            submitQuiz()
        }
    }

    fun prevQuestion() {
        _takingState.update { current ->
            if (current.currentQuestionIndex > 0)
                current.copy(currentQuestionIndex = current.currentQuestionIndex - 1)
            else current
        }
    }

    fun startQuiz() {
        _takingState.update { it.copy(phase = QuizPhase.TAKING) }
        startTimer()
    }

    fun submitQuiz() {
        if (_takingState.value.isSubmitting) return
        timerJob?.cancel()
        val state = _takingState.value
        val quizId = state.quizDetail?.id ?: return
        viewModelScope.launch {
            _takingState.update { it.copy(isSubmitting = true) }
            submitQuizUseCase(quizId, state.selectedAnswers)
                .onSuccess { result ->
                    _takingState.update { it.copy(isSubmitting = false, result = result, phase = QuizPhase.RESULT) }
                }
                .onFailure { e ->
                    _takingState.update { it.copy(isSubmitting = false, error = e.message ?: "Error al enviar") }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
