package com.tsuki.banner;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {

    private static final int BG = 0xFF0B0E11, CARD = 0xFF171B1F, CHIP = 0xFF2C3A47;
    private static final int TEXT = 0xFFE6E9ED, SUB = 0xFF8D949C, ACCENT = 0xFFA9C8E8;

    private SharedPreferences prefs;
    private FrameLayout preview;
    private ImageView previewImage;
    private TextView status;
    private SeekBar seek;
    private final TextView[] modes = new TextView[3];
    private View bannerPage, infoPage;

    private final ActivityResultLauncher<String> pickLight = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> { if (uri != null) save(uri, "light"); });
    private final ActivityResultLauncher<String> pickDark = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> { if (uri != null) save(uri, "dark"); });

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("banner", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        LinearLayout root = column();
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18), dp(20), dp(18), dp(12));
        header.addView(text("TsukiBanner", 28, TEXT, true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView reload = circle("\u21bb");
        reload.setOnClickListener(v -> apply());
        header.addView(reload);
        root.addView(header);

        LinearLayout page = column();
        page.setPadding(dp(14), 0, dp(14), dp(16));

        preview = new FrameLayout(this);
        GradientDrawable shade = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF0A9BFF, 0xFF7BE0A0});
        shade.setCornerRadius(dp(16));
        preview.setBackground(shade);
        preview.setClipToOutline(true);
        previewImage = new ImageView(this);
        previewImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        preview.addView(previewImage, -1, -1);
        TextView logo = text("XOS", 48, Color.WHITE, true);
        logo.setShadowLayer(8, 0, 2, 0x88000000);
        preview.addView(logo, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        page.addView(preview, new LinearLayout.LayoutParams(-1, dp(220)));

        section(page, "Image");
        row(page, "+", "Choose image", "Photo, GIF, or WebP", v -> pickLight.launch("image/*"));
        row(page, "\u2715", "Use default image", "Remove your picture", v -> {
            file("light").delete();
            file("dark").delete();
            apply();
        });
        section(page, "Dark mode image");
        row(page, "+", "Choose dark image", "Used when the system is dark", v -> pickDark.launch("image/*"));

        section(page, "Size and crop");
        LinearLayout height = card(page);
        height.addView(text("Banner height", 17, TEXT, false));
        height.addView(text("Auto follows the image ratio", 14, SUB, false));
        LinearLayout buttons = new LinearLayout(this);
        buttons.setPadding(0, dp(12), 0, 0);
        String[] names = {"Auto", "Default", "Manual"};
        for (int i = 0; i < 3; i++) {
            final int mode = i;
            modes[i] = text(names[i], 15, TEXT, false);
            modes[i].setGravity(Gravity.CENTER);
            modes[i].setOnClickListener(v -> {
                prefs.edit().putInt("mode", mode).apply();
                apply();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1);
            lp.setMargins(dp(2), 0, dp(2), 0);
            buttons.addView(modes[i], lp);
        }
        height.addView(buttons);
        seek = new SeekBar(this);
        seek.setMax(280);
        seek.setProgress(prefs.getInt("dp", 220) - 120);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                if (user) {
                    prefs.edit().putInt("dp", p + 120).apply();
                    refresh();
                }
            }

            public void onStartTrackingTouch(SeekBar s) {
            }

            public void onStopTrackingTouch(SeekBar s) {
                apply();
            }
        });
        height.addView(seek);

        status = text("", 14, SUB, false);
        status.setPadding(dp(8), dp(12), dp(8), 0);
        page.addView(status);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        bannerPage = scroll;

        TextView info = text("TsukiBanner 2.0\n\nModul LSPosed untuk banner About phone.\n"
                + "Scope: com.android.settings\nButuh akses root.", 16, TEXT, false);
        info.setPadding(dp(22), dp(16), dp(22), 0);
        infoPage = info;
        infoPage.setVisibility(View.GONE);

        root.addView(bannerPage, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(infoPage, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setBackground(round(CARD, 30));
        nav.setPadding(dp(8), dp(8), dp(8), dp(8));
        TextView home = text("\u2302  Banner", 16, TEXT, true);
        TextView about = text("\u24d8  Info", 16, TEXT, true);
        for (TextView tab : new TextView[]{home, about}) {
            tab.setGravity(Gravity.CENTER);
            tab.setOnClickListener(v -> {
                boolean first = v == home;
                bannerPage.setVisibility(first ? View.VISIBLE : View.GONE);
                infoPage.setVisibility(first ? View.GONE : View.VISIBLE);
                home.setBackground(first ? round(CHIP, 24) : null);
                about.setBackground(first ? null : round(CHIP, 24));
            });
            nav.addView(tab, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        home.setBackground(round(CHIP, 24));
        LinearLayout.LayoutParams navLp = new LinearLayout.LayoutParams(-1, -2);
        navLp.setMargins(dp(12), dp(6), dp(12), dp(10));
        root.addView(nav, navLp);

        setContentView(root);
        preview.post(this::refresh);
    }

    private File file(String name) {
        return new File(getFilesDir(), name);
    }

    private void refresh() {
        boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        File f = night && file("dark").exists() ? file("dark") : file("light");
        Drawable d = null;
        try {
            if (f.exists()) d = Images.load(f);
        } catch (Exception e) {
            status.setText("Gambar tidak bisa dibuka: " + e.getMessage());
        }
        previewImage.setImageDrawable(d);
        int mode = prefs.getInt("mode", Config.HEIGHT_DEFAULT);
        int h = dp(220);
        if (mode == Config.HEIGHT_MANUAL) h = dp(prefs.getInt("dp", 220));
        if (mode == Config.HEIGHT_AUTO && d != null && d.getIntrinsicWidth() > 0) {
            h = preview.getWidth() * d.getIntrinsicHeight() / d.getIntrinsicWidth();
        }
        preview.getLayoutParams().height = h;
        preview.requestLayout();
        for (int i = 0; i < 3; i++) {
            modes[i].setBackground(round(i == mode ? ACCENT : CHIP, i == mode ? 22 : 8));
            modes[i].setTextColor(i == mode ? BG : TEXT);
        }
        seek.setVisibility(mode == Config.HEIGHT_MANUAL ? View.VISIBLE : View.GONE);
    }

    private void save(Uri uri, String name) {
        try {
            File tmp = file(name + ".tmp");
            try (InputStream in = getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            }
            Images.load(tmp);
            if (!tmp.renameTo(file(name))) throw new IllegalStateException("gagal menyimpan");
            apply();
        } catch (Exception e) {
            status.setText("Error: " + e.getMessage());
        }
    }

    // Pratinjau diperbarui, lalu semua pengaturan disalin ke folder data Settings
    private void apply() {
        refresh();
        status.setText("Menerapkan...");
        int mode = prefs.getInt("mode", Config.HEIGHT_DEFAULT);
        int height = prefs.getInt("dp", 220);
        new Thread(() -> {
            String result;
            try {
                try (FileWriter w = new FileWriter(file("conf"))) {
                    w.write(mode + " " + height + "\n");
                }
                StringBuilder cmd = new StringBuilder("rm -f " + Config.LIGHT + " " + Config.DARK + " " + Config.CONF);
                String[][] copies = {{"light", Config.LIGHT}, {"dark", Config.DARK}, {"conf", Config.CONF}};
                for (String[] c : copies) {
                    if (!file(c[0]).exists()) continue;
                    cmd.append(" && cp ").append(file(c[0]).getAbsolutePath()).append(' ').append(c[1])
                            .append(" && chown 1000:1000 ").append(c[1])
                            .append(" && chmod 600 ").append(c[1]);
                }
                String full = "nsenter -t 1 -m -- sh -c '" + cmd + "' && am force-stop " + Config.TARGET_PACKAGE;
                Process p = new ProcessBuilder("su", "-c", full).redirectErrorStream(true).start();
                StringBuilder output = new StringBuilder();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                    String line;
                    while ((line = r.readLine()) != null) output.append(line).append('\n');
                }
                int code = p.waitFor();
                result = code == 0 ? "Diterapkan. Buka ulang About phone." : "Gagal (kode " + code + "):\n" + output;
            } catch (Exception e) {
                result = "Error: " + e.getMessage();
            }
            String message = result;
            runOnUiThread(() -> status.setText(message));
        }).start();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private TextView circle(String s) {
        TextView t = text(s, 22, TEXT, false);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(CHIP, 24));
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        return t;
    }

    private void section(LinearLayout parent, String title) {
        TextView t = text(title, 15, ACCENT, true);
        t.setPadding(dp(8), dp(18), 0, dp(10));
        parent.addView(t);
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout c = column();
        c.setBackground(round(CARD, 22));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(3);
        parent.addView(c, lp);
        return c;
    }

    private void row(LinearLayout parent, String icon, String title, String sub, View.OnClickListener click) {
        LinearLayout c = card(parent);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.addView(circle(icon));
        LinearLayout texts = column();
        texts.setPadding(dp(14), 0, 0, 0);
        texts.addView(text(title, 17, TEXT, false));
        texts.addView(text(sub, 14, SUB, false));
        c.addView(texts);
        c.setOnClickListener(click);
    }
}
