package com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

/**
 * Véhicule tel qu'il est stocké dans la collection "vehicules" de MongoDB.
 * La motorisation et l'état sont enregistrés sous forme de texte.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "vehicules")
public class VehiculeEntity {
    @Id
    private String identifier;

    private String brand;

    private String model;

    private String motorisation;

    private String color;

    private String registration;

    private LocalDate acquisitionDate;

    private String etat;
}
