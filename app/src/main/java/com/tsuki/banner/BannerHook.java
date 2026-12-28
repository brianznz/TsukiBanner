package com.tsuki.banner;

import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class BannerHook implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!Config.TARGET_PACKAGE.equals(lpparam.packageName)) return;
        Class<?> controller = XposedHelpers.findClassIfExists(
                "com.transsion.settings.deviceinfo.aboutphone.OsVersionController", lpparam.classLoader);
        if (controller == null) {
            XposedBridge.log("TsukiBanner: OsVersionController tidak ditemukan");
            return;
        }
        XposedBridge.hookAllMethods(controller, "displayPreference", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                ImageView bg = (ImageView) XposedHelpers.getObjectField(param.thisObject, "mCardBackground");
                if (bg != null) apply(bg);
            }
        });
        XposedBridge.log("TsukiBanner: hook aktif");
    }

    private static void apply(ImageView bg) {
        boolean night = (bg.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        File file = new File(night && new File(Config.DARK).canRead() ? Config.DARK : Config.LIGHT);
        if (!file.canRead()) return;
        try {
            Drawable d = Images.load(file);
            bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
            bg.setImageDrawable(d);
            bg.post(() -> applyHeight(bg, d));
            XposedBridge.log("TsukiBanner: banner diganti");
        } catch (Exception e) {
            XposedBridge.log(e);
        }
    }

    private static void applyHeight(ImageView bg, Drawable d) {
        int mode = Config.HEIGHT_DEFAULT;
        int dp = 220;
        try (BufferedReader r = new BufferedReader(new FileReader(Config.CONF))) {
            String[] parts = r.readLine().split(" ");
            mode = Integer.parseInt(parts[0]);
            dp = Integer.parseInt(parts[1]);
        } catch (Exception ignored) {
        }
        int height;
        if (mode == Config.HEIGHT_MANUAL) {
            height = Math.round(dp * bg.getResources().getDisplayMetrics().density);
        } else if (mode == Config.HEIGHT_AUTO && d.getIntrinsicWidth() > 0) {
            height = bg.getWidth() * d.getIntrinsicHeight() / d.getIntrinsicWidth();
        } else {
            return;
        }
        setHeight(bg, height);
        if (bg.getParent() instanceof View) {
            View parent = (View) bg.getParent();
            if (parent.getLayoutParams().height > 0) setHeight(parent, height);
        }
    }

    private static void setHeight(View v, int height) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        lp.height = height;
        v.setLayoutParams(lp);
    }
}
