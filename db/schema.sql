DROP TABLE IF EXISTS runs CASCADE;
DROP TABLE IF EXISTS utilizatori CASCADE;
DROP TYPE  IF EXISTS rol_enum CASCADE;


CREATE TYPE rol_enum AS ENUM ('JUCATOR', 'MODERATOR', 'ADMIN');


CREATE TABLE utilizatori (
    id             BIGSERIAL PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    email          VARCHAR(100) NOT NULL UNIQUE,
    parola_hash    VARCHAR(255) NOT NULL,
    rol            rol_enum     NOT NULL DEFAULT 'JUCATOR',
    tara           VARCHAR(10),
    avatar_path    VARCHAR(255),
    remember_token VARCHAR(64),
    creat_la       TIMESTAMP    NOT NULL DEFAULT NOW(),
    actualizat     TIMESTAMP    NOT NULL DEFAULT NOW()
);


-- Relatie 1:N cu utilizatori (un utilizator are mai multe run-uri)
CREATE TABLE runs (
    id             BIGSERIAL PRIMARY KEY,
    utilizator_id  BIGINT       NOT NULL,
    joc            VARCHAR(100) NOT NULL,
    categorie      VARCHAR(50)  NOT NULL,
    timp_secunde   INTEGER      NOT NULL CHECK (timp_secunde > 0),
    timp_formatat  VARCHAR(20)  NOT NULL,
    platforma      VARCHAR(30),
    link_video     VARCHAR(500),
    observatii     TEXT,
    verificat      BOOLEAN      NOT NULL DEFAULT FALSE,
    creat_la       TIMESTAMP    NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_runs_utilizatori
        FOREIGN KEY (utilizator_id)
        REFERENCES utilizatori(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE INDEX idx_runs_utilizator  ON runs(utilizator_id);
CREATE INDEX idx_runs_joc         ON runs(joc);
CREATE INDEX idx_runs_verificat   ON runs(verificat);
CREATE INDEX idx_runs_timp        ON runs(timp_secunde);


-- Parola pentru toti: "parola123"
INSERT INTO utilizatori (username, email, parola_hash, rol, tara) VALUES
('admin',      'admin@speedrun.ro',    '$2a$12$LQv3c1yqBwlVXDDi5hEuDuGNg0HfxuJZz5R0T7tGl5D5d9GGt1KMG', 'ADMIN',     'ro'),
('moderator1', 'mod@speedrun.ro',      '$2a$12$LQv3c1yqBwlVXDDi5hEuDuGNg0HfxuJZz5R0T7tGl5D5d9GGt1KMG', 'MODERATOR', 'ro'),
('speedgamer', 'player@speedrun.ro',   '$2a$12$LQv3c1yqBwlVXDDi5hEuDuGNg0HfxuJZz5R0T7tGl5D5d9GGt1KMG', 'JUCATOR',   'ro'),
('mario_fan',  'mario@speedrun.ro',    '$2a$12$LQv3c1yqBwlVXDDi5hEuDuGNg0HfxuJZz5R0T7tGl5D5d9GGt1KMG', 'JUCATOR',   'us');

INSERT INTO runs (utilizator_id, joc, categorie, timp_secunde, timp_formatat, platforma, link_video, verificat) VALUES
(3, 'Super Mario Bros',    'Any%',    299,  '4:59',   'NES',    'https://youtube.com/watch?v=demo1', TRUE),
(3, 'The Legend of Zelda', 'Any%',    1830, '30:30',  'NES',    'https://youtube.com/watch?v=demo2', TRUE),
(3, 'Hollow Knight',       'Any%',    2820, '47:00',  'PC',     'https://youtube.com/watch?v=demo3', FALSE),
(1, 'Celeste',             'Any%',    2160, '36:00',  'PC',     'https://youtube.com/watch?v=demo4', TRUE),
(2, 'Super Mario 64',      '16 Star', 540,  '9:00',   'N64',    'https://youtube.com/watch?v=demo5', TRUE),
(4, 'Super Mario Bros',    'Any%',    312,  '5:12',   'NES',    'https://youtube.com/watch?v=demo6', TRUE),
(4, 'Celeste',             '100%',    9300, '2:35:00','PC',     NULL,                                FALSE);
