package com.szukajmysie.data;
import org.json.*;
public final class TeamMessage {
    public final String id, fromId, toId, text, audioUrl;
    public final int durationMs;
    public final long ts;
    public TeamMessage(String id, String fromId, String toId, String text, String audioUrl, int durationMs, long ts) {
        this.id = id; this.fromId = fromId; this.toId = toId == null ? "" : toId;
        this.text = text == null ? "" : text; this.audioUrl = audioUrl == null ? "" : audioUrl;
        this.durationMs = Math.max(0, durationMs); this.ts = ts;
    }
    public String toJson() throws JSONException {
        return new JSONObject().put("id", id).put("fromId", fromId).put("toId", toId)
            .put("text", text).put("audioUrl", audioUrl).put("durationMs", durationMs).put("ts", ts).toString();
    }
    public static TeamMessage fromJson(String raw) throws JSONException {
        JSONObject o = new JSONObject(raw);
        return new TeamMessage(o.getString("id"), o.getString("fromId"), o.optString("toId", ""),
            o.optString("text", ""), o.optString("audioUrl", ""), o.optInt("durationMs", 0), o.optLong("ts", 0L));
    }
}