package com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.mappers;

import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.common.model.MotorisationEnum;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.common.model.mappers.AbstractBddMapper;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.entities.VehiculeEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Convertit un véhicule entre le modèle métier et l'entité MongoDB.
 * Une motorisation ou un état inconnu en base devient INCONNU.
 */
@Service
public class VehiculeBddMapper extends AbstractBddMapper<Vehicule, VehiculeEntity> {

    @Override
    public Vehicule from(final VehiculeEntity input) {
        return Vehicule.builder()
                       .identifier(UUID.fromString(input.getIdentifier()))
                       .brand(input.getBrand())
                       .model(input.getModel())
                       .motorisation(MotorisationEnum.fromOrDefault(input.getMotorisation()))
                       .color(input.getColor())
                       .registration(input.getRegistration())
                       .acquisitionDate(input.getAcquisitionDate())
                       .etat(EtatVehiculeEnum.fromOrDefault(input.getEtat()))
                       .build();
    }

    @Override
    public VehiculeEntity to(final Vehicule object) {
        return VehiculeEntity.builder()
                             .identifier(object.getIdentifier().toString())
                             .brand(object.getBrand())
                             .model(object.getModel())
                             .motorisation(object.getMotorisation().name())
                             .color(object.getColor())
                             .registration(object.getRegistration())
                             .acquisitionDate(object.getAcquisitionDate())
                             .etat(object.getEtat().name())
                             .build();
    }
}
