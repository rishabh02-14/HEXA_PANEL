package com.hexa.panel;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.mindrot.jbcrypt.BCrypt;

public class LoginActivity extends AppCompatActivity {
    EditText etPw;
    TextView tvError;
    Button btnLogin;
    DatabaseHelper db;

    private static final String ADMIN_ID = "Rishabh";
    private static final String ADMIN_HASH = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);
        if (db.getAdminHash(ADMIN_ID) == null) db.saveAdmin(ADMIN_ID, ADMIN_HASH);
        if (db.hasSession()) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish(); return;
        }
        setContentView(R.layout.activity_login);
        etPw = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        btnLogin = findViewById(R.id.btnLogin);

        // CONTACT > button (Telegram)
        View btnContact = findViewById(R.id.btnContact);
        if (btnContact != null) {
            btnContact.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Ursole")));
                } catch (Exception e) {
                    Toast.makeText(this, "Telegram not installed", Toast.LENGTH_SHORT).show();
                }
            });
        }

        btnLogin.setOnClickListener(v -> login());
    }

    void login() {
        String pw = etPw.getText().toString().trim();
        tvError.setVisibility(View.GONE);
        if (pw.isEmpty()) { showErr("Enter Activation Key"); return; }
        btnLogin.setEnabled(false);

        new Thread(() -> {
            boolean ok = false;
            try {
                String storedHash = db.getAdminHash(ADMIN_ID);
                if (storedHash != null) ok = BCrypt.checkpw(pw, storedHash);
            } catch (Exception ignored) {}
            boolean finalOk = ok;
            runOnUiThread(() -> {
                if (finalOk) {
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
