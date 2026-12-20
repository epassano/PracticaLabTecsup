CREATE TABLE autores (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    nacionalidad VARCHAR(60)  NOT NULL
);

CREATE TABLE libros (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo           VARCHAR(120)  NOT NULL,
    isbn             VARCHAR(13)   NOT NULL UNIQUE,
    anio_publicacion INT           NOT NULL,
    precio           DECIMAL(10,2) NOT NULL,
    autor_id         BIGINT        NOT NULL,
    FOREIGN KEY (autor_id) REFERENCES autores (id)
);

INSERT INTO autores (nombre, nacionalidad) VALUES
    ('Mario Vargas Llosa', 'Peruana'),
    ('Gabriel García Márquez', 'Colombiana'),
    ('Isabel Allende', 'Chilena');

INSERT INTO libros (titulo, isbn, anio_publicacion, precio, autor_id) VALUES
    ('La ciudad y los perros',            '9788420471839', 1963, 59.90, 1),
    ('Conversación en La Catedral',       '9788420471846', 1969, 79.90, 1),
    ('La fiesta del Chivo',               '9788420471853', 2000, 69.90, 1),
    ('Cien años de soledad',              '9788497592208', 1967, 74.90, 2),
    ('El amor en los tiempos del cólera', '9788497592451', 1985, 64.90, 2),
    ('Crónica de una muerte anunciada',   '9788497592437', 1981, 49.90, 2),
    ('La casa de los espíritus',          '9788401352836', 1982, 69.90, 3),
    ('Paula',                             '9788401352850', 1994, 54.90, 3);
