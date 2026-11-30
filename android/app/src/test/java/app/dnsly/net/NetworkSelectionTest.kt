package app.dnsly.net

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkSelectionTest {
    @Test
    fun skipsMobileWhenTheSettingIsOff() {
        assertNull(selectDnsNetwork("mobile", emptySet(), setOf("mobile"), false) {
            error("Mobile must not be bound with the setting off")
        })
    }

    @Test
    fun usesMobileWhenWifiIsUnavailableAndFallbackIsEnabled() {
        assertEquals("mobile", selectDnsNetwork<String>(null, setOf("wifi"), setOf("mobile"), true) {
            it == "mobile"
        })
    }

    @Test
    fun switchesBackToWifiWhenItBecomesAvailable() {
        assertEquals("wifi", selectDnsNetwork("mobile", setOf("wifi"), setOf("mobile"), true) {
            it == "wifi"
        })
    }
}
