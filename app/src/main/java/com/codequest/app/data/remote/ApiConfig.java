package com.codequest.app.data.remote;

import com.codequest.app.BuildConfig;

/**
 * All Judge0 settings in one place. Values come from local.properties at build time
 * (see API_SETUP.md). Never hardcode keys here.
 */
public final class ApiConfig {
    private ApiConfig() {}

    public static final String BASE_URL = normalize(BuildConfig.JUDGE0_BASE_URL);
    public static final String API_KEY = BuildConfig.JUDGE0_API_KEY;
    public static final String KEY_HEADER = BuildConfig.JUDGE0_KEY_HEADER;
    public static final String HOST_HEADER = BuildConfig.JUDGE0_HOST_HEADER;
    public static final String HOST = BuildConfig.JUDGE0_HOST;
    public static final int TIMEOUT_SECONDS = 30;

    public static boolean isConfigured() {
        return BASE_URL != null && !BASE_URL.isEmpty();
    }

    private static String normalize(String url) {
        if (url == null || url.trim().isEmpty()) return "";
        String u = url.trim();
        return u.endsWith("/") ? u : u + "/";
    }
}
