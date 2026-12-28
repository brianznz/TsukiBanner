package com.tsuki.banner;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {
    // Palet warna dari screenshot
    private static final int BG = 0xFF0D1014, SURFACE = 0xFF191E24, SURFACE2 = 0xFF20262D, TRACK = 0xFF14181D;
    private static final int TEXT = 0xFFE8ECF1, MUTED = 0xFF9AA4AF, BLUE = 0xFF83BDF2, LINE = 0xFF303842;
    private static final int OFF = 0xFF3A424C, ON_BLUE = 0xFF0B1220, NAV = 0xFF171C22, ICON_BOX = 0xFF26384C;
    private static final int DEFAULT_GRAD_END = 0xFF83BDF2;

    private static final int PAGE_HOME = 0, PAGE_ADV = 1, PAGE_COLOR = 2, PAGE_FONT = 3, PAGE_ABOUT = 4, PAGE_IMAGE = 5;
    private static final int[] NAV_PAGES = {PAGE_HOME, PAGE_ADV, PAGE_FONT, PAGE_COLOR, PAGE_ABOUT};
    private static final String[] NAV_ICONS = {"home", "grid", "sparkle", "bars", "info"};
    private static final String[] MODE_NAMES = {"Otomatis", "Default", "Manual"};
    private static final String[] POS_NAMES = {"Atas", "Center", "Bawah"};
    private static final String[] TRANS_NAMES = {"Tidak Ada", "Fade", "Slide"};
    private static final String[] FONT_NAMES = {"Default", "Roboto", "SamsungOne", "MiSans", "Noto Sans", "Inter", "Product Sans"};
    private static final String[] FONT_MIME = {"font/ttf", "font/otf", "application/octet-stream"};
    private static final int[] RAINBOW = {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000};
    private static final int[] PALETTE = {
        0xFFFFFFFF, 0xFF9AA0A8, 0xFF5B616B, 0xFF3A3F47, 0xFF000000, 0xFFC8CDD4,
        0xFF1F6FEB, 0xFF3B9BF5, 0xFF1FC8F0, 0xFF19E3C0, 0xFF22C55E, 0xFF8BE23A,
        0xFFF5D21E, 0xFFFFC233, 0xFFF5822A, 0xFFEF4444, 0xFFF0588E, 0xFFA855F7
    };
    private static final String GITHUB_URL = "https://github.com/brianznz/TsukiBanner";
    private static final String ISSUE_URL = GITHUB_URL + "/issues";
    private static final String TELEGRAM_URL = "https://t.me/"; // ganti dengan link channel kamu
    private static final String FOOTER = "Dibuat dengan \u2764\ufe0f oleh znzproject";

    private interface IntCb { void on(int v); }

    private SharedPreferences prefs;
    private LinearLayout root, content, nav, dots;
    private ImageView previewImage;
    private TextView previewTitle, previewSubtitle, status, colorPreview, brightText;
    private EditText hexInput;
    private int currentPage = PAGE_HOME;
    private int colorTab, gradTarget, imageTab, pendPreset = -1;
    private int pendColor = Color.WHITE, gradEnd = DEFAULT_GRAD_END;
    private boolean gradOn;
    private String pendFont = "Default";

    private final ActivityResultLauncher<String[]> imagePicker =
        registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) copyImage(uri);
        });
    private final ActivityResultLauncher<String[]> fontPicker =
        registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) copyFont(uri);
        });

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("banner", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildShell();
        showPage(PAGE_HOME);
    }

    // ===== Kerangka: header, indikator halaman, konten, navigasi bawah =====

    private void buildShell() {
        root = column();
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(10), dp(16), dp(12));

        LinearLayout top = row();
        top.setPadding(dp(4), dp(6), dp(4), dp(8));
        FrameLayout logo = new FrameLayout(this);
        logo.setBackground(round(ICON_BOX, 14));
        logo.addView(iconView("moon", TEXT), new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
        top.addView(logo, sized(50, 50));

        LinearLayout brand = column();
        brand.setPadding(dp(12), 0, 0, 0);
        brand.addView(label("TsukiBanner", 21, TEXT, true));
        brand.addView(label("Customize your XOS banner", 12, MUTED, false));
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        ImageView help = circleButton("help");
        help.setOnClickListener(v -> showHelp());
        top.addView(help, sized(42, 42));

        ImageView gear = circleButton("gear");
        gear.setOnClickListener(v -> showPage(PAGE_ADV));
        LinearLayout.LayoutParams gp = sized(42, 42);
        gp.leftMargin = dp(10);
        top.addView(gear, gp);
        root.addView(top);

        dots = row();
        dots.setGravity(Gravity.CENTER);
        dots.setPadding(0, 0, 0, dp(10));
        root.addView(dots);

        content = column();
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));

        nav = row();
        nav.setGravity(Gravity.CENTER);
        nav.setBackground(round(NAV, 26));
        nav.setPadding(dp(6), dp(4), dp(6), dp(4));
        root.addView(nav, new LinearLayout.LayoutParams(-1, dp(64)));

        setContentView(root);
    }

    private void buildNav(int page) {
        nav.removeAllViews();
        int active = navFor(page);
        for (int i = 0; i < NAV_ICONS.length; i++) {
            final int target = NAV_PAGES[i];
            boolean on = i == active;
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            item.addView(iconView(NAV_ICONS[i], on ? BLUE : MUTED), sized(26, 26));
            View bar = new View(this);
            bar.setBackground(round(on ? BLUE : Color.TRANSPARENT, 2));
            LinearLayout.LayoutParams bl = sized(22, 3);
            bl.topMargin = dp(6);
            item.addView(bar, bl);
            item.setOnClickListener(v -> showPage(target));
            nav.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
        }
    }

    private static int navFor(int page) {
        switch (page) {
            case PAGE_ADV: return 1;
            case PAGE_FONT: return 2;
            case PAGE_COLOR: return 3;
            case PAGE_ABOUT: return 4;
            default: return 0;
        }
    }

    private void updateDots(int page) {
        dots.removeAllViews();
        dots.setVisibility(page <= PAGE_ADV ? View.VISIBLE : View.INVISIBLE);
        int active = page == PAGE_ADV ? 1 : 0;
        for (int i = 0; i < 2; i++) {
            View d = new View(this);
            d.setBackground(round(i == active ? BLUE : OFF, 3));
            LinearLayout.LayoutParams lp = sized(6, 6);
            lp.setMargins(dp(3), 0, dp(3), 0);
            dots.addView(d, lp);
        }
    }

    private void showPage(int page) {
        if (page != currentPage) preparePage(page);
        currentPage = page;
        content.removeAllViews();
        buildNav(page);
        updateDots(page);
        switch (page) {
            case PAGE_ADV: buildAdvanced(); break;
            case PAGE_COLOR: buildColors(); break;
            case PAGE_FONT: buildFonts(); break;
            case PAGE_ABOUT: buildAbout(); break;
            case PAGE_IMAGE: buildImage(); break;
            default: buildHome(); break;
        }
    }

    /** Siapkan state sementara saat masuk ke halaman, supaya perubahan belum disimpan tidak terbawa. */
    private void preparePage(int page) {
        if (page == PAGE_COLOR) {
            int saved = prefs.getInt("text_color", 0);
            pendColor = saved == 0 ? Color.WHITE : saved;
            gradEnd = prefs.getInt("grad_end", DEFAULT_GRAD_END);
            gradOn = prefs.getBoolean("grad", false);
            colorTab = gradOn ? 2 : 0;
            gradTarget = 0;
        } else if (page == PAGE_FONT) {
            pendFont = prefs.getString("font_name", "Default");
        } else if (page == PAGE_IMAGE) {
            pendPreset = -1;
            imageTab = 0;
        }
    }

    private LinearLayout pageBody() {
        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setPadding(0, 0, 0, dp(12));
        LinearLayout body = column();
        scroll.addView(body);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        return body;
    }

    // ===== Beranda =====

    private void buildHome() {
        LinearLayout body = pageBody();

        FrameLayout box = new FrameLayout(this);
        box.setBackground(round(0xFF203C59, 22));
        box.setClipToOutline(true);
        previewImage = new ImageView(this);
        previewImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        box.addView(previewImage, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout overlay = column();
        overlay.setGravity(Gravity.CENTER);
        previewTitle = label("XOS", 43, Color.WHITE, true);
        previewSubtitle = label("Based on Android 17", 14, 0xFFE6EDF5, false);
        overlay.addView(previewTitle);
        overlay.addView(previewSubtitle);
        box.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-1, dp(170));
        pl.topMargin = dp(6);
        pl.bottomMargin = dp(16);
        body.addView(box, pl);
        updatePreview();

        LinearLayout card = card(body);
        addRow(card, "image", "Gambar Banner", "Pilih gambar untuk banner XOS", thumbView(), true, () -> showPage(PAGE_IMAGE));
        addRow(card, "text", "Teks Kustom", "Ubah tulisan \"XOS\"", pill(customTitle()), true, this::editTitle);
        addRow(card, "palette", "Warna Teks", "Atur warna tulisan", colorDot(textColorOrWhite()), true, () -> showPage(PAGE_COLOR));
        addRow(card, "font", "Font", "Pilih jenis font", valueText(fontLabel()), true, () -> showPage(PAGE_FONT));
        addRow(card, "eyeOff", "Sembunyikan Versi", "Hilangkan tulisan \"Based on Android 17\"", toggle("hide_version"), false, null);
        addRow(card, "bellOff", "Sembunyikan Notifikasi", "Hilangkan notifikasi pembaruan", toggle("hide_update"), false, null);

        status = label("Perubahan diterapkan setelah Settings dimuat ulang.", 12, MUTED, false);
        status.setPadding(dp(4), dp(12), dp(4), dp(4));
        body.addView(status);
    }

    private void updatePreview() {
        if (previewImage == null || currentPage != PAGE_HOME) return;
        File f = new File(getFilesDir(), "light");
        Drawable d = null;
        try { if (f.exists()) d = Images.load(f); } catch (Exception ignored) {}
        previewImage.setImageDrawable(d);
        if (d != null) Style.place(previewImage, d, prefs.getInt("pos", Config.POS_CENTER), prefs.getInt("scale", 100));
        Style.blur(previewImage, prefs.getBoolean("blur", false));

        int color = textColorOrWhite();
        previewTitle.setText(customTitle());
        previewTitle.setTextColor(color);
        Style.gradient(previewTitle, color, prefs.getInt("grad_end", DEFAULT_GRAD_END), prefs.getBoolean("grad", false));
        Typeface tf = currentTypeface();
        previewTitle.setTypeface(tf != null ? tf : Typeface.DEFAULT_BOLD);
        previewSubtitle.setVisibility(prefs.getBoolean("hide_version", false) ? View.GONE : View.VISIBLE);
    }

    private Typeface currentTypeface() {
        try {
            if (prefs.getBoolean("use_font", false)) return Typeface.createFromFile(new File(getFilesDir(), "font"));
        } catch (RuntimeException ignored) {}
        String sys = prefs.getString("font_sys", "");
        return sys.isEmpty() ? null : Typeface.create(sys, Typeface.NORMAL);
    }

    private void changed() {
        updatePreview();
        applyChanges();
    }

    private void editTitle() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(prefs.getString("custom_title", ""));
        input.setHint("XOS");
        input.setTextColor(TEXT);
        input.setHintTextColor(MUTED);
        new AlertDialog.Builder(this).setTitle("Teks Kustom").setView(input)
            .setNegativeButton("Batal", null)
            .setNeutralButton("Default", (d, w) -> {
                prefs.edit().putString("custom_title", "").apply();
                changed();
                showPage(PAGE_HOME);
            })
            .setPositiveButton("Simpan", (d, w) -> {
                prefs.edit().putString("custom_title", input.getText().toString().trim()).apply();
                changed();
                showPage(PAGE_HOME);
            }).show();
    }

    // ===== Pengaturan Lanjutan =====

    private void buildAdvanced() {
        LinearLayout body = pageBody();
        LinearLayout card = card(body);
        addRow(card, "gear", "Pengaturan Lanjutan", "Pengaturan tampilan banner", null, false, null);

        int mode = prefs.getInt("mode", Config.HEIGHT_DEFAULT);
        int pos = prefs.getInt("pos", Config.POS_CENTER);
        int scale = prefs.getInt("scale", 100);
        int trans = prefs.getInt("trans", Config.TRANS_FADE);

        addRow(card, "image", "Mode Banner", "Pilih mode tampilan banner", valueText(MODE_NAMES[mode]), true,
            () -> choiceDialog("Mode Banner", MODE_NAMES, mode, v -> {
                prefs.edit().putInt("mode", v).apply();
                changed();
                showPage(PAGE_ADV);
            }));
        addRow(card, "crop", "Posisi Gambar", "Atur posisi gambar banner", valueText(POS_NAMES[pos]), true,
            () -> choiceDialog("Posisi Gambar", POS_NAMES, pos, v -> {
                prefs.edit().putInt("pos", v).apply();
                changed();
                showPage(PAGE_ADV);
            }));
        addRow(card, "expand", "Ukuran Gambar", "Sesuaikan ukuran gambar", valueText(scale + "%"), true,
            () -> sliderDialog("Ukuran Gambar", Config.SCALE_MIN, Config.SCALE_MAX, scale, "%", v -> {
                prefs.edit().putInt("scale", v).apply();
                changed();
                showPage(PAGE_ADV);
            }));
        addRow(card, "drop", "Efek Blur", "Tambahkan efek blur (Android 12+)", toggle("blur"), false, null);
        addRow(card, "swap", "Transisi Banner", "Pilih efek transisi", valueText(TRANS_NAMES[trans]), true,
            () -> choiceDialog("Transisi Banner", TRANS_NAMES, trans, v -> {
                prefs.edit().putInt("trans", v).apply();
                changed();
                showPage(PAGE_ADV);
            }));
        if (mode == Config.HEIGHT_MANUAL) {
            int heightDp = prefs.getInt("dp", 220);
            addRow(card, "expand", "Tinggi Manual", "Tinggi banner dalam dp", valueText(heightDp + " dp"), true,
                () -> sliderDialog("Tinggi Manual", Config.DP_MIN, Config.DP_MAX, heightDp, " dp", v -> {
                    prefs.edit().putInt("dp", v).apply();
                    changed();
                    showPage(PAGE_ADV);
                }));
        }
        addRow(card, "reset", "Reset Pengaturan", "Kembalikan opsi TsukiBanner ke awal", null, true, this::confirmReset);
    }

    private void confirmReset() {
        new AlertDialog.Builder(this).setTitle("Reset Pengaturan?")
            .setMessage("Pengaturan teks, warna, font, posisi, dan efek akan dikembalikan ke awal. Gambar banner tidak dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Reset", (d, w) -> {
                prefs.edit().clear().apply();
                clearFontFiles();
                changed();
                showPage(PAGE_HOME);
            }).show();
    }

    // ===== Warna Teks =====

    private void buildColors() {
        LinearLayout body = pageBody();
        body.addView(header("Warna Teks", () -> showPage(PAGE_HOME)));
        body.addView(segmented(new String[]{"Warna Dasar", "Kustom", "Gradien"}, colorTab, i -> {
            colorTab = i;
            showPage(PAGE_COLOR);
        }));

        LinearLayout previewCard = card(body);
        colorPreview = label("XOS", 34, pendColor, true);
        colorPreview.setGravity(Gravity.CENTER);
        colorPreview.setPadding(dp(8), dp(22), dp(8), dp(22));
        previewCard.addView(colorPreview, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout options = card(body);
        if (colorTab == 0) buildBaseColorContent(options);
        else if (colorTab == 1) buildCustomColorContent(options);
        else buildGradientContent(options);
        refreshColorPreview();

        body.addView(primaryButton("Terapkan", this::applyColors));
        TextView reset = label("Kembali ke warna default", 13, MUTED, false);
        reset.setGravity(Gravity.CENTER);
        reset.setPadding(0, dp(14), 0, 0);
        reset.setOnClickListener(v -> {
            colorTab = 0;
            gradOn = false;
            pendColor = Color.WHITE;
            prefs.edit().putInt("text_color", 0).putBoolean("grad", false).apply();
            changed();
            showPage(PAGE_COLOR);
        });
        body.addView(reset);
    }

    private void buildBaseColorContent(LinearLayout c) {
        buildPaletteGrid(c);

        float[] hsv = new float[3];
        Color.colorToHSV(pendColor, hsv);

        LinearLayout hueWrap = column();
        hueWrap.setPadding(dp(14), dp(6), dp(14), dp(6));
        hueWrap.addView(new Bar(this, RAINBOW, hsv[0] / 360f, v -> {
            float[] h = new float[3];
            Color.colorToHSV(pendColor, h);
            h[0] = v * 360f;
            h[1] = 1f;
            pendColor = Color.HSVToColor(h);
            refreshColorPreview();
        }), new LinearLayout.LayoutParams(-1, dp(36)));
        c.addView(hueWrap);

        LinearLayout briRow = row();
        briRow.setPadding(dp(14), dp(6), dp(14), dp(12));
        briRow.addView(iconView("sun", MUTED), sized(22, 22));
        int[] shades = {0xFF000000, Color.HSVToColor(new float[]{hsv[0], 1f, 1f})};
        Bar bri = new Bar(this, shades, hsv[2], v -> {
            float[] h = new float[3];
            Color.colorToHSV(pendColor, h);
            h[2] = v;
            pendColor = Color.HSVToColor(h);
            refreshColorPreview();
        });
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(0, dp(36), 1);
        bl.setMargins(dp(10), 0, dp(10), 0);
        briRow.addView(bri, bl);
        brightText = label(Math.round(hsv[2] * 100) + "%", 14, TEXT, true);
        briRow.addView(brightText, new LinearLayout.LayoutParams(dp(52), -2));
        c.addView(briRow);
    }

    private void buildCustomColorContent(LinearLayout c) {
        LinearLayout box = column();
        box.setPadding(dp(14), dp(14), dp(14), dp(14));
        box.addView(label("Format HEX, contoh #FFFFFF", 12, MUTED, false));
        hexInput = new EditText(this);
        hexInput.setSingleLine(true);
        hexInput.setTextColor(TEXT);
        hexInput.setHintTextColor(MUTED);
        hexInput.setHint("#FFFFFF");
        hexInput.setText(String.format("#%06X", 0xFFFFFF & pendColor));
        hexInput.setBackground(round(SURFACE2, 12));
        hexInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(8);
        box.addView(hexInput, hp);
        c.addView(box);
    }

    private void buildGradientContent(LinearLayout c) {
        LinearLayout sw = row();
        sw.setPadding(dp(14), dp(10), dp(12), dp(10));
        sw.addView(label("Aktifkan Gradien", 15, TEXT, true), new LinearLayout.LayoutParams(0, -2, 1));
        SwitchCompat toggle = styledSwitch(gradOn);
        toggle.setOnCheckedChangeListener((b, on) -> {
            gradOn = on;
            refreshColorPreview();
        });
        sw.addView(toggle);
        c.addView(sw);

        LinearLayout wrap = column();
        wrap.setPadding(dp(10), 0, dp(10), 0);
        wrap.addView(segmented(new String[]{"Warna Awal", "Warna Akhir"}, gradTarget, i -> {
            gradTarget = i;
            showPage(PAGE_COLOR);
        }));
        c.addView(wrap);
        buildPaletteGrid(c);
    }

    private void buildPaletteGrid(LinearLayout c) {
        LinearLayout grid = column();
        grid.setPadding(dp(8), dp(8), dp(8), dp(4));
        for (int i = 0; i < PALETTE.length; i += 6) {
            LinearLayout line = row();
            for (int j = i; j < i + 6; j++) {
                line.addView(swatch(PALETTE[j]), new LinearLayout.LayoutParams(0, dp(48), 1));
            }
            grid.addView(line, new LinearLayout.LayoutParams(-1, -2));
        }
        c.addView(grid);
    }

    private View swatch(int color) {
        FrameLayout cell = new FrameLayout(this);
        View dot = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        if (color == selectedSwatch()) g.setStroke(dp(3), BLUE);
        else if (color == 0xFF000000) g.setStroke(dp(1), LINE);
        dot.setBackground(g);
        cell.addView(dot, new FrameLayout.LayoutParams(dp(38), dp(38), Gravity.CENTER));
        final int picked = color;
        cell.setOnClickListener(v -> {
            if (colorTab == 2 && gradTarget == 1) gradEnd = picked;
            else pendColor = picked;
            showPage(PAGE_COLOR);
        });
        return cell;
    }

    private int selectedSwatch() {
        return (colorTab == 2 && gradTarget == 1) ? gradEnd : pendColor;
    }

    private void refreshColorPreview() {
        if (colorPreview == null) return;
        boolean grad = colorTab == 2 && gradOn;
        colorPreview.setTextColor(pendColor);
        Style.gradient(colorPreview, pendColor, gradEnd, grad);
        float[] h = new float[3];
        Color.colorToHSV(pendColor, h);
        if (brightText != null) brightText.setText(Math.round(h[2] * 100) + "%");
    }

    private void applyColors() {
        int color = pendColor;
        if (colorTab == 1 && hexInput != null) {
            String raw = hexInput.getText().toString().trim();
            if (!raw.startsWith("#")) raw = "#" + raw;
            try {
                color = Color.parseColor(raw);
            } catch (IllegalArgumentException e) {
                message("Kode warna tidak valid.");
                return;
            }
        }
        boolean grad = colorTab == 2 && gradOn;
        prefs.edit()
            .putInt("text_color", color)
            .putBoolean("grad", grad)
            .putInt("grad_end", gradEnd)
            .apply();
        changed();
        showPage(PAGE_HOME);
    }

    // ===== Font =====

    private void buildFonts() {
        LinearLayout body = pageBody();
        body.addView(header("Font", () -> showPage(PAGE_HOME)));
        LinearLayout card = card(body);
        for (String name : FONT_NAMES) {
            if (card.getChildCount() > 0) addDivider(card);
            card.addView(fontRow(name));
        }
        if (prefs.getBoolean("use_font", false) && "Kustom".equals(prefs.getString("font_name", ""))) {
            addRow(card, "check", "Font Kustom Aktif", "Ketuk untuk mengganti file font", null, true,
                () -> fontPicker.launch(FONT_MIME));
            addRow(card, "reset", "Hapus Font Kustom", "Kembali ke font default", null, true, () -> {
                clearFontFiles();
                prefs.edit().putBoolean("use_font", false).putString("font_name", "Default").apply();
                changed();
                showPage(PAGE_HOME);
            });
        }
        addRow(card, "plus", "Impor Font TTF / OTF", "Gunakan file font dari penyimpanan", null, true,
            () -> fontPicker.launch(FONT_MIME));
        body.addView(primaryButton("Terapkan", this::applyFont));
    }

    private View fontRow(String name) {
        LinearLayout r = row();
        r.setPadding(dp(14), dp(12), dp(14), dp(12));
        boolean on = name.equals(pendFont);
        r.addView(iconView(on ? "radio_on" : "radio_off", on ? BLUE : MUTED), sized(22, 22));
        TextView nm = label(name, 15, TEXT, false);
        nm.setPadding(dp(12), 0, 0, 0);
        r.addView(nm, new LinearLayout.LayoutParams(0, -2, 1));
        TextView sample = label("Aa", 18, TEXT, false);
        sample.setTypeface(sampleTypeface(name));
        r.addView(sample);
        r.setOnClickListener(v -> {
            pendFont = name;
            showPage(PAGE_FONT);
        });
        return r;
    }

    private Typeface sampleTypeface(String name) {
        if (name.equals("Default")) return Typeface.DEFAULT;
        if (name.equals("Roboto")) return Typeface.create("sans-serif", Typeface.NORMAL);
        try {
            return Typeface.createFromAsset(getAssets(), assetPath(name));
        } catch (RuntimeException e) {
            return Typeface.DEFAULT;
        }
    }

    private void applyFont() {
        if (pendFont.equals("Kustom")) { // font impor tetap dipakai, tidak perlu diganti
            changed();
            showPage(PAGE_HOME);
            return;
        }
        try {
            SharedPreferences.Editor e = prefs.edit();
            if (pendFont.equals("Default")) {
                clearFontFiles();
                e.putBoolean("use_font", false).putString("font_sys", "");
            } else if (pendFont.equals("Roboto")) {
                clearFontFiles();
                e.putBoolean("use_font", false).putString("font_sys", "sans-serif");
            } else {
                copyAssetFont(assetPath(pendFont));
                e.putBoolean("use_font", true).putString("font_sys", "");
            }
            e.putString("font_name", pendFont).apply();
            changed();
            showPage(PAGE_HOME);
        } catch (IOException | RuntimeException ex) {
            message("Font \"" + pendFont + "\" belum tersedia. Taruh file " + assetPath(pendFont)
                + " di folder assets, atau impor TTF/OTF secara manual.");
        }
    }

    private static String assetPath(String name) {
        return "fonts/" + name.replace(" ", "") + ".ttf";
    }

    private void copyAssetFont(String path) throws IOException {
        File target = new File(getFilesDir(), "font");
        try (InputStream in = getAssets().open(path); OutputStream out = new FileOutputStream(target)) {
            copy(in, out);
        }
        try {
            Typeface.createFromFile(target);
        } catch (RuntimeException e) {
            target.delete();
            throw new IOException("Font tidak valid", e);
        }
    }

    private void copyFont(Uri uri) {
        File target = new File(getFilesDir(), "font");
        try (InputStream in = getContentResolver().openInputStream(uri); OutputStream out = new FileOutputStream(target)) {
            if (in == null) throw new IOException("File tidak dapat dibuka");
            copy(in, out);
        } catch (IOException e) {
            target.delete();
            message("Gagal membaca font: " + e.getMessage());
            return;
        }
        try {
            Typeface.createFromFile(target);
        } catch (RuntimeException e) {
            target.delete();
            message("Font tidak valid.");
            return;
        }
        prefs.edit().putBoolean("use_font", true).putString("font_sys", "").putString("font_name", "Kustom").apply();
        changed();
        showPage(PAGE_FONT);
    }

    private void clearFontFiles() {
        new File(getFilesDir(), "font").delete();
    }

    // ===== Pilih Gambar =====

    private void buildImage() {
        LinearLayout body = pageBody();
        LinearLayout card = card(body);
        addRow(card, "image", "Pilih Gambar", "Pilih gambar banner dari perangkat", null, false, null);

        LinearLayout tabWrap = column();
        tabWrap.setPadding(dp(10), dp(2), dp(10), 0);
        tabWrap.addView(segmented(new String[]{"Galeri", "File"}, imageTab, i -> {
            imageTab = i;
            showPage(PAGE_IMAGE);
        }));
        card.addView(tabWrap);

        if (imageTab == 0) {
            LinearLayout grid = column();
            grid.setPadding(dp(6), 0, dp(6), dp(6));
            for (int i = 0; i < Presets.COUNT; i += 3) {
                LinearLayout line = row();
                for (int j = i; j < i + 3; j++) {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(72), 1);
                    lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                    line.addView(presetCell(j), lp);
                }
                grid.addView(line, new LinearLayout.LayoutParams(-1, -2));
            }
            card.addView(grid);
            addRow(card, "reset", "Hapus Gambar Kustom", "Gunakan tampilan bawaan XOS", null, true, () -> {
                new File(getFilesDir(), "light").delete();
                changed();
                showPage(PAGE_HOME);
            });
        } else {
            addRow(card, "plus", "Pilih dari Penyimpanan", "Foto, GIF, atau WebP", null, true,
                () -> imagePicker.launch(new String[]{"image/*"}));
        }

        body.addView(primaryButton(imageTab == 0 ? "Pilih" : "Pilih File", this::applyImageSelection));
    }

    private View presetCell(int index) {
        FrameLayout cell = new FrameLayout(this);
        ImageView img = new ImageView(this);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        img.setImageBitmap(Presets.make(index, 240, 150));
        img.setBackground(round(0xFF203C59, 12));
        img.setClipToOutline(true);
        cell.addView(img, new FrameLayout.LayoutParams(-1, -1));

        GradientDrawable ring = new GradientDrawable();
        ring.setCornerRadius(dp(12));
        ring.setColor(Color.TRANSPARENT);
        ring.setStroke(dp(3), index == pendPreset ? BLUE : Color.TRANSPARENT);
        View ringView = new View(this);
        ringView.setBackground(ring);
        cell.addView(ringView, new FrameLayout.LayoutParams(-1, -1));

        final int idx = index;
        cell.setOnClickListener(v -> {
            pendPreset = idx;
            showPage(PAGE_IMAGE);
        });
        return cell;
    }

    private void applyImageSelection() {
        if (imageTab == 1) {
            imagePicker.launch(new String[]{"image/*"});
            return;
        }
        if (pendPreset < 0) {
            message("Pilih salah satu gambar dulu.");
            return;
        }
        Bitmap bmp = Presets.make(pendPreset, 1080, 600);
        try (OutputStream out = new FileOutputStream(new File(getFilesDir(), "light"))) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (IOException e) {
            message("Gagal menyimpan gambar: " + e.getMessage());
            bmp.recycle();
            return;
        }
        bmp.recycle();
        changed();
        showPage(PAGE_HOME);
    }

    private void copyImage(Uri uri) {
        File target = new File(getFilesDir(), "light");
        try (InputStream in = getContentResolver().openInputStream(uri); OutputStream out = new FileOutputStream(target)) {
            if (in == null) throw new IOException("File tidak dapat dibuka");
            copy(in, out);
        } catch (IOException e) {
            target.delete();
            message("Gagal membaca gambar: " + e.getMessage());
            return;
        }
        changed();
        showPage(PAGE_HOME);
    }

    // ===== Tentang =====

    private void buildAbout() {
        LinearLayout body = pageBody();
        body.addView(header("Tentang TsukiBanner", () -> showPage(PAGE_HOME)));

        LinearLayout hero = column();
        hero.setGravity(Gravity.CENTER);
        hero.setPadding(0, dp(12), 0, dp(20));
        FrameLayout logo = new FrameLayout(this);
        logo.setBackground(round(ICON_BOX, 22));
        logo.addView(iconView("moon", TEXT), new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER));
        hero.addView(logo, sized(76, 76));
        TextView name = label("TsukiBanner", 21, TEXT, true);
        name.setPadding(0, dp(12), 0, 0);
        hero.addView(name);
        hero.addView(label("v" + versionName(), 13, MUTED, false));
        TextView desc = label("Aplikasi untuk menyesuaikan banner XOS sesuai keinginan Anda.", 13, MUTED, false);
        desc.setGravity(Gravity.CENTER);
        desc.setPadding(dp(12), dp(6), dp(12), 0);
        hero.addView(desc);
        body.addView(hero);

        LinearLayout card = card(body);
        addRow(card, "code", "GitHub", null, null, true, () -> openUrl(GITHUB_URL));
        addRow(card, "send", "Telegram", null, null, true, () -> openUrl(TELEGRAM_URL));
        addRow(card, "bug", "Laporkan Bug", null, null, true, () -> openUrl(ISSUE_URL));

        TextView foot = label(FOOTER, 12, MUTED, false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(24), 0, dp(12));
        body.addView(foot);
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "?";
        }
    }

    // ===== Komponen UI bersama =====

    private LinearLayout header(String title, Runnable back) {
        LinearLayout h = row();
        h.setPadding(dp(2), dp(6), dp(2), dp(14));
        ImageView b = iconView("back", TEXT);
        b.setPadding(dp(2), dp(2), dp(2), dp(2));
        b.setOnClickListener(v -> back.run());
        h.addView(b, sized(36, 36));
        TextView t = label(title, 19, TEXT, true);
        t.setPadding(dp(10), 0, 0, 0);
        h.addView(t);
        return h;
    }

    private LinearLayout segmented(String[] labels, int selected, IntCb onPick) {
        LinearLayout seg = row();
        seg.setBackground(round(TRACK, 14));
        seg.setPadding(dp(4), dp(4), dp(4), dp(4));
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            boolean on = i == selected;
            TextView t = label(labels[i], 13, on ? BLUE : MUTED, on);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(10), 0, dp(10));
            t.setBackground(round(on ? SURFACE2 : Color.TRANSPARENT, 12));
            t.setOnClickListener(v -> onPick.on(idx));
            seg.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(6), 0, dp(10));
        seg.setLayoutParams(lp);
        return seg;
    }

    private TextView primaryButton(String text, Runnable action) {
        TextView b = label(text, 15, ON_BLUE, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(BLUE, 16));
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(52));
        lp.topMargin = dp(14);
        b.setLayoutParams(lp);
        return b;
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout c = column();
        c.setBackground(round(SURFACE, 22));
        c.setPadding(0, dp(4), 0, dp(4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(10);
        parent.addView(c, lp);
        return c;
    }

    private void addDivider(LinearLayout card) {
        View d = new View(this);
        d.setBackgroundColor(LINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(1));
        lp.setMargins(dp(64), 0, dp(12), 0);
        card.addView(d, lp);
    }

    /** Satu baris dalam kartu: ikon, judul, subjudul, lalu elemen kanan (nilai, toggle, dll) dan panah opsional. */
    private void addRow(LinearLayout card, String kind, String title, String sub, View extra, boolean chevron, Runnable action) {
        if (card.getChildCount() > 0) addDivider(card);
        LinearLayout r = row();
        r.setPadding(dp(12), dp(10), dp(12), dp(10));

        FrameLayout box = new FrameLayout(this);
        box.setBackground(round(SURFACE2, 14));
        box.addView(iconView(kind, BLUE), new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        r.addView(box, sized(40, 40));

        LinearLayout labels = column();
        labels.setPadding(dp(12), 0, dp(8), 0);
        labels.addView(label(title, 15, TEXT, true));
        if (sub != null) labels.addView(label(sub, 12, MUTED, false));
        r.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));

        if (extra != null) {
            LinearLayout.LayoutParams ep = extra.getLayoutParams() instanceof LinearLayout.LayoutParams
                ? (LinearLayout.LayoutParams) extra.getLayoutParams()
                : new LinearLayout.LayoutParams(-2, -2);
            ep.gravity = Gravity.CENTER_VERTICAL;
            ep.setMargins(0, 0, dp(6), 0);
            r.addView(extra, ep);
        }
        if (chevron) r.addView(iconView("chevron", MUTED), sized(18, 18));
        if (action != null) r.setOnClickListener(v -> action.run());
        card.addView(r);
    }

    private SwitchCompat styledSwitch(boolean on) {
        SwitchCompat sw = new SwitchCompat(this);
        sw.setChecked(on);
        sw.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}}, new int[]{BLUE, OFF}));
        sw.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        return sw;
    }

    private SwitchCompat toggle(String key) {
        SwitchCompat sw = styledSwitch(prefs.getBoolean(key, false));
        sw.setOnCheckedChangeListener((b, on) -> {
            prefs.edit().putBoolean(key, on).apply();
            changed();
        });
        return sw;
    }

    private View thumbView() {
        ImageView t = new ImageView(this);
        t.setScaleType(ImageView.ScaleType.CENTER_CROP);
        t.setBackground(round(0xFF203C59, 8));
        t.setClipToOutline(true);
        File f = new File(getFilesDir(), "light");
        if (f.exists()) {
            try { t.setImageDrawable(Images.load(f)); } catch (Exception ignored) {}
        }
        t.setLayoutParams(sized(48, 32));
        return t;
    }

    private TextView pill(String s) {
        TextView t = label(s, 14, TEXT, true);
        t.setPadding(dp(12), dp(6), dp(12), dp(6));
        t.setBackground(round(SURFACE2, 10));
        return t;
    }

    private TextView valueText(String s) {
        TextView t = label(s, 14, MUTED, false);
        t.setPadding(0, 0, dp(2), 0);
        return t;
    }

    private View colorDot(int color) {
        View d = new View(this);
        d.setBackground(round(color, 9));
        d.setLayoutParams(sized(18, 18));
        return d;
    }

    private ImageView circleButton(String kind) {
        ImageView b = iconView(kind, TEXT);
        b.setPadding(dp(10), dp(10), dp(10), dp(10));
        b.setBackground(round(SURFACE2, 21));
        return b;
    }

    private ImageView iconView(String kind, int color) {
        ImageView v = new ImageView(this);
        v.setImageDrawable(new Icon(kind, color));
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return v;
    }

    private void choiceDialog(String title, String[] items, int checked, IntCb onPick) {
        new AlertDialog.Builder(this).setTitle(title)
            .setSingleChoiceItems(items, checked, (d, which) -> {
                d.dismiss();
                onPick.on(which);
            })
            .setNegativeButton("Batal", null).show();
    }

    private void sliderDialog(String title, int min, int max, int current, String suffix, IntCb onSave) {
        LinearLayout box = column();
        box.setPadding(dp(20), dp(12), dp(20), 0);
        TextView value = label(current + suffix, 18, TEXT, true);
        value.setGravity(Gravity.CENTER);
        SeekBar seek = new SeekBar(this);
        seek.setMax(max - min);
        seek.setProgress(current - min);
        seek.setProgressTintList(ColorStateList.valueOf(BLUE));
        seek.setThumbTintList(ColorStateList.valueOf(BLUE));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean user) { value.setText((p + min) + suffix); }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(value);
        box.addView(seek);
        new AlertDialog.Builder(this).setTitle(title).setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", (d, w) -> onSave.on(seek.getProgress() + min))
            .show();
    }

    private void showHelp() {
        new AlertDialog.Builder(this)
            .setTitle("Bantuan TsukiBanner")
            .setMessage("Pilih gambar banner, atur teks, warna, dan font. Perubahan diterapkan ke halaman About phone setelah Settings dimuat ulang.")
            .setPositiveButton("Mengerti", null).show();
    }

    private void message(String s) {
        new AlertDialog.Builder(this).setMessage(s).setPositiveButton("OK", null).show();
    }

    private void openUrl(String url) {
        try {
            startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            message("Tidak dapat membuka tautan.");
        }
    }

    private void applyChanges() {
        if (status != null) status.setText("Tersimpan. Memuat ulang Settings…");
        new Thread(() -> {
            String msg;
            try {
                Process p = new ProcessBuilder("su", "-c", "am force-stop com.android.settings").redirectErrorStream(true).start();
                p.waitFor();
                msg = "Perubahan tersimpan. Buka kembali About phone.";
            } catch (Exception e) {
                msg = "Tersimpan. Force-stop otomatis memerlukan izin root.";
            }
            String text = msg;
            runOnUiThread(() -> {
                if (status != null) status.setText(text);
            });
        }).start();
    }

    private String customTitle() {
        String s = prefs.getString("custom_title", "");
        return s.isEmpty() ? "XOS" : s;
    }

    private int textColorOrWhite() {
        int c = prefs.getInt("text_color", 0);
        return c == 0 ? Color.WHITE : c;
    }

    private String fontLabel() {
        return prefs.getString("font_name", "Default");
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams sized(int wDp, int hDp) {
        return new LinearLayout.LayoutParams(dp(wDp), dp(hDp));
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
    }

    /** Bilah geser berwarna untuk hue dan kecerahan. */
    private static final class Bar extends View {
        interface Cb { void on(float v); }

        private final int[] colors;
        private final Cb cb;
        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float value;

        Bar(android.content.Context ctx, int[] colors, float value, Cb cb) {
            super(ctx);
            this.colors = colors;
            this.value = value;
            this.cb = cb;
            knob.setColor(Color.WHITE);
        }

        @Override protected void onDraw(Canvas canvas) {
            float d = getResources().getDisplayMetrics().density;
            float pad = 14 * d, cy = getHeight() / 2f, th = 12 * d;
            float left = pad, right = getWidth() - pad;
            track.setShader(new LinearGradient(left, 0, right, 0, colors, null, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(new RectF(left, cy - th / 2, right, cy + th / 2), th / 2, th / 2, track);
            canvas.drawCircle(left + (right - left) * value, cy, 11 * d, knob);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN && getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
            float d = getResources().getDisplayMetrics().density;
            float pad = 14 * d;
            float span = Math.max(1f, getWidth() - 2 * pad);
            value = Math.max(0f, Math.min(1f, (e.getX() - pad) / span));
            invalidate();
            cb.on(value);
            return true;
        }
    }
}
