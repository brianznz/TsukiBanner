package com.tsuki.banner;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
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
    private static final String MARK = "tsuki";

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
        if (!Config.TARGET_PACKAGE.equals(lp.packageName)) return;
        try { XposedBridge.hookAllMethods(LayoutInflater.class, "inflate", new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) { if (p.getResult() instanceof View) scanAndSchedule((View) p.getResult()); }
        }); } catch (Throwable t) { log("inflate hook failed: " + t); }
        hookFragment(lp);
        hookController(lp);
        log("hooks registered for " + lp.packageName);
    }

    private static void hookFragment(XC_LoadPackage.LoadPackageParam lp) {
        Class<?> c = XposedHelpers.findClassIfExists(FRAGMENT, lp.classLoader);
        if (c == null) { log("fragment class not found"); return; }
        for (String method : new String[]{"onViewCreated", "onResume"}) try {
            XposedBridge.hookAllMethods(c, method, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    View root = null;
                    if ("onViewCreated".equals(method) && p.args.length > 0 && p.args[0] instanceof View) root = (View) p.args[0];
                    else try { Object v = XposedHelpers.callMethod(p.thisObject, "getView"); if (v instanceof View) root = (View) v; } catch (Throwable ignored) {}
                    if (root != null) scanAndSchedule(root);
                }
            });
        } catch (Throwable t) { log("fragment hook failed: " + t); }
    }

    private static void hookController(XC_LoadPackage.LoadPackageParam lp) {
        Class<?> c = XposedHelpers.findClassIfExists(CONTROLLER, lp.classLoader);
        if (c == null) return;
        try { XposedBridge.hookAllMethods(c, "displayPreference", new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) { ImageView image = findImageField(p.thisObject); if (image != null) schedule(image); }
        }); } catch (Throwable t) { log("controller hook failed: " + t); }
    }

    private static ImageView findImageField(Object o) {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) for (java.lang.reflect.Field f : c.getDeclaredFields()) try {
            if (ImageView.class.isAssignableFrom(f.getType())) { f.setAccessible(true); Object v = f.get(o); if (v instanceof ImageView) return (ImageView) v; }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void scanAndSchedule(View root) {
        if (root instanceof ImageView && looksLikeBanner((ImageView) root)) schedule((ImageView) root);
        if (root instanceof ViewGroup) { ViewGroup g = (ViewGroup) root; for (int i = 0; i < g.getChildCount(); i++) scanAndSchedule(g.getChildAt(i)); }
        applyTextTree(root);
    }

    private static boolean looksLikeBanner(ImageView v) {
        try {
            int id = v.getId();
            if (id == View.NO_ID) return false;
            String n = v.getResources().getResourceEntryName(id).toLowerCase();
            return n.contains("os_version") || n.contains("tran_bg") || n.contains("banner") || n.contains("version_bg");
        } catch (Throwable t) { return false; }
    }

    private static void schedule(ImageView image) {
        if (image == null) return;
        apply(image);
        image.postDelayed(() -> apply(image), 350);
        image.postDelayed(() -> apply(image), 1000);
        image.postDelayed(() -> applyTextTree((View) image.getRootView()), 400);
    }

    private static void apply(ImageView image) {
        try {
            Context c = image.getContext();
            boolean night = (image.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            Drawable d = night ? fetch(c, "dark") : null;
            if (d == null) d = fetch(c, "light");
            if (d == null) return;
            Bundle b = config(c);
            boolean fresh = !MARK.equals(image.getTag());
            image.setTag(MARK);
            image.setVisibility(View.VISIBLE);
            image.setImageAlpha(255);
            image.setImageDrawable(d);
            Style.place(image, d, b.getInt("pos", Config.POS_CENTER), b.getInt("scale", 100));
            Style.blur(image, b.getBoolean("blur", false));
            if (fresh) Style.enter(image, b.getInt("trans", Config.TRANS_FADE));
            applyHeight(image, d, b);
        } catch (Throwable t) { log("apply failed: " + t); }
    }

    private static Drawable fetch(Context c, String name) {
        File f = new File(c.getCacheDir(), "tsuki_" + name);
        try (InputStream in = c.getContentResolver().openInputStream(Uri.parse(Config.PROVIDER + "/" + name)); OutputStream out = new FileOutputStream(f)) {
            if (in == null) return null;
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) != -1) out.write(b, 0, n);
        } catch (Throwable t) { return null; }
        try { return Images.load(f); } catch (Throwable t) { return null; }
    }

    private static Bundle config(Context c) {
        try { return c.getContentResolver().call(Uri.parse(Config.PROVIDER), "get", null, null); }
        catch (Throwable t) { return new Bundle(); }
    }

    private static void applyTextTree(View root) {
        if (root == null) return;
        if (root instanceof TextView) applyText((TextView) root);
        if (root instanceof ViewGroup) { ViewGroup g = (ViewGroup) root; for (int i = 0; i < g.getChildCount(); i++) applyTextTree(g.getChildAt(i)); }
    }

    private static void applyText(TextView v) {
        try {
            Bundle b = config(v.getContext());
            if (b == null) return;
            String id = "";
            try { if (v.getId() != View.NO_ID) id = v.getResources().getResourceEntryName(v.getId()).toLowerCase(); } catch (Throwable ignored) {}
            String value = v.getText() == null ? "" : v.getText().toString();
            String low = value.toLowerCase();
            boolean versionId = id.contains("version") || id.contains("os_ver") || id.contains("build_number");
            boolean updateId = id.contains("update") || id.contains("upgrade");
            boolean updateText = low.contains("pembaruan") || low.contains("periksa pembaruan") || low.contains("new version") || low.contains("update available");
            boolean versionText = low.matches(".*\\b(v?\\d+(\\.\\d+){1,4})\\b.*");
            if (b.getBoolean("hide_update", false) && (updateId || updateText)) { v.setVisibility(View.GONE); return; }
            if (b.getBoolean("hide_version", false) && (versionId || versionText)) { v.setVisibility(View.GONE); return; }
            boolean titleTarget = id.contains("os_name") || id.contains("os_title") || id.contains("os_version_name") || low.equals("xos") || low.equals("hios") || low.equals("itel os");
            if (!titleTarget) return;
            String custom = b.getString("custom_title", "");
            if (!custom.isEmpty()) v.setText(custom);
            int color = b.getInt("text_color", 0);
            if (color != 0) v.setTextColor(color);
            Style.gradient(v, color != 0 ? color : Color.WHITE, b.getInt("grad_end", 0xFF83BDF2), b.getBoolean("grad", false));
            applyFont(v, b);
        } catch (Throwable t) { log("text apply failed: " + t); }
    }

    private static void applyFont(TextView v, Bundle b) {
        Typeface tf = null;
        if (b.getBoolean("use_font", false)) tf = loadFont(v.getContext());
        else {
            String sys = b.getString("font_sys", "");
            if (!sys.isEmpty()) tf = Typeface.create(sys, Typeface.NORMAL);
        }
        if (tf != null) v.setTypeface(tf);
    }

    private static Typeface loadFont(Context c) {
        File f = new File(c.getCacheDir(), "tsuki_font");
        try (InputStream in = c.getContentResolver().openInputStream(Uri.parse(Config.PROVIDER + "/font")); OutputStream out = new FileOutputStream(f)) {
            if (in == null) return null;
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) != -1) out.write(b, 0, n);
        } catch (Throwable t) { return null; }
        try { return Typeface.createFromFile(f); } catch (Throwable t) { return null; }
    }

    private static void applyHeight(ImageView image, Drawable d, Bundle b) {
        int mode = b.getInt("mode", Config.HEIGHT_DEFAULT), dp = b.getInt("dp", 220), h = -1;
        if (mode == Config.HEIGHT_MANUAL) h = Math.round(dp * image.getResources().getDisplayMetrics().density);
        else if (mode == Config.HEIGHT_AUTO && d.getIntrinsicWidth() > 0 && image.getWidth() > 0)
            h = Math.round(image.getWidth() * (d.getIntrinsicHeight() / (float) d.getIntrinsicWidth()));
        if (h > 0) {
            setHeight(image, h);
            if (image.getParent() instanceof View) setHeight((View) image.getParent(), h);
        }
    }

    private static void setHeight(View v, int h) {
        ViewGroup.LayoutParams p = v.getLayoutParams();
        if (p != null && p.height != h) { p.height = h; v.setLayoutParams(p); }
    }

    private static void log(String s) { XposedBridge.log(TAG + s); }
}
