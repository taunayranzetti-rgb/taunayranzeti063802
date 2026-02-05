import { useEffect, useState, type FormEvent, type ChangeEvent } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Button } from '../../components/ui/Button';
import { Card } from '../../components/ui/Card';
import { Input } from '../../components/ui/Input';
import { Spinner } from '../../components/ui/Spinner';
import { Modal } from '../../components/ui/Modal';
import { ConfirmModal } from '../../components/ui/ConfirmModal';
import { ArtistaFacade } from '../../services/facades/ArtistaFacade';
import { AlbumFacade } from '../../services/facades/AlbumFacade';
import type { Artista, Album } from '../../types';

export const ArtistaDetalhePage = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [artista, setArtista] = useState<Artista | null>(null);
  const [albuns, setAlbuns] = useState<Album[]>([]);
  const [loading, setLoading] = useState(true);
  const [deleteModalOpen, setDeleteModalOpen] = useState(false);
  const [albumToDelete, setAlbumToDelete] = useState<Album | null>(null);
  const [deleting, setDeleting] = useState(false);

  // Artist edit modal state
  const [artistaModalOpen, setArtistaModalOpen] = useState(false);
  const [artistaNome, setArtistaNome] = useState('');
  const [savingArtista, setSavingArtista] = useState(false);
  const [artistaError, setArtistaError] = useState('');

  // Album modal state
  const [albumModalOpen, setAlbumModalOpen] = useState(false);
  const [editingAlbum, setEditingAlbum] = useState<Album | null>(null);
  const [albumNome, setAlbumNome] = useState('');
  const [albumAno, setAlbumAno] = useState('');
  const [albumFile, setAlbumFile] = useState<File | null>(null);
  const [albumPreviewUrl, setAlbumPreviewUrl] = useState<string | null>(null);
  const [savingAlbum, setSavingAlbum] = useState(false);
  const [albumError, setAlbumError] = useState('');

  useEffect(() => {
    const loadData = async () => {
      if (!id) return;

      try {
        const [artistaData, albunsData] = await Promise.all([
          ArtistaFacade.buscarPorId(Number(id)),
          AlbumFacade.listarPorArtista(Number(id)),
        ]);
        setArtista(artistaData);
        setAlbuns(albunsData.content);
      } catch (error) {
        console.error('Erro ao carregar dados:', error);
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, [id]);

  const handleDeleteClick = (e: React.MouseEvent, album: Album) => {
    e.stopPropagation(); // Prevent card click navigation
    setAlbumToDelete(album);
    setDeleteModalOpen(true);
  };

  const handleDeleteConfirm = async () => {
    if (!albumToDelete) return;

    setDeleting(true);
    try {
      await AlbumFacade.deletar(albumToDelete.id);
      setAlbuns(albuns.filter((a) => a.id !== albumToDelete.id));
      setDeleteModalOpen(false);
      setAlbumToDelete(null);
    } catch (error) {
      console.error('Erro ao deletar álbum:', error);
    } finally {
      setDeleting(false);
    }
  };

  // Artist modal handlers
  const handleOpenArtistaModal = () => {
    if (artista) {
      setArtistaNome(artista.nome);
      setArtistaError('');
      setArtistaModalOpen(true);
    }
  };

  const handleCloseArtistaModal = () => {
    setArtistaModalOpen(false);
    setArtistaNome('');
    setArtistaError('');
  };

  const handleArtistaSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!artista) return;

    setSavingArtista(true);
    setArtistaError('');

    try {
      const updated = await ArtistaFacade.atualizar(artista.id, { nome: artistaNome });
      setArtista(updated);
      handleCloseArtistaModal();
    } catch {
      setArtistaError('Não foi possível atualizar o artista.');
    } finally {
      setSavingArtista(false);
    }
  };

  // Album modal handlers
  const handleOpenAlbumModal = (album?: Album) => {
    if (album) {
      setEditingAlbum(album);
      setAlbumNome(album.nome);
      setAlbumAno(album.anoLancamento?.toString() || '');
      setAlbumPreviewUrl(album.imagens?.[0]?.url || null);
    } else {
      setEditingAlbum(null);
      setAlbumNome('');
      setAlbumAno('');
      setAlbumPreviewUrl(null);
    }
    setAlbumFile(null);
    setAlbumError('');
    setAlbumModalOpen(true);
  };

  const handleCloseAlbumModal = () => {
    setAlbumModalOpen(false);
    setEditingAlbum(null);
    setAlbumNome('');
    setAlbumAno('');
    setAlbumFile(null);
    setAlbumPreviewUrl(null);
    setAlbumError('');
  };

  const handleAlbumFileChange = (e: ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      setAlbumFile(e.target.files[0]);
    }
  };

  const handleAlbumSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!id) return;

    setSavingAlbum(true);
    setAlbumError('');

    try {
      let targetAlbumId: number;

      if (editingAlbum) {
        await AlbumFacade.atualizar(editingAlbum.id, {
          nome: albumNome,
          anoLancamento: albumAno ? Number(albumAno) : undefined,
        });
        targetAlbumId = editingAlbum.id;
      } else {
        const created = await AlbumFacade.criar(Number(id), {
          nome: albumNome,
          anoLancamento: albumAno ? Number(albumAno) : undefined,
        });
        targetAlbumId = created.id;
      }

      if (albumFile) {
        await AlbumFacade.uploadImagem(targetAlbumId, albumFile);
      }

      // Reload albums
      const albunsData = await AlbumFacade.listarPorArtista(Number(id));
      setAlbuns(albunsData.content);
      handleCloseAlbumModal();
    } catch {
      setAlbumError(editingAlbum ? 'Não foi possível atualizar o álbum.' : 'Não foi possível criar o álbum.');
    } finally {
      setSavingAlbum(false);
    }
  };

  const handleEditAlbumClick = (e: React.MouseEvent, album: Album) => {
    e.stopPropagation();
    handleOpenAlbumModal(album);
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center min-h-screen">
        <Spinner />
      </div>
    );
  }

  if (!artista) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="text-center py-12">
          <div className="text-6xl mb-4">🔍</div>
          <p className="text-gray-500 mb-2">Artista não encontrado</p>
          <p className="text-gray-400 text-sm mb-4">Ele pode ter sido removido ou o link está incorreto.</p>
          <Button onClick={() => navigate('/artistas')}>
            Voltar para lista
          </Button>
        </div>
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8 page-transition">
      <div className="flex items-center gap-4 mb-6 animate-fade-in">
        <Button variant="secondary" onClick={() => navigate('/artistas')}>
          ← Voltar
        </Button>
        <h1 className="text-2xl font-bold flex items-center gap-2">
          {artista.nome}
          <button
            onClick={handleOpenArtistaModal}
            className="p-1.5 text-gray-400 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
            title="Editar artista"
          >
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" />
            </svg>
          </button>
        </h1>
        <Button onClick={() => handleOpenAlbumModal()}>
          Adicionar Álbum
        </Button>
      </div>

      {/* Artist Edit Modal */}
      <Modal isOpen={artistaModalOpen} onClose={handleCloseArtistaModal} title="Editar Artista">
        <form onSubmit={handleArtistaSubmit} className="space-y-4">
          <Input
            label="Nome"
            value={artistaNome}
            onChange={(e) => setArtistaNome(e.target.value)}
            placeholder="Nome do artista"
            required
            autoFocus
          />
          {artistaError && (
            <div className="bg-red-50 border border-red-200 rounded-lg p-3">
              <p className="text-red-600 text-sm">{artistaError}</p>
            </div>
          )}
          <div className="flex gap-2 pt-2">
            <Button type="submit" loading={savingArtista} className="flex-1">
              Salvar
            </Button>
            <Button type="button" variant="secondary" onClick={handleCloseArtistaModal}>
              Cancelar
            </Button>
          </div>
        </form>
      </Modal>

      {/* Album Create/Edit Modal */}
      <Modal isOpen={albumModalOpen} onClose={handleCloseAlbumModal} title={editingAlbum ? 'Editar Álbum' : 'Novo Álbum'}>
        <form onSubmit={handleAlbumSubmit} className="space-y-4">
          <Input
            label="Nome"
            value={albumNome}
            onChange={(e) => setAlbumNome(e.target.value)}
            placeholder="Nome do álbum"
            required
            autoFocus
          />
          <Input
            label="Ano de Lançamento"
            type="number"
            value={albumAno}
            onChange={(e) => setAlbumAno(e.target.value)}
            placeholder="Ex: 2024"
          />
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Capa do Álbum
            </label>
            {(albumPreviewUrl || albumFile) && (
              <div className="mb-3">
                <img
                  src={albumFile ? URL.createObjectURL(albumFile) : albumPreviewUrl!}
                  alt="Capa"
                  className="w-24 h-24 object-cover rounded-lg border"
                />
                <p className="text-xs text-gray-500 mt-1">
                  {albumFile ? 'Nova capa (será salva)' : 'Capa atual'}
                </p>
              </div>
            )}
            <input
              type="file"
              accept="image/*"
              onChange={handleAlbumFileChange}
              className="w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-medium file:bg-blue-50 file:text-blue-700 hover:file:bg-blue-100"
            />
          </div>
          {albumError && (
            <div className="bg-red-50 border border-red-200 rounded-lg p-3">
              <p className="text-red-600 text-sm">{albumError}</p>
            </div>
          )}
          <div className="flex gap-2 pt-2">
            <Button type="submit" loading={savingAlbum} className="flex-1">
              {editingAlbum ? 'Salvar' : 'Criar'}
            </Button>
            <Button type="button" variant="secondary" onClick={handleCloseAlbumModal}>
              Cancelar
            </Button>
          </div>
        </form>
      </Modal>

      <h2 className="text-xl font-semibold mb-4 animate-fade-in">Álbuns ({albuns.length})</h2>

      {albuns.length === 0 ? (
        <div className="text-center py-12">
          <div className="text-6xl mb-4">💿</div>
          <p className="text-gray-500 mb-4">Este artista ainda não tem álbuns.</p>
          <Button onClick={() => handleOpenAlbumModal()}>
            Adicionar primeiro álbum
          </Button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {albuns.map((album, index) => (
            <Card
              key={album.id}
              onClick={() => handleOpenAlbumModal(album)}
              className="hover:border-blue-500 border-2 border-transparent"
              stagger={index + 1}
            >
              <div className="aspect-square bg-gray-200 rounded-lg mb-3 overflow-hidden">
                {album.imagens.length > 0 ? (
                  <img
                    src={album.imagens[0].url}
                    alt={album.nome}
                    className="w-full h-full object-cover"
                    loading="lazy"
                  />
                ) : (
                  <div className="w-full h-full flex items-center justify-center text-gray-400">
                    <div className="text-center">
                      <div className="text-4xl mb-2">🖼️</div>
                      <span className="text-sm">Sem capa</span>
                    </div>
                  </div>
                )}
              </div>
              <div className="flex justify-between items-start">
                <div>
                  <h3 className="font-semibold">{album.nome}</h3>
                  {album.anoLancamento && (
                    <p className="text-gray-600 text-sm">{album.anoLancamento}</p>
                  )}
                </div>
                <div className="flex gap-1">
                  <button
                    onClick={(e) => handleEditAlbumClick(e, album)}
                    className="text-gray-400 hover:text-blue-500 transition-colors p-1"
                    title="Editar álbum"
                  >
                    <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" />
                    </svg>
                  </button>
                  <button
                    onClick={(e) => handleDeleteClick(e, album)}
                    className="text-gray-400 hover:text-red-500 transition-colors p-1"
                    title="Excluir álbum"
                  >
                    <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                    </svg>
                  </button>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      <ConfirmModal
        isOpen={deleteModalOpen}
        onClose={() => {
          setDeleteModalOpen(false);
          setAlbumToDelete(null);
        }}
        onConfirm={handleDeleteConfirm}
        title="Excluir álbum?"
        message={`Tem certeza que deseja excluir "${albumToDelete?.nome}"? Esta ação não pode ser desfeita.`}
        confirmText="Excluir"
        cancelText="Cancelar"
        variant="danger"
        loading={deleting}
      />
    </div>
  );
};
