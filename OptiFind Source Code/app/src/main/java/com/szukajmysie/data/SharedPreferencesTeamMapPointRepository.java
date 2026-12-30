package com.szukajmysie.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.TeamMapPoint;
import com.szukajmysie.model.TeamMapPointType;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class SharedPreferencesTeamMapPointRepository implements TeamMapPointRepository {

    private static final String PREFS_NAME = "optifind_team_map_points_prefs";
    private static final String KEY_PREFIX = "point_";
    private final SharedPreferences prefs;

    public SharedPreferencesTeamMapPointRepository(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public void save(String teamId, TeamMapPoint point) {
        if (teamId == null || point == null) return;
        try {
            JSONObject json = new JSONObject();
            json.put("teamId", teamId);
            json.put("id", point.getId());
            json.put("lat", point.getPosition().getLatitude());
            json.put("lon", point.getPosition().getLongitude());
            json.put("ts", point.getPosition().getTimestamp());
            json.put("type", point.getType().name());
            json.put("title", point.getTitle());
            json.put("description", point.getDescription());
            json.put("createdBy", point.getCreatedBy());
            json.put("targetParticipantId", point.getTargetParticipantId());
            json.put("expiresAt", point.getExpiresAt() != null ? point.getExpiresAt().getTime() : -1L);
            json.put("active", point.isActive());
            prefs.edit().putString(KEY_PREFIX + point.getId(), json.toString()).apply();
        } catch (JSONException ignored) {}
    }

    @Override
    public TeamMapPoint findById(String id) {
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
    public List<TeamMapPoint> findByTeam(String teamId) {
        List<TeamMapPoint> list = new ArrayList<>();
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (!entry.getKey().startsWith(KEY_PREFIX) || !(entry.getValue() instanceof String)) continue;
            try {
                JSONObject json = new JSONObject((String) entry.getValue());
                if (teamId == null || teamId.equals(json.optString("teamId"))) {
                    TeamMapPoint p = fromJson(json);
                    if (p != null) list.add(p);
                }
            } catch (JSONException ignored) {}
        }
        return list;
    }

    @Override
    public List<TeamMapPoint> findVisibleTo(String teamId, String participantId) {
        List<TeamMapPoint> visible = new ArrayList<>();
        for (TeamMapPoint p : findByTeam(teamId)) {
            if (p.isVisibleTo(participantId)) visible.add(p);
        }
        return visible;
    }

    @Override
    public void delete(String id) {
        if (id != null) prefs.edit().remove(KEY_PREFIX + id).apply();
    }

    private TeamMapPoint fromJson(JSONObject json) throws JSONException {
        GeoPosition pos = new GeoPosition(json.getDouble("lat"), json.getDouble("lon"), json.optLong("ts", System.currentTimeMillis()));
        TeamMapPointType type = TeamMapPointType.valueOf(json.getString("type"));
        long exp = json.optLong("expiresAt", -1L);
        Date expiresAt = exp > 0 ? new Date(exp) : null;
        String target = json.isNull("targetParticipantId") ? null : json.optString("targetParticipantId", null);
        TeamMapPoint p = new TeamMapPoint(
                json.getString("id"),
                pos,
                type,
                json.optString("title", type.getLabel()),
                json.optString("description", ""),
                json.optString("createdBy", "1"),
                target,
                expiresAt
        );
        p.setActive(json.optBoolean("active", true));
        return p;
    }
}