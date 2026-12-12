import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { errorMessage } from '../core/api.config';
import { Department, Student, StudentDetails } from '../core/models';

@Component({
  selector: 'app-students',
  imports: [FormsModule],
  template: `
    <h1>Étudiants</h1>
    <p class="subtitle">student-service (2 instances) · base <code>student_db</code> · via <code>/students</code></p>

    <div class="card">
      <h2>Nouvel étudiant</h2>
      <div class="grid">
        <label>Prénom <input [(ngModel)]="form.firstName"></label>
        <label>Nom <input [(ngModel)]="form.lastName"></label>
        <label>Email <input type="email" [(ngModel)]="form.email"></label>
        <label>Téléphone <input [(ngModel)]="form.phone"></label>
        <label>Date de naissance <input type="date" [(ngModel)]="form.dateOfBirth"></label>
        <label>Adresse <input [(ngModel)]="form.address"></label>
        <label>Département
          <select [(ngModel)]="form.departmentId">
            <option [ngValue]="null">— aucun —</option>
            @for (d of departments(); track d.idDepartment) {
              <option [ngValue]="d.idDepartment">{{ d.name }}</option>
            }
          </select>
        </label>
      </div>
      <div class="actions"><button (click)="create()" [disabled]="!form.firstName || !form.lastName">Ajouter</button></div>
    </div>

    @if (error()) { <div class="alert error">{{ error() }}</div> }

    @if (details(); as d) {
      <div class="card">
        <h2>Détails (student-service → department-service via OpenFeign)</h2>
        <p><strong>{{ d.student.firstName }} {{ d.student.lastName }}</strong> · {{ d.student.email }} · {{ d.student.address }}</p>
        @if (d.department) {
          <div class="alert info">Département : <strong>{{ d.department.name }}</strong> — {{ d.department.location }},
            chef : {{ d.department.head }}</div>
        } @else {
          <div class="alert warning">Aucun département associé.</div>
        }
        <button class="secondary small" (click)="details.set(null)">Fermer</button>
      </div>
    }

    <div class="card">
      <h2>Liste ({{ students().length }})</h2>
      <table>
        <tr><th>#</th><th>Nom</th><th>Email</th><th>Naissance</th><th>Département</th><th></th></tr>
        @for (s of students(); track s.idStudent) {
          <tr>
            <td>{{ s.idStudent }}</td><td>{{ s.firstName }} {{ s.lastName }}</td><td>{{ s.email }}</td>
            <td>{{ s.dateOfBirth }}</td><td>{{ departmentName(s.departmentId) }}</td>
            <td>
              <button class="small secondary" (click)="showDetails(s.idStudent!)">Détails</button>
              <button class="small danger" (click)="remove(s.idStudent!)">Supprimer</button>
            </td>
          </tr>
        } @empty {
          <tr><td colspan="6" class="muted">Aucun étudiant.</td></tr>
        }
      </table>
    </div>
  `
})
export class Students implements OnInit {
  private readonly api = inject(ApiService);
  readonly students = signal<Student[]>([]);
  readonly departments = signal<Department[]>([]);
  readonly details = signal<StudentDetails | null>(null);
  readonly error = signal('');
  form: Student = this.empty();

  ngOnInit() {
    this.load();
    this.api.getDepartments().subscribe({ next: d => this.departments.set(d), error: () => {} });
  }

  load() {
    this.api.getStudents().subscribe({
      next: list => { this.students.set(list); this.error.set(''); },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  create() {
    this.api.createStudent(this.form).subscribe({
      next: () => { this.form = this.empty(); this.load(); },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  showDetails(id: number) {
    this.api.getStudentDetails(id).subscribe({
      next: d => this.details.set(d),
      error: err => this.error.set(errorMessage(err)),
    });
  }

  remove(id: number) {
    this.api.deleteStudent(id).subscribe({ next: () => this.load(), error: err => this.error.set(errorMessage(err)) });
  }

  departmentName(id?: number | null): string {
    return this.departments().find(d => d.idDepartment === id)?.name ?? '—';
  }

  private empty(): Student {
    return { firstName: '', lastName: '', email: '', phone: '', dateOfBirth: '', address: '', departmentId: null };
  }
}
