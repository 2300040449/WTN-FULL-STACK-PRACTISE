import { useEffect, useState, FormEvent } from "react";
import { apiFetch } from "../../services/api";

interface AvailabilitySlot {
  availabilityId: number;
  doctorId: number;
  availableDate: string;
  startTime: string;
  endTime: string;
  slotDurationMinutes: number;
  status: string;
}

export default function AvailabilityPage() {
  const [doctorId, setDoctorId] = useState("1");
  const [slots, setSlots] = useState<AvailabilitySlot[]>([]);
  const [availableDate, setAvailableDate] = useState("");
  const [startTime, setStartTime] = useState("09:00");
  const [endTime, setEndTime] = useState("12:00");
  const [error, setError] = useState("");

  const load = async () => {
    setError("");
    try {
      const data = await apiFetch<AvailabilitySlot[]>(`/doctors/${doctorId}/availability`);
      setSlots(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load availability");
    }
  };

  useEffect(() => { load(); }, [doctorId]);

  const handleAdd = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    try {
      await apiFetch(`/doctors/${doctorId}/availability`, {
        method: "POST",
        body: JSON.stringify({ availableDate, startTime, endTime, slotDurationMinutes: 30 }),
      });
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to save availability");
    }
  };

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <form onSubmit={handleAdd} style={{ display: "flex", gap: 10, flexWrap: "wrap", background: "#FFFFFF", padding: 16, borderRadius: 8, border: "1px solid #E2E8F0", marginBottom: 20 }}>
        <input type="number" value={doctorId} onChange={(e) => setDoctorId(e.target.value)} placeholder="Doctor ID" style={{ width: 90, padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required type="date" value={availableDate} onChange={(e) => setAvailableDate(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required type="time" value={startTime} onChange={(e) => setStartTime(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required type="time" value={endTime} onChange={(e) => setEndTime(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <button type="submit" style={{ padding: "8px 16px", borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", fontWeight: 600, cursor: "pointer" }}>Add Slot</button>
      </form>
      <div style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, padding: 16 }}>
        {slots.length === 0 ? <p style={{ color: "#64748B", margin: 0 }}>No availability slots configured.</p> : slots.map((s) => (
          <div key={s.availabilityId} style={{ padding: "8px 0", borderBottom: "1px solid #F1F5F9" }}>
            {s.availableDate} — {s.startTime} to {s.endTime} ({s.slotDurationMinutes} min) [{s.status}]
          </div>
        ))}
      </div>
    </div>
  );
}
