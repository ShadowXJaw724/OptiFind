package com.szukajmysie.service;
import android.content.Context;
import android.net.*;
import android.os.BatteryManager;
import com.szukajmysie.model.ConnectionState;
public class DeviceStateProvider {
    private final Context ctx;
    public DeviceStateProvider() { this(null); }
    public DeviceStateProvider(Context ctx) { this.ctx = ctx == null ? null : ctx.getApplicationContext(); }
    public int getBatteryLevel() {
        if (ctx == null) return 100;
        BatteryManager bm = (BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
        return bm == null ? 100 : Math.max(0, Math.min(100, bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)));
    }
    public ConnectionState getConnectionState() {
        if (ctx == null) return ConnectionState.ONLINE;
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkCapabilities nc = cm == null ? null : cm.getNetworkCapabilities(cm.getActiveNetwork());
        return nc != null && nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ? ConnectionState.ONLINE : ConnectionState.OFFLINE;
    }
}