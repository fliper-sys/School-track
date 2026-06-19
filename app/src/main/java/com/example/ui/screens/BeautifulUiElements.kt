package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

/**
 * An extraordinarily beautiful, animated illustration drawn 100% natively via Compose Canvas.
 * Recreates the hand-drawn, cozy visual style shown in the reference image (fluffy ears/horns, 
 * sweater patterns, and floating sparkling hearts).
 */
@Composable
fun CozyArtCharacterIllustration(
    modifier: Modifier = Modifier,
    animationMultiplier: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "illustration_anim")

    // Gentle floating translation coordinate
    val floatTranslation by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating_y"
    )

    // Breathing pulse for rosy cheeks and highlight bubbles
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cheek_breath"
    )

    // Twinkling stars offset lists
    val starsRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stars_rotation"
    )

    // Capture theme to toggle drawing line colors
    val isDark = MaterialTheme.colorScheme.background.value == DarkMidnightTeal.value
    val strokeColor = if (isDark) SoftTextWhite else LightTextDark
    val bgCircleColor = if (isDark) Color(0xFF14272F) else Color(0xFFE5ECEB)

    Box(
        modifier = modifier
            .size(170.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val centerX = canvasWidth / 2f
            val centerY = (canvasHeight / 2f) + floatTranslation

            // 1. Draw soft pastel organic background bubble
            drawCircle(
                color = bgCircleColor,
                radius = canvasWidth * 0.42f,
                center = Offset(centerX, canvasHeight / 2f)
            )

            // Draw floating sparkles in background
            val starSpec = Path().apply {
                val r = 12f * breathScale
                moveTo(centerX - 50f, centerY - 60f - r)
                quadraticTo(centerX - 50f, centerY - 60f, centerX - 50f + r, centerY - 60f)
                quadraticTo(centerX - 50f, centerY - 60f, centerX - 50f, centerY - 60f + r)
                quadraticTo(centerX - 50f, centerY - 60f, centerX - 50f - r, centerY - 60f)
                quadraticTo(centerX - 50f, centerY - 60f, centerX - 50f, centerY - 60f - r)
                close()
            }
            drawPath(starSpec, color = HandPeach)

            val starSpec2 = Path().apply {
                val r = 8f
                moveTo(centerX + 60f, centerY + 50f - r)
                quadraticTo(centerX + 60f, centerY + 50f, centerX + 10f + r, centerY + 50f)
                quadraticTo(centerX + 60f, centerY + 50f, centerX + 60f, centerY + 50f + r)
                quadraticTo(centerX + 60f, centerY + 50f, centerX + 60f - r, centerY + 50f)
                quadraticTo(centerX + 60f, centerY + 50f, centerX + 60f, centerY + 50f - r)
                close()
            }
            drawPath(starSpec2, color = HandSkyBlue)

            // 2. Draw Cozy Sweater (Body of Character)
            val bodyPath = Path().apply {
                moveTo(centerX - 45f, centerY + 70f)
                quadraticTo(centerX - 55f, centerY + 120f, centerX - 60f, centerY + 150f)
                lineTo(centerX + 60f, centerY + 150f)
                quadraticTo(centerX + 55f, centerY + 120f, centerX + 45f, centerY + 70f)
                close()
            }
            drawPath(bodyPath, color = HandSageGreen)

            // Draw sweater teal-slate stripes (illustrative pattern)
            drawRect(
                color = TealAccentMuted,
                topLeft = Offset(centerX - 52f, centerY + 95f),
                size = Size(104f, 12f)
            )
            drawRect(
                color = TealAccentMuted,
                topLeft = Offset(centerX - 56f, centerY + 125f),
                size = Size(112f, 12f)
            )

            // 3. Draw Left Character (The Whimsical Horned Guardian)
            // Head
            val headRadius = 40f
            drawCircle(
                color = HandPeach,
                radius = headRadius,
                center = Offset(centerX, centerY)
            )

            // Horns / Soft fluff ears
            val leftEar = Path().apply {
                moveTo(centerX - 25f, centerY - 28f)
                quadraticTo(centerX - 42f, centerY - 52f, centerX - 30f, centerY - 62f)
                quadraticTo(centerX - 18f, centerY - 52f, centerX - 15f, centerY - 32f)
                close()
            }
            drawPath(leftEar, color = HandLavender)

            val rightEar = Path().apply {
                moveTo(centerX + 25f, centerY - 28f)
                quadraticTo(centerX + 42f, centerY - 52f, centerX + 30f, centerY - 62f)
                quadraticTo(centerX + 18f, centerY - 52f, centerX + 15f, centerY - 32f)
                close()
            }
            drawPath(rightEar, color = HandLavender)

            // 4. Face features (Line Drawings)
            // Left eye (Cute sleeping wink)
            val leftEyePath = Path().apply {
                moveTo(centerX - 22f, centerY - 5f)
                quadraticTo(centerX - 16f, centerY - 1f, centerX - 10f, centerY - 5f)
            }
            drawPath(leftEyePath, color = strokeColor, style = Stroke(width = 4.5f))

            // Right eye (Friendly curved eye open/closed)
            val rightEyePath = Path().apply {
                moveTo(centerX + 10f, centerY - 5f)
                quadraticTo(centerX + 16f, centerY - 1f, centerX + 22f, centerY - 5f)
            }
            drawPath(rightEyePath, color = strokeColor, style = Stroke(width = 4.5f))

            // Cheeks (Rosy Round Circles)
            drawCircle(
                color = Color(0xFFF98C82).copy(alpha = 0.55f * breathScale),
                radius = 7.5f,
                center = Offset(centerX - 24f, centerY + 6f)
            )
            drawCircle(
                color = Color(0xFFF98C82).copy(alpha = 0.55f * breathScale),
                radius = 7.5f,
                center = Offset(centerX + 24f, centerY + 6f)
            )

            // Sweet minimalist Smile mouth
            val mouthPath = Path().apply {
                moveTo(centerX - 4f, centerY + 8f)
                quadraticTo(centerX, centerY + 13f, centerX + 4f, centerY + 8f)
            }
            drawPath(mouthPath, color = strokeColor, style = Stroke(width = 4f))

            // 5. Outline strokes over the entire character for the authentic hand-sketched craft feel
            drawPath(bodyPath, color = strokeColor, style = Stroke(width = 4f))
            drawPath(leftEar, color = strokeColor, style = Stroke(width = 4f))
            drawPath(rightEar, color = strokeColor, style = Stroke(width = 4f))
            drawCircle(
                color = strokeColor,
                radius = headRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 4.2f)
            )

            // A tiny floating heart above the head
            val heartScale = 0.7f + (breathScale * 0.15f)
            val heartPath = Path().apply {
                val hx = centerX + 15f
                val hy = centerY - 80f
                moveTo(hx, hy)
                cubicTo(hx - 12f * heartScale, hy - 12f * heartScale, hx - 15f * heartScale, hy + 5f * heartScale, hx, hy + 13f * heartScale)
                cubicTo(hx + 15f * heartScale, hy + 5f * heartScale, hx + 12f * heartScale, hy - 12f * heartScale, hx, hy)
                close()
            }
            drawPath(heartPath, color = Color(0xFFE57373))
            drawPath(heartPath, color = strokeColor, style = Stroke(width = 3.5f))
        }
    }
}

