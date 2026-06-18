import {
  clearStoredSession,
  getStoredOpaqueToken,
  setStoredOpaqueToken,
} from "./session";

function notifySessionExpired() {
  window.dispatchEvent(new Event("relatos:session-expired"));
}

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL?.replace(/\/$/, "") ||
  "http://localhost:8080";

async function request(path, options = {}) {
  const token = options.auth ? getStoredOpaqueToken() : null;
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {}),
    },
    ...options,
  });

  if (
    response.status === 401 &&
    options.auth &&
    !options.skipAuthRefresh &&
    token
  ) {
    try {
      const refresh = await refreshAuthentication(token);
      setStoredOpaqueToken(refresh.opaqueToken);
      return request(path, { ...options, skipAuthRefresh: true });
    } catch {
      clearStoredSession();
      notifySessionExpired();
    }
  }

  if (!response.ok) {
    let message = "Ocurrió un error inesperado";

    try {
      const errorBody = await response.json();
      message = errorBody.message || message;
    } catch {
      message = response.statusText || message;
    }

    throw new Error(message);
  }

  if (response.status === 204) {
    return null;
  }

  return response.json();
}

export function authenticateUser(payload) {
  return request("/api/auth/token", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export function refreshAuthentication(opaqueToken) {
  return request("/api/auth/refresh", {
    method: "POST",
    body: JSON.stringify({ opaqueToken }),
  });
}

export function getProfile() {
  return request("/api/users/profile", { auth: true });
}

export function getBooks() {
  return request("/api/catalogue/books");
}

export function searchBooks(filters) {
  const params = new URLSearchParams();

  Object.entries(filters).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      params.append(key, value);
    }
  });

  return request(`/api/catalogue/books/search?${params.toString()}`);
}

export function getBookById(id) {
  return request(`/api/catalogue/books/${id}`);
}

export function createOrder(payload) {
  return request("/api/orders", {
    method: "POST",
    auth: true,
    body: JSON.stringify(payload),
  });
}

export function getRecentOrdersByCurrentUser() {
  return request("/api/orders/me/recent", { auth: true });
}

export function buildSupportWebSocketUrl() {
  const url = new URL(API_BASE_URL);
  url.protocol = url.protocol === "https:" ? "wss:" : "ws:";
  url.pathname = "/ws/support";
  url.search = "";
  return url.toString();
}
