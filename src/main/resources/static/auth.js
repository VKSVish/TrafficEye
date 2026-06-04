// Minimal auth helper for multi-page flow
// - Stores JWT token in localStorage under `trafficeye_token`
// - Provides functions: loginSubmit, registerSubmit, logout, ensureAuthenticated

const API_BASE = '';
const TOKEN_KEY = 'trafficeye_token';

async function loginSubmit(event) {
  if (event) event.preventDefault();
  const badge = document.getElementById('loginBadge').value.trim();
  const password = document.getElementById('loginPassword').value.trim();
  if (!badge || !password) { alert('Please fill badge and password'); return; }

  try {
    const res = await fetch('/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ badgeNumber: badge, password })
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: res.statusText }));
      alert('Login failed: ' + (err.message || res.statusText));
      return;
    }
    const data = await res.json();
    console.log('Login response:', data);
    if (data && data.token) {
      localStorage.setItem(TOKEN_KEY, data.token);
      // optionally store basic user info
      if (data.username) localStorage.setItem('trafficeye_user', data.username);
      alert('Login successful! Redirecting to dashboard...');
      setTimeout(() => {
        window.location.href = '/dashboard.html';
      }, 500);
    } else {
      alert('Login: unexpected response from server - no token received');
    }
  } catch (e) {
    console.error(e);
    alert('Network error during login: ' + e.message);
  }
}

async function registerSubmit(event) {
  if (event) event.preventDefault();
  const badge = document.getElementById('regBadge').value.trim();
  const username = document.getElementById('regUsername').value.trim();
  const password = document.getElementById('regPassword').value.trim();
  if (!badge || !username || !password) { alert('Fill all fields'); return; }

  try {
    const res = await fetch('/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ badgeNumber: badge, username, password })
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: res.statusText }));
      alert('Register failed: ' + (err.message || res.statusText));
      return;
    }
    alert('Registration successful. Please login.');
    window.location.href = '/login.html';
  } catch (e) {
    console.error(e);
    alert('Network error during registration');
  }
}

function logout() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem('trafficeye_user');
  window.location.href = '/login.html';
}

function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

function ensureAuthenticated(redirect=true) {
  const t = getToken();
  if (!t) {
    if (redirect) window.location.href = '/login.html';
    return false;
  }
  return true;
}

// Utility fetch wrapper that injects Authorization header
async function fetchAuth(url, options = {}) {
  const token = getToken();
  const headers = options.headers ? { ...options.headers } : {};
  if (token) headers['Authorization'] = 'Bearer ' + token;
  const res = await fetch(url, { ...options, headers });
  if (res.status === 401) {
    // token invalid/expired
    logout();
    return Promise.reject(new Error('Unauthorized'));
  }
  return res;
}

// Export for module-style usage if loaded as module
window.TrafficEyeAuth = { loginSubmit, registerSubmit, logout, ensureAuthenticated, fetchAuth, getToken };
