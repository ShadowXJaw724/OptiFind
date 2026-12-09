package com.szukajmysie.model;

import java.util.ArrayList;
import java.util.List;

public class TeamGovernance {
    public enum AiMode { OFF, MODERATED }

    private final String teamId;
    private final long epoch;
    private final String leaderId;
    private final List<String> deputyIds = new ArrayList<>();
    private final AiMode aiMode;
    private final String updatedBy;
    private final long updatedAt;

    public TeamGovernance(String teamId, long epoch, String leaderId,
                          List<String> deputyIds, AiMode aiMode,
                          String updatedBy, long updatedAt) {
        this.teamId = teamId;
        this.epoch = epoch;
        this.leaderId = leaderId;
        if (deputyIds != null) this.deputyIds.addAll(deputyIds);
        this.aiMode = aiMode != null ? aiMode : AiMode.MODERATED;
        this.updatedBy = updatedBy;
        this.updatedAt = updatedAt;
    }

    public boolean supersedes(TeamGovernance current) {
        if (current == null) return true;
        if (this.epoch != current.epoch) return this.epoch > current.epoch;
        return this.leaderId.compareTo(current.leaderId) < 0;
    }

    public boolean isLeader(String participantId) {
        return leaderId != null && leaderId.equals(participantId);
    }

    public TeamGovernance handoffTo(String newLeaderId, String actorId, long nowMs) {
        return new TeamGovernance(teamId, epoch + 1, newLeaderId, deputyIds, aiMode, actorId, nowMs);
    }

    public TeamGovernance withAiMode(AiMode nextMode, String actorId, long nowMs) {
        return new TeamGovernance(teamId, epoch + 1, leaderId, deputyIds, nextMode, actorId, nowMs);
    }

    public String getTeamId() { return teamId; }
    public long getEpoch() { return epoch; }
    public String getLeaderId() { return leaderId; }
    public List<String> getDeputyIds() { return deputyIds; }
    public AiMode getAiMode() { return aiMode; }
    public String getUpdatedBy() { return updatedBy; }
    public long getUpdatedAt() { return updatedAt; }
}
