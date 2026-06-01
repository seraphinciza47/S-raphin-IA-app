package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Custom visual colors
object SeraphColors {
    val DeepBlueBackground = Color(0xFF0F172A) // Sleek slate deep dark
    val LightBlueBackground = Color(0xFFF8FAFC) // Light slate white
    
    val ElectricBlue = Color(0xFF3B82F6)
    val PurpleGlow = Color(0xFF8B5CF6)
    val SoftPink = Color(0xFFEC4899)
    val SoftEmerald = Color(0xFF10B981)
    val AmberWarm = Color(0xFFF59E0B)
    
    val DarkSurface = Color(0xFF1E293B)
    val LightSurface = Color(0xFFFFFFFF)
}

@Composable
fun Modifier.seraphinBackground(isDark: Boolean): Modifier {
    val gradientBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                SeraphColors.DeepBlueBackground,
                Color(0xFF020617)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEFF6FF),
                Color(0xFFF1F5F9)
            )
        )
    }
    return this.background(gradientBrush)
}

@Composable
fun Modifier.glassmorphicCard(isDark: Boolean): Modifier {
    val backgroundColor = if (isDark) {
        Color(0x331E293B)
    } else {
        Color(0x99FFFFFF)
    }
    val borderColor = if (isDark) {
        Color(0x22FFFFFF)
    } else {
        Color(0x22000000)
    }
    return this
        .clip(RoundedCornerShape(24.dp))
        .background(backgroundColor)
        .border(1.dp, borderColor, RoundedCornerShape(24.dp))
}

@Composable
fun AnimatedAmbientGlow(isDark: Boolean, modifier: Modifier = Modifier) {
    if (!isDark) return
    
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val animOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset"
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val radius = size.minDimension * 0.45f
                val angleRad = Math.toRadians(animOffset.toDouble())
                val cx1 = (size.width / 2) + Math.cos(angleRad).toFloat() * 150f
                val cy1 = (size.height / 3) + Math.sin(angleRad).toFloat() * 150f
                
                val cx2 = (size.width / 2) - Math.cos(angleRad + Math.PI / 2).toFloat() * 180f
                val cy2 = (2 * size.height / 3) - Math.sin(angleRad + Math.PI / 2).toFloat() * 180f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1F3B82F6), Color.Transparent),
                        center = Offset(cx1, cy1),
                        radius = radius * 1.5f
                    ),
                    radius = radius * 1.5f,
                    center = Offset(cx1, cy1)
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1F8B5CF6), Color.Transparent),
                        center = Offset(cx2, cy2),
                        radius = radius * 1.8f
                    ),
                    radius = radius * 1.8f,
                    center = Offset(cx2, cy2)
                )
            }
    )
}
