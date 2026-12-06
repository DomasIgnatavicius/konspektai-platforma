import { createContext, useCallback, useContext, useRef, useState, type ReactNode } from 'react';
import { Button, Dialog, DialogActions, DialogContent, DialogContentText, DialogTitle } from '@mui/material';
import WarningAmberRounded from '@mui/icons-material/WarningAmberRounded';

type Confirm = (message: string, options?: { title?: string; confirmLabel?: string }) => Promise<boolean>;
const ConfirmContext = createContext<Confirm>(async () => false);

/** Patvirtinimo dialogas prieš negrįžtamus veiksmus (šalinimą, atšaukimą). */
export function ConfirmProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<{ message: string; title: string; confirmLabel: string } | null>(null);
  const resolver = useRef<(value: boolean) => void>(undefined);

  const confirm = useCallback<Confirm>((message, options) => {
    setState({ message, title: options?.title ?? 'Ar tikrai?', confirmLabel: options?.confirmLabel ?? 'Patvirtinti' });
    return new Promise<boolean>((resolve) => (resolver.current = resolve));
  }, []);

  const close = (value: boolean) => {
    resolver.current?.(value);
    setState(null);
  };

  return (
    <ConfirmContext.Provider value={confirm}>
      {children}
      <Dialog open={!!state} onClose={() => close(false)} maxWidth="xs" fullWidth>
        <DialogTitle sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <WarningAmberRounded color="warning" /> {state?.title}
        </DialogTitle>
        <DialogContent>
          <DialogContentText>{state?.message}</DialogContentText>
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={() => close(false)} data-testid="confirm-cancel">Atšaukti</Button>
          <Button onClick={() => close(true)} color="error" variant="contained" data-testid="confirm-ok" autoFocus>
            {state?.confirmLabel}
          </Button>
        </DialogActions>
      </Dialog>
    </ConfirmContext.Provider>
  );
}

export const useConfirm = () => useContext(ConfirmContext);
