package com.example.compose.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.compose.data.model.SearchItem
import com.example.compose.ui.viewmodel.SearchViewModel

@Composable
fun DetailScreen(
    viewModel: SearchViewModel,
    index: Int,
    onBack: () -> Unit
) {
    val item = viewModel.getItem(index)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF2F2F2))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF0D0D0D),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (item == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Item not found",
                    style = TextStyle(color = Color(0xFF8E8E8E), fontSize = 15.sp)
                )
            }
            return@Column
        }

        when (item) {
            is SearchItem.ImageItem -> ImageDetail(item)
            is SearchItem.VideoItem -> VideoDetail(item)
        }
    }
}

@Composable
private fun ImageDetail(item: SearchItem.ImageItem) {
    val uriHandler = LocalUriHandler.current

    AsyncImage(
        model = item.imageUrl.ifEmpty { item.thumbnailUrl },
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
    )

    Column(modifier = Modifier.padding(24.dp)) {
        Spacer(Modifier.height(8.dp))

        Text(
            text = "SOURCE",
            style = TextStyle(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                color = Color(0xFF8E8E8E)
            )
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.siteName.ifEmpty { "Unknown" },
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D0D0D)
            )
        )
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailBadge(text = item.datetime.take(10))
            DetailBadge(text = "Image")
        }

        Spacer(Modifier.height(32.dp))

        if (item.docUrl.isNotEmpty()) {
            Button(
                onClick = { runCatching { uriHandler.openUri(item.docUrl) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D0D0D))
            ) {
                Text(
                    text = "Visit Source",
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun VideoDetail(item: SearchItem.VideoItem) {
    val uriHandler = LocalUriHandler.current
    val playTimeFormatted =
        "${item.playTime / 60}:${(item.playTime % 60).toString().padStart(2, '0')}"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(Color(0xFF1C1C2E))
    ) {
        AsyncImage(
            model = item.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xCC000000))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = playTimeFormatted,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            )
        }
    }

    Column(modifier = Modifier.padding(24.dp)) {
        Spacer(Modifier.height(8.dp))

        Text(
            text = "CLIP",
            style = TextStyle(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                color = Color(0xFF8E8E8E)
            )
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.title.ifEmpty { "Untitled" },
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D0D0D)
            )
        )
        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (item.author.isNotEmpty()) DetailBadge(text = item.author)
            DetailBadge(text = playTimeFormatted)
            DetailBadge(text = item.datetime.take(10))
        }

        Spacer(Modifier.height(32.dp))

        if (item.url.isNotEmpty()) {
            Button(
                onClick = { runCatching { uriHandler.openUri(item.url) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D0D0D))
            ) {
                Text(
                    text = "Watch Video",
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun DetailBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF2F2F2))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D0D0D)
            )
        )
    }
}
