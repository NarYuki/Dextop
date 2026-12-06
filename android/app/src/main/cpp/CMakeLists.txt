cmake_minimum_required(VERSION 3.22.1)

project(dextop_input LANGUAGES C CXX ASM)

option(DEXTOP_STRIP_LOGS "Write nothing to logcat (release builds)" OFF)
if(DEXTOP_STRIP_LOGS)
    add_compile_options("$<$<COMPILE_LANGUAGE:C,CXX>:SHELL:-include ${CMAKE_CURRENT_SOURCE_DIR}/dextop_no_log.h>")
endif()

add_library(
    dextop_input
    SHARED
    native_input.cpp
)

target_compile_features(dextop_input PRIVATE cxx_std_20)

target_link_libraries(
    dextop_input
    android
    log
)

# Linux containers run on arm64 devices only.
if(ANDROID_ABI STREQUAL "arm64-v8a")
    add_subdirectory(proot)
    # VirGL GPU acceleration server and the guest socket shim.
    add_subdirectory(virgl)
    # Wayland compositor for Linux application windows.
    add_subdirectory(wayland)
    # zstd decompressor for .tar.zst root filesystems.
    add_subdirectory(zstd)

    # Framebuffer-to-Surface copies for Linux windows (loaded by the shell-side service).
    add_library(dextop_linux SHARED linux_bridge.cpp linux_pty.cpp)
    target_compile_features(dextop_linux PRIVATE cxx_std_20)
    target_compile_options(dextop_linux PRIVATE -O3)
    target_link_libraries(dextop_linux android log)
endif()
