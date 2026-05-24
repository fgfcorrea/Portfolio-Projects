-- ==========================
-- DROP TABLES in correct order
-- ==========================
DROP SCHEMA IF EXISTS bd_old_project_schema CASCADE;
CREATE SCHEMA bd_old_project_schema;

-- ==========================
-- CREATE TABLES
-- ==========================

-- Utilizador
CREATE TABLE Utilizador (
    ID SERIAL PRIMARY KEY,
    Nome VARCHAR(100) NOT NULL,
    Idade INT CHECK (Idade >= 0) NOT NULL,
    Morada VARCHAR(200) NOT NULL,
    Sexo CHAR(1) CHECK (Sexo IN ('M', 'F')) NOT NULL,
    Numero_Utente_Saude VARCHAR(50) UNIQUE NOT NULL,
    Email VARCHAR(100) UNIQUE NOT NULL,
    Telefone VARCHAR(20),
    Password VARCHAR(100) NOT NULL
);

-- Utente
CREATE TABLE Utente (
    Utilizador_ID INT PRIMARY KEY,
    Alergias TEXT,
    Doencas TEXT,
    Diagnosticos TEXT,
    Vacinas TEXT,
    FOREIGN KEY (Utilizador_ID) REFERENCES Utilizador(ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Staff
CREATE TABLE Staff (
    Utilizador_ID INT PRIMARY KEY,
    Funcao VARCHAR(100) NOT NULL,
    Especializacao VARCHAR(100),
    Salario DECIMAL(10,2) CHECK (Salario >= 0) NOT NULL,
    Horario VARCHAR(100) NOT NULL,
    FOREIGN KEY (Utilizador_ID) REFERENCES Utilizador(ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Medicamento
CREATE TABLE Medicamento (
    ID SERIAL PRIMARY KEY,
    Nome VARCHAR(100) NOT NULL UNIQUE,
    Marca VARCHAR(100) NOT NULL,
    Tipo_de_Medicamento VARCHAR(100) NOT NULL,
    Descricao TEXT,
    Validade DATE NOT NULL
);

-- Fornecedor
CREATE TABLE Fornecedor (
    ID SERIAL PRIMARY KEY,
    Nome VARCHAR(100) NOT NULL,
    Morada VARCHAR(200) NOT NULL,
    Contacto VARCHAR(100) NOT NULL
);

-- Inventario
CREATE TABLE Inventario (
    ID SERIAL PRIMARY KEY,
    Nome VARCHAR(100) NOT NULL,
    Quantidade INT CHECK (Quantidade >= 0) NOT NULL,
    Data_Entrega DATE NOT NULL,
    Fornecedor_ID INT,
    Medicamento_ID INT,
    FOREIGN KEY (Fornecedor_ID) REFERENCES Fornecedor(ID)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    FOREIGN KEY (Medicamento_ID) REFERENCES Medicamento(ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Marcacao (Appointments)
CREATE TABLE Marcacao (
    ID SERIAL PRIMARY KEY,
    Data DATE NOT NULL,
    Hora TIME NOT NULL,
    Tipo_Consulta_Exame VARCHAR(100) NOT NULL,
    Estado VARCHAR(50) CHECK (Estado IN ('Agendada', 'Realizada', 'Cancelada')),
    Utente_ID INT NOT NULL REFERENCES Utente(Utilizador_ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    Staff_ID INT NOT NULL REFERENCES Staff(Utilizador_ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT unq_staff_datetime UNIQUE (Staff_ID, Data, Hora),
    CONSTRAINT unq_patient_datetime UNIQUE (Utente_ID, Data, Hora)
);

-- Relatorio_Medico
CREATE TABLE Relatorio_Medico (
    ID SERIAL PRIMARY KEY,
    Data DATE NOT NULL,
    Hora TIME NOT NULL,
    Descricao_Problema TEXT NOT NULL,
    Descricao_Tratamento TEXT NOT NULL,
    Novas_Alergias TEXT,
    Novas_Doencas TEXT,
    Novas_Vacinas TEXT,
    Utente_ID INT REFERENCES Utente(Utilizador_ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    -- UPDATED: Marcacao_ID no longer cascades delete
    Marcacao_ID INT REFERENCES Marcacao(ID)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- NEW: Relatorio_Staff (many-to-many link)
CREATE TABLE Relatorio_Staff (
    Relatorio_ID INT REFERENCES Relatorio_Medico(ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    Staff_ID INT REFERENCES Staff(Utilizador_ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    PRIMARY KEY (Relatorio_ID, Staff_ID)
);

-- Prescricao
CREATE TABLE Prescricao (
    ID SERIAL PRIMARY KEY,
    Utente_ID INT REFERENCES Utente(Utilizador_ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    Medicamento_ID INT REFERENCES Medicamento(ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    Relatorio_Medico_ID INT REFERENCES Relatorio_Medico(ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    Data DATE NOT NULL,
    Quantidade INT NOT NULL CHECK (Quantidade > 0),
    Instrucoes TEXT
);

-- Internamento (Hospitalization)
CREATE TABLE Internamento (
    ID SERIAL PRIMARY KEY,
    Quarto VARCHAR(50) NOT NULL,
    Data_Inicio DATE NOT NULL,
    Data_Fim DATE,
    Utente_ID INT NOT NULL REFERENCES Utente(Utilizador_ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    Staff_ID INT REFERENCES Staff(Utilizador_ID)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- Inventario_acessos
CREATE TABLE Inventario_acessos (
    ID SERIAL PRIMARY KEY,
    Staff_ID INT NOT NULL REFERENCES Staff(Utilizador_ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    Inventario_ID INT NOT NULL REFERENCES Inventario(ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    Quantidade_Tirada INT NOT NULL CHECK (Quantidade_Tirada > 0),
    Data_Acesso DATE NOT NULL DEFAULT CURRENT_DATE
);

-- ==========================
-- TRIGGER FUNCTIONS
-- ==========================

-- Sync Inventario names with Medicamento
CREATE OR REPLACE FUNCTION inventario_sync_with_medicamento()
RETURNS TRIGGER AS $$
DECLARE
    m_nome VARCHAR;
BEGIN
    IF NEW.Medicamento_ID IS NOT NULL THEN
        SELECT Nome INTO m_nome
        FROM Medicamento
        WHERE ID = NEW.Medicamento_ID;

        IF NOT FOUND THEN
            RAISE EXCEPTION 'Medicamento with ID % does not exist', NEW.Medicamento_ID;
        END IF;

        NEW.Nome := m_nome;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Update Utente from Relatorio_Medico
CREATE OR REPLACE FUNCTION update_utente_from_relatorio()
RETURNS TRIGGER AS $$
DECLARE
    existing_list TEXT[];
    new_items TEXT[];
    item TEXT;
BEGIN
    -- Diagnosticos
    IF NEW.Descricao_Problema IS NOT NULL THEN
        existing_list := string_to_array(COALESCE((SELECT Diagnosticos FROM Utente WHERE Utilizador_ID = NEW.Utente_ID),''), '; ');
        new_items := string_to_array(NEW.Descricao_Problema, '; ');
        FOREACH item IN ARRAY new_items LOOP
            IF NOT item = ANY(existing_list) THEN
                existing_list := array_append(existing_list, item);
            END IF;
        END LOOP;
        UPDATE Utente SET Diagnosticos = array_to_string(existing_list, '; ') WHERE Utilizador_ID = NEW.Utente_ID;
    END IF;

    -- Alergias
    IF NEW.Novas_Alergias IS NOT NULL THEN
        existing_list := string_to_array(COALESCE((SELECT Alergias FROM Utente WHERE Utilizador_ID = NEW.Utente_ID),''), '; ');
        new_items := string_to_array(NEW.Novas_Alergias, '; ');
        FOREACH item IN ARRAY new_items LOOP
            IF NOT item = ANY(existing_list) THEN
                existing_list := array_append(existing_list, item);
            END IF;
        END LOOP;
        UPDATE Utente SET Alergias = array_to_string(existing_list, '; ') WHERE Utilizador_ID = NEW.Utente_ID;
    END IF;

    -- Doencas
    IF NEW.Novas_Doencas IS NOT NULL THEN
        existing_list := string_to_array(COALESCE((SELECT Doencas FROM Utente WHERE Utilizador_ID = NEW.Utente_ID),''), '; ');
        new_items := string_to_array(NEW.Novas_Doencas, '; ');
        FOREACH item IN ARRAY new_items LOOP
            IF NOT item = ANY(existing_list) THEN
                existing_list := array_append(existing_list, item);
            END IF;
        END LOOP;
        UPDATE Utente SET Doencas = array_to_string(existing_list, '; ') WHERE Utilizador_ID = NEW.Utente_ID;
    END IF;

    -- Vacinas
    IF NEW.Novas_Vacinas IS NOT NULL THEN
        existing_list := string_to_array(COALESCE((SELECT Vacinas FROM Utente WHERE Utilizador_ID = NEW.Utente_ID),''), '; ');
        new_items := string_to_array(NEW.Novas_Vacinas, '; ');
        FOREACH item IN ARRAY new_items LOOP
            IF NOT item = ANY(existing_list) THEN
                existing_list := array_append(existing_list, item);
            END IF;
        END LOOP;
        UPDATE Utente SET Vacinas = array_to_string(existing_list, '; ') WHERE Utilizador_ID = NEW.Utente_ID;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Subtract quantity from Inventario on access
CREATE OR REPLACE FUNCTION inventario_subtract_quantity()
RETURNS TRIGGER AS $$
DECLARE
    current_qty INT;
BEGIN
    SELECT Quantidade INTO current_qty FROM Inventario WHERE ID = NEW.Inventario_ID;

    IF current_qty IS NULL THEN
        RAISE EXCEPTION 'Inventario with ID % does not exist', NEW.Inventario_ID;
    END IF;

    IF current_qty < NEW.Quantidade_Tirada THEN
        RAISE EXCEPTION 'Not enough quantity in inventory. Current: %, Requested: %', current_qty, NEW.Quantidade_Tirada;
    END IF;

    UPDATE Inventario
    SET Quantidade = Quantidade - NEW.Quantidade_Tirada
    WHERE ID = NEW.Inventario_ID;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Set default Estado for Marcacao
CREATE OR REPLACE FUNCTION set_default_estado_marcacao()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.Estado IS NULL THEN
        NEW.Estado := 'Agendada';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Ensure medical report can only be created for Agendada appointment
CREATE OR REPLACE FUNCTION trg_relatorio_update_marcacao_estado()
RETURNS TRIGGER AS $$
DECLARE
    current_estado VARCHAR;
BEGIN
    IF NEW.Marcacao_ID IS NOT NULL THEN
        SELECT Estado INTO current_estado FROM Marcacao WHERE ID = NEW.Marcacao_ID;

        IF current_estado IS NULL THEN
            RAISE EXCEPTION 'Appointment does not exist';
        END IF;

        IF current_estado IN ('Cancelada', 'Realizada') THEN
            RAISE EXCEPTION 'Cannot create a medical report for appointments in state %', current_estado;
        END IF;

        -- Automatically update Estado to Realizada
        UPDATE Marcacao
        SET Estado = 'Realizada'
        WHERE ID = NEW.Marcacao_ID;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Prevent overlapping hospitalizations
CREATE OR REPLACE FUNCTION prevent_overlap_internamento()
RETURNS TRIGGER AS $$
DECLARE
    overlap_count INT;
BEGIN
    -- Only check overlap if Utente_ID, Data_Inicio or Data_Fim changes
    IF NEW.Utente_ID <> OLD.Utente_ID
       OR NEW.Data_Inicio <> OLD.Data_Inicio
       OR NEW.Data_Fim <> OLD.Data_Fim
       OR TG_OP = 'INSERT' THEN

        SELECT COUNT(*) INTO overlap_count
        FROM Internamento
        WHERE Utente_ID = NEW.Utente_ID
          AND (Data_Fim IS NULL OR Data_Fim >= NEW.Data_Inicio)
          AND Data_Inicio <= COALESCE(NEW.Data_Fim, '9999-12-31'::DATE);

        IF overlap_count > 0 THEN
            RAISE EXCEPTION 'Patient % already has an overlapping hospitalization', NEW.Utente_ID;
        END IF;

    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Automatically link staff to report
CREATE OR REPLACE FUNCTION trg_link_staff_to_relatorio()
RETURNS TRIGGER AS $$
DECLARE
    v_staff_id INT;
BEGIN
    IF NEW.Marcacao_ID IS NOT NULL THEN
        SELECT m.Staff_ID INTO v_staff_id
        FROM Marcacao m
        WHERE m.ID = NEW.Marcacao_ID;

        IF v_staff_id IS NULL THEN
            RAISE EXCEPTION 'No staff found for appointment %', NEW.Marcacao_ID;
        END IF;

        INSERT INTO Relatorio_Staff (Relatorio_ID, Staff_ID)
        VALUES (NEW.ID, v_staff_id)
        ON CONFLICT DO NOTHING;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ==========================
-- TRIGGERS
-- ==========================

CREATE TRIGGER trg_inventario_sync_medicamento
BEFORE INSERT OR UPDATE ON Inventario
FOR EACH ROW
EXECUTE FUNCTION inventario_sync_with_medicamento();

CREATE TRIGGER trg_update_utente
AFTER INSERT ON Relatorio_Medico
FOR EACH ROW
EXECUTE FUNCTION update_utente_from_relatorio();

CREATE TRIGGER trg_inventario_subtract_quantity
AFTER INSERT ON Inventario_acessos
FOR EACH ROW
EXECUTE FUNCTION inventario_subtract_quantity();

CREATE TRIGGER trg_default_estado
BEFORE INSERT ON Marcacao
FOR EACH ROW
EXECUTE FUNCTION set_default_estado_marcacao();

CREATE TRIGGER trg_relatorio_marcacao_estado
AFTER INSERT ON Relatorio_Medico
FOR EACH ROW
EXECUTE FUNCTION trg_relatorio_update_marcacao_estado();

CREATE TRIGGER trg_prevent_overlap_internamento
BEFORE INSERT OR UPDATE ON Internamento
FOR EACH ROW
EXECUTE FUNCTION prevent_overlap_internamento();

DROP TRIGGER IF EXISTS trg_link_staff_after_relatorio ON Relatorio_Medico;

CREATE TRIGGER trg_link_staff_after_relatorio
AFTER INSERT ON Relatorio_Medico
FOR EACH ROW
EXECUTE FUNCTION trg_link_staff_to_relatorio();

