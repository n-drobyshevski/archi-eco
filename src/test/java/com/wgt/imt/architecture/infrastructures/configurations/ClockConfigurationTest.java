package com.wgt.imt.architecture.infrastructures.configurations;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ClockConfiguration")
class ClockConfigurationTest {

    @Test
    @DisplayName("Devrait fournir une horloge dans le fuseau Europe/Paris")
    void shouldProvideClockInParisZone() {
        // When
        Clock clock = new ClockConfiguration().clock();

        // Then
        assertEquals(ClockConfiguration.ZONE, clock.getZone());
    }
}
