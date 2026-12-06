import type { FormEvent } from 'react';
import { Link as RouterLink, useNavigate, useSearchParams } from 'react-router-dom';
import {
  Box, Button, Card, CardContent, Chip, FormControlLabel, IconButton, Link, Paper, Radio, RadioGroup, Stack,
  TextField, Typography,
} from '@mui/material';
import EventRounded from '@mui/icons-material/EventRounded';
import ChevronLeftRounded from '@mui/icons-material/ChevronLeftRounded';
import ChevronRightRounded from '@mui/icons-material/ChevronRightRounded';
import NotificationsActiveRounded from '@mui/icons-material/NotificationsActiveRounded';
import { api, formJson } from '../../api';
import { PageLoader } from '../../auth';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { CalendarView } from '../../types';
import EmptyState from '../../components/EmptyState';
import PageHeader from '../../components/PageHeader';
import SelectField from '../../components/SelectField';

const WEEKDAYS = ['Pr', 'An', 'Tr', 'Kt', 'Pn', 'Še', 'Sk'];

export default function Calendar() {
  const [params] = useSearchParams();
  const month = params.get('month');
  const { data } = useApi<CalendarView>(`/api/calendar${month ? `?month=${month}` : ''}`);
  const navigate = useNavigate();
  const flash = useFlash();
  if (!data) return <PageLoader />;

  const create = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    try {
      const result = await api<{ id: string; message: string }>('/api/calendar', { body: formJson(e.currentTarget) });
      flash.success(result.message, `/calendar/${result.id}`);
      navigate(`/calendar/${result.id}`);
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  return (
    <>
      <PageHeader title="Atsiskaitymų kalendorius" icon={<EventRounded />}
                  actions={<Button component={RouterLink} to="/calendar/settings" variant="outlined"
                                   startIcon={<NotificationsActiveRounded />} data-testid="reminder-settings">Priminimų nustatymai</Button>} />
      <Box sx={{ display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', md: 'minmax(0, 2.2fr) minmax(280px, 1fr)' }, alignItems: 'start' }}>
        <Stack spacing={3}>
          <Paper variant="outlined" sx={{ p: { xs: 1.5, md: 2.5 } }}>
            <Stack direction="row" sx={{ alignItems: 'center', justifyContent: 'space-between', mb: 2 }}>
              <IconButton component={RouterLink} to={`/calendar?month=${data.prevMonth}`} data-testid="prev-month"><ChevronLeftRounded /></IconButton>
              <Typography variant="h3" data-testid="month-label">{data.monthLabel}</Typography>
              <IconButton component={RouterLink} to={`/calendar?month=${data.nextMonth}`} data-testid="next-month"><ChevronRightRounded /></IconButton>
            </Stack>
            <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(7, minmax(0, 1fr))', gap: 0.75 }}>
              {WEEKDAYS.map((d) => (
                <Typography key={d} variant="caption" sx={{ textAlign: 'center', fontWeight: 700, color: 'text.secondary' }}>{d}</Typography>
              ))}
              {data.weeks.flat().map((day) => (
                <Box key={day.date} sx={{
                  minHeight: { xs: 64, md: 96 }, p: 0.75, borderRadius: '4px', border: 1,
                  borderColor: day.today ? 'primary.main' : 'divider',
                  bgcolor: day.today ? 'action.selected' : day.inMonth ? 'background.paper' : 'action.hover',
                  opacity: day.inMonth ? 1 : 0.55, overflow: 'hidden',
                }}>
                  <Typography variant="caption" sx={{ fontWeight: 700 }}>{day.dayOfMonth}</Typography>
                  {day.entries.map((e) => (
                    <Box key={e.id} component={RouterLink} to={`/calendar/${e.id}`} data-testid="calendar-event" title={e.title}
                         sx={{
                           display: 'block', mt: 0.5, px: 0.75, py: 0.25, borderRadius: 1, fontSize: 12, fontWeight: 600,
                           textDecoration: e.cancelled ? 'line-through' : 'none', whiteSpace: 'nowrap', overflow: 'hidden',
                           textOverflow: 'ellipsis', color: e.group ? '#6B3E00' : 'primary.contrastText',
                           bgcolor: e.group ? 'secondary.light' : 'primary.main', opacity: e.cancelled ? 0.5 : 1,
                         }}>
                      {e.title}
                    </Box>
                  ))}
                </Box>
              ))}
            </Box>
            <Stack direction="row" spacing={2} sx={{ mt: 2, color: 'text.secondary' }}>
              <Stack direction="row" spacing={0.75} sx={{ alignItems: 'center' }}><Box sx={{ width: 12, height: 12, borderRadius: 1, bgcolor: 'primary.main' }} /><Typography variant="caption">Asmeninis</Typography></Stack>
              <Stack direction="row" spacing={0.75} sx={{ alignItems: 'center' }}><Box sx={{ width: 12, height: 12, borderRadius: 1, bgcolor: 'secondary.light' }} /><Typography variant="caption">Grupės</Typography></Stack>
            </Stack>
          </Paper>

          <Box>
            <Typography variant="h4" sx={{ mb: 1.5 }}>Šio mėnesio atsiskaitymai</Typography>
            {data.entries.length === 0 ? <EmptyState>Atsiskaitymų nėra.</EmptyState> : (
              <Stack spacing={1}>
                {data.entries.map((e) => (
                  <Paper key={e.id} variant="outlined" data-testid="entry" sx={{ p: 1.5, display: 'flex', alignItems: 'center', gap: 2 }}>
                    <Box sx={{ textAlign: 'center', minWidth: 56, py: 0.5, borderRadius: 2, bgcolor: 'action.hover' }}>
                      <Typography variant="h4" component="div">{e.due.substring(8, 10)}</Typography>
                      <Typography variant="caption" color="text.secondary">{e.due.substring(11)}</Typography>
                    </Box>
                    <Box sx={{ flexGrow: 1, minWidth: 0 }}>
                      <Link component={RouterLink} to={`/calendar/${e.id}`} sx={{ fontWeight: 600 }}>{e.title}</Link>
                      <Typography variant="body2" color="text.secondary">{e.subjectName} · {e.due}</Typography>
                    </Box>
                    {e.groupName && <Chip size="small" color="secondary" label={e.groupName} />}
                    <Chip size="small" variant="outlined" label={e.statusLabel} data-testid="entry-status" />
                  </Paper>
                ))}
              </Stack>
            )}
          </Box>
        </Stack>

        <Card>
          <CardContent>
            <Typography variant="h5" sx={{ mb: 2 }}>Naujas atsiskaitymas</Typography>
            <Stack component="form" onSubmit={create} spacing={2}>
              <TextField name="title" label="Pavadinimas" slotProps={{ htmlInput: tid('as-title', { maxLength: 200 }) }} />
              <SelectField name="subjectId" label="Dalykas" testId="as-subject" defaultValue="">
                <option value="">— pasirinkite —</option>
                {data.subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
              </SelectField>
              <TextField name="dueAt" type="datetime-local" label="Data ir laikas" slotProps={{ htmlInput: tid('as-due') }} />
              <RadioGroup name="scope" defaultValue="PERSONAL" row>
                <FormControlLabel value="PERSONAL" label="Asmeninis" control={<Radio slotProps={{ input: tid('as-personal') }} />} />
                <FormControlLabel value="GROUP" label="Grupės" control={<Radio slotProps={{ input: tid('as-group') }} />} />
              </RadioGroup>
              <SelectField name="groupId" label="Grupė (grupės atsiskaitymui)" testId="as-group-id" defaultValue=""
                           helperText={data.groups.length === 0 ? 'Prisijunkite prie grupės skiltyje „Grupės“.' : undefined}>
                <option value="">—</option>
                {data.groups.map((g) => <option key={g.id} value={g.id}>{g.name}</option>)}
              </SelectField>
              <Button type="submit" variant="contained" data-testid="as-submit">Išsaugoti</Button>
            </Stack>
          </CardContent>
        </Card>
      </Box>
    </>
  );
}
