import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ApiService } from '../core/api.service';
import { errorMessage } from '../core/api.config';
import { Enrollment } from '../core/models';

type Mode = 'NONE' | 'LATENCY' | 'CORRUPT';

interface TestResult {
  time: string;
  durationMs: number;
  status: string;
  kind: 'success' | 'warning' | 'error';
  message: string;
}

@Component({
  selector: 'app-resilience',
  imports: [FormsModule],
  template: `
    <h1>Résilience : les 5 types de défaillance</h1>
    <p class="subtitle">enrollment-service appelle student-service (OpenFeign). Chaque appel est protégé par
      <strong>Retry</strong> (3 × 500 ms), <strong>Circuit Breaker</strong>, <strong>timeout</strong> (5 s),
      <strong>validation de la réponse</strong> et un <strong>Fallback</strong>.</p>

    <div class="card">
      <h2>1. Provoquer une panne</h2>
      <table>
        <tr><th>Défaillance</th><th>Comment la provoquer</th><th>Mécanisme qui la gère</th></tr>
        <tr><td><strong>1. Disponibilité</strong></td>
          <td>Arrêter student-service (IntelliJ : Stop · Docker : <code>docker stop ms-student-service-1 ms-student-service-2</code>)</td>
          <td>Eureka retire l'instance · Load balancer vers l'autre instance · Retry · Circuit Breaker · Fallback</td></tr>
        <tr><td><strong>2. Temps de réponse</strong></td>
          <td><button class="small" (click)="chaos('LATENCY')" [disabled]="busy()">Activer la latence (7 s)</button></td>
          <td>Timeout Feign 5 s · appels lents (&gt; 3 s) comptés par le Circuit Breaker · Fallback</td></tr>
        <tr><td><strong>3. Réponse incorrecte</strong></td>
          <td><button class="small" (click)="chaos('CORRUPT')" [disabled]="busy()">Activer les données corrompues</button></td>
          <td>Validation de la réponse (id, nom, email) → exception → Retry · Circuit Breaker · Fallback</td></tr>
        <tr><td><strong>4. Erreur réseau</strong></td>
          <td>Config Server : <code>clients.student-service.name: student-servce</code> puis redémarrer enrollment-service</td>
          <td>Aucune instance trouvée (503) → Retry · Fallback « erreur réseau »</td></tr>
        <tr><td><strong>5. Dépendance externe</strong></td>
          <td>Arrêter MySQL (Docker : <code>docker stop ms-mysql</code>)</td>
          <td>student-service renvoie 500 → Fallback « dépendance » · enrollment-service renvoie 503 clair · health DOWN</td></tr>
      </table>
      <div class="actions">
        <button class="secondary" (click)="chaos('NONE')" [disabled]="busy()">✅ Tout réparer (mode normal)</button>
      </div>
      @if (chaosInfo()) { <div class="alert info">{{ chaosInfo() }}</div> }
    </div>

    <div class="card">
      <h2>2. Observer la réaction</h2>
      <div class="grid">
        <label>Inscription à tester (GET /enrollments/&#123;id&#125;/details)
          <select [(ngModel)]="enrollmentId">
            @for (e of enrollments(); track e.idEnrollment) {
              <option [ngValue]="e.idEnrollment">#{{ e.idEnrollment }} — étudiant {{ e.studentId }} — {{ e.courseName }}</option>
            }
          </select>
        </label>
      </div>
      <div class="actions">
        <button (click)="test()" [disabled]="busy() || !enrollmentId">Lancer un appel</button>
        <button class="secondary" (click)="burst()" [disabled]="busy() || !enrollmentId">Lancer 6 appels (ouvrir le circuit)</button>
        <button class="secondary" (click)="results.set([])">Effacer</button>
      </div>
      @if (busy()) { <p class="muted">⏳ Appel en cours… (avec la latence, jusqu'à ~16 s : 3 essais × 5 s de timeout)</p> }

      <table>
        <tr><th>Heure</th><th>Durée</th><th>HTTP</th><th>Résultat</th></tr>
        @for (r of results(); track $index) {
          <tr>
            <td>{{ r.time }}</td><td>{{ (r.durationMs / 1000).toFixed(1) }} s</td><td>{{ r.status }}</td>
            <td><span class="alert {{ r.kind }} inline">{{ r.message }}</span></td>
          </tr>
        } @empty {
          <tr><td colspan="4" class="muted">Aucun appel. Activez une panne puis lancez un appel.</td></tr>
        }
      </table>
      <p class="muted">À observer en parallèle : <code>http://localhost:8084/actuator/health</code> (état du circuit),
        Grafana « Microservices - Vue d'ensemble », et Zipkin (les 3 tentatives du Retry apparaissent dans la trace).</p>
    </div>
  `,
  styles: [`.inline { display: inline-block; margin: 0; padding: 4px 10px; }`]
})
export class Resilience implements OnInit {
  private readonly api = inject(ApiService);
  readonly enrollments = signal<Enrollment[]>([]);
  readonly results = signal<TestResult[]>([]);
  readonly busy = signal(false);
  readonly chaosInfo = signal('');
  enrollmentId: number | null = null;

  ngOnInit() {
    this.api.getEnrollments().subscribe({
      next: list => { this.enrollments.set(list); this.enrollmentId = list[0]?.idEnrollment ?? null; },
      error: err => this.chaosInfo.set(errorMessage(err)),
    });
  }

  /**
   * La panne est stockee dans CHAQUE instance de student-service. La Gateway repartit les appels
   * en round robin : on rappelle donc jusqu'a retomber sur une instance deja vue (= toutes touchees).
   */
  async chaos(mode: Mode) {
    this.busy.set(true);
    const seen: string[] = [];
    try {
      for (let i = 0; i < 6; i++) {
        const r = await firstValueFrom(this.api.setChaos(mode));
        if (seen.includes(r.instance)) break;
        seen.push(r.instance);
      }
      this.chaosInfo.set(`Mode ${mode} appliqué sur ${seen.length} instance(s) : ${seen.join(', ')}`);
    } catch (err) {
      this.chaosInfo.set('Impossible de changer le mode : ' + errorMessage(err));
    }
    this.busy.set(false);
  }

  async test() {
    this.busy.set(true);
    await this.callOnce();
    this.busy.set(false);
  }

  async burst() {
    this.busy.set(true);
    for (let i = 0; i < 6; i++) {
      await this.callOnce();
    }
    this.busy.set(false);
  }

  private async callOnce() {
    const start = performance.now();
    const time = new Date().toLocaleTimeString();
    try {
      const d = await firstValueFrom(this.api.getEnrollmentDetails(this.enrollmentId!));
      const ms = performance.now() - start;
      if (d.student.firstName === 'Indisponible') {
        this.add({ time, durationMs: ms, status: '200', kind: 'warning', message: 'Fallback : ' + d.student.address });
      } else {
        this.add({ time, durationMs: ms, status: '200', kind: 'success',
          message: `OK : ${d.student.firstName} ${d.student.lastName} (${d.student.email ?? 'sans email'})` });
      }
    } catch (err: any) {
      this.add({ time, durationMs: performance.now() - start, status: String(err.status), kind: 'error', message: errorMessage(err) });
    }
  }

  private add(r: TestResult) {
    this.results.update(list => [r, ...list]);
  }
}
