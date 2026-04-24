package com.example.compose.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.compose.data.model.SearchItem
import com.example.compose.ui.viewmodel.SearchViewModel

private data class DefaultTribe(
    val title: String,
    val subtitle: String,
    val count: String,
    val color: Color
)

private val defaultTribes = listOf(
    DefaultTribe("The bookworms", "Reading > Scrolling", "12k", Color(0xFFE8F0FD)),
    DefaultTribe("Morning Runners", "Early birds unite", "8.4k", Color(0xFFFCE8EC)),
    DefaultTribe("Film Society", "Cinema over streaming", "5.1k", Color(0xFFE8F5EB)),
    DefaultTribe("Analog Collective", "Film > Digital", "3.7k", Color(0xFFFFF3E0)),
    DefaultTribe("The Hikers", "Mountains > Malls", "9.2k", Color(0xFFF3E5F5)),
)

private val SearchItem.displayTitle: String
    get() = when (this) {
        is SearchItem.ImageItem -> siteName.ifBlank { "Unknown Source" }
        is SearchItem.VideoItem -> title.ifBlank { "Untitled Video" }
    }

private val SearchItem.displaySubtitle: String
    get() = when (this) {
        is SearchItem.ImageItem -> datetime.take(10)
        is SearchItem.VideoItem -> author.ifBlank { "Unknown" }
    }

private val SearchItem.displayBadge: String
    get() = when (this) {
        is SearchItem.ImageItem -> datetime.take(7).replace("-", ".")
        is SearchItem.VideoItem ->
            "${playTime / 60}:${(playTime % 60).toString().padStart(2, '0')}"
    }

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onItemClick: (Int) -> Unit
) {
    val results by viewModel.searchResults.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var searchText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 48.dp)
    ) {
        item { TribesHeader() }

        item {
            TribesSearchBar(
                query = searchText,
                onQueryChange = { searchText = it },
                onSearch = {
                    viewModel.search(searchText)
                    focusManager.clearFocus()
                },
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }

        item {
            Spacer(Modifier.height(28.dp))
            CurrentMembershipCard(
                profileThumbnails = results.take(5).map { it.thumbnail },
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }

        item {
            Spacer(Modifier.height(36.dp))
            Text(
                text = "FEATURED COLLECTIONS",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    color = Color(0xFF8E8E8E)
                ),
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(16.dp))
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color.Black,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        } else if (results.isEmpty()) {
            itemsIndexed(defaultTribes) { index, tribe ->
                TribeListItem(
                    title = tribe.title,
                    subtitle = tribe.subtitle,
                    badge = tribe.count,
                    thumbnailUrl = null,
                    thumbnailBg = tribe.color,
                    onClick = {}
                )
                if (index < defaultTribes.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        color = Color(0xFFF0F0F0)
                    )
                }
            }
        } else {
            itemsIndexed(results) { index, item ->
                TribeListItem(
                    title = item.displayTitle,
                    subtitle = item.displaySubtitle,
                    badge = item.displayBadge,
                    thumbnailUrl = item.thumbnail,
                    thumbnailBg = Color(0xFFF0F0F0),
                    onClick = { onItemClick(index) }
                )
                if (index < results.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        color = Color(0xFFF0F0F0)
                    )
                }
            }
        }

        error?.let { msg ->
            item {
                Text(
                    text = msg,
                    color = Color(0xFFCC3333),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun TribesHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Tribes.",
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D0D0D),
                letterSpacing = (-1).sp
            )
        )
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xFF0D0D0D))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add tribe",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun TribesSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = "Search for a collective...",
                style = TextStyle(color = Color(0xFFB5B5B5), fontSize = 15.sp)
            )
        },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color(0xFFB5B5B5),
                modifier = Modifier
                    .size(20.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSearch() }
            )
        },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFF2F2F2),
            unfocusedContainerColor = Color(0xFFF2F2F2),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Color.Black,
            focusedTextColor = Color(0xFF0D0D0D),
            unfocusedTextColor = Color(0xFF0D0D0D),
        ),
        singleLine = true,
        textStyle = TextStyle(fontSize = 15.sp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() })
    )
}

@Composable
private fun CurrentMembershipCard(
    profileThumbnails: List<String>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1C1C2E), Color(0xFF2E2E50))
                )
            )
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Column {
            Text(
                text = "CURRENT MEMBERSHIP",
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    color = Color(0xFF8888AA)
                )
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Mindful League.",
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "No socials > 8PM",
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = Color(0xFF9999BB)
                    )
                )
                OverlappingProfileImages(thumbnails = profileThumbnails)
            }
        }
    }
}

@Composable
private fun OverlappingProfileImages(thumbnails: List<String>) {
    val circleColors = listOf(
        Color(0xFF7C6FFF),
        Color(0xFFFF6B9D),
        Color(0xFF43D9A2),
        Color(0xFFFFD166),
        Color(0xFF5BC8F5)
    )
    val count = thumbnails.size.coerceAtLeast(4).coerceAtMost(5)
    val circleSizeDp = 30
    val stepDp = 20

    Box(
        modifier = Modifier
            .width((circleSizeDp + stepDp * (count - 1)).dp)
            .height(circleSizeDp.dp)
    ) {
        repeat(count) { i ->
            Box(
                modifier = Modifier
                    .absoluteOffset(x = (stepDp * i).dp)
                    .size(circleSizeDp.dp)
                    .zIndex((count - i).toFloat())
                    .border(2.dp, Color(0xFF1C1C2E), CircleShape)
                    .clip(CircleShape)
                    .background(circleColors[i % circleColors.size])
            ) {
                if (i < thumbnails.size) {
                    AsyncImage(
                        model = thumbnails[i],
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun TribeListItem(
    title: String,
    subtitle: String,
    badge: String,
    thumbnailUrl: String?,
    thumbnailBg: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(thumbnailBg),
            contentAlignment = Alignment.Center
        ) {
            if (thumbnailUrl != null) {
                AsyncImage(
                    model = thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = title.first().uppercaseChar().toString(),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D0D0D).copy(alpha = 0.35f)
                    )
                )
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0D0D0D)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = TextStyle(
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E8E)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFF2F2F2))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = badge,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0D0D0D)
                )
            )
        }
    }
}
