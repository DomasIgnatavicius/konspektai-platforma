import type { ReactNode } from 'react';
import { Box, Paper, Stack, Typography } from '@mui/material';
import AutoStoriesRounded from '@mui/icons-material/AutoStoriesRounded';

/** Autentifikacijos puslapių kortelė su prekės ženklo juosta. */
export default function AuthCard({ title, subtitle, children }: { title: string; subtitle?: string; children: ReactNode }) {
  return (
    <Box sx={{ display: 'grid', placeItems: 'center', py: { xs: 2, md: 6 } }}>
      <Paper variant="outlined" sx={{ width: '100%', maxWidth: 480, overflow: 'hidden' }}>
        <Box sx={{ px: 4, py: 3.5, color: '#fff', background: 'linear-gradient(120deg, #1B278F, #2B3FD6 60%, #5B6BF5)' }}>
          <Stack direction="row" spacing={1.5} sx={{ alignItems: 'center' }}>
            <AutoStoriesRounded />
            <Typography variant="overline" sx={{ opacity: 0.85 }}>Konspektai</Typography>
          </Stack>
          <Typography variant="h2" component="h1" sx={{ mt: 1 }}>{title}</Typography>
          {subtitle && <Typography sx={{ opacity: 0.85, mt: 0.5 }}>{subtitle}</Typography>}
        </Box>
        <Box sx={{ p: 4 }}>{children}</Box>
      </Paper>
    </Box>
  );
}
