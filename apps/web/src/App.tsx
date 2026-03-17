import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { API_BASE_URL } from "./services/api";
import { ThemeProvider, useTheme } from "./design-system";
import { LanguageSwitcher } from "./components/LanguageSwitcher";
import { Sidebar } from "./components/sidebar/Sidebar";
import { BrowserRouter } from "react-router-dom";

// ─── Inner app — has access to ThemeContext ───────────────────────────────────

function AppContent() {
  const { t } = useTranslation(["common", "auth"]);
  const [message, setMessage] = useState<string | null>(null);
  const { themeMode, toggleTheme } = useTheme();

  // Şimdilik test amaçlı kullanıcı giriş yapmış gibi davranıyoruz
  const isAuthenticated = true;

  useEffect(() => {
    fetch(`${API_BASE_URL}/api/health`)
      .then((res) => {
        if (!res.ok) throw new Error("Network error");
        return res.json();
      })
      .then((data) => setMessage(`${data.service}: ${data.status}`))
      .catch(() => setMessage(t("common:backendError")));
  }, [t]);

  // Eğer giriş yapılmamışsa eski login ekranını gösterebiliriz
  if (!isAuthenticated) {
    return (
      <div
        style={{
          minHeight: "100vh",
          background: "var(--color-bg)",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          fontFamily: "var(--font-sans)",
        }}
      >
        <div
          style={{
            background: "var(--color-card)",
            border: "1px solid var(--color-border)",
            borderRadius: "var(--radius-xl)",
            boxShadow: "var(--shadow-card)",
            padding: "32px",
            width: "100%",
            maxWidth: "400px",
            display: "flex",
            flexDirection: "column",
            gap: "16px",
          }}
        >
          <div
            style={{
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
            }}
          >
            <h1
              style={{
                fontSize: "1.125rem",
                fontWeight: 600,
                color: "var(--color-text-primary)",
                margin: 0,
              }}
            >
              IWMS
            </h1>

            <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
              <LanguageSwitcher />
              <button
                onClick={toggleTheme}
                title={`Switch to ${themeMode === "light" ? "dark" : "light"} mode`}
                style={{
                  display: "flex",
                  alignItems: "center",
                  gap: "6px",
                  height: "32px",
                  padding: "0 12px",
                  borderRadius: "var(--radius-lg)",
                  border: "1px solid var(--color-border)",
                  background: "var(--color-surface)",
                  color: "var(--color-text-secondary)",
                  fontSize: "0.75rem",
                  fontWeight: 500,
                  fontFamily: "var(--font-sans)",
                  cursor: "pointer",
                }}
              >
                {themeMode === "light" ? "🌙 Dark" : "☀️ Light"}
              </button>
            </div>
          </div>

          <p
            style={{
              fontSize: "0.8125rem",
              color: "var(--color-text-muted)",
              margin: 0,
            }}
          >
            {message ?? t("common:loading")}
          </p>

          <div style={{ height: "1px", background: "var(--color-border)" }} />

          <input
            placeholder={t("auth:email")}
            style={{
              height: "38px",
              padding: "0 12px",
              borderRadius: "var(--radius-lg)",
              border: "1px solid var(--color-border)",
              background: "var(--color-surface)",
              color: "var(--color-text-primary)",
              fontSize: "0.875rem",
              fontFamily: "var(--font-sans)",
              outline: "none",
            }}
          />

          <input
            type="password"
            placeholder={t("auth:password")}
            style={{
              height: "38px",
              padding: "0 12px",
              borderRadius: "var(--radius-lg)",
              border: "1px solid var(--color-border)",
              background: "var(--color-surface)",
              color: "var(--color-text-primary)",
              fontSize: "0.875rem",
              fontFamily: "var(--font-sans)",
              outline: "none",
            }}
          />

          <button
            style={{
              height: "38px",
              borderRadius: "var(--radius-lg)",
              border: "none",
              background: "var(--color-primary)",
              color: "var(--color-primary-foreground)",
              fontSize: "0.875rem",
              fontWeight: 500,
              fontFamily: "var(--font-sans)",
              cursor: "pointer",
            }}
          >
            {t("auth:login")}
          </button>
        </div>
      </div>
    );
  }

  // Giriş yapılmışsa sidebar + sağ içerik alanı göster
  return (
    <div className="min-h-screen bg-bg">
      <Sidebar currentUserRole="STUDENT" />

      <main className="ml-64 px-page-padding-x py-page-padding-y">
        <div className="mb-6 flex items-center justify-between">
          <div>
            <h1 className="text-h2 text-text-primary">Dashboard</h1>
            <p className="mt-2 text-body-sm text-text-secondary">
              Sidebar component test screen
            </p>
          </div>

          <div className="flex items-center gap-2">
            <LanguageSwitcher />
            <button
              onClick={toggleTheme}
              className="rounded-control border border-border px-control-padding-x py-control-padding-y text-button text-text-secondary"
            >
              {themeMode === "light" ? "🌙 Dark" : "☀️ Light"}
            </button>
          </div>
        </div>

        <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
          <h2 className="text-h3 text-text-primary">Backend Status</h2>
          <p className="mt-2 text-body text-text-secondary">
            {message ?? t("common:loading")}
          </p>
        </div>

        <div className="mt-6 rounded-card border border-border bg-card p-card-padding shadow-card">
          <h2 className="text-h3 text-text-primary">Current Role</h2>
          <p className="mt-2 text-body text-text-secondary">STUDENT</p>
        </div>

        <div className="mt-6 rounded-card border border-border bg-card p-card-padding shadow-card">
          <h2 className="text-h3 text-text-primary">What to test now</h2>
          <ul className="mt-3 space-y-2 text-body text-text-secondary">
            <li>- Sidebar logo/header görünüyor mu?</li>
            <li>- Navigation item’lar listeleniyor mu?</li>
            <li>- Active item highlight çalışıyor mu?</li>
            <li>- Support card altta görünüyor mu?</li>
            <li>- Contact Advisor butonu çalışıyor mu?</li>
          </ul>
        </div>
      </main>
    </div>
  );
}

// ─── Root — provides the theme context ───────────────────────────────────────

function App() {
  return (
    <ThemeProvider>
      <BrowserRouter>
        <AppContent />
      </BrowserRouter>
    </ThemeProvider>
  );
}

export default App;