/*
 * Force-included into release native code (DEXTOP_STRIP_LOGS): logcat is readable over ADB and
 * by shell-level tools, so release builds write nothing to it.
 */
#pragma once
/* Included before each file's own code: keep the GNU extensions files ask for later. */
#if !defined(__cplusplus) && !defined(_GNU_SOURCE)
#define _GNU_SOURCE
#endif
#include <android/log.h>

#define __android_log_print(...) ((void)0)
#define __android_log_vprint(...) ((void)0)
#define __android_log_write(...) ((void)0)
#define __android_log_buf_print(...) ((void)0)
#define __android_log_buf_write(...) ((void)0)
