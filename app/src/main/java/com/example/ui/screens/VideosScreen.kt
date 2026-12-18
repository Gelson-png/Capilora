package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CapiloraCatalog
import com.example.data.model.FavoriteItemType
import com.example.data.model.HairVideoLesson
import com.example.ui.components.CategoryBadge
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideosScreen(
    favoriteIds: Set<String>,
    likedVideoIds: Set<String>,
    isPremiumUser: Boolean,
    dataSaverEnabled: Boolean,
    onToggleFavorite: (String, FavoriteItemType, String, String, String, Boolean) -> Unit,
    onToggleVideoLike: (String, Boolean) -> Unit,
    onNavigatePremium: () -> Unit
) {
    val categories = listOf("Todos", "Crescimento", "Tranças", "Hidratação", "Nutrição")
    var selectedCategory by remember { mutableStateOf("Todos") }
    var chaptersLesson by remember { mutableStateOf<HairVideoLesson?>(null) }
    var fullscreenLesson by remember { mutableStateOf<HairVideoLesson?>(null) }

    val videos = remember(selectedCategory) {
        CapiloraCatalog.videos.filter { selectedCategory == "Todos" || it.category == selectedCategory }
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { videos.size })

    Box(modifier = Modifier.fillMaxSize()) {
        if (videos.isNotEmpty()) {
            // Vertical TikTok/Reels-style feed with progressive loading (beyondViewportPageCount = 0)
            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 0,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("videos_vertical_pager")
            ) { pageIndex ->
                val video = videos[pageIndex]
                val isCurrentPage = pagerState.currentPage == pageIndex
                VideoReelPage(
                    video = video,
                    isActivePage = isCurrentPage,
                    isFavorite = favoriteIds.contains(video.id),
                    isLiked = likedVideoIds.contains(video.id),
                    isPremiumUser = isPremiumUser,
                    dataSaverEnabled = dataSaverEnabled,
                    isFullscreen = false,
                    onToggleFavorite = {
                        onToggleFavorite(
                            video.id,
                            FavoriteItemType.VIDEO,
                            video.title,
                            video.summary,
                            video.category,
                            favoriteIds.contains(video.id)
                        )
                    },
                    onToggleLike = { onToggleVideoLike(video.id, likedVideoIds.contains(video.id)) },
                    onOpenChapters = { chaptersLesson = video },
                    onToggleFullscreen = { fullscreenLesson = video },
                    onNavigatePremium = onNavigatePremium
                )
            }
        }

        // Floating category pills + Data Saver badge
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(listOf(Color(0xBB18100C), Color.Transparent))
                )
                .padding(top = 8.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color(0x8824160F),
                            labelColor = Color.White,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        ),
                        border = null,
                        modifier = Modifier.testTag("video_cat_$cat")
                    )
                }
            }

            if (dataSaverEnabled) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DataSaverOn,
                        contentDescription = null,
                        tint = Color(0xFFF7EBD2),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Carregamento progressivo leve ativo · Desliza para cima",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF7EBD2)
                    )
                }
            }
        }
    }

    // Chapters Bottom Sheet
    chaptersLesson?.let { lesson ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { chaptersLesson = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryBadge(label = "${lesson.category} · ${lesson.durationLabel}")
                Text(text = lesson.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = lesson.instructor,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(text = lesson.summary, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Capítulos da Aula",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                lesson.chapters.forEach { chapter ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(text = chapter, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Button(
                    onClick = { chaptersLesson = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Fechar Capítulos")
                }
            }
        }
    }

    // Immersive Fullscreen Dialog
    fullscreenLesson?.let { lesson ->
        Dialog(
            onDismissRequest = { fullscreenLesson = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .safeDrawingPadding()
            ) {
                VideoReelPage(
                    video = lesson,
                    isActivePage = true,
                    isFavorite = favoriteIds.contains(lesson.id),
                    isLiked = likedVideoIds.contains(lesson.id),
                    isPremiumUser = isPremiumUser,
                    dataSaverEnabled = dataSaverEnabled,
                    isFullscreen = true,
                    onToggleFavorite = {
                        onToggleFavorite(
                            lesson.id,
                            FavoriteItemType.VIDEO,
                            lesson.title,
                            lesson.summary,
                            lesson.category,
                            favoriteIds.contains(lesson.id)
                        )
                    },
                    onToggleLike = { onToggleVideoLike(lesson.id, likedVideoIds.contains(lesson.id)) },
                    onOpenChapters = { chaptersLesson = lesson },
                    onToggleFullscreen = { fullscreenLesson = null },
                    onNavigatePremium = {
                        fullscreenLesson = null
                        onNavigatePremium()
                    }
                )
            }
        }
    }
}

