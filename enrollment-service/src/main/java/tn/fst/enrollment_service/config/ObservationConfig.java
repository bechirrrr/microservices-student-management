package tn.fst.enrollment_service.config;

import io.micrometer.observation.ObservationPredicate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.observation.ServerRequestObservationContext;

/**
 * Ne pas tracer les appels a /actuator/** (Prometheus les appelle toutes les 5 s) :
 * sinon Zipkin est rempli de traces inutiles et on ne voit plus les vraies requetes.
 */
@Configuration
public class ObservationConfig {

    @Bean
    ObservationPredicate ignoreActuatorRequests() {
        return (name, context) -> {
            if (context instanceof ServerRequestObservationContext serverContext) {
                return !serverContext.getCarrier().getRequestURI().startsWith("/actuator");
            }
            return true;
        };
    }
}
