import { useEffect, useState, useCallback, useRef, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card } from '../../components/ui/Card';
import { Input } from '../../components/ui/Input';
import { Button } from '../../components/ui/Button';
import { Spinner } from '../../components/ui/Spinner';
import { Pagination } from '../../components/ui/Pagination';
import { Modal } from '../../components/ui/Modal';
import { ArtistaFacade } from '../../services/facades/ArtistaFacade';
import { useArtistas } from '../../hooks/useArtistas';
import { useDebounce } from '../../hooks/useDebounce';
import { artistaStore } from '../../store/artista.store';

export const ArtistasPage = () => {
  const navigate = useNavigate();
  const { artistas, loading, totalPages, currentPage } = useArtistas();
  const [search, setSearch] = useState('');
  const [sortOrder, setSortOrder] = useState<'asc' | 'desc'>('asc');
  const debouncedSearch = useDebounce(search, 300);
  const isFirstRender = useRef(true);

  // Modal state
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [nome, setNome] = useState('');
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState('');

  const loadArtistas = useCallback(async (page = 0, searchTerm?: string) => {
    artistaStore.setLoading(true);
    try {
      const term = searchTerm !== undefined ? searchTerm : debouncedSearch;
      const result = await ArtistaFacade.listar(page, 10, term || undefined, `nome,${sortOrder}`);
      artistaStore.setArtistas(result.content, result.totalPages, result.number);
    } catch (error) {
      console.error('Erro ao carregar artistas:', error);
    }
  }, [debouncedSearch, sortOrder]);

  // Load on mount and when sortOrder changes
  useEffect(() => {
    loadArtistas(0, debouncedSearch);
  }, [sortOrder]);

  // Load when debounced search changes (but not on first render)
  useEffect(() => {
    if (isFirstRender.current) {
      isFirstRender.current = false;
      return;
    }
    loadArtistas(0, debouncedSearch);
  }, [debouncedSearch]);

  const handleClearSearch = () => {
    setSearch('');
  };

  const handleOpenModal = (artista?: { id: number; nome: string }) => {
    if (artista) {
      setEditingId(artista.id);
      setNome(artista.nome);
    } else {
      setEditingId(null);
      setNome('');
    }
    setFormError('');
    setIsModalOpen(true);
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    setEditingId(null);
    setNome('');
    setFormError('');
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setFormError('');
    setSaving(true);

    try {
      if (editingId) {
        const updated = await ArtistaFacade.atualizar(editingId, { nome });
        artistaStore.updateArtista(updated);
      } else {
        const created = await ArtistaFacade.criar({ nome });
        artistaStore.addArtista(created);
      }
      handleCloseModal();
      loadArtistas(currentPage, debouncedSearch);
    } catch {
      setFormError(editingId ? 'Não foi possível atualizar o artista.' : 'Não foi possível criar o artista.');
    } finally {
      setSaving(false);
    }
  };

  const handleEditClick = (e: React.MouseEvent, artista: { id: number; nome: string }) => {
    e.stopPropagation();
    handleOpenModal(artista);
  };

  return (
    <div className="container mx-auto px-4 py-8 page-transition">
      <div className="flex justify-between items-center mb-6 animate-fade-in">
        <h1 className="text-2xl font-bold">Artistas</h1>
        <Button onClick={() => handleOpenModal()}>Novo Artista</Button>
      </div>

      <Modal isOpen={isModalOpen} onClose={handleCloseModal} title={editingId ? 'Editar Artista' : 'Novo Artista'}>
        <form onSubmit={handleSubmit} className="space-y-4">
          <Input
            label="Nome"
            value={nome}
            onChange={(e) => setNome(e.target.value)}
            placeholder="Nome do artista"
            required
            autoFocus
          />

          {formError && (
            <div className="bg-red-50 border border-red-200 rounded-lg p-3">
              <p className="text-red-600 text-sm">{formError}</p>
            </div>
          )}

          <div className="flex gap-2 pt-2">
            <Button type="submit" loading={saving} className="flex-1">
              {editingId ? 'Salvar' : 'Criar'}
            </Button>
            <Button type="button" variant="secondary" onClick={handleCloseModal}>
              Cancelar
            </Button>
          </div>
        </form>
      </Modal>

      <div className="flex gap-4 mb-6">
        <div className="flex-1 relative">
          <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
            <svg className="h-5 w-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
          </div>
          <Input
            placeholder="Buscar por nome..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="pl-10 pr-10"
          />
          {search && (
            <button
              onClick={handleClearSearch}
              className="absolute inset-y-0 right-0 pr-3 flex items-center text-gray-400 hover:text-gray-600"
            >
              <svg className="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          )}
          {loading && search && (
            <div className="absolute inset-y-0 right-8 flex items-center">
              <div className="animate-spin h-4 w-4 border-2 border-blue-500 rounded-full border-t-transparent"></div>
            </div>
          )}
        </div>
        <select
          value={sortOrder}
          onChange={(e) => setSortOrder(e.target.value as 'asc' | 'desc')}
          className="px-3 py-2 border rounded-lg bg-white"
        >
          <option value="asc">A-Z</option>
          <option value="desc">Z-A</option>
        </select>
      </div>

      {loading ? (
        <Spinner />
      ) : artistas.length === 0 ? (
        <div className="text-center py-12">
          <div className="text-6xl mb-4">🎵</div>
          {search ? (
            <>
              <p className="text-gray-500 mb-2">Nenhum resultado para "{search}"</p>
              <p className="text-gray-400 text-sm mb-4">Tente outro termo de busca</p>
              <Button variant="secondary" onClick={handleClearSearch}>
                Limpar busca
              </Button>
            </>
          ) : (
            <>
              <p className="text-gray-500 mb-4">Sua coleção está vazia. Que tal adicionar seu primeiro artista?</p>
              <Button onClick={() => handleOpenModal()}>
                Adicionar primeiro artista
              </Button>
            </>
          )}
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {artistas.map((artista, index) => (
              <Card
                key={artista.id}
                onClick={() => navigate(`/artistas/${artista.id}`)}
                className="hover:border-blue-500 border-2 border-transparent"
                stagger={index + 1}
              >
                <div className="flex justify-between items-start">
                  <div>
                    <h3 className="text-lg font-semibold">{artista.nome}</h3>
                    <p className="text-gray-600">
                      {artista.quantidadeAlbuns} {artista.quantidadeAlbuns === 1 ? 'álbum' : 'álbuns'}
                    </p>
                  </div>
                  <button
                    onClick={(e) => handleEditClick(e, artista)}
                    className="p-1.5 text-gray-400 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                    title="Editar artista"
                  >
                    <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" />
                    </svg>
                  </button>
                </div>
              </Card>
            ))}
          </div>

          <Pagination
            currentPage={currentPage}
            totalPages={totalPages}
            onPageChange={loadArtistas}
          />
        </>
      )}
    </div>
  );
};
