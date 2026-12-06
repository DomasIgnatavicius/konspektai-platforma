import { Button, Paper, Stack, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, TextField, Typography } from '@mui/material';
import PeopleRounded from '@mui/icons-material/PeopleRounded';
import { api } from '../../api';
import { PageLoader, useFmt } from '../../auth';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { UserRow } from '../../types';
import PageHeader from '../../components/PageHeader';
import StatusChip from '../../components/StatusChip';

const STATUS_LABELS: Record<string, string> = { ACTIVE: 'Aktyvus', BLOCKED: 'Užblokuotas', PENDING_VERIFICATION: 'Nepatvirtintas', DELETED: 'Ištrintas' };

export default function Users() {
  const { data, reload } = useApi<UserRow[]>('/api/admin/users');
  const fmt = useFmt();
  const flash = useFlash();
  if (!data) return <PageLoader />;

  const act = async (path: string, body?: unknown) => {
    try {
      flash.success((await api<{ message: string }>(path, { method: 'POST', body })).message);
      await reload();
    } catch (e) {
      flash.error(errorMessage(e));
    }
  };

  return (
    <>
      <PageHeader title="Vartotojai" icon={<PeopleRounded />} subtitle={`Iš viso: ${data.length}`} />
      <TableContainer component={Paper} variant="outlined">
        <Table>
          <TableHead><TableRow>
            <TableCell>Vartotojas</TableCell><TableCell>Rolė</TableCell><TableCell>Būsena</TableCell><TableCell>Registruotas</TableCell><TableCell>Veiksmai</TableCell>
          </TableRow></TableHead>
          <TableBody>
            {data.map((u) => (
              <TableRow key={u.id} data-email={u.email} hover>
                <TableCell>
                  <Typography sx={{ fontWeight: 600 }}>{u.displayName}</Typography>
                  <Typography variant="caption" color="text.secondary">{u.email}</Typography>
                </TableCell>
                <TableCell>{u.role}</TableCell>
                <TableCell>
                  <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
                    <StatusChip status={u.status} label={STATUS_LABELS[u.status] ?? u.status} />
                    <Typography variant="caption" color="text.secondary" data-testid="user-status" sx={{ fontFamily: 'monospace' }}>{u.status}</Typography>
                  </Stack>
                </TableCell>
                <TableCell>{fmt.date(u.createdAt)}</TableCell>
                <TableCell sx={{ minWidth: 300 }}>
                  {u.role !== 'ADMIN' && u.status === 'ACTIVE' && (
                    <Stack component="form" direction="row" spacing={1}
                           onSubmit={(e) => { e.preventDefault(); act(`/api/admin/users/${u.id}/block`, { reason: new FormData(e.currentTarget).get('reason') }); }}>
                      <TextField name="reason" placeholder="Blokavimo priežastis" slotProps={{ htmlInput: tid('block-reason') }} />
                      <Button type="submit" color="error" variant="outlined" data-testid="block" sx={{ flexShrink: 0 }}>Blokuoti</Button>
                    </Stack>
                  )}
                  {u.status === 'BLOCKED' && (
                    <Button variant="outlined" onClick={() => act(`/api/admin/users/${u.id}/unblock`)} data-testid="unblock">Atblokuoti</Button>
                  )}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
    </>
  );
}
