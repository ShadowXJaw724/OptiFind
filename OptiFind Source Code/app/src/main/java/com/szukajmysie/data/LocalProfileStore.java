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
}
