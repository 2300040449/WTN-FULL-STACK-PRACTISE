import { useEffect, useState, FormEvent } from "react";
import { apiFetch } from "../../services/api";

interface VisitRecord {
  visitId: number;
  appointmentId: number;
  patientId: number;
  doctorId: number;
  visitDate: string;
  doctorNotes: string;
  recordedDiagnosis: string;
  treatmentNotes: string;
}

export default function MedicalVisitsPage() {
  const [doctorId, setDoctorId] = useState("1");
  const [appointmentId, setAppointmentId] = useState("");
  const [patientId, setPatientId] = useState("");
  const [recordedDiagnosis, setRecordedDiagnosis] = useState("");
  const [doctorNotes, setDoctorNotes] = useState("");
  const [treatmentNotes, setTreatmentNotes] = useState("");
  const [records, setRecords] = useState<VisitRecord[]>([]);
  const [error, setError] = useState("");

  const load = async () => {
    setError("");
    try {
      const data = await apiFetch<VisitRecord[]>(`/visits/doctor/${doctorId}`);
      setRecords(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load visit records");
    }
  };

  useEffect(() => { load(); }, [doctorId]);

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    try {
      await apiFetch("/visits", {
        method: "POST",
        body: JSON.stringify({
          appointmentId: Number(appointmentId),
          patientId: Number(patientId),
          doctorId: Number(doctorId),
          recordedDiagnosis,
          doctorNotes,
          treatmentNotes,
        }),
      });
      setAppointmentId(""); setPatientId(""); setRecordedDiagnosis(""); setDoctorNotes(""); setTreatmentNotes("");
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to save visit record");
    }
  };

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <form onSubmit={handleCreate} style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(160px, 1fr))", gap: 10, background: "#FFFFFF", padding: 16, borderRadius: 8, border: "1px solid #E2E8F0", marginBottom: 20 }}>
        <input required type="number" placeholder="Appointment ID" value={appointmentId} onChange={(e) => setAppointmentId(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required type="number" placeholder="Patient ID" value={patientId} onChange={(e) => setPatientId(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required placeholder="Recorded diagnosis" value={recordedDiagnosis} onChange={(e) => setRecordedDiagnosis(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input placeholder="Doctor notes" value={doctorNotes} onChange={(e) => setDoctorNotes(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input placeholder="Follow-up / treatment notes" value={treatmentNotes} onChange={(e) => setTreatmentNotes(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <button type="submit" style={{ padding: 8, borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", fontWeight: 600, cursor: "pointer" }}>Save Visit Record</button>
      </form>
      <div style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, padding: 16 }}>
        {records.length === 0 ? <p style={{ color: "#64748B", margin: 0 }}>No visit records recorded yet.</p> : records.map((r) => (
          <div key={r.visitId} style={{ padding: "10px 0", borderBottom: "1px solid #F1F5F9" }}>
            <strong>Appointment #{r.appointmentId}</strong> (Patient #{r.patientId}) — {r.recordedDiagnosis}
            <p style={{ margin: "4px 0 0", color: "#64748B", fontSize: 13 }}>{r.doctorNotes}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
