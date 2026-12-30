package com.hexa.panel;

import android.graphics.Color;
import android.os.Bundle;
import android.text.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class DialogCustomizeActivity extends AppCompatActivity {
    DatabaseHelper db;
    EditText etTitle, etSubtitle, etColor;
    TextView tvPreviewTitle, tvPreviewSubtitle;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);
        setContentView(R.layout.activity_dialog_customize);

        etTitle = findViewById(R.id.etDialogTitle);
        etSubtitle = findViewById(R.id.etDialogSubtitle);
        etColor = findViewById(R.id.etPrimaryColor);
        tvPreviewTitle = findViewById(R.id.tvPreviewTitle);
        tvPreviewSubtitle = findViewById(R.id.tvPreviewSubtitle);

        etTitle.setText(db.getConfig("dialog_title", "HEXA PANEL"));
        etSubtitle.setText(db.getConfig("dialog_subtitle", "SECURE ACCESS"));
        etColor.setText(db.getConfig("dialog_primary_color", "#00E5FF"));
        applyPreview();

        TextWatcher tw = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { applyPreview(); }
            public void afterTextChanged(Editable s) {}
        };
        etTitle.addTextChangedListener(tw);
        etSubtitle.addTextChangedListener(tw);
        etColor.addTextChangedListener(tw);

        findViewById(R.id.btnSaveDialog).setOnClickListener(v -> {
            db.setConfig("dialog_title", etTitle.getText().toString());
            db.setConfig("dialog_subtitle", etSubtitle.getText().toString());
            db.setConfig("dialog_primary_color", etColor.getText().toString());
            Toast.makeText(this, "Dialog customization saved", Toast.LENGTH_SHORT).show();
        });
    }

    void applyPreview() {
        tvPreviewTitle.setText(etTitle.getText().toString());
        tvPreviewSubtitle.setText(etSubtitle.getText().toString());
        try { tvPreviewTitle.setTextColor(Color.parseColor(etColor.getText().toString())); } catch (Exception ignored) {}
    }
}
