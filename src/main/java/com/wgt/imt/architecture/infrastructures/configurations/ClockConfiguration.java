package com.wgt.imt.architecture.infrastructures.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Configuration de l'horloge de l'application.
 * Toute date "du jour" (âge d'un client, dates de contrat, retards) doit être calculée à partir de ce bean,
 * jamais avec LocalDate.now() sans argument, pour pouvoir fixer la date dans les tests.
 */
@Configuration
public class ClockConfiguration {

    /**
     * Fuseau horaire de l'agence de location
     */
    public static final ZoneId ZONE = ZoneId.of("Europe/Paris");

    /**
     * Horloge système dans le fuseau de l'agence.
     *
     * @return l'horloge utilisée par l'application
     */
    @Bean
    public Clock clock() {
        return Clock.system(ZONE);
    }
}
