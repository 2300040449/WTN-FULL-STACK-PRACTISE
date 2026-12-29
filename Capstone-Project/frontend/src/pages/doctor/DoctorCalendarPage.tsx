import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { apiFetch } from "../../services/api";
import type { Appointment } from "../../types/hms";

export default function DoctorCalendarPage() {
  const { user } = useAuth();
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [selectedDate, setSelectedDate] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!user) return;
    apiFetch<Appointment[]>(`/appointments/doctor/${user.userId}`)
      .then(setAppointments)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load calendar"))
      .finally(() => setLoading(false));
  }, [user]);

  const filtered = selectedDate
    ? appointments.filter((a) => a.appointmentDate === selectedDate)
    : appointments;

  const grouped = filtered.reduce<Record<string, Appointment[]>>((acc, a) => {
    acc[a.appointmentDate] = acc[a.appointmentDate] || [];
    acc[a.appointmentDate].push(a);
    return acc;
  }, {});

  return (
    <div style={{ display: "grid", gap: 16 }}>
      <div style={{ display: "flex", gap: 12, alignItems: "center" }}>
        <label>Filter Date:</label>
        <input type="date" value={selectedDate} onChange={(e) => setSelectedDate(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        {selectedDate && (
          <button onClick={() => setSelectedDate("")} style={{ padding: "6px 12px", borderRadius: 6, border: "1px solid #CBD5E1", background: "#FFFFFF", cursor: "pointer" }}>
            Clear
          </button>
        )}
      </div>
      {error && <div style={{ padding: 12, background: "#FEF2F2", color: "#B91C1C", borderRadius: 6 }}>{error}</div>}
      {loading ? (
        <div style={{ color: "#64748B" }}>Loading schedule...</div>
      ) : Object.keys(grouped).length === 0 ? (
        <div style={{ padding: 20, background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, color: "#64748B" }}>
          No scheduled appointments.
        </div>
      ) : (
        Object.entries(grouped)
          .sort(([d1], [d2]) => d1.localeCompare(d2))
          .map(([date, items]) => (
            <div key={date} style={{ background: "#FFFFFF", padding: 16, borderRadius: 8, border: "1px solid #E2E8F0" }}>
              <h3 style={{ marginTop: 0, color: "#0D9488" }}>{date}</h3>
              {items.map((a) => (
                <div key={a.appointmentId} style={{ padding: "8px 0", borderTop: "1px solid #F1F5F9", display: "flex", justifyContent: "space-between" }}>
                  <span>{a.startTime} — Patient #{a.patientId} ({a.reasonForVisit || "Consultation"})</span>
                  <strong>{a.appointmentStatus}</strong>
                </div>
              ))}
            </div>
          ))
      )}
    </div>
  );
}
