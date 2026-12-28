package com.tsuki.banner;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;

import java.io.File;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class BannerHook implements IXposedHookLoadPackage {

    private static final String CONTROLLER =
            "com.transsion.settings.deviceinfo.aboutphone.OsVersionController";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!Config.TARGET_PACKAGE.equals(lpparam.packageName)) return;

        Class<?> controller = XposedHelpers.findClassIfExists(CONTROLLER, lpparam.classLoader);
        if (controller == null) {
            XposedBridge.log("TsukiBanner: OsVersionController tidak ditemukan");
            return;
        }

        XposedBridge.hookAllMethods(controller, "displayPreference", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                ImageView background = (ImageView) XposedHelpers.getObjectField(
                        param.thisObject, "mCardBackground");
                if (background == null) {
                    XposedBridge.log("TsukiBanner: mCardBackground null");
                    return;
                }
                Bitmap bitmap = loadBanner();
                if (bitmap == null) return;
                background.setScaleType(ImageView.ScaleType.CENTER_CROP);
                background.setImageBitmap(bitmap);
                XposedBridge.log("TsukiBanner: banner diganti");
            }
        });
        XposedBridge.log("TsukiBanner: hook aktif");
    }

    // Gambar besar diperkecil supaya Settings tidak crash
    private static Bitmap loadBanner() {
        if (!new File(Config.BANNER_FILE).canRead()) {
            XposedBridge.log("TsukiBanner: file banner belum ada / tidak terbaca");
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(Config.BANNER_FILE, options);
        int sample = 1;
        while (Math.max(options.outWidth, options.outHeight) / sample > 2048) {
            sample *= 2;
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = sample;
        return BitmapFactory.decodeFile(Config.BANNER_FILE, options);
    }
}
