package com.hexa.panel;

public class LicenseModel {
    public int id;
    public String deviceId, customer, duration, licenseKey;
    public long createdAt, expiresAt;

    public LicenseModel(int id, String deviceId, String customer, String duration,
                        String licenseKey, long createdAt, long expiresAt) {
        this.id = id; this.deviceId = deviceId; this.customer = customer;
        this.duration = duration; this.licenseKey = licenseKey;
        this.createdAt = createdAt; this.expiresAt = expiresAt;
    }

    public boolean isActive() { return expiresAt > System.currentTimeMillis(); }
    public String status() { return isActive() ? "Active" : "Expired"; }
}
