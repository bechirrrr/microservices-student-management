import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { errorMessage } from '../core/api.config';
import { Enrollment, EnrollmentDetails, Student } from '../core/models';

@Component({
  selector: 'app-enrollments',
  imports: [FormsModule],
  template: `
    <h1>Inscriptions (CRUD)</h1>
    <p class="subtitle">enrollment-service · base <code>enrollment_db</code> · appelle student-service avec
      OpenFeign protégé par Resilience4j (Retry, Circuit Breaker, Fallback)</p>

    <div class="card">
      <h2>Nouvelle inscription</h2>
      <div class="grid">
        <label>Étudiant
          <select [(ngModel)]="studentId">
            @for (s of students(); track s.idStudent) {
              <option [ngValue]="s.idStudent">{{ s.idStudent }} — {{ s.firstName }} {{ s.lastName }}</option>
            }
          </select>
        </label>
        <label>Ou identifiant manuel (ex. 99 = inexistant) <input type="number" [(ngModel)]="studentId"></label>
        <label>Cours <input [(ngModel)]="courseName" placeholder="DevOps"></label>
      </div>
      <div class="actions"><button (click)="create()" [disabled]="!studentId || !courseName">Inscrire</button></div>
      <p class="muted">Étudiant inexistant → 404 · student-service arrêté → 503 (fallback : inscription refusée)</p>
    </div>

    @if (error()) { <div class="alert error">{{ error() }}</div> }
    @if (success()) { <div class="alert success">{{ success() }}</div> }

    @if (details(); as d) {
      <div class="card">
        <h2>Détails de l'inscription #{{ d.enrollment.idEnrollment }}</h2>
        <p>Cours : <strong>{{ d.enrollment.courseName }}</strong> · statut
          <span class="badge {{ d.enrollment.status }}">{{ d.enrollment.status }}</span></p>
        @if (d.student.firstName === 'Indisponible') {
          <div class="alert warning">⚠️ <strong>Mode dégradé (fallback Resilience4j)</strong> : student-service ne répond pas.
            L'inscription reste lisible, les données de l'étudiant sont temporairement indisponibles.
            <br>Cause détectée : <em>{{ d.student.address }}</em></div>
        } @else {
          <div class="alert info">Étudiant (lu dans student-service) : <strong>{{ d.student.firstName }} {{ d.student.lastName }}</strong>
            · {{ d.student.email }}</div>
        }
        <button class="secondary small" (click)="details.set(null)">Fermer</button>
      </div>
    }

    <div class="card">
      <h2>Liste ({{ enrollments().length }})</h2>
      <table>
        <tr><th>#</th><th>Étudiant</th><th>Cours</th><th>Date</th><th>Note</th><th>Statut</th><th></th></tr>
        @for (e of enrollments(); track e.idEnrollment) {
          <tr>
            <td>{{ e.idEnrollment }}</td><td>{{ e.studentId }}</td><td>{{ e.courseName }}</td>
            <td>{{ e.enrollmentDate }}</td><td>{{ e.grade ?? '—' }}</td>
            <td><span class="badge {{ e.status }}">{{ e.status }}</span></td>
            <td>
              <button class="small secondary" (click)="showDetails(e.idEnrollment!)">Détails</button>
              <button class="small danger" (click)="remove(e.idEnrollment!)">Supprimer</button>
            </td>
          </tr>
        } @empty {
          <tr><td colspan="7" class="muted">Aucune inscription.</td></tr>
        }
      </table>
    </div>
  `
})
export class Enrollments implements OnInit {
  private readonly api = inject(ApiService);
  readonly enrollments = signal<Enrollment[]>([]);
  readonly students = signal<Student[]>([]);
  readonly details = signal<EnrollmentDetails | null>(null);
  readonly error = signal('');
  readonly success = signal('');
  studentId: number | null = null;
  courseName = '';

  ngOnInit() {
    this.load();
    this.api.getStudents().subscribe({ next: s => this.students.set(s), error: () => {} });
  }

  load() {
    this.api.getEnrollments().subscribe({
      next: list => this.enrollments.set(list),
      error: err => this.error.set(errorMessage(err)),
    });
  }

  create() {
    this.error.set(''); this.success.set('');
    this.api.createEnrollment({ studentId: this.studentId!, courseName: this.courseName }).subscribe({
      next: e => { this.success.set(`Inscription #${e.idEnrollment} créée (étudiant vérifié dans student-service).`); this.load(); },
      error: err => this.error.set(`${err.status} : ${errorMessage(err)}`),
    });
  }

  showDetails(id: number) {
    this.error.set('');
    this.api.getEnrollmentDetails(id).subscribe({
      next: d => this.details.set(d),
      error: err => this.error.set(`${err.status} : ${errorMessage(err)}`),
    });
  }

  remove(id: number) {
    this.api.deleteEnrollment(id).subscribe({ next: () => this.load(), error: err => this.error.set(errorMessage(err)) });
  }
}
