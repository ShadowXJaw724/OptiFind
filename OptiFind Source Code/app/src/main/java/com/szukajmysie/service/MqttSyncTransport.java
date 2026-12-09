package com.szukajmysie.service;

import com.szukajmysie.data.GroupAttentionPoint;
import com.szukajmysie.data.AiProposal;
import com.szukajmysie.data.GovernanceJson;
import com.szukajmysie.data.ParticipantJson;
import com.szukajmysie.data.TeamMessage;
import com.szukajmysie.data.TeamSession;
import com.szukajmysie.model.TeamGovernance;
import com.szukajmysie.model.ConnectionState;
import com.szukajmysie.model.Participant;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MqttSyncTransport implements SyncTransport {

    private final String brokerUri;
    private final String teamId;
    private final String selfId;
    private final String selfName;

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Map<String, Participant> remote = new ConcurrentHashMap<>();

    public interface ProposalListener { void onProposal(AiProposal ap); }
    private volatile ProposalListener proposalListener;
    public void setProposalListener(ProposalListener pl) { this.proposalListener = pl; }
    public interface ChatListener { void onMessage(TeamMessage m); }
    private volatile ChatListener chatListener;
    public void setChatListener(ChatListener cl) { this.chatListener = cl; }
    public interface PointListener { void onPointUpdated(GroupAttentionPoint ap); }
    private volatile PointListener pointListener;
    private volatile SyncService.SyncListener listener;
    private MqttClient client;

    public MqttSyncTransport(String brokerUri, String teamId, String selfId, String selfName) {
        this.brokerUri = brokerUri;
        this.teamId = teamId;
        this.selfId = selfId;
        this.selfName = selfName;
    }

    @Override
    public void setSyncListener(SyncService.SyncListener listener) {
        this.listener = listener;
    }

    @Override
    public void connect() {
        io.execute(() -> {
            try {
                if (client == null) {
                    client = new MqttClient(brokerUri, "optifind-" + selfId, new MemoryPersistence());
                    client.setCallback(new MqttCallbackExtended() {
                        @Override
                        public void connectComplete(boolean reconnect, String serverURI) {
                            subscribeTeam();
                            if (TeamSession.governance != null && TeamSession.governance.isLeader(selfId)) publishGovernance(TeamSession.governance);
                        }

                        @Override
                        public void connectionLost(Throwable cause) {
                        }

                        @Override
                        public void messageArrived(String topic, MqttMessage message) {
                            handleIncoming(topic, message);
                        }

                        @Override
                        public void deliveryComplete(IMqttDeliveryToken token) {
                        }
                    });
                }
                if (client.isConnected()) return;

                MqttConnectOptions opts = new MqttConnectOptions();
                opts.setAutomaticReconnect(true);
                opts.setCleanSession(true);
                opts.setConnectionTimeout(10);
                opts.setKeepAliveInterval(30);

                Participant offline = new Participant(selfId, selfName);
                offline.setConnectionState(ConnectionState.OFFLINE);
                byte[] willPayload = ParticipantJson.toJson(offline).getBytes(StandardCharsets.UTF_8);
                opts.setWill(stateTopic(selfId), willPayload, 1, true);

                client.connect(opts);
            } catch (Exception ignored) {
            }
        });
    }

    @Override
    public void disconnect() {
        io.execute(() -> {
            try {
                if (client != null && client.isConnected()) {
                    client.disconnect();
                }
            } catch (Exception ignored) {
            }
        });
    }

    @Override
    public void publishState(Participant self) {
        if (self == null) return;
        io.execute(() -> {
            try {
                if (client == null || !client.isConnected()) return;
                byte[] payload = ParticipantJson.toJson(self).getBytes(StandardCharsets.UTF_8);
                MqttMessage msg = new MqttMessage(payload);
                msg.setQos(0);
                msg.setRetained(true);
                client.publish(stateTopic(self.getId()), msg);
            } catch (Exception ignored) {
            }
        });
    }

    private void subscribeTeam() {
        try {
            client.subscribe("optifind/teams/" + teamId + "/participants/+/state", 0);
            client.subscribe("optifind/teams/" + teamId + "/points/+", 1);
            client.subscribe("optifind/teams/" + teamId + "/governance", 1);
            client.subscribe("optifind/teams/" + teamId + "/proposals/+", 1);
            client.subscribe("optifind/teams/" + teamId + "/chat/all", 1);
            client.subscribe("optifind/teams/" + teamId + "/chat/dm/+", 1);
        } catch (Exception ignored) {
        }
    }

    public void setPointListener(PointListener pl) { this.pointListener = pl; }
    private void handleIncoming(String topic, MqttMessage message) {
        try {
            String raw = new String(message.getPayload(), StandardCharsets.UTF_8);
            if (topic.endsWith("/governance")) { if (!raw.isEmpty()) { TeamGovernance next = GovernanceJson.fromJson(raw); if (next.supersedes(TeamSession.governance)) TeamSession.governance = next; } return; }
            if (topic.contains("/proposals/")) { ProposalListener pl = proposalListener; TeamGovernance g = TeamSession.governance; if (pl != null && !raw.isEmpty() && g != null && g.isLeader(selfId) && g.getAiMode() == TeamGovernance.AiMode.MODERATED) { AiProposal ap = AiProposal.fromJson(raw); if (!ap.isExpired(System.currentTimeMillis())) pl.onProposal(ap); } return; }
            if (topic.contains("/chat/")) { ChatListener cl = chatListener; if (cl != null && !raw.isEmpty()) { TeamMessage tm = TeamMessage.fromJson(raw); if (!selfId.equals(tm.fromId) && (tm.toId.isEmpty() || selfId.equals(tm.toId))) cl.onMessage(tm); } return; }
            if (topic.contains("/points/")) { PointListener pl = pointListener; if (pl != null && !raw.isEmpty()) pl.onPointUpdated(GroupAttentionPoint.fromJson(raw)); return; }
            Participant p = ParticipantJson.fromJson(raw);
            if (selfId.equals(p.getId())) return;
            remote.put(p.getId(), p);
            SyncService.SyncListener l = listener;
            if (l != null) {
                l.onParticipantsUpdated(new ArrayList<>(remote.values()));
            }
        } catch (Exception ignored) {
        }
    }

    private String stateTopic(String participantId) {
        return "optifind/teams/" + teamId + "/participants/" + participantId + "/state";
    }

    public void publishPoint(GroupAttentionPoint ap) {
        if (ap == null) return;
        io.execute(() -> {
            try {
                if (client == null || !client.isConnected()) return;
                MqttMessage msg = new MqttMessage(ap.toJson().getBytes(StandardCharsets.UTF_8));
                msg.setQos(1);
                msg.setRetained(true);
                client.publish("optifind/teams/" + teamId + "/points/" + ap.id, msg);
            } catch (Exception ignored) {}
        });
    }

    public void publishGovernance(TeamGovernance g) {
        if (g == null) return;
        io.execute(() -> {
            try {
                if (client == null || !client.isConnected()) return;
                MqttMessage msg = new MqttMessage(GovernanceJson.toJson(g).getBytes(StandardCharsets.UTF_8));
                msg.setQos(1);
                msg.setRetained(true);
                client.publish("optifind/teams/" + teamId + "/governance", msg);
            } catch (Exception ignored) {}
        });
    }

    public void publishChat(TeamMessage tm) {
        if (tm == null) return;
        io.execute(() -> {
            try {
                if (client == null || !client.isConnected()) return;
                String sub = tm.toId.isEmpty() ? "chat/all" : "chat/dm/" + (tm.fromId.compareTo(tm.toId) <= 0 ? tm.fromId + "__" + tm.toId : tm.toId + "__" + tm.fromId);
                MqttMessage msg = new MqttMessage(tm.toJson().getBytes(StandardCharsets.UTF_8));
                msg.setQos(1);
                msg.setRetained(false);
                client.publish("optifind/teams/" + teamId + "/" + sub, msg);
            } catch (Exception ignored) {}
        });
    }
}