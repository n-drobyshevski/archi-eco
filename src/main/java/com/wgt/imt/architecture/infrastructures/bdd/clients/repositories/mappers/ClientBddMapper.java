package com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.mappers;

import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.entities.ClientEntity;
import com.wgt.imt.architecture.infrastructures.bdd.common.model.mappers.AbstractBddMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Mapper pour convertir entre les objets métier Client et les entités ClientEntity.
 * Délègue la conversion de l'adresse embarquée à l'AdresseBddMapper.
 */
@Service
@AllArgsConstructor
public class ClientBddMapper extends AbstractBddMapper<Client, ClientEntity> {
    /**
     * Mapper pour convertir l'adresse
     */
    private AdresseBddMapper adresseMapper;

    /**
     * Convertit une entité ClientEntity en objet métier Client.
     *
     * @param input l'entité de base de données à convertir
     * @return l'objet métier Client correspondant
     */
    @Override
    public Client from(final ClientEntity input) {
        return Client.builder()
                     .identifier(UUID.fromString(input.getIdentifier()))
                     .lastname(input.getLastname())
                     .firstname(input.getFirstname())
                     .birthdate(input.getBirthdate())
                     .licenseNumber(input.getLicenseNumber())
                     .address(Optional.ofNullable(input.getAddress())
                                      .map(this.adresseMapper::from)
                                      .orElse(null))
                     .build();
    }

    /**
     * Convertit un objet métier Client en entité ClientEntity.
     *
     * @param object l'objet métier à convertir
     * @return l'entité de base de données correspondante
     */
    @Override
    public ClientEntity to(final Client object) {
        return ClientEntity.builder()
                           .identifier(object.getIdentifier().toString())
                           .lastname(object.getLastname())
                           .firstname(object.getFirstname())
                           .birthdate(object.getBirthdate())
                           .licenseNumber(object.getLicenseNumber())
                           .address(Optional.ofNullable(object.getAddress())
                                            .map(this.adresseMapper::to)
                                            .orElse(null))
                           .build();
    }
}
