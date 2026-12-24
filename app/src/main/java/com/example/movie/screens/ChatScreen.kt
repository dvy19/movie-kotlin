
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.movie.Screens
import com.example.movie.auth.CineSphereDarkColors
import com.example.movie.auth.SessionManager
import com.example.movie.community.AddPostState
import com.example.movie.community.CommRepo
import com.example.movie.community.CommVMFac
import com.example.movie.community.CommViewModel
import com.example.movie.community.GetGroupsState
import com.example.movie.community.GetMyGroupState
import com.example.movie.community.Group
import com.example.movie.components.ChatUser
import com.example.movie.components.RecentChatsSection
import com.example.movie.createImagePart

// 1. Data Model for Communities
data class Community(
    val id: String,
    val name: String,
    val subtitle: String,
    val profileImageUrl: String
)

val sampleChatUsers = listOf(
    ChatUser(
        id = "1",
        name = "Sarah Connor",
        profileImageUrl = "https://image.tmdb.org/t/p/w200/9FE5eD92WfVCiivM9Pq9GVSrlWk.jpg",
        lastText = "Are we still watching Inception tonight?",
        isSeen = false,
        timestamp = "10:42 AM"
    ),
    ChatUser(
        id = "2",
        name = "Movie Geek Dave",
        profileImageUrl = "https://image.tmdb.org/t/p/w200/sl5NJ1vtyhP9Vr88bB4blULsJYp.jpg",
        lastText = "The Dark Knight soundtrack is elite 🎶",
        isSeen = true,
        timestamp = "Yesterday"
    ),
    ChatUser(
        id = "3",
        name = "Cinema Club",
        profileImageUrl = "https://image.tmdb.org/t/p/w200/hZkgoQY85KGdfW28qW2vjf.jpg",
        lastText = "New sci-fi drop next Friday!",
        isSeen = false,
        timestamp = "2m ago"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    mainNavController: NavController,
    communities: List<Community>,
    chats: List<ChatUser>,
    onCommunityClick: (Community) -> Unit,
    onChatClick: (ChatUser) -> Unit,
    onViewAllChatsClick: () -> Unit
) {

    val context= LocalContext.current

    val viewModel: CommViewModel = viewModel(

        factory = CommVMFac(CommRepo(SessionManager(context)))
    )

    val getMyGroupState by viewModel.getMyGroupState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getMyGroups()
    }






    MaterialTheme(colorScheme = CineSphereDarkColors) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { mainNavController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MovieFilter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Social",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { mainNavController.navigate(Screens.CreateGroupScreen.route) }) {
                            Icon(
                                imageVector = Icons.Default.Groups, // Or Icons.Default.ChatBubbleOutline / Icons.Default.Send
                                contentDescription = "Create Group",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFF121212)), // Dark movie app background
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // --- PART 1: COMMUNITIES SECTION ---
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Section Header
                        Text(
                            text = "Communities",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Horizontal LazyRow for Communities
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when (val state = getMyGroupState) {
                                is GetMyGroupState.Loading -> {
                                    item {
                                        CircularProgressIndicator()
                                    }
                                }

                                is GetMyGroupState.Idle -> {
                                    item {
                                        Text(text = "No communities found")
                                    }
                                }

                                is GetMyGroupState.Success -> {
                                    items(state.data) { community ->
                                        CommunityCard(
                                            community = community,
                                            //onClick = { onCommunityClick(community) }
                                        )
                                    }
                                }

                                is GetMyGroupState.Error -> {
                                    item {
                                        Text(text = state.message)
                                    }

                                }
                            }
                        }
                    }
                }

                // --- PART 2: CONVERSATIONS / RECENT CHATS SECTION ---
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Header Row with "View All"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Conversations",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "View All",
                                color = Color(0xFFFFC107), // Gold/Amber accent
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable(onClick = onViewAllChatsClick)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Vertical Column of Conversations
                        RecentChatsSection(
                            chats = sampleChatUsers,
                            onChatClick = onChatClick
                        )
                    }
                }
            }
        }
    }
}

// --- COMMUNITY CARD COMPONENT ---
@Composable
fun CommunityCard(
    community: Group,
    //onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(130.dp)
            ,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E24)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Community Profile Image
            AsyncImage(
                model = community.icon,
                contentDescription = community.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Community Name
            Text(
                text = community.name,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Subtitle
            Text(
                text = community.description,
                color = Color(0xFFB0B0B0),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
