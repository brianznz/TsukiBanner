package com.tsuki.banner;

public final class Config {
    public static final String TARGET_PACKAGE = "com.android.settings";
    public static final String PROVIDER = "content://com.tsuki.banner.config";

    public static final int HEIGHT_AUTO = 0;
    public static final int HEIGHT_DEFAULT = 1;
    public static final int HEIGHT_MANUAL = 2;

    private Config() {
    }
}
