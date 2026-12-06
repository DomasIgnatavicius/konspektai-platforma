import type { FormEvent } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { Box, Button, Paper, Stack } from '@mui/material';
import NotificationsActiveRounded from '@mui/icons-material/NotificationsActiveRounded';
import { api } from '../../api';
import { PageLoader } from '../../auth';
import { useFlash } from '../../flash';
import { errorMessage, useApi } from '../../useApi';
import type { Reminder } from '../../types';
import PageHeader from '../../components/PageHeader';
import ReminderFields, { reminderBody } from './ReminderFields';

export default function ReminderSettings() {
  const { data, reload } = useApi<Reminder>('/api/calendar/settings');
  const flash = useFlash();
  if (!data) return <PageLoader />;

  const save = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    try {
      const result = await api<{ message: string }>('/api/calendar/settings', { method: 'PUT', body: reminderBody(e.currentTarget) });
      flash.success(result.message);
      await reload();
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  return (
    <Box sx={{ maxWidth: 640, mx: 'auto' }}>
      <PageHeader title="Priminimų nustatymai" subtitle="Taikomi visiems atsiskaitymams, nebent nustatyta kitaip." icon={<NotificationsActiveRounded />} />
      <Paper variant="outlined" sx={{ p: 3 }}>
        <Stack component="form" onSubmit={save} spacing={2} key={JSON.stringify(data)}>
          <ReminderFields value={data} prefix="pref" />
          <Stack direction="row" spacing={1}>
            <Button type="submit" variant="contained" data-testid="pref-save">Išsaugoti</Button>
            <Button component={RouterLink} to="/calendar">Grįžti į kalendorių</Button>
          </Stack>
        </Stack>
      </Paper>
    </Box>
  );
}
