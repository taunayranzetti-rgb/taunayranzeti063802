CREATE TABLE album (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    artista_id BIGINT NOT NULL REFERENCES artista(id) ON DELETE CASCADE,
    ano_lancamento INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_album_artista ON album(artista_id);
CREATE INDEX idx_album_nome ON album(nome);
