package tn.fst.student_service.chaos;

/** Pannes que l'on peut simuler sur cette instance de student-service (demonstration de la resilience). */
public enum ChaosMode {
    NONE,      // fonctionnement normal
    LATENCY,   // GET /students/{id} repond en 7 s  -> defaillance de temps de reponse (> 5 s)
    CORRUPT    // GET /students/{id} renvoie des donnees erronees -> reponse incorrecte
}
