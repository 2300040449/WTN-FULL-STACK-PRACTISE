import { useEffect, useState, FormEvent } from "react";
import { apiFetch } from "../../services/api";
import type { Doctor } from "../../types/hms";

interface Department { departmentId: number; departmentName: string; description?: string; }

export default function DoctorsPage() {
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [specialization, setSpecialization] = useState("");
  const [departmentId, setDepartmentId] = useState("");
  const [email, setEmail] = useState("");
  const [consultationFee, setConsultationFee] = useState("500");
  const [error, setError] = useState("");

  const load = async () => {
    setError("");
    try {
      const [docs, depts] = await Promise.all([
        apiFetch<Doctor[]>("/doctors"),
        apiFetch<Department[]>("/departments"),
      ]);
      setDoctors(Array.isArray(docs) ? docs : []);
      setDepartments(Array.isArray(depts) ? depts : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load doctors");
    }
  };

  useEffect(() => { load(); }, []);

  const handleAdd = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    try {
      await apiFetch("/doctors", {
        method: "POST",
        body: JSON.stringify({
          firstName, lastName, specialization,
          departmentId: Number(departmentId),
          email,
          consultationFee: Number(consultationFee),
        }),
      });
      setFirstName(""); setLastName(""); setSpecialization(""); setEmail("");
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to create doctor");
    }
  };

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <form onSubmit={handleAdd} style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(150px, 1fr))", gap: 10, background: "#FFFFFF", padding: 16, borderRadius: 8, border: "1px solid #E2E8F0", marginBottom: 20 }}>
        <input required placeholder="First name" value={firstName} onChange={(e) => setFirstName(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required placeholder="Last name" value={lastName} onChange={(e) => setLastName(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required placeholder="Specialization" value={specialization} onChange={(e) => setSpecialization(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <select required value={departmentId} onChange={(e) => setDepartmentId(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }}>
          <option value="">Department</option>
          {departments.map((d) => <option key={d.departmentId} value={d.departmentId}>{d.departmentName}</option>)}
        </select>
        <input required type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required type="number" placeholder="Fee" value={consultationFee} onChange={(e) => setConsultationFee(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <button type="submit" style={{ padding: 8, borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", fontWeight: 600, cursor: "pointer" }}>Add Doctor</button>
      </form>
      <div style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, overflowX: "auto" }}>
        <table style={{ width: "100%", borderCollapse: "collapse", textAlign: "left" }}>
          <thead>
            <tr style={{ background: "#F8FAFC", borderBottom: "1px solid #E2E8F0" }}>
              <th style={{ padding: 12 }}>Name</th>
              <th style={{ padding: 12 }}>Specialization</th>
              <th style={{ padding: 12 }}>Fee</th>
              <th style={{ padding: 12 }}>Status</th>
            </tr>
          </thead>
          <tbody>
            {doctors.length === 0 ? (
              <tr><td colSpan={4} style={{ padding: 16, color: "#64748B" }}>No doctors found.</td></tr>
            ) : doctors.map((d) => (
              <tr key={d.doctorId} style={{ borderBottom: "1px solid #F1F5F9" }}>
                <td style={{ padding: 12 }}>Dr. {d.firstName} {d.lastName}</td>
                <td style={{ padding: 12 }}>{d.specialization}</td>
                <td style={{ padding: 12 }}>{d.consultationFee}</td>
                <td style={{ padding: 12 }}>{d.availabilityStatus}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
