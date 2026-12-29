import { useEffect, useState } from "react";
import { apiFetch } from "../../services/api";

interface Notification {
  notificationId: number;
  notificationType: string;
  title: string;
  message: string;
  readStatus: boolean;
  createdAt: string;
}

export default function NotificationsPage() {
  const [items, setItems] = useState<Notification[]>([]);
  const [userId, setUserId] = useState("1");
  const [error, setError] = useState("");

  const load = async () => {
    setError("");
    try {
      const data = await apiFetch<Notification[]>(`/notifications/user/${userId}`);
      setItems(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load notifications");
    }
  };

  useEffect(() => { load(); }, [userId]);

  const markRead = async (id: number) => {
    try {
      await apiFetch(`/notifications/${id}/read?userId=${userId}`, { method: "PATCH" });
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to mark notification read");
    }
  };

  return (
    <div>
      {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16 }}>{error}</div>}
      <div style={{ marginBottom: 16 }}>
        <label style={{ fontSize: 13, marginRight: 8 }}>User ID:</label>
        <input type="number" value={userId} onChange={(e) => setUserId(e.target.value)}
          style={{ width: 90, padding: 6, borderRadius: 6, border: "1px solid #CBD5E1" }} />
      </div>
      <div style={{ display: "flex", flexDirection: "column", gap: 10 }}>
        {items.length === 0 ? <p style={{ color: "#64748B" }}>No notifications yet.</p> : items.map((n) => (
          <div key={n.notificationId} style={{ background: n.readStatus ? "#FFFFFF" : "#F0FDFA", border: "1px solid #E2E8F0", borderRadius: 8, padding: 14, display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <div>
              <strong>{n.title}</strong>
              <p style={{ margin: "4px 0 0", color: "#64748B", fontSize: 14 }}>{n.message}</p>
            </div>
            {!n.readStatus && (
              <button onClick={() => markRead(n.notificationId)}
                style={{ padding: "6px 10px", borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", cursor: "pointer" }}>
                Mark Read
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
