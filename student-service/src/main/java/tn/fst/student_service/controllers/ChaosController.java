package tn.fst.student_service.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import tn.fst.student_service.chaos.ChaosMode;
import tn.fst.student_service.chaos.ChaosState;

import java.net.InetAddress;
import java.util.Map;

/**
 * Active / desactive une panne simulee sur l'instance qui recoit la requete.
 *   POST /students/chaos/LATENCY | CORRUPT | NONE
 * Reponse : le mode + l'instance concernee (hote:port), pour savoir quelles instances sont touchees.
 */
@RestController
@RequestMapping("/students/chaos")
public class ChaosController {

    private final ChaosState chaosState;

    @Value("${server.port}")
    private String port;

    public ChaosController(ChaosState chaosState) {
        this.chaosState = chaosState;
    }

    @GetMapping
    public Map<String, String> current() {
        return response();
    }

    @PostMapping("/{mode}")
    public Map<String, String> set(@PathVariable ChaosMode mode) {
        chaosState.setMode(mode);
        return response();
    }

    private Map<String, String> response() {
        return Map.of("mode", chaosState.getMode().name(), "instance", instanceId());
    }

    /** hote:port -> distingue aussi deux conteneurs Docker qui ecoutent sur le meme port. */
    String instanceId() {
        try {
            return InetAddress.getLocalHost().getHostName() + ":" + port;
        } catch (Exception e) {
            return "localhost:" + port;
        }
    }
}
