package com.hms.appointment.service;

import com.hms.appointment.client.DoctorFeignClient;
import com.hms.appointment.exception.DoctorUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.time.Duration;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Dedicated Spring-managed gateway around DoctorFeignClient protected by a programmatic
 * Resilience4J CircuitBreaker (avoids Spring AOP self-invocation bypass).
 */
@Component
public class DoctorAvailabilityClient {

    public static final String CIRCUIT_BREAKER_NAME = "doctorService";

    private final DoctorFeignClient doctorClient;
    private final CircuitBreaker circuitBreaker;

    @Autowired
    public DoctorAvailabilityClient(DoctorFeignClient doctorClient) {
        this(doctorClient, defaultRegistry());
    }

    public DoctorAvailabilityClient(DoctorFeignClient doctorClient, CircuitBreakerRegistry registry) {
        this.doctorClient = doctorClient;
        this.circuitBreaker = registry.circuitBreaker(CIRCUIT_BREAKER_NAME);
    }

    public Map<String, Object> getDoctor(Long doctorId) {
        Supplier<Map<String, Object>> protectedCall = CircuitBreaker.decorateSupplier(
                circuitBreaker,
                () -> {
                    Map<String, Object> doctor = doctorClient.getDoctorById(doctorId);
                    if (doctor == null) {
                        throw new NoSuchElementException("Doctor not found: " + doctorId);
                    }
                    return doctor;
                });
        try {
            return protectedCall.get();
        } catch (NoSuchElementException ex) {
            throw ex;
        } catch (CallNotPermittedException ex) {
            return doctorServiceFallback(doctorId, ex);
        } catch (Exception ex) {
            return doctorServiceFallback(doctorId, ex);
        }
    }

    public CircuitBreaker.State getCircuitBreakerState() {
        return circuitBreaker.getState();
    }

    public Map<String, Object> doctorServiceFallback(Long doctorId, Throwable cause) {
        throw new DoctorUnavailableException(
                "Doctor Service is temporarily unavailable (circuit=" + circuitBreaker.getState()
                        + "). Cannot verify availability for doctorId=" + doctorId,
                cause);
    }

    private static CircuitBreakerRegistry defaultRegistry() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(5)
                .minimumNumberOfCalls(3)
                .failureRateThreshold(50.0f)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .permittedNumberOfCallsInHalfOpenState(2)
                .ignoreExceptions(NoSuchElementException.class)
                .build();
        return CircuitBreakerRegistry.of(config);
    }
}
