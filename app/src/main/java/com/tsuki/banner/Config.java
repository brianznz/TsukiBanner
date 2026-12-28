package com.tsuki.banner;

public final class Config {

    // Package Settings di HP (memory: com.transsion.settings tidak terpasang)
    public static final String TARGET_PACKAGE = "com.android.settings";

    // Lokasi gambar banner yang disalin oleh app dan dibaca oleh hook
    public static final String BANNER_FILE = "/data/user_de/0/com.android.settings/tsuki_banner.png";

    private Config() {
    }
}
