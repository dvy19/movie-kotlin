package com.example.movie.screens


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Poll
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.movie.auth.SessionManager
import com.example.movie.community.AttendedSurveyQuestion
import com.example.movie.community.CommRepo
import com.example.movie.community.CommVMFac
import com.example.movie.community.CommViewModel
import com.example.movie.community.GetMySurveysState
import com.example.movie.community.UserAttendedSurvey


@Composable
fun MySurveyScreen(
    mainNavController: NavController
){

    val context= LocalContext.current

    val viewModel: CommViewModel=viewModel{
        CommViewModel(
            CommRepo(SessionManager(context))
        )
    }

    val getMySurveys by viewModel.getMySurveyState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.get_my_surveys()
    }

    when(val state=getMySurveys){
        is GetMySurveysState.Success-> {
            val surveys=state.data
            MySurveyLayout(
                surveys = surveys,
                modifier = Modifier.fillMaxSize(),
                onBackClick = { mainNavController.navigateUp() },
                onSurveyClick = { survey ->
                    mainNavController.navigate("survey/${survey.survey_id}")
                }
            )
        }
        else -> {}
    }
}
// 3. Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySurveyLayout(
    surveys:List<UserAttendedSurvey>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSurveyClick: (UserAttendedSurvey) -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                modifier = Modifier.heightIn(min = 56.dp),
                title = {
                    Text(
                        text = "My Surveys",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.surface,
                    titleContentColor = colors.onSurface,
                    navigationIconContentColor = colors.onSurface,
                    actionIconContentColor = colors.onSurface
                )
            )
        }
    ) { innerPadding ->
        if (surveys.isEmpty()) {
            EmptySurveyState(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .padding(innerPadding),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = surveys,
                    key = { it.survey_id }
                ) { survey ->
                    AttendedSurveyCard(
                        survey = survey,
                        onCardClick = { onSurveyClick(survey) }
                    )
                }
            }
        }
    }
}

// 4. Attended Survey Card
@Composable
fun AttendedSurveyCard(
    survey: UserAttendedSurvey,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    onCardClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember(survey.survey_id) { mutableStateOf(initiallyExpanded) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "chevronRotation"
    )

    val answeredCount = remember(survey.questions) {
        survey.questions.count { it.has_attended }
    }
    val totalCount = survey.questions.size
    val isComplete = totalCount > 0 && answeredCount == totalCount

    // Resolves both full URLs (Cloudinary/HTTP) and relative TMDB poster paths
    val resolvedPosterUrl = remember(survey.poster_path) {
        val raw = survey.poster_path?.trim()
        when {
            raw.isNullOrBlank() -> null
            raw.startsWith("http://") || raw.startsWith("https://") -> raw
            else -> "https://image.tmdb.org/t/p/w342/${raw.removePrefix("/")}"
        }
    }

    Card(
        onClick = onCardClick,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // --- Header Row: Poster + Title, Movie & Attended Badge ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                MoviePosterThumbnail(
                    posterUrl = resolvedPosterUrl,
                    movieTitle = survey.movie
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Movie Label Pill
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.surfaceVariant,
                        border = BorderStroke(1.dp, colors.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Movie,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = survey.movie.trim(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = colors.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Survey Title
                    Text(
                        text = survey.title.trim(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.onSurface,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Attended Progress Pill
                    AttendedStatusBadge(
                        answered = answeredCount,
                        total = totalCount,
                        isComplete = isComplete
                    )
                }
            }

            // --- Expand / Collapse Questions Toggle ---
            if (survey.questions.isNotEmpty()) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    thickness = 1.dp,
                    color = colors.outline.copy(alpha = 0.6f)
                )

                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (expanded) "Hide your answers" else "View your answers",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = colors.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse answers" else "Expand answers",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(chevronRotation)
                    )
                }

                // --- Expandable Questions List ---
                AnimatedVisibility(visible = expanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        survey.questions.forEachIndexed { index, question ->
                            AttendedQuestionRow(
                                index = index + 1,
                                question = question
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoviePosterThumbnail(
    posterUrl: String?,
    movieTitle: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .width(72.dp)
            .height(106.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surfaceVariant)
            .border(1.dp, colors.outline, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!posterUrl.isNullOrBlank()) {
            AsyncImage(
                model = posterUrl,
                contentDescription = "$movieTitle poster",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Movie,
                contentDescription = "No poster available",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun AttendedStatusBadge(
    answered: Int,
    total: Int,
    isComplete: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (isComplete) colors.primary else colors.onSurfaceVariant)
        )
        Text(
            text = "$answered/$total answered",
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (isComplete) colors.onSurface else colors.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun AttendedQuestionRow(
    index: Int,
    question: AttendedSurveyQuestion,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = colors.surfaceVariant,
        border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (question.has_attended) {
                    Icons.Default.CheckCircle
                } else {
                    Icons.Outlined.RadioButtonUnchecked
                },
                contentDescription = if (question.has_attended) "Answered" else "Not answered",
                tint = if (question.has_attended) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Q$index.${question.question_text.trim()}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.onSurface,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                )

                val answerText = if (question.has_attended && !question.selected_choice.isNullOrBlank()) {
                    question.selected_choice.trim()
                } else {
                    "Not answered"
                }

                Text(
                    text = answerText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (question.has_attended) colors.primary else colors.onSurfaceVariant,
                        fontWeight = if (question.has_attended) FontWeight.SemiBold else FontWeight.Normal
                    )
                )
            }
        }
    }
}

@Composable
private fun EmptySurveyState(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(colors.surfaceVariant)
                .border(1.dp, colors.outline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Poll,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "No surveys attended yet",
            style = MaterialTheme.typography.titleMedium.copy(
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Surveys you complete for movies will appear here.",
            style = MaterialTheme.typography.bodySmall.copy(
                color = colors.onSurfaceVariant
            )
        )
    }
}
