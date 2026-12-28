package com.tsuki.banner;

import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

/** Efek tampilan banner, dipakai bersama oleh aplikasi (pratinjau) dan hook (Settings). */
final class Style {
    private Style() {}

    /** Atur posisi (atas / center / bawah) dan ukuran (persen) gambar di dalam ImageView. */
    static void place(ImageView image, Drawable d, int pos, int scalePct) {
        image.setScaleType(ImageView.ScaleType.MATRIX);
        final int[] tries = {0};
        image.post(new Runnable() {
            @Override public void run() {
                if (!image.isAttachedToWindow()) return;
                int vw = image.getWidth(), vh = image.getHeight();
                int dw = d.getIntrinsicWidth(), dh = d.getIntrinsicHeight();
                if (dw <= 0 || dh <= 0) return;
                if (vw <= 0 || vh <= 0) {
                    if (tries[0]++ < 25) image.postDelayed(this, 120);
                    return;
                }
                float s = Math.max(vw / (float) dw, vh / (float) dh) * scalePct / 100f;
                float tx = (vw - dw * s) / 2f;
                float ty;
                if (pos == Config.POS_TOP) ty = 0f;
                else if (pos == Config.POS_BOTTOM) ty = vh - dh * s;
                else ty = (vh - dh * s) / 2f;
                Matrix m = new Matrix();
                m.setScale(s, s);
                m.postTranslate(tx, ty);
                image.setImageMatrix(m);
            }
        });
    }

    /** Blur gambar. Hanya berjalan di Android 12 ke atas (RenderEffect). */
    static void blur(View v, boolean on) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        v.setRenderEffect(on ? RenderEffect.createBlurEffect(14f, 14f, Shader.TileMode.CLAMP) : null);
    }

    /** Teks gradien horizontal dari start ke end. */
    static void gradient(TextView v, int start, int end, boolean on) {
        Paint p = v.getPaint();
        if (!on) {
            if (p.getShader() != null) {
                p.setShader(null);
                v.invalidate();
            }
            return;
        }
        v.post(() -> {
            int w = v.getWidth();
            if (w <= 0) return;
            p.setShader(new LinearGradient(0, 0, w, 0, start, end, Shader.TileMode.CLAMP));
            v.invalidate();
        });
    }

    /** Animasi kemunculan banner: fade atau slide. */
    static void enter(ImageView image, int trans) {
        image.animate().cancel();
        if (trans == Config.TRANS_NONE) {
            image.setAlpha(1f);
            image.setTranslationX(0f);
            return;
        }
        image.setAlpha(0f);
        if (trans == Config.TRANS_SLIDE) image.setTranslationX(image.getWidth() * 0.15f);
        image.animate().alpha(1f).translationX(0f).setDuration(350).start();
    }
}
