package com.liskovsoft.sharedutils.okhttp;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import okhttp3.OkHttpClient;

import static org.junit.Assert.assertSame;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {21, 24, 28})
public class OkHttpTrustTest {
    @Test
    public void setupPreservesDefaultCertificateAndHostnameChecks() {
        OkHttpClient defaults = new OkHttpClient();
        OkHttpClient configured = OkHttpCommons.setupBuilder(defaults.newBuilder()).build();

        assertSame(defaults.sslSocketFactory(), configured.sslSocketFactory());
        assertSame(defaults.hostnameVerifier(), configured.hostnameVerifier());
    }
}
