package com.hexa.panel;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.*;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "hexa_panel.db";
    private static final int DB_VERSION = 2;

    public DatabaseHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE admins (id INTEGER PRIMARY KEY AUTOINCREMENT, login_id TEXT UNIQUE, password_hash TEXT)");
        db.execSQL("CREATE TABLE licenses (id INTEGER PRIMARY KEY AUTOINCREMENT, device_id TEXT NOT NULL, customer_name TEXT NOT NULL, duration TEXT NOT NULL, license_key TEXT NOT NULL, created_at INTEGER NOT NULL, expires_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, token TEXT, created_at INTEGER)");
        db.execSQL("CREATE TABLE config (key TEXT PRIMARY KEY, value TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) db.execSQL("CREATE TABLE IF NOT EXISTS config (key TEXT PRIMARY KEY, value TEXT)");
    }

    public void saveAdmin(String id, String hash) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("login_id", id); cv.put("password_hash", hash);
        db.insertWithOnConflict("admins", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public String getAdminHash(String id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT password_hash FROM admins WHERE login_id=?", new String[]{id});
        String h = c.moveToFirst() ? c.getString(0) : null;
        c.close(); db.close(); return h;
    }

    public void updateAdminPassword(String id, String newHash) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("password_hash", newHash);
        db.update("admins", cv, "login_id=?", new String[]{id});
        db.close();
    }

    public void saveSession(String token) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM sessions");
        ContentValues cv = new ContentValues();
        cv.put("token", token); cv.put("created_at", System.currentTimeMillis());
        db.insert("sessions", null, cv);
        db.close();
    }

    public boolean hasSession() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM sessions", null);
        boolean has = c.moveToFirst() && c.getInt(0) > 0;
        c.close(); db.close(); return has;
    }

    public void clearSession() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM sessions");
        db.close();
    }

    public long addLicense(String devId, String customer, String duration, String key, long createdAt, long expiresAt) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("device_id", devId); cv.put("customer_name", customer);
        cv.put("duration", duration); cv.put("license_key", key);
        cv.put("created_at", createdAt); cv.put("expires_at", expiresAt);
        long id = db.insert("licenses", null, cv);
        db.close(); return id;
    }

    public boolean hasActiveLicense(String devId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM licenses WHERE device_id=? AND expires_at>?",
                new String[]{devId, String.valueOf(System.currentTimeMillis())});
        boolean exists = c.moveToFirst() && c.getInt(0) > 0;
        c.close(); db.close(); return exists;
    }

    public List<LicenseModel> getAllLicenses(String search, String filter) {
        List<LicenseModel> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String q = "SELECT * FROM licenses WHERE (customer_name LIKE ? OR device_id LIKE ?)";
        if ("Active".equals(filter)) q += " AND expires_at > " + System.currentTimeMillis();
        else if ("Expired".equals(filter)) q += " AND expires_at <= " + System.currentTimeMillis();
        q += " ORDER BY created_at DESC";
        Cursor c = db.rawQuery(q, new String[]{"%" + search + "%", "%" + search + "%"});
        while (c.moveToNext()) {
            list.add(new LicenseModel(c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getLong(5), c.getLong(6)));
        }
        c.close(); db.close(); return list;
    }

    public int count(String filter) {
        SQLiteDatabase db = getReadableDatabase();
        String q = "SELECT COUNT(*) FROM licenses";
        if ("Active".equals(filter)) q += " WHERE expires_at > " + System.currentTimeMillis();
        else if ("Expired".equals(filter)) q += " WHERE expires_at <= " + System.currentTimeMillis();
        Cursor c = db.rawQuery(q, null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close(); db.close(); return n;
    }

    public int countAll() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM licenses", null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close(); db.close(); return n;
    }

    public void deleteLicense(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("licenses", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void setConfig(String key, String value) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("key", key); cv.put("value", value);
        db.insertWithOnConflict("config", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public String getConfig(String key, String def) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT value FROM config WHERE key=?", new String[]{key});
        String v = c.moveToFirst() ? c.getString(0) : def;
        c.close(); db.close(); return v;
    }
}
