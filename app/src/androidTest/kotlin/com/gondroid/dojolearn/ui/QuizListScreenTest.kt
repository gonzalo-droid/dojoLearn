package com.gondroid.dojolearn.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.feature.quiz.domain.model.Quiz
import com.gondroid.dojolearn.feature.quiz.presentation.quiz.QuizListScreen
import com.gondroid.dojolearn.feature.quiz.presentation.quiz.QuizListUiState
import org.junit.Rule
import org.junit.Test

class QuizListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeQuizzes = listOf(
        Quiz(
            id = 1,
            courseId = 10,
            title = "Quiz Fundamentos",
            description = "",
            questionsCount = 5,
            durationSeconds = 300,
            status = "pending",
            previousScore = null,
        ),
        Quiz(
            id = 2,
            courseId = 10,
            title = "Quiz Avanzado",
            description = "",
            questionsCount = 5,
            durationSeconds = 300,
            status = "completed",
            previousScore = 80f,
        ),
    )

    @Test
    fun quizListScreen_displaysQuizTitles() {
        composeTestRule.setContent {
            DojoLearnTheme {
                QuizListScreen(
                    uiState = QuizListUiState(quizzes = fakeQuizzes),
                    onBack = {},
                    onQuizSelected = { _, _ -> },
                )
            }
        }

        composeTestRule.onNodeWithText("Quiz Fundamentos", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Quiz Avanzado", substring = true).assertIsDisplayed()
    }

    @Test
    fun quizListScreen_showsEmptyState_whenNoQuizzes() {
        composeTestRule.setContent {
            DojoLearnTheme {
                QuizListScreen(
                    uiState = QuizListUiState(quizzes = emptyList()),
                    onBack = {},
                    onQuizSelected = { _, _ -> },
                )
            }
        }

        composeTestRule.onNodeWithText("No hay evaluaciones", ignoreCase = true, substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun quizListScreen_showsCompletedBadge_forCompletedQuiz() {
        composeTestRule.setContent {
            DojoLearnTheme {
                QuizListScreen(
                    uiState = QuizListUiState(quizzes = fakeQuizzes),
                    onBack = {},
                    onQuizSelected = { _, _ -> },
                )
            }
        }

        composeTestRule.onNodeWithText("Completado", substring = true).assertIsDisplayed()
    }

    @Test
    fun quizListScreen_callsOnQuizSelected_whenCardClicked() {
        var selectedId = -1
        composeTestRule.setContent {
            DojoLearnTheme {
                QuizListScreen(
                    uiState = QuizListUiState(quizzes = fakeQuizzes),
                    onBack = {},
                    onQuizSelected = { id, _ -> selectedId = id },
                )
            }
        }

        composeTestRule.onNodeWithText("Quiz Fundamentos", substring = true).performClick()
        assert(selectedId == 1)
    }
}
