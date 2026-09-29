package com.liskovsoft.appupdatechecker2.core;

public interface AppDownloaderListener {
    void onApkDownloaded(String path);

    /**
     * GRTubeYou: fired on the main thread while the apk is being transferred.
     * The underlying OkHttp wrapper already reported bytes, nothing ever listened.
     */
    void onDownloadProgress(int percent);

    void onDownloadError(Exception e);
}
