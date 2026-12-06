'use client';
import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { api } from './api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const refreshUser = useCallback(async () => {
    const me = await api('/api/auth/me');
    setUser(me);
    return me;
  }, []);

  useEffect(() => {
    if (!localStorage.getItem('skillgap_token')) {
      setLoading(false);
      return;
    }
    refreshUser()
      .catch(() => localStorage.removeItem('skillgap_token'))
      .finally(() => setLoading(false));
  }, [refreshUser]);

  const finish = (res) => {
    localStorage.setItem('skillgap_token', res.token);
    setUser(res.user);
  };
  const login = async (email, password) => finish(await api('/api/auth/login', { method: 'POST', body: { email, password } }));
  const register = async (name, email, password) =>
    finish(await api('/api/auth/register', { method: 'POST', body: { name, email, password } }));
  const logout = () => {
    localStorage.removeItem('skillgap_token');
    setUser(null);
    window.location.href = '/login';
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, refreshUser }}>{children}</AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
