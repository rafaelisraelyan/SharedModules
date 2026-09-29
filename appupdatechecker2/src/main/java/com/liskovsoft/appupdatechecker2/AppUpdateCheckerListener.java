package com.liskovsoft.appupdatechecker2;

import java.util.List;

public interface AppUpdateCheckerListener {
    String UPDATE_CHECK_DISABLED = "Update check disabled";
    String LATEST_VERSION = "Latest version";
    /**
     * Callback fired when update is found and apk is downloaded and ready to install.
     * @param changelog items what is changed
     */
    void onUpdateFound(String versionName, List<String> changelog, String apkPath);

    /**
     * GRTubeYou: fired as soon as a newer version is known, BEFORE anything is
     * downloaded. Upstream started downloading right here and reported only at
     * the end, so the UI had nothing to show while the apk was on its way.
     * The listener decides when the transfer starts, by calling
     * AppUpdateChecker#startDownload(). Once the file is ready,
     * {@link #onUpdateFound} fires as before.
     */
    void onUpdateAvailable(String versionName, List<String> changelog);

    /**
     * GRTubeYou: download progress, 0..100, on the main thread.
     */
    void onDownloadProgress(int percent);

    void onUpdateError(Exception error);
}
