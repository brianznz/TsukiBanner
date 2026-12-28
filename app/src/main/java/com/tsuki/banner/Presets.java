package com.tsuki.banner;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

/** Wallpaper bawaan yang digambar dari kode, jadi tidak butuh file gambar tambahan. */
final class Presets {
    static final int COUNT = 6;

    private Presets() {}

    static Bitmap make(int index, int w, int h) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        switch (index) {
            case 0: // biru gelombang
                background(c, p, w, h, 0xFF071A36, 0xFF03060D);
                band(c, p, w, h, 0.52f, 0.14f, 1.2f, 0.4f, 0xCC2F7BE0);
                band(c, p, w, h, 0.66f, 0.10f, 2.0f, 1.0f, 0xAA5AA8F0);
                band(c, p, w, h, 0.80f, 0.07f, 2.6f, 2.0f, 0x7790D0FF);
                break;
            case 1: // hitam dengan lengkung perak
                background(c, p, w, h, 0xFF151A22, 0xFF000000);
                band(c, p, w, h, 0.58f, 0.20f, 1.0f, 0.0f, 0xFF3A414C);
                band(c, p, w, h, 0.64f, 0.16f, 1.0f, 0.2f, 0xFF9AA4B2);
                break;
            case 2: // langit siang
                background(c, p, w, h, 0xFF4E9BE6, 0xFFD6ECFF);
                cloud(c, p, w * 0.25f, h * 0.55f, h * 0.18f);
                cloud(c, p, w * 0.7f, h * 0.35f, h * 0.22f);
                break;
            case 3: // senja ungu
                background(c, p, w, h, 0xFF1A1236, 0xFF6A3A74);
                p.setColor(0xFFF2B59A);
                c.drawCircle(w * 0.5f, h * 0.78f, h * 0.2f, p);
                band(c, p, w, h, 0.78f, 0.22f, 0.8f, 0.0f, 0xFF120B24);
                break;
            case 4: // awan malam
                background(c, p, w, h, 0xFF2A1F4D, 0xFF8A4F8E);
                cloud(c, p, w * 0.3f, h * 0.6f, h * 0.2f);
                cloud(c, p, w * 0.75f, h * 0.7f, h * 0.16f);
                break;
            default: // gunung malam
                background(c, p, w, h, 0xFF0C1624, 0xFF2A4059);
                mountain(c, p, w, h, 0xFF0B1019);
                break;
        }
        return bmp;
    }

    private static void background(Canvas c, Paint p, int w, int h, int top, int bottom) {
        p.setShader(new LinearGradient(0, 0, 0, h, top, bottom, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
    }

    private static void band(Canvas c, Paint p, int w, int h, float base, float amp, float freq, float phase, int color) {
        Path path = new Path();
        path.moveTo(0, h);
        for (int x = 0; x <= w; x += 6) {
            float y = (base + amp * (float) Math.sin(x * freq * 2 * Math.PI / w + phase * 2)) * h;
            path.lineTo(x, y);
        }
        path.lineTo(w, h);
        path.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(path, p);
    }

    private static void mountain(Canvas c, Paint p, int w, int h, int color) {
        Path path = new Path();
        path.moveTo(0, h);
        path.lineTo(0, 0.7f * h);
        path.lineTo(0.25f * w, 0.45f * h);
        path.lineTo(0.45f * w, 0.7f * h);
        path.lineTo(0.7f * w, 0.35f * h);
        path.lineTo(w, 0.65f * h);
        path.lineTo(w, h);
        path.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(path, p);
    }

    private static void cloud(Canvas c, Paint p, float x, float y, float r) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xE6FFFFFF);
        c.drawCircle(x, y, r, p);
        c.drawCircle(x + r * 0.9f, y + r * 0.25f, r * 0.8f, p);
        c.drawCircle(x - r * 0.9f, y + r * 0.35f, r * 0.7f, p);
    }
}
