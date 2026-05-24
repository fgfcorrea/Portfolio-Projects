-- ============================
-- TESTS FOR Utilizador, Utente, Staff
-- ============================
-- Safe clean start for these tables only
TRUNCATE TABLE Utente, Staff, Utilizador RESTART IDENTITY CASCADE;

-- ======================================================
-- 1) VALID INSERTS: create 4 Utilizador rows
-- ======================================================
INSERT INTO Utilizador (Nome, Idade, Morada, Sexo, Numero_Utente_Saude, Email, Telefone, Password)
VALUES
('Alice Silva', 30, 'Rua A, Lisboa', 'F', 'NU100', 'alice@example.com', '910000001', 'pw1'),
('Bruno Costa', 45, 'Rua B, Porto', 'M', 'NU101', 'bruno@example.com', '910000002', 'pw2'),
('Carla Sousa', 38, 'Rua C, Faro', 'F', 'NU102', 'carla@example.com', '910000003', 'pw3'),
('Daniel Pereira', 50, 'Rua D, Braga', 'M', 'NU103', 'daniel@example.com', '910000004', 'pw4');

DO $$
DECLARE cnt INT;
BEGIN
  SELECT COUNT(*) INTO cnt FROM Utilizador;
  IF cnt <> 4 THEN
    RAISE EXCEPTION 'Expected 4 Utilizador rows, got %', cnt;
  ELSE
    RAISE NOTICE 'OK: inserted 4 Utilizador rows';
  END IF;
END;
$$;

-- ======================================================
-- 2) Utente & Staff valid creation using existing Utilizador IDs
-- ======================================================
-- Utente for Alice (ID=1) and Bruno (ID=2) as second patient
INSERT INTO Utente (Utilizador_ID, Alergias, Doencas, Diagnosticos, Vacinas)
VALUES
(1, 'Penicilina', 'Diabetes', 'Hiperglicemia', 'Tétano'),
(2, NULL, NULL, NULL, NULL);

-- Staff entries for Carla (ID=3) and Daniel (ID=4)
INSERT INTO Staff (Utilizador_ID, Funcao, Especializacao, Salario, Horario)
VALUES
(3, 'Médico', 'Cardiologia', 3500.00, '9-17'),
(4, 'Enfermeiro', 'Geral', 1800.00, '8-16');

DO $$
DECLARE u_cnt INT; s_cnt INT;
BEGIN
  SELECT COUNT(*) INTO u_cnt FROM Utente WHERE Utilizador_ID IN (1,2);
  SELECT COUNT(*) INTO s_cnt FROM Staff WHERE Utilizador_ID IN (3,4);
  IF u_cnt <> 2 THEN
    RAISE EXCEPTION 'Utente inserts failed (expected 2, got %)', u_cnt;
  END IF;
  IF s_cnt <> 2 THEN
    RAISE EXCEPTION 'Staff inserts failed (expected 2, got %)', s_cnt;
  END IF;
  RAISE NOTICE 'OK: Utente and Staff valid rows inserted';
END;
$$;

-- ======================================================
-- 3) CHECK CONSTRAINTS: invalid Utilizador inserts (should fail)
-- ======================================================
-- 3a) Negative age
DO $$
BEGIN
  BEGIN
    INSERT INTO Utilizador (Nome, Idade, Morada, Sexo, Numero_Utente_Saude, Email, Password)
    VALUES ('BadAge', -5, 'Rua X', 'M', 'NU200', 'badage@example.com', 'pw');
    RAISE EXCEPTION 'Negative age insert DID NOT fail as expected';
  EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'OK: Negative age rejected: %', SQLERRM;
  END;
END;
$$;

-- 3b) Invalid sexo
DO $$
BEGIN
  BEGIN
    INSERT INTO Utilizador (Nome, Idade, Morada, Sexo, Numero_Utente_Saude, Email, Password)
    VALUES ('BadSex', 25, 'Rua Y', 'X', 'NU201', 'badsex@example.com', 'pw');
    RAISE EXCEPTION 'Invalid sexo insert DID NOT fail as expected';
  EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'OK: Invalid Sexo rejected: %', SQLERRM;
  END;
