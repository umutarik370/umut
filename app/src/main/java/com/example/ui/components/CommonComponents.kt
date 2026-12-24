package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.luminance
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.model.LevelStatus
import com.example.model.LevelUiModel
import com.example.model.MemoryPhoto
import com.example.model.TimeCalculator
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldShimmerDeep
import com.example.ui.theme.GoldShimmerLight
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.PolaroidCream
import com.example.ui.theme.PolaroidCreamDark
import android.util.Base64
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

fun decodeImageModel(source: String?): Any? {
    if (source.isNullOrBlank()) return null
    if (source.startsWith("data:image/")) {
        val commaIndex = source.indexOf(',')
        if (commaIndex == -1) return null
        return runCatching {
            Base64.decode(source.substring(commaIndex + 1), Base64.DEFAULT)
        }.getOrNull()
    }
    return File(source).takeIf { it.exists() }
}

fun levelIconForKey(iconKey: String): ImageVector = when (iconKey) {
    "spark" -> Icons.Rounded.AutoAwesome
    "sun" -> Icons.Rounded.WbSunny
    "petal" -> Icons.Rounded.Favorite
    "moon" -> Icons.Rounded.NightsStay
    "music" -> Icons.Rounded.MusicNote
    "crown" -> Icons.Rounded.WorkspacePremium
    "flower" -> Icons.Rounded.LocalFlorist
    "star" -> Icons.Rounded.Star
    "diamond" -> Icons.Rounded.Diamond
    "ring" -> Icons.Rounded.CardGiftcard
    "infinity" -> Icons.Rounded.AllInclusive
    "trophy" -> Icons.Rounded.EmojiEvents
    else -> Icons.Rounded.Favorite
}

val AvailableIconKeys = listOf(
    "spark" to "Işıltı",
    "petal" to "Kalp",
    "star" to "Yıldız",
    "flower" to "Çiçek",
    "moon" to "Ay",
    "music" to "Şarkı",
    "crown" to "Taç",
    "diamond" to "Elmas",
    "trophy" to "Kupa",
)

@Composable
fun HeroCoverImage(
    coverPhotoPath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val imageModel = remember(coverPhotoPath) {
        decodeImageModel(coverPhotoPath)
    }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_couple_hero)
    } else {
        null
    }

    AsyncImage(
        model = imageModel ?: R.drawable.img_couple_hero,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = painterResource(R.drawable.img_couple_hero),
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

@Composable
fun GoldenProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "golden_progress",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor),
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated.coerceAtLeast(0.03f))
                    .height(height)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                ChampagneGold,
                                GoldShimmerLight,
                            )
                        )
                    ),
            )
        }
    }
}

@Composable
fun LevelBadgeMedallion(
    iconKey: String,
    status: LevelStatus,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier,
) {
    val pulseTransition = rememberInfiniteTransition(label = "ready_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (status == LevelStatus.READY_TO_CLAIM) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    val bgBrush = when (status) {
        LevelStatus.UNLOCKED -> Brush.linearGradient(
            listOf(GoldShimmerLight, ChampagneGold, GoldShimmerDeep)
        )
        LevelStatus.READY_TO_CLAIM -> Brush.linearGradient(
            listOf(MaterialTheme.colorScheme.primary, ChampagneGold)
        )
        LevelStatus.LOCKED -> Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                MaterialTheme.colorScheme.surfaceContainerHighest,
            )
        )
    }

    val iconTint = when (status) {
        LevelStatus.UNLOCKED, LevelStatus.READY_TO_CLAIM -> Color.White
        LevelStatus.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(if (status == LevelStatus.READY_TO_CLAIM) pulseScale else 1f)
            .size(size)
            .clip(CircleShape)
            .background(bgBrush)
            .then(
                if (status == LevelStatus.READY_TO_CLAIM) {
                    Modifier.border(2.dp, GoldShimmerLight, CircleShape)
                } else {
                    Modifier
                }
            ),
    ) {
        Icon(
            imageVector = if (status == LevelStatus.LOCKED) Icons.Outlined.Lock else levelIconForKey(iconKey),
            contentDescription = when (status) {
                LevelStatus.UNLOCKED -> stringResource(R.string.cd_level_unlocked)
                LevelStatus.READY_TO_CLAIM -> stringResource(R.string.cd_level_ready)
                LevelStatus.LOCKED -> stringResource(R.string.cd_level_locked)
            },
            tint = iconTint,
            modifier = Modifier.size(size * 0.48f),
        )
    }
}

