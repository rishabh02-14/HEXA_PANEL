package com.hexa.panel;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class HistoryActivity extends AppCompatActivity {
    DatabaseHelper db;
    LinearLayout container;
    EditText etSearch;
    String filter = "All";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);
        setContentView(R.layout.activity_history);
        container = findViewById(R.id.historyContainer);
        etSearch = findViewById(R.id.etSearchHistory);

        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { load(s.toString()); }
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.filterAll).setOnClickListener(v -> { filter = "All"; load(etSearch.getText().toString()); });
        findViewById(R.id.filterActive).setOnClickListener(v -> { filter = "Active"; load(etSearch.getText().toString()); });
        findViewById(R.id.filterExpired).setOnClickListener(v -> { filter = "Expired"; load(etSearch.getText().toString()); });
        load("");
    }

    void load(String search) {
        container.removeAllViews();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.US);
        for (LicenseModel m : db.getAllLicenses(search, filter)) {
            TextView tv = new TextView(this);
            tv.setText(m.customer + " | " + m.deviceId + " | " + m.duration + " | " + m.status() + " | Exp: " + sdf.format(new Date(m.expiresAt)));
            tv.setPadding(16,16,16,16);
            tv.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Details").setMessage(tv.getText()).setPositiveButton("OK", null).show());
            container.addView(tv);
        }
    }
}
