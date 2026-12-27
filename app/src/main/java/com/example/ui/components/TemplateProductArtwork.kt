package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest

@Composable
fun TemplateCategoryThumbnail(
    templateId: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val drawableRes = remember(templateId) {
        TemplateProductVisuals.categoryDrawableRes(templateId)
    }
    val shape = RoundedCornerShape(12.dp)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }

    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(drawableRes)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(shape)
            .background(Color.White)
            .border(1.dp, Color.Black.copy(alpha = 0.08f), shape)
    )
}

@Composable
fun TemplateProductArtwork(
    codeOrUri: String,
    fallbackName: String,
    modifier: Modifier = Modifier
) {
    val visual = remember(codeOrUri, fallbackName) {
        TemplateProductVisuals.resolve(codeOrUri, fallbackName)
    }
    val shape = RoundedCornerShape(12.dp)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(visual.productDrawable)
    } else {
        null
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(shape)
            .background(Color.White)
            .border(1.dp, Color.Black.copy(alpha = 0.08f), shape),
        contentAlignment = Alignment.Center
    ) {
        val minSide = if (maxWidth < maxHeight) maxWidth else maxHeight
        val showBadge = visual.badgeText.isNotBlank() && minSide >= 42.dp

        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(visual.productDrawable)
                .crossfade(true)
                .build(),
            contentDescription = "Foto produk $fallbackName",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (showBadge) {
            Surface(
                color = visual.accent.copy(alpha = 0.92f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
            ) {
                Text(
                    text = visual.badgeText,
                    color = Color.White,
                    fontSize = if (minSide >= 68.dp) 9.sp else 7.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    lineHeight = 9.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}
