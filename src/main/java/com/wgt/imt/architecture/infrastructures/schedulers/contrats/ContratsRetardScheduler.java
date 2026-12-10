package com.wgt.imt.architecture.infrastructures.schedulers.contrats;

import com.wgt.imt.architecture.business.contrats.ContratsService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Traitement planifié des contrats en retard.
 * Chaque nuit, passe en retard les contrats dont le véhicule n'a pas été rendu,
 * puis annule les contrats suivants que ce retard empêche de démarrer.
 */
@Log4j2
@Component
@AllArgsConstructor
public class ContratsRetardScheduler {

    /**
     * Service métier pour la gestion des contrats (le nom du champ désigne le service sans validation)
     */
    private final ContratsService contratsService;

    /**
     * Applique les règles de retard.
     * L'ordre compte : les retards sont déclarés d'abord, pour que les contrats bloqués soient trouvés ensuite.
     * La fréquence est configurée par la propriété location.scheduler.retard.cron.
     */
    @Scheduled(cron = "${location.scheduler.retard.cron:0 5 0 * * *}", zone = "Europe/Paris")
    public void traiterRetards() {
        log.info("Traitement planifié des contrats en retard");
        this.contratsService.getContratsADeclarerEnRetard()
                            .forEach(this.contratsService::marquerEnRetard);
        this.contratsService.getContratsBloquesParUnRetard()
                            .forEach(this.contratsService::annuler);
    }
}
