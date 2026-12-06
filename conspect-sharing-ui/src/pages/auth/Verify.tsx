import { useEffect, useRef } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { api } from '../../api';
import { PageLoader } from '../../auth';
import { useFlash } from '../../flash';
import { errorMessage } from '../../useApi';

/** El. pašto patvirtinimo nuoroda: /verify?token=… */
export default function Verify() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const flash = useFlash();
  const started = useRef(false);

  useEffect(() => {
    if (started.current) return;
    started.current = true;
    api<{ message: string }>('/api/auth/verify', { body: { token: params.get('token') } })
      .then((r) => flash.success(r.message, '/login'))
      .catch((e) => flash.error(errorMessage(e), '/login'))
      .finally(() => navigate('/login', { replace: true }));
  }, [params, navigate, flash]);

  return <PageLoader />;
}
