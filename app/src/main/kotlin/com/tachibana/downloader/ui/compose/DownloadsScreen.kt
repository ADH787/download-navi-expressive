@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.tachibana.downloader.ui.compose

import android.content.ActivityNotFoundException
import android.content.Context
import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tachibana.downloader.R
import com.tachibana.downloader.core.model.data.StatusCode
import com.tachibana.downloader.core.model.data.entity.DownloadInfo
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces
import com.tachibana.downloader.core.utils.Utils
import com.tachibana.downloader.ui.compose.theme.NaviType
import java.util.Locale

private enum class DownloadFilter(val labelRes: Int) {
    ALL(R.string.filter_all),
    ACTIVE(R.string.filter_active),
    QUEUED(R.string.filter_queued),
    FINISHED(R.string.filter_finished),
    ERRORS(R.string.filter_errors),
}

private enum class SortMode(val labelRes: Int) {
    DATE_DESC(R.string.sort_date_descending),
    DATE_ASC(R.string.sort_date_ascending),
    NAME_ASC(R.string.sort_name_ascending),
    NAME_DESC(R.string.sort_name_descending),
    SIZE_DESC(R.string.sort_size_descending),
    SIZE_ASC(R.string.sort_size_ascending),
}

@Composable
fun DownloadsScreen(
    viewModel: DownloadsViewModel,
    onAddDownload: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var filter by rememberSaveable { mutableStateOf(DownloadFilter.ALL.name) }
    var sort by rememberSaveable { mutableStateOf(SortMode.DATE_DESC.name) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var showSort by rememberSaveable { mutableStateOf(false) }
    var details by remember { mutableStateOf<InfoAndPieces?>(null) }
    var pendingDelete by remember { mutableStateOf<InfoAndPieces?>(null) }

    val selectedFilter = DownloadFilter.valueOf(filter)
    val selectedSort = SortMode.valueOf(sort)
    val downloads = viewModel.downloads

    val filtered = remember(downloads, selectedFilter, query, selectedSort) {
        downloads
            .filter { item ->
                val matchesFilter = when (selectedFilter) {
                    DownloadFilter.ALL -> true
                    DownloadFilter.ACTIVE -> item.isActive
                    DownloadFilter.QUEUED -> item.isQueued
                    DownloadFilter.FINISHED -> item.isFinished
                    DownloadFilter.ERRORS -> item.isFailed
                }
                val needle = query.trim().lowercase(Locale.getDefault())
                val matchesQuery = needle.isEmpty() ||
                    item.info.fileName.lowercase(Locale.getDefault()).contains(needle) ||
                    (item.info.description?.lowercase(Locale.getDefault())?.contains(needle) == true) ||
                    item.info.url.lowercase(Locale.getDefault()).contains(needle)
                matchesFilter && matchesQuery
            }
            .sortedWith(
                when (selectedSort) {
                    SortMode.DATE_DESC -> compareByDescending { it.info.dateAdded }
                    SortMode.DATE_ASC -> compareBy { it.info.dateAdded }
                    SortMode.NAME_ASC -> compareBy { it.info.fileName.lowercase(Locale.getDefault()) }
                    SortMode.NAME_DESC -> compareByDescending { it.info.fileName.lowercase(Locale.getDefault()) }
                    SortMode.SIZE_DESC -> compareByDescending { it.info.totalBytes }
                    SortMode.SIZE_ASC -> compareBy { it.info.totalBytes }
                },
            )
    }

    val activeItems = downloads.filter { it.isActive }
    val activeSpeed = activeItems.sumOf { it.currentSpeed() }
    val speed = speedText(activeSpeed)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            PageHeader(
                title = stringResource(R.string.nav_downloads),
                titleSize = 30.sp,
                subtitle = if (activeItems.isNotEmpty()) {
                    "${stringResource(R.string.active_count, activeItems.size)} · ${speed.number} ${speed.unit}"
                } else {
                    null
                },
            )
        }

        item {
            DownloadHero(downloads, speed, activeItems.size)
        }

        item {
            AnimatedVisibility(visible = searchOpen) {
                val focusRequester = remember { FocusRequester() }
                LaunchedEffect(searchOpen) {
                    if (searchOpen) focusRequester.requestFocus()
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    shape = CircleShape,
                    placeholder = { Text(stringResource(R.string.search_downloads)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, null)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items(DownloadFilter.entries) { option ->
                        val count = when (option) {
                            DownloadFilter.ALL -> downloads.size
                            DownloadFilter.ACTIVE -> downloads.count { it.isActive }
                            DownloadFilter.QUEUED -> downloads.count { it.isQueued }
                            DownloadFilter.FINISHED -> downloads.count { it.isFinished }
                            DownloadFilter.ERRORS -> downloads.count { it.isFailed }
                        }
                        FilterPill(
                            label = stringResource(option.labelRes),
                            count = count,
                            selected = option == selectedFilter,
                            onClick = { filter = option.name },
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                PillIconButton(
                    icon = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.search),
                    selected = searchOpen,
                    onClick = {
                        searchOpen = !searchOpen
                        if (!searchOpen) query = ""
                    },
                )
                Spacer(Modifier.width(8.dp))
                PillIconButton(
                    icon = Icons.Rounded.Sort,
                    contentDescription = stringResource(R.string.sort_downloads),
                    onClick = { showSort = true },
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyDownloads(
                    loaded = viewModel.loaded,
                    onAddDownload = onAddDownload,
                )
            }
        } else {
            items(filtered, key = { it.info.id.toString() }) { item ->
                DownloadCard(
                    item = item,
                    onClick = { details = item },
                    onAction = {
                        when {
                            item.isRunning || item.isPausedOrStopped ||
                                item.info.statusCode == StatusCode.STATUS_PENDING ||
                                item.info.statusCode == StatusCode.STATUS_WAITING_FOR_NETWORK ||
                                item.info.statusCode == StatusCode.STATUS_WAITING_TO_RETRY ->
                                viewModel.togglePause(item.info)
                            item.isFailed -> viewModel.retry(item.info)
                            item.isFinished -> openFile(context, item.info, onMessage)
                        }
                    },
                    onOpen = { openFile(context, item.info, onMessage) },
                )
            }
        }
    }

    if (showSort) {
        RadioChoiceDialog(
            title = stringResource(R.string.sort_title),
            entries = SortMode.entries.map { stringResource(it.labelRes) to it.name },
            selected = sort,
            onSelect = { sort = it },
            onDismiss = { showSort = false },
        )
    }

    details?.let { item ->
        DownloadDetailsSheet(
            item = item,
            onDismiss = { details = null },
            onToggle = { viewModel.togglePause(item.info) },
            onRetry = { viewModel.retry(item.info) },
            onOpen = { openFile(context, item.info, onMessage) },
            onShare = { shareLink(context, item.info, onMessage) },
            onDeleteRequest = { pendingDelete = item },
        )
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = {
                Column {
                    Text(stringResource(R.string.delete_confirm_message))
                    Spacer(Modifier.height(12.dp))
                    FilledTonalButton(
                        onClick = {
                            viewModel.delete(item.info, false)
                            details = null
                            pendingDelete = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.keep_file)) }
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = {
                            viewModel.delete(item.info, true)
                            details = null
                            pendingDelete = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            stringResource(R.string.delete_file_too),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun DownloadHero(downloads: List<InfoAndPieces>, speed: SpeedText, activeCount: Int) {
    val queued = downloads.count { it.isQueued }
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 70.dp, y = (-80).dp)
                    .clip(MaterialShapes.Cookie12Sided.toShape())
                    .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.07f)),
            )
            Column(Modifier.padding(22.dp)) {
                Text(
                    stringResource(R.string.downloads_in_flight).uppercase(),
                    style = NaviType.caption,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        speed.number,
                        style = NaviType.digits(62.sp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        speed.unit,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 9.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    ShapeIcon(
                        icon = Icons.Rounded.Download,
                        contentDescription = null,
                        size = 60.dp,
                        iconSize = 30.dp,
                        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        contentColor = MaterialTheme.colorScheme.primaryContainer,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroPill(stringResource(R.string.active_count, activeCount))
                    HeroPill(stringResource(R.string.queued_count, queued))
                }
            }
        }
    }
}

@Composable
private fun HeroPill(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun DownloadCard(
    item: InfoAndPieces,
    onClick: () -> Unit,
    onAction: () -> Unit,
    onOpen: () -> Unit,
) {
    val context = LocalContext.current
    val running = item.isRunning
    val failed = item.isFailed
    val finished = item.isFinished
    val badgeColor = when {
        failed -> MaterialTheme.colorScheme.errorContainer
        running -> MaterialTheme.colorScheme.primary
        finished -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val badgeContent = when {
        failed -> MaterialTheme.colorScheme.onErrorContainer
        running -> MaterialTheme.colorScheme.onPrimary
        finished -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            ShapeIcon(
                icon = fileIcon(item),
                contentDescription = null,
                size = 52.dp,
                containerColor = badgeColor,
                contentColor = badgeContent,
                shape = if (running) MaterialShapes.Cookie9Sided else MaterialShapes.Circle,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.info.fileName,
                    style = NaviType.wide(16.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                if (running) {
                    val downloaded = item.downloadedBytes()
                    val total = item.info.totalBytes
                    val speed = speedText(item.currentSpeed())
                    val eta = if (total > 0 && item.currentSpeed() > 0) {
                        DateUtils.formatElapsedTime((total - downloaded).coerceAtLeast(0) / item.currentSpeed())
                    } else null
                    Text(
                        buildString {
                            append(formatBytes(context, downloaded))
                            append(" / ")
                            append(formatBytes(context, total))
                            if (item.currentSpeed() > 0) {
                                append(" · ")
                                append(speed.number)
                                append(' ')
                                append(speed.unit)
                            }
                            if (eta != null) {
                                append(" · ")
                                append(context.getString(R.string.eta_left, eta))
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(9.dp))
                    val progress = item.progressOrNull()
                    if (item.info.statusCode == StatusCode.STATUS_FETCH_METADATA) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    } else if (progress != null) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    }
                } else {
                    val line = when {
                        finished -> "${formatBytes(context, item.info.totalBytes)} · ${formatDate(item.info.dateAdded)}"
                        failed -> item.info.statusMsg?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.error)
                        else -> statusLabel(context, item)
                    }
                    Text(
                        line,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (failed) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            val waiting = item.info.statusCode == StatusCode.STATUS_WAITING_FOR_NETWORK ||
                item.info.statusCode == StatusCode.STATUS_WAITING_TO_RETRY
            val actionLabel = when {
                failed -> stringResource(R.string.retry_download)
                running || waiting -> stringResource(R.string.pause)
                finished -> stringResource(R.string.open_file)
                else -> stringResource(R.string.resume)
            }
            FilledTonalIconButton(
                onClick = if (finished && !failed) onOpen else onAction,
                modifier = Modifier.size(42.dp),
            ) {
                Icon(
                    when {
                        failed -> Icons.Rounded.Refresh
                        running || waiting -> Icons.Rounded.Pause
                        finished -> Icons.Rounded.OpenInNew
                        else -> Icons.Rounded.PlayArrow
                    },
                    contentDescription = actionLabel,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyDownloads(loaded: Boolean, onAddDownload: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ShapeIcon(
                icon = if (loaded) Icons.Rounded.Download else Icons.Rounded.Refresh,
                contentDescription = null,
                size = 84.dp,
                iconSize = 38.dp,
                shape = MaterialShapes.Cookie12Sided,
            )
            Spacer(Modifier.height(20.dp))
            Text(
                stringResource(R.string.no_downloads_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.no_downloads_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
            FilledTonalButton(onClick = onAddDownload) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.new_download))
            }
        }
    }
}

@Composable
private fun DownloadDetailsSheet(
    item: InfoAndPieces,
    onDismiss: () -> Unit,
    onToggle: () -> Unit,
    onRetry: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val info = item.info

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ShapeIcon(
                    icon = fileIcon(item),
                    contentDescription = null,
                    size = 54.dp,
                    shape = MaterialShapes.Cookie9Sided,
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.info.fileName, style = MaterialTheme.typography.titleLarge)
                    Text(
                        statusLabel(context, item),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            InfoLine(stringResource(R.string.url_label), item.info.url, selectable = true)
            InfoLine(stringResource(R.string.folder_label), item.info.dirPath.toString())
            InfoLine(
                stringResource(R.string.size_label),
                "${formatBytes(context, item.downloadedBytes())} / ${formatBytes(context, item.info.totalBytes)}",
            )
            InfoLine(stringResource(R.string.date_label), formatDate(item.info.dateAdded))
            if (!item.info.checksum.isNullOrBlank()) {
                InfoLine(stringResource(R.string.checksum_label), item.info.checksum!!)
            }
            Spacer(Modifier.height(18.dp))
            Text(
                stringResource(R.string.actions),
                style = NaviType.caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    item.isRunning || item.isPausedOrStopped || item.isActive ||
                        item.info.statusCode == StatusCode.STATUS_PENDING ->
                        FilledTonalButton(onClick = onToggle) {
                            val pausing = item.isRunning || item.isActive ||
                                item.info.statusCode == StatusCode.STATUS_PENDING
                            Icon(
                                if (pausing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                stringResource(if (pausing) R.string.pause else R.string.resume),
                            )
                        }

                    item.isFailed -> FilledTonalButton(onClick = onRetry) {
                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.retry_download))
                    }

                    item.isFinished -> FilledTonalButton(onClick = onOpen) {
                        Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.open_file))
                    }
                }
                OutlinedButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.share_link))
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDeleteRequest) {
                Icon(
                    Icons.Rounded.Delete,
                    null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.delete_download_record), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, selectable: Boolean = false) {
    Column(Modifier.padding(vertical = 5.dp)) {
        Text(
            label.uppercase(),
            style = NaviType.caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (selectable) {
            SelectionContainer {
                Text(value, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun openFile(context: Context, info: DownloadInfo, onMessage: (String) -> Unit) {
    val intent = Utils.createOpenFileIntent(context, info)
    if (intent == null) {
        onMessage(context.getString(R.string.file_not_available))
        return
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onMessage(context.getString(R.string.file_not_available))
    }
}

private fun shareLink(context: Context, info: DownloadInfo, onMessage: (String) -> Unit) {
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(android.content.Intent.EXTRA_TEXT, info.url)
    }
    try {
        context.startActivity(android.content.Intent.createChooser(intent, null))
    } catch (_: ActivityNotFoundException) {
        onMessage(context.getString(R.string.error_occurred))
    }
}
