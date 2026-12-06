import { Link as RouterLink } from 'react-router-dom';
import { Button, Chip, Paper, Stack, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Typography } from '@mui/material';
import FlagRounded from '@mui/icons-material/FlagRounded';
import { PageLoader, useFmt } from '../../auth';
import { useApi } from '../../useApi';
import type { ReportView } from '../../types';
import EmptyState from '../../components/EmptyState';
import PageHeader from '../../components/PageHeader';

export default function Reports() {
  const { data } = useApi<{ pending: ReportView[]; resolved: ReportView[] }>('/api/admin/reports');
  const fmt = useFmt();
  if (!data) return <PageLoader />;
  return (
    <>
      <PageHeader title="Pranešimai apie turinį" icon={<FlagRounded />}
                  chip={<Chip color={data.pending.length ? 'warning' : 'default'} label={<span data-testid="pending-count">{data.pending.length}</span>} />} />
      <Typography variant="h4" sx={{ mb: 1.5 }}>Laukiantys peržiūros</Typography>
      {data.pending.length === 0 ? <EmptyState>Naujų pranešimų nėra.</EmptyState> : (
        <TableContainer component={Paper} variant="outlined" sx={{ mb: 4 }}>
          <Table>
            <TableHead><TableRow>
              <TableCell>Objektas</TableCell><TableCell>Priežastis</TableCell><TableCell>Pranešė</TableCell><TableCell>Gauta</TableCell><TableCell />
            </TableRow></TableHead>
            <TableBody>
              {data.pending.map((r) => (
                <TableRow key={r.id} hover data-testid="pending-report">
                  <TableCell>
                    <Typography sx={{ fontWeight: 600 }}>{r.targetTitle}</Typography>
                    <Typography variant="caption" color="text.secondary">{r.targetType}</Typography>
                  </TableCell>
                  <TableCell>{r.reasonLabel}</TableCell>
                  <TableCell>{r.reporterName}</TableCell>
                  <TableCell>{fmt.dt(r.createdAt)}</TableCell>
                  <TableCell align="right">
                    <Button component={RouterLink} to={`/admin/reports/${r.id}`} variant="contained" size="small" data-testid="open-report">Peržiūrėti</Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
      <Typography variant="h4" sx={{ mb: 1.5, mt: 4 }}>Išnagrinėti</Typography>
      {data.resolved.length === 0 ? <EmptyState>Išnagrinėtų pranešimų nėra.</EmptyState> : (
        <TableContainer component={Paper} variant="outlined">
          <Table size="small">
            <TableHead><TableRow>
              <TableCell>Objektas</TableCell><TableCell>Priežastis</TableCell><TableCell>Sprendimas</TableCell><TableCell>Nagrinėjo</TableCell><TableCell>Data</TableCell>
            </TableRow></TableHead>
            <TableBody>
              {data.resolved.map((r) => (
                <TableRow key={r.id} data-testid="resolved-report">
                  <TableCell>{r.targetTitle}</TableCell>
                  <TableCell>{r.reasonLabel}</TableCell>
                  <TableCell>
                    <Stack spacing={0.25}>
                      <strong data-testid="resolved-decision">{r.decisionLabel}</strong>
                      {r.decisionReason && <Typography variant="caption" color="text.secondary">{r.decisionReason}</Typography>}
                    </Stack>
                  </TableCell>
                  <TableCell>{r.reviewerName}</TableCell>
                  <TableCell>{fmt.dt(r.reviewedAt)}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </>
  );
}
