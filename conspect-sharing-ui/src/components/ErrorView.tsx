import { Box, Button, Paper, Typography } from '@mui/material';
import { Link as RouterLink } from 'react-router-dom';
import SearchOffRounded from '@mui/icons-material/SearchOffRounded';
import LockRounded from '@mui/icons-material/LockRounded';
import ErrorOutlineRounded from '@mui/icons-material/ErrorOutlineRounded';
import type { ApiError } from '../api';

export default function ErrorView({ status, message, error }: { status?: number; message?: string; error?: ApiError }) {
  const code = error?.status ?? status ?? 500;
  const text = error?.message ?? message ?? 'Įvyko klaida.';
  const Icon = code === 404 ? SearchOffRounded : code === 403 ? LockRounded : ErrorOutlineRounded;
  return (
    <Paper variant="outlined" sx={{ maxWidth: 560, mx: 'auto', mt: 6, p: 5, textAlign: 'center' }}>
      <Box sx={{ width: 72, height: 72, mx: 'auto', mb: 2, borderRadius: '50%', display: 'grid', placeItems: 'center',
        bgcolor: 'action.hover', color: code === 403 ? 'warning.main' : 'primary.main' }}>
        <Icon fontSize="large" />
      </Box>
      <Typography variant="h1" data-testid="error-status" sx={{ fontSize: '3rem' }}>{code}</Typography>
      <Typography color="text.secondary" data-testid="error-message" sx={{ mt: 1, mb: 3 }}>{text}</Typography>
      <Button component={RouterLink} to="/materials" variant="contained">Grįžti į pradžią</Button>
    </Paper>
  );
}
