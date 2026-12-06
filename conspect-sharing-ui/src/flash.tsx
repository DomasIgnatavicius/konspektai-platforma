import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { useLocation } from 'react-router-dom';
import { Alert, Collapse, Link } from '@mui/material';

type Severity = 'success' | 'error';
/** Tolesnis veiksmas, rodomas kaip nuoroda pranešimo tekste. */
export interface FlashAction { label: string; onClick: () => void; testId?: string }
interface Flash { severity: Severity; message: string; path: string; id: number; action?: FlashAction }

interface FlashApi {
  /** Parodo pranešimą puslapyje {@code path} (pagal nutylėjimą – dabartiniame). */
  success: (message: string, path?: string) => void;
  error: (message: string, path?: string, action?: FlashAction) => void;
  clear: () => void;
}

const FlashContext = createContext<FlashApi>({ success: () => {}, error: () => {}, clear: () => {} });
const FlashStateContext = createContext<{ flash: Flash | null; clear: () => void }>({ flash: null, clear: () => {} });

export function FlashProvider({ children }: { children: ReactNode }) {
  const location = useLocation();
  const [flash, setFlash] = useState<Flash | null>(null);

  const show = useCallback((severity: Severity, message: string, path?: string, action?: FlashAction) => {
    setFlash({ severity, message, path: path ?? window.location.pathname, id: Date.now(), action });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, []);
  const clear = useCallback(() => setFlash(null), []);

  useEffect(() => {
    setFlash((current) => (current && current.path !== location.pathname ? null : current));
  }, [location.pathname]);

  const value: FlashApi = {
    success: useCallback((m: string, p?: string) => show('success', m, p), [show]),
    error: useCallback((m: string, p?: string, a?: FlashAction) => show('error', m, p, a), [show]),
    clear,
  };
  return (
    <FlashContext.Provider value={value}>
      <FlashStateContext.Provider value={{ flash, clear }}>{children}</FlashStateContext.Provider>
    </FlashContext.Provider>
  );
}

export const useFlash = () => useContext(FlashContext);

export function FlashArea() {
  const { flash, clear } = useContext(FlashStateContext);
  return (
    <Collapse in={!!flash} unmountOnExit>
      {flash && (
        <Alert
          key={flash.id}
          severity={flash.severity}
          variant="filled"
          onClose={clear}
          role={flash.severity === 'error' ? 'alert' : 'status'}
          data-testid={flash.severity === 'success' ? 'flash-success' : 'flash-error'}
          sx={{ mb: 3, '& .MuiAlert-message': { fontWeight: 500 } }}
        >
          {flash.message}
          {flash.action && (
            <>
              {' '}
              <Link component="button" type="button" onClick={flash.action.onClick} data-testid={flash.action.testId}
                    sx={{ color: '#D6E8FF', fontWeight: 700, verticalAlign: 'baseline', font: 'inherit',
                      textDecorationColor: 'currentColor' }}>
                {flash.action.label}
              </Link>
            </>
          )}
        </Alert>
      )}
    </Collapse>
  );
}
