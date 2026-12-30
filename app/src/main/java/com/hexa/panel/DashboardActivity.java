package com.hexa.panel;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class DashboardActivity extends AppCompatActivity {
    DatabaseHelper db;
    EditText etDeviceId, etCustomer, etSearch;
    String selectedDuration = "1 Hour";
    LinearLayout recentContainer;
    TextView tvDevices, tvActive, tvExpired;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);
        if (!db.hasSession()) { startActivity(new Intent(this, LoginActivity.class)); finish(); return; }
        setContentView(R.layout.activity_dashboard);

        etDeviceId = findViewById(R.id.etDeviceId);
        etCustomer = findViewById(R.id.etCustomer);
        etSearch = findViewById(R.id.etSearch);
        tvDevices = findViewById(R.id.tvDevicesCount);
        tvActive = findViewById(R.id.tvActiveCount);
        tvExpired = findViewById(R.id.tvExpiredCount);
        recentContainer = findViewById(R.id.recentContainer);

        findViewById(R.id.btn1Hour).setOnClickListener(v -> { selectedDuration = "1 Hour"; });
        findViewById(R.id.btn1Day).setOnClickListener(v -> { selectedDuration = "1 Day"; });
        findViewById(R.id.btn15Days).setOnClickListener(v -> { selectedDuration = "15 Days"; });
        findViewById(R.id.btn30Days).setOnClickListener(v -> { selectedDuration = "30 Days"; });
        findViewById(R.id.btnGenerate).setOnClickListener(v -> generateLicense());

        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { loadRecent(s.toString()); }
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.navHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.navCenter).setOnClickListener(v -> startActivity(new Intent(this, DialogCustomizeActivity.class)));
        findViewById(R.id.navSettings).setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.tvLogout).setOnClickListener(v -> logout());

        findViewById(R.id.cardDevices).setOnClickListener(v -> showFiltered("All"));
        findViewById(R.id.cardActive).setOnClickListener(v -> showFiltered("Active"));
        findViewById(R.id.cardExpired).setOnClickListener(v -> showFiltered("Expired"));

        updateStats(); loadRecent("");
    }

    void generateLicense() {
        String dev = etDeviceId.getText().toString().trim();
        String cust = etCustomer.getText().toString().trim();
        if (dev.isEmpty() || cust.isEmpty()) { Toast.makeText(this, "Enter Device ID and Customer Name", Toast.LENGTH_SHORT).show(); return; }
        if (db.hasActiveLicense(dev)) { Toast.makeText(this, "Active license already exists for this device", Toast.LENGTH_LONG).show(); return; }
        long now = System.currentTimeMillis();
        long expires = now + durationMillis(selectedDuration);
        String cfg = db.getConfig("dialog_primary_color","#00E5FF");
        String key = "HX-" + UUID.randomUUID().toString().substring(0,6).toUpperCase() + "-" + cfg.replace("#","");
        db.addLicense(dev, cust, selectedDuration, key, now, expires);
        Toast.makeText(this, "License Generated: " + key, Toast.LENGTH_LONG).show();
        etDeviceId.setText(""); etCustomer.setText("");
        updateStats(); loadRecent("");
    }

    long durationMillis(String d) {
        switch (d) {
            case "1 Hour": return 3600_000L;
            case "1 Day": return 86_400_000L;
            case "15 Days": return 15L*86_400_000L;
            case "30 Days": return 30L*86_400_000L;
            default: return 3600_000L;
        }
    }

    void updateStats() {
        tvDevices.setText("📱 " + db.countAll());
        tvActive.setText("✅ " + db.count("Active"));
        tvExpired.setText("⌛ " + db.count("Expired"));
    }

    void loadRecent(String search) {
        recentContainer.removeAllViews();
        List<LicenseModel> list = db.getAllLicenses(search, "All");
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.US);
        for (LicenseModel m : list) {
            TextView tv = new TextView(this);
            tv.setText(m.customer + " | " + m.deviceId + " | " + m.duration + " | " + m.status() + " | Exp: " + sdf.format(new Date(m.expiresAt)));
            tv.setPadding(16,16,16,16);
            tv.setOnClickListener(v -> showDetails(m));
            recentContainer.addView(tv);
        }
    }

    void showFiltered(String filter) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.US);
        for (LicenseModel m : db.getAllLicenses("", filter)) {
            sb.append(m.customer).append(" - ").append(m.deviceId).append(" (").append(m.duration).append(") ").append(m.status()).append(" Exp: ").append(sdf.format(new Date(m.expiresAt))).append("\n");
        }
        new AlertDialog.Builder(this).setTitle(filter + " Devices").setMessage(sb.length()==0 ? "No records" : sb.toString()).setPositiveButton("OK", null).show();
    }

    void showDetails(LicenseModel m) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.US);
        String msg = "Customer: " + m.customer + "\nDevice ID: " + m.deviceId + "\nDuration: " + m.duration + "\nStatus: " + m.status() + "\nGenerated: " + sdf.format(new Date(m.createdAt)) + "\nExpires: " + sdf.format(new Date(m.expiresAt));
        new AlertDialog.Builder(this).setTitle("Device Details").setMessage(msg).setPositiveButton("Close", null).setNeutralButton("Renew", (d, w) -> renewLicense(m)).setNegativeButton("Delete", (d, w) -> { db.deleteLicense(m.id); updateStats(); loadRecent(""); }).show();
    }

    void renewLicense(LicenseModel m) {
        long now = System.currentTimeMillis();
        long expires = now + durationMillis(m.duration);
        String key = "HX-" + UUID.randomUUID().toString().substring(0,8).toUpperCase();
        db.addLicense(m.deviceId, m.customer, m.duration, key, now, expires);
        Toast.makeText(this, "Renewed: " + key, Toast.LENGTH_SHORT).show();
        updateStats(); loadRecent("");
    }

    void logout() {
        db.clearSession();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i); finish();
    }
}
