import api from '../api';
import type { Artista, Page } from '../../types';

interface ArtistaRequest {
  nome: string;
}

export const ArtistaFacade = {
  async listar(page = 0, size = 10, nome?: string, sort = 'nome,asc'): Promise<Page<Artista>> {
    const params = new URLSearchParams({
      page: String(page),
      size: String(size),
      sort,
    });
    if (nome) params.append('nome', nome);

    const response = await api.get<Page<Artista>>(`/artistas?${params}`);
    return response.data;
  },

  async buscarPorId(id: number): Promise<Artista> {
    const response = await api.get<Artista>(`/artistas/${id}`);
    return response.data;
  },

  async criar(data: ArtistaRequest): Promise<Artista> {
    const response = await api.post<Artista>('/artistas', data);
    return response.data;
  },

  async atualizar(id: number, data: ArtistaRequest): Promise<Artista> {
    const response = await api.put<Artista>(`/artistas/${id}`, data);
    return response.data;
  },

  async deletar(id: number): Promise<void> {
    await api.delete(`/artistas/${id}`);
  },
};
