package com.wgt.imt.architecture.infrastructures.events.vehicules;

import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.vehicules.annotations.EtatVehiculeObserver;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.events.vehicules.model.EtatVehiculeEvent;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EtatVehiculeEventPublisher")
class EtatVehiculeEventPublisherTest {

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    @Captor
    private ArgumentCaptor<EtatVehiculeEvent> eventCaptor;

    private EtatVehiculeEventPublisher publisher;
    private Vehicule vehicule;

    @BeforeEach
    void setUp() {
        publisher = new EtatVehiculeEventPublisher(eventPublisher);
        vehicule = Vehicule.builder().etat(EtatVehiculeEnum.EN_PANNE).build();
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(joinPoint.getTarget()).thenReturn(this);
        when(joinPoint.getArgs()).thenReturn(new Object[]{});
    }

    @Test
    @DisplayName("Devrait publier l'événement avec l'identifiant, l'état et le message")
    void shouldPublishEvent() throws NoSuchMethodException {
        final Method method = TestSubject.class.getDeclaredMethod("observed");
        when(methodSignature.getMethod()).thenReturn(method);
        final EtatVehiculeObserver observer = method.getAnnotation(EtatVehiculeObserver.class);

        publisher.publierEtat(joinPoint, observer, vehicule);

        verify(eventPublisher).publishEvent(eventCaptor.capture());
        final EtatVehiculeEvent event = eventCaptor.getValue();
        assertEquals(vehicule.getIdentifier(), event.getVehiculeIdentifier());
        assertEquals(EtatVehiculeEnum.EN_PANNE, event.getEtat());
        assertEquals("Test", event.getMessage());
    }

    @Test
    @DisplayName("Ne devrait pas publier l'événement quand la condition est fausse")
    void shouldNotPublishWhenConditionIsFalse() throws NoSuchMethodException {
        final Method method = TestSubject.class.getDeclaredMethod("conditional");
        when(methodSignature.getMethod()).thenReturn(method);
        final EtatVehiculeObserver observer = method.getAnnotation(EtatVehiculeObserver.class);

        publisher.publierEtat(joinPoint, observer, vehicule);

        verifyNoInteractions(eventPublisher);
    }

    private static class TestSubject {
        @EtatVehiculeObserver(message = "Test")
        Vehicule observed() {
            return null;
        }

        @EtatVehiculeObserver(message = "Test", doesPublish = "false")
        Vehicule conditional() {
            return null;
        }
    }
}
