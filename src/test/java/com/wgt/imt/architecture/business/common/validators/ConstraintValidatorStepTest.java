package com.wgt.imt.architecture.business.common.validators;

import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.model.MotorisationEnum;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ConstraintValidatorStep")
class ConstraintValidatorStepTest {

    private final ConstraintValidatorStep<Vehicule> validator = new ConstraintValidatorStep<>();

    private Vehicule.VehiculeBuilder validVehicule() {
        return Vehicule.builder()
                .brand("Renault")
                .model("Clio")
                .motorisation(MotorisationEnum.ESSENCE)
                .color("Rouge")
                .registration("AB-123-CD")
                .acquisitionDate(LocalDate.of(2024, 3, 1));
    }

    @Test
    @DisplayName("Devrait accepter un objet conforme aux contraintes")
    void shouldAcceptValidObject() {
        assertDoesNotThrow(() -> validator.check(validVehicule().build()));
    }

    @Test
    @DisplayName("Devrait rejeter un objet avec plusieurs contraintes non respectées")
    void shouldRejectObjectWithConstraintViolations() {
        Vehicule vehicule = validVehicule()
                .registration("AB123CD")
                .brand(null)
                .build();

        ConstraintValidationException exception = assertThrows(
                ConstraintValidationException.class,
                () -> validator.check(vehicule)
        );

        assertTrue(exception.getMessage().contains("L'immatriculation n'est pas valide"));
        assertTrue(exception.getMessage().contains("La marque ne peut pas être vide"));
    }
}
