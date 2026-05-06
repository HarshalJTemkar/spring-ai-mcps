package com.example.mcps;

import com.example.mcps.tools.WebTools;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure unit tests for WebTools. No Spring context, no API key required.
 */
class WebToolsTest {

    private final WebTools tools = new WebTools();

    @Test
    void addNumbers_returnsSum() {
        assertEquals(7, tools.addNumbers(3, 4));
        assertEquals(0, tools.addNumbers(0, 0));
        assertEquals(-1, tools.addNumbers(-3, 2));
    }

    @Test
    void currentTime_defaultsToUtc_whenZoneIsNull() {
        String s = tools.currentTime(null);
        assertNotNull(s);
        assertTrue(s.endsWith("UTC"), () -> "expected UTC suffix, got: " + s);
    }

    @Test
    void currentTime_defaultsToUtc_whenZoneIsBlank() {
        assertTrue(tools.currentTime("   ").endsWith("UTC"));
    }

    @Test
    void currentTime_supportsArbitraryZone() {
        String s = tools.currentTime("Asia/Kolkata");
        assertTrue(s.endsWith("Asia/Kolkata"), s);
    }

    @Test
    void currentTime_invalidZone_throws() {
        assertThrows(java.time.DateTimeException.class,
                () -> tools.currentTime("Not/AZone"));
    }

    @Test
    void webSearch_includesQueryInResult() {
        String r = tools.webSearch("EV cars");
        assertNotNull(r);
        assertTrue(r.contains("EV cars"));
        assertTrue(r.toLowerCase().contains("tesla"));
    }

    @Test
    void webSearch_handlesEmptyQuery() {
        String r = tools.webSearch("");
        assertNotNull(r);
        assertFalse(r.isBlank());
    }
}
