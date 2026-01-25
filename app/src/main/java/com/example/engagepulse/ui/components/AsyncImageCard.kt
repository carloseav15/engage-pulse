package com.example.engagepulse.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.engagepulse.R

@Composable
fun AsyncImageCard(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    height: Int = 180,
) {
    AsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        placeholder = painterResource(id = R.drawable.ic_launcher_foreground),
        error = painterResource(id = R.drawable.ic_launcher_foreground),
        modifier =
            modifier
                .fillMaxWidth()
                .height(height.dp)
                .clip(MaterialTheme.shapes.medium),
    )
}
