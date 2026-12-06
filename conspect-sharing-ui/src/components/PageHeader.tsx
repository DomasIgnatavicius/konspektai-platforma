import type { ReactNode } from 'react';
import { Box, Stack, Typography } from '@mui/material';

export default function PageHeader({ title, subtitle, actions, icon, testId, chip }: {
  title: ReactNode; subtitle?: ReactNode; actions?: ReactNode; icon?: ReactNode; testId?: string; chip?: ReactNode;
}) {
  return (
    <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} sx={{ mb: 3, alignItems: { sm: 'center' }, justifyContent: 'space-between' }}>
      <Stack direction="row" spacing={2} sx={{ alignItems: 'center', minWidth: 0 }}>
        {icon && (
          <Box sx={{ width: 48, height: 48, flexShrink: 0, borderRadius: 3, display: 'grid', placeItems: 'center',
            color: 'primary.main', bgcolor: (t) => t.palette.mode === 'dark' ? 'rgba(140,152,255,0.12)' : 'rgba(43,63,214,0.08)' }}>
            {icon}
          </Box>
        )}
        <Box sx={{ minWidth: 0 }}>
          <Stack direction="row" spacing={1.5} sx={{ alignItems: 'center', flexWrap: 'wrap' }}>
            <Typography variant="h2" component="h1" data-testid={testId} sx={{ wordBreak: 'break-word' }}>{title}</Typography>
            {chip}
          </Stack>
          {subtitle && <Typography color="text.secondary" sx={{ mt: 0.5 }}>{subtitle}</Typography>}
        </Box>
      </Stack>
      {actions && <Stack direction="row" spacing={1} sx={{ flexShrink: 0, flexWrap: 'wrap' }}>{actions}</Stack>}
    </Stack>
  );
}
