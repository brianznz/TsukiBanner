package com.tsuki.banner;

public final class Config {
    public static final String TARGET_PACKAGE = "com.android.settings";
    private static final String DIR = "/data/user_de/0/com.android.settings/";
    public static final String LIGHT = DIR + "tsuki_banner.png";
    public static final String DARK = DIR + "tsuki_banner_dark.png";
    public static final String CONF = DIR + "tsuki_banner.conf";

    public static final int HEIGHT_AUTO = 0;
    public static final int HEIGHT_DEFAULT = 1;
    public static final int HEIGHT_MANUAL = 2;

    private Config() {
    }
}
