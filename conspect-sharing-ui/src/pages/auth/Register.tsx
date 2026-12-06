import { useState, type FormEvent } from 'react';
import { Link as RouterLink, Navigate } from 'react-router-dom';
import { Alert, Button, Link, Stack, TextField, Typography } from '@mui/material';
import MarkEmailReadRounded from '@mui/icons-material/MarkEmailReadRounded';
import { api } from '../../api';
import { PageLoader, useAuth } from '../../auth';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { CatalogTree } from '../../types';
import SelectField from '../../components/SelectField';
import AuthCard from './AuthCard';

export default function Register() {
  const { me } = useAuth();
  const flash = useFlash();
  const { data: tree } = useApi<CatalogTree>('/api/catalog/tree');
  const [university, setUniversity] = useState('');
  const [program, setProgram] = useState('');
  const [done, setDone] = useState<string | null>(null);
  if (me) return <Navigate to="/materials" replace />;
  if (!tree) return <PageLoader />;

  if (done) {
    return (
      <AuthCard title="Registracija sėkminga">
        <Stack spacing={2} sx={{ alignItems: 'flex-start' }}>
          <MarkEmailReadRounded color="primary" sx={{ fontSize: 48 }} />
          <Typography data-testid="message">{done}</Typography>
          <Button component={RouterLink} to="/login" variant="outlined">Grįžti į prisijungimą</Button>
        </Stack>
      </AuthCard>
    );
  }

  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const data = new FormData(e.currentTarget);
    try {
      const result = await api<{ message: string }>('/api/auth/register', {
        body: { email: data.get('email'), displayName: data.get('displayName'), password: data.get('password'), programId: program || null },
      });
      flash.clear();
      setDone(result.message);
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  return (
    <AuthCard title="Registracija" subtitle="Sukurkite paskyrą per minutę.">
      <Stack component="form" spacing={2.5} onSubmit={submit}>
        <TextField name="email" type="email" label="El. pašto adresas" required slotProps={{ htmlInput: tid('reg-email') }} />
        <TextField name="displayName" label="Vardas (rodomas kitiems)" required slotProps={{ htmlInput: tid('reg-name', { maxLength: 200 }) }} />
        <TextField name="password" type="password" label="Slaptažodis" required autoComplete="new-password"
                   helperText="Bent 8 simboliai" slotProps={{ htmlInput: tid('reg-password') }} />
        <SelectField label="Universitetas" testId="reg-university" value={university}
                     onChange={(e) => { setUniversity(e.target.value); setProgram(''); }}>
          <option value="">— pasirinkite —</option>
          {tree.universities.map((u) => <option key={u.id} value={u.id}>{u.name}</option>)}
        </SelectField>
        <SelectField label="Studijų programa" testId="reg-program" value={program} onChange={(e) => setProgram(e.target.value)}>
          <option value="">— pasirinkite —</option>
          {tree.programs.filter((p) => !university || p.parentId === university)
            .map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
        </SelectField>
        <Alert severity="info" variant="outlined">Patvirtinimo nuorodą atsiųsime el. paštu.</Alert>
        <Button type="submit" variant="contained" size="large" data-testid="reg-submit">Registruotis</Button>
        <Typography variant="body2" color="text.secondary">
          Jau turite paskyrą? <Link component={RouterLink} to="/login">Prisijunkite</Link>.
        </Typography>
      </Stack>
    </AuthCard>
  );
}
