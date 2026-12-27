package com.liskovsoft.appupdatechecker2.core;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.util.Iterator;

/** Mirrors may cache different versions. Keep the winning changelog and APK URLs together. */
final class ManifestSelector {
    private final String abi;
    private JSONObject best;
    private int bestCode;

    ManifestSelector(String abi) {
        this.abi = abi;
    }

    void consider(JSONObject manifest) {
        if (manifest == null || !hasDownload(manifest.optJSONObject("package"))) return;
        int latest = 0;
        for (Iterator<String> it = manifest.keys(); it.hasNext();) {
            String name = it.next();
            if ("package".equals(name)) continue;
            JSONObject version = manifest.optJSONObject(name);
            if (version == null || version.optInt("versionCode", 0) <= 0) return;
            latest = Math.max(latest, version.optInt("versionCode"));
        }
        if (latest > bestCode) {
            best = manifest;
            bestCode = latest;
        }
    }

    JSONObject selected() {
        return best;
    }

    private boolean hasDownload(JSONObject info) {
        if (info == null) return false;
        String key = info.has("downloadUrlList_" + abi) ? "downloadUrlList_" + abi : "downloadUrlList";
        if (!info.has(key)) return validUrl(info.optString("downloadUrl"));
        JSONArray urls = info.optJSONArray(key);
        if (urls == null || urls.length() == 0) return false;
        for (int i = 0; i < urls.length(); i++) {
            if (!validUrl(urls.optString(i))) return false;
        }
        return true;
    }

    private static boolean validUrl(String value) {
        try {
            URI uri = URI.create(value);
            return uri.getHost() != null && ("https".equalsIgnoreCase(uri.getScheme())
                    || "http".equalsIgnoreCase(uri.getScheme()));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
