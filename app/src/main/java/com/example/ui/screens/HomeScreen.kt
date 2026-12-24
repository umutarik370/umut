package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.LevelStatus
import com.example.model.LevelUiModel
import com.example.model.MemoryPhoto
import com.example.model.TimeCalculator
import com.example.ui.BizimHikayeUiState
import com.example.ui.components.GoldenProgressBar
import com.example.ui.components.HeroCoverImage
import com.example.ui.components.LevelBadgeMedallion
import com.example.ui.components.PolaroidMemoryCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldShimmerLight
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.HeroScrimEnd
import com.example.ui.theme.HeroScrimMid
import com.example.ui.theme.HeroScrimStart
import com.example.ui.theme.TabularCounterStyle

@Composable
fun HomeScreen(
    uiState: BizimHikayeUiState,
    onOpenSettings: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenAlbum: () -> Unit,
    onClaimLevel: (LevelUiModel) -> Unit,
    onAddPhoto: () -> Unit,
    onSelectMemory: (MemoryPhoto) -> Unit,
    onToggleFavorite: (MemoryPhoto) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val heartPulse = rememberInfiniteTransition(label = "heart_beat")
    val heartScale by heartPulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heart_scale",
    )

    val levelsById = uiState.levels.associateBy { it.level.id }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
        ) {
            // Top Editorial Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bizim Hikaye",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = if (uiState.settings.hasCustomizedDate) {
                                uiState.settings.motto
                            } else {
                                "Tarihinizi ayarlayıp hikayenizi başlatın"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            // Romantic Hero Banner with Couple Cover Photo
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(28.dp),
                        )
                        .clickable(onClick = onOpenSettings)
                        .testTag("hero_cover_card"),
                ) {
                    HeroCoverImage(
                        coverPhotoPath = uiState.settings.coverPhotoPath,
                        contentDescription = stringResource(R.string.cd_hero_cover),
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Atmospheric warm dark scrim for effortless readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(HeroScrimStart, HeroScrimMid, HeroScrimEnd),
                                )
                            ),
                    )

                    // Top Level Pill
                    if (uiState.currentLevel != null) {
                        Surface(
                            color = Color(0xB8210A13),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                                .border(
                                    width = 0.75.dp,
                                    color = GoldShimmerLight.copy(alpha = 0.6f),
                                    shape = CircleShape,
                                ),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = GoldShimmerLight,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Seviye ${uiState.currentLevel.level.levelNumber} · ${uiState.currentLevel.level.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    // Bottom Names & Date Overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(18.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = uiState.settings.coupleDisplayTitle,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = HeartCrimson,
                                modifier = Modifier
                                    .size(20.dp)
                                    .scale(heartScale),
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = GoldShimmerLight,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = TimeCalculator.formatDateTurkish(uiState.settings.startEpochMillis),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF7E9EC),
                                )
                            }

                            Surface(
                                color = Color(0x66FFFFFF),
                                shape = CircleShape,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Düzenle",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Relationship Duration Counter Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(26.dp),
                        ),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 22.dp),
                    ) {
                        Text(
                            text = if (uiState.elapsed.isFuture) "BÜYÜK GÜNE KALAN" else "BİRLİKTE GEÇEN SÜRE",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.8.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = TimeCalculator.formatNumberTurkish(uiState.elapsed.totalDays),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 54.sp,
                                    lineHeight = 58.sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "GÜN",
                                style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.2.sp),
                                color = ChampagneGold,
                                modifier = Modifier.padding(bottom = 10.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 6-unit live counter grid (Yıl, Ay, Gün / Saat, Dakika, Saniye)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            CounterTile(value = uiState.elapsed.years, label = "YIL", modifier = Modifier.weight(1f))
                            CounterTile(value = uiState.elapsed.months, label = "AY", modifier = Modifier.weight(1f))
                            CounterTile(value = uiState.elapsed.days, label = "GÜN", modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            CounterTile(
                                value = uiState.elapsed.hours,
                                label = "SAAT",
                                padTwoDigits = true,
                                modifier = Modifier.weight(1f),
                            )
                            CounterTile(
                                value = uiState.elapsed.minutes,
                                label = "DAKİKA",
                                padTwoDigits = true,
                                modifier = Modifier.weight(1f),
                            )
                            CounterTile(
                                value = uiState.elapsed.seconds,
                                label = "SANİYE",
                                padTwoDigits = true,
                                highlight = true,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Poetic mini-stats strip
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                        ) {
                            MiniStat(
                                value = TimeCalculator.formatNumberTurkish(uiState.elapsed.totalWeeks),
                                label = "Hafta",
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            MiniStat(
                                value = TimeCalculator.formatNumberTurkish(uiState.elapsed.totalHours),
                                label = "Saat",
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            MiniStat(
                                value = "${uiState.daysToNextAnniversary} gün",
                                label = "Yıldönümü",
                            )
                        }
                    }
                }
            }

            // Ready-to-Claim Level Banner!
            if (uiState.readyToClaimLevels.isNotEmpty()) {
                val ready = uiState.readyToClaimLevels.first()
                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically { it / 3 },
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.5.dp,
                                    brush = Brush.horizontalGradient(
                                        listOf(MaterialTheme.colorScheme.primary, ChampagneGold)
                                    ),
                                    shape = RoundedCornerShape(24.dp),
                                )
                                .clickable { onClaimLevel(ready) }
                                .testTag("ready_level_banner"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(16.dp),
                            ) {
                                LevelBadgeMedallion(
                                    iconKey = ready.level.iconKey,
                                    status = LevelStatus.READY_TO_CLAIM,
                                    size = 54.dp,
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (uiState.readyToClaimLevels.size > 1) {
                                            "${uiState.readyToClaimLevels.size} yeni seviye açılmaya hazır!"
                                        } else {
                                            "YENİ SEVİYE HAZIR!"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Seviye ${ready.level.levelNumber}: ${ready.level.title}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Text(
                                        text = "Kapsülü açmak ve mektubunu okumak için dokun",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Active Level & Next Unlock Countdown Card
            item {
                val next = uiState.nextLockedLevel
                val current = uiState.currentLevel
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(24.dp),
                        )
                        .clickable(onClick = onOpenLevels)
                        .testTag("level_progress_card"),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Seviye İlerlemesi",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${uiState.unlockedCount} / ${uiState.levels.size} Açık",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold,
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (next != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LevelBadgeMedallion(
                                    iconKey = next.level.iconKey,
                                    status = LevelStatus.LOCKED,
                                    size = 48.dp,
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Sıradaki: Seviye ${next.level.levelNumber} · ${next.level.title}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = TimeCalculator.formatRemainingTurkish(next.remainingSeconds),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFeatureSettings = "tnum",
                                            fontWeight = FontWeight.Medium,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            GoldenProgressBar(progress = next.progress, height = 10.dp)

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Mevcut: ${current?.level?.title ?: "Başlangıç"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "%${(next.progress * 100).toInt()} tamamlandı",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            Text(
                                text = "Tüm seviyeleri birlikte açtınız! Yeni özel seviyeler ekleyerek yolculuğu sürdürebilirsiniz.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            GoldenProgressBar(progress = 1f, height = 10.dp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Tüm seviyeleri gör",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // Recent Polaroid Memories Section
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                ) {
                    Text(
                        text = "Anı Köşemiz",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(
                        onClick = if (uiState.memories.isEmpty()) onAddPhoto else onOpenAlbum,
                        modifier = Modifier.testTag("home_memories_cta"),
                    ) {
                        Text(
                            text = if (uiState.memories.isEmpty()) "+ Fotoğraf Ekle" else "Tümünü Gör",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            if (uiState.memories.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(24.dp),
                            )
                            .clickable(onClick = onAddPhoto)
                            .testTag("home_empty_album_card"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            val previewPainter = if (LocalInspectionMode.current) {
                                painterResource(R.drawable.img_album_empty)
                            } else {
                                null
                            }
                            AsyncImage(
                                model = R.drawable.img_album_empty,
                                contentDescription = stringResource(R.string.cd_album_empty_art),
                                placeholder = previewPainter,
                                error = painterResource(R.drawable.img_album_empty),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "İlk anınızı ekleyin",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Birlikte çekildiğiniz fotoğrafları koyun, notlar yazın ve seviyelere bağlayın.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = onAddPhoto,
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    modifier = Modifier.testTag("home_add_first_photo_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Fotoğraf Seç", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
                    ) {
                        itemsIndexed(uiState.memories.take(10), key = { _, m -> m.id }) { idx, memory ->
                            val tilt = when (idx % 3) {
                                0 -> -1.4f
                                1 -> 1.2f
                                else -> -0.6f
                            }
                            val levelLabel = memory.levelId?.let { levelsById[it] }?.let { "Sv. ${it.level.levelNumber}" }
                            PolaroidMemoryCard(
                                memory = memory,
                                levelLabel = levelLabel,
                                onClick = { onSelectMemory(memory) },
                                onToggleFavorite = { onToggleFavorite(memory) },
                                tiltDegrees = tilt,
                                modifier = Modifier.width(168.dp),
                            )
                        }
                    }
                }
            }

            // Romantic quote footer
            item {
                val activeLetter = uiState.currentLevel?.level?.subtitle
                if (!activeLetter.isNullOrBlank()) {
                    Text(
                        text = "“$activeLetter”",
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CounterTile(
    value: Int,
    label: String,
    padTwoDigits: Boolean = false,
    highlight: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (highlight) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val valueColor = if (highlight) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(vertical = 12.dp, horizontal = 6.dp),
    ) {
        Text(
            text = if (padTwoDigits) value.toString().padStart(2, '0') else value.toString(),
            style = TabularCounterStyle.copy(fontSize = 24.sp, lineHeight = 28.sp),
            color = valueColor,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MiniStat(
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = TabularCounterStyle.copy(fontSize = 14.sp),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
