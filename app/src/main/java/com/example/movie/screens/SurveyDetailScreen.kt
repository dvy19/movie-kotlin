package com.example.movie.screens

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.movie.auth.CineSphereDarkColors
import com.example.movie.auth.SessionManager
import com.example.movie.community.CommRepo
import com.example.movie.community.CommVMFac
import com.example.movie.community.CommViewModel
import com.example.movie.community.GetSingleSurveyState
import com.example.movie.community.Survey
import com.example.movie.community.SurveyQuestion
import com.example.movie.community.UserSurveyResponse
import com.example.movie.community.UserSurveyResponseState
import com.example.movie.movie.MovieRepo
import com.example.movie.movie.MovieVM
import com.example.movie.movie.MovieVMFac
import kotlinx.coroutines.launch

private const val TMDB_IMAGE_BASE = "https://image.tmdb.org/t/p"


@Composable
fun SurveyDetailScreen(
    id:Int?,
    mainNavController: NavController,
){

    val context= LocalContext.current

    val viewModel: CommViewModel = viewModel(

        factory = CommVMFac(CommRepo(SessionManager(context)))
    )

    val getSingleSurveyState by viewModel.getSingleSurveyState.collectAsState()

    val userSurveyResponseState by viewModel.userSurveyResponseState.collectAsState()

    LaunchedEffect(userSurveyResponseState) {
        if (userSurveyResponseState is UserSurveyResponseState.Success) {
            Log.d("SurveyDetailScreen", "Survey submitted successfully")
            mainNavController.popBackStack()
        }
    }

    LaunchedEffect(Unit){

        id?.let{
            viewModel.get_single_survey(it)
        }
    }

    when(val state=getSingleSurveyState){

        is GetSingleSurveyState.Loading -> {
            CircularProgressIndicator()
        }

        is GetSingleSurveyState.Success -> {

            SurveyDetailScreenLayout(
                survey = state.data.data,
                onBackClick = { mainNavController.popBackStack() },

            )

        }
        is GetSingleSurveyState.Error -> {
            Text(text = state.message)
        }
        else -> {

        }

    }



}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyDetailScreenLayout(
    survey: Survey,
    onBackClick: () -> Unit,
    // onSubmitSurvey: (List<UserSurveyResponse>) -> Unit
) {
    val questions = remember(survey.survey_questions) {
        survey.survey_questions.sortedBy { it.order }
    }

    val context= LocalContext.current

    val viewModel: CommViewModel = viewModel(

        factory = CommVMFac(CommRepo(SessionManager(context)))
    )
    val userSurveyResponseState by viewModel.userSurveyResponseState.collectAsState()

    LaunchedEffect(userSurveyResponseState){
        if(userSurveyResponseState is UserSurveyResponseState.Success){
            Log.d("SurveyDetailScreen", "Survey submitted successfully")
        }
    }
    val pagerState = rememberPagerState(pageCount = { questions.size })
    val coroutineScope = rememberCoroutineScope()

    // Map<QuestionId, SelectedChoiceString>
    val selectedAnswers = remember { mutableStateMapOf<Int, String>() }
    var isSubmitting by remember { mutableStateOf(false) }

    val allAnswered = selectedAnswers.size == questions.size
    val currentQuestion = questions.getOrNull(pagerState.currentPage)
    val isLastPage = pagerState.currentPage == questions.lastIndex

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Survey Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                )
            )
        },
        bottomBar = {
            SurveyBottomBar(
                currentPage = pagerState.currentPage,
                totalPages = questions.size,
                isLastPage = isLastPage,
                allAnswered = allAnswered,
                isSubmitting = isSubmitting,
                onPrevious = {
                    coroutineScope.launch {
                        if (pagerState.currentPage > 0) {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    }
                },
                onNext = {
                    coroutineScope.launch {
                        if (pagerState.currentPage < questions.lastIndex) {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                onSubmit = {
                    isSubmitting = true
                    val payload = questions.map { q ->
                        val choice = selectedAnswers[q.id]
                        UserSurveyResponse(
                            question = q.id,
                            selectedChoice = choice ?: "",
                            hasAttended = choice != null
                        )
                    }

                    Log.d("SurveyDetailScreen", "payload: $payload")

                    viewModel.user_survey_response(payload)

                    isSubmitting = false
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Movie Backdrop + Poster Header
            MovieHeroSection(survey = survey)

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Survey Title, Status, Dates & Overview
            SurveyInfoSection(survey = survey)

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Progress Header & Dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Questions (${selectedAnswers.size}/${questions.size} answered)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "${pagerState.currentPage + 1} of ${questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal Indicator Dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                questions.forEachIndexed { index, q ->
                    val isCurrent = index == pagerState.currentPage
                    val isAnswered = selectedAnswers.containsKey(q.id)
                    val width by animateDpAsState(if (isCurrent) 28.dp else 10.dp, label = "dotW")
                    val color by animateColorAsState(
                        targetValue = when {
                            isCurrent -> MaterialTheme.colorScheme.primary
                            isAnswered -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            else -> MaterialTheme.colorScheme.outline
                        },
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                            .clickable {
                                coroutineScope.launch { pagerState.animateScrollToPage(index) }
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Horizontal Slider for Questions
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                pageSpacing = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val question = questions[page]
                QuestionCard(
                    question = question,
                    index = page + 1,
                    total = questions.size,
                    selectedChoice = selectedAnswers[question.id],
                    onSelectChoice = { choice ->
                        selectedAnswers[question.id] = choice
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MovieHeroSection(survey: Survey) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        // Backdrop image
        AsyncImage(
            model = survey.backdrop_path?.let { "$TMDB_IMAGE_BASE/w780$it" },
            contentDescription = "${survey.movie} backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark gradient fade into background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        )

        // Poster + Movie Title overlay
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .width(86.dp)
                    .height(126.dp)
            ) {
                AsyncImage(
                    model = survey.poster_path?.let { "$TMDB_IMAGE_BASE/w342$it" },
                    contentDescription = "${survey.movie} poster",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                StatusBadge(status = survey.status)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = survey.movie,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = survey.release_date ?: "Release TBA",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SurveyInfoSection(survey: Survey) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = survey.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = survey.surveyDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Survey Window Pill
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${formatIsoDate(survey.start_date)}  —  ${formatIsoDate(survey.end_date)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Expandable Movie Overview
        var expanded by remember { mutableStateOf(false) }
        Text(
            text = survey.movieOverview,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 19.sp,
            modifier = Modifier.clickable { expanded = !expanded }
        )
        Text(
            text = if (expanded) "Show less" else "Read more",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .padding(top = 4.dp)
                .clickable { expanded = !expanded }
        )
    }
}

@Composable
private fun QuestionCard(
    question: SurveyQuestion,
    index: Int,
    total: Int,
    selectedChoice: String?,
    onSelectChoice: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "QUESTION $index OF $total",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = question.question_text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            question.choices().forEach { choice ->
                val isSelected = selectedChoice == choice
                val containerColor by animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    label = "choiceBg"
                )
                val borderColor by animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline,
                    label = "choiceBorder"
                )

                Surface(
                    color = containerColor,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable { onSelectChoice(choice) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = choice,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color.Transparent)
                                    .then(
                                        Modifier.padding(1.dp)
                                    )
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxSize()
                                ) {}
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurveyBottomBar(

    currentPage: Int,
    totalPages: Int,
    isLastPage: Boolean,
    allAnswered: Boolean,
    isSubmitting: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentPage > 0) {
                OutlinedButton(
                    onClick = onPrevious,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Previous",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (isLastPage) {
                Button(
                    onClick = onSubmit,
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CineSphereDarkColors.primary,
                        contentColor = CineSphereDarkColors.background
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.4f)
                ) {
                    Text(
                        text = if (allAnswered) "Submit Survey" else "Submit (${totalPages} Qs)",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CineSphereDarkColors.primary,
                        contentColor = CineSphereDarkColors.background
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.4f)
                ) {
                    Text(text = "Next", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val label = status.replaceFirstChar { it.uppercase() }
    val bgColor = when (status.lowercase()) {
        "active", "published" -> Color(0xFF143524)
        "draft" -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
    }
    val textColor = when (status.lowercase()) {
        "active", "published" -> Color(0xFF4ADE80)
        "draft" -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.error
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.4f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

private fun formatIsoDate(iso: String): String {
    // Simple zero-dependency slice for "2026-12-22T03:30:00Z" -> "2026-12-22"
    return iso.substringBefore("T")
}
