package com.szukajmysie.data;
import com.szukajmysie.model.TeamGovernance;
import org.json.*;
import java.util.*;
public final class GovernanceJson {
    private GovernanceJson() {}
    public static String toJson(TeamGovernance g) throws JSONException {
        return new JSONObject().put("teamId", g.getTeamId()).put("epoch", g.getEpoch())
            .put("leaderId", g.getLeaderId()).put("deputyIds", new JSONArray(g.getDeputyIds()))
            .put("aiMode", g.getAiMode().name()).put("updatedBy", g.getUpdatedBy())
            .put("updatedAt", g.getUpdatedAt()).toString();
    }
    public static TeamGovernance fromJson(String raw) throws JSONException {
        JSONObject o = new JSONObject(raw);
        List<String> deps = new ArrayList<>();
        JSONArray a = o.optJSONArray("deputyIds");
        if (a != null) for (int i = 0; i < a.length(); i++) deps.add(a.getString(i));
        TeamGovernance.AiMode m = "OFF".equals(o.optString("aiMode")) ? TeamGovernance.AiMode.OFF : TeamGovernance.AiMode.MODERATED;
        return new TeamGovernance(o.getString("teamId"), o.getLong("epoch"), o.getString("leaderId"), deps, m, o.optString("updatedBy", ""), o.optLong("updatedAt", 0L));
    }
}