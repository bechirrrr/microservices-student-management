import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { errorMessage } from '../core/api.config';
import { EnrollmentView, Student } from '../core/models';

@Component({
  selector: 'app-cqrs',
  imports: [FormsModule],
  template: `
    <h1>Inscriptions (CQRS avec Axon)</h1>
    <p class="subtitle">Écriture et lecture séparées : les boutons envoient des <strong>commandes</strong>,
      la liste est obtenue par des <strong>requêtes</strong>.</p>

    <div class="flow">
      <span>POST /enrollments/commands</span> → <span>Command</span> → <span>Aggregate (règles métier)</span> →
      <span>Event (Axon Server)</span> → <span>Projection</span> → <span>GET /enrollments/queries</span>
    </div>

    <div class="card">
      <h2>Commande : créer une inscription</h2>
      <div class="grid">
        <label>Étudiant
          <select [(ngModel)]="studentId">
            @for (s of students(); track s.idStudent) {
              <option [ngValue]="s.idStudent">{{ s.idStudent }} — {{ s.firstName }} {{ s.lastName }}</option>
            }
          </select>
        </label>
        <label>Cours <input [(ngModel)]="courseName" placeholder="Microservices"></label>
      </div>
      <div class="actions"><button (click)="create()" [disabled]="!studentId || !courseName">Envoyer CreateEnrollmentCommand</button></div>
    </div>

    @if (error()) { <div class="alert error">❌ Commande refusée par l'Aggregate : {{ error() }}</div> }
    @if (success()) { <div class="alert success">{{ success() }}</div> }

    <div class="card">
      <h2>Requête : toutes les inscriptions (modèle de lecture enrollment_view)</h2>
      <table>
        <tr><th>Identifiant (UUID)</th><th>Étudiant</th><th>Cours</th><th>Note</th><th>Statut</th><th>Commandes</th></tr>
        @for (e of list(); track e.enrollmentId) {
          <tr>
            <td><code>{{ e.enrollmentId.substring(0, 8) }}…</code></td>
            <td>{{ e.studentId }}</td><td>{{ e.courseName }}</td><td>{{ e.grade ?? '—' }}</td>
            <td><span class="badge {{ e.status }}">{{ e.status }}</span></td>
            <td class="cmd">
              <input type="number" min="0" max="20" placeholder="note" [(ngModel)]="grades[e.enrollmentId]">
              <button class="small" (click)="grade(e.enrollmentId)">Noter</button>
              <button class="small danger" (click)="cancel(e.enrollmentId)">Annuler</button>
            </td>
          </tr>
        } @empty {
          <tr><td colspan="6" class="muted">Aucune inscription CQRS.</td></tr>
        }
      </table>
      <p class="muted">Essais : une note de 25 (refusée), noter une inscription annulée (refusé), annuler deux fois (refusé).
        L'historique complet des événements est visible dans Axon Server (http://localhost:8024 → Search).</p>
    </div>
  `,
  styles: [`
    .flow { background: #13203a; color: #bfcbdb; padding: 12px 16px; border-radius: 10px; margin-bottom: 20px; font-size: 13px; }
    .flow span { color: #f0a35e; font-weight: 600; }
    .cmd { display: flex; gap: 6px; align-items: center; }
    .cmd input { width: 80px; padding: 5px 8px; }
  `]
})
export class Cqrs implements OnInit {
  private readonly api = inject(ApiService);
  readonly list = signal<EnrollmentView[]>([]);
  readonly students = signal<Student[]>([]);
  readonly error = signal('');
  readonly success = signal('');
  studentId: number | null = null;
  courseName = '';
  grades: Record<string, number | null> = {};

  ngOnInit() {
    this.load();
    this.api.getStudents().subscribe({ next: s => this.students.set(s), error: () => {} });
  }

  // La projection est mise a jour par un evenement, juste apres la commande : on relit apres un court delai
  private reloadSoon() { setTimeout(() => this.load(), 400); }

  load() {
    this.api.cqrsGetAll().subscribe({ next: l => this.list.set(l), error: err => this.error.set(errorMessage(err)) });
  }

  create() {
    this.reset();
    this.api.cqrsCreate(this.studentId!, this.courseName).subscribe({
      next: r => { this.success.set(`EnrollmentCreatedEvent publié · id ${r.enrollmentId}`); this.reloadSoon(); },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  grade(id: string) {
    this.reset();
    const value = this.grades[id];
    if (value === null || value === undefined) { this.error.set('Saisissez une note'); return; }
    this.api.cqrsAssignGrade(id, Number(value)).subscribe({
      next: () => { this.success.set(`GradeAssignedEvent publié (note ${value})`); this.reloadSoon(); },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  cancel(id: string) {
    this.reset();
    this.api.cqrsCancel(id).subscribe({
      next: () => { this.success.set('EnrollmentCancelledEvent publié'); this.reloadSoon(); },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  private reset() { this.error.set(''); this.success.set(''); }
}
