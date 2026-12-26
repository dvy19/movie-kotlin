package com.example.movie.screens

import MoviePostCard
import android.se.omapi.Session
import com.example.movie.auth.CineSphereDarkColors
import com.example.movie.community.Post
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.movie.auth.AuthVM
import com.example.movie.auth.GetUserState
import com.example.movie.auth.SessionManager
import com.example.movie.auth.User
import com.example.movie.community.CommRepo
import com.example.movie.community.CommViewModel
import com.example.movie.community.GetPersonPosts
import kotlin.math.ln
import kotlin.math.pow




@Composable
fun PersonDetailScreen(
    mainNavController: NavHostController,
    id:Int?
){

    val context=LocalContext.current

    val viewModel: AuthVM=viewModel()

    val getUserState by viewModel.getUserState.collectAsState()


    LaunchedEffect(id) {
        id?.let{
            viewModel.getUserDetails(it)
        }
    }

    when(val state=getUserState){
        is GetUserState.Success->{

            val user=state.data

            PersonDetailLayout(
                person = user,
                id=id,
                onFollowClick = {},
                onBackClick = { mainNavController.popBackStack() }

            )



        }
        is GetUserState.Error->{

        }
        else->{

        }

    }






}

@Composable
fun CineSphereTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CineSphereDarkColors,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonDetailLayout(
    person: User,
    id:Int?,
    onBackClick: () -> Unit,
    onFollowClick: () -> Unit,
    onPostClick: (Post) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    val context=LocalContext.current

    val viewModel: CommViewModel=viewModel{
        CommViewModel(
            CommRepo(SessionManager(context))
        )
    }

    LaunchedEffect(id) {
        id?.let{
            viewModel.get_person_posts(it)
        }
    }

    val getPersonPosts by viewModel.getPersonPostsState.collectAsState()




    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = person.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "@${person.name}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onBackground,
                    navigationIconContentColor = colors.onBackground
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. User Detail Card
            item(key = "user_detail_card") {
                UserDetailCard(
                    person = person,
                    onFollowClick = onFollowClick
                )
            }

            // 2. Stats Row (Total Posts, Followers, Following)
            item(key = "stats_row") {
                ProfileStatsRow(
                    totalPosts = 12,
                    followersCount = 122,
                    followingCount = 10
                )
            }

            // Section header for posts feed
            item(key = "posts_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(colors.primary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Reviews & Reels",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onBackground
                        )
                    }
                    Text(
                        text = "${12} shown",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            when(val state=getPersonPosts){

                is GetPersonPosts.Success->{
                    val posts=state.data.data

                    // 3. Posts Feed using existing MoviePostCard
                    if (posts.isEmpty()) {
                        item(key = "empty_posts") {
                            EmptyPostsState()
                        }
                    } else {
                        items(
                            items = posts,
                            key = { post -> post.id }
                        ) { post ->
                            MoviePostCard(
                                post = post,
                                //onClick = { onPostClick(post) }
                            )
                        }
                    }

                }
                is GetPersonPosts.Error->{

                }
                else->{

                }
            }
        }
    }
}

@Composable
private fun UserDetailCard(
    person: User,
    onFollowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle cinema-banner accent strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                colors.primary.copy(alpha = 0.28f),
                                colors.surfaceVariant,
                                colors.surface
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Overlapping Avatar
                    Box(
                        modifier = Modifier
                            .padding(top = 0.dp)
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceVariant)
                            .border(
                                width = 3.dp,
                                color = colors.primary,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!person.profile.isNullOrBlank()) {
                            AsyncImage(
                                model = person.profile,
                                contentDescription = "${person.name} profile image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    if (false) {
                        OutlinedButton(
                            onClick = onFollowClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colors.surfaceVariant,
                                contentColor = colors.onSurface
                            )
                        ) {
                            Text(
                                text = "Following",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Button(
                            onClick = onFollowClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {
                            Text(
                                text = "Follow",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = person.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Location & Gender Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaBadge(
                        icon = Icons.Outlined.LocationOn,
                        text = "${person.city}, ${person.country}"
                    )
                    MetaBadge(
                        icon = Icons.Outlined.Person,
                        text = person.gender
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(50),
        color = colors.surfaceVariant,
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileStatsRow(
    totalPosts: Int,
    followersCount: Int,
    followingCount: Int,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceVariant,
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatCell(
                count = formatCompactCount(totalPosts),
                label = "Posts",
                modifier = Modifier.weight(1f)
            )
            HorizontalDivider(
                modifier = Modifier
                    .height(32.dp)
                    .width(1.dp),
                color = colors.outline
            )
            StatCell(
                count = formatCompactCount(followersCount),
                label = "Followers",
                modifier = Modifier.weight(1f)
            )
            HorizontalDivider(
                modifier = Modifier
                    .height(32.dp)
                    .width(1.dp),
                color = colors.outline
            )
            StatCell(
                count = formatCompactCount(followingCount),
                label = "Following",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatCell(
    count: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyPostsState() {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Movie,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No movie posts yet",
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "When this member logs a film or review, it will appear here.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

private fun formatCompactCount(value: Int): String {
    if (value < 1000) return value.toString()
    val exp = (ln(value.toDouble()) / ln(1000.0)).toInt()
    val suffix = "KMBTPE"[exp - 1]
    val scaled = value / 1000.0.pow(exp.toDouble())
    return if (scaled >= 10) {
        "${scaled.toInt()}$suffix"
    } else {
        String.format("%.1f%s", scaled, suffix)
    }
}
