# Tests of the firmware logic on a computer, without the board.
# Run from this folder: cmake --workflow --preset host
cmake_minimum_required(VERSION 3.25)
project(stm_garden_host_tests C)

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_COMPILE_WARNING_AS_ERROR ON)
if(MSVC)
    add_compile_options(/W4 /utf-8)
else()
    add_compile_options(-Wall -Wextra)
endif()

set(APP_DIR ${CMAKE_CURRENT_SOURCE_DIR}/../Core/App)

enable_testing()

add_executable(test_payload test_payload.c ${APP_DIR}/payload.c)
target_include_directories(test_payload PRIVATE ${APP_DIR})
add_test(NAME payload COMMAND test_payload)