@Composable
fun PolaroidMemoryCard(
    memory: MemoryPhoto,
    levelLabel: String?,
    onClick: () -> Unit,
    onToggleFavorite: (() -> Unit)? = null,
    tiltDegrees: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cardColor = if (isDark) PolaroidCreamDark else PolaroidCream

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardColor,
        shadowElevation = 4.dp,
        tonalElevation = 1.dp,
        modifier = modifier
            .rotate(tiltDegrees)
            .border(
                width = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
            ) {
                val photoModel = remember(memory.filePath) { decodeImageModel(memory.filePath) }
                AsyncImage(
                    model = photoModel,
                    contentDescription = memory.caption.ifBlank { "Anı fotoğrafı" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                if (levelLabel != null) {
                    Surface(
                        color = Color(0xBA240E16),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                    ) {
                        Text(
                            text = levelLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldShimmerLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                if (onToggleFavorite != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleFavorite),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0x99200C13)),
                        ) {
                            Icon(
                                imageVector = if (memory.isFavorite) {
                                    Icons.Rounded.Favorite
                                } else {
                                    Icons.Rounded.FavoriteBorder
                                },
                                contentDescription = if (memory.isFavorite) {
                                    stringResource(R.string.cd_unfavorite)
                                } else {
                                    stringResource(R.string.cd_favorite)
                                },
                                tint = if (memory.isFavorite) HeartCrimson else Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = memory.caption.ifBlank { "Güzel bir anımız" },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = buildString {
                    append(TimeCalculator.formatDateShortTurkish(memory.dateEpochMillis))
                    if (memory.location.isNotBlank()) {
                        append(" · ")
                        append(memory.location)
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun CelebrationDialog(
    levelUi: LevelUiModel,
    onAddPhotoClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val burstProgress = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0.84f) }

    LaunchedEffect(levelUi.level.id) {
        burstProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = LinearEasing),
        )
    }
    LaunchedEffect(levelUi.level.id) {
        cardScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB818080E))
                .padding(24.dp),
        ) {
            // Animated floating golden particles and hearts behind dialog card
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = burstProgress.value
                val cx = size.width / 2f
                val cy = size.height * 0.42f
                val count = 24
                for (i in 0 until count) {
                    val angle = (i * (360f / count)) * (Math.PI / 180.0)
                    val speed = 0.35f + (i % 4) * 0.18f
                    val dist = (size.minDimension * 0.56f) * p * speed
                    val x = cx + (cos(angle) * dist).toFloat()
                    val y = cy + (sin(angle) * dist).toFloat() + (p * p * 120f)
                    val alpha = (1f - p * 0.88f).coerceIn(0f, 1f)
                    val color = when (i % 3) {
                        0 -> GoldShimmerLight.copy(alpha = alpha)
                        1 -> HeartCrimson.copy(alpha = alpha)
                        else -> Color(0xFFFFD9E1).copy(alpha = alpha)
                    }
                    if (i % 2 == 0) {
                        drawCircle(color = color, radius = (6f + (i % 3) * 4f), center = Offset(x, y))
                    } else {
                        val s = 10f + (i % 3) * 4f
                        val path = Path().apply {
                            moveTo(x, y + s * 0.4f)
                            cubicTo(x - s, y - s * 0.3f, x - s * 0.5f, y - s, x, y - s * 0.35f)
                            cubicTo(x + s * 0.5f, y - s, x + s, y - s * 0.3f, x, y + s * 0.4f)
                            close()
                        }
                        drawPath(path = path, color = color)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(cardScale.value)
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(listOf(GoldShimmerLight, ChampagneGold)),
                        shape = RoundedCornerShape(28.dp),
                    ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 24.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp),
                    ) {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_level_capsule)
                        } else {
                            null
                        }
                        AsyncImage(
                            model = R.drawable.img_level_capsule,
                            contentDescription = stringResource(R.string.cd_level_capsule_art),
                            placeholder = previewPainter,
                            error = painterResource(R.drawable.img_level_capsule),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x22200A12), Color(0xCC240914))
                                    )
                                ),
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                        ) {
                            LevelBadgeMedallion(
                                iconKey = levelUi.level.iconKey,
                                status = LevelStatus.UNLOCKED,
                                size = 64.dp,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = ChampagneGold,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = "SEVİYE ${levelUi.level.levelNumber} AÇILDI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = levelUi.level.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = levelUi.level.subtitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        Text(
                            text = "“${levelUi.level.loveLetter}”",
                            style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        Button(
                            onClick = onAddPhotoClick,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("celebration_add_photo_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Bu Seviyeye Fotoğraf Ekle",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("celebration_dismiss_button"),
                        ) {
                            Text(
                                text = "Devam Et",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
