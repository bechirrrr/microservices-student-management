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
@FeignClient(name = "student-service")
public interface StudentClient {

    @GetMapping("/students/{id}")
    StudentDTO getStudentById(@PathVariable("id") Long id);
}
