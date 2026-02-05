import type { ReactNode } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { useNotifications } from '../hooks/useNotifications';
import { AuthFacade } from '../services/facades/AuthFacade';
import { authStore } from '../store/auth.store';
import { Toast } from './ui/Toast';
import { Button } from './ui/Button';

interface LayoutProps {
  children: ReactNode;
}

export const Layout = ({ children }: LayoutProps) => {
  const navigate = useNavigate();
  const { isAuthenticated, username } = useAuth();
  const { notifications, clearNotification } = useNotifications();

  const handleLogout = () => {
    AuthFacade.logout();
    authStore.logout();
    navigate('/login');
  };

  if (!isAuthenticated) {
    return <>{children}</>;
  }

  return (
    <div className="min-h-screen bg-gray-100">
      <header className="bg-white shadow">
        <div className="container mx-auto px-4 py-4 flex justify-between items-center">
          <h1
            className="text-xl font-bold cursor-pointer"
            onClick={() => navigate('/artistas')}
          >
            Taunay Music
          </h1>
          <div className="flex items-center gap-4">
            <span className="text-gray-600">Olá, {username}</span>
            <Button variant="secondary" onClick={handleLogout}>
              Sair
            </Button>
          </div>
        </div>
      </header>

      <main>{children}</main>

      {notifications.map((notification, index) => (
        <Toast
          key={`${notification.albumId}-${notification.timestamp}`}
          message={`Novo álbum: ${notification.albumNome} - ${notification.artistaNome}`}
          type="info"
          onClose={() => clearNotification(index)}
        />
      ))}
    </div>
  );
};
