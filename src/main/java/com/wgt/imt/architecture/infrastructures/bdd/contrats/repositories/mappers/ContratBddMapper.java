package com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.mappers;


import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.entities.ClientEntity;
import com.wgt.imt.architecture.infrastructures.bdd.common.model.mappers.AbstractBddMapper;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.entities.ContratEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;
@Service
@AllArgsConstructor
public class ContratBddMapper  extends AbstractBddMapper<Contrat, ContratEntity> {


    @Override
    public Contrat from(final ContratEntity input){
        return Contrat.builder()
                .identifier(UUID.fromString(input.getIdentifier()))
                .clientIdentifier(UUID.fromString(input.getClientIdentifier()))
                .vehiculeIdentifier(UUID.fromString(input.getVehiculeIdentifier()))
                .startDate(input.getStartDate())
                .endDate(input.getEndDate())
                .returnDate(input.getReturnDate())
                .etat(EtatContratEnum.fromOrDefault(input.getEtat()))
                .build();
    }



    @Override
    public ContratEntity to(final Contrat object) {
        return ContratEntity.builder()
                .identifier(object.getIdentifier().toString())
                .clientIdentifier(object.getClientIdentifier().toString())
                .vehiculeIdentifier(object.getVehiculeIdentifier().toString())
                .startDate(object.getStartDate())
                .endDate(object.getEndDate())
                .returnDate(object.getReturnDate())
                .etat(object.getEtat().name())
                .build();
    }

}


