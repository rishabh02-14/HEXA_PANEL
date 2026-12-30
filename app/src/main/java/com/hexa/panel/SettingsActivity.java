package com.hexa.panel;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.mindrot.jbcrypt.BCrypt;

public class SettingsActivity extends AppCompatActivity {
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.tvChangePwd).setOnClickListener(v -> showChangePasswordDialog());
        findViewById(R.id.tvAbout).setOnClickListener(v ->
                new AlertDialog.Builder(this).setTitle("HEXA PANEL")
                        .setMessage("License Management Panel v2.0\nOffline SQLite Edition")
                        .setPositiveButton("OK", null).show());
        findViewById(R.id.tvLogoutSettings).setOnClickListener(v -> {
            db.clearSession();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i); finish();
        });
    }

    void showChangePasswordDialog() {
        EditText etNew = new EditText(this);
        etNew.setHint("Enter new Activation Key");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        new AlertDialog.Builder(this)
                .setTitle("Change Admin Password")
                .setView(etNew)
                .setPositiveButton("Update", (d, w) -> {
                    String np = etNew.getText().toString().trim();
                    if (np.length() < 4) {
                        Toast.makeText(this, "Too short", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String hash = BCrypt.hashpw(np, BCrypt.gensalt(12));
                    db.updateAdminPassword("Rishabh", hash);
                    Toast.makeText(this, "Password updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
