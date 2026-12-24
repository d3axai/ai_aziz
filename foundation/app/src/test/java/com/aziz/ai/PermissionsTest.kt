package com.aziz.ai

import com.aziz.ai.permissions.*
import com.aziz.ai.permissions.PermissionState.*
import org.junit.Assert.*
import org.junit.Test

class PermissionsTest {
    @Test fun enabledDoesNotProveConnection() {
        assertEquals(CONNECTING, accessState(true, true, false, false, false))
        assertEquals(DISCONNECTED, accessState(true, true, false, false, true))
        assertEquals(DISABLED, accessState(true, false, true, false, false))
        assertEquals(CONNECTED, accessState(true, true, true, false, false))
    }
    @Test fun restrictionsAndMissingRegistration() {
        assertEquals(RESTRICTED, accessState(true, false, false, true, false))
        assertEquals(NOT_SUPPORTED, accessState(false, false, false, false, false))
    }
    @Test fun requiresFreshEventAndAllCapabilities() {
        val full = AccessFacts(true, true, true, true, true, 1)
        assertTrue(full.passes(true))
        assertFalse(full.passes(false))
        assertFalse(full.copy(connected = false).passes(true))
        assertFalse(full.copy(windowContent = false).passes(true))
        assertFalse(full.copy(gestures = false).passes(true))
        assertFalse(full.copy(enabled = false).passes(true))
        assertFalse(full.copy(registered = false).passes(true))
    }
}
