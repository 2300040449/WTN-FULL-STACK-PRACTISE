import { lazy, Suspense, ReactNode } from "react";
import { BrowserRouter, Routes, Route, Navigate, Link } from "react-router-dom";
import { AuthProvider, useAuth } from "./context/AuthContext";
import { ProtectedRoute } from "./routes/ProtectedRoute";
import LoginPage from "./pages/auth/LoginPage";
import RegisterPage from "./pages/auth/RegisterPage";

const AdminDashboard = lazy(() => import("./pages/admin/AdminDashboard"));
const PatientsPage = lazy(() => import("./pages/admin/PatientsPage"));
const DoctorsPage = lazy(() => import("./pages/admin/DoctorsPage"));
const DepartmentsPage = lazy(() => import("./pages/admin/DepartmentsPage"));
const AdminAppointmentsPage = lazy(() => import("./pages/admin/AdminAppointmentsPage"));
const BillingPage = lazy(() => import("./pages/admin/BillingPage"));
const AdminReportsPage = lazy(() => import("./pages/admin/AdminReportsPage"));
const AdminUsersPage = lazy(() => import("./pages/admin/AdminUsersPage"));

const DoctorDashboard = lazy(() => import("./pages/doctor/DoctorDashboard"));
const DoctorCalendarPage = lazy(() => import("./pages/doctor/DoctorCalendarPage"));
const AvailabilityPage = lazy(() => import("./pages/doctor/AvailabilityPage"));
const DoctorPatientsPage = lazy(() => import("./pages/doctor/DoctorPatientsPage"));
const MedicalVisitsPage = lazy(() => import("./pages/doctor/MedicalVisitsPage"));

const PatientDashboard = lazy(() => import("./pages/patient/PatientDashboard"));
const BrowseDoctorsPage = lazy(() => import("./pages/patient/BrowseDoctorsPage"));
const BookAppointmentPage = lazy(() => import("./pages/patient/BookAppointmentPage"));
const MyAppointmentsPage = lazy(() => import("./pages/patient/MyAppointmentsPage"));
const PatientHistoryPage = lazy(() => import("./pages/patient/PatientHistoryPage"));
const RescheduleAppointmentPage = lazy(() => import("./pages/patient/RescheduleAppointmentPage"));
const PatientRecordsPage = lazy(() => import("./pages/patient/PatientRecordsPage"));
const PatientInvoicesPage = lazy(() => import("./pages/patient/PatientInvoicesPage"));

const NotificationsPage = lazy(() => import("./pages/common/NotificationsPage"));
const ProfilePage = lazy(() => import("./pages/common/ProfilePage"));

function PortalShell({ title, links, children }: { title: string; links: { to: string; label: string }[]; children: ReactNode }) {
  const { user, logout } = useAuth();
  return (
    <div style={{ display: "flex", minHeight: "100vh", fontFamily: "system-ui, sans-serif", background: "#F8FAFC", color: "#1E293B" }}>
      <aside style={{ width: 240, background: "#0F172A", color: "#FFFFFF", padding: 20, display: "flex", flexDirection: "column" }}>
        <h2 style={{ color: "#0D9488", marginTop: 0 }}>HMS Portal</h2>
        <p style={{ fontSize: 12, color: "#94A3B8", marginTop: 0 }}>{user?.role} — {user?.username}</p>
        <nav style={{ display: "flex", flexDirection: "column", gap: 6, flex: 1 }}>
          {links.map((l) => (
            <Link key={l.to} to={l.to} style={{ color: "#FFFFFF", textDecoration: "none", padding: "8px 10px", borderRadius: 6, background: "#1E293B" }}>
              {l.label}
            </Link>
          ))}
        </nav>
        <button onClick={logout} style={{ padding: 10, borderRadius: 6, border: "none", background: "#DC2626", color: "#FFFFFF", cursor: "pointer" }}>
          Logout
        </button>
      </aside>
      <main style={{ flex: 1, padding: 32 }}>
        <h1 style={{ marginTop: 0, color: "#0F172A" }}>{title}</h1>
        <Suspense fallback={<div style={{ color: "#64748B" }}>Loading view...</div>}>{children}</Suspense>
      </main>
    </div>
  );
}

const adminLinks = [
  { to: "/admin", label: "Overview" },
  { to: "/admin/patients", label: "Patients" },
  { to: "/admin/doctors", label: "Doctors" },
  { to: "/admin/departments", label: "Departments" },
  { to: "/admin/appointments", label: "Appointments" },
  { to: "/admin/billing", label: "Billing" },
  { to: "/admin/reports", label: "Reports" },
  { to: "/admin/users", label: "Users" },
  { to: "/admin/notifications", label: "Notifications" },
  { to: "/admin/profile", label: "Profile" },
];

