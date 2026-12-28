package com.tsuki.banner;

import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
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

    // Gambar disalin dulu ke cache app, lalu dipindahkan dengan root di mount namespace global
    private void saveBanner(Uri uri) {
        setStatus("Menyimpan...");
        new Thread(() -> {
            try {
                File tmp = new File(getCacheDir(), "banner.tmp");
                try (InputStream in = getContentResolver().openInputStream(uri);
                     OutputStream out = new FileOutputStream(tmp)) {
                    if (in == null) throw new IllegalStateException("gambar tidak bisa dibaca");
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        out.write(buf, 0, n);
                    }
                }
                String dest = Config.BANNER_FILE;
                runRoot("cp " + tmp.getAbsolutePath() + " " + dest
                        + " && chown 1000:1000 " + dest
                        + " && chmod 600 " + dest,
                        "Banner tersimpan. Buka ulang About phone.");
            } catch (Exception e) {
                setStatus("Error: " + e.getMessage());
            }
        }).start();
    }

    private void resetBanner() {
        setStatus("Mengembalikan default...");
        new Thread(() -> {
            try {
                runRoot("rm -f " + Config.BANNER_FILE, "Banner dikembalikan ke default.");
            } catch (Exception e) {
                setStatus("Error: " + e.getMessage());
            }
        }).start();
    }

    // nsenter: folder data app lain tidak terlihat dari namespace app biasa
    private void runRoot(String command, String success) throws Exception {
        String full = "nsenter -t 1 -m sh -c '" + command + "' && am force-stop " + Config.TARGET_PACKAGE;
        Process p = new ProcessBuilder("su", "-c", full).redirectErrorStream(true).start();
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append('\n');
            }
        }
        int code = p.waitFor();
        setStatus(code == 0 ? success : "Gagal (kode " + code + "):\n" + output);
    }

    private void setStatus(String msg) {
        runOnUiThread(() -> status.setText(msg));
    }
}