@Composable
private fun VideoReelPage(
    video: HairVideoLesson,
    isActivePage: Boolean,
    isFavorite: Boolean,
    isLiked: Boolean,
    isPremiumUser: Boolean,
    dataSaverEnabled: Boolean,
    isFullscreen: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenChapters: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onNavigatePremium: () -> Unit
) {
    val context = LocalContext.current
    val isLocked = video.premiumOnly && !isPremiumUser

    var isPlaying by remember(video.id) { mutableStateOf(false) }
    var elapsedSeconds by remember(video.id) { mutableIntStateOf(0) }

    LaunchedEffect(isActivePage) {
        if (!isActivePage) {
            isPlaying = false
        }
    }

    LaunchedEffect(isPlaying, video.id) {
        while (isPlaying && !isLocked) {
            delay(1000L)
            elapsedSeconds = (elapsedSeconds + 1) % video.durationSeconds.coerceAtLeast(1)
        }
    }

    val chapterIndex = remember(elapsedSeconds, video.chapters.size, video.durationSeconds) {
        if (video.chapters.isEmpty()) 0
        else ((elapsedSeconds.toFloat() / video.durationSeconds.coerceAtLeast(1)) * video.chapters.size)
            .toInt()
            .coerceIn(0, video.chapters.lastIndex)
    }

    fun formatSeconds(sec: Int): String {
        val m = sec / 60
        val s = sec % 60
        return "%02d:%02d".format(m, s)
    }

    fun shareVideo() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "CAPILORA · ${video.title} (${video.durationLabel}) por ${video.instructor}. A beleza começa na raiz."
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Partilhar vídeo Capilora"))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A120E))
            .clickable {
                if (!isLocked) isPlaying = !isPlaying
            }
            .testTag("video_reel_${video.id}")
    ) {
        Image(
            painter = painterResource(id = video.imageRes),
            contentDescription = video.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric readability gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x66160F0B),
                            Color(0x22160F0B),
                            Color(0xE6160F0B)
                        )
                    )
                )
        )

        // Center Play / Pause / Lock Indicator
        Box(
            modifier = Modifier.align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                onClick = {
                    if (isLocked) onNavigatePremium() else isPlaying = !isPlaying
                },
                shape = CircleShape,
                color = if (isLocked) {
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.92f)
                } else if (isPlaying) {
                    Color(0x5524160F)
                } else {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)
                },
                contentColor = Color.White,
                modifier = Modifier.testTag("video_play_toggle_${video.id}")
            ) {
                Icon(
                    imageVector = when {
                        isLocked -> Icons.Filled.Lock
                        isPlaying -> Icons.Filled.Pause
                        else -> Icons.Filled.PlayArrow
                    },
                    contentDescription = if (isPlaying) "Pausar vídeo" else "Reproduzir vídeo",
                    modifier = Modifier
                        .padding(18.dp)
                        .size(36.dp)
                )
            }
        }

        // Right-side Reels Action Rail (48dp+ IconButtons)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReelActionButton(
                icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                label = if (isLiked) "Gostei" else "Gostar",
                tint = if (isLiked) Color(0xFFFF7A59) else Color.White,
                onClick = onToggleLike,
                testTag = "video_like_${video.id}"
            )
            ReelActionButton(
                icon = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                label = if (isFavorite) "Guardado" else "Favorito",
                tint = if (isFavorite) Color(0xFFF0B865) else Color.White,
                onClick = onToggleFavorite,
                testTag = "video_fav_${video.id}"
            )
            ReelActionButton(
                icon = Icons.Filled.Share,
                label = "Partilhar",
                tint = Color.White,
                onClick = ::shareVideo,
                testTag = "video_share_${video.id}"
            )
            ReelActionButton(
                icon = Icons.Filled.ListAlt,
                label = "Capítulos",
                tint = Color.White,
                onClick = onOpenChapters,
                testTag = "video_chapters_${video.id}"
            )
            ReelActionButton(
                icon = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                label = if (isFullscreen) "Sair" else "Ecrã",
                tint = Color.White,
                onClick = onToggleFullscreen,
                testTag = "video_fullscreen_${video.id}"
            )
        }

        // Bottom info overlay + live chapter progress bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 78.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CategoryBadge(
                    label = video.category,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
                CategoryBadge(
                    label = if (video.premiumOnly) "Premium" else "Gratuito",
                    containerColor = Color(0x992B1E17),
                    contentColor = Color(0xFFF7EBD2)
                )
            }

            Text(
                text = video.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = video.instructor,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFF7EBD2),
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = video.summary,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE8DDD4),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (isLocked) {
                Button(
                    onClick = onNavigatePremium,
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Desbloquear com Premium")
                }
            } else {
                Surface(
                    color = Color(0x991C130E),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = video.chapters.getOrElse(chapterIndex) { "" },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF7EBD2),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${formatSeconds(elapsedSeconds)} / ${video.durationLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                        LinearProgressIndicator(
                            progress = {
                                (elapsedSeconds.toFloat() / video.durationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = Color(0x55FFFFFF)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0x771C130E))
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}
