package com.tsuki.banner;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/** Ikon garis bergaya Material yang digambar langsung dengan Canvas (viewport 24x24). */
final class Icon extends Drawable {
    private final String kind;
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);

    Icon(String kind, int color) {
        this.kind = kind;
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(2f);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        fill.setStyle(Paint.Style.FILL);
        text.setStyle(Paint.Style.FILL);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        applyColor(color);
    }

    void applyColor(int color) {
        stroke.setColor(color);
        fill.setColor(color);
        text.setColor(color);
        invalidateSelf();
    }

    @Override public void draw(Canvas c) {
        float s = Math.min(getBounds().width(), getBounds().height()) / 24f;
        if (s <= 0f) return;
        c.save();
        c.translate(getBounds().left, getBounds().top);
        c.scale(s, s);
        switch (kind) {
            case "home":
                c.drawPath(poly(false, 3, 11, 12, 4, 21, 11), stroke);
                c.drawPath(poly(false, 5, 10, 5, 20, 10, 20, 10, 14, 14, 14, 14, 20, 19, 20, 19, 10), stroke);
                break;
            case "grid":
                c.drawRoundRect(new RectF(4, 4, 10, 10), 1.5f, 1.5f, stroke);
                c.drawRoundRect(new RectF(14, 4, 20, 10), 1.5f, 1.5f, stroke);
                c.drawRoundRect(new RectF(4, 14, 10, 20), 1.5f, 1.5f, stroke);
                c.drawRoundRect(new RectF(14, 14, 20, 20), 1.5f, 1.5f, stroke);
                break;
            case "sparkle": {
                Path p = new Path();
                p.moveTo(12, 3);
                p.quadTo(13, 11, 21, 12);
                p.quadTo(13, 13, 12, 21);
                p.quadTo(11, 13, 3, 12);
                p.quadTo(11, 11, 12, 3);
                c.drawPath(p, stroke);
                break;
            }
            case "bars":
                c.drawLine(6, 20, 6, 12, stroke);
                c.drawLine(12, 20, 12, 6, stroke);
                c.drawLine(18, 20, 18, 14, stroke);
                break;
            case "info":
                c.drawCircle(12, 12, 9, stroke);
                c.drawLine(12, 11, 12, 17, stroke);
                c.drawCircle(12, 7.5f, 1.3f, fill);
                break;
            case "moon": {
                Path outer = new Path();
                outer.addCircle(12, 12, 9, Path.Direction.CW);
                Path inner = new Path();
                inner.addCircle(17, 7, 7, Path.Direction.CW);
                Path crescent = new Path();
                crescent.op(outer, inner, Path.Op.DIFFERENCE);
                c.drawPath(crescent, fill);
                break;
            }
            case "image":
                c.drawRoundRect(new RectF(3, 4, 21, 20), 2f, 2f, stroke);
                c.drawCircle(9, 9, 1.8f, fill);
                c.drawPath(poly(false, 3, 17, 9, 11, 13, 15, 16, 12, 21, 17), stroke);
                break;
            case "text":
                c.drawLine(5, 6, 19, 6, stroke);
                c.drawLine(12, 6, 12, 19, stroke);
                break;
            case "palette":
                c.drawCircle(12, 12, 9, stroke);
                c.drawCircle(8, 10, 1.4f, fill);
                c.drawCircle(12, 7.5f, 1.4f, fill);
                c.drawCircle(16, 10, 1.4f, fill);
                c.drawCircle(8.5f, 15, 1.4f, fill);
                break;
            case "font":
                text.setTextSize(11f);
                c.drawText("Aa", 12, 16, text);
                break;
            case "eyeOff": {
                Path eye = new Path();
                eye.moveTo(2, 12);
                eye.quadTo(12, 4, 22, 12);
                eye.quadTo(12, 20, 2, 12);
                c.drawPath(eye, stroke);
                c.drawCircle(12, 12, 3, stroke);
                c.drawLine(3, 3, 21, 21, stroke);
                break;
            }
            case "bellOff": {
                Path bell = new Path();
                bell.moveTo(6, 16);
                bell.lineTo(6, 11);
                bell.quadTo(6, 5, 12, 5);
                bell.quadTo(18, 5, 18, 11);
                bell.lineTo(18, 16);
                bell.lineTo(20, 18);
                bell.lineTo(4, 18);
                bell.close();
                c.drawPath(bell, stroke);
                c.drawLine(10, 21, 14, 21, stroke);
                c.drawLine(3, 3, 21, 21, stroke);
                break;
            }
            case "gear":
                spokes(c, 8.5f, 10.5f, 3f);
                c.drawCircle(12, 12, 6.5f, stroke);
                c.drawCircle(12, 12, 2.5f, stroke);
                break;
            case "sun":
                spokes(c, 6.8f, 9.4f, 2f);
                c.drawCircle(12, 12, 4, stroke);
                break;
            case "help":
                c.drawCircle(12, 12, 9, stroke);
                text.setTextSize(13f);
                c.drawText("?", 12, 16.8f, text);
                break;
            case "crop":
                c.drawPath(poly(false, 4, 9, 4, 4, 9, 4), stroke);
                c.drawPath(poly(false, 15, 4, 20, 4, 20, 9), stroke);
                c.drawPath(poly(false, 20, 15, 20, 20, 15, 20), stroke);
                c.drawPath(poly(false, 9, 20, 4, 20, 4, 15), stroke);
                break;
            case "expand":
                c.drawPath(poly(false, 15, 4, 20, 4, 20, 9), stroke);
                c.drawPath(poly(false, 9, 20, 4, 20, 4, 15), stroke);
                c.drawLine(20, 4, 14, 10, stroke);
                c.drawLine(4, 20, 10, 14, stroke);
                break;
            case "drop": {
                Path d = new Path();
                d.moveTo(12, 3);
                d.quadTo(19, 11, 19, 15);
                d.quadTo(19, 20, 12, 20);
                d.quadTo(5, 20, 5, 15);
                d.quadTo(5, 11, 12, 3);
                d.close();
                c.drawPath(d, stroke);
                break;
            }
            case "swap":
                c.drawLine(4, 8, 18, 8, stroke);
                c.drawPath(poly(false, 14, 4, 18, 8, 14, 12), stroke);
                c.drawLine(20, 16, 6, 16, stroke);
                c.drawPath(poly(false, 10, 12, 6, 16, 10, 20), stroke);
                break;
            case "reset":
                c.drawArc(new RectF(4, 4, 20, 20), -90, 300, false, stroke);
                c.drawPath(poly(false, 8, 4, 12, 4, 12, 8), stroke);
                break;
            case "chevron":
                c.drawPath(poly(false, 9, 6, 15, 12, 9, 18), stroke);
                break;
            case "back":
                c.drawPath(poly(false, 15, 6, 9, 12, 15, 18), stroke);
                break;
            case "plus":
                c.drawLine(12, 5, 12, 19, stroke);
                c.drawLine(5, 12, 19, 12, stroke);
                break;
            case "check":
                c.drawPath(poly(false, 5, 12, 10, 17, 19, 7), stroke);
                break;
            case "code":
                c.drawPath(poly(false, 8, 7, 3, 12, 8, 17), stroke);
                c.drawPath(poly(false, 16, 7, 21, 12, 16, 17), stroke);
                c.drawLine(14, 4, 10, 20, stroke);
                break;
            case "send":
                c.drawPath(poly(true, 3, 11, 21, 3, 13, 21, 11, 13), stroke);
                break;
            case "bug":
                c.drawCircle(12, 13, 6, stroke);
                c.drawCircle(12, 6.5f, 2.5f, stroke);
                c.drawPath(poly(false, 6, 11, 3, 9), stroke);
                c.drawPath(poly(false, 18, 11, 21, 9), stroke);
                c.drawPath(poly(false, 6, 16, 3, 18), stroke);
                c.drawPath(poly(false, 18, 16, 21, 18), stroke);
                break;
            case "radio_on":
                c.drawCircle(12, 12, 8.5f, stroke);
                c.drawCircle(12, 12, 4.5f, fill);
                break;
            case "radio_off":
                c.drawCircle(12, 12, 8.5f, stroke);
                break;
            default:
                break;
        }
        c.restore();
    }

    private static Path poly(boolean closed, float... p) {
        Path path = new Path();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i + 1 < p.length; i += 2) path.lineTo(p[i], p[i + 1]);
        if (closed) path.close();
        return path;
    }

    /** Garis-garis radial (roda gigi / sinar matahari). */
    private void spokes(Canvas c, float r1, float r2, float w) {
        float old = stroke.getStrokeWidth();
        stroke.setStrokeWidth(w);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
            c.drawLine(12 + cos * r1, 12 + sin * r1, 12 + cos * r2, 12 + sin * r2, stroke);
        }
        stroke.setStrokeWidth(old);
    }

    @Override public void setAlpha(int alpha) {
        stroke.setAlpha(alpha);
        fill.setAlpha(alpha);
        text.setAlpha(alpha);
    }

    @Override public void setColorFilter(ColorFilter cf) {
        stroke.setColorFilter(cf);
        fill.setColorFilter(cf);
        text.setColorFilter(cf);
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
