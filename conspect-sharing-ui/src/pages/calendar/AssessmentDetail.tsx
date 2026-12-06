import type { FormEvent } from 'react';
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom';
import { Box, Button, Card, CardContent, Chip, FormControlLabel, Radio, RadioGroup, Stack, TextField, Typography } from '@mui/material';
import EventRounded from '@mui/icons-material/EventRounded';
import ScheduleRounded from '@mui/icons-material/ScheduleRounded';
import ChevronLeftRounded from '@mui/icons-material/ChevronLeftRounded';
import { api, formJson } from '../../api';
import { PageLoader } from '../../auth';
import { useConfirm } from '../../confirm';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { AssessmentDetail as Detail } from '../../types';
import ErrorView from '../../components/ErrorView';
import PageHeader from '../../components/PageHeader';
import ReportButton from '../../components/ReportButton';
import SelectField from '../../components/SelectField';
import ReminderFields, { reminderBody } from './ReminderFields';

export default function AssessmentDetail() {
  const { id } = useParams();
  const { data: d, error, reload } = useApi<Detail>(`/api/calendar/${id}`);
  const flash = useFlash();
  const confirm = useConfirm();
  const navigate = useNavigate();
  if (error) return <ErrorView error={error} />;
  if (!d) return <PageLoader />;

  const act = async (action: () => Promise<{ message: string }>) => {
    try {
      flash.success((await action()).message);
      await reload();
    } catch (e) {
      flash.error(errorMessage(e));
    }
  };

  const edit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const body = formJson(e.currentTarget);
    act(() => api(`/api/calendar/${id}`, { method: 'PUT', body }));
  };

  const saveReminder = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const body = reminderBody(e.currentTarget);
    act(() => api(`/api/calendar/${id}/reminder`, { method: 'PUT', body }));
  };

  const remove = async () => {
    if (await confirm('Ar tikrai pašalinti atsiskaitymą?', { confirmLabel: 'Pašalinti' })) {
      const result = await api<{ message: string }>(`/api/calendar/${id}`, { method: 'DELETE' });
      flash.success(result.message, '/calendar');
      navigate('/calendar');
    }
  };

  return (
    <>
      <Button component={RouterLink} to="/calendar" startIcon={<ChevronLeftRounded />} sx={{ mb: 1 }}>Kalendorius</Button>
      <PageHeader title={d.title} testId="as-heading" icon={<EventRounded />}
                  chip={<Chip size="small" color={d.cancelled ? 'error' : 'primary'} label={d.statusLabel} data-testid="as-status" />}
                  subtitle={<Stack direction="row" spacing={1} component="span" sx={{ alignItems: 'center', flexWrap: 'wrap' }}>
                    <ScheduleRounded fontSize="small" />
                    <strong data-testid="as-due-display">{d.due}</strong>
                    <span>· {d.subjectName} · {d.group ? `Grupės: ${d.groupName}` : 'Asmeninis'} · įvedė {d.authorName}</span>
                  </Stack>} />
      <Box sx={{ display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, alignItems: 'start' }}>
        {d.canEdit && !d.cancelled && (
          <Card>
            <CardContent>
              <Typography variant="h5" sx={{ mb: 2 }}>Redaguoti</Typography>
              <Stack component="form" onSubmit={edit} spacing={2} key={d.dueInput + d.title}>
                <TextField name="title" label="Pavadinimas" defaultValue={d.title} slotProps={{ htmlInput: tid('as-edit-title', { maxLength: 200 }) }} />
                <SelectField name="subjectId" label="Dalykas" defaultValue={d.subjectId}>
                  {d.subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
                </SelectField>
                <TextField name="dueAt" type="datetime-local" label="Data ir laikas" defaultValue={d.dueInput}
                           slotProps={{ htmlInput: tid('as-edit-due') }} />
                <RadioGroup name="scope" defaultValue={d.group ? 'GROUP' : 'PERSONAL'} row>
                  <FormControlLabel value="PERSONAL" label="Asmeninis" control={<Radio />} />
                  <FormControlLabel value="GROUP" label="Grupės" control={<Radio />} />
                </RadioGroup>
                <SelectField name="groupId" label="Grupė" defaultValue={d.groupId ?? ''}>
                  <option value="">—</option>
                  {d.groups.map((g) => <option key={g.id} value={g.id}>{g.name}</option>)}
                </SelectField>
                <Stack direction="row" spacing={1}>
                  <Button type="submit" variant="contained" data-testid="as-edit-save">Išsaugoti pakeitimus</Button>
                  <Button color="error" onClick={remove} data-testid="as-delete">Pašalinti</Button>
                </Stack>
              </Stack>
            </CardContent>
          </Card>
        )}
        {!d.cancelled && (
          <Card>
            <CardContent>
              <Typography variant="h5">Priminimas šiam atsiskaitymui</Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }} data-testid="reminder-source">
                {d.reminder.override ? 'Taikomi individualūs nustatymai.' : 'Taikomi numatytieji nustatymai.'}
              </Typography>
              <Stack component="form" onSubmit={saveReminder} spacing={2} key={JSON.stringify(d.reminder)}>
                <ReminderFields value={d.reminder} prefix="rem" />
                <Stack direction="row" spacing={1}>
                  <Button type="submit" variant="contained" data-testid="rem-save">Išsaugoti priminimą</Button>
                  {d.reminder.override && (
                    <Button onClick={() => act(() => api(`/api/calendar/${id}/reminder`, { method: 'DELETE' }))}>Grąžinti numatytuosius</Button>
                  )}
                </Stack>
              </Stack>
            </CardContent>
          </Card>
        )}
        {d.group && !d.canEdit && !d.cancelled && <Box><ReportButton targetType="ASSESSMENT" targetId={d.id} /></Box>}
      </Box>
    </>
  );
}
