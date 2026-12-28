package com.tsuki.banner;

public final class Config {
    public static final String TARGET_PACKAGE = "com.android.settings";
    public static final String PROVIDER = "content://com.tsuki.banner.config";
    public static final int HEIGHT_AUTO = 0, HEIGHT_DEFAULT = 1, HEIGHT_MANUAL = 2;
    private Config() {}
}
