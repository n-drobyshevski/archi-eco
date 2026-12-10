package com.wgt.imt.architecture.infrastructures.events.contrats;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.annotations.EtatContratObserver;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.events.contrats.model.EtatContratEvent;
import com.wgt.imt.architecture.infrastructures.events.vehicules.EtatContratEventPublisher;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EtatContratEventPublisher")
class EtatContratEventPublisherTest {

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    @Captor
    private ArgumentCaptor<EtatContratEvent> eventCaptor;

    private EtatContratEventPublisher etatContratEventPublisher;
    private Contrat contrat;

    @BeforeEach
    void setUp() {
        etatContratEventPublisher = new EtatContratEventPublisher(eventPublisher);
        contrat = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .etat(EtatContratEnum.EN_COURS)
                .build();
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(joinPoint.getTarget()).thenReturn(this);
    }

    @Nested
    @DisplayName("publierEtatContrat(JoinPoint, EtatContratObserver, Object)")
    class PublierEtatContrat {

        @Test
        @DisplayName("Devrait publier l'événement à partir du contrat retourné par la méthode")
        void shouldPublishEventFromReturnedContrat() throws NoSuchMethodException {
            // Given
            configureInvocation("observedMethod", new Object[]{contrat});
            EtatContratObserver observer = observerFor("observedMethod");

            // When
            etatContratEventPublisher.publierEtatContrat(joinPoint, observer, contrat);

            // Then
            verify(eventPublisher).publishEvent(eventCaptor.capture());
            EtatContratEvent event = eventCaptor.getValue();
            assertEquals(contrat.getIdentifier(), event.getContratIdentifier());
            assertEquals(contrat.getClientIdentifier(), event.getClientIdentifier());
            assertEquals(contrat.getVehiculeIdentifier(), event.getVehiculeIdentifier());
            assertEquals(EtatContratEnum.EN_COURS, event.getEtat());
            assertEquals("Contrat de test", event.getMessage());
            assertSame(etatContratEventPublisher, event.getSource());
        }

        @Test
        @DisplayName("Ne devrait pas publier l'événement lorsque la condition est fausse")
        void shouldNotPublishEventWhenConditionIsFalse() throws NoSuchMethodException {
            // Given
            configureInvocation("conditionalMethod", new Object[]{contrat});
            EtatContratObserver observer = observerFor("conditionalMethod");

            // When
            etatContratEventPublisher.publierEtatContrat(joinPoint, observer, contrat);

            // Then
            verifyNoInteractions(eventPublisher);
        }

        @Test
        @DisplayName("Devrait échouer si l'expression du contrat renvoie null")
        void shouldThrowWhenContratExpressionReturnsNull() throws NoSuchMethodException {
            // Given
            configureInvocation("observedMethod", new Object[]{contrat});
            EtatContratObserver observer = observerFor("observedMethod");

            // When & Then
            assertThrows(IllegalStateException.class,
                    () -> etatContratEventPublisher.publierEtatContrat(joinPoint, observer, null));
            verifyNoInteractions(eventPublisher);
        }

        private void configureInvocation(String methodName, Object[] arguments) throws NoSuchMethodException {
            Method method = TestSubject.class.getDeclaredMethod(methodName, Contrat.class);
            when(methodSignature.getMethod()).thenReturn(method);
            when(joinPoint.getArgs()).thenReturn(arguments);
        }

        private EtatContratObserver observerFor(String methodName) throws NoSuchMethodException {
            Method method = TestSubject.class.getDeclaredMethod(methodName, Contrat.class);
            return method.getAnnotation(EtatContratObserver.class);
        }
    }

    private static class TestSubject {
        @EtatContratObserver(message = "Contrat de test")
        Contrat observedMethod(Contrat contrat) {
            return contrat;
        }

        @EtatContratObserver(message = "Contrat conditionnel", doesPublish = "#result.etat.name() == 'ANNULE'")
        Contrat conditionalMethod(Contrat contrat) {
            return contrat;
        }
    }
}
