import { Suspense, lazy } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Layout } from './components/Layout';
import { PrivateRoute } from './components/PrivateRoute';
import { Spinner } from './components/ui/Spinner';
import { useWebSocket } from './hooks/useWebSocket';
import './index.css';

const LoginPage = lazy(() => import('./pages/Login').then(m => ({ default: m.LoginPage })));
const ArtistasPage = lazy(() => import('./pages/Artistas').then(m => ({ default: m.ArtistasPage })));
const ArtistaDetalhePage = lazy(() => import('./pages/ArtistaDetalhe').then(m => ({ default: m.ArtistaDetalhePage })));

const AppContent = () => {
  useWebSocket();

  return (
    <Suspense fallback={<div className="flex justify-center items-center min-h-screen"><Spinner /></div>}>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route
          path="/artistas"
          element={
            <PrivateRoute>
              <Layout>
                <ArtistasPage />
              </Layout>
            </PrivateRoute>
          }
        />
        <Route
          path="/artistas/:id"
          element={
            <PrivateRoute>
              <Layout>
                <ArtistaDetalhePage />
              </Layout>
            </PrivateRoute>
          }
        />
        <Route path="/" element={<Navigate to="/artistas" replace />} />
      </Routes>
    </Suspense>
  );
};

function App() {
  return (
    <BrowserRouter>
      <AppContent />
    </BrowserRouter>
  );
}

export default App;
