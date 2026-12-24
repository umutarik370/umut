package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CoupleNote
import com.example.model.NoteDurationOption
import com.example.model.NoteMood
import com.example.model.NoteReply
import com.example.model.TimeCalculator
import com.example.ui.BizimHikayeUiState

private enum class NoteFilter(val label: String) {
    ALL("Tümü"),
    TIMED("Süreli"),
    PERMANENT("Kalıcı"),
    PINNED("Sabitlenen"),
}

@Composable
fun NotesScreen(
    uiState: BizimHikayeUiState,
    notificationsEnabled: Boolean,
    onRequestNotifications: () -> Unit,
    onAddNote: (message: String, mood: NoteMood, durationMinutes: Long, isPinned: Boolean) -> Unit,
    onTogglePin: (CoupleNote) -> Unit,
    onDeleteNote: (CoupleNote) -> Unit,
    onAddReply: (CoupleNote, String) -> Unit,
    onDeleteReply: (NoteReply) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by remember { mutableStateOf(NoteFilter.ALL) }
    var showAddDialog by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<CoupleNote?>(null) }

    val timedCount = uiState.notes.count { !it.isPermanent }
    val permanentCount = uiState.notes.count { it.isPermanent }
    val pinnedCount = uiState.notes.count { it.isPinned }

    val filteredNotes = remember(uiState.notes, selectedFilter) {
        when (selectedFilter) {
            NoteFilter.ALL -> uiState.notes
            NoteFilter.TIMED -> uiState.notes.filter { !it.isPermanent }
            NoteFilter.PERMANENT -> uiState.notes.filter { it.isPermanent }
            NoteFilter.PINNED -> uiState.notes.filter { it.isPinned }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding() + 12.dp,
                    bottom = contentPadding.calculateBottomPadding() + 96.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bizim Notlarımız",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = if (uiState.notes.isEmpty()) {
                                    "Birbirinize süreli ya da kalıcı not bırakın"
                                } else {
                                    "${uiState.notes.size} aktif not · $timedCount süreli · $permanentCount kalıcı"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            enabled = uiState.coupleId.isNotBlank(),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("notes_add_top_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Not Bırak")
                        }
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        NoteFilter.entries.forEach { filter ->
                            val count = when (filter) {
                                NoteFilter.ALL -> uiState.notes.size
                                NoteFilter.TIMED -> timedCount
                                NoteFilter.PERMANENT -> permanentCount
                                NoteFilter.PINNED -> pinnedCount
                            }
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text("${filter.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier.testTag("notes_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }

                if (!notificationsEnabled) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                                    RoundedCornerShape(18.dp),
                                ),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Not bildirimleri kapalı",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Text(
                                        text = "Sevgilin not veya cevap yazdığında anında haber al.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                    )
                                }
                                Button(
                                    onClick = onRequestNotifications,
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("notes_enable_notifications_button"),
                                ) {
                                    Text("Aç", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                if (filteredNotes.isEmpty()) {
                    item {
                        NotesEmptyState(
                            isFiltered = selectedFilter != NoteFilter.ALL,
                            enabled = uiState.coupleId.isNotBlank(),
                            onCreateClick = { showAddDialog = true },
                        )
                    }
                } else {
                    items(filteredNotes, key = { it.id }) { note ->
                        PartnerNoteCard(
                            note = note,
                            replies = uiState.repliesByNoteId[note.id].orEmpty(),
                            currentUserId = uiState.currentUserId,
                            isOwn = note.authorId == uiState.currentUserId,
                            nowMillis = uiState.nowEpochMillis,
                            onTogglePin = { onTogglePin(note) },
                            onDeleteClick = { noteToDelete = note },
                            onAddReply = { msg -> onAddReply(note, msg) },
                            onDeleteReply = onDeleteReply,
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { if (uiState.coupleId.isNotBlank()) showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 18.dp,
                    bottom = contentPadding.calculateBottomPadding() + 18.dp,
                )
                .testTag("notes_fab"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Not bırak",
            )
        }
    }

    if (showAddDialog) {
        AddNoteDialog(
            onDismiss = { showAddDialog = false },
            onSubmit = { msg, mood, minutes, pinned ->
                onAddNote(msg, mood, minutes, pinned)
                showAddDialog = false
            },
        )
    }

    val pendingDelete = noteToDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = { Text("Notu Sil") },
            text = { Text("Bu notu ortak alandan silmek istediğinize emin misiniz?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNote(pendingDelete)
                        noteToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Sil") }
            },
            dismissButton = {
                OutlinedButton(onClick = { noteToDelete = null }) { Text("Vazgeç") }
            },
        )
    }
}

@Composable
private fun PartnerNoteCard(
    note: CoupleNote,
    replies: List<NoteReply>,
    currentUserId: String,
    isOwn: Boolean,
    nowMillis: Long,
    onTogglePin: () -> Unit,
    onDeleteClick: () -> Unit,
    onAddReply: (String) -> Unit,
    onDeleteReply: (NoteReply) -> Unit,
) {
    var showReplyComposer by remember(note.id) { mutableStateOf(false) }
    var replyText by remember(note.id) { mutableStateOf("") }
    val containerColor = when {
        note.isPinned -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        !isOwn -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        note.isPinned -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
        !isOwn -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .testTag("note_card_${note.id}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isOwn) MaterialTheme.colorScheme.surfaceContainerHigh
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                ) {
                    Text(
                        text = note.mood.emoji,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isOwn) "Sen" else note.authorName.ifBlank { "Sevgilin" },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
                        ) {
                            Text(
                                text = note.mood.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = "${TimeCalculator.formatTimeTurkish(note.createdAtMillis)} · ${TimeCalculator.formatDateShortTurkish(note.createdAtMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("note_pin_${note.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = if (note.isPinned) "Sabitlemeyi kaldır" else "Sabitle",
                        tint = if (note.isPinned) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("note_delete_${note.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = note.message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 2.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (note.isPermanent) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = if (note.isPermanent) Icons.Rounded.AllInclusive else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (note.isPermanent) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (note.isPermanent) {
                                "Kalıcı"
                            } else {
                                formatNoteCountdown(note.remainingSeconds(nowMillis))
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (note.isPermanent) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                if (note.isPinned) {
                    Text(
                        text = "Sabitlendi",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            if (!note.isPermanent) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { note.progressRemaining(nowMillis) },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            if (replies.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    replies.forEach { reply ->
                        val isOwnReply = reply.authorId == currentUserId
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isOwnReply) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (isOwnReply) "Sen" else reply.authorName.ifBlank { "Sevgilin" },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isOwnReply) MaterialTheme.colorScheme.onSurface
                                            else MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                        Text(
                                            text = TimeCalculator.formatTimeTurkish(reply.createdAtMillis),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = reply.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteReply(reply) },
                                    modifier = Modifier.testTag("note_reply_delete_${reply.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Cevabı sil",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showReplyComposer) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { if (it.length <= 400) replyText = it },
                        placeholder = { Text("Cevabını yaz...", style = MaterialTheme.typography.bodySmall) },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("note_reply_input_${note.id}"),
                    )
                    IconButton(
                        onClick = {
                            val clean = replyText.trim()
                            if (clean.isNotEmpty()) {
                                onAddReply(clean)
                                replyText = ""
                                showReplyComposer = false
                            }
                        },
                        enabled = replyText.isNotBlank(),
                        modifier = Modifier.testTag("note_reply_send_${note.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Cevabı gönder",
                            tint = if (replyText.isNotBlank()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth(),
            ) {
                TextButton(
                    onClick = { showReplyComposer = !showReplyComposer },
                    modifier = Modifier.testTag("note_reply_toggle_${note.id}"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Reply,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when {
                            showReplyComposer -> "Kapat"
                            replies.isNotEmpty() -> "Cevap yaz (${replies.size})"
                            else -> "Cevap yaz"
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun NotesEmptyState(
    isFiltered: Boolean,
    enabled: Boolean,
    onCreateClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(20.dp),
        ) {
            AsyncImage(
                model = R.drawable.img_level_capsule,
                contentDescription = stringResource(R.string.cd_level_capsule_art),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isFiltered) "Bu filtrede aktif not yok" else "İlk notunuzu bırakın",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "10 dakika sonra kaybolan tatlı bir mesaj ya da hep kalacak bir aşk notu bırakabilirsiniz. Sevgilinizin telefonunda anında görünür.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onCreateClick,
                enabled = enabled,
                shape = CircleShape,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("notes_empty_create_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("İlk Notu Bırak")
            }
        }
    }
}

@Composable
private fun AddNoteDialog(
    onDismiss: () -> Unit,
    onSubmit: (message: String, mood: NoteMood, durationMinutes: Long, isPinned: Boolean) -> Unit,
) {
    var message by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf(NoteMood.LOVE) }
    var selectedOption by remember { mutableStateOf(NoteDurationOption.ONE_HOUR) }
    var useCustomMinutes by remember { mutableStateOf(false) }
    var customMinutesText by remember { mutableStateOf("30") }
    var isPinned by remember { mutableStateOf(false) }

    val resolvedMinutes = if (useCustomMinutes) {
        customMinutesText.toLongOrNull()?.coerceIn(1L, 525_600L) ?: 0L
    } else {
        selectedOption.minutes
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Yeni Not Bırak",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = message,
                    onValueChange = { if (it.length <= 600) message = it },
                    label = { Text("Sevgiline notun") },
                    placeholder = { Text("Örn. Seni çok özledim, akşam görüşürüz ♥") },
                    minLines = 3,
                    maxLines = 5,
                    supportingText = { Text("${message.length}/600") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_message_input"),
                )

                Text(
                    text = "Mod",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    NoteMood.entries.forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text("${mood.emoji} ${mood.label}") },
                        )
                    }
                }

                Text(
                    text = "Görünme Süresi",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    NoteDurationOption.entries.forEach { opt ->
                        FilterChip(
                            selected = !useCustomMinutes && selectedOption == opt,
                            onClick = {
                                useCustomMinutes = false
                                selectedOption = opt
                            },
                            label = { Text(opt.shortLabel) },
                            modifier = Modifier.testTag("note_duration_${opt.minutes}"),
                        )
                    }
                    FilterChip(
                        selected = useCustomMinutes,
                        onClick = { useCustomMinutes = true },
                        label = { Text("Özel dk") },
                    )
                }

                if (useCustomMinutes) {
                    OutlinedTextField(
                        value = customMinutesText,
                        onValueChange = { raw ->
                            customMinutesText = raw.filter { it.isDigit() }.take(6)
                        },
                        label = { Text("Dakika (1 - 525600)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                FilterChip(
                    selected = isPinned,
                    onClick = { isPinned = !isPinned },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text(if (isPinned) "Üstte sabitlenecek" else "Notu üstte sabitle") },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(message, selectedMood, resolvedMinutes, isPinned) },
                enabled = message.isNotBlank() && (!useCustomMinutes || resolvedMinutes >= 1L),
                modifier = Modifier.testTag("note_submit_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Gönder")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Vazgeç") }
        },
    )
}

fun formatNoteCountdown(remainingSeconds: Long): String {
    if (remainingSeconds <= 0L) return "Süresi doldu"
    val days = remainingSeconds / 86_400L
    val hours = (remainingSeconds % 86_400L) / 3_600L
    val minutes = (remainingSeconds % 3_600L) / 60L
    val seconds = remainingSeconds % 60L
    return when {
        days > 0L -> "${days}g ${hours}s kaldı"
        hours > 0L -> "${hours}s ${minutes}dk kaldı"
        minutes > 0L -> String.format("%02d:%02d kaldı", minutes, seconds)
        else -> "${seconds}sn kaldı"
    }
}
