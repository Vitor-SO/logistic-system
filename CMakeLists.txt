cmake_minimum_required(VERSION 3.20)
project(storage VERSION 1.0.0 LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

find_package(PahoMqttCpp REQUIRED)

add_executable(storage src/main.cpp)
target_link_libraries(storage PahoMqttCpp::paho-mqttpp3)
