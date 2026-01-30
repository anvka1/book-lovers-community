-- Dane startowe (opcjonalne)

INSERT INTO authors (name)
VALUES ('Andrzej Sapkowski')
    ON CONFLICT DO NOTHING;

INSERT INTO authors(name)
VALUES ('J.K. Rowling')
    ON CONFLICT DO NOTHING;
