package com.tachibana.downloader.ui.compose

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.tachibana.downloader.core.RepositoryHelper
import com.tachibana.downloader.core.model.DownloadEngine
import com.tachibana.downloader.core.model.data.entity.DownloadInfo
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

/**
 * Bridges the existing Room repository and DownloadEngine to Compose state.
 * The service, database and download engine are unchanged.
 */
class DownloadsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = RepositoryHelper.getDataRepository(application)
    private val engine = DownloadEngine.getInstance(application)

    var downloads by mutableStateOf<List<InfoAndPieces>>(emptyList())
        private set

    var loaded by mutableStateOf(false)
        private set

    private val disposable: Disposable = repo.observeAllInfoAndPieces()
        .subscribeOn(Schedulers.io())
        .observeOn(AndroidSchedulers.mainThread())
        .subscribe(
            { list ->
                downloads = list
                loaded = true
            },
            { error -> Log.e(TAG, "Unable to observe downloads", error) },
        )

    fun togglePause(item: DownloadInfo) {
        engine.pauseResumeDownload(item.id)
    }

    fun retry(item: DownloadInfo) {
        engine.resumeIfError(item.id)
    }

    fun delete(item: DownloadInfo, withFile: Boolean) {
        engine.deleteDownloads(withFile, item)
    }

    override fun onCleared() {
        disposable.dispose()
        super.onCleared()
    }

    companion object {
        private const val TAG = "DownloadsViewModel"
    }
}