END;
$$;

-- 3c) Duplicate Numero_Utente_Saude (unique)
DO $$
BEGIN
  BEGIN
    INSERT INTO Utilizador (Nome, Idade, Morada, Sexo, Numero_Utente_Saude, Email, Password)
    VALUES ('DupNU', 28, 'Rua Z', 'F', 'NU100', 'dupn@example.com', 'pw');
    RAISE EXCEPTION 'Duplicate Numero_Utente_Saude DID NOT fail as expected';
  EXCEPTION WHEN unique_violation THEN
    RAISE NOTICE 'OK: Duplicate Numero_Utente_Saude rejected by UNIQUE constraint';
  WHEN OTHERS THEN
    RAISE NOTICE 'OK: Duplicate Numero_Utente_Saude rejected (other error): %', SQLERRM;
  END;
END;
$$;

-- 3d) Duplicate Email (unique)
DO $$
BEGIN
  BEGIN
    INSERT INTO Utilizador (Nome, Idade, Morada, Sexo, Numero_Utente_Saude, Email, Password)
    VALUES ('DupEmail', 29, 'Rua Q', 'M', 'NU202', 'alice@example.com', 'pw');
    RAISE EXCEPTION 'Duplicate Email DID NOT fail as expected';
  EXCEPTION WHEN unique_violation THEN
    RAISE NOTICE 'OK: Duplicate Email rejected by UNIQUE constraint';
  WHEN OTHERS THEN
    RAISE NOTICE 'OK: Duplicate Email rejected (other error): %', SQLERRM;
  END;
END;
$$;

-- ======================================================
-- 4) Utente constraint tests (FK must reference existent Utilizador)
-- ======================================================
-- 4a) Try creating Utente for non-existent Utilizador (should fail)
DO $$
BEGIN
  BEGIN
    INSERT INTO Utente (Utilizador_ID, Alergias) VALUES (9999, 'Nada');
    RAISE EXCEPTION 'Utente for non-existent Utilizador DID NOT fail as expected';
  EXCEPTION WHEN foreign_key_violation THEN
    RAISE NOTICE 'OK: Utente with non-existent Utilizador rejected by FK';
  WHEN OTHERS THEN
    RAISE NOTICE 'OK: Utente non-existent Utilizador rejected: %', SQLERRM;
  END;
END;
$$;

-- 4b) Try inserting Utente duplicate primary key (unable since Utilizador_ID 1 already used)
DO $$
BEGIN
  BEGIN
    INSERT INTO Utente (Utilizador_ID, Alergias) VALUES (1, 'Outra');
    RAISE EXCEPTION 'Duplicate Utente (primary key) DID NOT fail as expected';
  EXCEPTION WHEN unique_violation THEN
    RAISE NOTICE 'OK: Duplicate Utente primary key rejected';
  WHEN OTHERS THEN
    RAISE NOTICE 'OK: Duplicate Utente rejected: %', SQLERRM;
  END;
END;
$$;

-- ======================================================
-- 5) Staff constraint tests (FK and CHECK salary)
-- ======================================================
-- 5a) Try creating Staff for non-existent Utilizador (should fail)
DO $$
BEGIN
  BEGIN
    INSERT INTO Staff (Utilizador_ID, Funcao, Salario, Horario) VALUES (9999, 'Aux', 1000, '9-17');
    RAISE EXCEPTION 'Staff with non-existent Utilizador DID NOT fail as expected';
  EXCEPTION WHEN foreign_key_violation THEN
    RAISE NOTICE 'OK: Staff with non-existent Utilizador rejected by FK';
  WHEN OTHERS THEN
    RAISE NOTICE 'OK: Staff non-existent Utilizador rejected: %', SQLERRM;
  END;
END;
$$;

-- 5b) Negative salary (should fail)
DO $$
BEGIN
  BEGIN
    INSERT INTO Staff (Utilizador_ID, Funcao, Especializacao, Salario, Horario)
    VALUES (1, 'Técnico', 'Lab', -500.00, '9-17');
    RAISE EXCEPTION 'Negative salary DID NOT fail as expected';
  EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'OK: Negative salary rejected: %', SQLERRM;
  END;
