package com.wgt.imt.architecture.interfaces.rest.contrats.model.output;

import com.wgt.imt.architecture.business.common.utils.DateImtUtils;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.interfaces.rest.common.model.output.AbstractOutput;
import lombok.*;

import java.io.Serial;

/**
 * Classe dédiée à la restitution d'un contrat via l'API REST.
 *
 * Ces attributs sont faiblement typés pour sérialiser les données exactement comme on le souhaite (on ne laisse pas faire le framework).
 */
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
public class ContratOutput extends AbstractOutput {

    /**
     * Convertit un objet Contrat en un objet ContratOutput.
     *
     * @param contrat : L'objet Contrat à convertir.
     * @return Un nouvel objet ContratOutput avec les valeurs fournies.
     */
    public static ContratOutput from(final Contrat contrat) {
        return ContratOutput.builder()
                .identifier(contrat.getIdentifier().toString())
                .clientIdentifier(contrat.getClientIdentifier().toString())
                .vehiculeIdentifier(contrat.getVehiculeIdentifier().toString())
                .startDate(DateImtUtils.formatOrNull(contrat.getStartDate()))
                .endDate(DateImtUtils.formatOrNull(contrat.getEndDate()))
                .returnDate(DateImtUtils.formatOrNull(contrat.getReturnDate()))
                .etat(contrat.getEtat().name())
                .build();
    }

    @Serial
    private static final long serialVersionUID = -3718664254087739160L;
    private final String identifier;
    private final String clientIdentifier;
    private final String vehiculeIdentifier;
    private final String startDate;
    private final String endDate;
    private final String returnDate;
    private final String etat;
}
