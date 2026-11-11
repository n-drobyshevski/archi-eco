package com.wgt.imt.architecture.business.contrats.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Métadonnées de l'événement publié après la réussite d'une méthode qui change l'état d'un contrat.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EtatContratObserver {
    /**
     * Description lisible du changement d'état.
     */
    String message();

    /**
     * Expression SpEL donnant le contrat après modification, par exemple {@code #result}
     * si la méthode retourne le contrat ou {@code #p0} pour un argument de type {@code Contrat}.
     */
    String contratExpression() default "#result";

    /**
     * Condition SpEL évaluée après le retour de la méthode. La publication a lieu par défaut.
     */
    String doesPublish() default "true";
}
