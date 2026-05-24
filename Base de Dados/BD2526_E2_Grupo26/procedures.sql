-- ==========================
-- DROP FUNCTIONS
-- ==========================

DROP FUNCTION IF EXISTS take_inventory_item(INT, INT, INT);
DROP FUNCTION IF EXISTS get_my_info(VARCHAR, VARCHAR);
DROP FUNCTION IF EXISTS make_appointment_auto_staff(INT, DATE, TIME, VARCHAR);
DROP FUNCTION IF EXISTS add_or_update_inventory_item(VARCHAR, INT, INT);
DROP FUNCTION IF EXISTS change_internamento_staff(INT, INT);

-- ==========================
-- CREATE FUNCTIONS
-- ==========================

-- 1. Employee takes inventory item
CREATE OR REPLACE FUNCTION take_inventory_item(
    p_staff_id INT,
    p_inventario_id INT,
    p_quantity INT
)
RETURNS VOID AS $$
DECLARE
    current_qty INT;
BEGIN
    -- Check if staff exists
    IF NOT EXISTS (SELECT 1 FROM Staff WHERE Utilizador_ID = p_staff_id) THEN
        RAISE EXCEPTION 'Staff with ID % does not exist', p_staff_id;
    END IF;

    -- Check if inventory item exists
    IF NOT EXISTS (SELECT 1 FROM Inventario WHERE ID = p_inventario_id) THEN
        RAISE EXCEPTION 'Inventory item with ID % does not exist', p_inventario_id;
    END IF;

    -- Insert into Inventario_acessos (trigger will update inventory)
    INSERT INTO Inventario_acessos (Staff_ID, Inventario_ID, Quantidade_Tirada)
    VALUES (p_staff_id, p_inventario_id, p_quantity);

END;
$$ LANGUAGE plpgsql;

-- 2. Retrieve user information if email/password match
CREATE OR REPLACE FUNCTION get_my_info(p_email VARCHAR, p_password VARCHAR)
RETURNS TABLE (
    id INT,
    nome VARCHAR,
    idade INT,
    morada VARCHAR,
    sexo CHAR(1),
    numero_utente_saude VARCHAR,
    email VARCHAR,
    telefone VARCHAR
) AS $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM Utilizador u
        WHERE u.Email = p_email
          AND u.Password = p_password
    ) THEN
        RETURN QUERY
        SELECT u.ID, u.Nome, u.Idade, u.Morada, u.Sexo, u.Numero_Utente_Saude, u.Email, u.Telefone
        FROM Utilizador u
        WHERE u.Email = p_email
          AND u.Password = p_password;
    ELSE
        RAISE NOTICE 'Incorrect email or password';
        RETURN;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- 3. Make appointment with auto-assigned available staff
CREATE OR REPLACE FUNCTION make_appointment_auto_staff(
    p_utente_id INT,
    p_data DATE,
    p_hora TIME,
    p_tipo_consulta VARCHAR
)
RETURNS VOID AS $$
DECLARE
    v_staff_id INT;
BEGIN
    -- Find a staff member who is free at this date/time
    SELECT s.Utilizador_ID
    INTO v_staff_id
    FROM Staff s
    WHERE NOT EXISTS (
        SELECT 1
        FROM Marcacao m
        WHERE m.Staff_ID = s.Utilizador_ID
          AND m.Data = p_data
          AND m.Hora = p_hora
    )
    ORDER BY random()  -- pick a random available staff
    LIMIT 1;

    IF v_staff_id IS NULL THEN
        RAISE NOTICE 'No staff available at this date/time';
        RETURN;
    END IF;

    -- Insert the appointment
    INSERT INTO Marcacao (Data, Hora, Tipo_Consulta_Exame, Estado, Utente_ID, Staff_ID)
    VALUES (p_data, p_hora, p_tipo_consulta, 'Agendada', p_utente_id, v_staff_id);

    RAISE NOTICE 'Appointment scheduled with staff ID %', v_staff_id;
END;
$$ LANGUAGE plpgsql;

-- 4. Add or update inventory item
CREATE OR REPLACE FUNCTION add_or_update_inventory_item(
    p_nome VARCHAR,
    p_quantidade INT,
    p_fornecedor_id INT
)
RETURNS TABLE (
    item_id INT,
    item_nome VARCHAR,
    item_quantidade INT,
    item_medicamento_id INT
) AS $$
DECLARE
    v_medicamento_id INT;
    v_existing_id INT;
BEGIN
    -- Prevent negative or zero quantity
    IF p_quantidade <= 0 THEN
        RAISE EXCEPTION 'Quantity must be greater than 0. Provided: %', p_quantidade;
    END IF;

    -- Check if the name matches a Medicamento
    SELECT ID INTO v_medicamento_id
    FROM Medicamento
    WHERE Nome = p_nome
    LIMIT 1;

    -- Check if an item with the same name & medicamento already exists
    SELECT ID INTO v_existing_id
    FROM Inventario
    WHERE Nome = p_nome
      AND COALESCE(Medicamento_ID, -1) = COALESCE(v_medicamento_id, -1)
    LIMIT 1;

    IF v_existing_id IS NOT NULL THEN
        -- Update existing item quantity
        UPDATE Inventario
        SET Quantidade = Quantidade + p_quantidade
        WHERE ID = v_existing_id;

        RETURN QUERY
        SELECT i.ID, i.Nome, i.Quantidade, i.Medicamento_ID
        FROM Inventario i
        WHERE i.ID = v_existing_id;
    ELSE
        -- Insert new inventory item with current date as Data_Entrega
        RETURN QUERY
        INSERT INTO Inventario (Nome, Quantidade, Fornecedor_ID, Medicamento_ID, Data_Entrega)
        VALUES (p_nome, p_quantidade, p_fornecedor_id, v_medicamento_id, CURRENT_DATE)
        RETURNING ID, Nome, Quantidade, Medicamento_ID;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- 5. Change staff assigned to an internamento
