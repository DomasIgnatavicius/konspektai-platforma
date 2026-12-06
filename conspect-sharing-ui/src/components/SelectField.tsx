import type { ReactNode } from 'react';
import { TextField, type TextFieldProps } from '@mui/material';
import { tid } from '../format';

/** Natūralus (native) pasirinkimo laukas MUI apvalkale – patogus klaviatūrai, mobiliems ir testams. */
export default function SelectField({ testId, id, children, ...props }: TextFieldProps & { testId?: string; children: ReactNode }) {
  return (
    <TextField select {...props}
               slotProps={{ select: { native: true }, htmlInput: tid(testId ?? '', id ? { id } : {}), inputLabel: { shrink: true } }}>
      {children}
    </TextField>
  );
}
