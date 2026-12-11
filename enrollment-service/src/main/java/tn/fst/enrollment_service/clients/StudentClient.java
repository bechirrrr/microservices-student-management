package tn.fst.enrollment_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client OpenFeign vers student-service.
 * name = "student-service" : le nom inscrit dans Eureka, pas une adresse.
 * Feign demande a Eureka ou se trouve le service, puis Spring Cloud LoadBalancer
 * choisit une instance (8082, 8083...) : c'est l'equilibrage de charge.
 */
// Le nom vient de la configuration (Config Server) : le remplacer par un nom errone permet de
// simuler une "URL mal configuree entre microservices". contextId garde les timeouts de student-service.
@FeignClient(name = "${clients.student-service.name:student-service}", contextId = "student-service")
public interface StudentClient {

    @GetMapping("/students/{id}")
    StudentDTO getStudentById(@PathVariable("id") Long id);
}