CREATE OR REPLACE FUNCTION change_internamento_staff(
    p_internamento_id INT,
    p_new_staff_id INT
)
RETURNS TABLE (
    internamento_id INT,
    quarto VARCHAR,
    data_inicio DATE,
    data_fim DATE,
    utente_id INT,
    staff_id INT
) AS $$
DECLARE
    v_exists INT;
    v_overlap_count INT;
    v_start DATE;
    v_end DATE;
BEGIN
    -- Check if the Internamento exists and get its dates
    SELECT i.Data_Inicio, i.Data_Fim INTO v_start, v_end
    FROM Internamento i
    WHERE i.ID = p_internamento_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Internamento with ID % does not exist', p_internamento_id;
    END IF;

    -- Check if the new staff exists
    SELECT 1 INTO v_exists
    FROM Staff s
    WHERE s.Utilizador_ID = p_new_staff_id;

    IF v_exists IS NULL THEN
        RAISE EXCEPTION 'Staff with ID % does not exist', p_new_staff_id;
    END IF;

    -- Check for overlapping internamentos for the new staff
    SELECT COUNT(*) INTO v_overlap_count
    FROM Internamento i
    WHERE i.Staff_ID = p_new_staff_id
      AND i.ID <> p_internamento_id
      AND (i.Data_Fim IS NULL OR i.Data_Fim >= v_start)
      AND i.Data_Inicio <= COALESCE(v_end, '9999-12-31'::DATE);

    IF v_overlap_count > 0 THEN
        RAISE EXCEPTION 'Staff ID % has overlapping internamento(s)', p_new_staff_id;
    END IF;

    -- Update the staff for the internamento
    UPDATE Internamento
    SET Staff_ID = p_new_staff_id
    WHERE ID = p_internamento_id;

    -- Return the updated internamento
    RETURN QUERY
    SELECT *
    FROM Internamento
    WHERE ID = p_internamento_id;
END;
$$ LANGUAGE plpgsql;



CREATE OR REPLACE VIEW view_recent_inventario_acessos AS
SELECT
    Inventario_acessos.ID AS acesso_id,
    Inventario_acessos.Staff_ID,
    Inventario_acessos.Inventario_ID,
    Inventario.Nome AS item_nome,
    Inventario_acessos.Quantidade_Tirada,
    Inventario_acessos.Data_Acesso
FROM Inventario_acessos
JOIN Inventario ON Inventario.ID = Inventario_acessos.Inventario_ID;

CREATE OR REPLACE VIEW view_marcacoes_utente1 AS
SELECT
    Marcacao.ID AS Marcacao_ID,
    Marcacao.Data,
    Marcacao.Hora,
    Marcacao.Tipo_Consulta_Exame,
    Marcacao.Estado,
    UtenteUser.Nome AS Utente_Nome,
    UtenteUser.Numero_Utente_Saude AS Utente_Numero,
    StaffUser.Nome AS Staff_Nome,
    Staff.Funcao AS Staff_Funcao
FROM Marcacao
JOIN Utente ON Marcacao.Utente_ID = Utente.Utilizador_ID
JOIN Utilizador AS UtenteUser ON Utente.Utilizador_ID = UtenteUser.ID
JOIN Staff ON Marcacao.Staff_ID = Staff.Utilizador_ID
JOIN Utilizador AS StaffUser ON Staff.Utilizador_ID = StaffUser.ID
WHERE Utente.Utilizador_ID = 1
ORDER BY Marcacao.Data, Marcacao.Hora;

CREATE OR REPLACE VIEW view_internamento_1 AS
SELECT
    Internamento.ID AS Internamento_ID,
    Internamento.Data_Inicio,
    Internamento.Data_Fim,
    Internamento.Quarto,
    UtenteUser.ID AS Utente_ID,
    UtenteUser.Nome AS Utente_Nome,
    StaffUser.ID AS Staff_ID,
    StaffUser.Nome AS Staff_Nome,
    Staff.Funcao AS Staff_Funcao,
    Staff.Especializacao AS Staff_Especializacao
FROM Internamento
JOIN Utente ON Internamento.Utente_ID = Utente.Utilizador_ID
JOIN Utilizador AS UtenteUser ON Utente.Utilizador_ID = UtenteUser.ID
LEFT JOIN Staff ON Internamento.Staff_ID = Staff.Utilizador_ID
LEFT JOIN Utilizador AS StaffUser ON Staff.Utilizador_ID = StaffUser.ID
WHERE Internamento.ID = 1;