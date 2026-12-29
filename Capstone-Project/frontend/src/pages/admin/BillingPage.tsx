import { useEffect, useState } from "react";
import { apiFetch } from "../../services/api";

interface Invoice {
  invoiceId: number;
  appointmentId: number;
  patientId: number;
  totalAmount: number;
  paymentStatus: string;
  invoiceDate: string;
}

export default function BillingPage() {
  const [invoices, setInvoices] = useState<Invoice[]>([]);
  const [error, setError] = useState("");

  const load = async () => {
    setError("");
    try {
      const data = await apiFetch<Invoice[]>("/billing");
      setInvoices(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load invoices");
    }
  };

  useEffect(() => { load(); }, []);

  const markPaid = async (id: number) => {
    try {
      await apiFetch(`/billing/${id}/pay`, { method: "PATCH" });
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to record payment");
    }
  };

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <div style={{ background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 8, overflowX: "auto" }}>
        <table style={{ width: "100%", borderCollapse: "collapse", textAlign: "left" }}>
          <thead>
            <tr style={{ background: "#F8FAFC", borderBottom: "1px solid #E2E8F0" }}>
              <th style={{ padding: 12 }}>Invoice #</th>
              <th style={{ padding: 12 }}>Appointment</th>
              <th style={{ padding: 12 }}>Total</th>
              <th style={{ padding: 12 }}>Status</th>
              <th style={{ padding: 12 }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {invoices.length === 0 ? (
              <tr><td colSpan={5} style={{ padding: 16, color: "#64748B" }}>No invoices recorded yet.</td></tr>
            ) : invoices.map((inv) => (
              <tr key={inv.invoiceId} style={{ borderBottom: "1px solid #F1F5F9" }}>
                <td style={{ padding: 12 }}>{inv.invoiceId}</td>
                <td style={{ padding: 12 }}>#{inv.appointmentId}</td>
                <td style={{ padding: 12 }}>{inv.totalAmount}</td>
                <td style={{ padding: 12 }}>{inv.paymentStatus}</td>
                <td style={{ padding: 12 }}>
                  {inv.paymentStatus !== "PAID" && (
                    <button onClick={() => markPaid(inv.invoiceId)} style={{ padding: "5px 10px", borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", cursor: "pointer" }}>
                      Mark Paid (Demo)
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
