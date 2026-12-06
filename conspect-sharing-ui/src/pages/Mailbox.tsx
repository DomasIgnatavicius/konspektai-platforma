import { useSearchParams } from 'react-router-dom';
import { Alert, Box, Link, Paper, Stack, Typography } from '@mui/material';
import MarkEmailUnreadRounded from '@mui/icons-material/MarkEmailUnreadRounded';
import { PageLoader } from '../auth';
import { fmtDateTime } from '../format';
import { useApi } from '../useApi';
import type { EmailRow } from '../types';
import EmptyState from '../components/EmptyState';
import PageHeader from '../components/PageHeader';

/** Kūrimo aplinkos pašto dėžutė – išsiųsti laiškai be tikro SMTP serverio. */
export default function Mailbox() {
  const [params] = useSearchParams();
  const to = params.get('to');
  const { data } = useApi<EmailRow[]>(`/api/dev/mailbox${to ? `?to=${encodeURIComponent(to)}` : ''}`);
  if (!data) return <PageLoader />;
  return (
    <>
      <PageHeader title="Kūrimo pašto dėžutė" icon={<MarkEmailUnreadRounded />} subtitle={to ? `Gavėjas: ${to}` : 'Visi išsiųsti laiškai'} />
      <Alert severity="info" sx={{ mb: 2 }}>Ši dėžutė veikia tik kūrimo aplinkoje (app.dev-mailbox=true).</Alert>
      {data.length === 0 ? <EmptyState>Laiškų nėra.</EmptyState> : (
        <Stack spacing={1.5}>
          {data.map((m, i) => (
            <Paper key={i} variant="outlined" data-testid="email" sx={{ p: 2 }}>
              <Stack direction="row" sx={{ justifyContent: 'space-between', gap: 2, flexWrap: 'wrap' }}>
                <Typography variant="h6" data-testid="email-subject">{m.subject}</Typography>
                <Typography variant="caption" color="text.secondary">{fmtDateTime(m.createdAt)}</Typography>
              </Stack>
              <Typography variant="body2" color="text.secondary" data-testid="email-to">{m.recipient}</Typography>
              <Box component="pre" sx={{ whiteSpace: 'pre-wrap', fontFamily: 'inherit', my: 1 }}>{m.body}</Box>
              {m.link && <Link href={m.link} data-testid="email-link">{m.link}</Link>}
            </Paper>
          ))}
        </Stack>
      )}
    </>
  );
}
