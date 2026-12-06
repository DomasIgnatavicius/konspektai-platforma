import { Link as RouterLink } from 'react-router-dom';
import { Button, Link, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow } from '@mui/material';
import FolderRounded from '@mui/icons-material/FolderRounded';
import CloudUploadRounded from '@mui/icons-material/CloudUploadRounded';
import { PageLoader, useFmt } from '../../auth';
import { fmtRating } from '../../format';
import { useApi } from '../../useApi';
import type { MineRow } from '../../types';
import EmptyState from '../../components/EmptyState';
import PageHeader from '../../components/PageHeader';
import StatusChip from '../../components/StatusChip';

function linkFor(m: MineRow) {
  if (m.status === 'DRAFT' && m.form === 'NOTE') return `/notes/${m.id}`;
  if (m.status === 'DRAFT' && m.form === 'FLASHCARDS') return `/flashcards/${m.id}`;
  return `/materials/${m.id}`;
}

export default function Mine() {
  const fmt = useFmt();
  const { data } = useApi<MineRow[]>('/api/materials/mine');
  return (
    <>
      <PageHeader title="Mano medžiaga" icon={<FolderRounded />}
                  actions={<Button component={RouterLink} to="/materials/new" variant="contained" startIcon={<CloudUploadRounded />}>Įkelti naują</Button>} />
      {!data ? <PageLoader /> : data.length === 0 ? <EmptyState>Dar neturite medžiagos.</EmptyState> : (
        <TableContainer component={Paper} variant="outlined">
          <Table>
            <TableHead><TableRow><TableCell>Pavadinimas</TableCell><TableCell>Forma</TableCell><TableCell>Būsena</TableCell>
              <TableCell>Atnaujinta</TableCell><TableCell>Įvertinimas</TableCell></TableRow></TableHead>
            <TableBody>
              {data.map((m) => (
                <TableRow key={m.id} hover data-testid="my-material">
                  <TableCell><Link component={RouterLink} to={linkFor(m)} sx={{ fontWeight: 600 }}>{m.title}</Link></TableCell>
                  <TableCell>{m.formLabel}</TableCell>
                  <TableCell><StatusChip status={m.status} label={m.statusLabel} testId="my-material-status" /></TableCell>
                  <TableCell>{fmt.dt(m.updatedAt)}</TableCell>
                  <TableCell>★ {fmtRating(m.ratingAvg)}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </>
  );
}
