@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.tachibana.downloader.ui.compose

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.tachibana.downloader.R
import com.tachibana.downloader.core.system.FileSystemFacade
import com.tachibana.downloader.core.system.SystemFacadeHelper
import com.tachibana.downloader.ui.adddownload.AddDownloadViewModel
import com.tachibana.downloader.ui.adddownload.AddInitParams
import com.tachibana.downloader.ui.compose.theme.NaviType
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun AddDownloadSheet(
    viewModel: AddDownloadViewModel,
    state: SettingsState,
    initialUrl: String?,
    onDismiss: () -> Unit,
    onAdded: () -> Unit,
) {
    val context = LocalContext.current
    val fs = remember { SystemFacadeHelper.getFileSystemFacade(context) }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var url by rememberSaveable { mutableStateOf(initialUrl.orEmpty()) }
    var fileName by rememberSaveable { mutableStateOf("") }
    var dirPath by rememberSaveable { mutableStateOf<String?>(null) }
    var advanced by rememberSaveable { mutableStateOf(false) }
    var unmetered by rememberSaveable { mutableStateOf(false) }
    var retry by rememberSaveable { mutableStateOf(false) }
    var uncompress by rememberSaveable { mutableStateOf(false) }
    var connections by rememberSaveable { mutableFloatStateOf(1f) }
    var maxConnections by remember { mutableStateOf(16) }
    var userAgent by rememberSaveable { mutableStateOf("") }
    var meta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    val fetchState by viewModel.fetchState.observeAsStateCompat()

    val dirPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            fs.takePermissions(uri)
            viewModel.params.setDirPath(uri)
            dirPath = uri.toString()
        }
    }

    LaunchedEffect(Unit) {
        val init = AddInitParams().apply {
            this.url = initialUrl
            retry = true
        }
        viewModel.initParams(init)
        if (initialUrl.isNullOrBlank() && !state.pref.autoConnect()) {
            viewModel.params.setUrl("")
            viewModel.params.setFileName("")
        }
        val savedDir = state.pref.saveDownloadsIn()
        if (!savedDir.isNullOrBlank()) {
            viewModel.params.setDirPath(Uri.parse(savedDir))
        }
        val defaultPath = fs.getDefaultDownloadPath()
        if (viewModel.params.getDirPath() == null && !defaultPath.isNullOrBlank()) {
            viewModel.params.setDirPath(Uri.fromFile(File(defaultPath)))
        }
        viewModel.params.setUserAgent(state.pref.userAgent())

        url = viewModel.params.getUrl().orEmpty()
        fileName = viewModel.params.getFileName().orEmpty()
        dirPath = viewModel.params.getDirPath()?.toString()
        unmetered = viewModel.params.isUnmeteredConnectionsOnly
        retry = viewModel.params.isRetry
        uncompress = viewModel.params.isUncompressArchive
        connections = viewModel.params.getNumPieces().coerceAtLeast(1).toFloat()
        userAgent = viewModel.params.getUserAgent().orEmpty()
        maxConnections = viewModel.maxNumPieces.get().coerceIn(1, 16)
        initialized = true
    }

    LaunchedEffect(url, initialized) {
        if (!initialized) return@LaunchedEffect
        viewModel.params.setUrl(url)
        if (url.isBlank()) return@LaunchedEffect
        meta = null
        viewModel.fetchState.value = AddDownloadViewModel.FetchState(AddDownloadViewModel.Status.UNKNOWN)
        delay(700)
        viewModel.startFetchTask()
    }

    LaunchedEffect(fetchState) {
        when (fetchState?.status) {
            AddDownloadViewModel.Status.FETCHED -> {
                error = null
                val fetchedName = viewModel.params.getFileName()
                if (!fetchedName.isNullOrBlank()) fileName = fetchedName
                maxConnections = viewModel.maxNumPieces.get().coerceIn(1, 16)
                if (connections > maxConnections) connections = maxConnections.toFloat()
                meta = viewModel.params.getTotalBytes().let { total ->
                    if (total > 0) formatBytes(context, total) else null
                }
            }
            AddDownloadViewModel.Status.ERROR -> {
                error = fetchState?.error?.localizedMessage
                    ?: context.getString(R.string.error_occurred)
            }
            else -> Unit
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.new_download),
                    style = NaviType.xwide(30.sp),
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.cancel))
                }
            }
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = url,
                onValueChange = {
                    url = it
                    error = null
                },
                label = { Text(stringResource(R.string.download_link)) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                leadingIcon = { Icon(Icons.Rounded.Link, null) },
                trailingIcon = {
                    IconButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.let {
                            url = it.trim()
                        }
                    }) {
                        Icon(Icons.Rounded.ContentPaste, stringResource(R.string.paste))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            when (fetchState?.status) {
                AddDownloadViewModel.Status.FETCHING -> {
                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.fetching_link),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                AddDownloadViewModel.Status.FETCHED -> {
                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        val ready = stringResource(R.string.link_ready)
                        Text(
                            if (meta != null) "$ready · $meta" else ready,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                else -> Unit
            }

            if (error != null) {
                Row(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.ErrorOutline,
                        null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = fileName,
                onValueChange = {
                    fileName = it
                    viewModel.params.setFileName(it)
                },
                label = { Text(stringResource(R.string.file_name)) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(12.dp))
            val folderLabel = dirPath?.let { path ->
                runCatching { fs.getDirName(Uri.parse(path)) }.getOrNull()
            } ?: fs.getDefaultDownloadPath()

            Surface(
                onClick = { dirPicker.launch(null) },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.folder_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            folderLabel.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        stringResource(R.string.change_folder),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Surface(
                onClick = { advanced = !advanced },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Tune, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.advanced), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        if (advanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            AnimatedVisibility(visible = advanced) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "${stringResource(R.string.connections)}: ${connections.roundToInt()}",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    if (maxConnections > 1) {
                        Slider(
                            value = connections,
                            onValueChange = {
                                connections = it
                                viewModel.params.setNumPieces(it.roundToInt().coerceAtLeast(1))
                            },
                            valueRange = 1f..maxConnections.toFloat(),
                            steps = (maxConnections - 2).coerceAtLeast(0),
                        )
                    }
                    AdvancedSwitch(
                        title = stringResource(R.string.uncompress_archive),
                        checked = uncompress,
                        enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O,
                        onCheckedChange = {
                            uncompress = it
                            viewModel.params.setUncompressArchive(it)
                        },
                    )
                    AdvancedSwitch(
                        title = stringResource(R.string.unmetered_connections_only),
                        checked = unmetered,
                        onCheckedChange = {
                            unmetered = it
                            viewModel.params.setUnmeteredConnectionsOnly(it)
                        },
                    )
                    AdvancedSwitch(
                        title = stringResource(R.string.retry_download),
                        checked = retry,
                        onCheckedChange = {
                            retry = it
                            viewModel.params.setRetry(it)
                        },
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = userAgent,
                        onValueChange = {
                            userAgent = it
                            viewModel.params.setUserAgent(it)
                        },
                        label = { Text(stringResource(R.string.default_user_agent)) },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss, enabled = !busy) {
                    Text(stringResource(R.string.cancel))
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                if (fetchState?.status != AddDownloadViewModel.Status.FETCHED) {
                                    viewModel.params.setUrl(url)
                                }
                                viewModel.params.setFileName(fileName)
                                withContext(Dispatchers.IO) { viewModel.addDownload() }
                                onAdded()
                                onDismiss()
                            } catch (e: Exception) {
                                error = e.localizedMessage ?: context.getString(R.string.error_occurred)
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = url.isNotBlank() && fileName.isNotBlank() && !busy,
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp),
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.add_download))
                }
            }
        }
    }
}

@Composable
private fun AdvancedSwitch(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun <T> LiveData<T>.observeAsStateCompat(): State<T?> {
    val result = remember { mutableStateOf(value) }
    DisposableEffect(this) {
        val observer = Observer<T> { result.value = it }
        observeForever(observer)
        onDispose { removeObserver(observer) }
    }
    return result
}
