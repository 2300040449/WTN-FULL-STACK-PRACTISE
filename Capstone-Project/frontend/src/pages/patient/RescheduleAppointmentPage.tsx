import { FormEvent, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { apiFetch } from "../../services/api";

export default function RescheduleAppointmentPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [newDate, setNewDate] = useState("");
  const [newTime, setNewTime] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await apiFetch(`/appointments/${id}/reschedule?newDate=${encodeURIComponent(newDate)}&newTime=${encodeURIComponent(newTime)}`, {
        method: "PUT",
      });
      navigate("/patient/appointments");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to reschedule appointment");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} style={{ background: "#FFFFFF", padding: 24, borderRadius: 8, border: "1px solid #E2E8F0", maxWidth: 420, display: "grid", gap: 14 }}>
      <h3 style={{ margin: 0 }}>Reschedule Appointment #{id}</h3>
      <label>New Date</label>
      <input type="date" value={newDate} onChange={(e) => setNewDate(e.target.value)} required style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
      <label>New Start Time</label>
      <input type="time" value={newTime} onChange={(e) => setNewTime(e.target.value)} required style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
      {error && <div style={{ color: "#B91C1C" }}>{error}</div>}
      <button type="submit" disabled={submitting} style={{ padding: "10px 14px", borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", cursor: "pointer" }}>
        {submitting ? "Updating..." : "Confirm Reschedule"}
      </button>
    </form>
  );
}
