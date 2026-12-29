import { useEffect, useState, FormEvent } from "react";
import { apiFetch } from "../../services/api";

interface Department { departmentId: number; departmentName: string; description?: string; status?: string; }

export default function DepartmentsPage() {
  const [departments, setDepartments] = useState<Department[]>([]);
  const [departmentName, setDepartmentName] = useState("");
  const [description, setDescription] = useState("");
  const [error, setError] = useState("");

  const load = async () => {
    setError("");
    try {
      const data = await apiFetch<Department[]>("/departments");
      setDepartments(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load departments");
    }
  };

  useEffect(() => { load(); }, []);

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    try {
      await apiFetch("/departments", { method: "POST", body: JSON.stringify({ departmentName, description }) });
      setDepartmentName(""); setDescription("");
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to create department");
    }
  };

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <form onSubmit={handleCreate} style={{ display: "flex", gap: 10, flexWrap: "wrap", background: "#FFFFFF", padding: 16, borderRadius: 8, border: "1px solid #E2E8F0", marginBottom: 20 }}>
        <input required placeholder="Department name" value={departmentName} onChange={(e) => setDepartmentName(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input placeholder="Description" value={description} onChange={(e) => setDescription(e.target.value)} style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1", flex: 1 }} />
        <button type="submit" style={{ padding: "8px 16px", borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", fontWeight: 600, cursor: "pointer" }}>Add Department</button>
      </form>
      <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))", gap: 14 }}>
        {departments.length === 0 ? <p style={{ color: "#64748B" }}>No departments yet.</p> : departments.map((d) => (
          <div key={d.departmentId} style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, padding: 16 }}>
            <h3 style={{ margin: 0, color: "#0F172A" }}>{d.departmentName}</h3>
            <p style={{ color: "#64748B", fontSize: 13, marginBottom: 0 }}>{d.description || "Hospital department"}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
