import type { FormEvent } from 'react';
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom';
import { Box, Button, Checkbox, FormControlLabel, Paper, Stack, TextField } from '@mui/material';
import EditRounded from '@mui/icons-material/EditRounded';
import { api, formJson } from '../../api';
import { PageLoader } from '../../auth';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { CatalogTree, MaterialDetail } from '../../types';
import CatalogSelects from '../../components/CatalogSelects';
import ErrorView from '../../components/ErrorView';
import PageHeader from '../../components/PageHeader';

export default function Edit() {
  const { id } = useParams();
  const navigate = useNavigate();
  const flash = useFlash();
  const { data: tree } = useApi<CatalogTree>('/api/catalog/tree');
  const { data: m, error } = useApi<MaterialDetail>(`/api/materials/${id}`);
  if (error) return <ErrorView error={error} />;
  if (!tree || !m) return <PageLoader />;
  if (!m.mine || m.form !== 'FILE') return <ErrorView status={403} message="Redaguoti gali tik autorius." />;

  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    try {
      const result = await api<{ message: string }>(`/api/materials/${id}`, {
        method: 'PUT', body: formJson(e.currentTarget, ['rightsConfirmed']),
      });
      flash.success(result.message, `/materials/${id}`);
      navigate(`/materials/${id}`);
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  return (
    <Box sx={{ maxWidth: 820, mx: 'auto' }}>
      <PageHeader title="Redaguoti medžiagos informaciją" icon={<EditRounded />} />
      <Paper variant="outlined" component="form" onSubmit={submit} sx={{ p: { xs: 2.5, md: 4 } }}>
        <Stack spacing={3}>
          <TextField name="title" label="Pavadinimas" defaultValue={m.title} slotProps={{ htmlInput: tid('edit-title', { maxLength: 200 }) }} />
          <TextField name="description" label="Aprašymas" multiline minRows={3} defaultValue={m.description ?? ''} />
          <CatalogSelects tree={tree} emptyLabel="— pasirinkite —" initial={{
            universityId: m.path?.universityId, programId: m.path?.programId, subjectId: m.path?.subjectId,
            topicId: m.topicId, typeId: m.typeId,
          }} />
          <FormControlLabel label="Patvirtinu, kad turiu teisę dalintis šiuo turiniu."
                            control={<Checkbox name="rightsConfirmed" value="true" defaultChecked={m.rightsConfirmed} />} />
          <Stack direction="row" spacing={1}>
            <Button type="submit" variant="contained" data-testid="edit-save">Išsaugoti</Button>
            <Button component={RouterLink} to={`/materials/${id}`}>Atšaukti</Button>
          </Stack>
        </Stack>
      </Paper>
    </Box>
  );
}
