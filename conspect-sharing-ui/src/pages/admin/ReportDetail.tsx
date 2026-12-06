import { useState, type FormEvent } from 'react';
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom';
import {
  Alert, Box, Button, Card, CardContent, Checkbox, Collapse, FormControlLabel, Link, Radio, RadioGroup, Stack, TextField, Typography,
} from '@mui/material';
import ChevronLeftRounded from '@mui/icons-material/ChevronLeftRounded';
import GavelRounded from '@mui/icons-material/GavelRounded';
import { api } from '../../api';
import { PageLoader, useFmt } from '../../auth';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { ReportView } from '../../types';
import ErrorView from '../../components/ErrorView';
import PageHeader from '../../components/PageHeader';

const DECISIONS: [string, string, string][] = [
  ['KEEP', 'Palikti', 'Turinys atitinka taisykles – pranešimas atmetamas.'],
  ['REMOVE', 'Pašalinti', 'Turinys pašalinamas iš platformos, autorius informuojamas.'],
  ['FORWARD', 'Perduoti autoriui', 'Autorius gauna pranešimą ir pats pataiso turinį.'],
];

export default function ReportDetail() {
  const { id } = useParams();
  const { data: r, error } = useApi<ReportView>(`/api/admin/reports/${id}`);
  const [decision, setDecision] = useState('');
  const fmt = useFmt();
  const flash = useFlash();
  const navigate = useNavigate();
  if (error) return <ErrorView error={error} />;
  if (!r) return <PageLoader />;

  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const form = new FormData(e.currentTarget);
    try {
      const result = await api<{ message: string }>(`/api/admin/reports/${id}/decision`, {
        body: { decision: form.get('decision') || null, reason: form.get('reason'), confirmRemoval: form.get('confirmRemoval') === 'true' },
      });
      flash.success(result.message, '/admin/reports');
      navigate('/admin/reports');
    } catch (err) {
      flash.error(errorMessage(err));
    }
  };

  return (
    <>
      <Button component={RouterLink} to="/admin/reports" startIcon={<ChevronLeftRounded />} sx={{ mb: 1 }}>Visi pranešimai</Button>
      <PageHeader title={`Pranešimas: ${r.reasonLabel}`} icon={<GavelRounded />}
                  subtitle={`${r.reporterName} · ${fmt.dt(r.createdAt)}`} />
      <Box sx={{ display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, alignItems: 'start' }}>
        <Card>
          <CardContent>
            <Typography variant="overline" color="text.secondary">Objektas ({r.targetType})</Typography>
            <Box data-testid="report-target">
              <Typography variant="h5">{r.targetTitle}</Typography>
              {r.targetPreview && <Typography color="text.secondary" sx={{ mt: 1, whiteSpace: 'pre-wrap' }}>{r.targetPreview}</Typography>}
            </Box>
            {r.targetLink && <Link component={RouterLink} to={r.targetLink} sx={{ display: 'inline-block', mt: 1 }}>Atidaryti objektą</Link>}
            {r.explanation && (
              <Alert severity="info" sx={{ mt: 2 }}><strong>Pranešėjo paaiškinimas:</strong> {r.explanation}</Alert>
            )}
          </CardContent>
        </Card>
        {r.status === 'PENDING' ? (
          <Card>
            <CardContent>
              <Typography variant="h5" sx={{ mb: 1 }}>Sprendimas</Typography>
              <Stack component="form" onSubmit={submit} spacing={2}>
                <RadioGroup name="decision" value={decision} onChange={(e) => setDecision(e.target.value)}>
                  {DECISIONS.map(([value, label, hint]) => (
                    <FormControlLabel key={value} value={value} sx={{ alignItems: 'flex-start', mb: 0.5 }}
                                      control={<Radio slotProps={{ input: tid(`decision-${value}`) }} sx={{ pt: 0.5 }} />}
                                      label={<Box><Typography sx={{ fontWeight: 600 }}>{label}</Typography>
                                        <Typography variant="body2" color="text.secondary">{hint}</Typography></Box>} />
                  ))}
                </RadioGroup>
                <TextField name="reason" label="Sprendimo priežastis" multiline minRows={2}
                           slotProps={{ htmlInput: tid('decision-reason', { maxLength: 1000 }) }} />
                <Collapse in={decision === 'REMOVE'}>
                  <FormControlLabel label="Patvirtinu, kad turinys bus pašalintas"
                                    control={<Checkbox name="confirmRemoval" value="true" color="error" slotProps={{ input: tid('confirm-removal') }} />} />
                </Collapse>
                <Box><Button type="submit" variant="contained" data-testid="decision-submit">Užregistruoti sprendimą</Button></Box>
              </Stack>
            </CardContent>
          </Card>
        ) : (
          <Alert severity="success">Sprendimas: <strong>{r.decisionLabel}</strong>{r.decisionReason && ` – ${r.decisionReason}`}</Alert>
        )}
      </Box>
    </>
  );
}
