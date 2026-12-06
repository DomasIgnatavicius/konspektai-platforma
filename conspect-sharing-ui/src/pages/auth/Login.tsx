import { useState, type FormEvent } from 'react';
import { Link as RouterLink, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { Button, Link, Stack, TextField, Typography } from '@mui/material';
import LoginRounded from '@mui/icons-material/LoginRounded';
import { api, ApiError } from '../../api';
import { useAuth } from '../../auth';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage } from '../../useApi';
import type { Me } from '../../types';
import AuthCard from './AuthCard';

export default function Login() {
  const { me, setMe } = useAuth();
  const flash = useFlash();
  const navigate = useNavigate();
  const location = useLocation();
  const [busy, setBusy] = useState(false);
  if (me) return <Navigate to="/materials" replace />;

  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const data = new FormData(e.currentTarget);
    setBusy(true);
    try {
      const user = await api<Me>('/api/auth/login', { body: { email: data.get('email'), password: data.get('password') } });
      flash.clear();
      setMe(user);
      const from = (location.state as { from?: string } | null)?.from;
      navigate(from && from !== '/login' ? from : '/materials', { replace: true });
    } catch (err) {
      const email = String(data.get('email') ?? '');
      const resend = err instanceof ApiError && err.code === 'EMAIL_NOT_VERIFIED'
        ? {
            label: 'Siųsti patvirtinimo laišką dar kartą',
            testId: 'resend-verification',
            onClick: () => api<{ message: string }>('/api/auth/verify/resend', { body: { email } })
              .then((r) => flash.success(r.message))
              .catch((e) => flash.error(errorMessage(e))),
          }
        : undefined;
      flash.error(errorMessage(err), undefined, resend);
    } finally {
      setBusy(false);
    }
  };

  return (
    <AuthCard title="Prisijungimas" subtitle="Dalinkitės konspektais ir mokykitės kartu.">
      <Stack component="form" spacing={2.5} onSubmit={submit}>
        <TextField name="email" type="email" label="El. pašto adresas" required autoFocus autoComplete="username"
                   slotProps={{ htmlInput: tid('login-email') }} />
        <TextField name="password" type="password" label="Slaptažodis" required autoComplete="current-password"
                   slotProps={{ htmlInput: tid('login-password') }} />
        <Button type="submit" variant="contained" size="large" disabled={busy} startIcon={<LoginRounded />} data-testid="login-submit">
          Prisijungti
        </Button>
        <Typography variant="body2" color="text.secondary">
          <Link component={RouterLink} to="/password/forgot">Pamiršote slaptažodį?</Link> ·{' '}
          <Link component={RouterLink} to="/register">Sukurti paskyrą</Link>
        </Typography>
      </Stack>
    </AuthCard>
  );
}
