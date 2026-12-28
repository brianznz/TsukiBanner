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
    private static final String TAG = "TsukiBanner: ";
    private static final String FRAGMENT = "com.transsion.settings.deviceinfo.aboutphone.MyDeviceInfoFragment";
    private static final String CONTROLLER = "com.transsion.settings.deviceinfo.aboutphone.OsVersionController";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
        if (!Config.TARGET_PACKAGE.equals(lp.packageName)) return;

        try {
            XposedBridge.hookAllMethods(LayoutInflater.class, "inflate", new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Object result = p.getResult();
                    if (result instanceof View) scanAndSchedule((View) result);
                }
            });
        } catch (Throwable t) { log("inflate hook failed: " + t); }

        hookFragment(lp);
        hookController(lp);
        log("hooks registered for " + lp.packageName);
    }

    private static void hookFragment(XC_LoadPackage.LoadPackageParam lp) {
        Class<?> c = XposedHelpers.findClassIfExists(FRAGMENT, lp.classLoader);
        if (c == null) { log("fragment class not found: " + FRAGMENT); return; }
        for (String method : new String[]{"onViewCreated", "onResume"}) {
            try {
                XposedBridge.hookAllMethods(c, method, new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        View root = null;
                        if ("onViewCreated".equals(method) && p.args.length > 0 && p.args[0] instanceof View) {
                            root = (View) p.args[0];
                        } else {
                            try { Object v = XposedHelpers.callMethod(p.thisObject, "getView"); if (v instanceof View) root = (View) v; }
                            catch (Throwable ignored) { }
                        }
                        if (root != null) scanAndSchedule(root);
                    }
                });
                log("hooked fragment method " + method);
            } catch (Throwable t) { log("cannot hook fragment " + method + ": " + t); }
        }
    }

    private static void hookController(XC_LoadPackage.LoadPackageParam lp) {
        Class<?> c = XposedHelpers.findClassIfExists(CONTROLLER, lp.classLoader);
        if (c == null) { log("controller class not found: " + CONTROLLER); return; }
        try {
            XposedBridge.hookAllMethods(c, "displayPreference", new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    ImageView image = findImageField(p.thisObject);
                    if (image != null) schedule(image);
                    else log("controller ran, but no ImageView field found");
                }
            });
            log("controller hook registered");
        } catch (Throwable t) { log("controller hook failed: " + t); }
    }

    private static ImageView findImageField(Object instance) {
        for (Class<?> c = instance.getClass(); c != null; c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                try {
                    if (!ImageView.class.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    Object value = f.get(instance);
                    if (value instanceof ImageView) return (ImageView) value;
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    private static void scanAndSchedule(View root) {
        if (root instanceof ImageView && looksLikeBanner((ImageView) root)) schedule((ImageView) root);
        if (!(root instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) root;
        for (int i = 0; i < group.getChildCount(); i++) scanAndSchedule(group.getChildAt(i));
    }

    private static boolean looksLikeBanner(ImageView view) {
        try {
            int id = view.getId();
            if (id == View.NO_ID) return false;
            String name = view.getResources().getResourceEntryName(id).toLowerCase();
            return name.contains("os_version") || name.contains("tran_bg") || name.contains("banner") || name.contains("version_bg");
        } catch (Throwable ignored) { return false; }
    }

    private static void schedule(ImageView image) {
        if (image == null) return;
        apply(image);
        image.postDelayed(() -> apply(image), 350);
        image.postDelayed(() -> apply(image), 1000);
    }

    private static void apply(ImageView image) {
        try {
            Context context = image.getContext();
            boolean night = (image.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            Drawable drawable = night ? fetch(context, "dark") : null;
            if (drawable == null) drawable = fetch(context, "light");
            if (drawable == null) return;
            image.setVisibility(View.VISIBLE);
            image.setAlpha(1f);
            image.setImageAlpha(255);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setImageDrawable(drawable);
            applyHeight(image, drawable);
            log("custom banner applied to " + image.getClass().getName());
        } catch (Throwable t) { log("apply failed: " + t); }
    }

    private static Drawable fetch(Context context, String name) {
        File cache = new File(context.getCacheDir(), "tsuki_" + name);
        try (InputStream in = context.getContentResolver().openInputStream(Uri.parse(Config.PROVIDER + "/" + name));
             OutputStream out = new FileOutputStream(cache)) {
            if (in == null) return null;
            byte[] buffer = new byte[8192]; int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
        } catch (Throwable t) { log(name + " image read failed: " + t); return null; }
        try { return Images.load(cache); }
        catch (Throwable t) { log(name + " decode failed: " + t); return null; }
    }

    private static void applyHeight(ImageView image, Drawable drawable) {
        int mode = Config.HEIGHT_DEFAULT, dp = 220;
        try {
            Bundle b = image.getContext().getContentResolver().call(Uri.parse(Config.PROVIDER), "get", null, null);
            if (b != null) { mode = b.getInt("mode", Config.HEIGHT_DEFAULT); dp = b.getInt("dp", 220); }
        } catch (Throwable t) { log("height config read failed: " + t); }
        int height = -1;
        if (mode == Config.HEIGHT_MANUAL) height = Math.round(dp * image.getResources().getDisplayMetrics().density);
        else if (mode == Config.HEIGHT_AUTO && drawable.getIntrinsicWidth() > 0 && image.getWidth() > 0)
            height = Math.round(image.getWidth() * (drawable.getIntrinsicHeight() / (float) drawable.getIntrinsicWidth()));
        if (height <= 0) return;
        setHeight(image, height);
        if (image.getParent() instanceof View) setHeight((View) image.getParent(), height);
    }

    private static void setHeight(View view, int height) {
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp != null && lp.height != height) { lp.height = height; view.setLayoutParams(lp); }
    }

    private static void log(String message) { XposedBridge.log(TAG + message); }
}
