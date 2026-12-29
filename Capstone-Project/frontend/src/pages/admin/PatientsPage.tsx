import { useEffect, useState, FormEvent } from "react";
import { apiFetch } from "../../services/api";
import type { Patient } from "../../types/hms";

export default function PatientsPage() {
  const [patients, setPatients] = useState<Patient[]>([]);
  const [query, setQuery] = useState("");
  const [error, setError] = useState("");
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [email, setEmail] = useState("");
  const [phoneNumber, setPhoneNumber] = useState("");
  const [gender, setGender] = useState("FEMALE");
  const [dateOfBirth, setDateOfBirth] = useState("2000-01-01");

  const load = async () => {
    setError("");
    try {
      const data = await apiFetch<{ content?: Patient[] } | Patient[]>("/patients");
      setPatients(Array.isArray(data) ? data : (data.content ?? []));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load patients");
    }
  };

  useEffect(() => { load(); }, []);

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    try {
      await apiFetch("/patients", {
        method: "POST",
        body: JSON.stringify({ firstName, lastName, email, phoneNumber, gender, dateOfBirth }),
      });
      setFirstName(""); setLastName(""); setEmail(""); setPhoneNumber("");
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to create patient");
    }
  };

  const handleDeactivate = async (id: number) => {
    try {
      await apiFetch(`/patients/${id}`, { method: "DELETE" });
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to deactivate patient");
    }
  };

  const filtered = patients.filter((p) =>
    `${p.firstName} ${p.lastName} ${p.email}`.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <form onSubmit={handleCreate} style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(150px, 1fr))", gap: 10, background: "#FFFFFF", padding: 16, borderRadius: 8, border: "1px solid #E2E8F0", marginBottom: 20 }}>
        <input required placeholder="First name" value={firstName} onChange={(e) => setFirstName(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required placeholder="Last name" value={lastName} onChange={(e) => setLastName(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input required placeholder="Phone" value={phoneNumber} onChange={(e) => setPhoneNumber(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <select value={gender} onChange={(e) => setGender(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }}>
          <option value="FEMALE">Female</option>
          <option value="MALE">Male</option>
          <option value="OTHER">Other</option>
        </select>
        <input required type="date" value={dateOfBirth} onChange={(e) => setDateOfBirth(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <button type="submit" style={{ padding: 8, borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", fontWeight: 600, cursor: "pointer" }}>Add Patient</button>
      </form>

      <input placeholder="Search patients..." value={query} onChange={(e) => setQuery(e.target.value)}
        style={{ width: "100%", maxWidth: 320, padding: 8, borderRadius: 6, border: "1px solid #CBD5E1", marginBottom: 12 }} />

      <div style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, overflowX: "auto" }}>
        <table style={{ width: "100%", borderCollapse: "collapse", textAlign: "left" }}>
          <thead>
            <tr style={{ background: "#F8FAFC", borderBottom: "1px solid #E2E8F0" }}>
              <th style={{ padding: 12 }}>Code</th>
              <th style={{ padding: 12 }}>Name</th>
              <th style={{ padding: 12 }}>Email</th>
              <th style={{ padding: 12 }}>Status</th>
              <th style={{ padding: 12 }}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {filtered.length === 0 ? (
              <tr><td colSpan={5} style={{ padding: 16, color: "#64748B" }}>No patient records found.</td></tr>
            ) : filtered.map((p) => (
              <tr key={p.patientId} style={{ borderBottom: "1px solid #F1F5F9" }}>
                <td style={{ padding: 12 }}>{p.patientCode}</td>
                <td style={{ padding: 12 }}>{p.firstName} {p.lastName}</td>
                <td style={{ padding: 12 }}>{p.email}</td>
                <td style={{ padding: 12 }}>{p.status}</td>
                <td style={{ padding: 12 }}>
                  {p.status === "ACTIVE" && (
                    <button onClick={() => handleDeactivate(p.patientId)}
                      style={{ padding: "6px 10px", borderRadius: 6, border: "none", background: "#FEE2E2", color: "#DC2626", cursor: "pointer" }}>
                      Deactivate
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
