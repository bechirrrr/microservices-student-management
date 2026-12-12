import { Component, inject, signal, OnInit } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { ApiService } from '../core/api.service';
import { errorMessage } from '../core/api.config';

@Component({
  selector: 'app-dashboard',
  template: `
    <h1>Tableau de bord</h1>
    <p class="subtitle">Architecture microservices Spring Cloud : Config Server, Eureka, API Gateway, OpenFeign,
      Resilience4j, Micrometer / Prometheus / Grafana, Zipkin, CQRS avec Axon.</p>

    <div class="grid">
      <div class="card"><h2>Départements</h2><div class="big">{{ counts().departments }}</div></div>
      <div class="card"><h2>Étudiants</h2><div class="big">{{ counts().students }}</div></div>
      <div class="card"><h2>Inscriptions (CRUD)</h2><div class="big">{{ counts().enrollments }}</div></div>
      <div class="card"><h2>Inscriptions (CQRS)</h2><div class="big">{{ counts().cqrs }}</div></div>
    </div>
    @if (error()) { <div class="alert error">{{ error() }}</div> }

    <div class="card">
      <h2>Équilibrage de charge (Spring Cloud LoadBalancer)</h2>
      <p class="muted">Envoie 6 requêtes <code>GET /students/instance</code> à la Gateway : elle les répartit
        entre les instances de student-service enregistrées dans Eureka.</p>
      <div class="actions"><button (click)="testLoadBalancing()" [disabled]="testing()">Tester le load balancing</button></div>
      @if (instances().length) {
        <div class="lb">
          @for (i of instances(); track $index) {
            <span class="pill">Requête {{ $index + 1 }} → {{ i }}</span>
          }
        </div>
      }
    </div>

    <div class="card">
      <h2>Outils de l'architecture</h2>
      <div class="grid">
        @for (t of tools; track t.name) {
          <a class="tool" [href]="t.url" target="_blank" rel="noopener">
            <strong>{{ t.name }}</strong><span>{{ t.role }}</span><code>{{ t.url }}</code>
          </a>
        }
      </div>
    </div>
  `,
  styles: [`
    .big { font-size: 34px; font-weight: 700; color: #2f6fb3; }
    .lb { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 14px; }
    .pill { background: #13203a; color: #f0a35e; padding: 6px 12px; border-radius: 999px; font-weight: 600; font-size: 13px; }
    .tool { display: flex; flex-direction: column; gap: 4px; padding: 14px; border: 1px solid #dcdfe4;
            border-radius: 10px; text-decoration: none; color: #1a2235; }
    .tool:hover { border-color: #2f6fb3; background: #f8fafc; }
    .tool span { color: #4a5568; font-size: 13px; }
  `]
})
export class Dashboard implements OnInit {
  private readonly api = inject(ApiService);

  readonly counts = signal({ departments: 0, students: 0, enrollments: 0, cqrs: 0 });
  readonly instances = signal<string[]>([]);
  readonly testing = signal(false);
  readonly error = signal('');

  readonly tools = [
    { name: 'Eureka', role: 'Annuaire des services', url: 'http://localhost:8761' },
    { name: 'Config Server', role: 'Configuration centralisée', url: 'http://localhost:8888/application/default' },
    { name: 'Grafana', role: 'Tableaux de bord (métriques)', url: 'http://localhost:3000' },
    { name: 'Prometheus', role: 'Collecte des métriques', url: 'http://localhost:9090/targets' },
    { name: 'Zipkin', role: 'Traçabilité des requêtes', url: 'http://localhost:9411' },
    { name: 'Axon Server', role: 'Event Store (CQRS)', url: 'http://localhost:8024' },
  ];

  async ngOnInit() {
    try {
      const [d, s, e, c] = await Promise.all([
        firstValueFrom(this.api.getDepartments()),
        firstValueFrom(this.api.getStudents()),
        firstValueFrom(this.api.getEnrollments()),
        firstValueFrom(this.api.cqrsGetAll()),
      ]);
      this.counts.set({ departments: d.length, students: s.length, enrollments: e.length, cqrs: c.length });
    } catch (err) {
      this.error.set(errorMessage(err));
    }
  }

  async testLoadBalancing() {
    this.testing.set(true);
    this.instances.set([]);
    for (let i = 0; i < 6; i++) {
      try {
        const r = await firstValueFrom(this.api.getStudentInstance());
        this.instances.update(list => [...list, `${r.host}:${r.port}`]);
      } catch (err) {
        this.instances.update(list => [...list, 'erreur : ' + errorMessage(err)]);
      }
    }
    this.testing.set(false);
  }
}
