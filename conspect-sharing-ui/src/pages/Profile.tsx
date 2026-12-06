import type { FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { Box, Button, Card, CardContent, Chip, Divider, Stack, TextField, Typography } from '@mui/material';
import AccountCircleRounded from '@mui/icons-material/AccountCircleRounded';
import DownloadRounded from '@mui/icons-material/DownloadRounded';
import { api, formJson } from '../api';
import { PageLoader, useAuth } from '../auth';
import { useConfirm } from '../confirm';
import { useFlash } from '../flash';
import { tid } from '../format';
import { errorMessage, useApi } from '../useApi';
import type { CatalogTree, Me, Profile as ProfileData } from '../types';
import PageHeader from '../components/PageHeader';
import SelectField from '../components/SelectField';

export default function Profile() {
  const { data, reload } = useApi<ProfileData>('/api/account');
  const { data: tree } = useApi<CatalogTree>('/api/catalog/tree');
  const { setMe } = useAuth();
  const flash = useFlash();
  const confirm = useConfirm();
  const navigate = useNavigate();
  if (!data || !tree) return <PageLoader />;

  const saveProfile = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    try {
      setMe(await api<Me>('/api/account/profile', { method: 'PUT', body: formJson(e.currentTarget) }));
      flash.success('Profilis atnaujintas.');
      await reload();
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  const changePassword = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const form = e.currentTarget;
    try {
      flash.success((await api<{ message: string }>('/api/account/password', { body: formJson(form) })).message);
      form.reset();
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  const deleteAccount = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const body = formJson(e.currentTarget);
    if (!(await confirm('Paskyra bus ištrinta negrįžtamai, asmens duomenys pašalinti. Paskelbta medžiaga liks anonimiška.',
      { confirmLabel: 'Ištrinti paskyrą' }))) return;
    try {
      await api('/api/account/delete', { body });
      setMe(null);
      flash.success('Paskyra ištrinta, asmens duomenys pašalinti.', '/login');
      navigate('/login');
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  return (
    <>
      <PageHeader title="Mano paskyra" subtitle={data.email} icon={<AccountCircleRounded />}
                  chip={<Chip size="small" label={data.role === 'ADMIN' ? 'Administratorius' : 'Studentas'} color="primary" variant="outlined" />} />
      <Box sx={{ display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, alignItems: 'start' }}>
        <Card>
          <CardContent>
            <Typography variant="h5" sx={{ mb: 2 }}>Profilis</Typography>
            <Stack component="form" onSubmit={saveProfile} spacing={2} key={data.displayName + data.timezone}>
              <TextField name="displayName" label="Rodomas vardas" defaultValue={data.displayName}
                         slotProps={{ htmlInput: tid('profile-name', { maxLength: 100 }) }} />
              <SelectField name="timezone" label="Laiko juosta" testId="profile-timezone" defaultValue={data.timezone}>
                {data.timezones.map((z) => <option key={z} value={z}>{z}</option>)}
              </SelectField>
              <SelectField name="programId" label="Studijų programa" testId="profile-program" defaultValue={data.programId ?? ''}>
                <option value="">—</option>
                {tree.programs.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
              </SelectField>
              {data.groups.length > 0 && (
                <Stack direction="row" spacing={1} sx={{ flexWrap: 'wrap', alignItems: 'center' }}>
                  <Typography variant="body2" color="text.secondary">Grupės:</Typography>
                  {data.groups.map((g) => <Chip key={g.id} size="small" label={g.name} />)}
                </Stack>
              )}
              <Box><Button type="submit" variant="contained" data-testid="profile-save">Išsaugoti</Button></Box>
            </Stack>
          </CardContent>
        </Card>

        <Stack spacing={3}>
          <Card>
            <CardContent>
              <Typography variant="h5" sx={{ mb: 2 }}>Slaptažodžio keitimas</Typography>
              <Stack component="form" onSubmit={changePassword} spacing={2}>
                <TextField name="currentPassword" type="password" label="Dabartinis slaptažodis" autoComplete="current-password" />
                <TextField name="newPassword" type="password" label="Naujas slaptažodis" autoComplete="new-password"
                           helperText="Bent 8 simboliai, raidės ir skaičiai." />
                <Box><Button type="submit" variant="outlined">Pakeisti slaptažodį</Button></Box>
              </Stack>
            </CardContent>
          </Card>

          <Card>
            <CardContent>
              <Typography variant="h5">Asmens duomenys</Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                Galite atsisiųsti visus su jumis susijusius duomenis JSON formatu.
              </Typography>
              <Button href="/api/account/export" variant="outlined" startIcon={<DownloadRounded />} data-testid="export-data">
                Atsisiųsti mano duomenis
              </Button>
              <Divider sx={{ my: 3 }} />
              <Typography variant="h6" color="error">Paskyros ištrynimas</Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                Paskelbta medžiaga liks prieinama, tačiau autorius bus rodomas kaip „Ištrintas vartotojas“.
              </Typography>
              <Stack component="form" onSubmit={deleteAccount} direction={{ xs: 'column', sm: 'row' }} spacing={1.5}>
                <TextField name="currentPassword" type="password" label="Slaptažodis patvirtinimui"
                           slotProps={{ htmlInput: tid('delete-password') }} />
                <Button type="submit" color="error" variant="contained" data-testid="delete-account" sx={{ flexShrink: 0 }}>
                  Ištrinti paskyrą
                </Button>
              </Stack>
            </CardContent>
          </Card>
        </Stack>
      </Box>
    </>
  );
}
