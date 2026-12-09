package com.szukajmysie.data;

import com.szukajmysie.model.*;
import org.json.*;

public final class ParticipantJson {
    private ParticipantJson() {}

    public static String toJson(Participant p) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", p.getId());
        o.put("name", p.getName());
        o.put("role", p.getRole() != null ? p.getRole().name() : Role.UCZESTNIK.name());
        o.put("batteryLevel", p.getBatteryLevel());
        if (p.getConnectionState() != null) {
            o.put("connectionState", p.getConnectionState().name());
        }
        o.put("visibilityRadius", p.getVisibilityRadius());

        if (p.getPosition() != null) {
            JSONObject pos = new JSONObject();
            pos.put("latitude", p.getPosition().getLatitude());
            pos.put("longitude", p.getPosition().getLongitude());
            pos.put("timestamp", p.getPosition().getTimestamp());
            o.put("position", pos);
        }

        o.put("skills", new JSONArray(p.getSkills()));
        o.put("languages", new JSONArray(p.getLanguages()));

        JSONArray res = new JSONArray();
        for (Resource r : p.getResources()) {
            JSONObject ro = new JSONObject();
            ro.put("name", r.getName());
            ro.put("type", (r.getType() != null ? r.getType() : ResourceType.INNE).name());
            res.put(ro);
        }
        o.put("resources", res);
        return o.toString();
    }

    public static Participant fromJson(String raw) throws JSONException {
        JSONObject o = new JSONObject(raw);
        Participant p = new Participant(o.getString("id"), o.getString("name"));
        p.setRole(parseEnum(Role.class, o.optString("role", null), Role.UCZESTNIK));
        p.setBatteryLevel(o.optInt("batteryLevel", 0));
        p.setConnectionState(parseEnum(ConnectionState.class, o.optString("connectionState", null), null));
        p.setVisibilityRadius(o.optDouble("visibilityRadius", 0d));

        JSONObject pos = o.optJSONObject("position");
        if (pos != null) {
            p.setPosition(new GeoPosition(
                    pos.getDouble("latitude"),
                    pos.getDouble("longitude"),
                    pos.getLong("timestamp")
            ));
        }

        copyStrings(o.optJSONArray("skills"), p.getSkills());
        copyStrings(o.optJSONArray("languages"), p.getLanguages());

        JSONArray res = o.optJSONArray("resources");
        if (res != null) {
            for (int i = 0; i < res.length(); i++) {
                JSONObject ro = res.getJSONObject(i);
                ResourceType rt = parseEnum(ResourceType.class, ro.optString("type", null), ResourceType.INNE);
                p.getResources().add(new Resource(ro.getString("name"), rt));
            }
        }
        return p;
    }

    private static void copyStrings(JSONArray arr, java.util.List<String> out) {
        if (arr == null) return;
        for (int i = 0; i < arr.length(); i++) {
            String v = arr.optString(i, null);
            if (v != null) out.add(v);
        }
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String name, E fallback) {
        if (name == null || name.isEmpty()) return fallback;
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }
}
