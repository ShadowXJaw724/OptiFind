import json, os, psycopg2, paho.mqtt.client as mqtt
db = psycopg2.connect(os.environ["DATABASE_URL"]); db.autocommit = True
def on_msg(c, u, m):
    parts = m.topic.split("/")
    if len(parts) != 6 or not m.payload: return
    d = json.loads(m.payload.decode()); pos = d.get("position") or {}
    lon, lat, ts = pos.get("longitude"), pos.get("latitude"), pos.get("timestamp")
    with db.cursor() as cur:
        cur.execute("""INSERT INTO participants(team_id,id,name,role,position,position_ts_ms,battery_level,connection_state,visibility_radius,skills,languages,resources)
        VALUES(%s,%s,%s,%s,CASE WHEN %s IS NULL THEN NULL ELSE ST_SetSRID(ST_MakePoint(%s,%s),4326)::geography END,%s,%s,%s,%s,%s,%s,%s::jsonb)
        ON CONFLICT(team_id,id) DO UPDATE SET name=EXCLUDED.name,role=EXCLUDED.role,position=COALESCE(EXCLUDED.position,participants.position),
        position_ts_ms=COALESCE(EXCLUDED.position_ts_ms,participants.position_ts_ms),battery_level=EXCLUDED.battery_level,
        connection_state=EXCLUDED.connection_state,visibility_radius=EXCLUDED.visibility_radius,skills=EXCLUDED.skills,
        languages=EXCLUDED.languages,resources=EXCLUDED.resources,updated_at=now()""",
        (parts[2], d["id"], d["name"], d.get("role","UCZESTNIK"), lon, lon, lat, ts, d.get("batteryLevel"), d.get("connectionState"), d.get("visibilityRadius",0), d.get("skills",[]), d.get("languages",[]), json.dumps(d.get("resources",[]))))
cli = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2); cli.on_message = on_msg
cli.on_connect = lambda c,u,f,rc,p: c.subscribe("optifind/teams/+/participants/+/state")
cli.connect(os.environ.get("MQTT_HOST","127.0.0.1"), 1883); cli.loop_forever()