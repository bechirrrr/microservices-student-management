import { Routes } from '@angular/router';

// Chargement "lazy" : chaque page n'est telechargee que lorsqu'on l'ouvre
export const routes: Routes = [
  { path: '', loadComponent: () => import('./pages/dashboard').then(m => m.Dashboard), title: 'Tableau de bord' },
  { path: 'departments', loadComponent: () => import('./pages/departments').then(m => m.Departments), title: 'Départements' },
  { path: 'students', loadComponent: () => import('./pages/students').then(m => m.Students), title: 'Étudiants' },
  { path: 'enrollments', loadComponent: () => import('./pages/enrollments').then(m => m.Enrollments), title: 'Inscriptions' },
  { path: 'cqrs', loadComponent: () => import('./pages/cqrs').then(m => m.Cqrs), title: 'Inscriptions CQRS' },
  { path: 'resilience', loadComponent: () => import('./pages/resilience').then(m => m.Resilience), title: 'Résilience' },
  { path: '**', redirectTo: '' }
];
