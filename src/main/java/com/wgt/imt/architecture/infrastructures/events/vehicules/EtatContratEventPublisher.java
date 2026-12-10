package com.wgt.imt.architecture.infrastructures.events.vehicules;

import com.wgt.imt.architecture.business.contrats.annotations.EtatContratObserver;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.events.contrats.model.EtatContratEvent;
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
import java.util.Objects;

/**
 * Publie l'événement de changement d'état d'un contrat après le succès d'une méthode observée.
 */
@Log4j2
@Aspect
@Component
@AllArgsConstructor
public class EtatContratEventPublisher {
    private static final ExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();
    private static final DefaultParameterNameDiscoverer PARAMETER_NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    /**
     * Publisher d'événements Spring
     */
    private final ApplicationEventPublisher publisher;

    /**
     * Publie l'événement lorsqu'un contrat change d'état.
     *
     * @param joinPoint invocation de la méthode observée
     * @param observer  métadonnées de l'événement à publier
     * @param result    valeur retournée par la méthode observée
     */
    @AfterReturning(
            value = "@annotation(observer)",
            returning = "result",
            argNames = "joinPoint,observer,result"
    )
    public void publierEtatContrat(final JoinPoint joinPoint, final EtatContratObserver observer, final Object result) {
        if (!this.evaluerCondition(joinPoint, observer, result)) {
            return;
        }

        final Contrat contrat = this.extractContrat(joinPoint, observer, result);
        log.info("Publication de l'événement d'état pour le contrat : {} avec l'état : {} et le message : {}", contrat.getIdentifier(), contrat.getEtat(), observer.message());
        this.publisher.publishEvent(new EtatContratEvent(
                this,
                contrat.getIdentifier(),
                contrat.getClientIdentifier(),
                contrat.getVehiculeIdentifier(),
                contrat.getEtat(),
                observer.message()
        ));
    }

    /**
     * Évalue la condition de publication définie sur l'annotation.
     *
     * @param joinPoint invocation de la méthode observée
     * @param observer  métadonnées définies sur la méthode
     * @param result    valeur retournée par la méthode observée
     * @return true si l'événement doit être publié
     */
    private boolean evaluerCondition(final JoinPoint joinPoint, final EtatContratObserver observer, final Object result) {
        final Boolean condition = EXPRESSION_PARSER
                .parseExpression(observer.doesPublish())
                .getValue(this.createEvaluationContext(joinPoint, result), Boolean.class);
        return Objects.requireNonNull(condition, "La condition SpEL de publication a renvoyé null");
    }

    /**
     * Évalue l'expression SpEL qui désigne le contrat concerné.
     *
     * @param joinPoint invocation de la méthode observée
     * @param observer  métadonnées définies sur la méthode
     * @param result    valeur retournée par la méthode observée
     * @return le contrat après modification
     */
    private Contrat extractContrat(final JoinPoint joinPoint, final EtatContratObserver observer, final Object result) {
        final Contrat contrat = EXPRESSION_PARSER
                .parseExpression(observer.contratExpression())
                .getValue(this.createEvaluationContext(joinPoint, result), Contrat.class);
        if (contrat == null) {
            throw new IllegalStateException("L'expression SpEL du contrat a renvoyé null");
        }
        return contrat;
    }

    /**
     * Crée le contexte d'évaluation SpEL à partir des arguments et du résultat de la méthode observée.
     *
     * @param joinPoint invocation de la méthode observée
     * @param result    valeur retournée par la méthode observée
     * @return le contexte d'évaluation
     */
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
