import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import { apiFetch } from "../../services/api";
import type { Appointment } from "../../types/hms";

export default function PatientHistoryPage() {
  const { user } = useAuth();
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!user) return;
    apiFetch<Appointment[]>(`/appointments/patient/${user.userId}`)
      .then(setAppointments)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load appointment history"))
      .finally(() => setLoading(false));
  }, [user]);

  return (
    <div style={{ display: "grid", gap: 16 }}>
      {error && <div style={{ padding: 12, background: "#FEF2F2", color: "#B91C1C", borderRadius: 6 }}>{error}</div>}
      {loading ? (
        <div style={{ color: "#64748B" }}>Loading appointment history...</div>
      ) : appointments.length === 0 ? (
        <div style={{ padding: 20, background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, color: "#64748B" }}>
          No appointment history found.
        </div>
      ) : (
        <table style={{ width: "100%", borderCollapse: "collapse", background: "#FFFFFF", borderRadius: 8, overflow: "hidden" }}>
          <thead>
            <tr style={{ background: "#F1F5F9", textAlign: "left" }}>
              <th style={{ padding: 12 }}>ID</th>
              <th style={{ padding: 12 }}>Doctor</th>
              <th style={{ padding: 12 }}>Date / Time</th>
              <th style={{ padding: 12 }}>Reason</th>
              <th style={{ padding: 12 }}>Status</th>
              <th style={{ padding: 12 }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {appointments.map((a) => (
              <tr key={a.appointmentId} style={{ borderTop: "1px solid #E2E8F0" }}>
                <td style={{ padding: 12 }}>#{a.appointmentId}</td>
                <td style={{ padding: 12 }}>Doctor #{a.doctorId}</td>
                <td style={{ padding: 12 }}>{a.appointmentDate} {a.startTime}</td>
                <td style={{ padding: 12 }}>{a.reasonForVisit}</td>
                <td style={{ padding: 12 }}>{a.appointmentStatus}</td>
                <td style={{ padding: 12 }}>
                  {(a.appointmentStatus === "PENDING" || a.appointmentStatus === "CONFIRMED") && (
                    <Link to={`/patient/appointments/${a.appointmentId}/reschedule`} style={{ color: "#0D9488", textDecoration: "none", fontWeight: 600 }}>
                      Reschedule
                    </Link>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
