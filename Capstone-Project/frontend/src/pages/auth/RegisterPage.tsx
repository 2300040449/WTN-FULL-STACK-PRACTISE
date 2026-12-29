import { useState, FormEvent } from "react";
import { useNavigate, Link } from "react-router-dom";
import { apiFetch } from "../../services/api";

export default function RegisterPage() {
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const navigate = useNavigate();

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    if (password.length < 8) {
      setError("Password must be at least 8 characters.");
      return;
    }
    try {
      await apiFetch("/auth/register", {
        method: "POST",
        body: JSON.stringify({ username, email, password }),
      });
      setSuccess("Account created! Redirecting to login...");
      setTimeout(() => navigate("/login"), 1200);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Registration failed");
    }
  };

  return (
    <div style={{ minHeight: "100vh", display: "flex", alignItems: "center", justifyContent: "center", background: "#F8FAFC", padding: 24 }}>
      <form onSubmit={handleSubmit} style={{ width: "100%", maxWidth: 420, background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 12, padding: 32 }}>
        <h1 style={{ margin: 0, color: "#0F172A", fontSize: 24 }}>Patient Registration</h1>
        <p style={{ color: "#64748B", marginTop: 6, marginBottom: 24 }}>Public registration creates a PATIENT account</p>
        {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16, fontSize: 14 }}>{error}</div>}
        {success && <div style={{ background: "#F0FDF4", color: "#16A34A", padding: 10, borderRadius: 6, marginBottom: 16, fontSize: 14 }}>{success}</div>}
        <label style={{ display: "block", fontSize: 13, marginBottom: 6 }}>Username</label>
        <input required value={username} onChange={(e) => setUsername(e.target.value)}
          style={{ width: "100%", boxSizing: "border-box", padding: 10, borderRadius: 6, border: "1px solid #CBD5E1", marginBottom: 14 }} />
        <label style={{ display: "block", fontSize: 13, marginBottom: 6 }}>Email</label>
        <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)}
          style={{ width: "100%", boxSizing: "border-box", padding: 10, borderRadius: 6, border: "1px solid #CBD5E1", marginBottom: 14 }} />
        <label style={{ display: "block", fontSize: 13, marginBottom: 6 }}>Password (min 8 chars)</label>
        <input type="password" required value={password} onChange={(e) => setPassword(e.target.value)}
          style={{ width: "100%", boxSizing: "border-box", padding: 10, borderRadius: 6, border: "1px solid #CBD5E1", marginBottom: 20 }} />
        <button type="submit"
          style={{ width: "100%", padding: 12, borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", fontWeight: 600, cursor: "pointer" }}>
          Register
        </button>
        <p style={{ marginTop: 16, fontSize: 14, color: "#64748B", textAlign: "center" }}>
          Already have an account? <Link to="/login" style={{ color: "#0D9488" }}>Sign in</Link>
        </p>
      </form>
    </div>
  );
}
