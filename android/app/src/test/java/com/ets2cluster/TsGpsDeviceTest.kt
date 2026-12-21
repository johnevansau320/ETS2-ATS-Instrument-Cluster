package com.ets2cluster

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TsGpsDeviceTest {
    @Test fun newIdIs32LowercaseHex() {
        val id = TsGpsDevice.newId()
        assertTrue(id, TsGpsDevice.isValid(id))
        assertEquals(32, id.length)
        assertTrue(TsGpsDevice.newId() != id)
    }

    @Test fun rejectsBadIds() {
        assertFalse(TsGpsDevice.isValid(""))
        assertFalse(TsGpsDevice.isValid("ABCDEF0123456789abcdef0123456789"))
        assertFalse(TsGpsDevice.isValid("abc"))
    }

    @Test fun refusalMessages() {
        assertTrue(TsGpsDevice.refusal("{\"error\":\"device_removed\"}").contains("removed this app"))
        assertTrue(TsGpsDevice.refusal("{\"error\":\"device_required\"}").contains("refused"))
    }

    @Test fun deviceNameIsPlainAscii() {
        assertEquals("ETS2-ATS GPS (Android, SM-X710)", TsGpsDevice.nameFor("ETS2-ATS GPS", "SM-X710"))
        assertEquals("ETS2-ATS GPS (Android, Tab ?)", TsGpsDevice.nameFor("ETS2-ATS GPS", "Tab \u00e9"))
    }
}
