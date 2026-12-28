package com.tsuki.banner;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;

public class BannerProvider extends ContentProvider {
    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        String name = uri.getLastPathSegment();
        if (!"light".equals(name) && !"dark".equals(name) && !"font".equals(name)) throw new FileNotFoundException(name);
        File file = new File(getContext().getFilesDir(), name);
        if (!file.isFile()) throw new FileNotFoundException(name);
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public Bundle call(String method, String arg, Bundle extras) {
        SharedPreferences p = getContext().getSharedPreferences("banner", 0);
        Bundle b = new Bundle();
        b.putInt("mode", p.getInt("mode", Config.HEIGHT_DEFAULT));
        b.putInt("dp", p.getInt("dp", 220));
        b.putString("custom_title", p.getString("custom_title", ""));
        b.putBoolean("hide_version", p.getBoolean("hide_version", false));
        b.putBoolean("hide_update", p.getBoolean("hide_update", false));
        b.putInt("text_color", p.getInt("text_color", 0));
        b.putBoolean("use_font", p.getBoolean("use_font", false));
        b.putString("font_sys", p.getString("font_sys", ""));
        b.putInt("pos", p.getInt("pos", Config.POS_CENTER));
        b.putInt("scale", p.getInt("scale", 100));
        b.putBoolean("blur", p.getBoolean("blur", false));
        b.putInt("trans", p.getInt("trans", Config.TRANS_FADE));
        b.putBoolean("grad", p.getBoolean("grad", false));
        b.putInt("grad_end", p.getInt("grad_end", 0xFF83BDF2));
        return b;
    }

    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
