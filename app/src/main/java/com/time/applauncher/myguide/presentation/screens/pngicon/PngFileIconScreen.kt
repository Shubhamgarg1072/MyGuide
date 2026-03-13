package com.time.applauncher.myguide.presentation.screens.pngicon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PngFileIconScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F0F0)),
        contentAlignment = Alignment.Center
    ) {
        PngFileIcon(
            modifier = Modifier
                .fillMaxSize()
                .padding(60.dp)
        )
    }
}

@Composable
fun PngFileIcon(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier) {
        val boxW = maxWidth.value
        val boxH = maxHeight.value

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawDocumentShape(w, h)
            drawOceanThumbnail(w, h)
            drawLoupe(w, h)
        }

        // PNG label
        Text(
            text = "PNG",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = (maxHeight * 0.08f)),
            color = Color(0xFF999999),
            fontWeight = FontWeight.Light,
            fontSize = (boxW * 0.22f).sp,
            letterSpacing = (boxW * 0.01f).sp
        )
    }
}

private fun DrawScope.drawDocumentShape(w: Float, h: Float) {
    val cr = w * 0.07f
    val fold = w * 0.15f

    // Drop shadow
    val shadowPath = Path().apply {
        moveTo(cr, 6f)
        lineTo(w - fold, 6f)
        lineTo(w + 3f, fold + 3f)
        lineTo(w + 3f, h - cr)
        quadraticTo(w + 3f, h + 3f, w - cr + 3f, h + 3f)
        lineTo(cr, h + 3f)
        quadraticTo(3f, h + 3f, 3f, h - cr)
        lineTo(3f, cr)
        quadraticTo(3f, 6f, cr, 6f)
        close()
    }
    drawPath(shadowPath, color = Color(0x1A000000))

    // Document body
    val docPath = Path().apply {
        moveTo(cr, 0f)
        lineTo(w - fold, 0f)
        lineTo(w, fold)
        lineTo(w, h - cr)
        quadraticTo(w, h, w - cr, h)
        lineTo(cr, h)
        quadraticTo(0f, h, 0f, h - cr)
        lineTo(0f, cr)
        quadraticTo(0f, 0f, cr, 0f)
        close()
    }
    drawPath(
        docPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFEEEEEE), Color(0xFFF8F8F8)),
            startY = 0f,
            endY = h
        )
    )

    // Folded corner triangle
    val foldPath = Path().apply {
        moveTo(w - fold, 0f)
        lineTo(w, fold)
        lineTo(w - fold, fold)
        close()
    }
    drawPath(foldPath, color = Color(0xFFD8D8D8))

    // Fold crease lines
    drawLine(Color(0xFFC8C8C8), Offset(w - fold, 0f), Offset(w - fold, fold), 1f)
    drawLine(Color(0xFFC8C8C8), Offset(w - fold, fold), Offset(w, fold), 1f)
}

