package com.tsuki.banner;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.io.*;

public class MainActivity extends AppCompatActivity {
    private static final int BG=0xFF0D1014, SURFACE=0xFF191E24, SURFACE2=0xFF20262D;
    private static final int TEXT=0xFFE8ECF1, MUTED=0xFF9AA4AF, BLUE=0xFF83BDF2, LINE=0xFF303842;
    private SharedPreferences prefs;
    private LinearLayout root, content, nav;
    private FrameLayout preview;
    private ImageView previewImage;
    private TextView previewTitle, previewSubtitle, pageTitle, status;
    private int currentPage=0;
    private int bannerHeight=220;
    private SeekBar heightSeek;
    private final String[] pageNames={"Beranda","Lanjutan","Warna Teks","Font","Tentang"};

    private final ActivityResultLauncher<String[]> imagePicker =
        registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if(uri!=null) copySelected(uri,"light");
        });
    private final ActivityResultLauncher<String[]> fontPicker =
        registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if(uri!=null) copyFont(uri);
        });

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs=getSharedPreferences("banner",MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildShell();
        showPage(0);
    }

    private void buildShell() {
        root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16),dp(8),dp(16),dp(8));

        LinearLayout header=new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(2),dp(12),dp(2),dp(14));
        TextView mark=new TextView(this);
        mark.setText("☾");
        mark.setTextSize(27);
        mark.setTextColor(TEXT);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(0xFF26384C,18));
        header.addView(mark,new LinearLayout.LayoutParams(dp(48),dp(48)));

        LinearLayout brand=column();
        brand.setPadding(dp(12),0,0,0);
        TextView name=label("TsukiBanner",21,TEXT,true);
        TextView tagline=label("Customize your XOS banner",12,MUTED,false);
        brand.addView(name); brand.addView(tagline);
        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));

        TextView help=roundIcon("?");
        help.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Bantuan TsukiBanner")
            .setMessage("Pilih gambar banner, atur teks, warna, dan font. Perubahan diterapkan ke halaman About phone setelah Settings dimuat ulang.")
            .setPositiveButton("Mengerti",null).show());
        header.addView(help);
        TextView settings=roundIcon("⚙");
        settings.setOnClickListener(v -> showPage(1));
        LinearLayout.LayoutParams gearLp=new LinearLayout.LayoutParams(dp(42),dp(42));
        gearLp.leftMargin=dp(8); header.addView(settings,gearLp);
        root.addView(header);

        content=new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        root.addView(content,new LinearLayout.LayoutParams(-1,0,1));

        nav=buildNavigation();
        root.addView(nav,new LinearLayout.LayoutParams(-1,dp(62)));
        setContentView(root);
    }

    private LinearLayout buildNavigation() {
        LinearLayout bar=new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.setBackground(round(0xFF171C22,30));
        bar.setPadding(dp(5),dp(5),dp(5),dp(5));
        String[] icons={"⌂","▦","◉","Aa","ⓘ"};
        for(int i=0;i<icons.length;i++){
            final int index=i;
            TextView item=new TextView(this);
            item.setText(icons[i]);
            item.setTextSize(i==3?19:23);
            item.setGravity(Gravity.CENTER);
            item.setTextColor(i==currentPage?BLUE:MUTED);
            item.setBackground(round(i==currentPage?0xFF293B4D:Color.TRANSPARENT,24));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
            lp.setMargins(dp(3),0,dp(3),0);
            bar.addView(item,lp);
            item.setOnClickListener(v -> showPage(index));
        }
        return bar;
    }

    private void showPage(int page) {
        currentPage=page;
        content.removeAllViews();
        nav.removeAllViews();
        String[] icons={"⌂","▦","◉","Aa","ⓘ"};
        for(int i=0;i<icons.length;i++){
            final int index=i;
            TextView item=new TextView(this);
            item.setText(icons[i]); item.setTextSize(i==3?19:23);
            item.setGravity(Gravity.CENTER);
            item.setTextColor(i==page?BLUE:MUTED);
            item.setBackground(round(i==page?0xFF293B4D:Color.TRANSPARENT,24));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
            lp.setMargins(dp(3),0,dp(3),0);
            nav.addView(item,lp);
            item.setOnClickListener(v -> showPage(index));
        }

        if(page==0) buildHome();
        else if(page==1) buildAdvanced();
        else if(page==2) buildColors();
        else if(page==3) buildFonts();
        else buildAbout();
    }

    private ScrollView pageScroll() {
        ScrollView s=new ScrollView(this);
        s.setFillViewport(false);
        s.setClipToPadding(false);
        s.setPadding(0,0,0,dp(12));
        content.addView(s,new LinearLayout.LayoutParams(-1,-1));
        LinearLayout body=column();
        s.addView(body);
        return s;
    }
    private LinearLayout bodyOf(ScrollView s){return (LinearLayout)s.getChildAt(0);}

    private void buildHome() {
        ScrollView scroll=pageScroll();
        LinearLayout body=bodyOf(scroll);
        LinearLayout titleRow=new LinearLayout(this);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=label("Banner XOS",19,TEXT,true);
        titleRow.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView refresh=label("Terapkan ↻",13,BLUE,true);
        titleRow.addView(refresh); refresh.setOnClickListener(v->applyChanges());
        body.addView(titleRow);
        body.addView(label("Pratinjau dan sesuaikan tampilan About phone",12,MUTED,false));

        preview=new FrameLayout(this);
        preview.setBackground(round(0xFF203C59,22));
        preview.setClipToOutline(true);
        previewImage=new ImageView(this);
        previewImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        preview.addView(previewImage,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout overlay=column(); overlay.setGravity(Gravity.CENTER);
        previewTitle=label(prefs.getString("custom_title","").isEmpty()?"XOS":prefs.getString("custom_title",""),43,Color.WHITE,true);
        previewSubtitle=label("Based on Android 17",14,0xFFE6EDF5,false);
        overlay.addView(previewTitle); overlay.addView(previewSubtitle);
        preview.addView(overlay,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout.LayoutParams prevLp=new LinearLayout.LayoutParams(-1,dp(190));
        prevLp.topMargin=dp(16); prevLp.bottomMargin=dp(18);
        body.addView(preview,prevLp);
        updatePreview();

        addSection(body,"KUSTOMISASI");
        addRow(body,"▧","Gambar Banner","Pilih gambar untuk banner XOS","›",()->showImagePage());
        addRow(body,"T","Teks Kustom","Ubah tulisan XOS","›",()->editTitle());
        addRow(body,"●","Warna Teks","Atur warna tulisan","›",()->showPage(2));
        addRow(body,"Aa","Font","Pilih jenis font","Default  ›",()->showPage(3));
        addSwitchRow(body,"Sembunyikan Versi","Hilangkan tulisan versi Android","hide_version");
        addSwitchRow(body,"Sembunyikan Notifikasi","Hilangkan notifikasi pembaruan","hide_update");
        status=label("Perubahan diterapkan setelah Settings dimuat ulang.",12,MUTED,false);
        status.setPadding(dp(4),dp(14),dp(4),dp(4)); body.addView(status);
    }

    private void buildAdvanced() {
        ScrollView scroll=pageScroll(); LinearLayout body=bodyOf(scroll);
        addPageHeading(body,"Pengaturan Lanjutan","Pengaturan tampilan banner");
        addSection(body,"UKURAN BANNER");
        LinearLayout card=card(body);
        addLabel(card,"Mode Tinggi Banner","Pilih cara menentukan tinggi banner");
        String[] modes={"Otomatis","Default","Manual"};
        int selected=prefs.getInt("mode",Config.HEIGHT_DEFAULT);
        RadioGroup group=new RadioGroup(this); group.setOrientation(RadioGroup.VERTICAL);
        for(int i=0;i<modes.length;i++){
            RadioButton rb=new RadioButton(this); rb.setText(modes[i]); rb.setTextColor(TEXT);
            rb.setButtonTintList(android.content.res.ColorStateList.valueOf(BLUE));
            rb.setId(100+i); group.addView(rb);
            if(i==selected)rb.setChecked(true);
        }
        group.setOnCheckedChangeListener((g,id)->{
            int m=id-100; prefs.edit().putInt("mode",m).apply();
            heightSeek.setVisibility(m==Config.HEIGHT_MANUAL?View.VISIBLE:View.GONE);
            applyChanges();
        });
        card.addView(group);
        heightSeek=new SeekBar(this); heightSeek.setMax(280);
        heightSeek.setProgress(Math.max(0,prefs.getInt("dp",220)-120));
        heightSeek.setProgressTintList(android.content.res.ColorStateList.valueOf(BLUE));
        heightSeek.setThumbTintList(android.content.res.ColorStateList.valueOf(BLUE));
        heightSeek.setVisibility(selected==Config.HEIGHT_MANUAL?View.VISIBLE:View.GONE);
        heightSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int p,boolean user){if(user)prefs.edit().putInt("dp",p+120).apply();}
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){applyChanges();}
        });
        card.addView(heightSeek);
        addSection(body,"TINDAKAN");
        addRow(body,"↻","Terapkan Perubahan","Muat ulang halaman Settings","›",()->applyChanges());
        addRow(body,"⟲","Reset Pengaturan","Kembalikan opsi TsukiBanner ke awal","›",()->confirmReset());
        addRow(body,"ⓘ","Catatan Kompatibilitas","Modul harus aktif di LSPosed untuk bekerja","›",()->new AlertDialog.Builder(this).setTitle("Kompatibilitas").setMessage("Pastikan TsukiBanner aktif di LSPosed dan scope mencakup com.android.settings.").setPositiveButton("OK",null).show());
        body.addView(label("Catatan: posisi teks XOS bawaan tidak disentuh.",12,MUTED,false));
    }

    private void buildColors() {
        ScrollView scroll=pageScroll(); LinearLayout body=bodyOf(scroll);
        addPageHeading(body,"Warna Teks","Pilih warna untuk tulisan banner");
        addSection(body,"WARNA SIAP PAKAI");
        int[] colors={Color.WHITE,0xFFE1E7EF,0xFF9AA4AF,0xFF83BDF2,0xFF4B91D1,0xFF65B7A6,0xFFE0B66D,0xFFE27C7C,0xFF222831};
        String[] names={"Putih","Abu muda","Abu","Biru muda","Biru","Hijau","Emas","Merah","Gelap"};
        for(int i=0;i<colors.length;i+=3){
            LinearLayout line=new LinearLayout(this);
            for(int j=i;j<Math.min(i+3,colors.length);j++){
                final int c=colors[j]; final String n=names[j];
                TextView swatch=new TextView(this); swatch.setText("●  "+n); swatch.setTextColor(c); swatch.setTextSize(14);
                swatch.setGravity(Gravity.CENTER); swatch.setBackground(round(SURFACE2,16));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(58),1); lp.setMargins(dp(3),dp(3),dp(3),dp(3));
                line.addView(swatch,lp); swatch.setOnClickListener(v->{prefs.edit().putInt("text_color",c).apply();applyChanges();showPage(2);});
            }
            body.addView(line);
        }
        addSection(body,"WARNA KUSTOM");
        addRow(body,"＋","Masukkan kode warna","Format HEX, contoh #FFFFFF","›",()->customColorDialog());
        addRow(body,"↺","Gunakan Warna Default","Kembali ke warna bawaan sistem","›",()->{prefs.edit().putInt("text_color",0).apply();applyChanges();showPage(2);});
        TextView note=label("Warna diterapkan pada teks judul banner yang dikenali oleh hook.",12,MUTED,false);
        note.setPadding(dp(4),dp(12),dp(4),0); body.addView(note);
    }

    private void buildFonts() {
        ScrollView scroll=pageScroll(); LinearLayout body=bodyOf(scroll);
        addPageHeading(body,"Font","Pilih font untuk judul banner");
        addSection(body,"FONT");
        String[] fonts={"Default","Roboto","Sans Serif"};
        for(String f:fonts){
            addRow(body,"Aa",f,f.equals("Default")?"Gunakan font bawaan XOS":"Font sistem Android",prefs.getBoolean("use_font",false)?"":"›",()->{
                if(f.equals("Default")){new File(getFilesDir(),"font").delete();prefs.edit().putBoolean("use_font",false).apply();applyChanges();showPage(3);}
                else new AlertDialog.Builder(this).setTitle("Font sistem").setMessage("Font sistem tambahan belum disediakan sebagai file. Pilih file TTF/OTF untuk memakai font kustom.").setPositiveButton("Pilih TTF/OTF",(d,w)->fontPicker.launch(new String[]{"font/ttf","font/otf","application/octet-stream"})).setNegativeButton("Batal",null).show();
            });
        }
        addRow(body,"＋","Impor Font TTF / OTF","Gunakan file font dari penyimpanan","›",()->fontPicker.launch(new String[]{"font/ttf","font/otf","application/octet-stream"}));
        if(prefs.getBoolean("use_font",false)) addRow(body,"✓","Font Kustom Aktif","Ketuk untuk mengganti font","›",()->fontPicker.launch(new String[]{"font/ttf","font/otf","application/octet-stream"}));
        addRow(body,"↺","Hapus Font Kustom","Kembali ke font default","›",()->{new File(getFilesDir(),"font").delete();prefs.edit().putBoolean("use_font",false).apply();applyChanges();showPage(3);});
    }

    private void buildAbout() {
        ScrollView scroll=pageScroll(); LinearLayout body=bodyOf(scroll);
        LinearLayout hero=column(); hero.setGravity(Gravity.CENTER); hero.setPadding(0,dp(24),0,dp(24));
        TextView logo=label("☾",42,TEXT,true); logo.setGravity(Gravity.CENTER); logo.setBackground(round(0xFF26384C,22));
        hero.addView(logo,new LinearLayout.LayoutParams(dp(76),dp(76)));
        TextView name=label("TsukiBanner",21,TEXT,true); name.setPadding(0,dp(10),0,0); hero.addView(name);
        hero.addView(label("Customize your XOS banner",13,MUTED,false));
        hero.addView(label("Version 2.1",12,MUTED,false));
        body.addView(hero);
        addSection(body,"INFORMASI");
        addRow(body,"⌘","GitHub","github.com/brianznz/TsukiBanner","›",()->openUrl("https://github.com/brianznz/TsukiBanner"));
        addRow(body,"ⓘ","Lisensi","MIT License","›",()->new AlertDialog.Builder(this).setTitle("MIT License").setMessage("TsukiBanner didistribusikan dengan lisensi MIT.").setPositiveButton("OK",null).show());
        addRow(body,"✓","Status Modul","Pastikan aktif di LSPosed","›",()->new AlertDialog.Builder(this).setTitle("Status").setMessage("Aplikasi ini memerlukan LSPosed dengan scope com.android.settings.").setPositiveButton("OK",null).show());
        TextView foot=label("Dibuat untuk kustomisasi XOS.",12,MUTED,false); foot.setGravity(Gravity.CENTER); foot.setPadding(0,dp(24),0,dp(12)); body.addView(foot);
    }

    private void showImagePage() {
        currentPage=0;
        content.removeAllViews();
        ScrollView scroll=pageScroll(); LinearLayout body=bodyOf(scroll);
        addPageHeading(body,"Pilih Gambar","Pilih gambar banner dari perangkat");
        addRow(body,"▧","Pilih dari Galeri","Foto, GIF, atau WebP","›",()->imagePicker.launch(new String[]{"image/*"}));
        addRow(body,"↺","Hapus Gambar Kustom","Gunakan tampilan bawaan XOS","›",()->{new File(getFilesDir(),"light").delete();applyChanges();showPage(0);});
        addSection(body,"FORMAT DIDUKUNG");
        body.addView(label("PNG, JPG, GIF, dan WebP. GIF/WebP animasi didukung oleh pemuat gambar Android.",13,MUTED,false));
    }

    private void addPageHeading(LinearLayout body,String title,String subtitle) {
        TextView t=label(title,20,TEXT,true); t.setPadding(dp(2),dp(10),0,dp(3)); body.addView(t);
        body.addView(label(subtitle,12,MUTED,false));
    }
    private void addSection(LinearLayout body,String text) {
        TextView t=label(text,11,BLUE,true); t.setPadding(dp(4),dp(18),0,dp(8)); body.addView(t);
    }
    private LinearLayout card(LinearLayout parent) {
        LinearLayout c=column(); c.setPadding(dp(14),dp(12),dp(14),dp(12)); c.setBackground(round(SURFACE,18));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(7); parent.addView(c,lp); return c;
    }
    private void addLabel(LinearLayout parent,String title,String sub) {
        parent.addView(label(title,15,TEXT,true)); parent.addView(label(sub,12,MUTED,false));
    }
    private void addRow(LinearLayout parent,String icon,String title,String sub,String value,Runnable action) {
        LinearLayout c=card(parent); c.setOrientation(LinearLayout.HORIZONTAL); c.setGravity(Gravity.CENTER_VERTICAL);
        TextView ic=label(icon,21,BLUE,true); ic.setGravity(Gravity.CENTER); ic.setBackground(round(SURFACE2,16));
        c.addView(ic,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout labels=column(); labels.setPadding(dp(12),0,dp(6),0);
        labels.addView(label(title,14,TEXT,true)); labels.addView(label(sub,11,MUTED,false));
        c.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        TextView val=label(value,14,MUTED,true); c.addView(val);
        c.setOnClickListener(v->action.run());
    }
    private void addSwitchRow(LinearLayout parent,String title,String sub,String key) {
        LinearLayout c=card(parent); c.setOrientation(LinearLayout.HORIZONTAL); c.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout labels=column(); labels.addView(label(title,14,TEXT,true)); labels.addView(label(sub,11,MUTED,false));
        c.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        Switch sw=new Switch(this); sw.setChecked(prefs.getBoolean(key,false));
        sw.setButtonTintList(android.content.res.ColorStateList.valueOf(BLUE));
        sw.setOnCheckedChangeListener((b,on)->{prefs.edit().putBoolean(key,on).apply();applyChanges();});
        c.addView(sw);
    }

    private void editTitle() {
        EditText input=new EditText(this); input.setSingleLine(true); input.setText(prefs.getString("custom_title",""));
        input.setHint("XOS"); input.setTextColor(TEXT);
        new AlertDialog.Builder(this).setTitle("Teks Kustom").setView(input)
            .setNegativeButton("Batal",null)
            .setNeutralButton("Default",(d,w)->{prefs.edit().putString("custom_title","").apply();applyChanges();showPage(0);})
            .setPositiveButton("Simpan",(d,w)->{prefs.edit().putString("custom_title",input.getText().toString().trim()).apply();applyChanges();showPage(0);}).show();
    }
    private void customColorDialog() {
        EditText input=new EditText(this); input.setSingleLine(true); input.setHint("#FFFFFF"); input.setTextColor(TEXT);
        new AlertDialog.Builder(this).setTitle("Kode Warna HEX").setView(input)
            .setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
                try { String raw=input.getText().toString().trim(); if(!raw.startsWith("#"))raw="#"+raw;
                    int color=Color.parseColor(raw); prefs.edit().putInt("text_color",color).apply(); applyChanges(); showPage(2);
                } catch(Exception e){new AlertDialog.Builder(this).setMessage("Kode warna tidak valid.").setPositiveButton("OK",null).show();}
            }).show();
    }
    private void confirmReset() {
        new AlertDialog.Builder(this).setTitle("Reset Pengaturan?")
            .setMessage("Pengaturan teks, warna, font, dan tinggi banner akan dikembalikan ke awal. Gambar banner tidak dihapus.")
            .setNegativeButton("Batal",null).setPositiveButton("Reset",(d,w)->{
                prefs.edit().clear().apply(); new File(getFilesDir(),"font").delete(); applyChanges(); showPage(0);
            }).show();
    }
    private void copySelected(Uri uri,String name) {
        try(InputStream in=getContentResolver().openInputStream(uri); OutputStream out=new FileOutputStream(new File(getFilesDir(),name))) {
            if(in==null)throw new IOException("File tidak dapat dibuka");
            byte[] buf=new byte[8192]; int n; while((n=in.read(buf))>0)out.write(buf,0,n);
            applyChanges(); showPage(0);
        } catch(Exception e){message("Gagal membaca gambar: "+e.getMessage());}
    }
    private void copyFont(Uri uri) {
        File target=new File(getFilesDir(),"font");
        try(InputStream in=getContentResolver().openInputStream(uri); OutputStream out=new FileOutputStream(target)) {
            if(in==null)throw new IOException("File tidak dapat dibuka");
            byte[] buf=new byte[8192]; int n; while((n=in.read(buf))>0)out.write(buf,0,n);
            Typeface.createFromFile(target);
            prefs.edit().putBoolean("use_font",true).apply(); applyChanges(); showPage(3);
        } catch(Exception e){target.delete();message("Font tidak valid: "+e.getMessage());}
    }
    private void updatePreview() {
        if(previewImage==null)return;
        File f=new File(getFilesDir(),"light");
        try { if(f.exists()) previewImage.setImageDrawable(Images.load(f)); else previewImage.setImageDrawable(null); }
        catch(Exception ignored){}
        String custom=prefs.getString("custom_title","");
        previewTitle.setText(custom.isEmpty()?"XOS":custom);
        int color=prefs.getInt("text_color",0); previewTitle.setTextColor(color==0?Color.WHITE:color);
        previewSubtitle.setVisibility(prefs.getBoolean("hide_version",false)?View.GONE:View.VISIBLE);
        if(prefs.getBoolean("use_font",false)) {
            try { previewTitle.setTypeface(Typeface.createFromFile(new File(getFilesDir(),"font"))); }
            catch(Exception ignored){}
        } else previewTitle.setTypeface(Typeface.DEFAULT_BOLD);
    }
    private void applyChanges() {
        updatePreview();
        if(status!=null)status.setText("Tersimpan. Memuat ulang Settings…");
        new Thread(()->{
            try {
                Process p=new ProcessBuilder("su","-c","am force-stop com.android.settings").redirectErrorStream(true).start();
                p.waitFor();
                runOnUiThread(()->{if(status!=null)status.setText("Perubahan tersimpan. Buka kembali About phone.");});
            } catch(Exception e) {
                runOnUiThread(()->{if(status!=null)status.setText("Tersimpan. Force-stop otomatis memerlukan izin root.");});
            }
        }).start();
    }
    private void openUrl(String url) { try { startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,Uri.parse(url))); } catch(Exception e){message("Tidak dapat membuka tautan.");} }
    private void message(String s){new AlertDialog.Builder(this).setMessage(s).setPositiveButton("OK",null).show();}
    private TextView roundIcon(String s){TextView t=label(s,19,TEXT,true);t.setGravity(Gravity.CENTER);t.setBackground(round(SURFACE2,30));return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
}
