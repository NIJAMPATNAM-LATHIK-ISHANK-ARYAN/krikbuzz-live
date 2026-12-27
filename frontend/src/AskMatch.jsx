import { useState } from "react";

const API = import.meta.env.VITE_API_URL || "http://localhost:8080";

export default function AskMatch() {
  const [form, setForm] = useState({ username: "", email: "", password: "" });
  const [token, setToken] = useState("");
  const [question, setQuestion] = useState("What is the current score?");
  const [answer, setAnswer] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function post(path, body) {
    setBusy(true);
    setError("");
    try {
      const res = await fetch(API + path, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          ...(token && { Authorization: `Bearer ${token}` }),
        },
        body: JSON.stringify(body),
      });
      const data = await res.json().catch(() => ({}));
      if (res.status === 401 && token) setToken("");
      if (!res.ok)
        throw new Error(data.error || `Request failed (${res.status})`);
      return data;
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  async function auth(path) {
    const data = await post(path, form);
    if (data?.token) setToken(data.token);
  }

  async function ask() {
    setAnswer("");
    const data = await post("/api/matches/1/ask", { question });
    if (data) setAnswer(data.answer);
  }

  const field = (name, type = "text") => (
    <input
      type={type}
      placeholder={name}
      aria-label={name}
      value={form[name]}
      onChange={(e) => setForm({ ...form, [name]: e.target.value })}
    />
  );

  return (
    <section className="ask-box">
      <h2>Ask the match</h2>
      {!token ? (
        <>
          <p>Log in, or fill all three fields and sign up.</p>
          {field("username")}
          {field("email", "email")}
          {field("password", "password")}
          <button disabled={busy} onClick={() => auth("/api/auth/login")}>
            Log in
          </button>
          <button disabled={busy} onClick={() => auth("/api/auth/signup")}>
            Sign up
          </button>
        </>
      ) : (
        <>
          <input
            aria-label="question"
            maxLength={500}
            value={question}
            onChange={(e) => setQuestion(e.target.value)}
          />
          <button disabled={busy || !question.trim()} onClick={ask}>
            {busy ? "Please wait..." : "Ask"}
          </button>
        </>
      )}
      {answer && <p>{answer}</p>}
      {error && <p role="alert">{error}</p>}
    </section>
  );
}
