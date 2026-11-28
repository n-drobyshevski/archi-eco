package com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories;

import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.entities.ContratEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
/**
 * Repository Spring Data MongoDB pour les entités Contrat.
 * Fournit les opérations CRUD standard héritées de MongoRepository,
 * ainsi que les recherches par véhicule, par client et par état.
 */
public interface ContratRepository extends MongoRepository<ContratEntity, String> {
    List<ContratEntity> findAllByVehiculeIdentifier(final String vehiculeIdentifier);

    List<ContratEntity> findAllByClientIdentifier(final String clientIdentifier);

    List<ContratEntity> findAllByEtat(final String etat);

}
