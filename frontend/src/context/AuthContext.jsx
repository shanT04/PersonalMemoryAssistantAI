import React from 'react';
import { createContext, useContext, useEffect, useState } from "react";
import { loginUser, registerUser } from "../services/authService";

const STORAGE_KEY = "pmaai-auth";
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [authState, setAuthState] = useState(() => {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : { token: "", user: null };
  });

  useEffect(() => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(authState));
  }, [authState]);

  const value = {
    token: authState.token,
    user: authState.user,
    async login(payload) {
      const data = await loginUser(payload);
      setAuthState({ token: data.token, user: data });
    },
    async register(payload) {
      const data = await registerUser(payload);
      setAuthState({ token: data.token, user: data });
    },
    logout() {
      setAuthState({ token: "", user: null });
    }
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