private fun DrawScope.drawOceanThumbnail(w: Float, h: Float) {
    val left = w * 0.13f
    val top = h * 0.09f
    val right = w * 0.87f
    val bottom = h * 0.63f
    val imgW = right - left
    val imgH = bottom - top
    val cr = imgW * 0.11f

    val clipPath = Path().apply {
        addRoundRect(RoundRect(left, top, right, bottom, CornerRadius(cr)))
    }

    clipPath(clipPath) {
        // Sky
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF9ED4EC), Color(0xFF76B8D8)),
                startY = top, endY = top + imgH * 0.48f
            ),
            topLeft = Offset(left, top),
            size = Size(imgW, imgH * 0.48f)
        )

        // Ocean deep blue band
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF2C6090), Color(0xFF1E4A70)),
                startY = top + imgH * 0.46f,
                endY = top + imgH * 0.63f
            ),
            topLeft = Offset(left, top + imgH * 0.46f),
            size = Size(imgW, imgH * 0.17f)
        )

        // Teal waves
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF48B0BE), Color(0xFF30989A)),
                startY = top + imgH * 0.6f,
                endY = bottom
            ),
            topLeft = Offset(left, top + imgH * 0.6f),
            size = Size(imgW, imgH * 0.4f)
        )

        // Left rocky coastline
        drawPath(
            Path().apply {
                moveTo(left, bottom)
                lineTo(left, top + imgH * 0.54f)
                cubicTo(
                    left + imgW * 0.05f, top + imgH * 0.5f,
                    left + imgW * 0.08f, top + imgH * 0.56f,
                    left + imgW * 0.13f, top + imgH * 0.59f
                )
                cubicTo(
                    left + imgW * 0.16f, top + imgH * 0.53f,
                    left + imgW * 0.2f, top + imgH * 0.61f,
                    left + imgW * 0.26f, top + imgH * 0.68f
                )
                lineTo(left + imgW * 0.28f, bottom)
                close()
            },
            color = Color(0xFF252525)
        )

        // Distant rocks
        drawPath(
            Path().apply {
                moveTo(right - imgW * 0.22f, top + imgH * 0.53f)
                cubicTo(
                    right - imgW * 0.15f, top + imgH * 0.48f,
                    right - imgW * 0.07f, top + imgH * 0.51f,
                    right - imgW * 0.02f, top + imgH * 0.54f
                )
                lineTo(right - imgW * 0.01f, top + imgH * 0.63f)
                lineTo(right - imgW * 0.24f, top + imgH * 0.63f)
                close()
            },
            color = Color(0xFF2A2A2A)
        )

        // Foam / wave lines
        repeat(4) { i ->
            val y = top + imgH * (0.67f + i * 0.08f)
            val startX = left + imgW * (0.28f + i * 0.04f)
            drawPath(
                Path().apply {
                    moveTo(startX, y)
                    quadraticTo(startX + imgW * 0.12f, y - imgH * 0.015f, startX + imgW * 0.24f, y)
                },
                color = Color(0x80FFFFFF),
                style = Stroke(width = 2.5f)
            )
        }
    }

    // Thumbnail border shadow
    drawRoundRect(
        color = Color(0x25000000),
        topLeft = Offset(left, top),
        size = Size(imgW, imgH),
        cornerRadius = CornerRadius(cr),
        style = Stroke(2f)
    )
}

