const API_BASE = "http://localhost:8081/api/v1";

function token() {
  return localStorage.getItem("accessToken") || "";
}

function refreshToken() {
  return localStorage.getItem("refreshToken") || "";
}

function setAuth(accessToken, refreshTokenValue) {
  localStorage.setItem("accessToken", accessToken);
  localStorage.setItem("refreshToken", refreshTokenValue);
}

function clearAuth() {
  localStorage.removeItem("accessToken");
  localStorage.removeItem("refreshToken");
}

async function api(path, options = {}) {
  const headers = options.headers || {};
  headers["Content-Type"] = "application/json";
  if (token()) {
    headers["Authorization"] = `Bearer ${token()}`;
  }

  let res = await fetch(`${API_BASE}${path}`, {...options, headers});
  let json = await res.json();

  if (res.status === 401 && refreshToken()) {
    const refreshRes = await fetch(`${API_BASE}/auth/refresh`, {
      method: "POST",
      headers: {"Content-Type": "application/json"},
      body: JSON.stringify({refreshToken: refreshToken(), deviceId: "web"})
    });
    const refreshJson = await refreshRes.json();
    if (refreshJson.code === 0) {
      setAuth(refreshJson.data.accessToken, refreshJson.data.refreshToken);
      headers["Authorization"] = `Bearer ${token()}`;
      res = await fetch(`${API_BASE}${path}`, {...options, headers});
      json = await res.json();
    } else {
      clearAuth();
    }
  }
  if (json.code !== 0) {
    throw new Error(json.message || "request failed");
  }
  return json.data;
}

function qs(name) {
  return new URLSearchParams(window.location.search).get(name);
}
