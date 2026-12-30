package com.hexa.panel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "hexa_panel.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE admins (id INTEGER PRIMARY KEY AUTOINCREMENT, login_id TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL)");
        db.execSQL("CREATE TABLE licenses (id INTEGER PRIMARY KEY AUTOINCREMENT, device_id TEXT NOT NULL, customer_name TEXT NOT NULL, duration TEXT NOT NULL, license_key TEXT NOT NULL, created_at TEXT NOT NULL, expires_at TEXT NOT NULL, status TEXT DEFAULT 'Active')");
        db.execSQL("CREATE TABLE sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, token TEXT NOT NULL, created_at TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS licenses");
        db.execSQL("DROP TABLE IF EXISTS sessions");
        db.execSQL("DROP TABLE IF EXISTS admins");
        onCreate(db);
    }

    public void saveAdmin(String loginId, String passwordHash) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("login_id", loginId); cv.put("password_hash", passwordHash);
        db.insertWithOnConflict("admins", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public String getAdminHash(String loginId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT password_hash FROM admins WHERE login_id = ?", new String[]{loginId});
        String hash = null; if (c.moveToFirst()) hash = c.getString(0);
        c.close(); db.close(); return hash;
    }

    public void saveLicense(String d, String c, String dur, String key, String ca, String ea) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("device_id", d); cv.put("customer_name", c); cv.put("duration", dur);
        cv.put("license_key", key); cv.put("created_at", ca); cv.put("expires_at", ea);
        db.insert("licenses", null, cv); db.close();
    }

    public int getLicenseCount(String status) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM licenses WHERE status = ?", new String[]{status});
        int n = 0; if (c.moveToFirst()) n = c.getInt(0);
        c.close(); db.close(); return n;
    }

    public void saveSession(String token) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM sessions");
        ContentValues cv = new ContentValues();
        cv.put("token", token); cv.put("created_at", String.valueOf(System.currentTimeMillis()));
        db.insert("sessions", null, cv); db.close();
    }

    public boolean hasSession() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM sessions", null);
        int n = 0; if (c.moveToFirst()) n = c.getInt(0);
        c.close(); db.close(); return n > 0;
    }

    public void clearSession() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM sessions"); db.close();
    }
}
