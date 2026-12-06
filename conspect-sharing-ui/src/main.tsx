import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import '@fontsource-variable/inter';
import '@fontsource-variable/plus-jakarta-sans';
import './index.css';
import { AppThemeProvider } from './colorMode';
import { AuthProvider } from './auth';
import { FlashProvider } from './flash';
import { ConfirmProvider } from './confirm';
import Layout from './components/Layout';
import App from './App';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <AppThemeProvider>
        <AuthProvider>
          <FlashProvider>
            <ConfirmProvider>
              <Layout>
                <App />
              </Layout>
            </ConfirmProvider>
          </FlashProvider>
        </AuthProvider>
      </AppThemeProvider>
    </BrowserRouter>
  </StrictMode>,
);
