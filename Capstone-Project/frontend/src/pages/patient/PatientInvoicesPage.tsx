import { useEffect, useState } from "react";
import { apiFetch } from "../../services/api";

interface Invoice {
  invoiceId: number;
  appointmentId: number;
  totalAmount: number;
  paymentStatus: string;
  invoiceDate: string;
}

export default function PatientInvoicesPage() {
  const [patientId, setPatientId] = useState("1");
  const [invoices, setInvoices] = useState<Invoice[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    apiFetch<Invoice[]>(`/billing/patient/${patientId}`)
      .then((d) => setInvoices(Array.isArray(d) ? d : []))
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load invoices"));
  }, [patientId]);

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <div style={{ marginBottom: 16 }}>
        <label style={{ fontSize: 13, marginRight: 8 }}>Patient ID:</label>
        <input type="number" value={patientId} onChange={(e) => setPatientId(e.target.value)}
          style={{ width: 90, padding: 6, borderRadius: 6, border: "1px solid #CBD5E1" }} />
      </div>
      <div style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, overflowX: "auto" }}>
        <table style={{ width: "100%", borderCollapse: "collapse", textAlign: "left" }}>
          <thead>
            <tr style={{ background: "#F8FAFC", borderBottom: "1px solid #E2E8F0" }}>
              <th style={{ padding: 12 }}>Invoice #</th>
              <th style={{ padding: 12 }}>Appointment</th>
              <th style={{ padding: 12 }}>Date</th>
              <th style={{ padding: 12 }}>Total</th>
              <th style={{ padding: 12 }}>Status</th>
            </tr>
          </thead>
          <tbody>
            {invoices.length === 0 ? (
              <tr><td colSpan={5} style={{ padding: 16, color: "#64748B" }}>No invoices found.</td></tr>
            ) : invoices.map((inv) => (
              <tr key={inv.invoiceId} style={{ borderBottom: "1px solid #F1F5F9" }}>
                <td style={{ padding: 12 }}>{inv.invoiceId}</td>
                <td style={{ padding: 12 }}>#{inv.appointmentId}</td>
                <td style={{ padding: 12 }}>{inv.invoiceDate}</td>
                <td style={{ padding: 12 }}>{inv.totalAmount}</td>
                <td style={{ padding: 12 }}>{inv.paymentStatus}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
