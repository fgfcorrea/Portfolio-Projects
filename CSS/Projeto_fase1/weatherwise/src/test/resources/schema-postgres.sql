DROP TABLE IF EXISTS Auditoria_Consulta;
DROP TABLE IF EXISTS Tempo_localidade;
DROP TABLE IF EXISTS Utilizador;
DROP TABLE IF EXISTS Localidade;

CREATE TABLE Utilizador (
    id_user SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    permissao CHAR(1),
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE Localidade (
    id_localidade SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    latitude DECIMAL(8,5),
    longitude DECIMAL(8,5)
);

CREATE TABLE Tempo_localidade (
    id_condicao SERIAL PRIMARY KEY,
    id_localidade INT NOT NULL REFERENCES Localidade(id_localidade) ON DELETE CASCADE,
    data_registo TIMESTAMP NOT NULL,
    condicao VARCHAR(50) NOT NULL,
    temperatura DECIMAL(5,2),
    ultima_atualizacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_localidade_data UNIQUE (id_localidade, data_registo)
);

CREATE TABLE Auditoria_Consulta (
    id_auditoria SERIAL PRIMARY KEY,
    id_user INT REFERENCES Utilizador(id_user) ON DELETE SET NULL,
    id_localidade INT REFERENCES Localidade(id_localidade) ON DELETE CASCADE,
    data_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);




