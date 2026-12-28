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

// Dibaca oleh hook di Settings, jadi tidak perlu menyalin file pakai root
public class BannerProvider extends ContentProvider {
    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        String name = uri.getLastPathSegment();
        if (!"light".equals(name) && !"dark".equals(name)) throw new FileNotFoundException(name);
        return ParcelFileDescriptor.open(new File(getContext().getFilesDir(), name),
                ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        SharedPreferences p = getContext().getSharedPreferences("banner", 0);
        Bundle out = new Bundle();
        out.putInt("mode", p.getInt("mode", Config.HEIGHT_DEFAULT));
        out.putInt("dp", p.getInt("dp", 220));
        return out;
    }

    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
