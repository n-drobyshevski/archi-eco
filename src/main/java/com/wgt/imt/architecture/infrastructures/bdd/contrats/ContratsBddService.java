package com.wgt.imt.architecture.infrastructures.bdd.contrats;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.ContratRepository;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.entities.ContratEntity;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.mappers.ContratBddMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ContratsBddService {
    /**
     * Repository Spring Data MongoDB pour les contrats
     */
    private ContratRepository repository;

    /**
     * Mapper pour convertir entre Contrat et contratEntity
     */
    private ContratBddMapper mapper;


    /**
     * Vérifie si un contrat existe en base de données.
     *
     * @param identifier l'identifiant du contrat
     * @return true si le contrat existe, false sinon
     */
    public boolean exist(final UUID identifier) {
        return Optional.ofNullable(identifier)
                .map(UUID::toString)
                .map(this.repository::existsById)
                .orElse(false);
    }

    /**
     * Récupère tous les contrats de la base de données.
     *
     * @return une collection de tous les contrats, ou une collection vide si aucun contrat n'existe
     */
    public Collection<Contrat> getAll() {
        return this.toContrats(this.repository.findAll());
    }

    public Collection<Contrat> getAllByVehicule(final UUID vehiculeIdentifier) {
        return Optional.ofNullable(vehiculeIdentifier)
                .map(UUID::toString)
                .map(this.repository::findAllByVehiculeIdentifier)
                .map(this::toContrats)
                .orElse(Collections.emptySet());
    }

    public Collection<Contrat> getAllByClient(final UUID clientIdentifier) {
        return Optional.ofNullable(clientIdentifier)
                .map(UUID::toString)
                .map(this.repository::findAllByClientIdentifier)
                .map(this::toContrats)
                .orElse(Collections.emptySet());
    }

    public Collection<Contrat> getAllByEtat(final EtatContratEnum  etat) {
        return Optional.ofNullable(etat)
                .map(EtatContratEnum::name)
                .map(this.repository::findAllByEtat)
                .map(this::toContrats)
                .orElse(Collections.emptySet());
    }

    /**
     * Récupère un contrat spécifique par son identifiant.
     *
     * @param identifier l'identifiant unique du contrat
     * @return un Optional contenant le contrat s'il existe, Optional.empty() sinon
     */
    public Optional<Contrat> get(final UUID identifier) {
        return Optional.ofNullable(identifier)
                .map(UUID::toString)
                .flatMap(this.repository::findById)
                .map(this.mapper::from);
    }

    /**
     * Sauvegarde un contrat en base de données (création ou mise à jour).
     *
     * @param contrat le contrat à sauvegarder
     * @return le contrat sauvegardé
     * @throws NullPointerException si le contrat est null
     */
    public Contrat save(final Contrat contrat) {
        Objects.requireNonNull(contrat, "Impossible de sauvegarder un contrat nul");
        return this.mapper.from(
                this.repository.save(
                        this.mapper.to(contrat)
                )
        );
    }

    /**
     * Supprime un contrat de la base de données.
     *
     * @param identifier l'identifiant du contrat à supprimer
     */
    public void delete(final UUID identifier) {
        Optional.ofNullable(identifier)
                .map(UUID::toString)
                .ifPresent(this.repository::deleteById);
    }

    /**
     * Convertit une liste d'entités en collection de contrats métier.
     *
     * @param entities les entités récupérées en base (peut être null)
     * @return la collection de contrats correspondante
     */
    private Collection<Contrat> toContrats(final List<ContratEntity> entities) {
        return Objects.requireNonNullElse(entities, Collections.<ContratEntity>emptyList())
                .stream()
                .map(this.mapper::from)
                .collect(Collectors.toSet());
    }

}