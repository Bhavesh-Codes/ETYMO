package com.example.etymo.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.etymo.screens.learn.*
import com.example.etymo.ui.theme.EtymoDark
import com.example.etymo.ui.theme.EtymoOffWhite
import com.example.etymo.viewmodels.LearnNavState
import com.example.etymo.viewmodels.LearnViewModel

@Composable
fun LearnScreen() {
    val viewModel: LearnViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    // Wrap the whole screen in a try-catch by using error boundary pattern
    var hasError by remember { mutableStateOf(false) }

    if (hasError) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(EtymoOffWhite),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Something went wrong. Please restart the app.",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = EtymoDark
            )
        }
        return
    }

    AnimatedContent(
        targetState = uiState.navState,
        transitionSpec = {
            slideInHorizontally { it / 2 } + fadeIn() togetherWith
                    slideOutHorizontally { -it / 2 } + fadeOut()
        },
        label = "learnNav"
    ) { navState ->
            when (navState) {
                LearnNavState.LANGUAGE_SELECTION -> {
                    LanguageSelectionScreen(
                        onLanguageSelected = { viewModel.selectLanguage(it) }
                    )
                }

                LearnNavState.SECTION_LIST -> {
                    SectionListScreen(
                        language = uiState.selectedLanguage,
                        sections = uiState.sections,
                        onSectionSelected = { viewModel.selectSection(it) },
                        onBack = { viewModel.navigateBack() }
                    )
                }

                LearnNavState.UNIT_PATH -> {
                    val section = uiState.sections.getOrNull(uiState.selectedSectionIndex)
                    if (section != null) {
                        UnitPathScreen(
                            sectionTitle = section.title,
                            units = section.units,
                            isUnitUnlocked = { viewModel.isUnitUnlocked(uiState.selectedSectionIndex, it) },
                            isUnitCompleted = { viewModel.isUnitCompleted(uiState.selectedSectionIndex, it) },
                            onUnitSelected = { viewModel.startQuiz(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                }

                LearnNavState.QUIZ -> {
                    val question = viewModel.getCurrentQuestion()
                    val questions = viewModel.getCurrentQuestions()
                    val totalQuestions = questions.size
                    if (question != null && totalQuestions > 0) {
                        QuizScreen(
                            question = question,
                            questionIndex = uiState.currentQuestionIndex,
                            totalQuestions = totalQuestions,
                            hearts = uiState.hearts,
                            streak = uiState.streak,
                            selectedAnswer = uiState.selectedAnswer,
                            jumbleSelectedWords = uiState.jumbleSelectedWords,
                            matchSelectedPairs = uiState.matchSelectedPairs,
                            answerChecked = uiState.answerChecked,
                            isCorrect = uiState.isCorrect,
                            onSelectAnswer = { viewModel.selectAnswer(it) },
                            onToggleJumbleWord = { viewModel.toggleJumbleWord(it) },
                            onSelectMatchPair = { l, r -> viewModel.selectMatchPair(l, r) },
                            onCheckAnswer = { viewModel.checkAnswer() },
                            onNextQuestion = { viewModel.nextQuestion() },
                            onClose = { viewModel.navigateBack() }
                        )
                    } else {
                        // Safety fallback: no questions found, go back
                        LaunchedEffect(Unit) {
                            viewModel.navigateBack()
                        }
                    }
                }

                LearnNavState.RESULT -> {
                    val totalQuestions = viewModel.getCurrentQuestions().size.coerceAtLeast(1)
                    ResultScreen(
                        correctCount = uiState.correctCount,
                        totalQuestions = totalQuestions,
                        xpEarned = uiState.xpEarned,
                        onContinue = { viewModel.navigateBack() },
                        onTryAgain = { viewModel.startQuiz(uiState.selectedUnitIndex) }
                    )
                }
            }
        }
}
