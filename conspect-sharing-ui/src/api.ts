/** Ploni API kvietimai: sesijos slapukas + CSRF antraštė iš XSRF-TOKEN slapuko. */
export class ApiError extends Error {
  /** {@code code} – nebūtinas serverio klaidos kodas (pvz., EMAIL_NOT_VERIFIED). */
  constructor(public status: number, message: string, public code?: string) {
    super(message);
  }
}

function csrfToken(): string | undefined {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='));
  return cookie ? decodeURIComponent(cookie.substring('XSRF-TOKEN='.length)) : undefined;
}

const DEFAULT_MESSAGES: Record<number, string> = {
  401: 'Prisijunkite iš naujo.',
  403: 'Neturite teisės atlikti šio veiksmo.',
  404: 'Puslapis nerastas.',
  413: 'Failas per didelis – leidžiama daugiausia 50 MB.',
};

type Options = { method?: string; body?: unknown; form?: FormData };

export async function api<T = unknown>(path: string, options: Options = {}): Promise<T> {
  const method = options.method ?? (options.body !== undefined || options.form ? 'POST' : 'GET');
  const headers: Record<string, string> = { Accept: 'application/json' };
  if (options.body !== undefined) headers['Content-Type'] = 'application/json';
  if (method !== 'GET') {
    const token = csrfToken();
    if (token) headers['X-XSRF-TOKEN'] = token;
  }
  const response = await fetch(path, {
    method,
    headers,
    credentials: 'same-origin',
    body: options.form ?? (options.body !== undefined ? JSON.stringify(options.body) : undefined),
  });
  if (response.status === 401 && !path.startsWith('/api/auth')) {
    window.dispatchEvent(new Event('auth:expired'));
  }
  if (!response.ok) {
    let message = DEFAULT_MESSAGES[response.status] ?? 'Įvyko klaida. Bandykite dar kartą.';
    let code: string | undefined;
    try {
      const data = await response.json();
      if (data?.message) message = data.message;
      if (data?.code) code = data.code;
    } catch {
      /* ne JSON */
    }
    throw new ApiError(response.status, message, code);
  }
  if (response.status === 204) return undefined as T;
  const type = response.headers.get('content-type') ?? '';
  return (type.includes('json') ? await response.json() : await response.text()) as T;
}

/** FormData → objektas JSON užklausai (tuščios reikšmės praleidžiamos, žymimieji langeliai – boolean). */
export function formJson(form: HTMLFormElement, booleans: string[] = []): Record<string, unknown> {
  const data = new FormData(form);
  const result: Record<string, unknown> = {};
  data.forEach((value, key) => {
    if (typeof value === 'string' && value !== '') result[key] = value;
  });
  booleans.forEach((key) => (result[key] = data.get(key) === 'true'));
  return result;
}
