import { Checkbox, FormControlLabel, Stack } from '@mui/material';
import { tid } from '../../format';
import type { Reminder } from '../../types';
import SelectField from '../../components/SelectField';

export const REMINDER_OPTIONS: [number, string][] = [
  [15, '15 min.'], [60, '1 val.'], [180, '3 val.'], [1440, '1 d.'], [2880, '2 d.'], [10080, '7 d.'],
];

/** Priminimo nustatymų laukai (bendri numatytiesiems ir konkretaus atsiskaitymo nustatymams). */
export default function ReminderFields({ value, prefix }: { value: Reminder; prefix: 'rem' | 'pref' }) {
  return (
    <Stack spacing={1.5}>
      <FormControlLabel label="Priminti apie atsiskaitymą"
                        control={<Checkbox name="enabled" value="true" defaultChecked={value.enabled} slotProps={{ input: tid(`${prefix}-enabled`) }} />} />
      <SelectField name="minutesBefore" label="Prieš kiek laiko" testId={`${prefix}-minutes`} defaultValue={String(value.minutesBefore)}>
        {REMINDER_OPTIONS.map(([v, l]) => <option key={v} value={v}>{l}</option>)}
      </SelectField>
      <FormControlLabel label="El. paštu"
                        control={<Checkbox name="email" value="true" defaultChecked={value.email} slotProps={{ input: tid(`${prefix}-email`) }} />} />
      <FormControlLabel label="Platformoje"
                        control={<Checkbox name="platform" value="true" defaultChecked={value.platform} slotProps={{ input: tid(`${prefix}-platform`) }} />} />
    </Stack>
  );
}

export function reminderBody(form: HTMLFormElement) {
  const data = new FormData(form);
  return {
    enabled: data.get('enabled') === 'true',
    minutesBefore: Number(data.get('minutesBefore')),
    email: data.get('email') === 'true',
    platform: data.get('platform') === 'true',
  };
}
