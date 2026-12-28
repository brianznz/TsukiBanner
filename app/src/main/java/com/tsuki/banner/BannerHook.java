package com.tsuki.banner;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class BannerHook implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!Config.TARGET_PACKAGE.equals(lpparam.packageName)) return;
        // Cara 1: tangkap layout saat dibuat, cari view lewat nama ID
        XposedBridge.hookAllMethods(LayoutInflater.class, "inflate", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (!(param.getResult() instanceof View)) return;
                View root = (View) param.getResult();
                int id = root.getResources().getIdentifier("os_version_bg", "id", Config.TARGET_PACKAGE);
                View bg = id == 0 ? null : root.findViewById(id);
                if (bg instanceof ImageView) schedule((ImageView) bg);
            }
        });
        // Cara 2: setelah controller XOS 17 memasang gambar bawaannya
        Class<?> controller = XposedHelpers.findClassIfExists(
                "com.transsion.settings.deviceinfo.aboutphone.OsVersionController", lpparam.classLoader);
        if (controller != null) {
            XposedBridge.hookAllMethods(controller, "displayPreference", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    ImageView bg = (ImageView) XposedHelpers.getObjectField(param.thisObject, "mCardBackground");
                    if (bg != null) schedule(bg);
                }
            });
        }
        XposedBridge.log("TsukiBanner: hook aktif, controller=" + (controller != null));
    }

    // Dipasang sekarang dan diulang, supaya tidak tertimpa gambar bawaan
    private static void schedule(ImageView bg) {
        apply(bg);
        bg.postDelayed(() -> {
            apply(bg);
            if (bg.getParent() instanceof View) dump((View) bg.getParent(), 0);
        }, 600);
    }

    private static void apply(ImageView bg) {
        Context context = bg.getContext();
        boolean night = (bg.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        Drawable d = night ? fetch(context, "dark") : null;
        if (d == null) d = fetch(context, "light");
        if (d == null) return;
        bg.setVisibility(View.VISIBLE);
        bg.setAlpha(1f);
        bg.setImageAlpha(255);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bg.setImageDrawable(d);
        applyHeight(bg, d);
        XposedBridge.log("TsukiBanner: banner diganti");
    }

    private static Drawable fetch(Context context, String name) {
        File cache = new File(context.getCacheDir(), "tsuki_" + name);
        try (InputStream in = context.getContentResolver().openInputStream(Uri.parse(Config.PROVIDER + "/" + name));
             OutputStream out = new FileOutputStream(cache)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        } catch (Exception e) {
            XposedBridge.log("TsukiBanner: " + name + " tidak diambil: " + e);
            return null;
        }
        try {
            return Images.load(cache);
        } catch (Exception e) {
            XposedBridge.log(e);
            return null;
        }
    }

    private static void applyHeight(ImageView bg, Drawable d) {
        int mode = Config.HEIGHT_DEFAULT;
        int dp = 220;
        try {
            Bundle b = bg.getContext().getContentResolver().call(Uri.parse(Config.PROVIDER), "get", null, null);
            mode = b.getInt("mode");
            dp = b.getInt("dp");
        } catch (Exception e) {
            XposedBridge.log("TsukiBanner: konfigurasi tidak terbaca: " + e);
        }
        int height;
        if (mode == Config.HEIGHT_MANUAL) {
            height = Math.round(dp * bg.getResources().getDisplayMetrics().density);
        } else if (mode == Config.HEIGHT_AUTO && d.getIntrinsicWidth() > 0 && bg.getWidth() > 0) {
            height = bg.getWidth() * d.getIntrinsicHeight() / d.getIntrinsicWidth();
        } else {
            return;
        }
        setHeight(bg, height);
        if (bg.getParent() instanceof View) {
            View parent = (View) bg.getParent();
            if (parent.getLayoutParams() != null && parent.getLayoutParams().height > 0) setHeight(parent, height);
        }
    }

    private static void setHeight(View v, int height) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp == null || lp.height == height) return;
        lp.height = height;
        v.setLayoutParams(lp);
    }

    // Susunan kartu dicatat ke log untuk diagnosa
    private static void dump(View v, int depth) {
        String id = "-";
        try {
            if (v.getId() != View.NO_ID) id = v.getResources().getResourceEntryName(v.getId());
        } catch (Exception ignored) {
        }
        XposedBridge.log("TsukiBanner: tree " + depth + " " + v.getClass().getName() + " " + id
                + " " + v.getWidth() + "x" + v.getHeight() + " vis=" + v.getVisibility());
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) dump(g.getChildAt(i), depth + 1);
        }
    }
}
