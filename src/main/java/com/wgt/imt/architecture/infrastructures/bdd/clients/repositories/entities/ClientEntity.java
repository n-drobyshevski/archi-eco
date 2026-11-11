package com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

/**
 * Entité MongoDB représentant un client.
 * Stockée dans la collection "clients" de la base de données.
 * L'adresse est embarquée dans le document du client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "clients")
public class ClientEntity {

    /**
     * Identifiant unique du client (clé primaire MongoDB)
     */
    @Id
    private String identifier;

    /**
     * Nom de famille du client
     */
    private String lastname;

    /**
     * Prénom du client
     */
    private String firstname;

    /**
     * Date de naissance du client
     */
    private LocalDate birthdate;

    /**
     * Numéro de permis de conduire du client
     */
    private String licenseNumber;

    /**
     * Adresse postale du client (document embarqué)
     */
    private AdresseEntity address;
}
