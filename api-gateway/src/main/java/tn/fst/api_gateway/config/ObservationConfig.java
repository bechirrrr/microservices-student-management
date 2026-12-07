package tn.fst.api_gateway.config;

import io.micrometer.observation.ObservationPredicate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.reactive.observation.ServerRequestObservationContext;

/**
 * Version reactive (WebFlux) : ne pas tracer les appels a /actuator/**
 * (Prometheus les appelle toutes les 5 s).
 */
@Configuration
public class ObservationConfig {

    @Bean
    ObservationPredicate ignoreActuatorRequests() {
        return (name, context) -> {
            if (context instanceof ServerRequestObservationContext serverContext) {
                return !serverContext.getCarrier().getPath().value().startsWith("/actuator");
            }
            return true;
        };
    }
}
