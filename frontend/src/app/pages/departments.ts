import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { errorMessage } from '../core/api.config';
import { Department } from '../core/models';

@Component({
  selector: 'app-departments',
  imports: [FormsModule],
  template: `
    <h1>Départements</h1>
    <p class="subtitle">department-service · base <code>department_db</code> · via <code>/departments</code></p>

    <div class="card">
      <h2>Nouveau département</h2>
      <div class="grid">
        <label>Nom <input [(ngModel)]="form.name" placeholder="Informatique"></label>
        <label>Lieu <input [(ngModel)]="form.location" placeholder="Bloc A"></label>
        <label>Téléphone <input [(ngModel)]="form.phone" placeholder="71000000"></label>
        <label>Chef <input [(ngModel)]="form.head" placeholder="Dr. Ben Ali"></label>
      </div>
      <div class="actions"><button (click)="create()" [disabled]="!form.name">Ajouter</button></div>
    </div>

    @if (error()) { <div class="alert error">{{ error() }}</div> }

    <div class="card">
      <h2>Liste ({{ departments().length }})</h2>
      <table>
        <tr><th>#</th><th>Nom</th><th>Lieu</th><th>Téléphone</th><th>Chef</th><th></th></tr>
        @for (d of departments(); track d.idDepartment) {
          <tr>
            <td>{{ d.idDepartment }}</td><td>{{ d.name }}</td><td>{{ d.location }}</td>
            <td>{{ d.phone }}</td><td>{{ d.head }}</td>
            <td><button class="small danger" (click)="remove(d.idDepartment!)">Supprimer</button></td>
          </tr>
        } @empty {
          <tr><td colspan="6" class="muted">Aucun département.</td></tr>
        }
      </table>
    </div>
  `
})
export class Departments implements OnInit {
  private readonly api = inject(ApiService);
  readonly departments = signal<Department[]>([]);
  readonly error = signal('');
  form: Department = this.empty();

  ngOnInit() { this.load(); }

  load() {
    this.api.getDepartments().subscribe({
      next: list => { this.departments.set(list); this.error.set(''); },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  create() {
    this.api.createDepartment(this.form).subscribe({
      next: () => { this.form = this.empty(); this.load(); },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  remove(id: number) {
    this.api.deleteDepartment(id).subscribe({ next: () => this.load(), error: err => this.error.set(errorMessage(err)) });
  }

  private empty(): Department { return { name: '', location: '', phone: '', head: '' }; }
}
