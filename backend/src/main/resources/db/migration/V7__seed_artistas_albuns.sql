-- Seed de Artistas (com IDs explícitos para garantir referências corretas)
INSERT INTO artista (id, nome) VALUES
    (1, 'Pink Floyd'),
    (2, 'The Beatles'),
    (3, 'Led Zeppelin'),
    (4, 'Queen'),
    (5, 'Legião Urbana'),
    (6, 'Chico Buarque'),
    (7, 'Tom Jobim'),
    (8, 'Elis Regina'),
    (9, 'Nirvana'),
    (10, 'Radiohead');

-- Atualiza a sequence para evitar conflitos futuros
SELECT setval('artista_id_seq', (SELECT MAX(id) FROM artista));

-- Seed de Álbuns

-- Pink Floyd
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('The Dark Side of the Moon', 1, 1973),
    ('The Wall', 1, 1979),
    ('Wish You Were Here', 1, 1975),
    ('Animals', 1, 1977);

-- The Beatles
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('Abbey Road', 2, 1969),
    ('Sgt. Peppers Lonely Hearts Club Band', 2, 1967),
    ('Revolver', 2, 1966),
    ('The White Album', 2, 1968);

-- Led Zeppelin
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('Led Zeppelin IV', 3, 1971),
    ('Physical Graffiti', 3, 1975),
    ('Houses of the Holy', 3, 1973);

-- Queen
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('A Night at the Opera', 4, 1975),
    ('News of the World', 4, 1977),
    ('The Game', 4, 1980),
    ('Innuendo', 4, 1991);

-- Legião Urbana
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('Dois', 5, 1986),
    ('Que País É Este', 5, 1987),
    ('As Quatro Estações', 5, 1989),
    ('V', 5, 1991);

-- Chico Buarque
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('Construção', 6, 1971),
    ('Chico Buarque de Hollanda', 6, 1966),
    ('Caravanas', 6, 2017);

-- Tom Jobim
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('Wave', 7, 1967),
    ('Stone Flower', 7, 1970),
    ('Elis e Tom', 7, 1974);

-- Elis Regina
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('Falso Brilhante', 8, 1976),
    ('Elis', 8, 1972),
    ('Essa Mulher', 8, 1979);

-- Nirvana
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('Nevermind', 9, 1991),
    ('In Utero', 9, 1993),
    ('MTV Unplugged in New York', 9, 1994);

-- Radiohead
INSERT INTO album (nome, artista_id, ano_lancamento) VALUES
    ('OK Computer', 10, 1997),
    ('Kid A', 10, 2000),
    ('In Rainbows', 10, 2007),
    ('A Moon Shaped Pool', 10, 2016);

-- Atualiza a sequence de álbuns também
SELECT setval('album_id_seq', (SELECT MAX(id) FROM album));
