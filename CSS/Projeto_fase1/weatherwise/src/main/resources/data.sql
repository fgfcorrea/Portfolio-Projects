INSERT INTO Utilizador (nome, email, password, permissao)
VALUES
('Gabriel Cordeiro', 'gabriel.cordeiro@example.com', '1234', 'A'),
('João Silva', 'joao.silva@example.com', 'abc123', 'U'),
('Maria Santos', 'maria.santos@example.com', 'mypass', 'U'),
('Rita Oliveira', 'rita.oliveira@example.com', 'qwerty', 'U'),
('Carlos Mendes', 'carlos.mendes@example.com', 'teste123', 'A');

INSERT INTO Localidade (nome, latitude, longitude)
VALUES
('Lisboa', 38.71690, -9.13990),
('Porto', 41.15790, -8.62910),
('Coimbra', 40.21100, -8.42920),
('Faro', 37.01940, -7.93220),
('Braga', 41.54540, -8.42650);


-- Lisboa
INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(1, '2025-10-14 09:00:00', 'Sol', 20.5),
(1, '2025-10-14 12:00:00', 'Sol', 24.3),
(1, '2025-10-14 16:00:00', 'Nublado', 22.1),
(1, '2025-10-14 22:00:00', 'Chuva', 18.4);


INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(1, CURRENT_DATE + TIME '09:00:00', 'Sol', 20.5),
(1, CURRENT_DATE + TIME '12:00:00', 'Chuva', 24.3),
(1, CURRENT_DATE + TIME '16:00:00', 'Nublado', 22.1);
-- Porto
INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(2, '2025-10-14 09:00:00', 'Nublado', 18.2),
(2, '2025-10-14 12:00:00', 'Sol', 21.7),
(2, '2025-10-14 16:00:00', 'Sol', 23.0),
(2, '2025-10-14 22:00:00', 'Nublado', 19.5);

INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(2, CURRENT_DATE + TIME '09:00:00', 'Nublado', 18.2),
(2, CURRENT_DATE + TIME '12:00:00', 'Sol', 21.7),
(2, CURRENT_DATE + TIME '16:00:00', 'Sol', 23.0),
(2, CURRENT_DATE + TIME '22:00:00', 'Nublado', 19.5);


-- Coimbra
INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(3, '2025-10-14 09:00:00', 'Chuva', 17.3),
(3, '2025-10-14 12:00:00', 'Nublado', 19.1),
(3, '2025-10-14 16:00:00', 'Sol', 22.6),
(3, '2025-10-14 22:00:00', 'Sol', 20.8);


INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(3, CURRENT_DATE + TIME '09:00:00', 'Chuva', 17.3),
(3, CURRENT_DATE + TIME '12:00:00', 'Nublado', 19.1),
(3, CURRENT_DATE + TIME '16:00:00', 'Sol', 22.6),
(3, CURRENT_DATE + TIME '22:00:00', 'Sol', 20.8);


-- Faro
INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(4, '2025-10-14 09:00:00', 'Sol', 23.4),
(4, '2025-10-14 12:00:00', 'Sol', 27.0),
(4, '2025-10-14 16:00:00', 'Sol', 28.2),
(4, '2025-10-14 22:00:00', 'Nublado', 24.5);



INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(4, CURRENT_DATE + TIME '09:00:00', 'Sol', 23.4),
(4, CURRENT_DATE + TIME '12:00:00', 'Sol', 27.0),
(4, CURRENT_DATE + TIME '16:00:00', 'Sol', 28.2),
(4, CURRENT_DATE + TIME '22:00:00', 'Nublado', 24.5);

--Braga
INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(5, '2025-10-14 09:00:00', 'Nublado', 17.8),
(5, '2025-10-14 12:00:00', 'Sol', 20.9),
(5, '2025-10-14 16:00:00', 'Sol', 22.5),
(5, '2025-10-14 22:00:00', 'Nublado', 19.2);


INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura)
VALUES
(5, CURRENT_DATE + TIME '09:00:00', 'Nublado', 17.8),
(5, CURRENT_DATE + TIME '12:00:00', 'Sol', 20.9),
(5, CURRENT_DATE + TIME '16:00:00', 'Sol', 22.5),
(5, CURRENT_DATE + TIME '22:00:00', 'Nublado', 19.2);





INSERT INTO Auditoria_Consulta (id_user, id_localidade, data_hora)
VALUES
(1, 1, '2025-10-14 09:05:00'),
(1, 1, '2025-10-14 12:10:00'),
(1, 2, '2025-10-14 15:30:00'),
(1, 1, '2025-10-14 22:05:00');


INSERT INTO Auditoria_Consulta (id_user, id_localidade, data_hora)
VALUES
(2, 3, '2025-10-14 09:15:00'),
(2, 3, '2025-10-14 16:00:00');


INSERT INTO Auditoria_Consulta (id_user, id_localidade, data_hora)
VALUES
(3, 4, '2025-10-14 08:45:00'),
(3, 4, '2025-10-14 17:30:00');


INSERT INTO Auditoria_Consulta (id_user, id_localidade, data_hora)
VALUES
(4, 5, '2025-10-14 10:10:00'),
(4, 5, '2025-10-14 22:20:00');


INSERT INTO Auditoria_Consulta (id_user, id_localidade, data_hora)
VALUES
(5, 1, '2025-10-14 18:00:00');
