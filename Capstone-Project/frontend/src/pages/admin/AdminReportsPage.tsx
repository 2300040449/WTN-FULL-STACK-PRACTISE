import { useEffect, useState } from "react";
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from "recharts";
import { apiFetch } from "../../services/api";
import type { Appointment } from "../../types/hms";

interface InvoiceRow {
  invoiceId: number;
  totalAmount: number;
  paymentStatus: string;
}

export default function AdminReportsPage() {
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [invoices, setInvoices] = useState<InvoiceRow[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    Promise.all([
      apiFetch<Appointment[]>("/appointments").catch(() => []),
      apiFetch<InvoiceRow[]>("/billing").catch(() => []),
    ])
      .then(([appts, invs]) => {
        setAppointments(appts);
        setInvoices(invs);
      })
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load reports"))
      .finally(() => setLoading(false));
  }, []);

  const statusCounts = Object.entries(
    appointments.reduce<Record<string, number>>((acc, a) => {
      acc[a.appointmentStatus] = (acc[a.appointmentStatus] || 0) + 1;
      return acc;
    }, {})
  ).map(([status, count]) => ({ status, count }));

  const totalRevenue = invoices
    .filter((i) => i.paymentStatus === "PAID")
    .reduce((sum, i) => sum + Number(i.totalAmount || 0), 0);

  const exportCsv = () => {
    const header = "appointmentId,patientId,doctorId,appointmentDate,startTime,status\n";
    const rows = appointments
      .map((a) => `${a.appointmentId},${a.patientId},${a.doctorId},${a.appointmentDate},${a.startTime},${a.appointmentStatus}`)
      .join("\n");
    const blob = new Blob([header + rows], { type: "text/csv" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "hms-appointments-report.csv";
    link.click();
    URL.revokeObjectURL(url);
  };

  if (loading) return <div style={{ color: "#64748B" }}>Loading reports...</div>;

  return (
    <div style={{ display: "grid", gap: 20 }}>
      {error && <div style={{ padding: 12, background: "#FEF2F2", color: "#B91C1C", borderRadius: 6 }}>{error}</div>}
      <div style={{ display: "grid", gridTemplateColumns: "repeat(3, 1fr)", gap: 16 }}>
        <div style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0" }}>
          <div style={{ color: "#64748B", fontSize: 13 }}>Total Appointments</div>
          <div style={{ fontSize: 28, fontWeight: 700 }}>{appointments.length}</div>
        </div>
        <div style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0" }}>
          <div style={{ color: "#64748B", fontSize: 13 }}>Total Invoices</div>
          <div style={{ fontSize: 28, fontWeight: 700 }}>{invoices.length}</div>
        </div>
        <div style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0" }}>
          <div style={{ color: "#64748B", fontSize: 13 }}>Collected Revenue</div>
          <div style={{ fontSize: 28, fontWeight: 700, color: "#0D9488" }}>${totalRevenue.toFixed(2)}</div>
        </div>
      </div>

      <div style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0" }}>
        <div style={{ display: "flex", justifyContent: "space-between", marginBottom: 12 }}>
          <h3 style={{ margin: 0 }}>Appointments by Status</h3>
          <button onClick={exportCsv} style={{ padding: "8px 14px", borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", cursor: "pointer" }}>
            Export CSV
          </button>
        </div>
        <div style={{ width: "100%", height: 260 }}>
          <ResponsiveContainer>
            <BarChart data={statusCounts}>
              <XAxis dataKey="status" />
              <YAxis allowDecimals={false} />
              <Tooltip />
              <Bar dataKey="count" fill="#0D9488" />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}
