package vitorcode.temperature_reader.config;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.messaging.MessageChannel;

@Configuration
@EnableIntegration
public class MqttConfig {

    @Value("${mqtt.host}")
    private String host;

    @Value("${mqtt.port}")
    private int port;

    @Value("${mqtt.client-id}")
    private String clientId;

    private static final String TEMPERATURE_TOPIC = "storage/sensors/temperature";
    private static final String ALERT_TOPIC = "storage/sensors/alerts/high";

    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        var factory = new DefaultMqttPahoClientFactory();
        var options = new MqttConnectOptions();
        options.setServerURIs(new String[]{"tcp://" + host + ":" + port});
        options.setCleanSession(true);
        options.setConnectionTimeout(30);
        factory.setConnectionOptions(options);
        return factory;
    }

    @Bean
    public MessageChannel temperatureChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel alertChannel() {
        return new DirectChannel();
    }

    @Bean
    public MqttPahoMessageDrivenChannelAdapter temperatureAdapter(
            MqttPahoClientFactory factory) {
        var adapter = new MqttPahoMessageDrivenChannelAdapter(
                clientId + "-temp", factory, TEMPERATURE_TOPIC);
        adapter.setOutputChannel(temperatureChannel());
        adapter.setCompletionTimeout(15000);
        return adapter;
    }

    @Bean
    public MqttPahoMessageDrivenChannelAdapter alertAdapter(
            MqttPahoClientFactory factory) {
        var adapter = new MqttPahoMessageDrivenChannelAdapter(
                clientId + "-alert", factory, ALERT_TOPIC);
        adapter.setOutputChannel(alertChannel());
        adapter.setCompletionTimeout(15000);
        return adapter;
    }
}
