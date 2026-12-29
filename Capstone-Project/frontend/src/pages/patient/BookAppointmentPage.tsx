import { useEffect, useState, FormEvent } from "react";
import { apiFetch } from "../../services/api";
import type { Doctor } from "../../types/hms";

export default function BookAppointmentPage() {
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [patientId, setPatientId] = useState("1");
  const [doctorId, setDoctorId] = useState("");
  const [appointmentDate, setAppointmentDate] = useState("");
  const [startTime, setStartTime] = useState("10:00");
  const [reasonForVisit, setReasonForVisit] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    apiFetch<Doctor[]>("/doctors")
      .then((list) => setDoctors(Array.isArray(list) ? list : []))
      .catch(() => setDoctors([]));
  }, []);

  const handleBook = async (e: FormEvent) => {
    e.preventDefault();
    setMessage("");
    setError("");
    try {
      await apiFetch("/appointments", {
        method: "POST",
        body: JSON.stringify({
          patientId: Number(patientId),
          doctorId: Number(doctorId),
          appointmentDate,
          startTime,
          reasonForVisit,
        }),
      });
      setMessage("Appointment booked successfully (status: PENDING).");
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Booking failed";
      if (msg.includes("409")) setError("Slot conflict (409): This doctor already has an appointment at this time.");
      else if (msg.includes("503")) setError("Doctor Service unavailable (503): Availability cannot be verified right now.");
      else setError(msg);
    }
  };

  return (
    <form onSubmit={handleBook} style={{ maxWidth: 520, background: "#FFFFFF", padding: 24, borderRadius: 10, border: "1px solid #E2E8F0" }}>
      <h2 style={{ marginTop: 0, color: "#0F172A" }}>Book Appointment</h2>
      {message && <div style={{ background: "#F0FDF4", color: "#16A34A", padding: 10, borderRadius: 6, marginBottom: 14 }}>{message}</div>}
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 14 }}>{error}</div>}
      <label style={{ display: "block", fontSize: 13, marginBottom: 4 }}>Patient ID</label>
      <input required type="number" value={patientId} onChange={(e) => setPatientId(e.target.value)}
        style={{ width: "100%", boxSizing: "border-box", padding: 10, borderRadius: 6, border: "1px solid #CBD5E1", marginBottom: 12 }} />
      <label style={{ display: "block", fontSize: 13, marginBottom: 4 }}>Doctor</label>
      <select required value={doctorId} onChange={(e) => setDoctorId(e.target.value)}
        style={{ width: "100%", boxSizing: "border-box", padding: 10, borderRadius: 6, border: "1px solid #CBD5E1", marginBottom: 12 }}>
        <option value="">Select a doctor</option>
        {doctors.map((d) => (
          <option key={d.doctorId} value={d.doctorId}>
            Dr. {d.firstName} {d.lastName} ({d.specialization})
          </option>
        ))}
      </select>
      <label style={{ display: "block", fontSize: 13, marginBottom: 4 }}>Date</label>
      <input required type="date" value={appointmentDate} onChange={(e) => setAppointmentDate(e.target.value)}
        style={{ width: "100%", boxSizing: "border-box", padding: 10, borderRadius: 6, border: "1px solid #CBD5E1", marginBottom: 12 }} />
      <label style={{ display: "block", fontSize: 13, marginBottom: 4 }}>Start Time</label>
      <input required type="time" value={startTime} onChange={(e) => setStartTime(e.target.value)}
        style={{ width: "100%", boxSizing: "border-box", padding: 10, borderRadius: 6, border: "1px solid #CBD5E1", marginBottom: 12 }} />
      <label style={{ display: "block", fontSize: 13, marginBottom: 4 }}>Reason for Visit</label>
      <input required value={reasonForVisit} onChange={(e) => setReasonForVisit(e.target.value)}
        style={{ width: "100%", boxSizing: "border-box", padding: 10, borderRadius: 6, border: "1px solid #CBD5E1", marginBottom: 16 }} />
      <button type="submit" style={{ width: "100%", padding: 12, borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", fontWeight: 600, cursor: "pointer" }}>
        Confirm Booking
      </button>
    </form>
  );
}
