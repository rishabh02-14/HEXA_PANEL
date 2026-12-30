package com.hexa.panel;

import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.mindrot.jbcrypt.BCrypt;
import java.security.MessageDigest;

public class LoginActivity extends AppCompatActivity {
    EditText etPw;
    TextView tvError, tvDeviceId;
    Button btnLogin, btnCopy, btnContact;
    DatabaseHelper db;
    String deviceId;

    private static final String ADMIN_ID = "Rishabh";
    // Initial password: 02021403 (bcrypt hash generated dynamically if first run)
    private static final String INIT_HASH = "$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);
        if (db.getAdminHash(ADMIN_ID) == null) {
            String hash = BCrypt.hashpw("02021403", BCrypt.gensalt(12));
            db.saveAdmin(ADMIN_ID, hash);
        }

        if (db.hasSession()) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish(); return;
        }

        setContentView(R.layout.activity_login);
        etPw = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        tvDeviceId = findViewById(R.id.tvDeviceId);
        btnLogin = findViewById(R.id.btnLogin);
        btnCopy = findViewById(R.id.btnCopy);
        btnContact = findViewById(R.id.btnContact);

        deviceId = generateDeviceId();
        tvDeviceId.setText(deviceId);

        btnCopy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("DeviceID", deviceId));
            Toast.makeText(this, "Device ID Copied", Toast.LENGTH_SHORT).show();
        });

        btnContact.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://t.me/Ursole")));
            } catch (Exception e) {
                Toast.makeText(this, "Telegram not installed", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogin.setOnClickListener(v -> login());
    }

    String generateDeviceId() {
        try {
            String id = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(id.getBytes());
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++) sb.append(String.format("%02X", h[i]));
            String s = sb.toString();
            return "HX-" + s.substring(0,4) + "-" + s.substring(4,8) + "-" + s.substring(8,12);
        } catch (Exception e) { return "HX-7A92-4C18-B6E1"; }
    }

    void login() {
        String pw = etPw.getText().toString().trim();
        tvError.setVisibility(View.GONE);
        if (pw.isEmpty()) { showErr("Enter Activation Key"); return; }
        btnLogin.setEnabled(false);

        new Thread(() -> {
            boolean ok = false;
            try {
                String stored = db.getAdminHash(ADMIN_ID);
                if (stored != null) ok = BCrypt.checkpw(pw, stored);
            } catch (Exception ignored) {}
            boolean f = ok;
            runOnUiThread(() -> {
                if (f) {
                    db.saveSession("offline_" + System.currentTimeMillis());
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                } else {
                    btnLogin.setEnabled(true);
                    etPw.setText("");
                    showErr("Invalid Activation Key");
                }
            });
        }).start();
    }

    void showErr(String msg) { tvError.setText(msg); tvError.setVisibility(View.VISIBLE); }
}
