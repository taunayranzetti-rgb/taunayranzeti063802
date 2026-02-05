import api from '../api';
import type { Album, Imagem, Page } from '../../types';

interface AlbumRequest {
  nome: string;
  anoLancamento?: number;
}

export const AlbumFacade = {
  async listarPorArtista(artistaId: number, page = 0, size = 10): Promise<Page<Album>> {
    const response = await api.get<Page<Album>>(
      `/artistas/${artistaId}/albuns?page=${page}&size=${size}`
    );
    return response.data;
  },

  async buscarPorId(id: number): Promise<Album> {
    const response = await api.get<Album>(`/albuns/${id}`);
    return response.data;
  },

  async criar(artistaId: number, data: AlbumRequest): Promise<Album> {
    const response = await api.post<Album>(`/artistas/${artistaId}/albuns`, data);
    return response.data;
  },

  async atualizar(id: number, data: AlbumRequest): Promise<Album> {
    const response = await api.put<Album>(`/albuns/${id}`, data);
    return response.data;
  },

  async deletar(id: number): Promise<void> {
    await api.delete(`/albuns/${id}`);
  },

  async uploadImagem(albumId: number, file: File): Promise<Imagem> {
    const formData = new FormData();
    formData.append('file', file);

    const response = await api.post<Imagem>(`/albuns/${albumId}/imagens`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },

  async deletarImagem(albumId: number, imagemId: number): Promise<void> {
    await api.delete(`/albuns/${albumId}/imagens/${imagemId}`);
  },
};
