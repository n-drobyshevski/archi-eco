package com.wgt.imt.architecture.demo;

import com.wgt.imt.architecture.infrastructures.configurations.ClockConfiguration;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Horloge de démonstration : l'heure système décalée d'un nombre de jours réglable.
 * Elle permet de montrer le traitement des retards sans attendre plusieurs jours.
 * Utilisée uniquement avec le profil "demo".
 */
public class HorlogeDemo extends Clock {

    /**
     * Horloge réelle sur laquelle le décalage est appliqué
     */
    private final Clock base = Clock.system(ClockConfiguration.ZONE);

    /**
     * Décalage courant, en jours
     */
    private final AtomicLong decalageJours = new AtomicLong(0);

    /**
     * Avance l'horloge.
     *
     * @param jours le nombre de jours à ajouter au décalage
     */
    public void avancer(final long jours) {
        this.decalageJours.addAndGet(jours);
    }

    /**
     * Remet l'horloge à la date réelle.
     */
    public void reinitialiser() {
        this.decalageJours.set(0);
    }

    /**
     * @return le décalage courant, en jours
     */
    public long getDecalageJours() {
        return this.decalageJours.get();
    }

    @Override
    public ZoneId getZone() {
        return this.base.getZone();
    }

    @Override
    public Clock withZone(final ZoneId zone) {
        return Clock.offset(this.base.withZone(zone), Duration.ofDays(this.decalageJours.get()));
    }

    @Override
    public Instant instant() {
        return this.base.instant().plus(Duration.ofDays(this.decalageJours.get()));
    }
}
