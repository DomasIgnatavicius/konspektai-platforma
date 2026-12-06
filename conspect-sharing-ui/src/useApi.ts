import { useCallback, useEffect, useState } from 'react';
import { api, ApiError } from './api';

/** Duomenų įkėlimas puslapiui: {data, error, reload}. */
export function useApi<T>(path: string | null) {
  const [data, setData] = useState<T | undefined>(undefined);
  const [error, setError] = useState<ApiError | undefined>(undefined);

  const reload = useCallback(async () => {
    if (!path) return;
    try {
      const result = await api<T>(path);
      setData(result);
      setError(undefined);
    } catch (e) {
      setError(e instanceof ApiError ? e : new ApiError(0, 'Nepavyko susisiekti su serveriu.'));
    }
  }, [path]);

  useEffect(() => {
    setData(undefined);
    setError(undefined);
    reload();
  }, [reload]);

  return { data, error, reload };
}

/** Veiksmo vykdymas su sėkmės/klaidos pranešimu. */
export function errorMessage(e: unknown): string {
  return e instanceof Error ? e.message : 'Įvyko klaida.';
}
