package com.wgt.imt.architecture.business.vehicules.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Métadonnées de l'événement publié après la réussite d'une méthode qui change l'état d'un véhicule.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EtatVehiculeObserver {
    /**
     * Description lisible du changement d'état.
     */
    String message();

    /**
     * Condition SpEL évaluée après le retour de la méthode. La publication a lieu par défaut.
     */
    String doesPublish() default "true";
}
