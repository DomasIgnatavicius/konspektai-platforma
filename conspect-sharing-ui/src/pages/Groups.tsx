import { Button, Chip, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow } from '@mui/material';
import GroupsRounded from '@mui/icons-material/GroupsRounded';
import { api } from '../api';
import { PageLoader } from '../auth';
import { useFlash } from '../flash';
import { errorMessage, useApi } from '../useApi';
import type { GroupRow } from '../types';
import EmptyState from '../components/EmptyState';
import PageHeader from '../components/PageHeader';

export default function Groups() {
  const { data, reload } = useApi<GroupRow[]>('/api/groups');
  const flash = useFlash();
  if (!data) return <PageLoader />;

  const act = async (id: string, action: 'join' | 'leave') => {
    try {
      flash.success((await api<{ message: string }>(`/api/groups/${id}/${action}`, { method: 'POST' })).message);
      await reload();
    } catch (e) {
      flash.error(errorMessage(e));
    }
  };

  return (
    <>
      <PageHeader title="Studijų grupės" icon={<GroupsRounded />}
                  subtitle="Prisijunkite prie savo grupės – matysite bendrus grupės atsiskaitymus kalendoriuje." />
      {data.length === 0 ? <EmptyState>Grupių dar nėra.</EmptyState> : (
        <TableContainer component={Paper} variant="outlined">
          <Table>
            <TableHead>
              <TableRow><TableCell>Grupė</TableCell><TableCell>Studijų programa</TableCell><TableCell align="right" /></TableRow>
            </TableHead>
            <TableBody>
              {data.map((g) => (
                <TableRow key={g.id} data-group={g.name} data-group-id={g.id} hover>
                  <TableCell sx={{ fontWeight: 600 }}>
                    {g.name} {g.member && <Chip size="small" color="success" variant="outlined" label="Narys" sx={{ ml: 1 }} />}
                  </TableCell>
                  <TableCell>{g.programName}</TableCell>
                  <TableCell align="right">
                    {g.member
                      ? <Button color="inherit" onClick={() => act(g.id, 'leave')} data-testid="group-leave">Išeiti</Button>
                      : <Button variant="contained" onClick={() => act(g.id, 'join')} data-testid="group-join">Prisijungti</Button>}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </>
  );
}
