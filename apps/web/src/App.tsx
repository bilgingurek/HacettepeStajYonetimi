import { useEffect, useState } from "react";
import { API_BASE_URL } from "./services/api";
import { ThemeProvider, useTheme } from "./design-system";

// ─── Inner app — has access to ThemeContext ───────────────────────────────────

function AppContent() {
    const [message, setMessage] = useState("Loading...");
    const { themeMode, toggleTheme } = useTheme();

    useEffect(() => {
        fetch(`${API_BASE_URL}/api/health`)
            .then(res => {
                if (!res.ok) throw new Error("Network error");
                return res.json();
            })
            .then(data => setMessage(`${data.service}: ${data.status}`))
            .catch(() => setMessage("Backend connection failed"));
    }, []);

    return (
        <div style={{
            minHeight: "100vh",
            background: "var(--color-bg)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            fontFamily: "var(--font-sans)",
        }}>
            <div style={{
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
            }}>
                {/* Header row */}
                <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between" }}>
                    <h1 style={{
                        fontSize: "1.125rem",
                        fontWeight: 600,
                        color: "var(--color-text-primary)",
                        margin: 0,
                    }}>
                        IWMS
                    </h1>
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
                            boxShadow: "var(--shadow-xs)",
                        }}
                    >
                        {themeMode === "light" ? "🌙 Dark" : "☀️ Light"}
                    </button>
                </div>

                {/* Status */}
                <p style={{
                    fontSize: "0.8125rem",
                    color: "var(--color-text-muted)",
                    margin: 0,
                }}>
                    {message}
                </p>

                {/* Divider */}
                <div style={{ height: "1px", background: "var(--color-border)" }} />

                {/* Input */}
                <input
                    placeholder="Type something…"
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
                        transition: "border-color 0.15s ease",
                    }}
                    onFocus={e => (e.target.style.borderColor = "var(--color-primary)")}
                    onBlur={e => (e.target.style.borderColor = "var(--color-border)")}
                />

                {/* Button */}
                <button style={{
                    height: "38px",
                    borderRadius: "var(--radius-lg)",
                    border: "none",
                    background: "var(--color-primary)",
                    color: "var(--color-primary-foreground)",
                    fontSize: "0.875rem",
                    fontWeight: 500,
                    fontFamily: "var(--font-sans)",
                    cursor: "pointer",
                    boxShadow: "var(--shadow-sm)",
                }}>
                    Submit
                </button>
            </div>
        </div>
    );
}

// ─── Root — provides the theme context ───────────────────────────────────────

function App() {
    return (
        <ThemeProvider>
            <AppContent />
        </ThemeProvider>
    );
}

export default App;