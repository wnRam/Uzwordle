package uz.angrykitten.uzwordle.features.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.angrykitten.uzwordle.domain.model.GameMode
import uz.angrykitten.uzwordle.ui.theme.*

@Composable
fun HomeScreen(
    onStartGame: (GameMode) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToHowToPlay: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    // Stagger animations
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val titleAlpha by animateFloatAsState(
        if (visible) 1f else 0f, tween(700), label = "tA"
    )
    val titleScale by animateFloatAsState(
        if (visible) 1f else 0.6f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
        label = "tS"
    )
    val btnAlpha by animateFloatAsState(
        if (visible) 1f else 0f, tween(500, 300), label = "bA"
    )
    val btnSlide by animateFloatAsState(
        if (visible) 0f else 50f, tween(500, 300), label = "bS"
    )
    val footerAlpha by animateFloatAsState(
        if (visible) 1f else 0f, tween(400, 600), label = "fA"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Subtle gradient accent at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.45f))

            // ── Logo Section ──
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer(
                    alpha = titleAlpha,
                    scaleX = titleScale,
                    scaleY = titleScale
                )
            ) {
                // Animated tiles
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    val letters = listOf("U", "Z", "S", "O", "Z")
                    val tileColors = listOf(
                        TileAbsentLight, TileCorrectLight, TilePresentLight,
                        TileCorrectLight, TileAbsentLight
                    )
                    letters.forEachIndexed { i, l ->
                        val tileBounce = remember { Animatable(0f) }
                        LaunchedEffect(visible) {
                            if (visible) {
                                kotlinx.coroutines.delay(i * 100L + 200L)
                                tileBounce.snapTo(-16f)
                                tileBounce.animateTo(
                                    0f,
                                    spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .graphicsLayer(translationY = tileBounce.value)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tileColors[i]),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                l,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "UzWordle",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    "O'zbek tilidagi so'z o'yini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(0.35f))

            // ── Game Mode Buttons ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer(alpha = btnAlpha, translationY = btnSlide),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Classic mode
                ElevatedButton(
                    onClick = { onStartGame(GameMode.REGULAR) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    elevation = ButtonDefaults.elevatedButtonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 2.dp
                    )
                ) {
                    Icon(
                        Icons.Default.GridOn,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Klassik o'yin",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White
                        )
                        Text(
                            "5 ta harf  •  6 ta urinish",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.75f),
                            lineHeight = 16.sp
                        )
                    }
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Time Attack mode
                ElevatedButton(
                    onClick = { onStartGame(GameMode.TIME_ATTACK) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = Color.Transparent
                    ),
                    contentPadding = PaddingValues(0.dp),
                    elevation = ButtonDefaults.elevatedButtonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 2.dp
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(StreakOrange, UzGold)
                                ),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "⚡ Time Attack",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = Color.White
                                )
                                Text(
                                    "60 soniya  •  cheksiz so'zlar  •  kombo!",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f),
                                    lineHeight = 16.sp
                                )
                            }
                            Icon(
                                Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.25f))

            // ── Bottom Navigation ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer(alpha = footerAlpha),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    NavPill(Icons.Outlined.BarChart, "Statistika", onNavigateToStats)
                    NavPill(Icons.Outlined.HelpOutline, "Qanday?", onNavigateToHowToPlay)
                    NavPill(Icons.Outlined.Settings, "Sozlamalar", onNavigateToSettings)
                    NavPill(Icons.Outlined.Info, "Haqida", onNavigateToAbout)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Credit line
                Text(
                    text = "Made by AngryKitten 😼",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun NavPill(icon: ImageVector, label: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}
