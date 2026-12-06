# conspect-sharing-ui – platformos naudotojo sąsaja

React 19 · TypeScript · Vite · Material UI 9 (pritaikyta tema) · React Router.

## Kūrimas

Paleiskite serverį (`../conspect-sharing-be`, prievadas 8080), tada:

```powershell
npm install
npm run dev
```

Vite (http://localhost:5173) peradresuoja `/api` ir `/ws` į http://localhost:8080, todėl sesija, CSRF ir
WebSocket veikia kaip produkcinėje versijoje.

## Surinkimas

`npm run build` → `dist/` (statiniai failai). Sąsaja diegiama atskirai nuo serverio: bet kuris statinis
serveris (pvz., nginx), kuris nežinomiems keliams grąžina `index.html`, o `/api` ir `/ws` (WebSocket) persiunčia
į `conspect-sharing-be`. Tą patį `dist/` naudoja serverio e2e testai.

## Struktūra

| Kelias | Paskirtis |
|---|---|
| `src/theme.ts` | MUI tema: kobalto/gintaro paletė, Inter + Plus Jakarta Sans, komponentų perrašymai, šviesi/tamsi |
| `src/api.ts`, `src/useApi.ts` | `fetch` apvalkalas (CSRF, 401 → prisijungimas), duomenų įkėlimas |
| `src/auth.tsx`, `flash.tsx`, `confirm.tsx` | prisijungęs vartotojas, pranešimai, patvirtinimo dialogas |
| `src/components/` | maketas, antraštės, katalogo pasirinkimai, pranešimo apie turinį dialogas |
| `src/pages/` | medžiaga, konspektai (bendras redagavimas `notes/collab.ts`), kortelės, kalendorius, administravimas |

Elementai, kuriuos naudoja e2e testai, pažymėti `data-testid`.
