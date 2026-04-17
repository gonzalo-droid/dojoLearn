package com.gondroid.dojolearn.feature.quiz.presentation.quiz

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.quiz.domain.model.Option
import com.gondroid.dojolearn.feature.quiz.domain.model.Question
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizDetail
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizResult
import com.gondroid.dojolearn.feature.quiz.domain.usecase.GetQuizDetailUseCase
import com.gondroid.dojolearn.feature.quiz.domain.usecase.GetQuizzesUseCase
import com.gondroid.dojolearn.feature.quiz.domain.usecase.SubmitQuizUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private val getQuizzesUseCase = mockk<GetQuizzesUseCase>()
    private val getQuizDetailUseCase = mockk<GetQuizDetailUseCase>()
    private val submitQuizUseCase = mockk<SubmitQuizUseCase>()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: QuizViewModel

    private val fakeOptions = listOf(
        Option(id = 1, text = "Opción A"),
        Option(id = 2, text = "Opción B"),
        Option(id = 3, text = "Opción C"),
        Option(id = 4, text = "Opción D"),
    )
    private val fakeQuestions = listOf(
        Question(id = 10, text = "¿Pregunta 1?", order = 1, options = fakeOptions),
        Question(id = 11, text = "¿Pregunta 2?", order = 2, options = fakeOptions),
        Question(id = 12, text = "¿Pregunta 3?", order = 3, options = fakeOptions),
    )
    private val fakeQuizDetail = QuizDetail(
        id = 1,
        courseId = 10,
        title = "Quiz Test",
        description = "Descripción",
        durationSeconds = 300,
        questions = fakeQuestions,
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = QuizViewModel(getQuizzesUseCase, getQuizDetailUseCase, submitQuizUseCase)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `selectAnswer adds questionId to optionId mapping`() {
        viewModel.selectAnswer(questionId = 10, optionId = 2)
        assertEquals(2, viewModel.takingState.value.selectedAnswers[10])
    }

    @Test
    fun `selectAnswer overwrites previous selection for same question`() {
        viewModel.selectAnswer(10, 1)
        viewModel.selectAnswer(10, 3)
        assertEquals(3, viewModel.takingState.value.selectedAnswers[10])
    }

    @Test
    fun `navigateToQuestion updates currentQuestionIndex`() {
        viewModel.navigateToQuestion(2)
        assertEquals(2, viewModel.takingState.value.currentQuestionIndex)
    }

    @Test
    fun `prevQuestion at index 0 does nothing`() {
        viewModel.navigateToQuestion(0)
        viewModel.prevQuestion()
        assertEquals(0, viewModel.takingState.value.currentQuestionIndex)
    }

    @Test
    fun `prevQuestion decrements index when above 0`() {
        viewModel.navigateToQuestion(2)
        viewModel.prevQuestion()
        assertEquals(1, viewModel.takingState.value.currentQuestionIndex)
    }

    @Test
    fun `loadQuizDetail success populates quizDetail and remainingSeconds`() = runTest {
        every { getQuizDetailUseCase(1) } returns flowOf(
            ApiResult.Loading,
            ApiResult.Success(fakeQuizDetail),
        )

        viewModel.loadQuizDetail(1)
        advanceUntilIdle()

        val state = viewModel.takingState.value
        assertEquals(fakeQuizDetail, state.quizDetail)
        assertEquals(300, state.remainingSeconds)
        assertFalse(state.isLoading)
    }

    @Test
    fun `loadQuizDetail error sets error message`() = runTest {
        every { getQuizDetailUseCase(1) } returns flowOf(
            ApiResult.Error(message = "Error de red"),
        )

        viewModel.loadQuizDetail(1)
        advanceUntilIdle()

        assertEquals("Error de red", viewModel.takingState.value.error)
    }

    @Test
    fun `startQuiz sets phase to TAKING`() = runTest {
        every { getQuizDetailUseCase(1) } returns flowOf(ApiResult.Success(fakeQuizDetail))
        viewModel.loadQuizDetail(1)
        advanceUntilIdle()

        viewModel.startQuiz()
        advanceUntilIdle()

        assertEquals(QuizPhase.TAKING, viewModel.takingState.value.phase)
    }

    @Test
    fun `nextQuestion increments index when not on last question`() = runTest {
        every { getQuizDetailUseCase(1) } returns flowOf(ApiResult.Success(fakeQuizDetail))
        viewModel.loadQuizDetail(1)
        advanceUntilIdle()

        viewModel.navigateToQuestion(0)
        viewModel.nextQuestion()

        assertEquals(1, viewModel.takingState.value.currentQuestionIndex)
    }

    @Test
    fun `nextQuestion on last question calls submitQuiz`() = runTest {
        val fakeResult = QuizResult(
            quizId = 1, score = 100f, totalQuestions = 3, correctAnswers = 3, answers = emptyList(),
        )
        every { getQuizDetailUseCase(1) } returns flowOf(ApiResult.Success(fakeQuizDetail))
        coEvery { submitQuizUseCase(1, any()) } returns Result.success(fakeResult)

        viewModel.loadQuizDetail(1)
        advanceUntilIdle()

        viewModel.navigateToQuestion(2) // last question (index 2)
        viewModel.nextQuestion()
        advanceUntilIdle()

        assertEquals(QuizPhase.RESULT, viewModel.takingState.value.phase)
        assertNotNull(viewModel.takingState.value.result)
    }

    @Test
    fun `timer auto-submits when remainingSeconds reaches 0`() = runTest {
        val shortDetail = fakeQuizDetail.copy(durationSeconds = 2)
        val fakeResult = QuizResult(1, 0f, 3, 0, emptyList())
        every { getQuizDetailUseCase(1) } returns flowOf(ApiResult.Success(shortDetail))
        coEvery { submitQuizUseCase(1, any()) } returns Result.success(fakeResult)

        viewModel.loadQuizDetail(1)
        advanceUntilIdle()
        viewModel.startQuiz()
        advanceTimeBy(3_000L) // advance past the 2 second duration
        advanceUntilIdle()

        assertEquals(QuizPhase.RESULT, viewModel.takingState.value.phase)
    }

    @Test
    fun `submitQuiz guard prevents double submission`() = runTest {
        val fakeResult = QuizResult(1, 80f, 3, 2, emptyList())
        every { getQuizDetailUseCase(1) } returns flowOf(ApiResult.Success(fakeQuizDetail))
        coEvery { submitQuizUseCase(1, any()) } returns Result.success(fakeResult)

        viewModel.loadQuizDetail(1)
        advanceUntilIdle()

        viewModel.submitQuiz()
        viewModel.submitQuiz() // second call — should be ignored by guard
        advanceUntilIdle()

        // The second call is blocked by the isSubmitting guard
        // so submitQuizUseCase is invoked at most once
        coVerify(atMost = 1) { submitQuizUseCase(1, any()) }
    }
}
