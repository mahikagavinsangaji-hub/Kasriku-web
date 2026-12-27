package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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

    BoxWithConstraints(
        modifier = modifier
            .clip(shape)
            .border(1.dp, visual.accent.copy(alpha = 0.22f), shape),
        contentAlignment = Alignment.Center
    ) {
        val wDp = maxWidth
        val hDp = maxHeight
        val minSide = if (wDp < hDp) wDp else hDp
        val showBadge = visual.badgeText.isNotBlank() && minSide >= 44.dp
        val iconSize = (minSide * 0.50f).coerceIn(16.dp, 54.dp)

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(visual.bgTop, visual.bgBottom),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
            // Soft studio spotlight halo behind product
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.0f)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.44f),
                    radius = size.minDimension * 0.56f
                ),
                radius = size.minDimension * 0.56f,
                center = Offset(size.width * 0.5f, size.height * 0.44f)
            )
            // Subtle accent corner arc for studio cohesion
            drawCircle(
                color = visual.accent.copy(alpha = 0.10f),
                radius = size.minDimension * 0.34f,
                center = Offset(size.width * 0.92f, size.height * 0.12f)
            )
            // Ground contact shadow ellipse
            drawOval(
                color = visual.accent.copy(alpha = 0.16f),
                topLeft = Offset(size.width * 0.24f, size.height * 0.74f),
                size = Size(size.width * 0.52f, size.height * 0.12f)
            )
        }

        // Crisp icon resting on studio backdrop
        Box(
            modifier = Modifier
                .size(iconSize * 1.24f)
                .background(Color.White.copy(alpha = 0.62f), RoundedCornerShape(999.dp))
                .border(1.dp, visual.accent.copy(alpha = 0.16f), RoundedCornerShape(999.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = "Ilustrasi produk $fallbackName",
                tint = visual.accent,
                modifier = Modifier.size(iconSize * 0.86f)
            )
        }

        if (showBadge) {
            Surface(
                color = visual.accent,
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
