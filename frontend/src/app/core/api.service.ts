import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import {
  Department, Enrollment, EnrollmentDetails, EnrollmentView, Student, StudentDetails
} from './models';

/**
 * Tous les appels HTTP du frontend. Chaque URL commence par API_URL (la Gateway) :
 *   /departments/**  -> department-service
 *   /students/**     -> student-service (2 instances, load balancing)
 *   /enrollments/**  -> enrollment-service (CRUD + CQRS)
 */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  // ----- department-service -----
  getDepartments(): Observable<Department[]> {
    return this.http.get<Department[]>(`${API_URL}/departments`);
  }
  createDepartment(d: Department): Observable<Department> {
    return this.http.post<Department>(`${API_URL}/departments`, d);
  }
  deleteDepartment(id: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/departments/${id}`);
  }

  // ----- student-service -----
  getStudents(): Observable<Student[]> {
    return this.http.get<Student[]>(`${API_URL}/students`);
  }
  getStudentDetails(id: number): Observable<StudentDetails> {
    return this.http.get<StudentDetails>(`${API_URL}/students/${id}/details`);   // student -> department (Feign)
  }
  createStudent(s: Student): Observable<Student> {
    return this.http.post<Student>(`${API_URL}/students`, s);
  }
  deleteStudent(id: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/students/${id}`);
  }
  getStudentInstance(): Observable<{ service: string; port: string; host: string }> {
    return this.http.get<{ service: string; port: string; host: string }>(`${API_URL}/students/instance`);
  }
  // Panne simulee sur UNE instance (celle choisie par le load balancer)
  setChaos(mode: 'NONE' | 'LATENCY' | 'CORRUPT'): Observable<{ mode: string; instance: string }> {
    return this.http.post<{ mode: string; instance: string }>(`${API_URL}/students/chaos/${mode}`, {});
  }

  // ----- enrollment-service : CRUD classique -----
  getEnrollments(): Observable<Enrollment[]> {
    return this.http.get<Enrollment[]>(`${API_URL}/enrollments`);
  }
  getEnrollmentDetails(id: number): Observable<EnrollmentDetails> {
    return this.http.get<EnrollmentDetails>(`${API_URL}/enrollments/${id}/details`); // enrollment -> student (Feign + Resilience4j)
  }
  createEnrollment(e: Enrollment): Observable<Enrollment> {
    return this.http.post<Enrollment>(`${API_URL}/enrollments`, e);
  }
  deleteEnrollment(id: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/enrollments/${id}`);
  }

  // ----- enrollment-service : CQRS (Axon) -----
  // Ecriture : on envoie des COMMANDES
  cqrsCreate(studentId: number, courseName: string): Observable<{ enrollmentId: string }> {
    return this.http.post<{ enrollmentId: string }>(`${API_URL}/enrollments/commands`, { studentId, courseName });
  }
  cqrsAssignGrade(id: string, grade: number): Observable<unknown> {
    return this.http.put(`${API_URL}/enrollments/commands/${id}/grade`, { grade });
  }
  cqrsCancel(id: string): Observable<unknown> {
    return this.http.delete(`${API_URL}/enrollments/commands/${id}`);
  }
  // Lecture : on envoie des REQUETES
  cqrsGetAll(): Observable<EnrollmentView[]> {
    return this.http.get<EnrollmentView[]>(`${API_URL}/enrollments/queries`);
  }
}
