package com.szukajmysie.data;
import org.json.*;
public final class AiProposal {
    public final String id, kind, title, reason, payloadJson;
    public final long dataTs, expiresAt;
    public AiProposal(String id, String kind, String title, String reason, String payloadJson, long dataTs, long expiresAt) {
        this.id = id; this.kind = kind; this.title = title; this.reason = reason;
        this.payloadJson = payloadJson; this.dataTs = dataTs; this.expiresAt = expiresAt;
    }
    public boolean isExpired(long nowMs) { return expiresAt > 0 && nowMs > expiresAt; }
    public static AiProposal fromJson(String raw) throws JSONException {
        JSONObject o = new JSONObject(raw);
        return new AiProposal(o.getString("id"), o.optString("kind", "POINT"), o.optString("title", "Propozycja AI"),
            o.optString("reason", ""), o.optString("payloadJson", "{}"), o.optLong("dataTs", 0L), o.optLong("expiresAt", 0L));
    }
}