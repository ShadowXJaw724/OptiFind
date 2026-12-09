package com.szukajmysie.util;
import android.content.*;
import android.net.Uri;
import com.szukajmysie.model.GeoPosition;
public final class NavigationIntents {
    private NavigationIntents() {}
    public static void openRoute(Context c, GeoPosition t, String label) {
        if (c == null || t == null) return;
        String q = Uri.encode((label == null || label.trim().isEmpty()) ? "Punkt" : label.trim());
        Uri uri = Uri.parse("geo:" + t.getLatitude() + "," + t.getLongitude() + "?q=" + t.getLatitude() + "," + t.getLongitude() + "(" + q + ")");
        c.startActivity(Intent.createChooser(new Intent(Intent.ACTION_VIEW, uri), "Wyznacz trasę"));
    }
}
