const cache = new Map<string, Intl.DateTimeFormat>();

function formatter(timeZone: string) {
  let f = cache.get(timeZone);
  if (!f) {
    f = new Intl.DateTimeFormat('en-CA', {
      timeZone, year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', hourCycle: 'h23',
    });
    cache.set(timeZone, f);
  }
  return f;
}

/** Laikas vartotojo laiko juostoje formatu „2026-12-06 18:30“. */
export function fmtDateTime(value: string | null | undefined, timeZone = 'Europe/Vilnius'): string {
  if (!value) return '';
  const parts = formatter(timeZone).formatToParts(new Date(value));
  const get = (type: string) => parts.find((p) => p.type === type)?.value ?? '';
  return `${get('year')}-${get('month')}-${get('day')} ${get('hour')}:${get('minute')}`;
}

export function fmtDate(value: string | null | undefined, timeZone = 'Europe/Vilnius'): string {
  return fmtDateTime(value, timeZone).substring(0, 10);
}

export function fmtRating(value: number): string {
  return value.toFixed(1).replace('.', ',');
}

export function fmtSize(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${Math.round(bytes / 1024)} KB`;
  return `${(bytes / 1024 / 1024).toFixed(1).replace('.', ',')} MB`;
}

/** Testavimo atributas MUI „slotProps“ objektams. */
// eslint-disable-next-line @typescript-eslint/no-explicit-any
export const tid = (id: string, extra: Record<string, unknown> = {}): any => ({ 'data-testid': id, ...extra });
