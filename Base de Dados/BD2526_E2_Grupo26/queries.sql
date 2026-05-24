--- 1 - List all users
SELECT * FROM Utilizador
ORDER BY Nome;

--- 2 - All appointments

SELECT * FROM Marcacao
ORDER BY Data, Hora;

---3 -all medical reports

SELECT * FROM Relatorio_Medico
ORDER BY Data DESC, Hora DESC;

---4 All medications prescribed for a patient (1)

SELECT Prescricao.ID, Prescricao.Medicamento_ID, Medicamento.Nome, Prescricao.Quantidade, Prescricao.Data
FROM Prescricao
JOIN Medicamento ON Prescricao.Medicamento_ID = Medicamento.ID
WHERE Prescricao.Utente_ID = 1
ORDER BY Prescricao.Data DESC;

---5 all inventory items

SELECT * FROM Inventario
ORDER BY Nome;

---6 inventory acess

SELECT * FROM Inventario_acessos
ORDER BY Data_Acesso DESC;

---7 count apointment by status

SELECT Estado, COUNT(*) AS total
FROM Marcacao
GROUP BY Estado;

---8 staff assigned for medical reports

SELECT Relatorio_Staff.Relatorio_ID, Staff.Utilizador_ID, Staff.Funcao
FROM Relatorio_Staff
JOIN Staff ON Relatorio_Staff.Staff_ID = Staff.Utilizador_ID
ORDER BY Relatorio_Staff.Relatorio_ID;

---9 medical reports vs realized appointments
SELECT
    (SELECT COUNT(*) FROM Relatorio_Medico) AS total_medical_reports,
    (SELECT COUNT(*) FROM Marcacao WHERE Estado = 'Realizada') AS total_appointments_realized;


---  10 Query to retrieve all users along with their medical information, ordered by name
SELECT 
    u.ID AS utilizador_id,
    u.Nome,
    u.Idade,
    u.Sexo,
    u.Morada,
    u.Numero_Utente_Saude,
    u.Email,
    u.Telefone,
    ut.Alergias,
    ut.Doencas,
    ut.Diagnosticos,
    ut.Vacinas
FROM Utilizador u
JOIN Utente ut ON u.ID = ut.Utilizador_ID
ORDER BY u.Nome;
--- 11  Query to retrieve all medical reports for a specific user (Utilizador_ID = 6), ordered by date and time
SELECT 
    u.ID AS utilizador_id,
    u.Nome,
    r.ID AS relatorio_id,
    r.Data,
    r.Hora,
    r.Descricao_Problema,
    r.Descricao_Tratamento,
    r.Novas_Alergias,
    r.Novas_Doencas,
    r.Novas_Vacinas,
    r.Marcacao_ID
FROM Utente ut
JOIN Utilizador u ON ut.Utilizador_ID = u.ID
LEFT JOIN Relatorio_Medico r ON ut.Utilizador_ID = r.Utente_ID
WHERE ut.Utilizador_ID = 6
ORDER BY r.Data DESC, r.Hora DESC;
--- 12 - Query to retrieve the patient information for a specific user (Utilizador_ID = 6)
SELECT 
    u.ID AS utilizador_id,
    u.Nome,
    u.Idade,
    u.Morada,
    u.Sexo,
    u.Numero_Utente_Saude,
    u.Email,
    u.Telefone,
    ut.Alergias,
    ut.Doencas,
    ut.Diagnosticos,
    ut.Vacinas
FROM Utente ut
JOIN Utilizador u ON ut.Utilizador_ID = u.ID
WHERE ut.Utilizador_ID = 6;

-- 13 Query to retrieve the patient's prescriptions along with medication details for a specific user (Utilizador_ID = 6)
SELECT
    p.ID AS prescricao_id,
    m.Nome AS medicamento,
    m.Marca,
    m.Tipo_de_Medicamento,
    p.Quantidade,
    p.Instrucoes,
    p.Data AS data_prescricao,
    (p.Data + INTERVAL '1 day' * p.Quantidade) AS data_fim_estimada
FROM Prescricao p
JOIN Medicamento m ON p.Medicamento_ID = m.ID
WHERE p.Utente_ID = 6
ORDER BY p.Data DESC;

---14 - Query for all medication and its information

SELECT
    ID,
    Nome,
    Marca,
    Tipo_de_Medicamento,
    Descricao,
    Validade
FROM Medicamento
ORDER BY Nome;

--- 15 - Query for a specific staff member (Utilizador_ID = 8) and their details

