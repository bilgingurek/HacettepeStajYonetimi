import { useEffect, useState } from "react";
import { API_BASE_URL } from "./services/api";

function App() {
    const [message, setMessage] = useState("Loading...");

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
        <div style={{ padding: "2rem", fontFamily: "sans-serif" }}>
            <h1>IWMS</h1>
            <p>Frontend is running.</p>
            <p>Backend says: {message}</p>
        </div>
    );
}

export default App;