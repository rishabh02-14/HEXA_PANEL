package com.hexa.panel;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class DashboardActivity extends AppCompatActivity {
    DatabaseHelper db;
    EditText etDeviceId, etCustomer;
    String selectedDuration = "1 Hour";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);
        if (!db.hasSession()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish(); return;
        }
        setContentView(R.layout.activity_dashboard);
        etDeviceId = findViewById(R.id.etDeviceId);
        etCustomer = findViewById(R.id.etCustomer);

        findViewById(R.id.btn1Hour).setOnClickListener(v -> selectedDuration = "1 Hour");
        findViewById(R.id.btn1Day).setOnClickListener(v -> selectedDuration = "1 Day");
        findViewById(R.id.btn15Days).setOnClickListener(v -> selectedDuration = "15 Days");
        findViewById(R.id.btn30Days).setOnClickListener(v -> selectedDuration = "30 Days");
        findViewById(R.id.btnGenerate).setOnClickListener(v -> generateLicense());
        findViewById(R.id.tvLogout).setOnClickListener(v -> logout());

        updateStats();
    }

    void generateLicense() {
        String dev = etDeviceId.getText().toString().trim();
        String cust = etCustomer.getText().toString().trim();
        if (dev.isEmpty() || cust.isEmpty()) {
            Toast.makeText(this, "Enter Device ID and Customer Name", Toast.LENGTH_SHORT).show();
            return;
        }
        long now = System.currentTimeMillis();
        long expires = now + durationMillis(selectedDuration);
        String key = "HX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        db.saveLicense(dev, cust, selectedDuration, key,
                sdf.format(new Date(now)), sdf.format(new Date(expires)));
        Toast.makeText(this, "License Generated: " + key, Toast.LENGTH_LONG).show();
        etDeviceId.setText(""); etCustomer.setText("");
        updateStats();
    }

    long durationMillis(String d) {
        switch (d) {
            case "1 Hour": return 3600_000L;
            case "1 Day": return 86_400_000L;
            case "15 Days": return 15L * 86_400_000L;
            case "30 Days": return 30L * 86_400_000L;
            default: return 3600_000L;
        }
    }

    void updateStats() {
        int total = db.getLicenseCount("Active") + db.getLicenseCount("Expired");
        ((TextView) findViewById(R.id.tvDevicesCount)).setText("📱 " + total);
        ((TextView) findViewById(R.id.tvActiveCount)).setText("✅ " + db.getLicenseCount("Active"));
        ((TextView) findViewById(R.id.tvExpiredCount)).setText("⌛ " + db.getLicenseCount("Expired"));
    }

    void logout() {
        db.clearSession();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i); finish();
    }
}
