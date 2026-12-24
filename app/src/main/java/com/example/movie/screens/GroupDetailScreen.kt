package com.example.movie.screens


import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.outlined.Tag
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.movie.community.CommViewModel
import com.example.movie.community.GetSingleGroupState
import com.example.movie.community.Group
import java.text.NumberFormat
import java.util.Locale


@Composable
fun GroupDetailScreen(
    mainNavController: NavController,
    id: Int?
){

    val context=LocalContext.current

    val viewModel:CommViewModel= viewModel{
        CommViewModel(
            repo = com.example.movie.community.CommRepo(
                sessionManager = com.example.movie.auth.SessionManager(context)
            )
        )
    }

    val getSingleGroupState by viewModel.getSingleGroupState.collectAsState()


    LaunchedEffect(id) {
        id?.let{
            viewModel.getGroup(it)
        }
    }




    when(val state=getSingleGroupState){
        is GetSingleGroupState.Success -> {
            GroupDetailLayout(
                group = state.data,
                onBackClick = { mainNavController.popBackStack() },
                onToggleJoinClick = {}
                )
        }
        is GetSingleGroupState.Error -> {
            Text(text = state.message)
        }
        else -> {}

    }

}

// 3. Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailLayout(
    group: Group,
    onBackClick: () -> Unit,
    onToggleJoinClick: () -> Unit,
    modifier: Modifier = Modifier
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
                        text = "Group Details",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GroupDetailCard(
                group = group,
                onJoinClick = onToggleJoinClick
            )
        }
    }
}

// 4. Group Detail Card Component
@Composable
fun GroupDetailCard(
    group: Group,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isJoined by remember { mutableStateOf(false) }

    val colors = MaterialTheme.colorScheme

    val buttonContainerColor by animateColorAsState(
        targetValue = if (isJoined) colors.surfaceVariant else colors.primary,
        label = "joinButtonContainer"
    )
    val buttonContentColor by animateColorAsState(
        targetValue = if (isJoined) colors.onSurface else colors.onPrimary,
        label = "joinButtonContent"
    )

    val formattedMembers = remember(group.member_count) {
        NumberFormat.getNumberInstance(Locale.US).format(group.member_count.coerceAtLeast(0))
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle cinematic top banner strip for depth
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                colors.surfaceVariant,
                                colors.primary.copy(alpha = 0.24f),
                                colors.surfaceVariant
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-36).dp)
            ) {
                // Row: Overlapping Group Icon + Member Count Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GroupIconAvatar(
                        name = group.name,
                        iconUrl = group.icon
                    )

                    MemberCountBadge(formattedCount = formattedMembers)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Group Name
                Text(
                    text = group.name.trim(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Slug Pill
                GroupSlugChip(slug = group.slug)

                Spacer(modifier = Modifier.height(14.dp))

                HorizontalDivider(
                    thickness = 1.dp,
                    color = colors.outline.copy(alpha = 0.65f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Description Section
                Text(
                    text = "ABOUT THIS CLUB",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = colors.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = group.description.trim(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.onSurface,
                        lineHeight = 22.sp
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Primary Join / Joined Action Button
                Button(
                    onClick = onJoinClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonContainerColor,
                        contentColor = buttonContentColor
                    ),
                    border = if (isJoined) {
                        BorderStroke(1.dp, colors.outline)
                    } else {
                        null
                    }
                ) {
                    if (isJoined) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Joined",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Join Group",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupIconAvatar(
    name: String,
    iconUrl: String?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .size(76.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceVariant)
            .border(2.dp, colors.primary, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!iconUrl.isNullOrBlank()) {
            AsyncImage(
                model = iconUrl,
                contentDescription = "$name icon",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.Groups,
                contentDescription = "Default group icon",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Composable
private fun GroupSlugChip(
    slug: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val normalizedSlug = slug.trim().removePrefix("/")

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = colors.surfaceVariant,
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Tag,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = normalizedSlug,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = colors.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MemberCountBadge(
    formattedCount: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colors.surfaceVariant,
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
            )
            Text(
                text = "$formattedCount members",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = colors.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}