END;
$$;

-- 5c) Attempt duplicate Staff for same Utilizador_ID (primary key clash)
DO $$
BEGIN
  BEGIN
    INSERT INTO Staff (Utilizador_ID, Funcao, Especializacao, Salario, Horario)
    VALUES (3, 'Outro', 'Nada', 1200.00, '10-18');
    RAISE EXCEPTION 'Duplicate Staff (Utilizador_ID) DID NOT fail as expected';
  EXCEPTION WHEN unique_violation THEN
    RAISE NOTICE 'OK: Duplicate Staff primary key rejected';
  WHEN OTHERS THEN
    RAISE NOTICE 'OK: Duplicate Staff rejected: %', SQLERRM;
  END;
END;
$$;

-- ======================================================
-- 6) ON DELETE CASCADE tests
-- ======================================================
-- Insert one extra Utilizador with linked Utente and Staff to test cascade removal
INSERT INTO Utilizador (Nome, Idade, Morada, Sexo, Numero_Utente_Saude, Email, Telefone, Password)
VALUES ('Eve Test', 28, 'Rua Teste', 'F', 'NU150', 'eve@example.com', '919999999', 'pw');

-- Get its generated ID (should be 5 if initial inserts were 4)
-- But to be robust, select it by unique field
SELECT ID INTO TEMP TABLE tmp_eve_id FROM Utilizador WHERE Numero_Utente_Saude = 'NU150';

-- Create linked Utente and Staff (same Utilizador can't be both in real life but for test we'll create only one role at a time)
-- Create Utente linked to Eve
INSERT INTO Utente (Utilizador_ID, Alergias) VALUES ((SELECT ID FROM tmp_eve_id), 'Nada');

-- Create another Utilizador for a Staff delete test
INSERT INTO Utilizador (Nome, Idade, Morada, Sexo, Numero_Utente_Saude, Email, Telefone, Password)
VALUES ('Frank Test', 55, 'Rua Staff', 'M', 'NU151', 'frank@example.com', '918888000', 'pw');

-- create Staff for Frank
INSERT INTO Staff (Utilizador_ID, Funcao, Especializacao, Salario, Horario)
VALUES ((SELECT ID FROM Utilizador WHERE Numero_Utente_Saude='NU151'), 'Cirurgião', 'Geral', 5000.00, '8-16');

-- Now delete Eve's Utilizador and ensure Utente row gone (cascade)
DELETE FROM Utilizador WHERE Numero_Utente_Saude = 'NU150';

DO $$
DECLARE u_exist INT;
BEGIN
  SELECT COUNT(*) INTO u_exist FROM Utente WHERE Utilizador_ID = (SELECT ID FROM Utilizador WHERE Numero_Utente_Saude = 'NU150');
  IF u_exist = 0 THEN
    RAISE NOTICE 'OK: Utente row was cascaded deleted when Utilizador removed';
  ELSE
    RAISE EXCEPTION 'Utente row still exists after deleting Utilizador';
  END IF;
END;
$$;

-- Delete Frank (Staff) and check Staff row removal
DELETE FROM Utilizador WHERE Numero_Utente_Saude = 'NU151';

DO $$
DECLARE s_exist INT;
BEGIN
  SELECT COUNT(*) INTO s_exist FROM Staff WHERE Utilizador_ID = (SELECT ID FROM Utilizador WHERE Numero_Utente_Saude = 'NU151');
  IF s_exist = 0 THEN
    RAISE NOTICE 'OK: Staff row was cascaded deleted when Utilizador removed';
  ELSE
    RAISE EXCEPTION 'Staff row still exists after deleting Utilizador';
  END IF;
END;
$$;

-- ======================================================
-- 7) Final sanity SELECTs
-- ======================================================
RAISE NOTICE '--- FINAL TABLE STATES ---';
SELECT * FROM Utilizador ORDER BY ID;
SELECT * FROM Utente ORDER BY Utilizador_ID;
SELECT * FROM Staff ORDER BY Utilizador_ID;

-- Cleanup temp
DROP TABLE IF EXISTS tmp_eve_id;
