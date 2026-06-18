const TOKEN_KEY = "relatosOpaqueToken";
const USER_KEY = "relatosUser";

export function getStoredOpaqueToken() {
  return window.localStorage.getItem(TOKEN_KEY);
}

export function setStoredOpaqueToken(token) {
  window.localStorage.setItem(TOKEN_KEY, token);
}

export function removeStoredOpaqueToken() {
  window.localStorage.removeItem(TOKEN_KEY);
}

export function getStoredUser() {
  const raw = window.localStorage.getItem(USER_KEY);
  return raw ? JSON.parse(raw) : null;
}

export function setStoredUser(user) {
  window.localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function removeStoredUser() {
  window.localStorage.removeItem(USER_KEY);
}

export function clearStoredSession() {
  removeStoredOpaqueToken();
  removeStoredUser();
}
