package com.wgt.imt.architecture.infrastructures.events.vehicules;

import com.wgt.imt.architecture.business.vehicules.annotations.EtatVehiculeObserver;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.events.vehicules.model.EtatVehiculeEvent;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * Publie l'événement de changement d'état d'un véhicule après le succès d'une méthode observée.
 */
@Log4j2
@Aspect
@Component
@AllArgsConstructor
public class EtatVehiculeEventPublisher {
    private static final ExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();
    private static final DefaultParameterNameDiscoverer PARAMETER_NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    /**
     * Publisher d'événements Spring
     */
    private final ApplicationEventPublisher publisher;

    /**
     * Publie l'événement lorsque la méthode observée a réussi et que la condition de publication est vraie.
     *
     * @param joinPoint invocation de la méthode observée
     * @param observer  métadonnées de l'événement à publier
     * @param result    véhicule retourné par la méthode observée
     */
    @AfterReturning(
            value = "@annotation(observer)",
            returning = "result",
            argNames = "joinPoint,observer,result"
    )
    public void publierEtat(final JoinPoint joinPoint, final EtatVehiculeObserver observer, final Object result) {
        if (!this.evaluerCondition(joinPoint, observer, result)) {
            return;
        }

        final Vehicule vehicule = (Vehicule) result;
        log.info("Publication de l'événement d'état pour le véhicule : {} avec le message : {}", vehicule.getIdentifier(), observer.message());
        this.publisher.publishEvent(new EtatVehiculeEvent(this, vehicule.getIdentifier(), vehicule.getEtat(), observer.message()));
    }

    private boolean evaluerCondition(final JoinPoint joinPoint, final EtatVehiculeObserver observer, final Object result) {
        final Boolean condition = EXPRESSION_PARSER
                .parseExpression(observer.doesPublish())
                .getValue(this.createEvaluationContext(joinPoint, result), Boolean.class);
        return Boolean.TRUE.equals(condition);
    }

    private MethodBasedEvaluationContext createEvaluationContext(final JoinPoint joinPoint, final Object result) {
        final Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        final MethodBasedEvaluationContext evaluationContext = new MethodBasedEvaluationContext(
                joinPoint.getTarget(),
                method,
                joinPoint.getArgs(),
                PARAMETER_NAME_DISCOVERER
        );
        evaluationContext.setVariable("result", result);
        return evaluationContext;
    }
}
