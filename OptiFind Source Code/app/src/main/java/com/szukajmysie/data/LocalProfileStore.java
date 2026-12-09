package com.szukajmysie.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.UUID;

public final class LocalProfileStore {
    private static final String PREFS = "optifind_profile";
    private static final String KEY_ID = "participant_id";
    private static final String KEY_NAME = "display_name";

    private final SharedPreferences prefs;

    public LocalProfileStore(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public String getOrCreateId() {
        String id = prefs.getString(KEY_ID, null);
        if (id == null || id.isEmpty()) {
            id = "u-" + UUID.randomUUID().toString().substring(0, 8);
            prefs.edit().putString(KEY_ID, id).apply();
        }
        return id;
    }

    public boolean hasDisplayName() { String n = prefs.getString(KEY_NAME, null); return n != null && !n.trim().isEmpty(); }
    public String getDisplayName() {
        String name = prefs.getString(KEY_NAME, null);
        if (name == null || name.trim().isEmpty()) {
            String suffix = getOrCreateId().substring(2, 6).toUpperCase();
            return "Uczestnik-" + suffix;
        }
        return name;
    }

    public void setDisplayName(String name) {
        if (name == null) return;
        String clean = name.trim();
        if (!clean.isEmpty()) {
            prefs.edit().putString(KEY_NAME, clean).apply();
        }
    }

    public String getCsv(String key) { return prefs.getString(key, ""); }
    public void setCsv(String key, String csv) { prefs.edit().putString(key, csv == null ? "" : csv.trim()).apply(); }
    public void applyTo(com.szukajmysie.model.Participant p) {
        p.getSkills().clear(); p.getResources().clear();
        for (String s : getCsv("skills").split(",")) if (!s.trim().isEmpty()) p.getSkills().add(s.trim());
        String mv = getCsv("move"); if (!mv.isEmpty()) p.getSkills().add("move:" + mv);
        for (String r : getCsv("resources").split(",")) if (!r.trim().isEmpty()) p.getResources().add(new com.szukajmysie.model.Resource(r.trim(), com.szukajmysie.model.ResourceType.INNE));
    }

    public double getMinDistMeters() { return Double.longBitsToDouble(prefs.getLong("min_dist_m", 0L)); }
    public void setMinDistMeters(double m) { prefs.edit().putLong("min_dist_m", Double.doubleToRawLongBits(Math.max(0.0, m))).apply(); }
}