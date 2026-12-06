package com.bluedeck.data.api

import org.junit.Assert.*
import org.junit.Test

class EuLegacyClimateTest {
    @Test fun encodesCelsiusHalfDegreeIndexAndNestedOptions() {
        val payload = euLegacyClimate("start", "71.6", true, 10)
        assertEquals("10H", payload["tempCode"].asString) // 22 C, index 16 from 14 C.
        assertEquals("C", payload["unit"].asString)
        assertEquals(0, payload["hvacType"].asInt)
        assertEquals(10, payload.getAsJsonObject("options")["igniOnDuration"].asInt)
        assertTrue(payload.getAsJsonObject("options")["defrost"].asBoolean)
        assertFalse(payload.has("airTemp"))
    }
    @Test fun boundsTemperatureAndOmitsDurationOnStop() {
        assertEquals("00H", euLegacyClimate("start", "0")["tempCode"].asString)
        assertEquals("1FH", euLegacyClimate("start", "200")["tempCode"].asString)
        assertFalse(euLegacyClimate("stop").getAsJsonObject("options").has("igniOnDuration"))
    }
}