private fun DrawScope.drawLoupe(w: Float, h: Float) {
    val centerX = w * 0.63f
    val capW = w * 0.32f
    val capH = h * 0.072f
    val capLeft = centerX - capW / 2f
    val capTop = h * 0.42f
    val capBottom = capTop + capH

    // Cone dimensions
    val coneTopW = capW * 0.92f
    val coneTopLeft = centerX - coneTopW / 2f
    val coneTopY = capBottom - capH * 0.15f
    val coneBottomW = capW * 0.72f
    val coneBottomLeft = centerX - coneBottomW / 2f
    val coneBottomY = h * 0.63f

    // Overall shadow
    drawPath(
        Path().apply {
            moveTo(coneTopLeft - 2f, coneTopY)
            lineTo(coneTopLeft + coneTopW + 2f, coneTopY)
            lineTo(coneBottomLeft + coneBottomW + 4f, coneBottomY + 4f)
            lineTo(coneBottomLeft - 2f, coneBottomY + 4f)
            close()
        },
        color = Color(0x2A000000)
    )

    // Glass cone body
    val conePath = Path().apply {
        moveTo(coneTopLeft, coneTopY)
        lineTo(coneTopLeft + coneTopW, coneTopY)
        lineTo(coneBottomLeft + coneBottomW, coneBottomY)
        lineTo(coneBottomLeft, coneBottomY)
        close()
    }
    drawPath(
        conePath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0x90C8E4F2),
                Color(0x70B4D4EA),
                Color(0x55A8CCE4),
                Color(0x40A0C4DC)
            ),
            startY = coneTopY,
            endY = coneBottomY
        )
    )

    // Left edge highlight
    drawLine(
        color = Color(0x90FFFFFF),
        start = Offset(coneTopLeft + 5f, coneTopY),
        end = Offset(coneBottomLeft + 5f, coneBottomY),
        strokeWidth = 3f
    )
    // Right edge highlight
    drawLine(
        color = Color(0x90FFFFFF),
        start = Offset(coneTopLeft + coneTopW - 5f, coneTopY),
        end = Offset(coneBottomLeft + coneBottomW - 5f, coneBottomY),
        strokeWidth = 3f
    )
    // Center reflection
    drawLine(
        color = Color(0x40FFFFFF),
        start = Offset(centerX - coneTopW * 0.1f, coneTopY + 4f),
        end = Offset(centerX - coneBottomW * 0.1f, coneBottomY - 4f),
        strokeWidth = 8f
    )

    // Cone outline
    drawPath(conePath, color = Color(0x45606060), style = Stroke(1.2f))

    // Magnified scene inside cone (teal water + dark rock visible)
    clipPath(conePath) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF55B4C0), Color(0xFF3898A4)),
                startY = coneTopY,
                endY = coneBottomY
            ),
            topLeft = Offset(coneTopLeft, coneTopY),
            size = Size(coneTopW, coneBottomY - coneTopY)
        )
        // Rock visible in loupe
        drawPath(
            Path().apply {
                moveTo(coneBottomLeft, coneBottomY)
                lineTo(coneBottomLeft, coneTopY + (coneBottomY - coneTopY) * 0.5f)
                cubicTo(
                    coneTopLeft + coneTopW * 0.1f, coneTopY + (coneBottomY - coneTopY) * 0.45f,
                    coneTopLeft + coneTopW * 0.15f, coneTopY + (coneBottomY - coneTopY) * 0.55f,
                    coneTopLeft + coneTopW * 0.2f, coneBottomY
                )
                close()
            },
            color = Color(0xFF252525)
        )
        // Glassy overlay
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x30FFFFFF), Color(0x00FFFFFF)),
                startY = coneTopY,
                endY = coneTopY + (coneBottomY - coneTopY) * 0.4f
            ),
            topLeft = Offset(coneTopLeft, coneTopY),
            size = Size(coneTopW, (coneBottomY - coneTopY) * 0.4f)
        )
    }

    // Bottom opening ellipse
    drawOval(
        color = Color(0x80A8D0E4),
        topLeft = Offset(coneBottomLeft, coneBottomY - 5f),
        size = Size(coneBottomW, 10f)
    )
    drawOval(
        color = Color(0x40404040),
        topLeft = Offset(coneBottomLeft, coneBottomY - 5f),
        size = Size(coneBottomW, 10f),
        style = Stroke(1f)
    )

    // Cap shadow
    drawRoundRect(
        color = Color(0x30000000),
        topLeft = Offset(capLeft + 2f, capTop + 4f),
        size = Size(capW, capH),
        cornerRadius = CornerRadius(capH / 2f)
    )

    // Cap body (black cylinder)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF555555), Color(0xFF1C1C1C), Color(0xFF0A0A0A)),
            startY = capTop,
            endY = capBottom
        ),
        topLeft = Offset(capLeft, capTop),
        size = Size(capW, capH),
        cornerRadius = CornerRadius(capH / 2f)
    )

    // Cap top highlight
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0x50FFFFFF), Color(0x00FFFFFF)),
            startY = capTop,
            endY = capTop + capH * 0.45f
        ),
        topLeft = Offset(capLeft + capW * 0.08f, capTop + capH * 0.08f),
        size = Size(capW * 0.84f, capH * 0.38f),
        cornerRadius = CornerRadius(capH / 3f)
    )

    // Knurling ridges
    val ridgeCount = 12
    repeat(ridgeCount) { i ->
        val x = capLeft + capW * 0.12f + i * (capW * 0.76f / ridgeCount)
        drawLine(
            color = Color(0x30FFFFFF),
            start = Offset(x, capTop + capH * 0.18f),
            end = Offset(x, capTop + capH * 0.82f),
            strokeWidth = 1.3f
        )
    }
}
