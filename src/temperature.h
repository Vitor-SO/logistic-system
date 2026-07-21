#ifndef TEMPERATURE_H
#define TEMPERATURE_H

#include <random>

class TemperatureSensor {
public:
    TemperatureSensor(float initial = 25.0f, float drift = 0.5f)
        : value_(initial), drift_(drift), gen_(std::random_device{}()), dist_(-drift_, drift_) {}

    float read() {
        value_ += dist_(gen_);
        return value_;
    }

private:
    float value_;
    float drift_;
    std::mt19937 gen_;
    std::uniform_real_distribution<float> dist_;
};

#endif
