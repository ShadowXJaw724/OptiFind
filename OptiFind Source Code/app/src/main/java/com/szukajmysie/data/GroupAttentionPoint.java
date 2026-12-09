package com.szukajmysie.data;
import com.szukajmysie.model.*;
import org.json.*;
public final class GroupAttentionPoint {
    public final String id;
    public final FixedPoint point;
    public final String label, notes, createdBy;
    public final long updatedAt;
    public GroupAttentionPoint(String id, FixedPoint p, String label, String notes, String by, long ts) {
        this.id = id;
        this.point = p;
        this.label = (label == null || label.trim().isEmpty()) ? "Punkt uwagi" : label.trim();
        this.notes = notes == null ? "" : notes.trim();
        this.createdBy = by;
        this.updatedAt = ts;
    }
    public String toJson() throws JSONException {
        JSONObject o = new JSONObject().put("id", id).put("title", point.getLabel())
            .put("label", label).put("notes", notes).put("createdBy", createdBy).put("updatedAt", updatedAt);
        GeoPosition g = point.getPosition();
        if (g != null) o.put("position", new JSONObject().put("latitude", g.getLatitude())
            .put("longitude", g.getLongitude()).put("timestamp", g.getTimestamp()));
        return o.toString();
    }
    public static GroupAttentionPoint fromJson(String raw) throws JSONException {
        JSONObject o = new JSONObject(raw), po = o.optJSONObject("position");
        GeoPosition g = po == null ? null : new GeoPosition(po.getDouble("latitude"), po.getDouble("longitude"), po.optLong("timestamp", 0L));
        FixedPoint fp = new FixedPoint(o.getString("id"), g, FixedPointType.INNE, o.getString("title"));
        return new GroupAttentionPoint(o.getString("id"), fp, o.optString("label", "Punkt uwagi"), o.optString("notes", ""), o.optString("createdBy", ""), o.optLong("updatedAt", 0L));
    }
}