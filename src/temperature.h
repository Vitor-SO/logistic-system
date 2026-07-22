#ifndef TEMPERATURE_H
#define TEMPERATURE_H

#include <random>

class TemperatureSensor
{
public:
    TemperatureSensor(float initial = 25.0f, float drift = 2.0f)
        : value_(initial), drift_(drift), gen_(std::random_device{}()) {}

    float read()
    {
        std::normal_distribution<float> dist(0.0f, 1.0f);
        value_ += drift_ + dist(gen_);
        return value_;
    }

private:
    float value_;
    float drift_;
    std::mt19937 gen_;
};

#endif
