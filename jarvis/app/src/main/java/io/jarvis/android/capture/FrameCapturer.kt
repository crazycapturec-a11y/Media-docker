// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Jarvis Contributors
// https://github.com/YOUR-GITHUB-USER/jarvis

package io.jarvis.android.capture

/**
 * Common contract for [ScreenCapturer] (MediaProjection) and
 * [AccessibilityScreenCapturer] (zero-prompt Android 11+ Accessibility capture).
 */
interface FrameCapturer : AutoCloseable {
    fun setLowBandwidth(enabled: Boolean)
    fun start(minIntervalMs: Long = 350L)
    fun latestFrame(): ScreenCapturer.CapturedFrame?
    suspend fun captureFreshFrame(
        afterMs: Long = System.currentTimeMillis(),
        timeoutMs: Long = 240L,
    ): ScreenCapturer.CapturedFrame?
}
