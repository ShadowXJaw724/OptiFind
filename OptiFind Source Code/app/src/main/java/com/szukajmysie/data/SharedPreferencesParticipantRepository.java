package com.szukajmysie.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.szukajmysie.model.ConnectionState;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Resource;
import com.szukajmysie.model.ResourceType;
import com.szukajmysie.model.Role;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SharedPreferencesParticipantRepository implements ParticipantRepository {

    private static final String PREFS_NAME = "optifind_participants_prefs";
    private static final String KEY_PREFIX = "participant_";
    private final SharedPreferences prefs;

    public SharedPreferencesParticipantRepository(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public void save(Participant participant) {
        if (participant == null || participant.getId() == null) return;
        try {
            prefs.edit().putString(KEY_PREFIX + participant.getId(), toJson(participant).toString()).apply();
        } catch (JSONException ignored) {}
    }

    @Override
    public Participant findById(String id) {
        if (id == null) return null;
        String raw = prefs.getString(KEY_PREFIX + id, null);
        if (raw == null) return null;
        try {
            return fromJson(new JSONObject(raw));
        } catch (JSONException e) {
            return null;
        }
    }

    @Override
    public List<Participant> findByTeam(String teamId) {
        List<Participant> result = new ArrayList<>();
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (!entry.getKey().startsWith(KEY_PREFIX) || !(entry.getValue() instanceof String)) continue;
            try {
                Participant p = fromJson(new JSONObject((String) entry.getValue()));
                if (teamId == null || teamId.equals(p.getTeamId()) || "dowolny_id".equals(teamId)) {
                    result.add(p);
                }
            } catch (JSONException ignored) {}
        }
        return result;
    }

    @Override
    public void delete(String id) {
        if (id != null) prefs.edit().remove(KEY_PREFIX + id).apply();
    }

    private JSONObject toJson(Participant p) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", p.getId());
        json.put("name", p.getName());
        json.put("teamId", p.getTeamId());
        json.put("role", p.getRole() != null ? p.getRole().name() : Role.UCZESTNIK.name());
        json.put("batteryLevel", p.getBatteryLevel());
        json.put("visibilityRadius", p.getVisibilityRadius());
        if (p.getConnectionState() != null) json.put("connectionState", p.getConnectionState().name());
        if (p.getPosition() != null) {
            JSONObject pos = new JSONObject();
            pos.put("latitude", p.getPosition().getLatitude());
            pos.put("longitude", p.getPosition().getLongitude());
            pos.put("timestamp", p.getPosition().getTimestamp());
            json.put("position", pos);
        }
        json.put("skills", new JSONArray(p.getSkills()));
        json.put("languages", new JSONArray(p.getLanguages()));

        JSONArray resArr = new JSONArray();
        for (Resource r : p.getResources()) {
            JSONObject rObj = new JSONObject();
            rObj.put("name", r.getName());
            rObj.put("type", r.getType() != null ? r.getType().name() : ResourceType.INNE.name());
            resArr.put(rObj);
        }
        json.put("resources", resArr);
        return json;
    }

    private Participant fromJson(JSONObject json) throws JSONException {
        Participant p = new Participant(json.getString("id"), json.optString("name", "Uczestnik"));
        if (!json.isNull("teamId")) p.setTeamId(json.optString("teamId", null));
        try {
            p.setRole(Role.valueOf(json.optString("role", Role.UCZESTNIK.name())));
        } catch (IllegalArgumentException e) {
            p.setRole(Role.UCZESTNIK);
        }
        p.setBatteryLevel(json.optInt("batteryLevel", 100));
        p.setVisibilityRadius(json.optDouble("visibilityRadius", 50.0));
        if (json.has("connectionState")) {
            try { p.setConnectionState(ConnectionState.valueOf(json.getString("connectionState"))); } catch (IllegalArgumentException ignored) {}
        }
        if (json.has("position") && !json.isNull("position")) {
            JSONObject pos = json.getJSONObject("position");
            p.setPosition(new GeoPosition(pos.optDouble("latitude", 0.0), pos.optDouble("longitude", 0.0), pos.optLong("timestamp", System.currentTimeMillis())));
        }
        JSONArray skills = json.optJSONArray("skills");
        if (skills != null) {
            for (int i = 0; i < skills.length(); i++) p.getSkills().add(skills.getString(i));
        }
        JSONArray languages = json.optJSONArray("languages");
        if (languages != null) {
            for (int i = 0; i < languages.length(); i++) p.getLanguages().add(languages.getString(i));
        }
        JSONArray resources = json.optJSONArray("resources");
        if (resources != null) {
            for (int i = 0; i < resources.length(); i++) {
                JSONObject rObj = resources.getJSONObject(i);
                ResourceType rType = ResourceType.INNE;
                try { rType = ResourceType.valueOf(rObj.optString("type", "INNE")); } catch (IllegalArgumentException ignored) {}
                p.getResources().add(new Resource(rObj.optString("name", "Zasób"), rType));
            }
        }
        return p;
    }
}