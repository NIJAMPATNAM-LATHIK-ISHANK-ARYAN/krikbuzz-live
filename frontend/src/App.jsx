import { useEffect, useState } from "react";
import { Activity, Radio, Wifi, ChevronRight } from "lucide-react";
import AskMatch from "./AskMatch";
import "./App.css";

const API = import.meta.env.VITE_API_URL || "http://localhost:8080";
const WS = API.replace(/^http/, "ws");

function App() {
  const [match, setMatch] = useState(null);
  const [balls, setBalls] = useState([]);
  const [status, setStatus] = useState("CONNECTING");
  const [error, setError] = useState("");

  useEffect(() => {
    let socket;
    let active = true;
    let reconnectTimer;
    let scoreTimer;

    async function fetchMatch() {
      const response = await fetch(`${API}/api/matches`);
      if (!response.ok) throw new Error("Backend unavailable");
      const matches = await response.json();
      if (active && matches.length) setMatch(matches[0]);
      return matches[0];
    }

    async function connect() {
      try {
        const selected = await fetchMatch();
        if (!active) return;
        if (!selected) {
          setError("No match available yet.");
          return;
        }
        setError("");

        const res = await fetch(
          `${API}/api/matches/${selected.id}/balls?since=0`,
        );
        if (res.ok && active) setBalls(await res.json());
        if (!active) return;

        socket = new WebSocket(`${WS}/ws?matchId=${selected.id}&since=0`);
        socket.onopen = () => active && setStatus("LIVE");
        socket.onmessage = (event) => {
          const data = JSON.parse(event.data);
          if (data.type !== "ball") return;
          setBalls((previous) =>
            previous.some((ball) => ball.seq === data.seq)
              ? previous
              : [...previous, data],
          );
          clearTimeout(scoreTimer);
          scoreTimer = setTimeout(() => fetchMatch().catch(() => {}), 300);
        };
        socket.onclose = () => {
          if (active) {
            setStatus("RECONNECTING");
            reconnectTimer = setTimeout(connect, 3000);
          }
        };
      } catch {
        if (active) {
          setStatus("RECONNECTING");
          setError("Server is waking up. This can take about a minute.");
          reconnectTimer = setTimeout(connect, 5000);
        }
      }
    }

    connect();

    return () => {
      active = false;
      clearTimeout(reconnectTimer);
      clearTimeout(scoreTimer);
      socket?.close();
    };
  }, []);

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#">
          <span className="brand-mark">
            <Activity size={23} />
          </span>
          <span>
            KRIK<span className="brand-accent">BUZZ</span>
          </span>
        </a>
        <nav className="nav-links">
          <a className="active" href="#score">
            Match Centre
          </a>
          <a href="#feed">Commentary</a>
          <a href="#ask">Ask AI</a>
        </nav>
        <div className={`connection ${status === "LIVE" ? "connected" : ""}`}>
          <span className="connection-dot" />
          {status}
        </div>
      </header>

      <main className="container">
        <section className="hero">
          <div className="hero-copy">
            <div className="eyebrow">
              <span /> THE GAME, IN REAL TIME
            </div>
            <h1>
              CRICKET NEVER
              <br />
              <span>STANDS STILL.</span>
            </h1>
            <p>Every delivery. Every decision. Every moment that matters.</p>
          </div>
          <div className="hero-decoration">
            <Activity size={110} strokeWidth={0.8} />
          </div>
        </section>

        {error && <div className="error-message">{error}</div>}

        <section className="match-section" id="score">
          <div className="section-heading">
            <div>
              <span className="section-kicker">MATCH CENTRE</span>
              <h2>Live Scoreboard</h2>
            </div>
            <span className="live-tag">
              <Radio size={14} /> LIVE
            </span>
          </div>

          <div className="score-card">
            <div className="score-card-top">
              <span className="match-label">T20 CRICKET</span>
              <span className="match-state">
                {match?.status || "AWAITING MATCH"}
              </span>
            </div>
            <div className="match-venue">
              {match?.venue || "Match venue not available"}
            </div>
            <div className="score-main">
              <div className="team-block">
                <div className="team-badge">
                  {(match?.teamA || "A").slice(0, 3).toUpperCase()}
                </div>
                <h3>{match?.teamA || "TEAM A"}</h3>
              </div>
              <div className="score-display">
                <div className="score-number">
                  {match?.currentScore ?? 0}
                  <span>/{match?.currentWickets ?? 0}</span>
                </div>
                <div className="score-over">
                  OVERS <strong>{match?.currentOver ?? 0}</strong>
                </div>
              </div>
              <div className="team-block">
                <div className="team-badge team-badge-alt">
                  {(match?.teamB || "B").slice(0, 3).toUpperCase()}
                </div>
                <h3>{match?.teamB || "TEAM B"}</h3>
              </div>
            </div>
            <div className="score-bottom">
              <span>INNINGS {match?.currentInnings || 1}</span>
              <span>
                <Wifi size={14} /> REAL-TIME UPDATES
              </span>
            </div>
          </div>
        </section>

        <section className="feed-section" id="feed">
          <div className="section-heading">
            <div>
              <span className="section-kicker">DELIVERY TRACKER</span>
              <h2>Ball-by-ball</h2>
            </div>
            <span className="delivery-count">{balls.length} deliveries</span>
          </div>
          <div className="feed-card">
            {balls.length === 0 ? (
              <div className="empty-state">
                <Activity size={25} />
                <p>Waiting for the next delivery...</p>
              </div>
            ) : (
              [...balls]
                .reverse()
                .slice(0, 12)
                .map((ball) => (
                  <div className="delivery-row" key={ball.seq}>
                    <span className="delivery-over">
                      {ball.overNumber}.{ball.ballNumber}
                    </span>
                    <span
                      className={`delivery-result ${ball.wicketType ? "is-wicket" : ""}`}
                    >
                      {ball.wicketType
                        ? "W"
                        : (ball.runs ?? 0) + (ball.extras ?? 0)}
                    </span>
                    <span className="delivery-description">
                      {ball.commentary ||
                        (ball.wicketType ? "Wicket" : "Runs scored")}
                    </span>
                    <ChevronRight className="delivery-arrow" size={16} />
                  </div>
                ))
            )}
          </div>
        </section>

        <div id="ask">
          <AskMatch />
        </div>

        <footer>
          <div className="footer-brand">
            KRIK<span>BUZZ</span>
          </div>
          <p>BUILT FOR THE LOVE OF CRICKET.</p>
          <span>© 2026 KRIKBUZZ LIVE</span>
        </footer>
      </main>
    </div>
  );
}

export default App;
