#include <WiFi.h>
#include <WiFiClientSecure.h>
#include <PubSubClient.h>
#include "DHT.h"
#include "secret.h"

#define RELAY_PIN 6
#define LIGHT_SENSOR_PIN 4
#define TEMP_SENSOR_PIN 10
#define MOIST_SENSOR_PIN 1

const char* ssid = WIFI_SSID;
const char* password = WIFI_PASS;
const char* mqtt_server = MQTT_URL;
const char* mqtt_user = user;
const char* mqtt_pass = pass;
const char* mqtt_id   = "ESP32_01";

float MOIST_THRESHOLD = 40.0;
float MOIST_THRESHOLD_MIN = 10.0;
float LIGHT_THRESHOLD = 60.0;
float TEMP_THRESHOLD = 30.0;

bool DEV_MODE = true;
bool isWatering = false;

DHT dht22(TEMP_SENSOR_PIN, DHT22);
WiFiClientSecure espClient;
PubSubClient client(espClient);
unsigned long prevMillis = 0;

void setup_wifi() {
  Serial.println("\n[WiFi] Connecting...");
  WiFi.mode(WIFI_STA);
  WiFi.begin(ssid, password);
  int retry = 0;
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
    if (++retry > 60) {
      Serial.println("\n[WiFi] Timeout. Restarting...");
      ESP.restart();
    }
  }
  Serial.println("\n[WiFi] Connected!");
  Serial.print("[WiFi] IP Address: ");
  Serial.println(WiFi.localIP());
}

void reconnect() {
  while (!client.connected()) {
    Serial.print("[MQTT] Connecting to server... ");
    if (client.connect(mqtt_id, mqtt_user, mqtt_pass)) {
      Serial.println("✅ Connected!");
      client.subscribe("app/DEV_MODE");
      client.subscribe("app/watering");
      client.subscribe("app/setLight");
      client.subscribe("app/setMoist");
      client.subscribe("app/setTemp");
    } else {
      Serial.print("❌ Failed, rc=");
      Serial.print(client.state());
      Serial.println(" -> retry in 3s");
      delay(3000);
    }
  }
}

void callback(char* topic, byte* payload, unsigned int length) {
  String msg;
  for (int i = 0; i < length; i++) msg += (char)payload[i];
  Serial.printf("[MQTT] Message arrived | Topic: %s | Data: %s\n", topic, msg.c_str());

  String t = String(topic);
  if (t == "app/DEV_MODE") DEV_MODE = (msg == "ON");
  else if (t == "app/watering") isWatering = (msg == "ON");
  else if (t == "app/setMoist") MOIST_THRESHOLD = msg.toFloat();
  else if (t == "app/setLight") LIGHT_THRESHOLD = msg.toFloat();
  else if (t == "app/setTemp") TEMP_THRESHOLD = msg.toFloat();
}

void publishData(float t, float l, float m) {
  char a[8], b[8], c[8];
  dtostrf(t, 1, 2, a);
  dtostrf(l, 1, 2, b);
  dtostrf(m, 1, 2, c);
  client.publish("esp/getTemperatureValue", a);
  client.publish("esp/getLightValue", b);
  client.publish("esp/getMoistValue", c);
  Serial.printf("[MQTT] Pub → Temp: %s | Light: %s | Moist: %s\n", a, b, c);
}

void publishWatering(const char* s) {
  client.publish("esp/getWaterPump", s);
  Serial.printf("[MQTT] Pub → Pump: %s\n", s);
}

void onWatering() {
  isWatering = true;
  digitalWrite(RELAY_PIN, HIGH);
  publishWatering("ON");
}

void offWatering() {
  isWatering = false;
  digitalWrite(RELAY_PIN, LOW);
  publishWatering("OFF");
}

void checkWatering(float t, float l, float m) {
  if (m < MOIST_THRESHOLD_MIN) { onWatering(); return; }
  if (l > LIGHT_THRESHOLD && t >= TEMP_THRESHOLD) { offWatering(); return; }
  if (m < MOIST_THRESHOLD && l > LIGHT_THRESHOLD) { onWatering(); return; }
  offWatering();
}

void setup() {
  Serial.begin(115200);
  Serial.println("\n===== ESP32 Smart Watering System =====");
  setup_wifi();
  pinMode(RELAY_PIN, OUTPUT);
  dht22.begin();

  espClient.setInsecure();  // skip SSL cert verify for HiveMQ
  client.setServer(mqtt_server, 8883);
  client.setCallback(callback);
}

void loop() {
  if (!client.connected()) reconnect();
  client.loop();

  unsigned long now = millis();
  if (!DEV_MODE && now - prevMillis >= 3000) {
    prevMillis = now;
    float t = dht22.readTemperature();
    int l = map(analogRead(LIGHT_SENSOR_PIN), 4095, 0, 0, 100);
    int m = map(analogRead(MOIST_SENSOR_PIN), 4095, 0, 0, 100);
    Serial.printf("[DATA] Temp: %.2f°C | Light: %d%% | Moist: %d%%\n", t, l, m);
    publishData(t, l, m);
    checkWatering(t, l, m);
  } else if (DEV_MODE) {
    digitalWrite(RELAY_PIN, isWatering ? HIGH : LOW);
  }
}
