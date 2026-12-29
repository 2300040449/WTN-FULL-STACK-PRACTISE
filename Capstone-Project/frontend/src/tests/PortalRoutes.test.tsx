import { render, screen, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import App from "../App";
import { AuthProvider } from "../context/AuthContext";
import { MemoryRouter } from "react-router-dom";
import PatientsPage from "../pages/admin/PatientsPage";

describe("PortalRoutes & PatientsPage", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("redirects unauthenticated user from /admin to /login", async () => {
    window.history.pushState({}, "", "/admin");
    render(<App />);
    await waitFor(() => {
      expect(screen.getByRole("heading", { name: /HMS Sign In/i })).toBeTruthy();
    });
  });

  it("shows empty state when PatientsPage API fails", async () => {
    vi.spyOn(globalThis, "fetch").mockRejectedValueOnce(new Error("API 503: Service Unavailable"));
    render(
      <AuthProvider>
        <MemoryRouter>
          <PatientsPage />
        </MemoryRouter>
      </AuthProvider>
    );
    await waitFor(() => {
      expect(screen.getByText(/No patient records found/i)).toBeTruthy();
    });
  });

  it("shows empty state when PatientsPage returns empty array", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValueOnce(
      new Response(JSON.stringify([]), { status: 200, headers: { "Content-Type": "application/json" } })
    );
    render(
      <AuthProvider>
        <MemoryRouter>
          <PatientsPage />
        </MemoryRouter>
      </AuthProvider>
    );
    await waitFor(() => {
      expect(screen.getByText(/No patient records found/i)).toBeTruthy();
    });
  });
});
