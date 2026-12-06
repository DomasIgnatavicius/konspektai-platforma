import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { Box, Button, Checkbox, FormControlLabel, Paper, Stack, TextField, Typography } from '@mui/material';
import CloudUploadRounded from '@mui/icons-material/CloudUploadRounded';
import InsertDriveFileRounded from '@mui/icons-material/InsertDriveFileRounded';
import { api } from '../../api';
import { PageLoader } from '../../auth';
import { useFlash } from '../../flash';
import { fmtSize, tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { CatalogTree } from '../../types';
import CatalogSelects from '../../components/CatalogSelects';
import PageHeader from '../../components/PageHeader';

export default function Upload() {
  const { data: tree } = useApi<CatalogTree>('/api/catalog/tree');
  const navigate = useNavigate();
  const flash = useFlash();
  const [file, setFile] = useState<File | null>(null);
  const [busy, setBusy] = useState(false);
  if (!tree) return <PageLoader />;

  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const data = new FormData(e.currentTarget);
    for (const key of [...data.keys()]) {
      const value = data.get(key);
      if (value === '' || (value instanceof File && value.size === 0 && !value.name)) data.delete(key);
    }
    setBusy(true);
    try {
      const outcome = await api<{ materialId: string; pendingScan: boolean }>('/api/materials', { form: data });
      if (outcome.pendingScan) {
        flash.success('Failas įkeltas, tačiau antivirusinė patikra šiuo metu nepasiekiama – medžiaga bus paskelbta po patikros.', '/materials/mine');
        navigate('/materials/mine');
      } else {
        flash.success('Medžiaga paskelbta.', `/materials/${outcome.materialId}`);
        navigate(`/materials/${outcome.materialId}`);
      }
    } catch (err) {
      flash.error(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  return (
    <Box sx={{ maxWidth: 820, mx: 'auto' }}>
      <PageHeader title="Įkelti medžiagą" subtitle="PDF, DOCX, PPTX, TXT, PNG arba JPG iki 50 MB." icon={<CloudUploadRounded />} />
      <Paper variant="outlined" component="form" onSubmit={submit} sx={{ p: { xs: 2.5, md: 4 } }}>
        <Stack spacing={3}>
          <Box component="label" sx={{
            display: 'flex', alignItems: 'center', gap: 2, p: 3, cursor: 'pointer', borderRadius: 3,
            border: '2px dashed', borderColor: file ? 'primary.main' : 'divider', bgcolor: 'action.hover',
            '&:hover': { borderColor: 'primary.main' },
          }}>
            <input type="file" name="file" hidden accept=".pdf,.docx,.pptx,.txt,.png,.jpg,.jpeg" data-testid="upload-file"
                   onChange={(e) => setFile(e.target.files?.[0] ?? null)} />
            {file ? <InsertDriveFileRounded color="primary" fontSize="large" /> : <CloudUploadRounded color="primary" fontSize="large" />}
            <Box>
              <Typography sx={{ fontWeight: 600 }}>{file ? file.name : 'Pasirinkite failą'}</Typography>
              <Typography variant="body2" color="text.secondary">
                {file ? fmtSize(file.size) : 'Spustelėkite, kad pasirinktumėte failą iš kompiuterio'}
              </Typography>
            </Box>
          </Box>
          <TextField name="title" label="Pavadinimas" slotProps={{ htmlInput: tid('upload-title', { maxLength: 200 }) }} />
          <TextField name="description" label="Aprašymas" multiline minRows={3}
                     slotProps={{ htmlInput: tid('upload-description', { maxLength: 5000 }) }} />
          <CatalogSelects tree={tree} emptyLabel="— pasirinkite —" />
          <FormControlLabel label="Patvirtinu, kad turiu teisę dalintis šiuo turiniu."
                            control={<Checkbox name="rightsConfirmed" value="true" slotProps={{ input: tid('upload-rights') }} />} />
          <Box>
            <Button type="submit" variant="contained" size="large" disabled={busy} startIcon={<CloudUploadRounded />}
                    data-testid="upload-submit">
              Įkelti ir paskelbti
            </Button>
          </Box>
        </Stack>
      </Paper>
    </Box>
  );
}
