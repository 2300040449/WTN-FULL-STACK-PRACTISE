import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import { apiFetch } from "../../services/api";
import type { Appointment } from "../../types/hms";

export default function PatientDashboard() {
  const { user } = useAuth();
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);

  useEffect(() => {
    if (!user) return;
    apiFetch<Appointment[]>(`/appointments/patient/${user.userId}`).then(setAppointments).catch(() => setAppointments([]));
    apiFetch<{ count: number }>(`/notifications/user/${user.userId}/unread-count`)
      .then((res) => setUnreadCount(res.count))
      .catch(() => setUnreadCount(0));
  }, [user]);

  const upcoming = appointments.filter((a) => a.appointmentStatus === "PENDING" || a.appointmentStatus === "CONFIRMED" || a.appointmentStatus === "RESCHEDULED").length;

  return (
    <div style={{ display: "grid", gap: 20 }}>
      <div style={{ display: "grid", gridTemplateColumns: "repeat(3, 1fr)", gap: 16 }}>
        <div style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0" }}>
          <div style={{ color: "#64748B", fontSize: 13 }}>Upcoming Appointments</div>
          <div style={{ fontSize: 28, fontWeight: 700, color: "#0D9488" }}>{upcoming}</div>
        </div>
        <div style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0" }}>
          <div style={{ color: "#64748B", fontSize: 13 }}>Total Visits</div>
          <div style={{ fontSize: 28, fontWeight: 700 }}>{appointments.length}</div>
        </div>
        <div style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0" }}>
          <div style={{ color: "#64748B", fontSize: 13 }}>Unread Notifications</div>
          <div style={{ fontSize: 28, fontWeight: 700 }}>{unreadCount}</div>
        </div>
      </div>

      <div style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0", display: "flex", gap: 12 }}>
        <Link to="/patient/book" style={{ padding: "10px 16px", background: "#0D9488", color: "#FFFFFF", borderRadius: 6, textDecoration: "none" }}>
          Book Appointment
        </Link>
        <Link to="/patient/doctors" style={{ padding: "10px 16px", background: "#0F172A", color: "#FFFFFF", borderRadius: 6, textDecoration: "none" }}>
          Browse Doctors
        </Link>
        <Link to="/patient/records" style={{ padding: "10px 16px", border: "1px solid #CBD5E1", color: "#1E293B", borderRadius: 6, textDecoration: "none" }}>
          Medical Records
        </Link>
      </div>
    </div>
  );
}
