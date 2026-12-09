# OptiFind - stan (branch: mqtt-governance)
- Profil: LocalProfileStore (UUID, nazwa, skills, resources, move, min_dist_m)
- Governance: TeamGovernance + GovernanceJson (epoch, leaderId, aiMode: OFF/MODERATED)
- Punkty: GroupAttentionPoint + NavigationIntents (geo: -> zewnetrzna nawigacja)
- Czat/glos: TeamMessage, VoiceNoteRecorder (AAC 20s), VoiceNoteUploader (PUT), VoiceNotePlayer
- Telemetria: TelemetryGate + DeviceStateProvider + LocationService (30s/60s)
- MQTT: participants/+/state | points/+ | governance | proposals/+ | chat/all | chat/dm/+
- VPS: schema.sql + mqtt_to_postgis.py (na razie tylko participants)
- Brakuje: zapis points/+ i governance w mostku, skrypt AI -> proposals/+, endpoint PUT .m4a, ACL Mosquitto