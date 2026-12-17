package com.wgt.imt.architecture.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/**
 * Configuration du profil "demo".
 * L'horloge réglable remplace l'horloge système partout où un Clock est injecté.
 */
@Configuration
@Profile("demo")
public class DemoConfiguration {

    /**
     * @return l'horloge réglable, prioritaire sur celle de ClockConfiguration
     */
    @Bean
    @Primary
    public HorlogeDemo horlogeDemo() {
        return new HorlogeDemo();
    }
}
