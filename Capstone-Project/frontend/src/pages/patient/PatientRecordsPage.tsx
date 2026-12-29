import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { apiFetch } from "../../services/api";

interface VisitRecordRow {
  visitId: number;
  appointmentId: number;
  doctorId: number;
  diagnosis: string;
  prescription: string;
  notes?: string;
}

export default function PatientRecordsPage() {
  const { user } = useAuth();
  const [records, setRecords] = useState<VisitRecordRow[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!user) return;
    apiFetch<VisitRecordRow[]>(`/visits/patient/${user.userId}`)
      .then(setRecords)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load medical records"))
      .finally(() => setLoading(false));
  }, [user]);

  return (
    <div style={{ display: "grid", gap: 16 }}>
      {error && <div style={{ padding: 12, background: "#FEF2F2", color: "#B91C1C", borderRadius: 6 }}>{error}</div>}
      {loading ? (
        <div style={{ color: "#64748B" }}>Loading medical records...</div>
      ) : records.length === 0 ? (
        <div style={{ padding: 20, background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, color: "#64748B" }}>
          No medical visit records available.
        </div>
      ) : (
        records.map((r) => (
          <div key={r.visitId} style={{ background: "#FFFFFF", padding: 18, borderRadius: 8, border: "1px solid #E2E8F0" }}>
            <h3 style={{ marginTop: 0, color: "#0D9488" }}>Visit #{r.visitId} — Appointment #{r.appointmentId}</h3>
            <p><strong>Doctor:</strong> #{r.doctorId}</p>
            <p><strong>Diagnosis:</strong> {r.diagnosis}</p>
            <p><strong>Prescription:</strong> {r.prescription}</p>
            {r.notes && <p><strong>Notes:</strong> {r.notes}</p>}
          </div>
        ))
      )}
    </div>
  );
}
