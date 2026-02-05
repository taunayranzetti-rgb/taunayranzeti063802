import { BehaviorSubject } from 'rxjs';
import type { Artista } from '../types';

interface ArtistaState {
  artistas: Artista[];
  loading: boolean;
  totalPages: number;
  currentPage: number;
}

const initialState: ArtistaState = {
  artistas: [],
  loading: false,
  totalPages: 0,
  currentPage: 0,
};

const artistaSubject = new BehaviorSubject<ArtistaState>(initialState);

export const artistaStore = {
  state$: artistaSubject.asObservable(),

  getState: () => artistaSubject.getValue(),

  setLoading: (loading: boolean) => {
    artistaSubject.next({ ...artistaSubject.getValue(), loading });
  },

  setArtistas: (artistas: Artista[], totalPages: number, currentPage: number) => {
    artistaSubject.next({ artistas, loading: false, totalPages, currentPage });
  },

  addArtista: (artista: Artista) => {
    const state = artistaSubject.getValue();
    artistaSubject.next({ ...state, artistas: [artista, ...state.artistas] });
  },

  updateArtista: (artista: Artista) => {
    const state = artistaSubject.getValue();
    const artistas = state.artistas.map((a) => (a.id === artista.id ? artista : a));
    artistaSubject.next({ ...state, artistas });
  },

  removeArtista: (id: number) => {
    const state = artistaSubject.getValue();
    const artistas = state.artistas.filter((a) => a.id !== id);
    artistaSubject.next({ ...state, artistas });
  },
};
