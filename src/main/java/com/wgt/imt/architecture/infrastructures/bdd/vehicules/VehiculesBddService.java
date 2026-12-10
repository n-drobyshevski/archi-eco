package com.wgt.imt.architecture.infrastructures.bdd.vehicules;

import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.VehiculeRepository;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.mappers.VehiculeBddMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Lit et écrit les véhicules dans MongoDB, en convertissant entre le modèle métier et l'entité de base.
 */
@Service
@AllArgsConstructor
public class VehiculesBddService {
    private final VehiculeRepository repository;

    private final VehiculeBddMapper mapper;

    /**
     * Indique si un véhicule existe pour cet identifiant.
     */
    public boolean exist(final UUID identifier) {
        return this.repository.existsById(identifier.toString());
    }

    /**
     * Récupère tous les véhicules du parc.
     */
    public Collection<Vehicule> getAll() {
        return this.repository.findAll()
                              .stream()
                              .map(this.mapper::from)
                              .collect(Collectors.toSet());
    }

    /**
     * Récupère un véhicule par son identifiant, vide s'il n'existe pas.
     */
    public Optional<Vehicule> get(final UUID identifier) {
        return this.repository.findById(identifier.toString())
                              .map(this.mapper::from);
    }

    /**
     * Crée le véhicule, ou le met à jour s'il existe déjà, et retourne la version enregistrée.
     */
    public Vehicule save(final Vehicule vehicule) {
        return this.mapper.from(
                this.repository.save(
                        this.mapper.to(vehicule)
                )
        );
    }

    /**
     * Supprime le véhicule correspondant à cet identifiant.
     */
    public void delete(final UUID identifier) {
        this.repository.deleteById(identifier.toString());
    }
}
