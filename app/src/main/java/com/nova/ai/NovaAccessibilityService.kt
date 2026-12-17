package com.nova.ai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class NovaAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // NOVA screen interaction foundation
    }

    override fun onInterrupt() {
        // Service interrupted
    }
}
