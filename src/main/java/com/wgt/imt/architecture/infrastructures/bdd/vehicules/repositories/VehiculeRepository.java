package com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories;

import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.entities.VehiculeEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Repository Spring Data MongoDB des véhicules, l'identifiant est stocké sous forme de texte.
 */
public interface VehiculeRepository extends MongoRepository<VehiculeEntity, String> {
}
