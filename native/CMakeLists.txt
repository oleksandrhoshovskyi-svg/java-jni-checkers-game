cmake_minimum_required(VERSION 3.29)
project(untitled)

set(CMAKE_CXX_STANDARD 20)

add_library(untitled SHARED library.cpp
        main_Main.cpp)

target_include_directories(untitled PRIVATE "C:/Program Files/Java/jdk-21/include")
target_include_directories(untitled PRIVATE "C:/Program Files/Java/jdk-21/include/win32")
