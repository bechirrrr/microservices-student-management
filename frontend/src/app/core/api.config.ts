// Une seule adresse pour tout le backend : l'API Gateway.
// Le frontend ne connait aucun microservice directement (ni leurs ports).
export const API_URL = 'http://localhost:8070';

/** Extrait un message lisible d'une erreur HTTP renvoyee par nos microservices ({"error": "..."}). */
export function errorMessage(err: any): string {
  if (err?.status === 0) {
    return 'Backend injoignable : la Gateway (8070) tourne-t-elle ? CORS est-il configure ?';
  }
  return err?.error?.error ?? err?.message ?? 'Erreur inconnue';
}
