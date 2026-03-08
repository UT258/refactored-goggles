import React, { useEffect, useState } from "react";
import {
  createKpi,
  createNotification,
  createRiskScore,
  fetchPlatformSnapshot,
  ingestClaim,
  registerUser
} from "./lib/api";

const defaultSnapshot = {
  users: 0,
  rawClaims: 0,
  kpis: 0,
  riskScores: 0,
  denialPatterns: 0,
  adjusterPerf: 0,
  claimCosts: 0,
  reports: 0,
  notifications: 0
};

const defaultForms = {
  user: {
    name: "",
    role: "ANALYST",
    email: "",
    phone: "",
    password: ""
  },
  claim: {
    claimId: "",
    payloadJson: '{"source":"core"}'
  },
  kpi: {
    claimId: "",
    metricName: "cycle_time",
    metricValue: ""
  },
  risk: {
    claimId: "",
    scoreValue: ""
  },
  notification: {
    userId: "",
    message: "",
    category: "SYSTEM",
    status: "UNREAD"
  }
};

function App() {
  const [snapshot, setSnapshot] = useState(defaultSnapshot);
  const [forms, setForms] = useState(defaultForms);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const loadSnapshot = async () => {
    try {
      const data = await fetchPlatformSnapshot();
      setSnapshot(data);
      setError("");
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadSnapshot();
  }, []);

  const onFieldChange = (group, key, value) => {
    setForms((prev) => ({
      ...prev,
      [group]: {
        ...prev[group],
        [key]: value
      }
    }));
  };

  const submitAction = async (label, action, nextForms) => {
    try {
      setError("");
      setMessage("");
      await action();
      setMessage(`${label} created successfully.`);
      if (nextForms) {
        setForms((prev) => ({ ...prev, ...nextForms }));
      }
      await loadSnapshot();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="app-shell">
      <header className="hero">
        <p className="kicker">ClaimOps Command Center</p>
        <h1>ClaimInsight360</h1>
        <p>Single gateway UI to create and monitor platform data across all microservices.</p>
      </header>

      {loading ? <p className="status">Loading platform metrics...</p> : null}
      {error ? <p className="status error">{error}</p> : null}
      {message ? <p className="status success">{message}</p> : null}

      <section className="grid snapshot-grid">
        {Object.entries(snapshot).map(([key, value]) => (
          <article className="card metric-card" key={key}>
            <h2>{key}</h2>
            <p>{value}</p>
          </article>
        ))}
      </section>

      <section className="grid form-grid">
        <article className="card">
          <h3>Register User</h3>
          <input value={forms.user.name} onChange={(e) => onFieldChange("user", "name", e.target.value)} placeholder="Name" />
          <input value={forms.user.email} onChange={(e) => onFieldChange("user", "email", e.target.value)} placeholder="Email" />
          <input value={forms.user.phone} onChange={(e) => onFieldChange("user", "phone", e.target.value)} placeholder="Phone" />
          <input value={forms.user.password} type="password" onChange={(e) => onFieldChange("user", "password", e.target.value)} placeholder="Password" />
          <select value={forms.user.role} onChange={(e) => onFieldChange("user", "role", e.target.value)}>
            <option>ANALYST</option>
            <option>MANAGER</option>
            <option>FRAUD</option>
            <option>ACTUARY</option>
            <option>EXECUTIVE</option>
            <option>ADMIN</option>
          </select>
          <button
            onClick={() =>
              submitAction("User", () => registerUser(forms.user), {
                user: defaultForms.user
              })
            }
          >
            Create User
          </button>
        </article>

        <article className="card">
          <h3>Ingest Raw Claim</h3>
          <input value={forms.claim.claimId} onChange={(e) => onFieldChange("claim", "claimId", e.target.value)} placeholder="Claim ID" />
          <textarea value={forms.claim.payloadJson} onChange={(e) => onFieldChange("claim", "payloadJson", e.target.value)} rows={4} />
          <button
            onClick={() =>
              submitAction("Claim", () => ingestClaim(forms.claim), {
                claim: defaultForms.claim
              })
            }
          >
            Ingest Claim
          </button>
        </article>

        <article className="card">
          <h3>Create KPI</h3>
          <input value={forms.kpi.claimId} onChange={(e) => onFieldChange("kpi", "claimId", e.target.value)} placeholder="Claim ID" />
          <input value={forms.kpi.metricName} onChange={(e) => onFieldChange("kpi", "metricName", e.target.value)} placeholder="Metric Name" />
          <input value={forms.kpi.metricValue} type="number" onChange={(e) => onFieldChange("kpi", "metricValue", e.target.value)} placeholder="Metric Value" />
          <button
            onClick={() =>
              submitAction("KPI", () =>
                createKpi({
                  ...forms.kpi,
                  metricValue: Number(forms.kpi.metricValue)
                }), {
                kpi: defaultForms.kpi
              })
            }
          >
            Save KPI
          </button>
        </article>

        <article className="card">
          <h3>Create Fraud Score</h3>
          <input value={forms.risk.claimId} onChange={(e) => onFieldChange("risk", "claimId", e.target.value)} placeholder="Claim ID" />
          <input value={forms.risk.scoreValue} type="number" onChange={(e) => onFieldChange("risk", "scoreValue", e.target.value)} placeholder="Score" />
          <button
            onClick={() =>
              submitAction("Risk score", () =>
                createRiskScore({
                  ...forms.risk,
                  scoreValue: Number(forms.risk.scoreValue)
                }), {
                risk: defaultForms.risk
              })
            }
          >
            Save Risk Score
          </button>
        </article>

        <article className="card">
          <h3>Create Notification</h3>
          <input value={forms.notification.userId} type="number" onChange={(e) => onFieldChange("notification", "userId", e.target.value)} placeholder="User ID" />
          <input value={forms.notification.category} onChange={(e) => onFieldChange("notification", "category", e.target.value)} placeholder="Category" />
          <textarea value={forms.notification.message} onChange={(e) => onFieldChange("notification", "message", e.target.value)} rows={3} placeholder="Message" />
          <select value={forms.notification.status} onChange={(e) => onFieldChange("notification", "status", e.target.value)}>
            <option>UNREAD</option>
            <option>READ</option>
            <option>DISMISSED</option>
          </select>
          <button
            onClick={() =>
              submitAction("Notification", () =>
                createNotification({
                  ...forms.notification,
                  userId: Number(forms.notification.userId)
                }), {
                notification: defaultForms.notification
              })
            }
          >
            Send Notification
          </button>
        </article>
      </section>
    </div>
  );
}

export default App;
