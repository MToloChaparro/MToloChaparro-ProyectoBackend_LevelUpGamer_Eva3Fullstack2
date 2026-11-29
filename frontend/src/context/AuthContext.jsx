import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api, tokenStore } from '../services/api';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  // loading=true mientras se valida el token guardado (evita redirigir al login al recargar)
  const [loading, setLoading] = useState(() => Boolean(tokenStore.get()));

  useEffect(() => {
    const token = tokenStore.get();
    if (!token) {
      setLoading(false); // FIX: sin token, no hay nada que validar
      return;
    }
    api.me()
      .then(setUser)
      // FIX: solo limpiamos tokens si el error es 401 (token inválido).
      // Antes, un 500 del backend cerraba la sesión del usuario injustificadamente.
      .catch((e) => {
        if (e.status === 401) {
          tokenStore.clear();
          setUser(null);
        }
        // otros errores (500, red caída): dejamos el token y el user como estaba.
      })
      .finally(() => setLoading(false));
  }, []);

  const guardarSesion = useCallback((data) => {
    tokenStore.set(data.accessToken, data.refreshToken);
    setUser(data.usuario);
    return data.usuario;
  }, []);

  const login = useCallback(
    async (correo, password) => guardarSesion(await api.login(correo, password)),
    [guardarSesion],
  );

  const register = useCallback(
    async (datos) => guardarSesion(await api.register(datos)),
    [guardarSesion],
  );

  const logout = useCallback(() => {
    tokenStore.clear();
    setUser(null);
  }, []);

  const hasRole = useCallback(
    (...roles) => Boolean(user) && roles.includes(user.rol),
    [user],
  );

  const refreshUser = useCallback(async () => {
    const u = await api.me();
    setUser(u);
    return u;
  }, []);

  const value = useMemo(
    () => ({ user, loading, login, register, logout, hasRole, refreshUser }),
    [user, loading, login, register, logout, hasRole, refreshUser],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within an AuthProvider');
  return ctx;
};