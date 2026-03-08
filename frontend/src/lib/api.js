const apiBase = import.meta.env.VITE_API_GATEWAY_URL || "http://localhost:8090";

async function request(path, options = {}) {
  const response = await fetch(`${apiBase}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    },
    ...options
  });

  if (!response.ok) {
    let message = `Request failed: ${path}`;
    try {
      const errorBody = await response.json();
      if (errorBody?.message) {
        message = errorBody.message;
      }
    } catch {
      // Keep default message when error body is not JSON.
    }
    throw new Error(message);
  }

  if (response.status === 204) {
    return null;
  }

  return response.json();
}

export async function fetchPlatformSnapshot() {
  const [
    users,
    rawClaims,
    kpis,
    riskScores,
    denialPatterns,
    adjusterPerf,
    claimCosts,
    reports,
    notifications
  ] = await Promise.all([
    request("/api/identity/users"),
    request("/api/ingestion/claims/raw"),
    request("/api/metrics/kpis"),
    request("/api/fraud/scores"),
    request("/api/denials/patterns"),
    request("/api/operations/adjuster-performance"),
    request("/api/costs/claim-costs"),
    request("/api/dashboard/reports"),
    request("/api/notifications")
  ]);

  return {
    users: users.length,
    rawClaims: rawClaims.length,
    kpis: kpis.length,
    riskScores: riskScores.length,
    denialPatterns: denialPatterns.length,
    adjusterPerf: adjusterPerf.length,
    claimCosts: claimCosts.length,
    reports: reports.length,
    notifications: notifications.length
  };
}

export function registerUser(payload) {
  return request("/api/identity/register", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function ingestClaim(payload) {
  return request("/api/ingestion/claims/raw", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function createKpi(payload) {
  return request("/api/metrics/kpis", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function createRiskScore(payload) {
  return request("/api/fraud/scores", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function createNotification(payload) {
  return request("/api/notifications", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}
