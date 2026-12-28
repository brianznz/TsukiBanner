package com.tsuki.banner;

public final class Config {
    public static final String TARGET_PACKAGE = "com.android.settings";
    public static final String PROVIDER = "content://com.tsuki.banner.config";
    public static final int HEIGHT_AUTO = 0, HEIGHT_DEFAULT = 1, HEIGHT_MANUAL = 2;
    public static final int POS_TOP = 0, POS_CENTER = 1, POS_BOTTOM = 2;
    public static final int TRANS_NONE = 0, TRANS_FADE = 1, TRANS_SLIDE = 2;
    public static final int SCALE_MIN = 50, SCALE_MAX = 200;
    public static final int DP_MIN = 120, DP_MAX = 400;
    private Config() {}
}
