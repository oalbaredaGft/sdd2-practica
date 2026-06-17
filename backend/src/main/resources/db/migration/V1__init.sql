CREATE TABLE artist (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       VARCHAR(200) NOT NULL,
    country    VARCHAR(100) NOT NULL,
    birth_year INTEGER      NOT NULL
);

CREATE INDEX idx_artist_name ON artist (name);

CREATE TABLE genre (
    id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name   VARCHAR(100) NOT NULL,
    decade VARCHAR(10)  NOT NULL
);

CREATE INDEX idx_genre_name ON genre (name);

CREATE TABLE album (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    artist_id    BIGINT REFERENCES artist(id),
    release_year INTEGER      NOT NULL,
    genre_id     BIGINT REFERENCES genre(id)
);

CREATE TABLE song (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    artist_id    BIGINT REFERENCES artist(id),
    album_id     BIGINT REFERENCES album(id),
    release_year INTEGER      NOT NULL,
    genre_id     BIGINT REFERENCES genre(id)
);