const doctorLinks = [
  { to: "/doctor", label: "Assigned Appointments" },
  { to: "/doctor/calendar", label: "Calendar" },
  { to: "/doctor/availability", label: "Availability" },
  { to: "/doctor/patients", label: "Assigned Patients" },
  { to: "/doctor/visits", label: "Visit Records" },
  { to: "/doctor/notifications", label: "Notifications" },
  { to: "/doctor/profile", label: "Profile" },
];

const patientLinks = [
  { to: "/patient", label: "Overview" },
  { to: "/patient/doctors", label: "Browse Doctors" },
  { to: "/patient/book", label: "Book Appointment" },
  { to: "/patient/appointments", label: "My Appointments" },
  { to: "/patient/history", label: "Appointment History" },
  { to: "/patient/records", label: "Medical Records" },
  { to: "/patient/invoices", label: "Invoices" },
  { to: "/patient/notifications", label: "Notifications" },
  { to: "/patient/profile", label: "Profile" },
];

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/unauthorized" element={<div style={{ padding: 40 }}><h1>403 — Unauthorized</h1><Link to="/login">Return to Login</Link></div>} />

          <Route path="/admin" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="Hospital Admin Dashboard" links={adminLinks}><AdminDashboard /></PortalShell></ProtectedRoute>} />
          <Route path="/admin/patients" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="Patient Management" links={adminLinks}><PatientsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/admin/doctors" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="Doctor Management" links={adminLinks}><DoctorsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/admin/departments" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="Department Management" links={adminLinks}><DepartmentsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/admin/appointments" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="Appointment Management" links={adminLinks}><AdminAppointmentsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/admin/billing" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="Billing Management" links={adminLinks}><BillingPage /></PortalShell></ProtectedRoute>} />
          <Route path="/admin/reports" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="Hospital Reports" links={adminLinks}><AdminReportsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/admin/users" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="User Management" links={adminLinks}><AdminUsersPage /></PortalShell></ProtectedRoute>} />
          <Route path="/admin/notifications" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="Notifications" links={adminLinks}><NotificationsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/admin/profile" element={<ProtectedRoute roles={["ADMIN"]}><PortalShell title="My Profile" links={adminLinks}><ProfilePage /></PortalShell></ProtectedRoute>} />

          <Route path="/doctor" element={<ProtectedRoute roles={["DOCTOR"]}><PortalShell title="Doctor Dashboard" links={doctorLinks}><DoctorDashboard /></PortalShell></ProtectedRoute>} />
          <Route path="/doctor/calendar" element={<ProtectedRoute roles={["DOCTOR"]}><PortalShell title="Appointment Calendar" links={doctorLinks}><DoctorCalendarPage /></PortalShell></ProtectedRoute>} />
          <Route path="/doctor/availability" element={<ProtectedRoute roles={["DOCTOR"]}><PortalShell title="Availability Schedule" links={doctorLinks}><AvailabilityPage /></PortalShell></ProtectedRoute>} />
          <Route path="/doctor/patients" element={<ProtectedRoute roles={["DOCTOR"]}><PortalShell title="Assigned Patients" links={doctorLinks}><DoctorPatientsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/doctor/visits" element={<ProtectedRoute roles={["DOCTOR"]}><PortalShell title="Medical Visit Records" links={doctorLinks}><MedicalVisitsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/doctor/notifications" element={<ProtectedRoute roles={["DOCTOR"]}><PortalShell title="Notifications" links={doctorLinks}><NotificationsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/doctor/profile" element={<ProtectedRoute roles={["DOCTOR"]}><PortalShell title="My Profile" links={doctorLinks}><ProfilePage /></PortalShell></ProtectedRoute>} />

          <Route path="/patient" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="Patient Dashboard" links={patientLinks}><PatientDashboard /></PortalShell></ProtectedRoute>} />
          <Route path="/patient/doctors" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="Browse Doctors" links={patientLinks}><BrowseDoctorsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/patient/book" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="Book Appointment" links={patientLinks}><BookAppointmentPage /></PortalShell></ProtectedRoute>} />
          <Route path="/patient/appointments" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="My Appointments" links={patientLinks}><MyAppointmentsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/patient/history" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="Appointment History" links={patientLinks}><PatientHistoryPage /></PortalShell></ProtectedRoute>} />
          <Route path="/patient/appointments/:id/reschedule" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="Reschedule Appointment" links={patientLinks}><RescheduleAppointmentPage /></PortalShell></ProtectedRoute>} />
          <Route path="/patient/records" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="Medical Visit Records" links={patientLinks}><PatientRecordsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/patient/invoices" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="My Invoices" links={patientLinks}><PatientInvoicesPage /></PortalShell></ProtectedRoute>} />
          <Route path="/patient/notifications" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="Notifications" links={patientLinks}><NotificationsPage /></PortalShell></ProtectedRoute>} />
          <Route path="/patient/profile" element={<ProtectedRoute roles={["PATIENT"]}><PortalShell title="My Profile" links={patientLinks}><ProfilePage /></PortalShell></ProtectedRoute>} />

          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
