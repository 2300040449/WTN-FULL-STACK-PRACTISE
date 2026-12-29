import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { apiFetch } from "../../services/api";
import type { Appointment } from "../../types/hms";

export default function DoctorPatientsPage() {
  const { user } = useAuth();
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!user) return;
    apiFetch<Appointment[]>(`/appointments/doctor/${user.userId}`)
      .then(setAppointments)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load assigned patients"))
      .finally(() => setLoading(false));
  }, [user]);

  const patientMap = appointments.reduce<Record<number, { count: number; lastDate: string; lastStatus: string }>>((acc, a) => {
    const prev = acc[a.patientId];
    if (!prev || a.appointmentDate >= prev.lastDate) {
      acc[a.patientId] = { count: (prev?.count || 0) + 1, lastDate: a.appointmentDate, lastStatus: a.appointmentStatus };
    } else {
      acc[a.patientId] = { ...prev, count: prev.count + 1 };
    }
    return acc;
  }, {});

  const rows = Object.entries(patientMap);

  return (
    <div style={{ display: "grid", gap: 16 }}>
      {error && <div style={{ padding: 12, background: "#FEF2F2", color: "#B91C1C", borderRadius: 6 }}>{error}</div>}
      {loading ? (
        <div style={{ color: "#64748B" }}>Loading assigned patients...</div>
      ) : rows.length === 0 ? (
        <div style={{ padding: 20, background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, color: "#64748B" }}>
          No assigned patients yet.
        </div>
      ) : (
        <table style={{ width: "100%", borderCollapse: "collapse", background: "#FFFFFF", borderRadius: 8, overflow: "hidden" }}>
          <thead>
            <tr style={{ background: "#F1F5F9", textAlign: "left" }}>
              <th style={{ padding: 12 }}>Patient ID</th>
              <th style={{ padding: 12 }}>Appointments</th>
              <th style={{ padding: 12 }}>Latest Date</th>
              <th style={{ padding: 12 }}>Latest Status</th>
            </tr>
          </thead>
          <tbody>
            {rows.map(([patientId, info]) => (
              <tr key={patientId} style={{ borderTop: "1px solid #E2E8F0" }}>
                <td style={{ padding: 12 }}>Patient #{patientId}</td>
                <td style={{ padding: 12 }}>{info.count}</td>
                <td style={{ padding: 12 }}>{info.lastDate}</td>
                <td style={{ padding: 12 }}>{info.lastStatus}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
