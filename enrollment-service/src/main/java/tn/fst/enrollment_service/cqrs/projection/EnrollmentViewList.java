package tn.fst.enrollment_service.cqrs.projection;

import java.util.List;

/**
 * Enveloppe pour renvoyer une LISTE a travers Axon Server.
 * Avec le serialiseur Jackson, une List<EnrollmentView> envoyee seule perd le type de ses elements
 * (Java efface les generiques) : elle revient sous forme de List<LinkedHashMap> et Axon refuse la conversion.
 * Dans un objet, le champ "items" garde son type declare : Jackson sait reconstruire des EnrollmentView.
 */
public record EnrollmentViewList(List<EnrollmentView> items) {
}