SELECT
    s.Utilizador_ID,
    u.Nome,
    u.Idade,
    u.Morada,
    u.Sexo,
    u.Numero_Utente_Saude,
    u.Email,
    u.Telefone,
    s.Funcao,
    s.Especializacao,
    s.Salario,
    s.Horario
FROM Staff s
JOIN Utilizador u ON s.Utilizador_ID = u.ID
WHERE s.Utilizador_ID = 8;

--- 16 Query all patients currently admitted (interned) along with their admission details and assigned staff

    SELECT
    i.ID AS Internamento_ID,
    u.Utilizador_ID AS Utente_ID,
    ut.Nome AS Utente_Nome,
    i.Data_Inicio,
    i.Data_Fim,
    i.Quarto,
    s.Utilizador_ID AS Staff_ID,
    su.Nome AS Staff_Nome,
    s.Funcao,
    s.Especializacao
FROM Internamento i
JOIN Utente u ON i.Utente_ID = u.Utilizador_ID
JOIN Utilizador ut ON u.Utilizador_ID = ut.ID
LEFT JOIN Staff s ON i.Staff_ID = s.Utilizador_ID
LEFT JOIN Utilizador su ON s.Utilizador_ID = su.ID
ORDER BY i.Data_Inicio DESC;

--- 17 Query statistics (to be improved) 

SELECT
    -- Total de utentes registados
    (SELECT COUNT(*) FROM Utente) AS total_utentes,

    -- Total de consultas marcadas
    (SELECT COUNT(*) FROM Marcacao) AS total_consultas,

    -- Total de consultas realizadas
    (SELECT COUNT(*) FROM Marcacao WHERE Estado = 'Realizada') AS consultas_realizadas,

    -- Total de consultas canceladas
    (SELECT COUNT(*) FROM Marcacao WHERE Estado = 'Cancelada') AS consultas_canceladas,

    -- Total de consultas agendadas futuras
    (SELECT COUNT(*) FROM Marcacao WHERE Estado = 'Agendada' AND Data >= CURRENT_DATE) AS consultas_futuras,

    -- Total de staff registado
    (SELECT COUNT(*) FROM Staff) AS total_staff,

    -- Total de internações ativas (Data_Fim NULL ou >= hoje)
    (SELECT COUNT(*) FROM Internamento WHERE Data_Fim IS NULL OR Data_Fim >= CURRENT_DATE) AS internamentos_ativos;

-- 18 Query inventory and the supplier

SELECT
    i.ID AS inventario_id,
    i.Nome AS inventario_nome,
    i.Quantidade,
    i.Data_Entrega,
    m.Nome AS medicamento_nome,
    m.Marca AS medicamento_marca,
    m.Tipo_de_Medicamento AS medicamento_tipo,
    m.Validade AS medicamento_validade,
    f.Nome AS fornecedor_nome,
    f.Morada AS fornecedor_morada,
    f.Contacto AS fornecedor_contacto
FROM Inventario i
LEFT JOIN Medicamento m ON i.Medicamento_ID = m.ID
LEFT JOIN Fornecedor f ON i.Fornecedor_ID = f.ID
ORDER BY i.Nome;

--- 19 Query the suppliers information

SELECT
    f.ID AS fornecedor_id,
    f.Nome AS fornecedor_nome,
    f.Morada AS fornecedor_morada,
    f.Contacto AS fornecedor_contacto,
    COUNT(i.ID) AS total_inventario_fornecido
FROM Fornecedor f
LEFT JOIN Inventario i ON i.Fornecedor_ID = f.ID
GROUP BY f.ID, f.Nome, f.Morada, f.Contacto
ORDER BY f.Nome;

--- 20 Query upcoming appointments with patient and staff details

SELECT 
    Marcacao.ID AS Marcacao_ID,
    Marcacao.Data,
    Marcacao.Hora,
    Marcacao.Tipo_Consulta_Exame,
    Marcacao.Estado,
    Utilizador.Nome AS Utente_Nome,
    Staff_Func.Nome AS Staff_Nome,
    Staff.Funcao AS Staff_Funcao
FROM Marcacao
JOIN Utente ON Marcacao.Utente_ID = Utente.Utilizador_ID
JOIN Utilizador ON Utente.Utilizador_ID = Utilizador.ID
JOIN Staff ON Marcacao.Staff_ID = Staff.Utilizador_ID
JOIN Utilizador AS Staff_Func ON Staff.Utilizador_ID = Staff_Func.ID
WHERE Marcacao.Data >= CURRENT_DATE
ORDER BY Marcacao.Data, Marcacao.Hora;

