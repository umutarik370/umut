package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.LevelStatus
import com.example.model.LevelUiModel
import com.example.model.MemoryPhoto
import com.example.model.TimeCalculator
import com.example.ui.BizimHikayeUiState
import com.example.ui.components.AvailableIconKeys
import com.example.ui.components.GoldenProgressBar
import com.example.ui.components.LevelBadgeMedallion
import com.example.ui.components.PolaroidMemoryCard
import com.example.ui.components.levelIconForKey
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldShimmerLight

private enum class LevelFilter(val label: String) {
    ALL("Tümü"),
    READY("Hazır"),
    UNLOCKED("Açık"),
    LOCKED("Kilitli"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelsScreen(
    uiState: BizimHikayeUiState,
    onClaimLevel: (LevelUiModel) -> Unit,
    onSaveLevelNote: (String, String) -> Unit,
    onAddCustomLevel: (String, Long, String, String, String) -> Unit,
    onDeleteCustomLevel: (String) -> Unit,
    onAddPhotoForLevel: (String) -> Unit,
    onSelectMemory: (MemoryPhoto) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by remember { mutableStateOf(LevelFilter.ALL) }
    var inspectedLevelId by remember { mutableStateOf<String?>(null) }
    var showAddCustomDialog by remember { mutableStateOf(false) }

    val filteredLevels = remember(uiState.levels, selectedFilter) {
        when (selectedFilter) {
            LevelFilter.ALL -> uiState.levels
            LevelFilter.READY -> uiState.levels.filter { it.status == LevelStatus.READY_TO_CLAIM }
            LevelFilter.UNLOCKED -> uiState.levels.filter { it.status == LevelStatus.UNLOCKED }
            LevelFilter.LOCKED -> uiState.levels.filter { it.status == LevelStatus.LOCKED }
        }
    }

    val totalLevels = uiState.levels.size.coerceAtLeast(1)
    val reachedCount = uiState.levels.count { it.status != LevelStatus.LOCKED }
    val overallProgress = reachedCount.toFloat() / totalLevels.toFloat()
    val inspectedLevel = uiState.levels.firstOrNull { it.level.id == inspectedLevelId }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
        ) {
            // Atmospheric Header Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .clip(RoundedCornerShape(26.dp)),
                ) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_milestone_horizon)
                    } else {
                        null
                    }
                    AsyncImage(
                        model = R.drawable.img_milestone_horizon,
                        contentDescription = stringResource(R.string.cd_milestone_horizon_art),
                        placeholder = previewPainter,
                        error = painterResource(R.drawable.img_milestone_horizon),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x55220B16), Color(0xDC1C0810))
                                )
                            ),
                    )
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Aşk Yolculuğu",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Zaman aktıkça yeni seviyeler ve mektuplar açılır",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFEBD9DF),
                                )
                            }
                            Surface(
                                color = Color(0xAA2D0F1B),
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(0.75.dp, GoldShimmerLight.copy(alpha = 0.7f), CircleShape)
                                    .clickable { showAddCustomDialog = true }
                                    .testTag("add_custom_level_button"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = GoldShimmerLight,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Özel",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        Column {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "$reachedCount / ${uiState.levels.size} seviye ulaşıldı",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldShimmerLight,
                                )
                                Text(
                                    text = "%${(overallProgress * 100).toInt()}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = Color.White,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            GoldenProgressBar(
                                progress = overallProgress,
                                height = 8.dp,
                                trackColor = Color(0x44FFFFFF),
                            )
                        }
                    }
                }
            }

            // Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(LevelFilter.entries) { filter ->
                        val count = when (filter) {
                            LevelFilter.ALL -> uiState.levels.size
                            LevelFilter.READY -> uiState.levels.count { it.status == LevelStatus.READY_TO_CLAIM }
                            LevelFilter.UNLOCKED -> uiState.levels.count { it.status == LevelStatus.UNLOCKED }
                            LevelFilter.LOCKED -> uiState.levels.count { it.status == LevelStatus.LOCKED }
                        }
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = "${filter.label} ($count)",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.testTag("level_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }

            if (filteredLevels.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Bu filtrede henüz seviye bulunmuyor.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(28.dp),
                        )
                    }
                }
            } else {
                items(
                    items = filteredLevels,
                    key = { it.level.id },
                ) { levelUi ->
                    val index = filteredLevels.indexOf(levelUi)
                    val isLast = index == filteredLevels.lastIndex
                    val spineColor = if (levelUi.status != LevelStatus.LOCKED) {
                        ChampagneGold
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                    ) {
                        // Timeline spine + Medallion
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(56.dp)
                                .fillMaxHeight(),
                        ) {
                            LevelBadgeMedallion(
                                iconKey = levelUi.level.iconKey,
                                status = levelUi.status,
                                size = 46.dp,
                                modifier = Modifier.clickable {
                                    if (levelUi.status == LevelStatus.READY_TO_CLAIM) {
                                        onClaimLevel(levelUi)
                                    } else {
                                        inspectedLevelId = levelUi.level.id
                                    }
                                },
                            )
                            if (!isLast) {
                                Canvas(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .weight(1f)
                                        .padding(vertical = 4.dp),
                                ) {
                                    drawLine(
                                        color = spineColor,
                                        start = Offset(size.width / 2f, 0f),
                                        end = Offset(size.width / 2f, size.height),
                                        strokeWidth = size.width,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        LevelTimelineCard(
                            levelUi = levelUi,
                            onClick = {
                                if (levelUi.status == LevelStatus.READY_TO_CLAIM) {
                                    onClaimLevel(levelUi)
                                } else {
                                    inspectedLevelId = levelUi.level.id
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = if (isLast) 4.dp else 10.dp),
                        )
                    }
                }
            }
        }
    }

    // Level detail bottom sheet (unlocked letter + attached photos, or locked countdown preview)
    if (inspectedLevel != null) {
        val levelMemories = remember(uiState.memories, inspectedLevel.level.id) {
            uiState.memories.filter { it.levelId == inspectedLevel.level.id }
        }
        LevelDetailSheet(
            levelUi = inspectedLevel,
            memories = levelMemories,
            onDismiss = { inspectedLevelId = null },
            onSaveNote = { note -> onSaveLevelNote(inspectedLevel.level.id, note) },
            onAddPhoto = {
                val id = inspectedLevel.level.id
                inspectedLevelId = null
                onAddPhotoForLevel(id)
            },
            onSelectMemory = { mem ->
                inspectedLevelId = null
                onSelectMemory(mem)
            },
            onDeleteCustom = {
                val id = inspectedLevel.level.id
                inspectedLevelId = null
                onDeleteCustomLevel(id)
            },
        )
    }

    if (showAddCustomDialog) {
        AddCustomLevelDialog(
            onDismiss = { showAddCustomDialog = false },
            onAdd = { title, days, subtitle, letter, iconKey ->
                onAddCustomLevel(title, days, subtitle, letter, iconKey)
                showAddCustomDialog = false
            },
        )
    }
}

@Composable
private fun LevelTimelineCard(
    levelUi: LevelUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when (levelUi.status) {
        LevelStatus.READY_TO_CLAIM -> MaterialTheme.colorScheme.primaryContainer
        LevelStatus.UNLOCKED -> MaterialTheme.colorScheme.surface
        LevelStatus.LOCKED -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderColor = when (levelUi.status) {
        LevelStatus.READY_TO_CLAIM -> ChampagneGold
        LevelStatus.UNLOCKED -> ChampagneGold.copy(alpha = 0.45f)
        LevelStatus.LOCKED -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        shadowElevation = if (levelUi.status == LevelStatus.LOCKED) 0.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (levelUi.status == LevelStatus.READY_TO_CLAIM) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp),
            )
            .clickable(onClick = onClick)
            .testTag("level_card_${levelUi.level.levelNumber}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    color = when (levelUi.status) {
                        LevelStatus.UNLOCKED -> MaterialTheme.colorScheme.secondaryContainer
                        LevelStatus.READY_TO_CLAIM -> MaterialTheme.colorScheme.primary
                        LevelStatus.LOCKED -> MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    shape = CircleShape,
                ) {
                    Text(
                        text = "SV ${levelUi.level.levelNumber} · ${
                            TimeCalculator.formatRequiredDurationTurkish(levelUi.level.requiredSeconds)
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = when (levelUi.status) {
                            LevelStatus.UNLOCKED -> MaterialTheme.colorScheme.onSecondaryContainer
                            LevelStatus.READY_TO_CLAIM -> Color.White
                            LevelStatus.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }

                when (levelUi.status) {
                    LevelStatus.UNLOCKED -> Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = stringResource(R.string.cd_level_unlocked),
                        tint = ChampagneGold,
                        modifier = Modifier.size(18.dp),
                    )
                    LevelStatus.READY_TO_CLAIM -> Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_level_ready),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    LevelStatus.LOCKED -> Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = stringResource(R.string.cd_level_locked),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = levelUi.level.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = levelUi.level.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))

            when (levelUi.status) {
                LevelStatus.READY_TO_CLAIM -> {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                    ) {
                        Text(
                            text = "Aç & Kutla ✨",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
                LevelStatus.UNLOCKED -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = TimeCalculator.formatDateShortTurkish(levelUi.unlockEpochMillis),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${levelUi.photoCount} fotoğraf",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                LevelStatus.LOCKED -> {
                    GoldenProgressBar(progress = levelUi.progress, height = 6.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = TimeCalculator.formatRemainingTurkish(levelUi.remainingSeconds),
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = TimeCalculator.formatDateShortTurkish(levelUi.unlockEpochMillis),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LevelDetailSheet(
    levelUi: LevelUiModel,
    memories: List<MemoryPhoto>,
    onDismiss: () -> Unit,
    onSaveNote: (String) -> Unit,
    onAddPhoto: () -> Unit,
    onSelectMemory: (MemoryPhoto) -> Unit,
    onDeleteCustom: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var noteDraft by remember(levelUi.level.id, levelUi.level.customNote) {
        mutableStateOf(levelUi.level.customNote)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                LevelBadgeMedallion(
                    iconKey = levelUi.level.iconKey,
                    status = levelUi.status,
                    size = 54.dp,
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SEVİYE ${levelUi.level.levelNumber} · ${
                            TimeCalculator.formatRequiredDurationTurkish(levelUi.level.requiredSeconds)
                        }",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold,
                    )
                    Text(
                        text = levelUi.level.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (levelUi.level.isCustom) {
                    IconButton(
                        onClick = onDeleteCustom,
                        modifier = Modifier.testTag("delete_custom_level_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (levelUi.status == LevelStatus.LOCKED) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(20.dp)),
                ) {
                    AsyncImage(
                        model = R.drawable.img_level_capsule,
                        contentDescription = stringResource(R.string.cd_level_capsule_art),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x991C0810)),
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = GoldShimmerLight,
                            modifier = Modifier.size(30.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = TimeCalculator.formatRemainingTurkish(levelUi.remainingSeconds),
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            color = Color.White,
                        )
                        Text(
                            text = "Açılış Tarihi: ${TimeCalculator.formatDateTurkish(levelUi.unlockEpochMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldShimmerLight,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                GoldenProgressBar(progress = levelUi.progress, height = 8.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Bu seviyedeki gizli mektup süresi dolduğunda açılacak. O gün geldiğinde birlikte kutlamaya hazır olun!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "“${levelUi.level.loveLetter}”",
                        style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(16.dp),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Bu Seviyeye Özel Notumuz",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = { Text("Bu dönüm noktası için kendi notunuzu yazın...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("level_custom_note_input"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextButton(
                        onClick = { onSaveNote(noteDraft) },
                        modifier = Modifier.testTag("level_save_note_button"),
                    ) {
                        Text("Notu Kaydet")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Bu Seviyenin Fotoğrafları (${memories.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Button(
                        onClick = onAddPhoto,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("level_add_photo_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ekle", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (memories.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(memories, key = { it.id }) { mem ->
                            PolaroidMemoryCard(
                                memory = mem,
                                levelLabel = null,
                                onClick = { onSelectMemory(mem) },
                                modifier = Modifier.width(136.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCustomLevelDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Long, String, String, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var daysText by remember { mutableStateOf("150") }
    var subtitle by remember { mutableStateOf("") }
    var letter by remember { mutableStateOf("") }
    var iconKey by remember { mutableStateOf("star") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Özel Seviye Ekle",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Seviye Adı") },
                    placeholder = { Text("Örn. İlk Tatilimiz") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("custom_level_title_input"),
                )
                OutlinedTextField(
                    value = daysText,
                    onValueChange = { input -> daysText = input.filter { it.isDigit() } },
                    label = { Text("Gerekli Gün Sayısı") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("custom_level_days_input"),
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Kısa Alt Başlık") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = letter,
                    onValueChange = { letter = it },
                    label = { Text("Bu Seviye İçin Mesajın") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "Simge Seç",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AvailableIconKeys) { (key, label) ->
                        val selected = key == iconKey
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .clickable { iconKey = key },
                        ) {
                            Icon(
                                imageVector = levelIconForKey(key),
                                contentDescription = label,
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val days = daysText.toLongOrNull() ?: 1L
                    onAdd(title, days, subtitle, letter, iconKey)
                },
                enabled = title.isNotBlank() && (daysText.toLongOrNull() ?: 0L) >= 0L,
                modifier = Modifier.testTag("confirm_custom_level_button"),
            ) {
                Text("Ekle")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Vazgeç")
            }
        },
    )
}
