package com.hms.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

import com.hms.appointment.client.DoctorFeignClient;
import com.hms.appointment.exception.DoctorUnavailableException;
import com.hms.appointment.service.DoctorAvailabilityClient;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DoctorAvailabilityClientTest {

    @Mock
    private DoctorFeignClient doctorClient;

    @Test
    void shouldTransitionClosedToOpenToHalfOpenAndRecover() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50.0f)
                .waitDurationInOpenState(Duration.ofMillis(50))
                .permittedNumberOfCallsInHalfOpenState(2)
                .enableAutomaticTransitionFromOpenToHalfOpen()
                .build();
        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);
        DoctorAvailabilityClient client = new DoctorAvailabilityClient(doctorClient, registry);

        assertEquals(CircuitBreaker.State.CLOSED, client.getCircuitBreakerState());

        // Trigger failures to trip CLOSED -> OPEN
        when(doctorClient.getDoctorById(1L)).thenThrow(new RuntimeException("Service down"));
        assertThrows(DoctorUnavailableException.class, () -> client.getDoctor(1L));
        assertThrows(DoctorUnavailableException.class, () -> client.getDoctor(1L));
        assertEquals(CircuitBreaker.State.OPEN, client.getCircuitBreakerState());

        // Wait for OPEN -> HALF_OPEN automatic transition
        CircuitBreaker cb = registry.circuitBreaker(DoctorAvailabilityClient.CIRCUIT_BREAKER_NAME);
        cb.transitionToHalfOpenState();
        assertEquals(CircuitBreaker.State.HALF_OPEN, client.getCircuitBreakerState());

        // Successful trial calls recover HALF_OPEN -> CLOSED
        doReturn(Map.of("doctorId", 1L, "availabilityStatus", "AVAILABLE"))
                .when(doctorClient).getDoctorById(1L);
        Map<String, Object> doc = client.getDoctor(1L);
        assertEquals("AVAILABLE", doc.get("availabilityStatus"));
        client.getDoctor(1L);
        assertEquals(CircuitBreaker.State.CLOSED, client.getCircuitBreakerState());
    }
}
