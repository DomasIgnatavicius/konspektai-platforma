import { useState } from 'react';
import { Button, Dialog, DialogActions, DialogContent, DialogTitle, Stack, TextField } from '@mui/material';
import FlagRounded from '@mui/icons-material/FlagRounded';
import { useNavigate } from 'react-router-dom';
import { api } from '../api';
import { useFlash } from '../flash';
import { errorMessage } from '../useApi';
import { tid } from '../format';
import SelectField from './SelectField';

const CONTENT_REASONS: [string, string][] = [
  ['INAPPROPRIATE', 'Netinkamas turinys'],
  ['MISLEADING', 'Klaidinantis turinys'],
  ['OFF_TOPIC', 'Su dalyku nesusijęs turinys'],
  ['COPYRIGHT', 'Galimas autorių teisių pažeidimas'],
];

/** Pranešimas apie netinkamą turinį ar netikslų atsiskaitymą (PA7). */
export default function ReportButton({ targetType, targetId, testId = 'report-toggle', small }: {
  targetType: 'MATERIAL' | 'COMMENT' | 'ASSESSMENT'; targetId: string; testId?: string; small?: boolean;
}) {
  const [open, setOpen] = useState(false);
  const [reason, setReason] = useState('');
  const [explanation, setExplanation] = useState('');
  const flash = useFlash();
  const navigate = useNavigate();
  const reasons = targetType === 'ASSESSMENT' ? [['INACCURATE', 'Netiksli atsiskaitymo informacija']] : CONTENT_REASONS;

  const submit = async () => {
    try {
      const result = await api<{ message: string; back: string }>('/api/reports', {
        body: { targetType, targetId, reason, explanation },
      });
      setOpen(false);
      setReason('');
      setExplanation('');
      flash.success(result.message, result.back.split('#')[0]);
      navigate(result.back);
    } catch (e) {
      setOpen(false);
      flash.error(errorMessage(e));
    }
  };

  return (
    <>
      <Button size={small ? 'small' : 'medium'} color="inherit" startIcon={<FlagRounded />} data-testid={testId}
              onClick={() => setOpen(true)} sx={{ color: 'text.secondary' }}>
        Pranešti
      </Button>
      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>Pranešti apie {targetType === 'ASSESSMENT' ? 'netikslų atsiskaitymą' : 'netinkamą turinį'}</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ pt: 1 }}>
            <SelectField label="Priežastis" testId="report-reason" value={reason} onChange={(e) => setReason(e.target.value)}>
              <option value="">— pasirinkite —</option>
              {reasons.map(([value, label]) => <option key={value} value={value}>{label}</option>)}
            </SelectField>
            <TextField label="Paaiškinimas (nebūtina)" multiline minRows={2} value={explanation}
                       onChange={(e) => setExplanation(e.target.value)}
                       slotProps={{ htmlInput: tid('report-explanation', { maxLength: 1000 }) }} />
          </Stack>
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={() => setOpen(false)}>Atšaukti</Button>
          <Button variant="contained" onClick={submit} data-testid="report-submit">Pateikti pranešimą</Button>
        </DialogActions>
      </Dialog>
    </>
  );
}
