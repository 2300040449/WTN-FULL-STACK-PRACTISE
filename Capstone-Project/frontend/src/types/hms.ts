export type Role = "ADMIN" | "DOCTOR" | "PATIENT";

export interface AuthUser {
  userId: number;
  username: string;
  email: string;
  role: Role;
}

export interface Patient {
  patientId: number;
  patientCode: string;
  firstName: string;
  lastName: string;
  gender: string;
  phoneNumber: string;
  email: string;
  status: "ACTIVE" | "INACTIVE";
}

export interface Doctor {
  doctorId: number;
  firstName: string;
  lastName: string;
  specialization: string;
  departmentId: number;
  consultationFee: number;
  availabilityStatus: "AVAILABLE" | "UNAVAILABLE";
}

export interface Appointment {
  appointmentId: number;
  patientId: number;
  doctorId: number;
  appointmentDate: string;
  startTime: string;
  reasonForVisit: string;
  appointmentStatus: "PENDING" | "CONFIRMED" | "COMPLETED" | "CANCELLED" | "RESCHEDULED" | "NO_SHOW";
}
