import { useEffect, useState } from "react";
import { apiFetch } from "../../services/api";
import type { Appointment } from "../../types/hms";

export default function DoctorDashboard() {
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [doctorId, setDoctorId] = useState("1");
  const [error, setError] = useState("");

  const load = async () => {
    setError("");
    try {
      const data = await apiFetch<Appointment[]>(`/appointments/doctor/${doctorId}`);
      setAppointments(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load assigned appointments");
    }
  };

  useEffect(() => { load(); }, [doctorId]);

  const setStatus = async (id: number, status: string) => {
    try {
      await apiFetch(`/appointments/${id}/status?status=${status}`, { method: "PATCH" });
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Status update failed");
    }
  };

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <div style={{ marginBottom: 16 }}>
        <label style={{ fontSize: 13, marginRight: 8 }}>Doctor ID:</label>
        <input type="number" value={doctorId} onChange={(e) => setDoctorId(e.target.value)}
          style={{ width: 90, padding: 6, borderRadius: 6, border: "1px solid #CBD5E1" }} />
      </div>
      <div style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, overflowX: "auto" }}>
        <table style={{ width: "100%", borderCollapse: "collapse", textAlign: "left" }}>
          <thead>
            <tr style={{ background: "#F8FAFC", borderBottom: "1px solid #E2E8F0" }}>
              <th style={{ padding: 12 }}>ID</th>
              <th style={{ padding: 12 }}>Patient</th>
              <th style={{ padding: 12 }}>Date / Time</th>
              <th style={{ padding: 12 }}>Status</th>
              <th style={{ padding: 12 }}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {appointments.length === 0 ? (
              <tr><td colSpan={5} style={{ padding: 16, color: "#64748B" }}>No assigned appointments.</td></tr>
            ) : appointments.map((a) => (
              <tr key={a.appointmentId} style={{ borderBottom: "1px solid #F1F5F9" }}>
                <td style={{ padding: 12 }}>{a.appointmentId}</td>
                <td style={{ padding: 12 }}>Patient #{a.patientId}</td>
                <td style={{ padding: 12 }}>{a.appointmentDate} {a.startTime}</td>
                <td style={{ padding: 12 }}>{a.appointmentStatus}</td>
                <td style={{ padding: 12, display: "flex", gap: 6 }}>
                  <button onClick={() => setStatus(a.appointmentId, "CONFIRMED")} style={{ padding: "5px 8px", borderRadius: 6, border: "none", background: "#CCFBF1", color: "#0F766E", cursor: "pointer" }}>Confirm</button>
                  <button onClick={() => setStatus(a.appointmentId, "COMPLETED")} style={{ padding: "5px 8px", borderRadius: 6, border: "none", background: "#DCFCE7", color: "#166534", cursor: "pointer" }}>Complete</button>
                  <button onClick={() => setStatus(a.appointmentId, "CANCELLED")} style={{ padding: "5px 8px", borderRadius: 6, border: "none", background: "#FEE2E2", color: "#DC2626", cursor: "pointer" }}>Cancel</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
