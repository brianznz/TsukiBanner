package com.tsuki.banner;

import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {

    private TextView status;

    private final ActivityResultLauncher<String> picker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) saveBanner(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        status = findViewById(R.id.status);

        findViewById(R.id.btn_pick).setOnClickListener(v -> picker.launch("image/*"));
        findViewById(R.id.btn_reset).setOnClickListener(v -> resetBanner());
    }

    // Menyalin isi gambar ke file tujuan lewat root (su), lalu restart Settings
    private void saveBanner(Uri uri) {
        setStatus("Menyimpan...");
        new Thread(() -> {
            String cmd = "cat > " + Config.BANNER_FILE
                    + " && chown 1000:1000 " + Config.BANNER_FILE
                    + " && chmod 600 " + Config.BANNER_FILE
                    + " && am force-stop " + Config.TARGET_PACKAGE;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IllegalStateException("gambar tidak bisa dibaca");

                Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
                try (OutputStream out = p.getOutputStream()) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        out.write(buf, 0, n);
                    }
                }

                int code = p.waitFor();
                setStatus(code == 0
                        ? "Banner tersimpan. Buka ulang About phone."
                        : "Gagal. Root (su) ditolak atau error " + code);
            } catch (Exception e) {
                setStatus("Error: " + e.getMessage());
            }
        }).start();
    }

    private void resetBanner() {
        setStatus("Mengembalikan default...");
        new Thread(() -> {
            try {
                Process p = Runtime.getRuntime().exec(new String[]{"su", "-c",
                        "rm -f " + Config.BANNER_FILE + " && am force-stop " + Config.TARGET_PACKAGE});
                int code = p.waitFor();
                setStatus(code == 0
                        ? "Banner dikembalikan ke default."
                        : "Gagal reset, error " + code);
            } catch (Exception e) {
                setStatus("Error: " + e.getMessage());
            }
        }).start();
    }

    private void setStatus(String msg) {
        runOnUiThread(() -> status.setText(msg));
    }
}
