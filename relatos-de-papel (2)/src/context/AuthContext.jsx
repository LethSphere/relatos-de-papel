import { createContext, useEffect, useState } from "react";
import { authenticateUser, getProfile } from "../lib/api";
import {
  clearStoredSession,
  getStoredOpaqueToken,
  getStoredUser,
  setStoredOpaqueToken,
  setStoredUser,
} from "../lib/session";

const AuthContext = createContext();

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [authLoading, setAuthLoading] = useState(true);

  useEffect(() => {
    let ignore = false;

    async function restoreSession() {
      const savedToken = getStoredOpaqueToken();
      const savedUser = getStoredUser();

      if (!savedToken) {
        if (!ignore) {
          setUser(null);
          setAuthLoading(false);
        }
        return;
      }

      if (savedUser && !ignore) {
        setUser(savedUser);
      }

      try {
        const profile = await getProfile();
        if (!ignore) {
          setUser(profile);
          setStoredUser(profile);
        }
      } catch {
        clearStoredSession();
        if (!ignore) {
          setUser(null);
        }
      } finally {
        if (!ignore) {
          setAuthLoading(false);
        }
      }
    }

    restoreSession();
    return () => {
      ignore = true;
    };
  }, []);

  useEffect(() => {
    const handleSessionExpired = () => {
      setUser(null);
      setAuthLoading(false);
    };

    window.addEventListener("relatos:session-expired", handleSessionExpired);
    return () => {
      window.removeEventListener(
        "relatos:session-expired",
        handleSessionExpired
      );
    };
  }, []);

  const login = async (email, password) => {
    const authResponse = await authenticateUser({ email, password });
    setStoredOpaqueToken(authResponse.opaqueToken);
    const profile = await getProfile();
    setUser(profile);
    setStoredUser(profile);
    return true;
  };

  const logout = () => {
    setUser(null);
    clearStoredSession();
  };

  const isAuthenticated = Boolean(user);

  return (
    <AuthContext.Provider
      value={{ user, login, logout, isAuthenticated, authLoading }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export { AuthContext };
