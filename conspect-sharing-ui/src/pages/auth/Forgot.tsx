import { useState, type FormEvent } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { Button, Stack, TextField, Typography } from '@mui/material';
import { api } from '../../api';
import { tid } from '../../format';
import AuthCard from './AuthCard';

export default function Forgot() {
  const [message, setMessage] = useState<string | null>(null);
  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const result = await api<{ message: string }>('/api/auth/password/forgot', {
      body: { email: new FormData(e.currentTarget).get('email') },
    });
    setMessage(result.message);
  };
  return (
    <AuthCard title="Slaptažodžio atkūrimas" subtitle="Atsiųsime nuorodą naujam slaptažodžiui nustatyti.">
      {message ? (
        <Stack spacing={2} sx={{ alignItems: 'flex-start' }}>
          <Typography data-testid="message">{message}</Typography>
          <Button component={RouterLink} to="/login" variant="outlined">Grįžti į prisijungimą</Button>
        </Stack>
      ) : (
        <Stack component="form" spacing={2.5} onSubmit={submit}>
          <TextField name="email" type="email" label="El. pašto adresas" required slotProps={{ htmlInput: tid('forgot-email') }} />
          <Button type="submit" variant="contained" size="large" data-testid="forgot-submit">Siųsti atkūrimo nuorodą</Button>
        </Stack>
      )}
    </AuthCard>
  );
}
