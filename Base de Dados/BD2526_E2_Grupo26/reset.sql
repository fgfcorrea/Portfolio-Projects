-- ======================================================
-- FULL DATABASE CLEANUP (Safe order + CASCADE)
-- ======================================================

TRUNCATE TABLE
    Internamento,
    Relatorio_Medico,
    Prescricao,
    Marcacao,
    Inventario_Acessos,
    Inventario,
    Fornecedor,
    Medicamento,
    Utente,
    Staff,
    Utilizador
RESTART IDENTITY CASCADE;

DO $$
BEGIN
  RAISE NOTICE '✅ All tables truncated and identity counters reset';
END $$;