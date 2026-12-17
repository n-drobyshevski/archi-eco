package com.wgt.imt.architecture.demo;

import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.ClientRepository;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.ContratRepository;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.VehiculeRepository;
import com.wgt.imt.architecture.infrastructures.schedulers.contrats.ContratsRetardScheduler;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * Outils de démonstration, actifs uniquement avec le profil "demo".
 * Ils ne contournent aucune règle métier : ils règlent la date du jour, lancent le traitement planifié
 * et vident la base entre deux démonstrations.
 */
@RestController
@Profile("demo")
@AllArgsConstructor
@RequestMapping("api/imt/v1/demo")
public class DemoController {

    private final HorlogeDemo horloge;
    private final ContratsRetardScheduler scheduler;
    private final ClientRepository clientRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ContratRepository contratRepository;

    /**
     * @return la date du jour vue par l'application et le décalage appliqué
     */
    @GetMapping(value = "/horloge", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> horloge() {
        return Map.of(
                "aujourdhui", LocalDate.now(this.horloge).toString(),
                "decalageJours", this.horloge.getDecalageJours()
        );
    }

    /**
     * Avance la date du jour.
     *
     * @param jours le nombre de jours à avancer
     * @return la nouvelle date du jour
     */
    @PostMapping(value = "/horloge/avancer", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> avancer(@RequestParam(name = "jours", defaultValue = "1") final long jours) {
        this.horloge.avancer(jours);
        return this.horloge();
    }

    /**
     * Lance tout de suite le traitement des retards, normalement exécuté chaque nuit.
     */
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/retards")
    public void traiterRetards() {
        this.scheduler.traiterRetards();
    }

    /**
     * Vide la base et remet l'horloge à la date réelle.
     */
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/reinitialiser")
    public void reinitialiser() {
        this.contratRepository.deleteAll();
        this.vehiculeRepository.deleteAll();
        this.clientRepository.deleteAll();
        this.horloge.reinitialiser();
    }
}
