#include <iostream>
#include <string>
#include <csignal>
#include <atomic>
#include <thread>
#include <chrono>
#include <sstream>
#include <iomanip>

#include <mqtt/client.h>

#include "temperature.h"

static const std::string DEFAULT_ADDRESS = "tcp://localhost:1883";
static const std::string CLIENT_ID = "storage-1";
static const std::string TOPIC = "storage/sensors/temperature";
static const int PUBLISH_INTERVAL_SEC = 10;
static const int QOS = 1;

static std::atomic<bool> running{true};

void signal_handler(int)
{
    running = false;
}

std::string make_payload(float temp)
{
    std::ostringstream oss;
    oss << "{\"value\": " << std::fixed << std::setprecision(1) << temp
        << ", \"unit\": \"celsius\"}";
    return oss.str();
}

int main(int argc, char *argv[])
{
    std::signal(SIGINT, signal_handler);
    std::signal(SIGTERM, signal_handler);

    std::string server_address = DEFAULT_ADDRESS;
    if (argc >= 2)
    {
        server_address = argv[1];
    }

    mqtt::client client(server_address, CLIENT_ID);

    mqtt::connect_options connOpts;
    connOpts.set_clean_session(true);
    connOpts.set_automatic_reconnect(true);

    try
    {
        std::cout << "Connecting to " << server_address << "...\n";
        client.connect(connOpts);
        std::cout << "Connected.\n";

        TemperatureSensor sensor;
        int seq = 0;

        while (running)
        {
            float temp = sensor.read();
            std::string payload = make_payload(temp);

            mqtt::message_ptr pubmsg = mqtt::make_message(TOPIC, payload);
            pubmsg->set_qos(QOS);

            client.publish(pubmsg);
            std::cout << "[" << (++seq) << "] Published: " << payload << "\n";

            for (int i = 0; i < PUBLISH_INTERVAL_SEC && running; ++i)
            {
                std::this_thread::sleep_for(std::chrono::seconds(1));
            }
        }

        std::cout << "Disconnecting...\n";
        client.disconnect();
        std::cout << "Done.\n";
    }
    catch (const mqtt::exception &ex)
    {
        std::cerr << "MQTT error: " << ex.what() << "\n";
        return 1;
    }

    return 0;
}
