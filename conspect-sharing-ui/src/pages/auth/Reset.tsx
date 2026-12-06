import type { FormEvent } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Button, Stack, TextField } from '@mui/material';
import { api } from '../../api';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage } from '../../useApi';
import AuthCard from './AuthCard';

export default function Reset() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const flash = useFlash();
  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    try {
      const result = await api<{ message: string }>('/api/auth/password/reset', {
        body: { token: params.get('token'), password: new FormData(e.currentTarget).get('password') },
      });
      flash.success(result.message, '/login');
      navigate('/login');
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };
  return (
    <AuthCard title="Naujas slaptažodis">
      <Stack component="form" spacing={2.5} onSubmit={submit}>
        <TextField name="password" type="password" label="Naujas slaptažodis" required autoComplete="new-password"
                   helperText="Bent 8 simboliai" slotProps={{ htmlInput: tid('reset-password') }} />
        <Button type="submit" variant="contained" size="large" data-testid="reset-submit">Pakeisti slaptažodį</Button>
      </Stack>
    </AuthCard>
  );
}
