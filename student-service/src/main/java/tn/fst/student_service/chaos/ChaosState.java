package tn.fst.student_service.chaos;

import org.springframework.stereotype.Component;

/**
 * Etat de la panne simulee, propre a CETTE instance (en memoire).
 * Chaque instance (8082, 8083...) a donc son propre mode : le frontend active la panne sur toutes.
 */
@Component
public class ChaosState {

    public static final long LATENCY_MS = 7000;   // > 5 s : depasse le read-timeout Feign de enrollment-service

    private volatile ChaosMode mode = ChaosMode.NONE;

    public ChaosMode getMode() {
        return mode;
    }

    public void setMode(ChaosMode mode) {
        this.mode = mode;
    }
}
