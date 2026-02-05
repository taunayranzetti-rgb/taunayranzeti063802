import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { AuthFacade } from '../../services/facades/AuthFacade';
import { authStore } from '../../store/auth.store';

export const LoginPage = () => {
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await AuthFacade.login({ username, password });
      authStore.setAuthenticated(username);
      navigate('/artistas');
    } catch {
      setError('Usuário ou senha incorretos. Verifique suas credenciais e tente novamente.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex">
      {/* Left side - Branding */}
      <div className="hidden lg:flex lg:w-1/2 bg-gradient-to-br from-indigo-600 via-purple-600 to-indigo-800 items-center justify-center p-12">
        <div className="text-center text-white animate-fade-in">
          <div className="mb-8">
            <div className="w-32 h-32 mx-auto bg-white/10 rounded-full flex items-center justify-center backdrop-blur-sm animate-scale-in">
              <span className="text-6xl">🎵</span>
            </div>
          </div>
          <h1 className="text-5xl font-bold mb-4">Taunay Music</h1>
          <p className="text-xl text-indigo-200 max-w-md">
            Gerencie sua coleção de artistas e álbuns com facilidade
          </p>
        </div>
      </div>

      {/* Right side - Login Form */}
      <div className="w-full lg:w-1/2 flex items-center justify-center bg-gray-50 p-8">
        <div className="w-full max-w-md">
          {/* Mobile logo */}
          <div className="lg:hidden text-center mb-8">
            <span className="text-5xl">🎵</span>
            <h1 className="text-2xl font-bold text-gray-800 mt-2">Taunay Music</h1>
          </div>

          <div className="bg-white p-8 rounded-2xl shadow-lg animate-fade-in-up">
            <div className="mb-6">
              <h2 className="text-2xl font-bold text-gray-800">Bem-vindo de volta</h2>
              <p className="text-gray-500 mt-1">Entre com suas credenciais</p>
            </div>

            <form onSubmit={handleSubmit} className="space-y-5">
              <Input
                label="Usuário"
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder="Digite seu usuário"
                required
              />

              <Input
                label="Senha"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Digite sua senha"
                required
              />

              {error && (
                <div className="bg-red-50 border border-red-200 rounded-lg p-3">
                  <p className="text-red-600 text-sm text-center">{error}</p>
                </div>
              )}

              <Button type="submit" loading={loading} className="w-full">
                Entrar
              </Button>
            </form>
          </div>

          <p className="text-center text-gray-400 text-sm mt-6">
            © 2026 Taunay Music. Todos os direitos reservados.
          </p>
        </div>
      </div>
    </div>
  );
};
