import { Link as RouterLink } from 'react-router-dom';
import { Box, Button, Link, Paper, Stack, Typography } from '@mui/material';
import NotificationsRounded from '@mui/icons-material/NotificationsRounded';
import DoneAllRounded from '@mui/icons-material/DoneAllRounded';
import { api } from '../api';
import { PageLoader, useFmt } from '../auth';
import { useApi } from '../useApi';
import type { NotificationView } from '../types';
import EmptyState from '../components/EmptyState';
import PageHeader from '../components/PageHeader';

export default function Notifications() {
  const { data, reload } = useApi<NotificationView[]>('/api/notifications');
  const fmt = useFmt();
  if (!data) return <PageLoader />;

  const markRead = async () => {
    await api('/api/notifications/read', { method: 'POST' });
    await reload();
    window.dispatchEvent(new Event('notifications:changed'));
  };

  return (
    <>
      <PageHeader title="Pranešimai" icon={<NotificationsRounded />}
                  actions={data.some((n) => !n.read) && (
                    <Button variant="outlined" startIcon={<DoneAllRounded />} onClick={markRead} data-testid="mark-read">
                      Pažymėti kaip perskaitytus
                    </Button>
                  )} />
      {data.length === 0 ? <EmptyState icon={<NotificationsRounded fontSize="large" />}>Pranešimų nėra.</EmptyState> : (
        <Stack spacing={1}>
          {data.map((n) => (
            <Paper key={n.id} variant="outlined" data-testid="notification"
                   sx={{ p: 2, display: 'flex', gap: 2, alignItems: 'flex-start',
                     borderLeft: 4, borderLeftColor: n.read ? 'divider' : 'primary.main' }}>
              <Box sx={{ flexGrow: 1 }}>
                <Typography sx={{ fontWeight: n.read ? 400 : 600 }}>{n.message}</Typography>
                <Typography variant="caption" color="text.secondary">{fmt.dt(n.createdAt)}</Typography>
              </Box>
              {n.link && <Link component={RouterLink} to={n.link} sx={{ flexShrink: 0 }}>Atidaryti</Link>}
            </Paper>
          ))}
        </Stack>
      )}
    </>
  );
}
