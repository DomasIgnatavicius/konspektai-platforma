import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { Box, CircularProgress } from '@mui/material';
import { api } from './api';
import type { Me } from './types';
import { fmtDate, fmtDateTime } from './format';
import ErrorView from './components/ErrorView';

interface AuthState {
  me: Me | null;
  ready: boolean;
  setMe: (me: Me | null) => void;
  refresh: () => Promise<void>;
}

const AuthContext = createContext<AuthState>({ me: null, ready: false, setMe: () => {}, refresh: async () => {} });

export function AuthProvider({ children }: { children: ReactNode }) {
  const [me, setMe] = useState<Me | null>(null);
  const [ready, setReady] = useState(false);

  const refresh = useCallback(async () => {
    try {
      const response = await api<{ user: Me | null }>('/api/auth/me');
      setMe(response.user);
    } catch {
      setMe(null);
    } finally {
      setReady(true);
    }
  }, []);

  useEffect(() => {
    refresh();
    const expired = () => setMe(null);
    window.addEventListener('auth:expired', expired);
    return () => window.removeEventListener('auth:expired', expired);
  }, [refresh]);

  return <AuthContext.Provider value={{ me, ready, setMe, refresh }}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);

/** Laiko formatavimas prisijungusio vartotojo laiko juostoje. */
export function useFmt() {
  const { me } = useAuth();
  const zone = me?.timezone ?? 'Europe/Vilnius';
  return { dt: (v: string | null | undefined) => fmtDateTime(v, zone), date: (v: string | null | undefined) => fmtDate(v, zone) };
}

export function PageLoader() {
  return (
    <Box sx={{ display: 'grid', placeItems: 'center', py: 10 }}>
      <CircularProgress />
    </Box>
  );
}

export function RequireAuth({ children }: { children: ReactNode }) {
  const { me, ready } = useAuth();
  const location = useLocation();
  if (!ready) return <PageLoader />;
  if (!me) return <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />;
  return <>{children}</>;
}

export function RequireAdmin({ children }: { children: ReactNode }) {
  const { me } = useAuth();
  if (!me?.admin) return <ErrorView status={403} message="Neturite teisės atlikti šio veiksmo." />;
  return <>{children}</>;
}
