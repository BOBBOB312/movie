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

function parseJwtPayload() {
  const t = token();
  if (!t) return null;
  try {
    const parts = t.split('.');
    if (parts.length !== 3) return null;
    return JSON.parse(atob(parts[1].replace(/-/g,'+').replace(/_/g,'/')));
  } catch (e) { return null; }
}

function buildNav(activePage) {
  const payload = parseJwtPayload();
  const loggedIn = !!payload;
  const isAdmin = payload && (payload.role === 'ROLE_ADMIN' || payload.role === 'ADMIN');
  const username = payload ? payload.username : '';

  const navEl = document.getElementById('mainNav');
  if (!navEl) return;

  const adminLink = isAdmin ? `<a class="nav-link${activePage === 'admin' ? ' active' : ''}" href="/admin.html">管理后台</a>` : '';

  let rightLinks = '';
  if (loggedIn) {
    rightLinks = `
      <a class="nav-link${activePage === 'profile' ? ' active' : ''}" href="/profile.html">个人中心</a>
      ${adminLink}
      <span class="nav-link disabled" style="opacity:.7">${username}</span>`;
  } else {
    rightLinks = `<a class="nav-link${activePage === 'login' ? ' active' : ''}" href="/login.html">登录</a>`;
  }

  navEl.innerHTML = `
    <div class="container">
      <a class="navbar-brand" href="/index.html">MovieHub</a>
      <div class="navbar-nav">
        <a class="nav-link${activePage === 'movies' ? ' active' : ''}" href="/movies.html">电影列表</a>
        ${rightLinks}
      </div>
    </div>`;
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
      location.href = '/login.html';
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

// Auth guard: redirect to login if not authenticated
(function() {
  const page = location.pathname;
  const publicPages = ['/login.html', '/register.html', '/index.html', '/movies.html'];
  if (!publicPages.includes(page) && !token()) {
    location.href = '/login.html';
  }
})();
