import type { ReactNode } from 'react';
import { Box, Paper, Typography } from '@mui/material';
import InboxRounded from '@mui/icons-material/InboxRounded';

export default function EmptyState({ children, testId, icon }: { children: ReactNode; testId?: string; icon?: ReactNode }) {
  return (
    <Paper variant="outlined" data-testid={testId}
           sx={{ p: 5, textAlign: 'center', borderStyle: 'dashed', bgcolor: 'transparent', color: 'text.secondary' }}>
      <Box sx={{ mb: 1, opacity: 0.6 }}>{icon ?? <InboxRounded fontSize="large" />}</Box>
      <Typography>{children}</Typography>
    </Paper>
  );
}
