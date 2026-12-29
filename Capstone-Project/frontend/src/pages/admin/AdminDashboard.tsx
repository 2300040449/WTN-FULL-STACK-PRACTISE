import { useEffect, useState } from "react";
import { Users, Stethoscope, Building2, Calendar, Receipt } from "lucide-react";
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from "recharts";
import { apiFetch } from "../../services/api";

interface Counts {
  patients: number;
  doctors: number;
  departments: number;
  appointments: number;
  invoices: number;
}

export default function AdminDashboard() {
  const [counts, setCounts] = useState<Counts>({ patients: 0, doctors: 0, departments: 0, appointments: 0, invoices: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    async function load() {
      setLoading(true);
      setError("");
      try {
        const [patients, doctors, departments, appointments, invoices] = await Promise.all([
          apiFetch<{ content?: unknown[] } | unknown[]>("/patients"),
          apiFetch<unknown[]>("/doctors"),
          apiFetch<unknown[]>("/departments"),
          apiFetch<unknown[]>("/appointments"),
          apiFetch<unknown[]>("/billing"),
        ]);
        if (!active) return;
        const pCount = Array.isArray(patients) ? patients.length : (patients.content?.length ?? 0);
        setCounts({
          patients: pCount,
          doctors: Array.isArray(doctors) ? doctors.length : 0,
          departments: Array.isArray(departments) ? departments.length : 0,
          appointments: Array.isArray(appointments) ? appointments.length : 0,
          invoices: Array.isArray(invoices) ? invoices.length : 0,
        });
      } catch (err) {
        if (active) setError(err instanceof Error ? err.message : "Failed to load live dashboard metrics");
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => { active = false; };
  }, []);

  const cards = [
    { label: "Patients", value: counts.patients, icon: Users },
    { label: "Doctors", value: counts.doctors, icon: Stethoscope },
    { label: "Departments", value: counts.departments, icon: Building2 },
    { label: "Appointments", value: counts.appointments, icon: Calendar },
    { label: "Invoices", value: counts.invoices, icon: Receipt },
  ];

  const chartData = cards.map((c) => ({ name: c.label, count: c.value }));

  return (
    <div>
      {error && (
        <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 12, borderRadius: 8, marginBottom: 16 }}>
          {error} — Ensure API Gateway (:8080), Eureka (:8761), MySQL, and backend services are running.
        </div>
      )}
      <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(170px, 1fr))", gap: 16, marginBottom: 24 }}>
        {cards.map((c) => {
          const Icon = c.icon;
          return (
            <div key={c.label} style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 10, padding: 18 }}>
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", color: "#64748B", fontSize: 13 }}>
                <span>{c.label}</span>
                <Icon size={18} color="#0D9488" />
              </div>
              <div style={{ fontSize: 28, fontWeight: 700, color: "#0F172A", marginTop: 8 }}>
                {loading ? "—" : c.value}
              </div>
            </div>
          );
        })}
      </div>

      <div style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 10, padding: 20 }}>
        <h3 style={{ marginTop: 0, color: "#0F172A" }}>Live Hospital Overview</h3>
        <div style={{ width: "100%", height: 260 }}>
          <ResponsiveContainer>
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
              <XAxis dataKey="name" />
              <YAxis allowDecimals={false} />
              <Tooltip />
              <Bar dataKey="count" fill="#0D9488" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}
