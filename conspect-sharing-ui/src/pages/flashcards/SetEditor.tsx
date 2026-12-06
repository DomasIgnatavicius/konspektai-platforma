import { useState, type FormEvent } from 'react';
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom';
import { Box, Button, Card, CardContent, Checkbox, FormControlLabel, Link, Stack, TextField, Typography } from '@mui/material';
import StyleRounded from '@mui/icons-material/StyleRounded';
import SchoolRounded from '@mui/icons-material/SchoolRounded';
import AddRounded from '@mui/icons-material/AddRounded';
import PublishRounded from '@mui/icons-material/PublishRounded';
import { api, formJson } from '../../api';
import { PageLoader } from '../../auth';
import { useConfirm } from '../../confirm';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { CatalogTree, Flashcard, SetResponse } from '../../types';
import CatalogSelects from '../../components/CatalogSelects';
import ErrorView from '../../components/ErrorView';
import PageHeader from '../../components/PageHeader';
import StatusChip from '../../components/StatusChip';

export default function SetEditor() {
  const { id } = useParams();
  const { data, error, reload } = useApi<SetResponse>(`/api/flashcards/${id}`);
  const { data: tree } = useApi<CatalogTree>('/api/catalog/tree');
  const flash = useFlash();
  const confirm = useConfirm();
  const navigate = useNavigate();
  if (error) return <ErrorView error={error} />;
  if (!data || !tree) return <PageLoader />;
  const { set, path } = data;
  const m = set.material;

  const act = async (action: () => Promise<{ message: string }>) => {
    try {
      flash.success((await action()).message);
      await reload();
      return true;
    } catch (e) {
      flash.error(errorMessage(e));
      return false;
    }
  };

  const addCard = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const form = e.currentTarget;
    const data = new FormData(form);
    if (await act(() => api(`/api/flashcards/${id}/cards`, { body: { question: data.get('question'), answer: data.get('answer') } }))) {
      form.reset();
    }
  };

  const publish = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    try {
      const result = await api<{ message: string }>(`/api/flashcards/${id}/publish`, { body: formJson(e.currentTarget, ['rightsConfirmed']) });
      flash.success(result.message, `/materials/${id}`);
      navigate(`/materials/${id}`);
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  const remove = async () => {
    if (await confirm('Ar tikrai ištrinti šį rinkinį?', { confirmLabel: 'Ištrinti' })) {
      const result = await api<{ message: string }>(`/api/flashcards/${id}`, { method: 'DELETE' });
      flash.success(result.message, '/flashcards');
      navigate('/flashcards');
    }
  };

  return (
    <>
      <PageHeader title={m.title} testId="set-heading" icon={<StyleRounded />} chip={<StatusChip status={m.status} label={data.statusLabel} />}
                  subtitle={set.sourceNoteId && (
                    <>Sukurta iš konspekto: <Link component={RouterLink} to={`/notes/${set.sourceNoteId}`}>{set.sourceTitle}</Link></>
                  )}
                  actions={set.cards.length > 0 && (
                    <Button component={RouterLink} to={`/flashcards/${id}/study`} variant="contained" color="secondary"
                            startIcon={<SchoolRounded />} data-testid="study">Kartoti korteles</Button>
                  )} />
      <Box sx={{ display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', md: 'minmax(0, 2fr) minmax(280px, 1fr)' }, alignItems: 'start' }}>
        <Stack spacing={2}>
          {set.cards.map((c, i) => (
            <CardEditor key={c.id} card={c} index={i}
                        onSave={(q, a) => act(() => api(`/api/flashcards/${id}/cards/${c.id}`, { method: 'PUT', body: { question: q, answer: a } }))}
                        onDelete={() => act(() => api(`/api/flashcards/${id}/cards/${c.id}`, { method: 'DELETE' }))} />
          ))}
          <Card sx={{ borderStyle: 'dashed' }}>
            <CardContent>
              <Typography variant="h5" sx={{ mb: 2 }}>Nauja kortelė</Typography>
              <Stack component="form" onSubmit={addCard} spacing={2}>
                <TextField name="question" label="Klausimas" multiline minRows={2} slotProps={{ htmlInput: tid('new-question', { maxLength: 5000 }) }} />
                <TextField name="answer" label="Atsakymas" multiline minRows={2} slotProps={{ htmlInput: tid('new-answer', { maxLength: 5000 }) }} />
                <Box><Button type="submit" variant="contained" startIcon={<AddRounded />} data-testid="add-card">Pridėti kortelę</Button></Box>
              </Stack>
            </CardContent>
          </Card>
        </Stack>
        <Stack spacing={3}>
          {m.status === 'DRAFT' && (
            <Card>
              <CardContent>
                <Typography variant="h5" sx={{ mb: 2 }}>Paskelbti rinkinį</Typography>
                <Stack component="form" onSubmit={publish} spacing={2}>
                  <TextField name="title" label="Pavadinimas" defaultValue={m.title} slotProps={{ htmlInput: { maxLength: 200 } }} />
                  <TextField name="description" label="Aprašymas" multiline minRows={2} defaultValue={m.description ?? ''} />
                  <CatalogSelects tree={tree} emptyLabel="— pasirinkite —" columns={1} initial={{
                    universityId: path?.universityId, programId: path?.programId, subjectId: path?.subjectId, topicId: m.topicId, typeId: m.typeId,
                  }} />
                  <FormControlLabel label="Patvirtinu, kad turiu teisę dalintis šiuo turiniu."
                                    control={<Checkbox name="rightsConfirmed" value="true" slotProps={{ input: tid('publish-rights') }} />} />
                  <Button type="submit" variant="contained" startIcon={<PublishRounded />} data-testid="publish-submit">Paskelbti</Button>
                </Stack>
              </CardContent>
            </Card>
          )}
          <Box><Button color="error" onClick={remove}>Ištrinti rinkinį</Button></Box>
        </Stack>
      </Box>
    </>
  );
}

function CardEditor({ card, index, onSave, onDelete }: {
  card: Flashcard; index: number; onSave: (q: string, a: string) => void; onDelete: () => void;
}) {
  const [question, setQuestion] = useState(card.question);
  const [answer, setAnswer] = useState(card.answer);
  const dirty = question !== card.question || answer !== card.answer;
  return (
    <Card data-testid="card">
      <CardContent>
        <Typography variant="overline" color="text.secondary">Kortelė #{index + 1}</Typography>
        <Stack spacing={2} sx={{ mt: 1 }}>
          <TextField label="Klausimas" multiline value={question} onChange={(e) => setQuestion(e.target.value)} />
          <TextField label="Atsakymas" multiline value={answer} onChange={(e) => setAnswer(e.target.value)} />
          <Stack direction="row" spacing={1}>
            <Button variant="outlined" disabled={!dirty} onClick={() => onSave(question, answer)}>Išsaugoti</Button>
            <Button color="error" onClick={onDelete} data-testid="card-delete">Pašalinti</Button>
          </Stack>
        </Stack>
      </CardContent>
    </Card>
  );
}
