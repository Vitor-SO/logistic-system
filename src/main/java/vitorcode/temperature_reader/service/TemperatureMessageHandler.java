package vitorcode.temperature_reader.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.WriteApi;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import vitorcode.temperature_reader.config.InfluxDbConfig;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
public class TemperatureMessageHandler {

    private static final Logger log = LoggerFactory.getLogger(TemperatureMessageHandler.class);

    @Autowired
    private InfluxDBClient influxDbClient;

    @Autowired
    private InfluxDbConfig influxDbConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @ServiceActivator(inputChannel = "temperatureChannel")
    public void handleTemperature(Message<?> message) {
        var payload = message.getPayload().toString();
        var topic = message.getHeaders().get("mqtt_receivedTopic");

        log.info("Received temperature from topic={} payload={}", topic, payload);

        try {
            @SuppressWarnings("unchecked")
            var json = objectMapper.readValue(payload, Map.class);
            var value = ((Number) json.get("value")).doubleValue();
            var unit = (String) json.getOrDefault("unit", "unknown");

            var point = Point.measurement("temperature")
                    .addTag("unit", unit)
                    .addField("value", value)
                    .time(Instant.now(), WritePrecision.MS);

            try (WriteApi writeApi = influxDbClient.getWriteApi()) {
                writeApi.writePoint(influxDbConfig.getBucket(), influxDbConfig.getOrg(), point);
            }

            log.debug("InfluxDB: value={} unit={}", value, unit);
        } catch (Exception e) {
            log.error("Failed to write temperature to InfluxDB: {}", e.getMessage(), e);
        }
    }

    @ServiceActivator(inputChannel = "alertChannel")
    public void handleAlert(Message<?> message) {
        var payload = message.getPayload().toString();
        var topic = message.getHeaders().get("mqtt_receivedTopic");

        log.warn("ALERT received from topic={} payload={}", topic, payload);

        try {
            @SuppressWarnings("unchecked")
            var root = objectMapper.readValue(payload, Map.class);

            var status = (String) root.getOrDefault("status", "unknown");
            @SuppressWarnings("unchecked")
            var commonLabels = (Map<String, String>) root.getOrDefault("commonLabels", Map.of());
            @SuppressWarnings("unchecked")
            var commonAnnotations = (Map<String, String>) root.getOrDefault("commonAnnotations", Map.of());

            var alertname = commonLabels.getOrDefault("alertname", "unknown");
            var unit = commonLabels.getOrDefault("unit", "unknown");
            var summary = commonAnnotations.getOrDefault("summary", "");

            @SuppressWarnings("unchecked")
            var alerts = (List<Map<String, Object>>) root.getOrDefault("alerts", List.of());

            double value = 0;
            if (!alerts.isEmpty()) {
                @SuppressWarnings("unchecked")
                var values = (Map<String, Object>) alerts.get(0).get("values");
                if (values != null && values.get("reducer") instanceof Number n) {
                    value = n.doubleValue();
                }
            }

            var point = Point.measurement("alert")
                    .addTag("alertname", alertname)
                    .addTag("status", status)
                    .addTag("unit", unit)
                    .addField("value", value)
                    .addField("summary", summary)
                    .time(Instant.now(), WritePrecision.MS);

            try (WriteApi writeApi = influxDbClient.getWriteApi()) {
                writeApi.writePoint(influxDbConfig.getBucket(), influxDbConfig.getOrg(), point);
            }

            log.warn("Alert written to InfluxDB: alertname={} status={} value={} unit={} summary={}",
                    alertname, status, value, unit, summary);
        } catch (Exception e) {
            log.error("Failed to write alert to InfluxDB: {}", e.getMessage(), e);
        }
    }
}
