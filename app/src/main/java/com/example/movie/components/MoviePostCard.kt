
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.movie.auth.CineSphereDarkColors
import com.example.movie.community.Post
import com.example.movie.community.PostUser


// 3. MoviePostCard Component
@Composable
fun MoviePostCard(
    post: Post,
    modifier: Modifier = Modifier,
    isLiked: Boolean = false,
    isSaved: Boolean = false,
    onLikeClick: () -> Unit = {},
    onCommentClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onCardClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    val likeColor by animateColorAsState(
        targetValue = if (isLiked) colors.primary else colors.onSurfaceVariant,
        label = "likeColor"
    )
    val saveColor by animateColorAsState(
        targetValue = if (isSaved) colors.primary else colors.onSurfaceVariant,
        label = "saveColor"
    )

    Card(
        onClick = onCardClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // --- Header: Avatar, Name, City, More Menu ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    name = post.user.name,
                    profileUrl = post.user.profile
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = post.user.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = post.user.city,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colors.onSurfaceVariant,
                                fontSize = 12.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Subtle category pill in header if image is absent, otherwise kept clean
                if (post.image.isNullOrBlank()) {
                    CategoryBadge(category = post.category)
                }
            }

            // --- Media Banner (16:9) with Category Badge Overlay ---
            if (!post.image.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(colors.surfaceVariant)
                ) {
                    AsyncImage(
                        model = post.image,
                        contentDescription = post.title.trim(),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Subtle bottom scrim for visual depth blending into the card surface
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        colors.background.copy(alpha = 0.65f)
                                    )
                                )
                            )
                    )

                    // Category Badge overlaid on top-start
                    CategoryBadge(
                        category = post.category,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    )
                }
            }

            // --- Post Content: Title & Body ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = post.title.trim(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        letterSpacing = 0.1.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = post.content.trim(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.onSurfaceVariant,
                        lineHeight = 20.sp
                    ),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp),
                thickness = 1.dp,
                color = colors.outline.copy(alpha = 0.6f)
            )

            // --- Action Bar: Like, Comment, Share | Save ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionChipButton(
                    icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    label = post.likes_count.toString(),
                    tint = likeColor,
                    contentDescription = "Like post",
                    onClick = onLikeClick
                )

                Spacer(modifier = Modifier.width(4.dp))

                ActionChipButton(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    label = post.comments_count.toString(),
                    tint = colors.onSurfaceVariant,
                    contentDescription = "Comment on post",
                    onClick = onCommentClick
                )

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(onClick = onShareClick) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share post",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = onSaveClick) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove from saved" else "Save post",
                        tint = saveColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UserAvatar(
    name: String,
    profileUrl: String?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val initial = name.trim().firstOrNull()?.uppercase() ?: "?"

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(colors.surfaceVariant)
            .border(1.dp, colors.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!profileUrl.isNullOrBlank()) {
            AsyncImage(
                model = profileUrl,
                contentDescription = "$name's profile picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun CategoryBadge(
    category: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = colors.primary
    ) {
        Text(
            text = category.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                color = colors.onPrimary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ActionChipButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = tint,
                fontWeight = FontWeight.Medium
            )
        )
    }
}
