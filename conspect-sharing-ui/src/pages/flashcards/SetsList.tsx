import type { FormEvent } from 'react';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { Box, Button, Card, CardActionArea, CardActions, CardContent, Paper, Stack, TextField, Typography } from '@mui/material';
import StyleRounded from '@mui/icons-material/StyleRounded';
import AddRounded from '@mui/icons-material/AddRounded';
import SchoolRounded from '@mui/icons-material/SchoolRounded';
import { api } from '../../api';
import { PageLoader } from '../../auth';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { SetRow } from '../../types';
import EmptyState from '../../components/EmptyState';
import PageHeader from '../../components/PageHeader';
import StatusChip from '../../components/StatusChip';

export default function SetsList() {
  const { data } = useApi<SetRow[]>('/api/flashcards');
  const navigate = useNavigate();
  const flash = useFlash();

  const create = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    try {
      const { id } = await api<{ id: string }>('/api/flashcards', { body: { title: new FormData(e.currentTarget).get('title') } });
      navigate(`/flashcards/${id}`);
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  return (
    <>
      <PageHeader title="Mokymosi kortelės" subtitle="Klausimai ir atsakymai greitam kartojimui." icon={<StyleRounded />} />
      <Paper variant="outlined" component="form" onSubmit={create} sx={{ p: 2, mb: 3 }}>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5}>
          <TextField name="title" placeholder="Naujo rinkinio pavadinimas" required slotProps={{ htmlInput: tid('set-title', { maxLength: 200 }) }} />
          <Button type="submit" variant="contained" startIcon={<AddRounded />} sx={{ flexShrink: 0 }} data-testid="set-create">Sukurti rinkinį</Button>
        </Stack>
      </Paper>
      {!data ? <PageLoader /> : data.length === 0 ? <EmptyState>Kortelių rinkinių dar nėra.</EmptyState> : (
        <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', md: 'repeat(3, 1fr)' } }}>
          {data.map((s) => (
            <Card key={s.id} data-testid="set-row" sx={{ display: 'flex', flexDirection: 'column' }}>
              <CardActionArea component={RouterLink} to={`/flashcards/${s.id}`} sx={{ flexGrow: 1 }}>
                <CardContent>
                  <Box sx={{ height: 6, width: 48, borderRadius: 3, bgcolor: 'secondary.main', mb: 2 }} />
                  <Typography variant="h5">{s.title}</Typography>
                  <Typography color="text.secondary" sx={{ mt: 0.5 }}>
                    <span data-testid="set-card-count">{s.cardCount}</span> kortelių
                  </Typography>
                </CardContent>
              </CardActionArea>
              <CardActions sx={{ justifyContent: 'space-between', px: 2, pb: 2 }}>
                <StatusChip status={s.status} label={s.statusLabel} />
                {s.cardCount > 0 && (
                  <Button size="small" component={RouterLink} to={`/flashcards/${s.id}/study`} startIcon={<SchoolRounded />}>Kartoti</Button>
                )}
              </CardActions>
            </Card>
          ))}
        </Box>
      )}
    </>
  );
}
