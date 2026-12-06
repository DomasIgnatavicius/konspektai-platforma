import { Chip, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow } from '@mui/material';
import HistoryRounded from '@mui/icons-material/HistoryRounded';
import { PageLoader, useFmt } from '../../auth';
import { useApi } from '../../useApi';
import type { AuditRecord } from '../../types';
import PageHeader from '../../components/PageHeader';

export default function Audit() {
  const { data } = useApi<AuditRecord[]>('/api/admin/audit');
  const fmt = useFmt();
  if (!data) return <PageLoader />;
  return (
    <>
      <PageHeader title="Veiksmų žurnalas" icon={<HistoryRounded />} subtitle="Paskutiniai 200 administravimo ir saugumo veiksmų." />
      <TableContainer component={Paper} variant="outlined">
        <Table size="small">
          <TableHead><TableRow>
            <TableCell>Laikas</TableCell><TableCell>Vykdytojas</TableCell><TableCell>Veiksmas</TableCell><TableCell>Objektas</TableCell><TableCell>Priežastis</TableCell>
          </TableRow></TableHead>
          <TableBody>
            {data.map((a) => (
              <TableRow key={a.id} data-testid="audit-row" hover>
                <TableCell sx={{ whiteSpace: 'nowrap' }}>{fmt.dt(a.createdAt)}</TableCell>
                <TableCell>{a.actorEmail}</TableCell>
                <TableCell><Chip size="small" variant="outlined" label={<span data-testid="audit-action">{a.action}</span>} /></TableCell>
                <TableCell sx={{ fontFamily: 'monospace', fontSize: 12 }}>{a.objectType}{a.objectId && ` ${a.objectId.substring(0, 8)}`}</TableCell>
                <TableCell>{a.reason}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
    </>
  );
}