/**
 * Highly premium, visual theme selection card for the Settings panel.
 * Allows toggles between Dark Mode, Light Mode, and System Settings.
 */
@Composable
fun BeautifulThemeSelector(
    currentTheme: String,
    onThemeChanged: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text("💡", fontSize = 18.sp)
                }
                Column {
                    Text(
                        text = "Visual Interface Theme",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Choose dynamic canvas shading profile for optimal reading comfort.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("light", "Light Vibe", "☀️"),
                    Triple("dark", "Dark Slate", "🌙"),
                    Triple("system", "System", "⚙️")
                ).forEach { (mode, name, icon) ->
                    val isSelected = currentTheme == mode
                    val containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                    val contentColor = if (isSelected) {
                        Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onThemeChanged(mode) },
                        colors = CardDefaults.cardColors(
                            containerColor = containerColor,
                            contentColor = contentColor
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(icon, fontSize = 20.sp)
                            Text(
                                name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * A highly visual custom bottom navigation docking system.
 * Implements a gorgeous curved organic dock profile with horizontal scrollable 
 * swiping state, bounciness, and lovely custom illustrations active-pill vectors!
 */
@Composable
fun CustomFloatingBottomNavBar(
    currentTab: com.example.ui.screens.AppTab,
    onTabSelected: (com.example.ui.screens.AppTab) -> Unit
) {
    val tabs = listOf(
        com.example.ui.screens.AppTab.Dashboard,
        com.example.ui.screens.AppTab.Families,
        com.example.ui.screens.AppTab.Payments,
        com.example.ui.screens.AppTab.Events,
        com.example.ui.screens.AppTab.Staff,
        com.example.ui.screens.AppTab.Inventory,
        com.example.ui.screens.AppTab.Reports,
        com.example.ui.screens.AppTab.Settings
    )

    // Hand-drawn organic palette assigned sequentially
    val tabPastels = listOf(
        HandPeach,
        HandSageGreen,
        HandLavender,
        HandSkyBlue,
        HandPeach,
        HandSageGreen,
        HandLavender,
        HandSkyBlue
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .wrapContentWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(32.dp)
                ),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            tonalElevation = 8.dp,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()), // Support sweeping scrolling perfectly!
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = currentTab == tab
                    val pastelBg = tabPastels[index % tabPastels.size]

                    // Animating shape and content padding dynamically
                    val tabShape = if (isSelected) {
                        // Asymmetrical cozy hand-sketched organic curve
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 24.dp,
                            bottomEnd = 14.dp,
                            bottomStart = 22.dp
                        )
                    } else {
                        RoundedCornerShape(18.dp)
                    }

                    val animColor by animateColorAsState(
                        targetValue = if (isSelected) animateColorForSelected(pastelBg) else Color.Transparent,
                        animationSpec = tween(300, easing = EaseOutQuad),
                        label = "tab_bg"
                    )

                    val textColor = if (isSelected) {
                        Color(0xFF0F262B) // High contrast hand-drawn ink
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    }

                    Box(
                        modifier = Modifier
                            .clip(tabShape)
                            .background(animColor)
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = if (isSelected) Color(0xFF0F262B) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            if (isSelected) {
                                Text(
                                    text = tab.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Ensure the pastel indicator colors provide premium eye-pleasing contrast
private fun animateColorForSelected(tint: Color): Color {
    return tint.copy(alpha = 0.95f)
}
