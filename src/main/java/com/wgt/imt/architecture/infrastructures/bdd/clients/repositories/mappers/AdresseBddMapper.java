package com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.mappers;

import com.wgt.imt.architecture.business.clients.model.Adresse;
import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.entities.AdresseEntity;
import com.wgt.imt.architecture.infrastructures.bdd.common.model.mappers.AbstractBddMapper;
import org.springframework.stereotype.Service;

/**
 * Mapper pour convertir entre l'objet valeur Adresse et le document embarqué AdresseEntity.
 */
@Service
public class AdresseBddMapper extends AbstractBddMapper<Adresse, AdresseEntity> {

    /**
     * Convertit une entité AdresseEntity en objet métier Adresse.
     *
     * @param input l'entité de base de données à convertir
     * @return l'objet métier Adresse correspondant
     */
    @Override
    public Adresse from(final AdresseEntity input) {
        return Adresse.builder()
                      .street(input.getStreet())
                      .zipCode(input.getZipCode())
                      .city(input.getCity())
                      .country(input.getCountry())
                      .build();
    }

    /**
     * Convertit un objet métier Adresse en entité AdresseEntity.
     *
     * @param object l'objet métier à convertir
     * @return l'entité de base de données correspondante
     */
    @Override
    public AdresseEntity to(final Adresse object) {
        return AdresseEntity.builder()
                            .street(object.getStreet())
                            .zipCode(object.getZipCode())
                            .city(object.getCity())
                            .country(object.getCountry())
                            .build();
    }
}
