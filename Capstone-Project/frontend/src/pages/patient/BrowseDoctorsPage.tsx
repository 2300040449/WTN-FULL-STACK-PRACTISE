import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "../../services/api";
import type { Doctor } from "../../types/hms";

interface Department {
  departmentId: number;
  name: string;
}

export default function BrowseDoctorsPage() {
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [deptId, setDeptId] = useState<string>("ALL");
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    Promise.all([
      apiFetch<Doctor[]>("/doctors"),
      apiFetch<Department[]>("/departments").catch(() => []),
    ])
      .then(([docs, depts]) => {
        setDoctors(docs);
        setDepartments(depts);
      })
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load doctors"))
      .finally(() => setLoading(false));
  }, []);

  const filtered = doctors.filter((d) => {
    const matchesDept = deptId === "ALL" || String(d.departmentId) === deptId;
    const fullName = `${d.firstName} ${d.lastName} ${d.specialization}`.toLowerCase();
    return matchesDept && fullName.includes(query.toLowerCase());
  });

  return (
    <div style={{ display: "grid", gap: 16 }}>
      <div style={{ display: "flex", gap: 12 }}>
        <input placeholder="Search doctor or specialization..." value={query} onChange={(e) => setQuery(e.target.value)} style={{ flex: 1, padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <select value={deptId} onChange={(e) => setDeptId(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }}>
          <option value="ALL">All Departments</option>
          {departments.map((dep) => (
            <option key={dep.departmentId} value={String(dep.departmentId)}>{dep.name}</option>
          ))}
        </select>
      </div>
      {error && <div style={{ padding: 12, background: "#FEF2F2", color: "#B91C1C", borderRadius: 6 }}>{error}</div>}
      {loading ? (
        <div style={{ color: "#64748B" }}>Loading doctors...</div>
      ) : filtered.length === 0 ? (
        <div style={{ padding: 20, background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, color: "#64748B" }}>
          No matching doctors found.
        </div>
      ) : (
        <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(260px, 1fr))", gap: 16 }}>
          {filtered.map((d) => (
            <div key={d.doctorId} style={{ background: "#FFFFFF", padding: 16, borderRadius: 8, border: "1px solid #E2E8F0" }}>
              <h3 style={{ marginTop: 0 }}>Dr. {d.firstName} {d.lastName}</h3>
              <p style={{ color: "#64748B", margin: "4px 0" }}>{d.specialization}</p>
              <p style={{ margin: "4px 0" }}>Fee: ${d.consultationFee}</p>
              <p style={{ margin: "4px 0", color: d.availabilityStatus === "AVAILABLE" ? "#0D9488" : "#DC2626" }}>
                {d.availabilityStatus}
              </p>
              <Link to="/patient/book" style={{ display: "inline-block", marginTop: 8, padding: "8px 12px", background: "#0D9488", color: "#FFFFFF", borderRadius: 6, textDecoration: "none" }}>
                Book Now
              </Link>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
