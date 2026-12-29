import { FormEvent, useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { apiFetch } from "../../services/api";

interface ProfileData {
  userId: number;
  username: string;
  email: string;
  role: string;
  active?: boolean;
}

export default function ProfilePage() {
  const { user } = useAuth();
  const [profile, setProfile] = useState<ProfileData | null>(user);
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    apiFetch<ProfileData>("/auth/me")
      .then(setProfile)
      .catch(() => setProfile(user));
  }, [user]);

  const handlePasswordChange = async (e: FormEvent) => {
    e.preventDefault();
    setMessage(null);
    setError(null);
    try {
      await apiFetch("/auth/change-password", {
        method: "POST",
        body: JSON.stringify({ currentPassword, newPassword }),
      });
      setCurrentPassword("");
      setNewPassword("");
      setMessage("Password updated successfully.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to update password");
    }
  };

  return (
    <div style={{ display: "grid", gap: 20, maxWidth: 520 }}>
      <div style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0" }}>
        <h3 style={{ marginTop: 0 }}>Account Profile</h3>
        <p><strong>Username:</strong> {profile?.username}</p>
        <p><strong>Email:</strong> {profile?.email}</p>
        <p><strong>Role:</strong> {profile?.role}</p>
      </div>

      <form onSubmit={handlePasswordChange} style={{ background: "#FFFFFF", padding: 20, borderRadius: 8, border: "1px solid #E2E8F0", display: "grid", gap: 12 }}>
        <h3 style={{ margin: 0 }}>Change Password</h3>
        <input type="password" placeholder="Current Password" value={currentPassword} onChange={(e) => setCurrentPassword(e.target.value)} required style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <input type="password" placeholder="New Password (min 8 chars)" minLength={8} value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required style={{ padding: 8, borderRadius: 6, border: "1px solid #CBD5E1" }} />
        <button type="submit" style={{ padding: "10px 14px", borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", cursor: "pointer" }}>
          Update Password
        </button>
        {message && <div style={{ color: "#065F46" }}>{message}</div>}
        {error && <div style={{ color: "#B91C1C" }}>{error}</div>}
      </form>
    </div>
  );
}
