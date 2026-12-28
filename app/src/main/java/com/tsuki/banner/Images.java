package com.tsuki.banner;

import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.util.Size;

import java.io.File;
import java.io.IOException;

final class Images {
    // Foto, GIF, dan WebP (termasuk animasi), diperkecil maksimal 2048 px
    static Drawable load(File file) throws IOException {
        Drawable d = ImageDecoder.decodeDrawable(ImageDecoder.createSource(file), (decoder, info, src) -> {
            Size s = info.getSize();
            int max = Math.max(s.getWidth(), s.getHeight());
            if (max > 2048) {
                decoder.setTargetSize(s.getWidth() * 2048 / max, s.getHeight() * 2048 / max);
            }
        });
        if (d instanceof AnimatedImageDrawable) ((AnimatedImageDrawable) d).start();
        return d;
    }
}
