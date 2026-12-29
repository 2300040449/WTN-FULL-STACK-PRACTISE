import { useState, FormEvent } from "react";
import { useNavigate, Link } from "react-router-dom";
import { Eye, EyeOff, Lock, Mail } from "lucide-react";
import { apiFetch } from "../../services/api";
import { useAuth } from "../../context/AuthContext";
import type { Role } from "../../types/hms";

export default function LoginPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const data = await apiFetch<{ token: string; userId: number; username: string; email: string; role: Role }>(
        "/auth/login",
        { method: "POST", body: JSON.stringify({ email, password }) }
      );
      login({ userId: data.userId, username: data.username, email: data.email, role: data.role }, data.token);
      if (data.role === "ADMIN") navigate("/admin");
      else if (data.role === "DOCTOR") navigate("/doctor");
      else navigate("/patient");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Login failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight: "100vh", display: "flex", alignItems: "center", justifyContent: "center", background: "#F8FAFC", padding: 24 }}>
      <form onSubmit={handleSubmit} style={{ width: "100%", maxWidth: 420, background: "#FFFFFF", border: "1px solid #E2E8F0", borderRadius: 12, padding: 32 }}>
        <h1 style={{ margin: 0, color: "#0F172A", fontSize: 24 }}>HMS Sign In</h1>
        <p style={{ color: "#64748B", marginTop: 6, marginBottom: 24 }}>Hospital Management System</p>
        {error && <div style={{ background: "#FEF2F2", color: "#DC2626", padding: 10, borderRadius: 6, marginBottom: 16, fontSize: 14 }}>{error}</div>}
        <label style={{ display: "block", fontSize: 13, color: "#1E293B", marginBottom: 6 }}>Email</label>
        <div style={{ position: "relative", marginBottom: 16 }}>
          <Mail size={16} style={{ position: "absolute", left: 10, top: 12, color: "#64748B" }} />
          <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)}
            style={{ width: "100%", boxSizing: "border-box", padding: "10px 12px 10px 34px", borderRadius: 6, border: "1px solid #CBD5E1" }} />
        </div>
        <label style={{ display: "block", fontSize: 13, color: "#1E293B", marginBottom: 6 }}>Password</label>
        <div style={{ position: "relative", marginBottom: 20 }}>
          <Lock size={16} style={{ position: "absolute", left: 10, top: 12, color: "#64748B" }} />
          <input type={showPassword ? "text" : "password"} required value={password} onChange={(e) => setPassword(e.target.value)}
            style={{ width: "100%", boxSizing: "border-box", padding: "10px 36px 10px 34px", borderRadius: 6, border: "1px solid #CBD5E1" }} />
          <button type="button" onClick={() => setShowPassword((v) => !v)}
            style={{ position: "absolute", right: 8, top: 8, background: "transparent", border: "none", cursor: "pointer", color: "#64748B" }}>
            {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
          </button>
        </div>
        <button type="submit" disabled={loading}
          style={{ width: "100%", padding: 12, borderRadius: 6, border: "none", background: "#0D9488", color: "#FFFFFF", fontWeight: 600, cursor: "pointer" }}>
          {loading ? "Signing in..." : "Sign In"}
        </button>
        <p style={{ marginTop: 16, fontSize: 14, color: "#64748B", textAlign: "center" }}>
          New patient? <Link to="/register" style={{ color: "#0D9488" }}>Create account</Link>
        </p>
      </form>
    </div>
  );
}
