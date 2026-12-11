// Formes des donnees echangees avec les microservices (memes champs que les DTO Java).

export interface Department {
  idDepartment?: number;
  name: string;
  location: string;
  phone: string;
  head: string;
}

export interface Student {
  idStudent?: number;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  dateOfBirth: string;      // format AAAA-MM-JJ
  address: string;
  departmentId?: number | null;
}

export interface StudentDetails {
  student: Student;
  department: Department | null;
}

export type Status = 'ACTIVE' | 'COMPLETED' | 'DROPPED' | 'FAILED' | 'WITHDRAWN';

export interface Enrollment {
  idEnrollment?: number;
  studentId: number;
  courseName: string;
  enrollmentDate?: string;
  grade?: number | null;
  status?: Status;
}

export interface EnrollmentDetails {
  enrollment: Enrollment;
  student: Student;
}

// Modele de LECTURE du CQRS (table enrollment_view)
export interface EnrollmentView {
  enrollmentId: string;
  studentId: number;
  courseName: string;
  enrollmentDate: string;
  grade: number | null;
  status: Status;
}
