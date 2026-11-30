import { Navigate, Route, Routes } from 'react-router-dom';
import { AppShell } from './components/AppShell';
import { ProtectedRoute } from './components/ProtectedRoute';
import { EquipePage } from './pages/admin/EquipePage';
import { HorariosPage } from './pages/admin/HorariosPage';
import { ServicosPage } from './pages/admin/ServicosPage';
import { CadastroPage } from './pages/CadastroPage';
import { EstabelecimentoDetalhePage } from './pages/EstabelecimentoDetalhePage';
import { HomePage } from './pages/HomePage';
import { LoginPage } from './pages/LoginPage';
import { NotFoundPage } from './pages/NotFoundPage';
import { PainelPage } from './pages/PainelPage';
import { AgendaPage } from './pages/profissional/AgendaPage';
import { ProfissionalHomePage } from './pages/profissional/ProfissionalHomePage';
import './styles.css';

export default function App() {
  return (
    <Routes>
      <Route element={<AppShell />}>
        <Route index element={<HomePage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="cadastro" element={<CadastroPage />} />
        <Route path="estabelecimentos/:id" element={<EstabelecimentoDetalhePage />} />

        <Route
          path="painel"
          element={
            <ProtectedRoute>
              <PainelPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="admin/estabelecimentos/:id/equipe"
          element={
            <ProtectedRoute>
              <EquipePage />
            </ProtectedRoute>
          }
        />
        <Route
          path="admin/estabelecimentos/:id/servicos"
          element={
            <ProtectedRoute>
              <ServicosPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="admin/estabelecimentos/:id/horarios"
          element={
            <ProtectedRoute>
              <HorariosPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="profissional"
          element={
            <ProtectedRoute>
              <ProfissionalHomePage />
            </ProtectedRoute>
          }
        />
        <Route
          path="profissional/agenda"
          element={
            <ProtectedRoute>
              <AgendaPage />
            </ProtectedRoute>
          }
        />

        <Route path="home" element={<Navigate to="/" replace />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}
