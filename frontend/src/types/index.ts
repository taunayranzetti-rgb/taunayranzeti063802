export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface Artista {
  id: number;
  nome: string;
  quantidadeAlbuns: number;
  createdAt: string;
}

export interface Album {
  id: number;
  nome: string;
  anoLancamento?: number;
  artistaId: number;
  artistaNome: string;
  imagens: Imagem[];
  createdAt: string;
}

export interface Imagem {
  id: number;
  url: string;
  nomeOriginal: string;
  createdAt: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface WebSocketMessage {
  type: string;
  albumId: number;
  albumNome: string;
  artistaNome: string;
  timestamp: string;
}
