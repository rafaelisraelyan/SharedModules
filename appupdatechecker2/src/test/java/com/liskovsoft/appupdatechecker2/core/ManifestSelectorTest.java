package com.liskovsoft.appupdatechecker2.core;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class ManifestSelectorTest {
    private final ManifestSelector selector = new ManifestSelector("x86");

    private JSONObject manifest(int code) throws Exception {
        return new JSONObject().put("v" + code, new JSONObject().put("versionCode", code))
                .put("package", new JSONObject().put("downloadUrl", "https://example.org/" + code));
    }

    @Test public void newerMirrorWinsAsAWhole() throws Exception {
        JSONObject latest = manifest(2521);
        selector.consider(manifest(2520));
        selector.consider(latest);
        selector.consider(manifest(2519));
        selector.consider(null);
        selector.consider(manifest(2521));
        assertSame(latest, selector.selected());
    }

    @Test public void rejectsIncompleteOrUnreadableHistory() throws Exception {
        selector.consider(new JSONObject().put("v1", new JSONObject().put("versionCode", 1)));
        selector.consider(new JSONObject().put("package", manifest(2).get("package")));
        selector.consider(manifest(3).put("v2", new JSONObject()));
        assertNull(selector.selected());
    }

    @Test public void checksSelectedAbiBeforeAcceptingNewerMirror() throws Exception {
        JSONObject fallback = manifest(1);
        fallback.getJSONObject("package").put("downloadUrlList_arm", new JSONArray());
        selector.consider(fallback);
        JSONObject broken = manifest(2);
        broken.getJSONObject("package").put("downloadUrlList_x86", new JSONArray());
        selector.consider(broken);
        broken.getJSONObject("package").getJSONArray("downloadUrlList_x86").put("file:///bad.apk");
        selector.consider(broken);
        assertSame(fallback, selector.selected());
    }

    @Test public void acceptsListOnly() throws Exception {
        JSONObject value = manifest(1).put("package", new JSONObject().put("downloadUrlList",
                new JSONArray().put("https://example.com/app.apk")));
        selector.consider(value);
        assertSame(value, selector.selected());
    }
}
