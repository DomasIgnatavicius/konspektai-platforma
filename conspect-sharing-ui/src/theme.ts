import { alpha, createTheme, type PaletteMode } from '@mui/material/styles';

/**
 * Konspektų platformos tema: kobalto mėlyna (pasitikėjimas, studijos) + gintarinis akcentas
 * (pastabos, žymekliai), apvalūs kampai, „Plus Jakarta Sans“ antraštėms ir „Inter“ tekstui.
 */
const brand = {
  primary: '#2B3FD6',
  primaryLight: '#5B6BF5',
  primaryDark: '#1B278F',
  amber: '#F5A524',
};

export function buildTheme(mode: PaletteMode) {
  const dark = mode === 'dark';
  const theme = createTheme({
    palette: {
      mode,
      primary: { main: dark ? '#8C98FF' : brand.primary, light: brand.primaryLight, dark: brand.primaryDark, contrastText: dark ? '#0D1030' : '#fff' },
      secondary: { main: brand.amber, contrastText: '#2A1A00' },
      success: { main: dark ? '#4ADE80' : '#15803D' },
      error: { main: dark ? '#F87171' : '#C62828' },
      warning: { main: dark ? '#FBBF24' : '#B45309' },
      background: dark
        ? { default: '#0C0F1D', paper: '#151A2E' }
        : { default: '#F4F6FB', paper: '#FFFFFF' },
      divider: dark ? 'rgba(148,163,255,0.14)' : '#E3E7F1',
      text: dark ? { primary: '#E8EBFA', secondary: '#9AA3C7' } : { primary: '#151A30', secondary: '#5B6480' },
    },
    shape: { borderRadius: 14 },
    typography: {
      fontFamily: '"Inter Variable", system-ui, -apple-system, "Segoe UI", Roboto, sans-serif',
      h1: { fontFamily: '"Plus Jakarta Sans Variable", "Inter Variable", sans-serif', fontWeight: 800, fontSize: '2.1rem', letterSpacing: '-0.02em' },
      h2: { fontFamily: '"Plus Jakarta Sans Variable", "Inter Variable", sans-serif', fontWeight: 800, fontSize: '1.7rem', letterSpacing: '-0.02em' },
      h3: { fontFamily: '"Plus Jakarta Sans Variable", "Inter Variable", sans-serif', fontWeight: 700, fontSize: '1.35rem' },
      h4: { fontFamily: '"Plus Jakarta Sans Variable", "Inter Variable", sans-serif', fontWeight: 700, fontSize: '1.15rem' },
      h5: { fontFamily: '"Plus Jakarta Sans Variable", "Inter Variable", sans-serif', fontWeight: 700, fontSize: '1.05rem' },
      h6: { fontFamily: '"Plus Jakarta Sans Variable", "Inter Variable", sans-serif', fontWeight: 700, fontSize: '0.95rem' },
      button: { textTransform: 'none', fontWeight: 600, letterSpacing: 0 },
      overline: { fontWeight: 700, letterSpacing: '0.08em' },
    },
  });

  return createTheme(theme, {
    components: {
      MuiCssBaseline: {
        styleOverrides: {
          body: {
            backgroundImage: dark
              ? 'radial-gradient(1200px 500px at 100% -10%, rgba(91,107,245,0.18), transparent), radial-gradient(800px 400px at -10% 0%, rgba(245,165,36,0.08), transparent)'
              : 'radial-gradient(1200px 500px at 100% -10%, rgba(91,107,245,0.10), transparent), radial-gradient(800px 400px at -10% 0%, rgba(245,165,36,0.08), transparent)',
            backgroundAttachment: 'fixed',
          },
          '::selection': { background: alpha(brand.amber, 0.35) },
        },
      },
      MuiButton: {
        defaultProps: { disableElevation: true },
        styleOverrides: {
          root: { borderRadius: 10, paddingInline: 16 },
          containedPrimary: {
            backgroundImage: dark ? 'none' : `linear-gradient(135deg, ${brand.primaryLight}, ${brand.primary})`,
          },
        },
      },
      MuiPaper: {
        defaultProps: { elevation: 0 },
        styleOverrides: {
          root: { backgroundImage: 'none' },
          outlined: { borderColor: theme.palette.divider },
        },
      },
      MuiCard: {
        defaultProps: { variant: 'outlined' },
        styleOverrides: {
          root: {
            borderColor: theme.palette.divider,
            transition: 'box-shadow .2s ease, transform .2s ease, border-color .2s ease',
          },
        },
      },
      MuiCardContent: { styleOverrides: { root: { padding: 20, '&:last-child': { paddingBottom: 20 } } } },
      MuiAppBar: {
        styleOverrides: {
          root: {
            backgroundImage: `linear-gradient(120deg, ${brand.primaryDark} 0%, ${brand.primary} 60%, ${brand.primaryLight} 100%)`,
            color: '#fff',
          },
        },
      },
      MuiChip: { styleOverrides: { root: { fontWeight: 600, borderRadius: 8 } } },
      MuiTextField: { defaultProps: { fullWidth: true, size: 'small' } },
      MuiOutlinedInput: {
        // Etiketės visada pakeltos (MuiInputLabel.shrink), todėl rėmelyje visada paliekamas tarpas etiketei
        defaultProps: { notched: true },
        styleOverrides: {
          root: { borderRadius: 10, backgroundColor: dark ? alpha('#000', 0.15) : '#fff' },
        },
      },
      MuiInputLabel: { defaultProps: { shrink: true } },
      MuiAlert: { styleOverrides: { root: { borderRadius: 12, alignItems: 'center' } } },
      MuiTableCell: {
        styleOverrides: {
          head: { fontWeight: 700, color: theme.palette.text.secondary, fontSize: '0.8rem', textTransform: 'uppercase', letterSpacing: '0.04em' },
        },
      },
      MuiDialog: { styleOverrides: { paper: { borderRadius: 18 } } },
      MuiTooltip: { defaultProps: { arrow: true } },
    },
  });
}
