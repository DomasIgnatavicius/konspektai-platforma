import { Chip } from '@mui/material';

const COLORS: Record<string, 'success' | 'warning' | 'error' | 'default' | 'info'> = {
  PUBLISHED: 'success', ACTIVE: 'success', SCHEDULED: 'info',
  DRAFT: 'warning', PENDING: 'warning',
  REMOVED: 'error', BLOCKED: 'error', CANCELLED: 'error',
};

export default function StatusChip({ status, label, testId }: { status: string; label: string; testId?: string }) {
  return <Chip size="small" color={COLORS[status] ?? 'default'} variant="outlined" label={label} data-testid={testId} />;
}
