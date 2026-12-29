import { FormEvent, useEffect, useState } from "react";
import { apiFetch } from "../../services/api";

interface UserRow {
  userId: number;
  username: string;
  email: string;
  role: string;
  active: boolean;
}

export default function AdminUsersPage() {
  const [users, setUsers] = useState<UserRow[]>([]);
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const load = () => {
    setLoading(true);
    apiFetch<UserRow[]>("/auth/users")
      .then(setUsers)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load users"))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
  }, []);

  const provisionDoctor = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setMessage(null);
    try {
      await apiFetch("/auth/provision-doctor", {
        method: "POST",
        body: JSON.stringify({ username, email, password }),
      });
      setUsername("");
      setEmail("");
      setPassword("");
      setMessage("Doctor account provisioned.");
      load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to provision doctor");
    }
  };

  const toggleStatus = async (u: UserRow) => {
    try {
      await apiFetch(`/auth/users/${u.userId}/status?active=${!u.active}`, { method: "PATCH" });
      load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to update user status");
    }
  };

  return (
    <div style={{ display: "grid", gap: 20 }}>
      <form onSubmit={provisionDoctor} style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0", display: "grid", gap: 12, maxWidth: 480 }}>
        <h3 style={{ margin: 0 }}>Provision Doctor Account</h3>
        <input placeholder="Username" value={username} onChange={(e) => setUsername(e.target.value)} required style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input type="email" placeholder="Doctor Email" value={email} onChange={(e) => setEmail(e.target.value)} required style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input type="password" placeholder="Temporary Password (min 8 chars)" minLength={8} value={password} onChange={(e) => setPassword(e.target.value)} required style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <button type="submit" style={{ padding: "10px 14px", borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", cursor: "pointer" }}>
          Create Doctor Account
        </button>
      </form>

      {message && <div style={{ padding: 12, background: "#ECFDF5", color: "#065F46", borderRadius: 6 }}>{message}</div>}
      {error && <div style={{ padding: 12, background: "#FEF2F2", color: "#B91C1C", borderRadius: 6 }}>{error}</div>}

      {loading ? (
        <div style={{ color: "#64748B" }}>Loading users...</div>
      ) : (
        <table style={{ width: "100%", borderCollapse: "collapse", background: "#FFFFFF", borderRadius: 8, overflow: "hidden" }}>
          <thead>
            <tr style={{ background: "#F1F5F9", textAlign: "left" }}>
              <th style={{ padding: 12 }}>ID</th>
              <th style={{ padding: 12 }}>Username</th>
              <th style={{ padding: 12 }}>Email</th>
              <th style={{ padding: 12 }}>Role</th>
              <th style={{ padding: 12 }}>Status</th>
              <th style={{ padding: 12 }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.userId} style={{ borderTop: "1px solid #E2E8F0" }}>
                <td style={{ padding: 12 }}>{u.userId}</td>
                <td style={{ padding: 12 }}>{u.username}</td>
                <td style={{ padding: 12 }}>{u.email}</td>
                <td style={{ padding: 12 }}>{u.role}</td>
                <td style={{ padding: 12 }}>{u.active ? "ACTIVE" : "INACTIVE"}</td>
                <td style={{ padding: 12 }}>
                  <button onClick={() => toggleStatus(u)} style={{ padding: "4px 10px", borderRadius: 4, border: "1px solid #CBD5E1", background: "#FFFFFF", cursor: "pointer" }}>
                    {u.active ? "Deactivate" : "Activate"}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
