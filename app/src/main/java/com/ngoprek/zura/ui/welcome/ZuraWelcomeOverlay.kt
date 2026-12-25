package com.ngoprek.zura.ui.welcome

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ngoprek.zura.R
import com.ngoprek.zura.ui.components.GlassRole
import com.ngoprek.zura.ui.components.glass
import com.ngoprek.zura.ui.theme.LocalZuraColors
import com.ngoprek.zura.ui.theme.Text
import com.ngoprek.zura.ui.theme.ZuraPalette

/**
 * Single compact Liquid Glass welcome overlay shown once on first launch
 * directly above the live Home screen (replaces the legacy multi-step wizard).
 */
@Composable
fun ZuraWelcomeOverlay(
    onDismiss: () -> Unit,
    reduceMotion: Boolean = false,
) {
    val zura = LocalZuraColors.current
    val dark = zura.isDark
    var shown by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(Unit) { shown = true }
    BackHandler(onBack = onDismiss)

    val cardShape = RoundedCornerShape(34.dp)
    val scrimColor = if (dark) Color(0x88030A18) else Color(0x66061530)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scrimColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = shown,
            enter = if (reduceMotion) fadeIn(tween(140)) else (
                fadeIn(tween(260, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))) +
                    scaleIn(tween(340, easing = CubicBezierEasing(0.18f, 0.9f, 0.24f, 1f)), initialScale = 0.92f)
                ),
            exit = fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 0.95f),
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .glass(
                        shape = cardShape,
                        tint = if (dark) Color(0xCC07193B) else Color(0xE0F5F9FF),
                        touchResponse = false,
                        role = if (dark) GlassRole.SAPPHIRE else GlassRole.CRYSTAL,
                    )
                    .clip(cardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                // Controlled cobalt-cyan optical light catch inside the welcome card.
                Box(
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                0f to ZuraPalette.crystalCyan.copy(alpha = if (dark) 0.18f else 0.16f),
                                0.52f to ZuraPalette.signatureBlue.copy(alpha = if (dark) 0.12f else 0.08f),
                                1f to Color.Transparent,
                                radius = 520f,
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    0f to ZuraPalette.signatureBlue.copy(alpha = if (dark) 0.30f else 0.16f),
                                    1f to Color.Transparent,
                                ),
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = if (dark) 0.28f else 0.80f),
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.zura_symbol_color),
                            contentDescription = "ZURA",
                            modifier = Modifier.size(52.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Welcome to ZURA",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 27.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = zura.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "Your music, in a new light.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                        ),
                        color = zura.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "By Ngoprek Digital",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = zura.accentText,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onDismiss,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ZuraPalette.signatureBlue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text(
                            "Explore ZURA",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}
