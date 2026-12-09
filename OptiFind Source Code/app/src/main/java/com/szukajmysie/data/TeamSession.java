package com.szukajmysie.data;
import com.szukajmysie.model.TeamGovernance;
import java.util.UUID;
public final class TeamSession {
    public static String teamId = "";
    public static String brokerUri = "tcp://10.0.2.2:1883";
    public static TeamGovernance governance;
    public static com.szukajmysie.service.MqttSyncTransport transport;
    private TeamSession() {}
    public static String newTeamCode() {
        return UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
    public static String inviteUri() {
        return "optifind://join?team=" + teamId + "&broker=" + android.net.Uri.encode(brokerUri);
    }

    public static boolean handoffLeader(String newLeaderId, String actorId) {
        if (governance == null || !governance.isLeader(actorId) || newLeaderId == null || newLeaderId.trim().isEmpty()) return false;
        governance = governance.handoffTo(newLeaderId.trim(), actorId, System.currentTimeMillis());
        if (transport != null) transport.publishGovernance(governance);
        return true;
    }
    public static boolean setAiMode(TeamGovernance.AiMode mode, String actorId) {
        if (governance == null || !governance.isLeader(actorId) || mode == null) return false;
        governance = governance.withAiMode(mode, actorId, System.currentTimeMillis());
        if (transport != null) transport.publishGovernance(governance);
        return true;
    }

    public static boolean joinFromUri(String rawUri, String selfId, String selfName) {
        if (rawUri == null) return false;
        android.net.Uri u = android.net.Uri.parse(rawUri.trim());
        String t = u.getQueryParameter("team"), b = u.getQueryParameter("broker");
        if (t == null || t.trim().isEmpty()) return false;
        if (transport != null) transport.disconnect();
        teamId = t.trim().toUpperCase();
        if (b != null && !b.trim().isEmpty()) brokerUri = b.trim();
        governance = null;
        transport = new com.szukajmysie.service.MqttSyncTransport(brokerUri, teamId, selfId, selfName);
        transport.connect();
        return true;
    }
}