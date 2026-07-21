package vitorcode.temperature_reader.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
public class TemperatureMessageHandler {

    private static final Logger log = LoggerFactory.getLogger(TemperatureMessageHandler.class);

    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handleMessage(Message<?> message) {
        var payload = message.getPayload().toString();
        log.info("Received from topic={} payload={}",
                message.getHeaders().get("mqtt_receivedTopic"), payload);
    }
}
