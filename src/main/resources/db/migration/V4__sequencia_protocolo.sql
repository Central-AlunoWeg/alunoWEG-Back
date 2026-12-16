CREATE TABLE sequencia_protocolo (
    ano SMALLINT NOT NULL PRIMARY KEY,
    ultimo_numero INT NOT NULL,
    CONSTRAINT ck_sequencia_protocolo_numero
    CHECK (ultimo_numero BETWEEN 1 AND 999999)
);