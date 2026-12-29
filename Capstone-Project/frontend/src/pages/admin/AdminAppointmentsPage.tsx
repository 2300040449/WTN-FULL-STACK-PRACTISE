import { useEffect, useState } from "react";
import { apiFetch } from "../../services/api";
import type { Appointment } from "../../types/hms";

const STATUSES: Appointment["appointmentStatus"][] = [
  "PENDING",
  "CONFIRMED",
  "COMPLETED",
  "CANCELLED",
  "RESCHEDULED",
  "NO_SHOW",
];

export default function AdminAppointmentsPage() {
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [statusFilter, setStatusFilter] = useState<string>("ALL");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = () => {
    setLoading(true);
    setError(null);
    apiFetch<Appointment[]>("/appointments")
      .then(setAppointments)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load appointments"))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
  }, []);

  const updateStatus = async (id: number, status: string) => {
    try {
      await apiFetch<Appointment>(`/appointments/${id}/status?status=${status}`, { method: "PATCH" });
      load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to update status");
    }
  };

  const filtered = statusFilter === "ALL"
    ? appointments
    : appointments.filter((a) => a.appointmentStatus === statusFilter);

  return (
    <div style={{ display: "grid", gap: 16 }}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <select
          aria-label="Filter by status"
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          style={{ padding: "8px 12px", borderRadius: 6, border: "1px solid #CBD5E1" }}
        >
          <option value="ALL">All Statuses</option>
          {STATUSES.map((s) => (
            <option key={s} value={s}>{s}</option>
          ))}
        </select>
        <button onClick={load} style={{ padding: "8px 14px", borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", cursor: "pointer" }}>
          Refresh
        </button>
      </div>

      {error && <div style={{ padding: 12, background: "#FEF2F2", color: "#B91C1C", borderRadius: 6 }}>{error}</div>}

      {loading ? (
        <div style={{ color: "#64748B" }}>Loading appointments...</div>
      ) : filtered.length === 0 ? (
        <div style={{ padding: 24, background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, color: "#64748B" }}>
          No appointments found.
        </div>
      ) : (
        <table style={{ width: "100%", borderCollapse: "collapse", background: "#FFFFFF", borderRadius: 8, overflow: "hidden" }}>
          <thead>
            <tr style={{ background: "#F1F5F9", textAlign: "left" }}>
              <th style={{ padding: 12 }}>ID</th>
              <th style={{ padding: 12 }}>Patient</th>
              <th style={{ padding: 12 }}>Doctor</th>
              <th style={{ padding: 12 }}>Date / Time</th>
              <th style={{ padding: 12 }}>Status</th>
              <th style={{ padding: 12 }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((a) => (
              <tr key={a.appointmentId} style={{ borderTop: "1px solid #E2E8F0" }}>
                <td style={{ padding: 12 }}>#{a.appointmentId}</td>
                <td style={{ padding: 12 }}>Patient #{a.patientId}</td>
                <td style={{ padding: 12 }}>Doctor #{a.doctorId}</td>
                <td style={{ padding: 12 }}>{a.appointmentDate} {a.startTime}</td>
                <td style={{ padding: 12 }}>{a.appointmentStatus}</td>
                <td style={{ padding: 12, display: "flex", gap: 6 }}>
                  <button onClick={() => updateStatus(a.appointmentId, "CONFIRMED")} style={{ padding: "4px 8px", borderRadius: 4, border: "1px solid #0D9488", background: "#FFFFFF", color: "#0D9488", cursor: "pointer" }}>
                    Confirm
                  </button>
                  <button onClick={() => updateStatus(a.appointmentId, "COMPLETED")} style={{ padding: "4px 8px", borderRadius: 4, border: "none", background: "#0D9488", color: "#FFFFFF", cursor: "pointer" }}>
                    Complete
                  </button>
                  <button onClick={() => updateStatus(a.appointmentId, "CANCELLED")} style={{ padding: "4px 8px", borderRadius: 4, border: "none", background: "#DC2626", color: "#FFFFFF", cursor: "pointer" }}>
                    Cancel
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
