import { useEffect, useState } from "react";
import { apiFetch } from "../../services/api";
import type { Appointment } from "../../types/hms";

export default function MyAppointmentsPage() {
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [patientId, setPatientId] = useState("1");
  const [error, setError] = useState("");

  const load = async () => {
    setError("");
    try {
      const data = await apiFetch<Appointment[]>(`/appointments/patient/${patientId}`);
      setAppointments(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load appointments");
    }
  };

  useEffect(() => { load(); }, [patientId]);

  const cancel = async (id: number) => {
    try {
      await apiFetch(`/appointments/${id}/cancel`, { method: "POST" });
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Cancel failed");
    }
  };

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <div style={{ marginBottom: 16 }}>
        <label style={{ fontSize: 13, marginRight: 8 }}>Patient ID:</label>
        <input type="number" value={patientId} onChange={(e) => setPatientId(e.target.value)}
          style={{ width: 90, padding: 6, borderRadius: 6, border: "1px solid #CBD5E1" }} />
      </div>
      <div style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, overflowX: "auto" }}>
        <table style={{ width: "100%", borderCollapse: "collapse", textAlign: "left" }}>
          <thead>
            <tr style={{ background: "#F8FAFC", borderBottom: "1px solid #E2E8F0" }}>
              <th style={{ padding: 12 }}>ID</th>
              <th style={{ padding: 12 }}>Doctor</th>
              <th style={{ padding: 12 }}>Date / Time</th>
              <th style={{ padding: 12 }}>Status</th>
              <th style={{ padding: 12 }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {appointments.length === 0 ? (
              <tr><td colSpan={5} style={{ padding: 16, color: "#64748B" }}>No appointments found.</td></tr>
            ) : appointments.map((a) => (
              <tr key={a.appointmentId} style={{ borderBottom: "1px solid #F1F5F9" }}>
                <td style={{ padding: 12 }}>{a.appointmentId}</td>
                <td style={{ padding: 12 }}>Doctor #{a.doctorId}</td>
                <td style={{ padding: 12 }}>{a.appointmentDate} {a.startTime}</td>
                <td style={{ padding: 12 }}>{a.appointmentStatus}</td>
                <td style={{ padding: 12 }}>
                  {a.appointmentStatus !== "CANCELLED" && a.appointmentStatus !== "COMPLETED" && (
                    <button onClick={() => cancel(a.appointmentId)}
                      style={{ padding: "5px 10px", borderRadius: 6, border: "none", background: "#FEE2E2", color: "#DC2626", cursor: "pointer" }}>
                      Cancel
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
