package com.wgt.imt.architecture.business.vehicules;

import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * Service métier de gestion des véhicules du parc.
 * Réalise les opérations sans contrôle : la validation est faite par VehiculesServiceValidator.
 */
@Log4j2
@Service
@AllArgsConstructor
public class VehiculesService {
    /**
     * Service d'accès à la base de données pour les véhicules
     */
    protected VehiculesBddService service;

    /**
     * Récupère tous les véhicules du parc.
     *
     * @return une collection de tous les véhicules
     */
    public Collection<Vehicule> getAll() {
        log.info("Récupération de tous les véhicules");
        return this.service.getAll();
    }

    /**
     * Récupère un véhicule par son identifiant.
     *
     * @param identifier l'identifiant du véhicule
     * @return un Optional contenant le véhicule s'il existe, Optional.empty() sinon
     */
    public Optional<Vehicule> getOne(final UUID identifier) {
        log.info("Récupération du véhicule avec l'identifiant : {}", identifier);
        return this.service.get(identifier);
    }

    /**
     * Ajoute un véhicule au parc.
     *
     * @param newVehicule le véhicule à créer
     * @return le véhicule créé
     */
    public Vehicule create(final Vehicule newVehicule) {
        log.info("Création d'un nouveau véhicule : {}", newVehicule);
        return this.service.save(newVehicule);
    }

    /**
     * Change l'état d'un véhicule.
     *
     * @param vehicule le véhicule à modifier
     * @param etat     le nouvel état du véhicule
     * @return le véhicule avec son nouvel état
     */
    public Vehicule changerEtat(final Vehicule vehicule, final EtatVehiculeEnum etat) {
        log.info("Passage du véhicule {} à l'état {}", vehicule.getIdentifier(), etat);
        return this.service.save(vehicule.toBuilder()
                .etat(etat)
                .build());
    }

    /**
     * Supprime un véhicule du parc.
     *
     * @param identifier l'identifiant du véhicule à supprimer
     */
    public void delete(final UUID identifier) {
        log.info("Suppression du véhicule avec l'identifiant : {}", identifier);
        this.service.delete(identifier);
    }
}
